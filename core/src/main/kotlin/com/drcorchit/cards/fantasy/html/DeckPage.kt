package com.drcorchit.cards.fantasy.html

import com.drcorchit.cards.Main
import com.drcorchit.cards.Main.Companion.lookupCardPage
import com.drcorchit.cards.fantasy.FantasyCard
import com.drcorchit.cards.fantasy.html.Generator.Companion.generator
import com.drcorchit.cards.utils.html.HtmlFile
import com.drcorchit.cards.utils.html.HtmlObject
import com.drcorchit.cards.utils.html.Navigation
import com.drcorchit.justice.utils.StringUtils.normalize
import com.drcorchit.justice.utils.json.JsonUtils
import com.google.gson.JsonObject
import java.io.File

class DeckPage(val name: String, val description: String, val gameplan: String, val cards: Map<FantasyCard, Int>) :
    HtmlFile(name, null, File(generator.outputDir, "decks/${name.normalize()}.html")) {

    val imageFileInput = File(generator.inputDir, "images/decks/${name.normalize()}.png")

    override fun appendBody(): HtmlFile {
        appendElement("h1", "Wizard Wars")
        appendTitle("h2")
        append(Navigation("Back to Decks" to "/decks.html"))
        appendElement("p", description)
        appendCards()
        return this
    }

    private fun appendCards() {
        val sortedCards = cards.entries.groupBy { it.key.rarity }

        val innerContainerStyle = "display: flex; " +
            "flex-direction: column; " +
            "justify-content: center; " +
            "padding: 20px; " +
            "background-size: 100% 100%; " +
            "background-image: url('/images/parchment.png'); " +
            "background-position: center;"
        val innerContainer = HtmlObject("div").withStyle(innerContainerStyle)
        sortedCards.forEach {
            val rarity = it.key
            val rarityCards = it.value

            innerContainer.withContent(HtmlObject("h6").withContent(rarity.name))
            rarityCards.sortedByDescending { it.key.name }.forEach { entry ->
                val card = entry.key
                val count = entry.value
                val imgLink = "/images/cards/${card.city.name}/${card.name.normalize()}.png"
                val img = HtmlObject("img").withClass("deckImage").withAttribute("src", imgLink)
                //val box = HtmlObject("div").withStyle("display: flex; justify-content: space-between; background-size: 100% 100%; background-image: url('/images/footer.png'); background-position: center;")
                val box =
                    HtmlObject("div").withStyle("display: flex; justify-content: space-between; align-content: center;")
                val link = lookupCardPage(card).linkTo("${card.name} x$count").withClass("deck")
                box.withContent(link)//.withContent(img)
                innerContainer.withContent(box)
            }
        }

        val outerContainer = HtmlObject("div").withStyle("display: flex; justify-content: space-evenly;")
            .withContent(innerContainer)

        val cardsContainer = HtmlObject("div")
            .withStyle("width: 40%;")
            .withContent(HtmlObject("h2").withContent("Cards"))
            .withContent(outerContainer)

        val gameplanContainer = HtmlObject("div")
            .withStyle("width: 60%;")
            .withContent(HtmlObject("h2").withContent("Gameplan"))
            .withContent(HtmlObject("p").withContent(gameplan))

        if (imageFileInput.exists()) {
            gameplanContainer.withContent(
                HtmlObject("img")
                    .withAttribute("src", "/images/decks/${name.normalize()}.png")
                    .withAttribute("alt", name)
                    .withStyle("width: 100%; height: auto;")
            )
        }

        val master = HtmlObject("div")
            .withStyle("display: flex;")
            .withContent(cardsContainer)
            .withContent(gameplanContainer)

        append(master)
    }

    companion object {
        fun deserialize(json: JsonObject): DeckPage {
            val name = json.get("name").asString
            val description = json.get("description").asString
            val gameplan = json.get("gameplan").asString
            val cardsJson = json.get("cards").asJsonObject
            val cards = cardsJson.entrySet().associate {
                val card = Main.cardPages[it.key]
                    ?: throw NoSuchElementException("No card found with key: ${it.key}")
                card.card to it.value.asInt
            }
            return DeckPage(name, description, gameplan, cards)
        }

        val decksFolder = File("assets/json/decks")
        val decks =
            decksFolder.listFiles()!!
                .mapNotNull { JsonUtils.parseFromFile(it.path) }
                .map { it.first.asJsonObject }
                .map { deserialize(it) }
    }
}
