package com.example.studentnotesapplication.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

object ImageUtils {
    
    private const val TAG = "ImageUtils"
    private const val IMAGE_DIRECTORY = "NoteAppImages"
    private const val MAX_IMAGE_SIZE = 1024 // Max width/height in pixels
    private const val COMPRESSION_QUALITY = 80
    
    // Create a unique image file name
    fun createImageFileName(): String {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return "IMG_${timeStamp}.jpg"
    }
    
    // Get the app's image directory
    fun getImageDirectory(context: Context): File {
        val imageDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), IMAGE_DIRECTORY)
        if (!imageDir.exists()) {
            imageDir.mkdirs()
        }
        return imageDir
    }
    
    // Create a new image file
    fun createImageFile(context: Context): File {
        val imageDir = getImageDirectory(context)
        val fileName = createImageFileName()
        return File(imageDir, fileName)
    }
    
    // Compress and save bitmap to file
    fun saveBitmapToFile(bitmap: Bitmap, file: File): Boolean {
        return try {
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, outputStream)
            outputStream.flush()
            outputStream.close()
            true
        } catch (e: IOException) {
            Log.e(TAG, "Error saving bitmap to file", e)
            false
        }
    }
    
    // Load and compress image from URI
    fun loadAndCompressImage(context: Context, uri: Uri): Bitmap? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            
            originalBitmap?.let { compressBitmap(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading image from URI", e)
            null
        }
    }
    
    // Compress bitmap to reduce size
    private fun compressBitmap(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        return if (width > MAX_IMAGE_SIZE || height > MAX_IMAGE_SIZE) {
            val scale = minOf(
                MAX_IMAGE_SIZE.toFloat() / width,
                MAX_IMAGE_SIZE.toFloat() / height
            )
            val newWidth = (width * scale).toInt()
            val newHeight = (height * scale).toInt()
            
            Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
        } else {
            bitmap
        }
    }
    
    // Get file URI from file path using FileProvider
    fun getFileUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
    
    // Delete image file
    fun deleteImageFile(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            } else {
                true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting image file", e)
            false
        }
    }
    
    // Get image file size in MB
    fun getImageFileSize(filePath: String): Float {
        return try {
            val file = File(filePath)
            if (file.exists()) {
                (file.length() / (1024.0 * 1024.0)).toFloat()
            } else {
                0f
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting file size", e)
            0f
        }
    }
    
    // Validate image file
    fun isValidImageFile(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            file.exists() && file.length() > 0
        } catch (e: Exception) {
            Log.e(TAG, "Error validating image file", e)
            false
        }
    }
}
