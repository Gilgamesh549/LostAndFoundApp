package com.example.lostandfoundapp

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView

class LostFoundAdapter(
    private val context: Context,
    private var items: List<LostFoundItem>
) : BaseAdapter() {

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): LostFoundItem = items[position]

    override fun getItemId(position: Int): Long = items[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_lost_found, parent, false)

        val item = getItem(position)
        view.findViewById<TextView>(R.id.textPostType).text = item.postType
        view.findViewById<TextView>(R.id.textItemName).text = item.itemName
        view.findViewById<TextView>(R.id.textCategory).text = item.category
        view.findViewById<TextView>(R.id.textLocation).text = item.location
        view.findViewById<TextView>(R.id.textTimestamp).text =
            context.getString(R.string.posted_on, DateTimeUtils.formatTimestamp(item.createdAt))

        val imageView = view.findViewById<ImageView>(R.id.imagePreview)
        runCatching { imageView.setImageURI(Uri.parse(item.imageUri)) }
            .onFailure { imageView.setImageResource(R.drawable.ic_launcher_foreground) }

        return view
    }

    fun submitList(newItems: List<LostFoundItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
