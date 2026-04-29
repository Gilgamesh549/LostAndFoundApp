package com.example.lostandfoundapp

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ItemDetailActivity : AppCompatActivity() {

    private lateinit var databaseHelper: LostFoundDatabaseHelper
    private var itemId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_item_detail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailRoot)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        databaseHelper = LostFoundDatabaseHelper(this)
        itemId = intent.getLongExtra(EXTRA_ITEM_ID, -1L)

        if (itemId == -1L) {
            Toast.makeText(this, R.string.item_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        renderItem()

        findViewById<Button>(R.id.buttonMarkResolved).setOnClickListener {
            confirmDelete()
        }
    }

    private fun renderItem() {
        val item = databaseHelper.getItemById(itemId)
        if (item == null) {
            Toast.makeText(this, R.string.item_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        findViewById<TextView>(R.id.textDetailPostType).text = item.postType
        findViewById<TextView>(R.id.textDetailTitle).text = item.itemName
        findViewById<TextView>(R.id.textDetailCategory).text = item.category
        findViewById<TextView>(R.id.textDetailLocation).text = item.location
        findViewById<TextView>(R.id.textDetailContactName).text = item.contactName
        findViewById<TextView>(R.id.textDetailContactPhone).text = item.contactPhone
        findViewById<TextView>(R.id.textDetailDescription).text = item.description
        findViewById<TextView>(R.id.textDetailTimestamp).text =
            getString(R.string.posted_on, DateTimeUtils.formatTimestamp(item.createdAt))
        findViewById<ImageView>(R.id.imageDetail).setImageURI(Uri.parse(item.imageUri))
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.resolve_dialog_title)
            .setMessage(R.string.resolve_dialog_message)
            .setPositiveButton(R.string.delete_post) { _, _ ->
                databaseHelper.deleteItem(itemId)
                Toast.makeText(this, R.string.post_deleted, Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    companion object {
        const val EXTRA_ITEM_ID = "extra_item_id"
    }
}
