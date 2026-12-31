package com.drcorchit.cards.fantasy

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.ScreenUtils
import com.drcorchit.cards.Main.Companion.BORDER
import com.drcorchit.cards.Main.Companion.H
import com.drcorchit.cards.Main.Companion.IMAGE_H
import com.drcorchit.cards.Main.Companion.IMAGE_W
import com.drcorchit.cards.Main.Companion.W
import com.drcorchit.cards.graphics.Draw
import com.drcorchit.cards.graphics.Draw.batch
import com.drcorchit.cards.graphics.Fonts
import com.drcorchit.cards.graphics.Textures
import com.drcorchit.cards.graphics.Textures.asSprite
import com.drcorchit.justice.utils.math.Compass
import com.drcorchit.justice.utils.math.MathUtils
import kotlin.math.max
import kotlin.math.roundToInt

class FantasyCardV1(
    name: String,
    power: Int,
    cost: Int,
    armor: Int,
    tags: List<String>,
    abilities: List<String>,
    quote: String,
    extraCards: Map<String, Int> = mapOf()
) : FantasyCard(name, power, cost, armor, tags, abilities, quote, extraCards) {

    companion object {
        val textColor = Color.valueOf("#603000ff")
        val keywordHelpColor = Color.valueOf("#806040ff") //was 405060

        val brushStroke by lazy { Textures.brushStroke.asSprite().setOffset(Compass.CENTER) }
        val tray by lazy { Textures.tray.asSprite().setOffset(Compass.SOUTH) }
        val armorBack by lazy { Textures.armorBack.asSprite().setOffset(Compass.CENTER) }
        val costBack by lazy { Textures.costBack.asSprite().setOffset(200f, 150f) }
        val line by lazy { Textures.line.asSprite().setOffset(Compass.CENTER) }
        val border by lazy { Textures.frameBack.asSprite() }

        val scale by lazy { W / tray.getFrames().width }
        val trayHeight by lazy { tray.getFrames().height * scale }

        val imageX = BORDER + W / 2
        val imageY = (H + BORDER - 10f).roundToInt().toFloat()
        val imageW = W
        val imageH by lazy { H + 10 - trayHeight }

        val midWidth = IMAGE_W / 2f
        //val midHeight = tray.getFrames().height - 22f

        val diamondW = 80f
        val diamondH = 2 * diamondW
        val diamondOffsetX = 80f + BORDER
        val diamondOffsetY = 120f - BORDER
        val starSize = 48f

        val costBackSize = 150f
        val costBackOffset = 80f
        val costX = W + BORDER - costBackOffset
        val costY = BORDER + costBackOffset

        //8x10 aspect ratio preferred
        val armorBackW = 72f
        val armorBackH = 90f
        val armorX = BORDER + costBackOffset
        val armorY = BORDER + costBackOffset

        val strokeY by lazy { trayHeight + BORDER - 80 }
        val strokeH = 120f
        val strokeMargin = 200f
        val strokeMinW = 200f
        val strokeMaxW = W - 50f

        val abilityTextX = BORDER + 30f
        val abilityTextY by lazy { strokeY - 60 }
        val abilityTextW = W - 60f

        val lineY = 116f + BORDER
        val quoteTextX = midWidth
        val quoteTextY = (lineY + 20 + BORDER) / 2
        val quoteTextW = W - 350f

        val keywordTextX = abilityTextX
        val keywordTextY = lineY + 13
        val keywordTextNoQuoteY = BORDER + 35f
        val keywordTextQuoteW = abilityTextW - 30
        val keywordTextNoQuoteW = abilityTextW - 150f
        val totalAbilityTextH by lazy { abilityTextY - keywordTextY }
    }

    val abilityTextH by lazy { abilityTextHandler.calculateHeight(abilityTextW) }

    val compactKeywordTextArea = !(quote.isBlank() && armor == 0)

    val keywordTextW = if (compactKeywordTextArea) {
        keywordTextQuoteW
    } else {
        keywordTextNoQuoteW
    }
    val keywordTextH by lazy {
        Draw.calculateDimensions(
            Fonts.oldFonts.keywordHelpFont,
            keywordText,
            keywordTextW
        ).second
    }

    val keywordTextY = if (compactKeywordTextArea) Companion.keywordTextY else keywordTextNoQuoteY

    override val overlap = totalAbilityTextH - (keywordTextH + abilityTextH)

    override fun draw() {
        ScreenUtils.clear(Color.BLACK)
        //Draw card art
        val image = this.image
        if (image != null) {
            Draw.drawCardImage(image, imageX, imageY, imageW, imageH)
        }

        Draw.drawRectangle(0f, 0f, IMAGE_W.toFloat(), BORDER, Color.BLACK)
        Draw.drawRectangle(0f, H + BORDER, IMAGE_W.toFloat(), IMAGE_H.toFloat(), Color.BLACK)
        Draw.drawRectangle(0f, 0f, BORDER, IMAGE_H.toFloat(), Color.BLACK)
        Draw.drawRectangle(W + BORDER, 0f, IMAGE_W.toFloat(), IMAGE_H.toFloat(), Color.BLACK)

        //Draw border and ability text tray

        tray.draw(batch, midWidth, BORDER, W, trayHeight)
        border.draw(batch, BORDER, BORDER, W, H)
        rarity.image.draw(batch, BORDER, BORDER, W, H)

        //Power diamond
        val diamond = faction.image
        diamond.draw(batch, diamondOffsetX, H - diamondOffsetY, diamondW, diamondH)
        if (power == 0) {
            type.image!!.draw(batch, diamondOffsetX, H - diamondOffsetY, starSize, starSize)
        } else if (type == CardType.Unit) {
            Draw.drawText(
                diamondOffsetX,
                H - diamondOffsetY + 5,
                Fonts.oldFonts.numberFont,
                power.toString(),
                100f,
                Compass.CENTER,
                Color.WHITE
            )
        } else {
            val y = H - diamondOffsetY
            Draw.drawText(
                diamondOffsetX,
                y + 28,
                Fonts.oldFonts.numberFontXS,
                power.toString(),
                100f,
                Compass.CENTER,
                Color.WHITE
            )
            type.image!!.draw(batch, diamondOffsetX + 3, y - 18, starSize, starSize)
        }

        //Armor
        if (armor > 0) {
            armorBack.draw(batch, armorX, armorY, armorBackW, armorBackH)
            Draw.drawText(
                armorX, armorY + 2,
                Fonts.oldFonts.numberFont,
                armor.toString(),
                100f,
                Compass.CENTER,
                Color.WHITE
            )
        }

        //Cost
        if (cost > 0) {
            costBack.draw(batch, costX, costY, costBackSize, costBackSize)
            Draw.drawText(
                costX, costY + 2,
                Fonts.oldFonts.numberFont,
                cost.toString(),
                100f,
                Compass.CENTER,
                Color.WHITE
            )
        }

        //Card Name
        val dims1 = Draw.calculateDimensions(Fonts.oldFonts.nameFont, name, W - 50f)
        val dims2 = Draw.calculateDimensions(Fonts.oldFonts.tagFont, tagsText, W - 50f)
        brushStroke.blend = faction.secondaryColor

        val strokeW = MathUtils.clamp(
            strokeMinW,
            max(
                dims1.first + strokeMargin,
                dims2.first + strokeMargin / 2
            ), strokeMaxW
        )

        brushStroke.draw(batch, midWidth, strokeY, strokeW, strokeH)
        Draw.drawText(
            midWidth,
            strokeY + 27,
            Fonts.oldFonts.nameFont,
            name,
            W - 50f,
            Compass.CENTER,
            faction.color
        )

        //Tags
        Draw.drawText(
            midWidth,
            strokeY - 27,
            Fonts.oldFonts.tagFont,
            tagsText,
            1000f,
            Compass.CENTER,
            faction.color
        )

        //Draw.drawRectangle(abilityTextX, abilityTextY, abilityTextW, -abilityTextH, Color.RED)
        abilityTextHandler.render(abilityTextX, abilityTextY, abilityTextW)

        //Draw.drawRectangle(keywordTextX, keywordTextY, keywordTextW, keywordTextH, Color.BLUE)
        //Keyword text
        Draw.drawText(
            keywordTextX,
            keywordTextY,
            Fonts.oldFonts.keywordHelpFont,
            keywordText,
            keywordTextW,
            Compass.NORTHEAST,
            keywordHelpColor
        )

        if (compactKeywordTextArea) {
            line.draw(batch, midWidth, lineY, 3f, 1f, 0f)

            //Quote text
            Draw.drawText(
                quoteTextX,
                quoteTextY,
                Fonts.oldFonts.quoteFont,
                quote,
                quoteTextW,
                Compass.CENTER,
                textColor
            )
        }
    }

}
