package com.example.metalstocks

import org.jsoup.Jsoup

data class MetalPricesOnDate(
    val date: String,
    val goldPrice: String,
    val silverPrice: String,
    val platinumPrice: String,
    val palladiumPrice: String
)

class MetalParser {
    private val url = "https://www.cbr.ru/hd_base/metall/metall_base_new/?utm_source=w&utm_content=page"

    var pricesOnDates: MutableList<MetalPricesOnDate> = mutableListOf()
    fun extract() {
        val doc = Jsoup.connect(url).get()
        val tables = doc.getElementsByTag("tbody")

        val tableElements = tables[0].children()
        for (i in 1..2) {
            val forDate = tableElements[i].children()
            pricesOnDates.add(MetalPricesOnDate(
                forDate[0].text(), forDate[1].text(),
                forDate[2].text(), forDate[3].text(), forDate[4].text()))
        }
    }
}