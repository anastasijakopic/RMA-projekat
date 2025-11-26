package com.example.zoologapp

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
//import com.google.mlkit.vision.label.custom.CustomImageLabelerOptions
import java.io.File

import android.Manifest


class MainActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var textViewResult: TextView
    private lateinit var photoFile: File

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageView = findViewById(R.id.imageView)
        textViewResult = findViewById(R.id.textViewResult)

        val buttonTakePhoto = findViewById<Button>(R.id.button_take_photo)
        val buttonChooseFromGallery = findViewById<Button>(R.id.button_choose_from_gallery)

        //buttonTakePhoto.setOnClickListener { takePhoto() }
        buttonTakePhoto.setOnClickListener {
            checkCameraPermission()
        }

        buttonChooseFromGallery.setOnClickListener { chooseFromGallery() }
    }

    private fun takePhoto() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        photoFile = File(getExternalFilesDir(null), "photo.jpg")
        val uri = FileProvider.getUriForFile(this, "com.example.zoologapp.fileprovider", photoFile)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri)
        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
    }

    private fun chooseFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, REQUEST_IMAGE_GALLERY)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                REQUEST_IMAGE_CAPTURE -> {
                    val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                    imageView.setImageBitmap(bitmap)
                    recognizeImage(bitmap)
                }
                REQUEST_IMAGE_GALLERY -> {
                    val uri: Uri? = data?.data
                    val bitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, uri)
                    imageView.setImageBitmap(bitmap)
                    recognizeImage(bitmap)
                }
            }
        }
    }

    private fun recognizeImage(bitmap: Bitmap) {
        val image = InputImage.fromBitmap(bitmap, 0)
        val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

        labeler.process(image)
            .addOnSuccessListener { labels ->
                //val result = labels.joinToString("\n") { it.text }
                val firstLabel = labels.firstOrNull()?.text ?: "Unknown"
                val resultText = "Animal from the picture: $firstLabel"
                textViewResult.text = resultText
            }
            .addOnFailureListener { e ->
                textViewResult.text = e.message
            }
    }


    companion object {
        private const val REQUEST_IMAGE_CAPTURE = 1
        private const val REQUEST_IMAGE_GALLERY = 2
    }

    private val CAMERA_PERMISSION_CODE = 100

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_CODE)
        } else {
            // Dozvola je već data, možeš pokrenuti kameru
            takePhoto()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                // Dozvola je data, možeš pokrenuti kameru
                takePhoto()
            } else {
                // Dozvola nije data, možeš obavestiti korisnika
                Toast.makeText(this, "Dozvola za kameru je neophodna za snimanje fotografija.", Toast.LENGTH_SHORT).show()
            }
        }
    }


}
