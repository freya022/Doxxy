package dev.freya02.doxxy.github.client.utils

import dev.freya02.doxxy.github.client.data.PullRequest

object GithubLinks {
    fun release(owner: String, repo: String, tag: String): String =
        "https://github.com/${owner}/${repo}/releases/tag/${tag}"

    fun commit(owner: String, repo: String, sha: CommitHash): String =
        "https://github.com/${owner}/${repo}/commit/${sha.hash}"

    fun compare(head: PullRequest.Branch, baseOwner: String, baseSha: CommitHash): String =
        "https://github.com/${head.ownerName}/${head.repoName}/compare/${head.ownerName}:${head.latestCommitSha.asSha7}...${baseOwner}:${baseSha.asSha7}"
}
