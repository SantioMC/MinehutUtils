package me.santio.minehututils.helpcenter

import io.github.furstenheim.CodeBlockStyle
import io.github.furstenheim.CopyDown
import io.github.furstenheim.HeadingStyle
import io.github.furstenheim.OptionsBuilder
import org.jsoup.Jsoup

object MarkdownConverter {

    private val copyDown = CopyDown(
        OptionsBuilder.anOptions()
            .withBulletListMaker("-")
            .withHr("")
            .withHeadingStyle(HeadingStyle.ATX)
            .withCodeBlockStyle(CodeBlockStyle.FENCED)
            .build()
    )

    fun generate(html: String): String {
        val body = Jsoup.parseBodyFragment(html).body()

        body.select("img, script, iframe").remove()
        body.select("h4, h5, h6, li h1, li h2, li h3").tagName("b").wrap("<p></p>")
        body.select("a:not([href^=http])").unwrap()
        body.select("pre").forEach { it.html("<code>${it.html()}</code>") }
        body.select("table, svg").tagName("pre")
            .html("<code>Please click the 'View Article' below to view this content.</code>")

        return copyDown.convert(body.html())
            .replace(Regex("(?ms)(^```$.*?^```$)|\n\n+")) { it.groupValues[1].ifEmpty { "\n" } }
    }

}
