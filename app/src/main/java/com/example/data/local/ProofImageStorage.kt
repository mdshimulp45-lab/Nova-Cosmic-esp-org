package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ProofImageStorage {
    private const val PROOFS_DIR = "proofs"
    private const val DRAWABLE_PREFIX = "drawable://"
    private const val MAX_DIMENSION = 1600

    fun isBundledDrawable(uriOrPath: String?): Boolean {
        return uriOrPath?.startsWith(DRAWABLE_PREFIX) == true
    }

    fun resolveDrawableResId(uriOrPath: String?): Int? {
        if (uriOrPath == null || !uriOrPath.startsWith(DRAWABLE_PREFIX)) return null
        return when (uriOrPath.removePrefix(DRAWABLE_PREFIX)) {
            "img_proof_tournament_slot" -> R.drawable.img_proof_tournament_slot_1797268325090
            "img_proof_jersey_order" -> R.drawable.img_proof_jersey_order_1797268325658
            "img_proof_bkash_receipt" -> R.drawable.img_proof_bkash_receipt_1797268325140
            else -> null
        }
    }

    fun resolveCoilModel(uriOrPath: String?): Any? {
        if (uriOrPath.isNullOrBlank()) return null
        val drawableRes = resolveDrawableResId(uriOrPath)
        if (drawableRes != null) return drawableRes
        val file = File(uriOrPath)
        if (file.exists()) return file
        return Uri.parse(uriOrPath)
    }

    suspend fun persistPickedImage(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = decodeScaledBitmap(context, sourceUri) ?: return@runCatching null
                val dir = File(context.filesDir, PROOFS_DIR).apply {
                    if (!exists()) mkdirs()
                }
                val destFile = File(dir, "proof_${UUID.randomUUID()}.jpg")
                FileOutputStream(destFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
                destFile.absolutePath
            }.getOrNull()
        }

    suspend fun deleteLocalProofIfOwned(context: Context, uriOrPath: String?) =
        withContext(Dispatchers.IO) {
            if (uriOrPath.isNullOrBlank() || isBundledDrawable(uriOrPath)) return@withContext
            val proofsDir = File(context.filesDir, PROOFS_DIR).canonicalPath
            val target = File(uriOrPath)
            runCatching {
                if (target.canonicalPath.startsWith(proofsDir) && target.exists()) {
                    target.delete()
                }
            }
        }

    private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val width = info.size.width
                val height = info.size.height
                val largest = maxOf(width, height)
                if (largest > MAX_DIMENSION) {
                    val scale = MAX_DIMENSION.toFloat() / largest.toFloat()
                    decoder.setTargetSize(
                        (width * scale).toInt().coerceAtLeast(1),
                        (height * scale).toInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sampleSize = 1
            val largest = maxOf(bounds.outWidth, bounds.outHeight)
            while (largest / sampleSize > MAX_DIMENSION) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }
    }
}
