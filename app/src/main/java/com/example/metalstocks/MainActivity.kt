package com.example.metalstocks

import android.os.AsyncTask
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import org.jsoup.Jsoup

class MainActivity : AppCompatActivity() {
    private lateinit var goldPrice: TextView
    private lateinit var silverPrice: TextView
    private lateinit var platinumPrice: TextView
    private lateinit var palladiumPrice: TextView

    //val parser: ParseMetals = ParseMetals()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        goldPrice = findViewById<TextView>(R.id.gold_price)
        silverPrice = findViewById<TextView>(R.id.silver_price)
        platinumPrice = findViewById<TextView>(R.id.platinum_price)
        palladiumPrice = findViewById<TextView>(R.id.palladium_price)
        ParseMetals(goldPrice, silverPrice, platinumPrice, palladiumPrice).execute()
    }

    data class MetalPricesOnDate(
        val date: String,
        val goldPrice: String,
        val silverPrice: String,
        val platinumPrice: String,
        val palladiumPrice: String
    )

    private class ParseMetals(
        private var goldPrice: TextView,
        private var silverPrice: TextView,
        private var platinumPrice: TextView,
        private var palladiumPrice: TextView,

    ) : AsyncTask<Void, Void, Void>() {
        private val url = "https://www.cbr.ru/hd_base/metall/metall_base_new/?utm_source=w&utm_content=page"
        var pricesOnDates: MutableList<MetalPricesOnDate> = mutableListOf()

        override fun doInBackground(vararg params: Void?): Void? {
            val doc = Jsoup.connect(url).get()
            val tables = doc.getElementsByTag("tbody")

            val tableElements = tables[0].children()
            for (i in 1..2) {
                val forDate = tableElements[i].children()
                pricesOnDates.add(MetalPricesOnDate(
                    forDate[0].text(), forDate[1].text(),
                    forDate[2].text(), forDate[3].text(), forDate[4].text()))
            }
            return null
        }

        override fun onPostExecute(result: Void?) {
            super.onPostExecute(result)
            goldPrice.text = pricesOnDates[0].goldPrice
            silverPrice.text = pricesOnDates[0].silverPrice
            platinumPrice.text = pricesOnDates[0].platinumPrice
            palladiumPrice.text = pricesOnDates[0].palladiumPrice
        }

    }
}