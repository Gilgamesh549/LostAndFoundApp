package com.example.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var databaseHelper: LostFoundDatabaseHelper
    private lateinit var listAdapter: LostFoundAdapter
    private lateinit var spinnerFilter: Spinner
    private lateinit var listView: ListView
    private lateinit var emptyState: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        databaseHelper = LostFoundDatabaseHelper(this)
        spinnerFilter = findViewById(R.id.spinnerFilter)
        listView = findViewById(R.id.listViewItems)
        emptyState = findViewById(R.id.textEmptyState)

        val categories = resources.getStringArray(R.array.categories_with_all).toList()
        spinnerFilter.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        listAdapter = LostFoundAdapter(this, emptyList())
        listView.adapter = listAdapter

        findViewById<Button>(R.id.buttonAddPost).setOnClickListener {
            startActivity(Intent(this, AddItemActivity::class.java))
        }

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                loadItems()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val item = listAdapter.getItem(position)
            startActivity(
                Intent(this, ItemDetailActivity::class.java)
                    .putExtra(ItemDetailActivity.EXTRA_ITEM_ID, item.id)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        loadItems()
    }

    private fun loadItems() {
        val selectedCategory = spinnerFilter.selectedItem?.toString()
            ?: LostFoundDatabaseHelper.CATEGORY_ALL
        val items = databaseHelper.getItems(selectedCategory)
        listAdapter.submitList(items)
        emptyState.text = if (selectedCategory == LostFoundDatabaseHelper.CATEGORY_ALL) {
            getString(R.string.empty_state_default)
        } else {
            getString(R.string.empty_state_filtered, selectedCategory)
        }
        emptyState.visibility = if (items.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }
}
