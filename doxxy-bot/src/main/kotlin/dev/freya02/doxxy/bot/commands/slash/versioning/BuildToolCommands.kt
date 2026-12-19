package dev.freya02.doxxy.bot.commands.slash.versioning

import dev.freya02.botcommands.jda.ktx.components.OverflowMenu
import dev.freya02.botcommands.jda.ktx.messages.MessageCreate
import dev.freya02.botcommands.jda.ktx.messages.reply_
import dev.freya02.doxxy.bot.commands.slash.DeleteButtonListener.Companion.messageDelete
import dev.freya02.doxxy.bot.commands.slash.SlashLogback
import dev.freya02.doxxy.bot.versioning.LibraryType
import dev.freya02.doxxy.bot.versioning.ScriptType
import dev.freya02.doxxy.bot.versioning.Versions
import dev.freya02.doxxy.bot.versioning.supplier.BuildScriptSupplier
import dev.freya02.doxxy.bot.versioning.supplier.BuildToolType
import dev.freya02.doxxy.bot.versioning.supplier.UnsupportedDependencyException
import dev.freya02.jda.emojis.unicode.Emojis
import io.github.freya022.botcommands.api.commands.annotations.Command
import io.github.freya022.botcommands.api.commands.application.provider.GuildApplicationCommandManager
import io.github.freya022.botcommands.api.commands.application.provider.GuildApplicationCommandProvider
import io.github.freya022.botcommands.api.commands.application.slash.GuildSlashEvent
import io.github.freya022.botcommands.api.commands.application.slash.builder.TopLevelSlashCommandBuilder
import io.github.freya022.botcommands.api.components.MenuActionItems
import io.github.oshai.kotlinlogging.KotlinLogging
import net.dv8tion.jda.api.components.overflowmenu.OverflowMenu
import net.dv8tion.jda.api.interactions.Interaction
import net.dv8tion.jda.api.interactions.callbacks.IReplyCallback
import kotlin.time.Duration.Companion.days

@Command
class BuildToolCommands(
    private val versions: Versions,
    private val menuActionItems: MenuActionItems,
    private val slashLogback: SlashLogback,
) : GuildApplicationCommandProvider {
    private val logger = KotlinLogging.logger { }

    suspend fun onSlashMaven(
        event: GuildSlashEvent,
        scriptType: ScriptType,
        libraryType: LibraryType = LibraryType.getDefaultLibrary(event.guild)
    ) {
        val buildToolType = BuildToolType.MAVEN
        val script = getScriptOrReply(event, libraryType, buildToolType, scriptType) ?: return

        val messageData = MessageCreate(useComponentsV2 = true) {
            val header = when (scriptType) {
                ScriptType.DEPENDENCIES -> "Dependencies for ${libraryType.displayString}"
                ScriptType.FULL -> "Maven POM for ${libraryType.displayString}"
            }

            container {
                section(accessory = getOverflowMenu(event)) {
                    text("### $header")
                }

                text("```xml\n${script}```")
            }
        }

        event.reply(messageData).queue()
    }

    suspend fun onSlashGradle(
        event: GuildSlashEvent,
        scriptType: ScriptType,
        libraryType: LibraryType = LibraryType.getDefaultLibrary(event.guild)
    ) {
        val groovyScript = getScriptOrReply(event, libraryType, BuildToolType.GRADLE, scriptType) ?: return
        val kotlinScript = getScriptOrReply(event, libraryType, BuildToolType.GRADLE_KTS, scriptType) ?: return

        val messageData = MessageCreate(useComponentsV2 = true) {
            val header = when (scriptType) {
                ScriptType.DEPENDENCIES -> "Dependencies for ${libraryType.displayString}"
                ScriptType.FULL -> "Build script for ${libraryType.displayString}"
            }

            container {
                section(accessory = getOverflowMenu(event)) {
                    text("### $header")
                }

                collapsible {
                    item("Gradle (Kotlin)", expanded = true) {
                        text("```kt\n${kotlinScript}```")
                    }
                    item("Gradle (Groovy)") {
                        text("```gradle\n${groovyScript}```")
                    }
                }
            }
        }

        event.reply(messageData).queue()
    }

    private fun getScriptOrReply(event: IReplyCallback, libraryType: LibraryType, buildToolType: BuildToolType, scriptType: ScriptType): String? {
        try {
            return getScript(libraryType, buildToolType, scriptType)
        } catch (e: UnsupportedDependencyException) {
            logger.catching(e)
            event.reply_(
                "The ${libraryType.displayString} ${buildToolType.humanName} ${scriptType.humanName.lowercase()} script isn't available yet.",
                ephemeral = true
            ).queue()
            return null
        }
    }

    private fun getScript(libraryType: LibraryType, buildToolType: BuildToolType, scriptType: ScriptType): String = when (libraryType) {
        LibraryType.BOT_COMMANDS -> BuildScriptSupplier.of(scriptType).formatBC(
            buildToolType,
            versions.jdaVersionFromBotCommands,
            versions.latestBotCommandsVersion
        )
        LibraryType.JDA -> BuildScriptSupplier.of(scriptType).formatJDA(buildToolType, versions.latestJDAVersion)
        LibraryType.JDA_KTX -> BuildScriptSupplier.of(scriptType).formatJDA(buildToolType, versions.latestJDAKtxVersion)
        LibraryType.LAVA_PLAYER -> BuildScriptSupplier.of(scriptType).formatJDA(buildToolType, versions.latestLavaPlayerVersion)
    }

    private suspend fun getOverflowMenu(event: Interaction): OverflowMenu = OverflowMenu {
        group {
            components += menuActionItems.ofDefault(
                label = "Logback config",
                emoji = Emojis.SCROLL,
                description = "Configure Logback for your project",
            ).ephemeral {
                timeout(1.days)
                bindTo(slashLogback::onLogbackRequest)
            }
            components += menuActionItems.messageDelete(event.user)
        }
    }

    override fun declareGuildApplicationCommands(manager: GuildApplicationCommandManager) {
        manager.slashCommand("maven", function = BuildToolCommands::onSlashMaven) {
            description = "Shows the Maven dependencies for a library"

            addCommonOptions(manager)
        }

        manager.slashCommand("gradle", function = BuildToolCommands::onSlashGradle) {
            description = "Shows the Gradle dependencies for a library"

            addCommonOptions(manager)
        }
    }

    private fun TopLevelSlashCommandBuilder.addCommonOptions(manager: GuildApplicationCommandManager) {
        option("scriptType") {
            description = "Whether to show the full build script or only the dependencies"
            usePredefinedChoices = true
        }

        option(declaredName = "libraryType", optionName = "library") {
            description = "Type of library (default: ${LibraryType.getDefaultLibrary(manager.guild).displayString})"
            usePredefinedChoices = true
        }
    }
}
