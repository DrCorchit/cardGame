package com.drcorchit.cards.utils.html

import com.drcorchit.justice.utils.StringUtils.normalize

interface HasProperties {
	fun lookup(keys: List<String>, name: String?): String {
		if (keys.isEmpty()) {
			throw IllegalStateException("No key to lookup!")
		}

		val key = keys.first().normalize()
		val value = getProperty(key)
			?: throw IllegalStateException("No property named \"$key\" found in $this")

		return if (keys.size == 1) {
			convertToString(value, name)
		} else if (value is HasProperties) {
			val rest = keys.drop(1)
			value.lookup(rest, name)
		} else {
			throw IllegalArgumentException("value $")
		}
	}

	fun getProperty(property: String): Any?

	companion object {
		fun convertToString(obj: Any, text: String?): String {
			return when (obj) {
				is HtmlFile -> obj.linkTo(text ?: obj.title).render()
				is Subsection -> obj.linkTo(text ?: obj.title).render()
                is HtmlObject -> obj.render()
				else -> obj.toString()
			}
		}
	}
}
