package com.drcorchit.cards.fantasy

import com.drcorchit.justice.utils.json.JsonUtils

data class Keyword(
    val id: Int,
    val name: String,
    val helptext: String?,
    val glossary: String?,
    val synonyms: Set<String>
) {
    companion object {
        var count = 0
        val keywordsList = JsonUtils.parseFromFile("assets/json/keywords.json")!!
            .first.asJsonArray
            .map { it.asJsonObject }
            .map { it ->
                val id = count++
                val name = it["name"].asString
                val description = it["helptext"]?.asString
                val glossary = it["glossary"]?.asString
                val synonyms = it["synonyms"]?.asJsonArray?.map { it.asString }?.toSet() ?: setOf()
                Keyword(id, name, description, glossary, synonyms)
            }

        val keywordsDictionary = mutableMapOf<String, Keyword>()

        init {
            keywordsList.forEach { keyword ->
                keywordsDictionary.putIfAbsent(keyword.name.lowercase(), keyword)
                keyword.synonyms.forEach { syn -> keywordsDictionary.putIfAbsent(syn.lowercase(), keyword) }
            }
        }

        fun lookupKeyword(keyword: String): Keyword? {
            return keywordsDictionary[keyword.lowercase()]
        }
    }
}
