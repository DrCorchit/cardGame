package com.drcorchit.cards.fantasy.html

import com.drcorchit.cards.fantasy.html.Generator.Companion.generator
import com.drcorchit.cards.utils.html.HtmlFile
import com.drcorchit.cards.utils.html.HtmlObject
import java.io.File

object DecksToC : HtmlFile("Decks", null, File(generator.outputDir, "decks.html")) {

    override fun appendBody(): HtmlFile {
        val list1 = HtmlObject("ol").withAll(
            DeckPage.decks.map { HtmlObject("p")
                .withContent(it.linkTo())
                .withContent(" -- ${it.description}")}
        )

        append(list1)
        return this
    }
}
