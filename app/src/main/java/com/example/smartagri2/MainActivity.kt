package com.example.smartagri2

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var cropImageView: ImageView
    private lateinit var selectImageButton: Button
    private lateinit var diseaseTextView: TextView
    private lateinit var logoutButton: Button

    private val cropViewModel: CropViewModel by viewModels {
        CropViewModelFactory((application as SmartAgriApplication).database.cropDao())
    }

    companion object {
        private const val PICK_IMAGE_REQUEST = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        cropImageView = findViewById(R.id.cropImageView)
        selectImageButton = findViewById(R.id.selectImageButton)
        diseaseTextView = findViewById(R.id.diseaseTextView)
        logoutButton = findViewById(R.id.logoutButton)

        val recyclerView = findViewById<RecyclerView>(R.id.historyRecyclerView)
        val adapter = HistoryAdapter()
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        cropViewModel.allCrops.observe(this) {
            crops -> crops.let { adapter.submitList(it) }
        }

        selectImageButton.setOnClickListener {
            openGallery()
        }

        logoutButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun openGallery() {
        val intent = Intent()
        intent.type = "image/*"
        intent.action = Intent.ACTION_GET_CONTENT
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.data != null) {
            val imageUri = data.data
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, imageUri)
            cropImageView.setImageBitmap(bitmap)

            uploadImage(imageUri!!)
        }
    }

    private fun uploadImage(imageUri: Uri) {
        val file = File(cacheDir, "image.jpg")
        val inputStream = contentResolver.openInputStream(imageUri)
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        outputStream.close()
        inputStream?.close()

        val requestFile = RequestBody.create(MediaType.parse("image/*"), file)
        val body = MultipartBody.Part.createFormData("image", file.name, requestFile)

        val call = RetrofitClient.instance.predictDisease(body)
        call.enqueue(object : Callback<Suggestion> {
            override fun onResponse(call: Call<Suggestion>, response: Response<Suggestion>) {
                if (response.isSuccessful) {
                    val suggestion = response.body()
                    if (suggestion != null) {
                        diseaseTextView.text = "Disease: ${suggestion.disease}"

                        val crop = Crop(
                            disease = suggestion.disease,
                            suggestion = "Fungicide: ${suggestion.fungicide}\nCost: ${suggestion.cost}\nWhere to Buy: ${suggestion.whereToBuy}",
                            timestamp = System.currentTimeMillis()
                        )
                        cropViewModel.insert(crop)
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Failed to get prediction", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Suggestion>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}