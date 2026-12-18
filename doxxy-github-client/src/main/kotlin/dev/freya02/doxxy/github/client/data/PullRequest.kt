package dev.freya02.doxxy.github.client.data

import dev.freya02.doxxy.github.client.utils.CommitHash
import kotlinx.serialization.Serializable

@Serializable
data class PullRequest(
    val number: Int,
    val title: String,
    val draft: Boolean,
    val user: User,
    val base: Branch,
    val head: Branch,
    val mergeable: Boolean? = null,
    val htmlUrl: String,
) {

    val authorName get() = user.login
    val pullUrl get() = htmlUrl
    val branch get() = head

    @Serializable
    data class Branch(
        val label: String,
        val user: User,
        val repo: Repo,
        val ref: String,
        val sha: CommitHash,
    ) {

        val ownerName get() = user.login
        val repoName get() = repo.name
        val branchName get() = ref
        val latestCommitSha get() = sha
    }
}
