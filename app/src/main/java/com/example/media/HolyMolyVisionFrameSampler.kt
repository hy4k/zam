package com.example.media

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.util.Log
import androidx.camera.core.ImageProxy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.webrtc.VideoFrame
import org.webrtc.VideoSink
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

private const val TAG = "HolyMolyVision"
private const val TARGET_MAX_DIMENSION = 512
private const val TARGET_JPEG_QUALITY = 70

/**
 * Lightweight, zero-camera-conflict [VideoSink] attached directly to WebRTC's active
 * [org.webrtc.VideoTrack]. Samples ~1 frame every [intervalMs] milliseconds, copies the I420
 * planes off the capture thread immediately (preventing WebRTC buffer starvation), converts
 * to a rotated 512px JPEG on [Dispatchers.Default], and hands it to Holy Moly's Gemini Live
 * vision stream.
 */
class WebRtcHolyMolyFrameSink(
    private val intervalMs: Long = 1_250L,
    private val onJpegFrame: (ByteArray) -> Unit
) : VideoSink {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lastCapturedAtMs = AtomicLong(0L)
    private val isEncoding = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)

    override fun onFrame(frame: VideoFrame) {
        if (isReleased.get()) return
        val now = System.currentTimeMillis()
        val prev = lastCapturedAtMs.get()
        if (now - prev < intervalMs) return
        if (!isEncoding.compareAndSet(false, true)) return
        lastCapturedAtMs.set(now)

        val rotation = frame.rotation
        val i420 = runCatching { frame.buffer.toI420() }.getOrNull()
        if (i420 == null) {
            isEncoding.set(false)
            return
        }

        val width = i420.width
        val height = i420.height
        val nv21: ByteArray? = try {
            i420ToNv21(i420)
        } catch (t: Throwable) {
            Log.w(TAG, "I420 to NV21 copy failed", t)
            null
        } finally {
            runCatching { i420.release() }
        }

        if (nv21 == null || width <= 0 || height <= 0) {
            isEncoding.set(false)
            return
        }

        scope.launch {
            try {
                if (isReleased.get()) return@launch
                val jpeg = nv21ToCompressedRotatedJpeg(
                    nv21 = nv21,
                    width = width,
                    height = height,
                    rotationDegrees = rotation,
                    maxDimension = TARGET_MAX_DIMENSION,
                    quality = TARGET_JPEG_QUALITY
                )
                if (jpeg != null && jpeg.isNotEmpty() && !isReleased.get()) {
                    onJpegFrame(jpeg)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "WebRTC frame JPEG encode failed", t)
            } finally {
                isEncoding.set(false)
            }
        }
    }

    fun release() {
        isReleased.set(true)
        scope.cancel()
    }

    private fun i420ToNv21(buffer: VideoFrame.I420Buffer): ByteArray {
        val width = buffer.width
        val height = buffer.height
        val chromaWidth = (width + 1) / 2
        val chromaHeight = (height + 1) / 2
        val ySize = width * height
        val out = ByteArray(ySize + chromaWidth * chromaHeight * 2)

        val yPlane = buffer.dataY
        val uPlane = buffer.dataU
        val vPlane = buffer.dataV
        val yStride = buffer.strideY
        val uStride = buffer.strideU
        val vStride = buffer.strideV

        var dstPos = 0
        for (row in 0 until height) {
            val rowStart = row * yStride
            for (col in 0 until width) {
                out[dstPos++] = yPlane.get(rowStart + col)
            }
        }

        for (row in 0 until chromaHeight) {
            val uRowStart = row * uStride
            val vRowStart = row * vStride
            for (col in 0 until chromaWidth) {
                // NV21 interleaves V then U
                out[dstPos++] = vPlane.get(vRowStart + col)
                out[dstPos++] = uPlane.get(uRowStart + col)
            }
        }
        return out
    }
}

/**
 * Converts a CameraX [ImageProxy] (YUV_420_888) into a rotated, downscaled JPEG byte array
 * suitable for streaming to Holy Moly's Gemini Live video vision session.
 */
fun imageProxyToHolyMolyJpeg(
    imageProxy: ImageProxy,
    maxDimension: Int = TARGET_MAX_DIMENSION,
    quality: Int = TARGET_JPEG_QUALITY
): ByteArray? = runCatching {
    if (imageProxy.format != ImageFormat.YUV_420_888 || imageProxy.planes.size < 3) {
        return null
    }
    val width = imageProxy.width
    val height = imageProxy.height
    if (width <= 0 || height <= 0) return null

    val nv21 = yuv420888ToNv21(imageProxy)
    nv21ToCompressedRotatedJpeg(
        nv21 = nv21,
        width = width,
        height = height,
        rotationDegrees = imageProxy.imageInfo.rotationDegrees,
        maxDimension = maxDimension,
        quality = quality
    )
}.onFailure { err ->
    Log.w(TAG, "CameraX ImageProxy JPEG conversion failed", err)
}.getOrNull()

private fun yuv420888ToNv21(image: ImageProxy): ByteArray {
    val width = image.width
    val height = image.height
    val yPlane = image.planes[0]
    val uPlane = image.planes[1]
    val vPlane = image.planes[2]

    val yBuffer = yPlane.buffer
    val uBuffer = uPlane.buffer
    val vBuffer = vPlane.buffer

    val yRowStride = yPlane.rowStride
    val yPixelStride = yPlane.pixelStride
    val uRowStride = uPlane.rowStride
    val uPixelStride = uPlane.pixelStride
    val vRowStride = vPlane.rowStride
    val vPixelStride = vPlane.pixelStride

    val out = ByteArray(width * height + ((width + 1) / 2) * ((height + 1) / 2) * 2)
    var pos = 0

    for (row in 0 until height) {
        val rowOffset = row * yRowStride
        if (yPixelStride == 1) {
            yBuffer.position(rowOffset)
            yBuffer.get(out, pos, width)
            pos += width
        } else {
            for (col in 0 until width) {
                out[pos++] = yBuffer.get(rowOffset + col * yPixelStride)
            }
        }
    }

    val chromaHeight = height / 2
    val chromaWidth = width / 2
    for (row in 0 until chromaHeight) {
        val vRowOffset = row * vRowStride
        val uRowOffset = row * uRowStride
        for (col in 0 until chromaWidth) {
            val vIndex = vRowOffset + col * vPixelStride
            val uIndex = uRowOffset + col * uPixelStride
            out[pos++] = vBuffer.get(vIndex)
            out[pos++] = uBuffer.get(uIndex)
        }
    }
    return out
}

private fun nv21ToCompressedRotatedJpeg(
    nv21: ByteArray,
    width: Int,
    height: Int,
    rotationDegrees: Int,
    maxDimension: Int,
    quality: Int
): ByteArray? {
    val rawJpegStream = ByteArrayOutputStream()
    val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
    val compressedOk = yuvImage.compressToJpeg(Rect(0, 0, width, height), 82, rawJpegStream)
    if (!compressedOk) return null
    val rawBytes = rawJpegStream.toByteArray()

    val normalizedRotation = ((rotationDegrees % 360) + 360) % 360
    val longest = maxOf(width, height)
    if (normalizedRotation == 0 && longest <= maxDimension) {
        return rawBytes
    }

    val decodeOpts = BitmapFactory.Options().apply {
        var sample = 1
        while (longest / (sample * 2) >= maxDimension) {
            sample *= 2
        }
        inSampleSize = sample
    }
    val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts) ?: return rawBytes
    val transformed = try {
        val scale = (maxDimension.toFloat() / maxOf(decoded.width, decoded.height).toFloat()).coerceAtMost(1f)
        val matrix = Matrix().apply {
            if (scale < 0.99f) postScale(scale, scale)
            if (normalizedRotation != 0) postRotate(normalizedRotation.toFloat())
        }
        Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    } finally {
        if (!decoded.isRecycled) decoded.recycle()
    }

    return try {
        val finalStream = ByteArrayOutputStream()
        transformed.compress(Bitmap.CompressFormat.JPEG, quality, finalStream)
        finalStream.toByteArray()
    } finally {
        if (!transformed.isRecycled) transformed.recycle()
    }
}
