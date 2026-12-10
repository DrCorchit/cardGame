package com.drcorchit.cards.fantasy.html

import com.drcorchit.cards.fantasy.FantasyCard
import com.drcorchit.cards.utils.html.HtmlFile
import com.drcorchit.cards.utils.html.HtmlObject
import com.drcorchit.cards.utils.html.Navigation
import com.drcorchit.justice.utils.StringUtils.normalize
import java.io.File
import java.util.TreeMap

class CardPage(val card: FantasyCard) :
    HtmlFile(card.name, null, File("resources/html/output/cards/${card.name.normalize()}.html")) {
    val normalized = card.name.normalize()
    val imageLink = "/images/cards/${card.city.name}/$normalized.png"
    val dbLink = "/database/${card.city.name.normalize()}.html"

    init {
        val img = HtmlObject("img", TreeMap(mapOf(
            "src" to imageLink,
            "alt" to card.name,
            "id" to normalized,
            "class" to "cardImage"
        )))

        val textFile = File("resources/html/input/card_insights/$normalized.html")

        val text = HtmlObject("p")
        if (textFile.exists()) {
            text.withContent(textFile.readText())
        } else {
            text.withContent("No insights are available for this card.")
        }

        val flexDiv = HtmlObject("div")
            .withStyle("display: flex;")
            .withContent(img)
            .withContent(text)

        val navText = "Back to ${card.city.name} faction cards"

        appendHeader()
        append(Navigation(navText to dbLink))
        append(flexDiv)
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
