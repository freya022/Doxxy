package dev.freya02.doxxy.bot.commands.slash

import dev.freya02.jda.emojis.unicode.Emojis
import io.github.freya022.botcommands.api.components.Buttons
import io.github.freya022.botcommands.api.components.Components
import io.github.freya022.botcommands.api.components.MenuActionItem
import io.github.freya022.botcommands.api.components.MenuActionItems
import io.github.freya022.botcommands.api.components.annotations.JDAButtonListener
import io.github.freya022.botcommands.api.components.annotations.JDAMenuActionItemListener
import io.github.freya022.botcommands.api.components.builder.BaseComponentBuilder
import io.github.freya022.botcommands.api.components.builder.bindWith
import io.github.freya022.botcommands.api.components.event.ButtonEvent
import io.github.freya022.botcommands.api.components.event.MenuActionItemEvent
import io.github.freya022.botcommands.api.core.annotations.Handler
import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.components.buttons.Button
import net.dv8tion.jda.api.entities.UserSnowflake
import net.dv8tion.jda.api.events.interaction.component.GenericComponentInteractionCreateEvent

@Handler
class DeleteButtonListener(
    private val components: Components,
) {
    @JDAButtonListener
    suspend fun onDeleteMessageClick(event: ButtonEvent) = onDeleteMessage(event)

    @JDAMenuActionItemListener
    suspend fun onDeleteMessageAction(event: MenuActionItemEvent) = onDeleteMessage(event)

    private suspend fun onDeleteMessage(event: GenericComponentInteractionCreateEvent) {
        event.deferEdit().queue()
        event.hook.deleteOriginal().queue()
        components.deleteRows(event.message.components)
    }

    companion object {
        suspend fun Buttons.messageDelete(allowedUser: UserSnowflake): Button {
            return danger(Emojis.WASTEBASKET).persistent {
                configureConstraints(allowedUser)

                bindWith(DeleteButtonListener::onDeleteMessageClick)
            }
        }

        suspend fun MenuActionItems.messageDelete(allowedUser: UserSnowflake): MenuActionItem {
            return ofDanger("Delete", Emojis.WASTEBASKET).persistent {
                configureConstraints(allowedUser)

                bindWith(DeleteButtonListener::onDeleteMessageAction)
            }
        }

        private fun BaseComponentBuilder<*>.configureConstraints(allowedUser: UserSnowflake) {
            singleUse = true

            constraints += allowedUser
            constraints += Permission.MESSAGE_MANAGE
        }
    }
}
