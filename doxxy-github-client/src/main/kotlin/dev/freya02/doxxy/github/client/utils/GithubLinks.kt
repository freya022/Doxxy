package dev.freya02.doxxy.github.client.utils

object GithubLinks {
    fun release(owner: String, repo: String, tag: String): String =
        "https://github.com/${owner}/${repo}/releases/tag/${tag}"

    fun commit(owner: String, repo: String, sha: CommitHash): String =
        "https://github.com/${owner}/${repo}/commit/${sha.hash}"
}
