package ru.mon51.weather

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class RegionAdapter(private val activity: Activity) : BaseAdapter() {

    data class Row(
        val name: String,
        val temp: String,
        val info: String,
        val sun: String,
        val forecast: String
    )

    private val rows = ArrayList<Row>()

    fun setRows(list: List<Row>) {
        rows.clear()
        rows.addAll(list)
        notifyDataSetChanged()
    }

    override fun getCount(): Int = rows.size

    override fun getItem(position: Int): Any = rows[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val v = convertView ?: LayoutInflater.from(activity).inflate(R.layout.item_city, parent, false)
        val r = rows[position]
        v.findViewById<TextView>(R.id.cName).text = r.name
        v.findViewById<TextView>(R.id.cTemp).text = r.temp
        v.findViewById<TextView>(R.id.cInfo).text = r.info
        v.findViewById<TextView>(R.id.cSun).text = r.sun
        v.findViewById<TextView>(R.id.cForecast).text = r.forecast
        return v
    }
}
