package com.drcorchit.cards.fantasy

import com.drcorchit.cards.fantasy.html.CardPage
import com.drcorchit.cards.utils.Utils.replaceQuotes
import com.drcorchit.cards.utils.html.HasProperties
import com.drcorchit.justice.utils.StringUtils.normalize
import java.io.File

class FantasyCards(path: String, var imageRoot: String = "resources/images/fantasy_cards/cards/ChatGPT/Realistic/") {

    val cards = readFrom(path)

    companion object : HasProperties {
        val imageInput = File("resources/images/fantasy_cards_2")
        val imageOutput = File("resources/images/temporary/fantasy_cards_2")

        val nameRegex = "(?<name>.*)"
        val powerRegex = "(?<power>\\d+)"
        val costRegex = "(?<cost>\\d+)"
        val armorRegex = "(?<armor>\\d+)a"
        val statsRegex = "($armorRegex)? *($powerRegex\\/)?${costRegex}p"
        val tagsRegex = "(?<tags>.*?)"
        val abilityRegex = "(?<abilities>.*?)"
        val quoteRegex = "(?<quote>.*?)"
        val sideboardRegex = "(?<sideboard>.*?)"
        //val strategyRegex = "(?<strategy>.*)"

        val regex =
            Regex("$nameRegex: *$statsRegex *\\[$tagsRegex] *\\[$abilityRegex] *\\[$quoteRegex]( *\\[$sideboardRegex])?")

        val cardRefRegex = Regex("(?<count>\\d+)x\"(?<name>.*?)\"")

        @JvmStatic
        fun parse(str: String): FantasyCard? {
            if (str.isBlank() || str.startsWith("#")) {
                return null
            }

            try {
                val match = regex.matchEntire(str)!!.groups
                val name = match["name"]!!.value.replaceQuotes()
                val armor = match["armor"]?.value?.toInt() ?: 0
                val power = match["power"]?.value?.toInt() ?: 0
                val cost = match["cost"]!!.value.toInt()
                val tags = match["tags"]!!.value.split(",").map { it.trim() }
                val abilities = match["abilities"]!!.value.replaceQuotes().split(";")
                val quote = match["quote"]!!.value.replaceQuotes()
                val sideboard = match["sideboard"]
                    ?.let {
                        it.value.split(",").associate { entry ->
                            val parsed = cardRefRegex.matchEntire(entry.trim())
                            if (parsed != null) {
                                val count = parsed.groups["count"]?.value?.toInt() ?: 0
                                val name = parsed.groups["name"]?.value!!
                                name to count
                            } else {
                                throw IllegalArgumentException("Invalid card reference: <$entry>")
                            }
                        }
                    }
                    ?: mapOf()

                return FantasyCard(name, power, cost, armor, tags, abilities, quote, sideboard)
            } catch (e: Exception) {
                println("Error parsing line: $str")
                e.printStackTrace()
                return null
            }
        }

        val baseSet by lazy { FantasyCards("assets/txt/fantasy_cards/base_set") }
        val expac1 by lazy { FantasyCards("assets/txt/fantasy_cards/expac_1") }
        val tokens by lazy { FantasyCards("assets/txt/fantasy_cards/tokens") }

        val baseSet2 by lazy { FantasyCards("assets/txt/fantasy_cards_2/base_set", "resources/images/fantasy_cards_2") }

        val cardDict by lazy { baseSet2.cards.associate { it.name.normalize() to CardPage(it) } }

        @JvmStatic
        fun readFrom(filename: String): List<FantasyCard> {
            return File(filename).listFiles()!!
                .flatMap { file ->
                    if (file.extension.equals("txt", true)) {
                        file.readLines().mapNotNull { parse(it) }
                    } else listOf()
                }
        }

        override fun getProperty(property: String): Any? {
            return cardDict[property]?.linkTo()
        }
    }
}
