package dev.freya02.doxxy.bot.commands.slash

import dev.freya02.jda.emojis.unicode.Emojis
import io.github.freya022.botcommands.api.components.Buttons
import io.github.freya022.botcommands.api.components.Components
import io.github.freya022.botcommands.api.components.annotations.JDAButtonListener
import io.github.freya022.botcommands.api.components.event.ButtonEvent
import io.github.freya022.botcommands.api.core.annotations.Handler
import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.components.buttons.Button
import net.dv8tion.jda.api.entities.UserSnowflake

@Handler
class DeleteButtonListener {
    @JDAButtonListener(name = DELETE_MESSAGE_BUTTON_LISTENER_NAME)
    suspend fun onDeleteMessageClick(event: ButtonEvent, components: Components) {
        event.deferEdit().queue()
        event.hook.deleteOriginal().queue()
        components.deleteRows(event.message.components)
    }

    companion object {
        private const val DELETE_MESSAGE_BUTTON_LISTENER_NAME = "DeleteButtonListener: deleteMessage"

        suspend fun Buttons.messageDelete(allowedUser: UserSnowflake): Button {
            return danger(Emojis.WASTEBASKET).persistent {
                singleUse = true
                bindTo(DELETE_MESSAGE_BUTTON_LISTENER_NAME)

                constraints += allowedUser
                constraints += Permission.MESSAGE_MANAGE
            }
        }
    }
}
