package com.drcorchit.cards.fantasy.html

import com.drcorchit.cards.Main
import com.drcorchit.cards.fantasy.City
import com.drcorchit.cards.fantasy.html.Generator.Companion.generator
import com.drcorchit.cards.utils.html.HtmlFile
import com.drcorchit.cards.utils.html.HtmlObject
import com.drcorchit.justice.utils.StringUtils.normalize
import java.io.File

class CardDatabase(val faction: City) :
    HtmlFile(
        "${faction.adjective} Cards",
        null,
        File(generator.outputDir, "database/${faction.name.normalize()}.html")
    ) {

    val cards = Main.cardPages.values.filter { it.card.city == faction }

    override fun appendBody(): HtmlFile {
        body.withContent(HtmlObject("h2").withContent("Click a card for more information."))
        cards.filter {
                !it.card.isToken
            }
            .groupBy {
                it.card.rarity
            }
            .mapValues { (_, list) ->
                list.sortedBy { it.card.name }.map { it.generateDatabaseEntry() }
            }.toSortedMap()
            .forEach { (rarity, cards) ->
                val flex = HtmlObject("div").withStyle("display:flex; flex-wrap:wrap; justify-content: space-around;")

                cards.forEach { card -> flex.withContent(card) }

                body.withContent(HtmlObject("h4").withContent("$rarity Cards"))
                body.withContent(flex)
            }
        return this
    }
}
