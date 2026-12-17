package com.drcorchit.cards.fantasy.html

import com.drcorchit.cards.fantasy.Keyword
import com.drcorchit.cards.fantasy.html.Generator.Companion.generator
import com.drcorchit.cards.utils.html.HtmlFile
import com.drcorchit.cards.utils.html.HtmlObject
import com.drcorchit.justice.utils.StringUtils.normalize
import java.io.File

object Glossary : HtmlFile("Glossary", "glossary.html") {

    val keywordTerms = Keyword.keywordsList.sortedBy { it.name }

    val strategyTerms =
        listOf(
            "Bleeding",
            "Brick",
            "Card Advantage",
            "Carryover",
            "Consistency",
            "Control",
            "Dry Pass",
            "Engine",
            "First Say",
            "Greed",
            "Last Say",
            "Pointslam",
            "Proactivity",
            "Provision Cost",
            "Reach",
            "Reactivity",
            "Round Control",
            "Standard Removal",
            "Tall Punish",
            "Tempo",
            "Tempo Pass",
            "Thinning",
            "Trading Up",
            "Tutor",
            "Win Condition",
            "Winning on Even"
        )

    val terms: Map<String, HtmlObject>

    fun getGlossaryLink(link: String, text: String = link): HtmlObject {
        return HtmlObject("a").withAttribute("href", "/glossary.html#${link.normalize()}").withContent(text)
    }

    init {
        val keywords = Keyword.keywordsDictionary.entries.associate { it.key to getGlossaryLink(it.value.name, it.key) }
        val lingo = strategyTerms.associate { it.normalize() to getGlossaryLink(it.lowercase()) }
        terms = keywords + lingo
    }

    override fun appendBody(): HtmlFile {
        appendElement("h3", "Keywords")
        appendElement("p", "Here is an exhaustive list of all official keywords used by the game.")
        keywordTerms.forEach { keyword ->
            append(HtmlObject("h5").withAttribute("id", keyword.name.normalize()).withContent(keyword.name))
            keyword.glossary?.let { appendElement("p", it) }
            keyword.helptext?.let {
                appendElement("p", "Official helptext: ")
                appendElement("pre", it)
            }
        }

        appendElement("h3", "Strategy Terms")
        appendElement(
            "p",
            "These terms are not official terms used by card abilities, but are used by experienced players to describe gameplay patterns. Learning these concepts is key to understanding and mastering the game."
        )
        strategyTerms.forEach { term ->
            val norm = term.normalize()
            append(HtmlObject("h5").withAttribute("id", norm).withContent(term))
            val file = File(generator.inputDir, "glossary/$norm.html")
            append(file.readText())
        }

        return this
    }

    override fun getProperty(property: String): Any? {
        return terms.getOrElse(property) {
            super.getProperty(property)
        }
    }
}
