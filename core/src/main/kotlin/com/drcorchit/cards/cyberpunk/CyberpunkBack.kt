package com.drcorchit.cards.cyberpunk

import com.drcorchit.cards.Main.Companion.BORDER
import com.drcorchit.cards.Main.Companion.H
import com.drcorchit.cards.Main.Companion.W
import com.drcorchit.cards.graphics.AnimatedSprite
import com.drcorchit.cards.graphics.Draw
import com.drcorchit.cards.graphics.Drawable
import com.drcorchit.cards.graphics.Textures
import com.drcorchit.cards.graphics.Textures.asSprite
import com.drcorchit.justice.utils.StringUtils.normalize

class CyberpunkBack(override val name: String, val sprite: AnimatedSprite) : Drawable {

    override fun draw() {
        sprite.draw(Draw.batch, BORDER, BORDER, W, H)
    }

    override fun updateGraphic(): AnimatedSprite? {
        //NO-OP, graphic is null
        return null
    }

    override val outputLocation =
        "resources/images/temporary/cyberpunk/backs/${name.normalize()}.png"

    override val multiplicity = 1

    companion object {
        val creditBack = CyberpunkBack("credit_back", Textures.ccBack.asSprite())
        val outfitBack = CyberpunkBack("outfit_back", Textures.outfitBack.asSprite())

        val backs = listOf(creditBack, outfitBack)
    }
}
