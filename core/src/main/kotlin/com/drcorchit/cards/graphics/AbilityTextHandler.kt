package com.drcorchit.cards.graphics

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.drcorchit.cards.fantasy.FantasyCardV2
import com.drcorchit.cards.fantasy.Keyword
import com.drcorchit.cards.graphics.Textures.asSprite
import com.drcorchit.justice.utils.StringUtils.normalize
import com.drcorchit.justice.utils.math.Compass

class AbilityTextHandler(
    val text: String,
    val keywords: Map<String, Keyword>,
    val abilityColor: Color = defaultAbilityColor,
    val keywordColor: Color = defaultKeywordColor,
    val abilityFont: BitmapFont = Fonts.newFonts.abilityFont,
    val keywordFont: BitmapFont = Fonts.newFonts.keywordFont,
    val sequenceSpace: Float = 2f,
    val spaceWidth: Float = 7f,
    val lineHeight: Float = 32f
) {
    private val spriteSize = lineHeight - 4

    private val spriteVoff = lineHeight - 10
    private val lines = text.split("\n").mapNotNull { makeLine(it) }

    fun calculateHeight(width: Float): Float {
        return lines.sumOf { it.calculateHeight(width).toDouble() }.toFloat()
    }

    fun render(x: Float, y: Float, width: Float) {
        var posY = y

        lines.forEach {
            posY = it.render(x, posY, width)
        }
    }

    private fun makeLine(string: String): Line? {
        return if (string.isBlank()) null else Line(string.trim())
    }

    inner class Line(text: String) {
        val words = wordSplit2.split(text).map { Sequence(it) }

        fun calculateHeight(width: Float): Float {
            var posX = 0f
            var height = 0f

            words.forEach {
                val remainWidth = width - posX
                if (it.width > remainWidth && it.width < width) {
                    //word wrap
                    posX = 0f
                    height += lineHeight
                }

                posX += it.width + 2f
            }
            return height + lineHeight
        }

        fun render(x: Float, y: Float, width: Float): Float {
            var posX = x
            var posY = y

            words.forEach {
                val remainWidth = width - (posX - x)
                if (it.width > remainWidth && it.width < width) {
                    //word wrap
                    posX = x
                    posY -= lineHeight
                }

                //Draw.drawRectangle(posX, posY - lineHeight, it.width, 10f, Color.RED)
                it.render(posX, posY)
                posX += it.width + spaceWidth
            }
            return posY - lineHeight
        }

        override fun toString(): String {
            return "Line(${words.joinToString { it.text }})"
        }
    }

    inner class Sequence(val text: String) {
        val words = text.split(sequenceSplit).mapNotNull { makeWord(it) }

        val width = words.sumOf { it.width.toInt() } + ((words.size - 1) * sequenceSpace).toInt()

        private fun makeWord(string: String): Word? {
            val trimmed = string.trim()
            val normalized = trimmed.normalize()
            if (string.isEmpty()) return null
            if (sprites[normalized] != null) return SpriteWord(trimmed)
            if (keywords[normalized] != null) return KeywordWord(trimmed)
            return TextWord(trimmed)
        }

        fun render(x: Float, y: Float) {
            var cursorX = x
            words.forEach {
                it.render(cursorX, y)
                cursorX += it.width + sequenceSpace
            }
        }
    }

    abstract class Word(val text: String) {
        abstract val width: Float

        abstract fun render(x: Float, y: Float)

        override fun toString(): String {
            return "Word($text)"
        }
    }

    inner class KeywordWord(text: String) : Word(text) {
        override val width = Draw.calculateDimensions(keywordFont, text, 10000f).first
        override fun render(x: Float, y: Float) {
            Draw.drawText(x, y, keywordFont, text, 10000f, Compass.SOUTHEAST, keywordColor)
        }
    }

    inner class TextWord(text: String) : Word(text) {
        override val width = Draw.calculateDimensions(abilityFont, text, 10000f).first
        override fun render(x: Float, y: Float) {
            Draw.drawText(x, y, abilityFont, text, 10000f, Compass.SOUTHEAST, abilityColor)
        }
    }

    inner class SpriteWord(text: String) : Word(text) {
        val sprite: AnimatedSprite = sprites[text.normalize()]!!

        override val width = spriteSize

        override fun render(x: Float, y: Float) {
            sprite.draw(Draw.batch, x, y - spriteVoff, spriteSize, spriteSize)
        }
    }

    companion object {
        val sequenceSplit = Regex("\\b")
        val wordSplit2 = Regex("(?= )")

        val defaultAbilityColor = Color.valueOf("#603000ff")
        val defaultKeywordColor = Color.valueOf("#502800ff")

        val airSpr = Textures.air.asSprite()
        val darkSpr = Textures.dark.asSprite()
        val earthSpr = Textures.earth.asSprite()
        val fireSpr = Textures.fire.asSprite()
        val lightSpr = Textures.light.asSprite()
        val waterSpr = Textures.water.asSprite()

        val sprites = mapOf(
            "air_mana" to airSpr,
            "dark_mana" to darkSpr,
            "earth_mana" to earthSpr,
            "fire_mana" to fireSpr,
            "light_mana" to lightSpr,
            "water_mana" to waterSpr,
        )
    }
}
