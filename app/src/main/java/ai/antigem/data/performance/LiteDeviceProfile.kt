package ai.antigem.data.performance

import android.app.ActivityManager
import android.content.Context
import android.util.Log

/**
 * Runtime memory profile for AntiGem Lite (optimized for 2 GB RAM devices such as Realme C2).
 *
 * Keeps all core capabilities intact (AntiGravity, DeepSeek-R1, OpenCoder, Jarvis, Skills,
 * GitHub integration, and Google Colab / Remote Server mode) while reducing heap pressure,
 * WebView pooling, image cache overhead, and Termux bootstrap extraction spikes.
 */
object LiteDeviceProfile {
    private const val TAG = "LiteDeviceProfile"

    /** Devices at or below 2.6 GB total RAM automatically run in Lite memory profile. */
    private const val LOW_RAM_THRESHOLD_BYTES = 2_600_000_000L

    @Volatile
    var isLiteDevice: Boolean = false
        private set

    @Volatile
    var totalRamMb: Long = 0L
        private set

    fun init(context: Context) {
        val am = context.applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        if (am != null) {
            am.getMemoryInfo(info)
            totalRamMb = info.totalMem / (1024L * 1024L)
            isLiteDevice = am.isLowRamDevice || (info.totalMem in 1L..LOW_RAM_THRESHOLD_BYTES)
        } else {
            isLiteDevice = true
        }
        Log.i(TAG, "LiteDeviceProfile initialized: isLiteDevice=$isLiteDevice, totalRamMb=${totalRamMb}MB")
    }

    /** Coil memory cache share (6% on 2 GB RAM vs 15% default). */
    val imageMemoryShare: Double
        get() = if (isLiteDevice) 0.06 else 0.15

    /** Installer log lines kept in Compose state during Termux setup. */
    val maxInstallerLogs: Int
        get() = if (isLiteDevice) 120 else 600

    /** Files extracted between Compose progress updates during Termux setup. */
    val extractUiStride: Int
        get() = if (isLiteDevice) 80 else 20

    /** Buffer size used when scanning/relocating Termux binaries (64 KB vs 256 KB). */
    val relocationChunkBytes: Int
        get() = if (isLiteDevice) 64 * 1024 else 256 * 1024

    /** Buffer size used when downloading/streaming bootstrap archives. */
    val streamBufferBytes: Int
        get() = if (isLiteDevice) 32 * 1024 else 64 * 1024

    /** Maximum parked WebViews retained in ChatWebViewCache. */
    val maxParkedWebViews: Int
        get() = if (isLiteDevice) 1 else 4

    /** Maximum pinned WebViews retained in ChatWebViewCache. */
    val maxPinnedWebViews: Int
        get() = if (isLiteDevice) 0 else 1

    /** Request a gentle GC between heavy bootstrap phases on 2 GB RAM devices. */
    fun reclaimBetweenPhases() {
        if (isLiteDevice) {
            System.gc()
        }
    }
}
