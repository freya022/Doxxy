package dev.freya02.doxxy.bot.commands.text

import dev.freya02.botcommands.jda.ktx.coroutines.await
import dev.freya02.botcommands.jda.ktx.durations.awaitShutdown
import io.github.freya022.botcommands.api.commands.annotations.Command
import io.github.freya022.botcommands.api.commands.text.BaseCommandEvent
import io.github.freya022.botcommands.api.commands.text.annotations.JDATextCommandVariation
import io.github.freya022.botcommands.api.commands.text.annotations.RequireOwner
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.seconds

@Command
class Exit {
    private val logger = KotlinLogging.logger { }

    @RequireOwner
    @JDATextCommandVariation(path = ["exit"])
    suspend fun exit(event: BaseCommandEvent) {
        try {
            logger.warn { "Shutdown initiated by ${event.author.name} (${event.author.id})" }
            event.reactSuccess().mapToResult().await()

            event.jda.shutdown()
            if (!event.jda.awaitShutdown(15.seconds)) {
                logger.warn { "Shutdown did not complete in 15 seconds" }
            }
        } catch (e: Exception) {
            logger.catching(e)
            exitProcess(2)
        } finally {
            exitProcess(0)
        }
    }
}
