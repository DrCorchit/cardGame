package com.drcorchit.cards.fantasy.html

import com.drcorchit.cards.utils.html.HtmlFile
import com.drcorchit.cards.utils.html.HtmlObject
import com.drcorchit.justice.utils.StringUtils.normalize
import java.io.File

object Glossary : HtmlFile("Glossary", "glossary") {

    //val glossaryEntries = File("resources/html/input/glossary").listFiles { it.extension == "html" }
    val glossaryBlurbFile = File("resources/html/input/glossary.html")

    val glossaryEntries =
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

    init {
        glossaryEntries.forEach { addSubsection(it) }
    }

    val subsectionMap = subsections.associate { it.link to it.linkTo() }

    init {
        println(subsectionMap)
    }

    override fun appendBody(): HtmlFile {
        append(glossaryBlurbFile.readText())
        subsections.forEach { appendSubsection(it) }
        return this
    }

    override fun getProperty(property: String): Any? {
        return if (subsectionMap.containsKey(property)) {
            subsectionMap[property]
        } else {
            super.getProperty(property)
        }
    }

}
