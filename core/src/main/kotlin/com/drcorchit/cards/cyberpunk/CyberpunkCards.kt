package com.drcorchit.cards.cyberpunk

import com.drcorchit.cards.utils.Utils.replaceQuotes
import java.io.File

class CyberpunkCards(path: String) {
    val cards: List<CyberpunkCard> = readFrom(path)

    companion object {
        val nameRegex = "(?<name>.+)"
        val categoryRegex = "(?<category>\\w+)"
        val costRegex = "(?<cost>\\d+)"
        val countRegex = "(?<count>\\d+)"
        val statsRegex = "(?<rizz>\\d)(?<chic>\\d)(?<glam>\\d)(?<pizzazz>\\d)"
        val effectRegex = "(?<effect>.+)"

        val regex =
            Regex("$nameRegex: $categoryRegex $costRegex\\$ ${countRegex}x $statsRegex( \\| $effectRegex)?")

        @JvmStatic
        fun parse(str: String): CyberpunkCard? {
            if (str.isBlank() || str.startsWith("#")) {
                return null
            }

            try {
                val match = regex.matchEntire(str)!!.groups
                val name = match["name"]!!.value.replaceQuotes()
                val category = match["category"]!!.value.let { Category.valueOf(it) }
                val cost = match["cost"]!!.value.toInt()
                val count = match["count"]!!.value.toInt()
                val rizz = match["rizz"]!!.value.toInt()
                val chic = match["chic"]!!.value.toInt()
                val glam = match["glam"]!!.value.toInt()
                val pizzazz = match["pizzazz"]!!.value.toInt()
                val effect = match["effect"]?.value

                return CyberpunkCard(name, category, cost, count, rizz, chic, glam, pizzazz, effect)
            } catch (e: Exception) {
                println("Error parsing line: $str")
                e.printStackTrace()
                return null
            }
        }

        val baseSetv1 by lazy { CyberpunkCards("assets/txt/cyberpunk_cards/fashion/base_set_v1.txt") }
        val baseSetv2 by lazy { CyberpunkCards("assets/txt/cyberpunk_cards/fashion/base_set_v2.txt") }

        @JvmStatic
        fun readFrom(filename: String): List<CyberpunkCard> {
            return File(filename).let { file ->
                    if (file.extension.equals("txt", true)) {
                        file.readLines().mapNotNull { parse(it) }
                    } else listOf()
                }
        }
    }
}
