package com.drcorchit.cards.cyberpunk

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.scenes.scene2d.Stage
import com.drcorchit.cards.LocalAssets
import com.drcorchit.cards.graphics.CardActor
import com.drcorchit.cards.graphics.Draw
import com.drcorchit.justice.utils.math.MathUtils

class CyberpunkMain : ApplicationAdapter() {
    companion object {
        val cyberpunkCards by lazy { CyberpunkCards.baseSetv2.cards }
        val cyberpunkCredits by lazy { CyberpunkCredit.credits2 }
        val cyberpunkBacks by lazy { CyberpunkBack.backs }
        val cards by lazy { cyberpunkCards }

        fun getCreditCount(card: CyberpunkCredit): Int {
            return if (card.amount <= 300) 8 * 2 else 8 * 1
        }
    }

    var index = 0
    val stage by lazy { Stage() }
    val card get() = cards[index]
    val actor by lazy { CardActor(card) }

    override fun create() {
        //Load the batch
        Draw.batch
        LocalAssets.getInstance().load()
        stage.addActor(actor)

        //card sanity checks
        runSanityChecks(cyberpunkCards)
        card.updateGraphic()
    }

    override fun resize(width: Int, height: Int) {
        Gdx.app.graphics.setWindowedMode(width, height)
        //println("$width x $height")
    }

    override fun render() {
        fun advanceBy(amount: Int) {
            index = MathUtils.modulus(index + amount, cards.size)
            card.updateGraphic()
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) advanceBy(-15)
        if (Gdx.input.isKeyJustPressed(Input.Keys.A)) advanceBy(-1)
        if (Gdx.input.isKeyJustPressed(Input.Keys.D)) advanceBy(1)
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) advanceBy(15)

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) actor.drawable.updateGraphic()

        actor.drawable = cards[index]

        Draw.batch.begin()
        stage.draw()
        Draw.batch.end()

    }

    override fun dispose() {
        Draw.batch.dispose()
    }

    fun runSanityChecks(cards: List<CyberpunkCard>) {
        val stats = cards.groupBy { StatBox(it) }.mapValues { it.value.size }
        stats.forEach { (box, count) ->
            if (count != box.desiredCount) {
                println("Incorrect Stat Count: ${box.hash} (expected ${box.desiredCount}, got $count)")
            }
        }
        //val statsStr = stats.entries.joinToString("\n") { "${it.key}: ${it.value}" }
        //println("Stats count: \n$statsStr")

        val count = cards.sumOf { it.count }
        println("Unique outfits: ${cards.size} Total outfit count: $count")

        cards.groupBy { it.cost }.entries.forEach { entry -> println("$${entry.key}: ${entry.value.sumOf { it.count }}") }

    }
}
