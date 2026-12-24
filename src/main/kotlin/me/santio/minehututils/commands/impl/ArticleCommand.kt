package me.santio.minehututils.commands.impl

import com.google.auto.service.AutoService
import dev.minn.jda.ktx.events.listener
import dev.minn.jda.ktx.interactions.commands.Command
import dev.minn.jda.ktx.interactions.commands.Option
import me.santio.minehututils.commands.SlashCommand
import me.santio.minehututils.factories.EmbedFactory
import me.santio.minehututils.helpcenter.MarkdownConverter
import me.santio.minehututils.helpcenter.Zendesk
import me.santio.minehututils.helpcenter.models.ZendeskArticle
import net.dv8tion.jda.api.JDA
import net.dv8tion.jda.api.components.actionrow.ActionRow
import net.dv8tion.jda.api.components.buttons.Button
import net.dv8tion.jda.api.components.container.Container
import net.dv8tion.jda.api.components.selections.SelectMenu
import net.dv8tion.jda.api.components.selections.SelectOption
import net.dv8tion.jda.api.components.selections.StringSelectMenu
import net.dv8tion.jda.api.components.separator.Separator
import net.dv8tion.jda.api.components.textdisplay.TextDisplay
import net.dv8tion.jda.api.entities.User
import net.dv8tion.jda.api.entities.emoji.Emoji
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent
import net.dv8tion.jda.api.interactions.InteractionContextType
import net.dv8tion.jda.api.interactions.commands.Command.Choice
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.OptionData

@AutoService(SlashCommand::class)
class ArticleCommand : SlashCommand {

    private companion object {
        const val ARTICLE_EMBED_PREVIEW_LENGTH = 1300
    }

    override fun getData(): CommandData {
        return Command("article", "Search articles in the help center") {
            setContexts(InteractionContextType.GUILD)

            addOptions(
                Option<String>("query", "Search query", true, autocomplete = true),
                Option<User>("user", "The user you're replying to. This user will be mentioned in the Message.")
            )
        }
    }

    override suspend fun execute(event: SlashCommandInteractionEvent) {
        val query = event.getOption("query")?.asString?.ifBlank { null } ?: error("No query was provided")

        val articles = Zendesk.searchArticles(query)
        if (articles.isEmpty()) error("No article found!")

        val results = articles.take(SelectMenu.OPTIONS_MAX_AMOUNT).map {
            SelectOption.of(it.title.take(SelectOption.LABEL_MAX_LENGTH), it.id.toString())
                .withEmoji(Emoji.fromUnicode("📖"))
        }

        val mention = event.getOption("user")?.asUser?.id
        event.replyComponents(generateMessage(results, articles.first(), event.user.id, mention))
            .useComponentsV2()
            .setAllowedMentions(emptyList())
            .mentionUsers(listOfNotNull(mention))
            .queue()
    }

    override suspend fun setup(bot: JDA) {
        bot.listener<StringSelectInteractionEvent> {
            if (!it.componentId.startsWith("minehut:article:")) return@listener

            val ids = it.componentId.removePrefix("minehut:article:").split(":")
            if (it.user.id != ids[0]) {
                it.replyEmbeds(
                    EmbedFactory.error(
                        "Only the person who executed this command can select a different result",
                        it.guild
                    ).build()
                )
                    .setEphemeral(true).queue()
                return@listener
            }

            it.deferEdit().queue()

            val article = runCatching { Zendesk.getArticle(it.values.first()) }.getOrNull()
            if (article == null) {
                it.hook.sendMessageEmbeds(EmbedFactory.error("This article could not be loaded!", it.guild).build())
                    .setEphemeral(true).queue()
                return@listener
            }

            it.hook.editOriginalComponents(generateMessage(it.component.options, article, ids[0], ids.getOrNull(1)))
                .useComponentsV2()
                .setAllowedMentions(emptyList())
                .mentionUsers(ids.drop(1))
                .queue()
        }
    }

    override val filtersChoices = true

    override suspend fun autoComplete(event: CommandAutoCompleteInteractionEvent): List<Choice> {
        val query = event.focusedOption.value

        val titles = if (query.isBlank()) Zendesk.getArticles(OptionData.MAX_CHOICES).map { it.title }
        else Zendesk.getArticleSuggestions(query).map { it.title }

        return titles.map { it.take(OptionData.MAX_CHOICE_NAME_LENGTH) }.map { Choice(it, it) }
    }

    private fun generateMessage(
        results: List<SelectOption>,
        article: ZendeskArticle,
        userId: String,
        mention: String?
    ): Container {
        var string = MarkdownConverter.generate(article.body.orEmpty())
        val shorten = string.length > ARTICLE_EMBED_PREVIEW_LENGTH
        if (shorten) {
            string = string.take(ARTICLE_EMBED_PREVIEW_LENGTH).replace(Regex("\n+[^\n]*$"), "")
        }

        return Container.of(
            listOfNotNull(
                mention?.let { TextDisplay.of("<@$it> this article from our help center might help you:") },
                mention?.let { Separator.createInvisible(Separator.Spacing.SMALL) },
                TextDisplay.of("# ${article.title}\n$string"),
                Separator.createDivider(Separator.Spacing.SMALL),
                ActionRow.of(
                    StringSelectMenu.create(listOfNotNull("minehut:article", userId, mention).joinToString(":"))
                        .addOptions(results)
                        .setDefaultValues(article.id.toString())
                        .build()
                ),
                Separator.createDivider(Separator.Spacing.SMALL),
                TextDisplay.of("-# This is only a short preview of the article, Click 'View Article' to read more.")
                    .takeIf { shorten },
                ActionRow.of(Button.link(article.htmlUrl, "View Article"))
            )
        )
    }

}
