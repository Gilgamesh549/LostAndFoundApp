package com.example.lostandfoundapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LostFoundDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_ITEMS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_POST_TYPE TEXT NOT NULL,
                $COLUMN_ITEM_NAME TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT NOT NULL,
                $COLUMN_LOCATION TEXT NOT NULL,
                $COLUMN_CONTACT_NAME TEXT NOT NULL,
                $COLUMN_CONTACT_PHONE TEXT NOT NULL,
                $COLUMN_IMAGE_URI TEXT NOT NULL,
                $COLUMN_CREATED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ITEMS")
        onCreate(db)
    }

    fun insertItem(item: LostFoundItem): Long {
        val values = ContentValues().apply {
            put(COLUMN_POST_TYPE, item.postType)
            put(COLUMN_ITEM_NAME, item.itemName)
            put(COLUMN_CATEGORY, item.category)
            put(COLUMN_DESCRIPTION, item.description)
            put(COLUMN_LOCATION, item.location)
            put(COLUMN_CONTACT_NAME, item.contactName)
            put(COLUMN_CONTACT_PHONE, item.contactPhone)
            put(COLUMN_IMAGE_URI, item.imageUri)
            put(COLUMN_CREATED_AT, item.createdAt)
        }
        return writableDatabase.insert(TABLE_ITEMS, null, values)
    }

    fun getItems(categoryFilter: String): List<LostFoundItem> {
        val selection: String?
        val selectionArgs: Array<String>?
        if (categoryFilter == CATEGORY_ALL) {
            selection = null
            selectionArgs = null
        } else {
            selection = "$COLUMN_CATEGORY = ?"
            selectionArgs = arrayOf(categoryFilter)
        }

        val items = mutableListOf<LostFoundItem>()
        readableDatabase.query(
            TABLE_ITEMS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            "$COLUMN_CREATED_AT DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                items.add(
                    LostFoundItem(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        postType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POST_TYPE)),
                        itemName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ITEM_NAME)),
                        category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        contactName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_NAME)),
                        contactPhone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_PHONE)),
                        imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI)),
                        createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
                    )
                )
            }
        }
        return items
    }

    fun getItemById(itemId: Long): LostFoundItem? {
        readableDatabase.query(
            TABLE_ITEMS,
            null,
            "$COLUMN_ID = ?",
            arrayOf(itemId.toString()),
            null,
            null,
            null
        ).use { cursor ->
            if (!cursor.moveToFirst()) {
                return null
            }
            return LostFoundItem(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                postType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POST_TYPE)),
                itemName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ITEM_NAME)),
                category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                contactName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_NAME)),
                contactPhone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_PHONE)),
                imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI)),
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
            )
        }
    }

    fun deleteItem(itemId: Long): Int {
        return writableDatabase.delete(TABLE_ITEMS, "$COLUMN_ID = ?", arrayOf(itemId.toString()))
    }

    companion object {
        const val DATABASE_NAME = "lost_found.db"
        const val DATABASE_VERSION = 1

        const val TABLE_ITEMS = "items"
        const val COLUMN_ID = "id"
        const val COLUMN_POST_TYPE = "post_type"
        const val COLUMN_ITEM_NAME = "item_name"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_LOCATION = "location"
        const val COLUMN_CONTACT_NAME = "contact_name"
        const val COLUMN_CONTACT_PHONE = "contact_phone"
        const val COLUMN_IMAGE_URI = "image_uri"
        const val COLUMN_CREATED_AT = "created_at"

        const val CATEGORY_ALL = "All Categories"
    }
}
