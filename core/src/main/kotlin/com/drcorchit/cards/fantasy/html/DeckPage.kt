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

class DeckPage(
    val name: String,
    val description: String,
    val gameplan: String,
    val cards: Map<FantasyCard, Int>,
    val considerations: Map<FantasyCard, String>
) :
    HtmlFile(name, null, File(generator.outputDir, "decks/${name.normalize()}.html")) {

    val imageFileInput = File(generator.inputDir, "images/decks/${name.normalize()}.png")

    override fun appendBody(): HtmlFile {
        appendElement("h1", "Wizard Wars")
        appendTitle("h2")
        append(Navigation("Back to Decks" to "/decks.html"))

        if (imageFileInput.exists()) {
            append(
                HtmlObject("img")
                    .withAttribute("src", "/images/decks/${name.normalize()}.png")
                    .withAttribute("alt", name)
                    .withStyle("width: 100%; height: auto;")
            )
        }

        append(
            HtmlObject("p")
                .withStyle("text-align: center; ")
                .withContent(description)
        )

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
        sortedCards.forEach { entry ->
            val rarity = entry.key
            val rarityCards = entry.value

            innerContainer.withContent(HtmlObject("h6").withContent(rarity.name))
            rarityCards.sortedBy { it.key.name }.forEach { cardCount ->
                val card = cardCount.key
                val count = cardCount.value
                val box =
                    HtmlObject("div").withStyle("display: flex; justify-content: space-between; align-content: center;")
                val linkText = if (count == 1) card.name else "${card.name} x$count"
                val link = lookupCardPage(card).linkTo(linkText).withClass("deck")
                box.withContent(link)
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

        if (considerations.isNotEmpty()) {
            val list = HtmlObject("ul")
            considerations.forEach { (card, desc) ->
                val cardPage = Main.cardPages[card.name.normalize()]!!
                list.withContent(
                    HtmlObject("li")
                        .withContent(cardPage.linkTo())
                        .withContent(": $desc")
                )
            }

            gameplanContainer.withContent(HtmlObject("h2").withContent("Considerations"))
            gameplanContainer.withContent(list)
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
                card.card as FantasyCard to it.value.asInt
            }

            val considerations = if (json.has("considerations")) {
                val consJson = json["considerations"]?.asJsonObject ?: JsonObject()
                consJson.entrySet().associate {
                    val card = Main.cardPages[it.key]
                        ?: throw NoSuchElementException("No card found with key: ${it.key}")
                    card.card as FantasyCard to it.value.asString
                }
            } else {
                mapOf()
            }

            return DeckPage(name, description, gameplan, cards, considerations)
        }

        val decksFolder = File("assets/json/decks")
        val decks =
            decksFolder.listFiles()!!
                .mapNotNull { JsonUtils.parseFromFile(it.path) }
                .map { it.first.asJsonObject }
                .map { deserialize(it) }
    }
}
