package dev.freya02.doxxy.bot.versioning.jitpack

import dev.freya02.doxxy.bot.config.PullUpdaterConfig
import dev.freya02.doxxy.bot.utils.github.PullRequestCache
import dev.freya02.doxxy.bot.versioning.LibraryType
import dev.freya02.doxxy.bot.versioning.jitpack.JitpackPrService.UpdatedCommitComparisons
import dev.freya02.doxxy.bot.versioning.jitpack.pullupdater.PullUpdateException
import dev.freya02.doxxy.bot.versioning.jitpack.pullupdater.PullUpdater
import dev.freya02.doxxy.bot.versioning.jitpack.pullupdater.UpdatedBranch
import dev.freya02.doxxy.github.client.GithubClient
import dev.freya02.doxxy.github.client.data.CommitComparisons
import dev.freya02.doxxy.github.client.data.PullRequest
import dev.freya02.doxxy.github.client.data.Tag
import dev.freya02.doxxy.github.client.hasReleaseByTag
import io.github.freya022.botcommands.api.core.service.annotations.BService
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.groupBy
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.take
import kotlin.time.Duration.Companion.seconds

private val logger = KotlinLogging.logger { }

@BService
class JitpackPrService(
    private val pullUpdaterConfig: PullUpdaterConfig,
    private val pullUpdater: PullUpdater,
    private val client: GithubClient,
) {
    private val bcPullRequestCache = PullRequestCache(client, LibraryType.BOT_COMMANDS, null)
    private val jdaPullRequestCache = PullRequestCache(client, LibraryType.JDA, "master")
    private val jdaKtxPullRequestCache = PullRequestCache(client, LibraryType.JDA_KTX, "master")
    private val lavaPlayerPullRequestCache = PullRequestCache(client, LibraryType.LAVA_PLAYER, "main")

    suspend fun getPullRequest(libraryType: LibraryType, pullNumber: Int): PullRequest? = when (libraryType) {
        LibraryType.BOT_COMMANDS -> bcPullRequestCache.retrievePullRequests()[pullNumber]
        LibraryType.JDA -> jdaPullRequestCache.retrievePullRequests()[pullNumber]
        LibraryType.JDA_KTX -> jdaKtxPullRequestCache.retrievePullRequests()[pullNumber]
        LibraryType.LAVA_PLAYER -> lavaPlayerPullRequestCache.retrievePullRequests()[pullNumber]
    }

    suspend fun getPullRequests(libraryType: LibraryType): Collection<PullRequest> = when (libraryType) {
        LibraryType.BOT_COMMANDS -> bcPullRequestCache.retrievePullRequests().values
        LibraryType.JDA -> jdaPullRequestCache.retrievePullRequests().values
        LibraryType.JDA_KTX -> jdaKtxPullRequestCache.retrievePullRequests().values
        LibraryType.LAVA_PLAYER -> lavaPlayerPullRequestCache.retrievePullRequests().values
    }

    suspend fun updatePr(
        libraryType: LibraryType,
        pullRequest: PullRequest,
        onMergeConflict: suspend () -> Unit,
        onError: suspend () -> Unit,
        onSuccess: suspend (branch: UpdatedBranch) -> Unit,
    ) {
        val result = pullUpdater.tryUpdate(libraryType, pullRequest)

        result.onSuccess {
            onSuccess(it)
        }.onFailure { exception ->
            if (exception is PullUpdateException && exception.type == PullUpdateException.ExceptionType.PR_UPDATE_FAILURE) {
                onMergeConflict()
            } else {
                logger.catching(exception)
                onError()
            }
        }
    }

    fun canUsePullUpdate(libraryType: LibraryType): Boolean {
        return libraryType == LibraryType.JDA && pullUpdaterConfig.enable
    }

    suspend fun fetchAdditionalPRDetails(libraryType: LibraryType, pullRequest: PullRequest, onUpdate: suspend (AdditionalPullRequestDetails) -> Unit) {
        val initialDetails = coroutineScope {
            val closestTag: Deferred<Tag?> = async {
                val tags = client.getAllTags(libraryType.githubOwnerName, libraryType.githubRepoName, perPage = 100).groupBy { it.commit.sha }

                client.getCommits(libraryType.githubOwnerName, libraryType.githubRepoName, pullRequest.base.sha.hash, perPage = 100)
                    // Read 3 pages at most
                    .take(300)
                    // Return commit tag if found
                    .mapNotNull { commit ->
                        val commitTags = tags[commit.sha] ?: return@mapNotNull null

                        // Take first tag that has a release associated to it
                        commitTags.firstOrNull { commitTag ->
                            client.hasReleaseByTag(libraryType.githubOwnerName, libraryType.githubRepoName, commitTag.name)
                        }
                    }
                    // But only the closest one
                    .firstOrNull()
            }

            val updatedPR = async {
                client.getPullRequest(libraryType.githubOwnerName, libraryType.githubRepoName, pullRequest.number)
            }

            val commitComparisons = async {
                val base = pullRequest.base.label
                val head = pullRequest.head.label

                client.compareCommits(libraryType.githubOwnerName, libraryType.githubRepoName, base, head)
                    .toUpdatedCommitComparisons()
            }

            val reverseCommitComparisons = async {
                val base = pullRequest.base.label
                val head = pullRequest.head.label

                client.compareCommits(libraryType.githubOwnerName, libraryType.githubRepoName, head, base)
            }

            AdditionalPullRequestDetails(updatedPR.await(), closestTag.await(), commitComparisons.await(), reverseCommitComparisons.await())
        }

        onUpdate(initialDetails)

        // If GitHub is computing the mergeability, retry until it has it
        if (initialDetails.updatedPR.mergeable == null) {
            var updatedPR = initialDetails.updatedPR
            while (updatedPR.mergeable == null) {
                delay(2.seconds)
                updatedPR = client.getPullRequest(libraryType.githubOwnerName, libraryType.githubRepoName, pullRequest.number)
            }

            onUpdate(initialDetails.copy(updatedPR = updatedPR))
        }
    }

    data class AdditionalPullRequestDetails(
        val updatedPR: PullRequest,
        val closestTag: Tag?,
        val commitComparisons: UpdatedCommitComparisons,
        val reverseCommitComparisons: CommitComparisons,
    )

    data class UpdatedCommitComparisons(
        val url: String,
        val aheadBy: Int,
        val behindBy: Int,
    )
}

fun CommitComparisons.toUpdatedCommitComparisons() = UpdatedCommitComparisons(url = permalinkUrl, aheadBy = aheadBy, behindBy = behindBy)
