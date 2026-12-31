package com.drcorchit.cards.fantasy

import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.utils.ScreenUtils
import com.drcorchit.cards.Main.Companion.BORDER
import com.drcorchit.cards.Main.Companion.H
import com.drcorchit.cards.Main.Companion.IMAGE_H
import com.drcorchit.cards.Main.Companion.IMAGE_W
import com.drcorchit.cards.Main.Companion.W
import com.drcorchit.cards.fantasy.FantasyCards.Companion.imageInput
import com.drcorchit.cards.fantasy.FantasyCards.Companion.imageOutput
import com.drcorchit.cards.fantasy.Rarity.Companion.findRarity
import com.drcorchit.cards.graphics.*
import com.drcorchit.cards.graphics.Textures.asSprite
import com.drcorchit.cards.graphics.Draw.batch
import com.drcorchit.justice.utils.StringUtils.normalize
import com.drcorchit.justice.utils.json.JsonUtils.toJsonArray
import com.drcorchit.justice.utils.math.Compass
import com.drcorchit.justice.utils.math.MathUtils
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

abstract class FantasyCard(
    override val name: String,
    val power: Int,
    val cost: Int,
    val armor: Int,
    val tags: List<String>,
    val abilities: List<String>,
    val quote: String,
    val extraCards: Map<String, Int> = mapOf()
) : Drawable {
    val type = if (tags.contains("Tactic")) {
        CardType.Tactic
    } else if (tags.contains("Equipment")) {
        CardType.Equipment
    } else if (tags.contains("Emplacement")) {
        CardType.Emplacement
    } else if (power > 0) {
        CardType.Unit
    } else {
        throw Exception("Unknown card type: $this")
    }

    val toughness = power + armor

    val city = City.findCity(tags)
    val hasCity = (city != City.unaffiliated)

    val faction: Faction = city
    val rarity = findRarity(tags)

    val isToken = tags.contains("Token")
    val tagsText = run {
        val miscTags = tags.toSet()
            .subtract(Rarity.entries.map { it.name }.toSet())
            .subtract(setOf(city.name))
            .subtract(setOf("Unit", "Tactic", "Equipment", "Emplacement"))
            .subtract(Race.entries.map { it.name }.toSet())

        val race = Race.detectRacialTag(tags, type)

        val prefix = if (hasCity) "$rarity ${city.adjective} $race" else "$rarity $race"
        val suffix = miscTags.joinToString(", ")
        if (miscTags.isEmpty()) prefix else "$prefix — $suffix"
    }

    val abilityText = abilities
        .joinToString("\n") { it.trim() }
        .replace("#", "\n > ")

    val abilityTextHandler by lazy { AbilityTextHandler(abilityText, Keyword.keywordsDictionary) }

    val keywords = abilities
        .flatMap { it.split(Regex("[ #]")) }
        .map { it.normalize() }
        .mapNotNull { Keyword.keywordsDictionary[it] }
        .filter { it.helptext != null }
        .distinct()

    val keywordText = keywords.joinToString("\n") { "${it.name}: ${it.helptext}" }

    val pngImage = File("$imageInput/${city.name}/${name.normalize()}.png")
    val jpgImage = File("$imageInput/${city.name}/${name.normalize()}.jpg")
    val hasImage get() = pngImage.exists() || jpgImage.exists()
    var image: AnimatedSprite? = null

    abstract val overlap: Float

    override val outputLocation = "$imageOutput/${city.name.normalize()}/${name.normalize()}"

    override val multiplicity = if (isToken) 6 else if (rarity == Rarity.Common) 2 else 1

    constructor(json: JsonObject) : this(
        json["name"].asString,
        json["power"]?.asInt ?: 0,
        json["cost"].asInt,
        json["armor"]?.asInt ?: 0,
        json.getAsJsonArray("tags").map { it.asString },
        loadAbility(json),
        json["quote"].asString,
        json.getAsJsonObject("extraCards")?.entrySet()?.associate { it.key to it.value.asInt } ?: mapOf(),
    )

    fun serialize(): JsonObject {
        val output = JsonObject()
        output.addProperty("name", name)
        if (power > 0) {
            output.addProperty("power", power)
        }
        output.addProperty("cost", cost)
        output.add("tags", tags.map { JsonPrimitive(it) }.toJsonArray())
        output.add("ability", abilities.map { JsonPrimitive(it) }.toJsonArray())
        output.addProperty("quote", quote)
        return output
    }

    companion object {
        @JvmStatic
        fun List<FantasyCard>.saveTo(file: String) {
            val output = this.joinToString("\n")
            File(file).writeText(output)
        }

        @JvmStatic
        fun loadAbility(json: JsonObject): List<String> {
            val ability = json["ability"]

            return if (ability == null) {
                listOf()
            } else if (ability.isJsonArray) {
                ability.asJsonArray.map { it.asString }
            } else if (ability.isJsonPrimitive) {
                listOf(ability.asString)
            } else {
                throw IllegalArgumentException("Cannot deserialize ability text: $ability")
            }
        }
    }

    override fun toString(): String {
        val statsStr = if (power > 0) "$power/${cost}p" else "${cost}p"
        val tagsStr = tags.joinToString(", ")
        val abilitiesStr = abilities.joinToString("; ")
        return "$name: $statsStr [$tagsStr] [$abilitiesStr] [$quote]"
    }

    override fun equals(other: Any?): Boolean {
        if (other is FantasyCard) {
            return name == other.name
        }
        return false
    }

    override fun hashCode(): Int {
        return name.hashCode()
    }

    override fun updateGraphic(): AnimatedSprite? {
        val texture = if (pngImage.exists()) Texture(FileHandle(pngImage), true)
        else if (jpgImage.exists()) Texture(FileHandle(jpgImage), true)
        else null

        if (texture == null) {
            println("Could not load $pngImage or $jpgImage")
        } else {
            texture.setFilter(Texture.TextureFilter.MipMap, Texture.TextureFilter.MipMap)
            image = texture.asSprite().setOffset(Compass.NORTH)
        }
        return image
    }
}
