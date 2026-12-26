package com.drcorchit.cards

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.PixmapIO
import com.drcorchit.cards.cyberpunk.CyberpunkCard
import com.drcorchit.cards.cyberpunk.CyberpunkCredit
import com.drcorchit.cards.cyberpunk.CyberpunkMain
import com.drcorchit.cards.fantasy.FantasyCard
import com.drcorchit.cards.graphics.Draw
import com.drcorchit.cards.graphics.Drawable
import com.drcorchit.justice.utils.StringUtils.normalize
import com.google.gson.JsonArray
import java.io.File
import java.util.zip.Deflater

/**
 * [com.badlogic.gdx.ApplicationListener] implementation shared by all platforms.
 */
class GenerateCards : ApplicationAdapter() {
    var index = 0
    val cards by lazy { CyberpunkMain.cards }

    fun getFantasyCount(card: FantasyCard): Int {
        return Main.cardCounts[card] ?: 1
    }

    fun getCyberpunkCount(card: CyberpunkCard): Int {
        return CyberpunkMain.getCount(card)
    }

    fun getCreditCount(card: CyberpunkCredit): Int {
        return CyberpunkMain.getCreditCount(card)
    }

    fun getBackCount(card: Drawable): Int {
        return 1
    }

    override fun create() {
        //Load the batch
        Draw.batch
        LocalAssets.getInstance().load()

        val output = File("resources/images/temporary")
        output.deleteRecursively()
    }

    override fun render() {
        val card = cards[index]
        Draw.batch.begin()
        card.updateGraphic()
        card.draw()
        Draw.batch.end()
        screenshot(card, getBackCount(card))

        val percent = (index + 1) * 100f / cards.size
        println("%.1f%% complete - %s".format(percent, card.name))
        index++

        if (index >= cards.size) {
            Gdx.app.exit()
        }
    }

    fun screenshot(card: Drawable, count: Int) {
        val pixmap = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.width, Gdx.graphics.height)
        for (i in 0..<count) {
            val path = "${card.outputLocation}_$i.png"
            val file = FileHandle(path)
            PixmapIO.writePNG(file, pixmap, Deflater.DEFAULT_COMPRESSION, true)
        }

        if (card is FantasyCard && !card.isToken) {
            val faction = card.city.name
            val cardName = card.name.normalize()
            val htmlOutputLocation = FileHandle("resources/html/input/images/cards/$faction/$cardName.png")
            PixmapIO.writePNG(htmlOutputLocation, pixmap, Deflater.DEFAULT_COMPRESSION, true)
        }
    }

    fun saveCardsToJson(cards: List<FantasyCard>) {
        cards.groupBy { it.city }
            .forEach { (city, cards) ->
                val jsonArray = JsonArray()

                cards.forEach { card ->
                    jsonArray.add(card.serialize())
                }

                val factionFile = File("assets/json/${city.name.normalize()}.json")
                factionFile.writeText(jsonArray.toString())
            }
    }

    override fun dispose() {
        //Only do this if cards is a list of FantasyCards
        //saveCardsToJson(cards)
        Draw.batch.dispose()
    }
}
