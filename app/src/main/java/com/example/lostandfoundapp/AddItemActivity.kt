package com.example.lostandfoundapp

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddItemActivity : AppCompatActivity() {

    private lateinit var databaseHelper: LostFoundDatabaseHelper
    private lateinit var imagePreview: ImageView
    private lateinit var categorySpinner: Spinner
    private lateinit var postTypeGroup: RadioGroup
    private lateinit var itemNameInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var locationInput: EditText
    private lateinit var contactNameInput: EditText
    private lateinit var contactPhoneInput: EditText
    private var selectedImageUri: Uri? = null

    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_item)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addItemRoot)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        databaseHelper = LostFoundDatabaseHelper(this)
        imagePreview = findViewById(R.id.imageSelected)
        categorySpinner = findViewById(R.id.spinnerCategory)
        postTypeGroup = findViewById(R.id.radioGroupPostType)
        itemNameInput = findViewById(R.id.inputItemName)
        descriptionInput = findViewById(R.id.inputDescription)
        locationInput = findViewById(R.id.inputLocation)
        contactNameInput = findViewById(R.id.inputContactName)
        contactPhoneInput = findViewById(R.id.inputContactPhone)

        categorySpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.categories).toList()
        )

        findViewById<Button>(R.id.buttonChooseImage).setOnClickListener {
            imagePickerLauncher.launch(arrayOf("image/*"))
        }

        findViewById<Button>(R.id.buttonSavePost).setOnClickListener {
            saveItem()
        }
    }

    private fun saveItem() {
        val checkedPostTypeId = postTypeGroup.checkedRadioButtonId
        val itemName = itemNameInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val location = locationInput.text.toString().trim()
        val contactName = contactNameInput.text.toString().trim()
        val contactPhone = contactPhoneInput.text.toString().trim()
        val imageUri = selectedImageUri?.toString().orEmpty()

        when {
            checkedPostTypeId == -1 -> showToast(R.string.validation_post_type)
            itemName.isBlank() -> showToast(R.string.validation_item_name)
            description.isBlank() -> showToast(R.string.validation_description)
            location.isBlank() -> showToast(R.string.validation_location)
            contactName.isBlank() -> showToast(R.string.validation_contact_name)
            contactPhone.isBlank() -> showToast(R.string.validation_contact_phone)
            imageUri.isBlank() -> showToast(R.string.validation_image)
            else -> {
                val selectedPostType = when (checkedPostTypeId) {
                    R.id.radioLost -> getString(R.string.post_type_lost)
                    else -> getString(R.string.post_type_found)
                }

                databaseHelper.insertItem(
                    LostFoundItem(
                        postType = selectedPostType,
                        itemName = itemName,
                        category = categorySpinner.selectedItem.toString(),
                        description = description,
                        location = location,
                        contactName = contactName,
                        contactPhone = contactPhone,
                        imageUri = imageUri,
                        createdAt = System.currentTimeMillis()
                    )
                )

                Toast.makeText(this, R.string.post_saved, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun showToast(messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
    }
}
