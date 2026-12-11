package com.drcorchit.cards.fantasy.html

import com.drcorchit.cards.fantasy.FantasyCard
import com.drcorchit.cards.fantasy.html.Generator.Companion.generator
import com.drcorchit.cards.utils.html.HtmlContent
import com.drcorchit.cards.utils.html.HtmlFile
import com.drcorchit.cards.utils.html.HtmlObject
import com.drcorchit.cards.utils.html.Navigation
import com.drcorchit.justice.utils.StringUtils.normalize
import java.io.File
import java.util.TreeMap

class CardPage(val card: FantasyCard) :
    HtmlFile(card.name, null, File(generator.outputDir, "cards/${card.name.normalize()}.html")) {
    val normalized = card.name.normalize()
    val imageLink = "/images/cards/${card.city.name}/$normalized.png"
    val dbLink = "/database/${card.city.name.normalize()}.html"
    override val scripts = listOf("clipboard.js")

    override fun appendBody(): HtmlFile {
        val img = HtmlObject(
            "img", TreeMap(
                mapOf(
                    "src" to imageLink,
                    "alt" to card.name,
                    "id" to normalized,
                    "class" to "cardImage"
                )
            )
        )

        val text = HtmlObject("div")
            .withStyle("display: flex; flex-direction: column; justify-content:space-evenly; ")
            .withContent(
                HtmlObject("div")
                    .withContent(HtmlObject("p").withContent("Name: ${card.name}"))
                    .withContent(HtmlObject("p").withContent("Faction: ${card.city.name}"))
                    .withContent(HtmlObject("p").withContent("Type: ${card.type}"))
                    .withContent(HtmlObject("p").withContent("Tags: ${card.tags.joinToString(", ")}"))
                    .withContent(HtmlObject("p").withContent("Provision Cost: ${card.cost}"))
                    .withContent(HtmlObject("p").withContent("Flavor Text: ${card.quote}"))
            )

        val insightsFile = File("resources/html/input/card_insights/$normalized.html")

        val insights = HtmlContent()
        if (insightsFile.exists()) {
            insights.withContent(insightsFile.readText())
        } else {
            insights.withContent(HtmlObject("p").withContent("No insights are available for this card."))
        }

        val flexDiv = HtmlObject("div")
            .withStyle("display: flex;")
            .withContent(img)
            .withContent(text)

        val navText = "Back to ${card.city.name} faction cards"
        val nav = Navigation(navText to dbLink)

        return append(nav).append(flexDiv).append(insights)
    }

    fun generateDatabaseEntry(): HtmlObject {
        val img = HtmlObject(
            "img", TreeMap(
                mapOf(
                    "src" to imageLink,
                    "alt" to card.name,
                    "id" to normalized,
                    "class" to "databaseImage"
                )
            )
        )

        return linkTo("").withContent(img)
    }
}
