package com.example.metalstocks

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.AsyncTask
import android.widget.RemoteViews
import org.jsoup.Jsoup

class GoldWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {

        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        super.onReceive(context, intent)
        val context = context ?: return
        val appContext = context.applicationContext
        val intent = Intent(appContext, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        appContext.startActivity(intent)

    }

}

internal fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int
) {
    val views = RemoteViews(context.packageName, R.layout.gold_widget)
    val intent = Intent(context, MainActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
    context.startActivity(intent)
    val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    views.setOnClickPendingIntent (R.id.widget_layout, pendingIntent)
    ParseMetals(views, appWidgetManager, appWidgetId).execute()
}


private class ParseMetals(
    private val views: RemoteViews,
    private val appWidgetManager: AppWidgetManager,
    private val appWidgetId: Int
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
        views.setTextViewText(R.id.metal_price, pricesOnDates[0].goldPrice)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}