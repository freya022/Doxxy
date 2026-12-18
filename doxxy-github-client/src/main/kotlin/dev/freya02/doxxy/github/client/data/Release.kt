package dev.freya02.doxxy.github.client.data

import kotlinx.serialization.Serializable

@Serializable
data class Release(
    val tagName: String,
)
