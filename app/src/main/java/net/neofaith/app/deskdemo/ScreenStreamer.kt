package net.neofaith.app.deskdemo

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.projection.MediaProjection


class ScreenStreamer(
    private val server: WsServer,
    private val projection: MediaProjection,
    width: Int,
    height: Int,
    dpi: Int,
) {

    private val codec = MediaCodec.createEncoderByType("video/avc")

    init {
        val format = MediaFormat.createVideoFormat("video/avc", width, height)
        format.apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, 2_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, 30)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val surface = codec.createInputSurface()
        codec.start()

        projection.createVirtualDisplay(
            "screen",
            width, height, dpi,
            0, surface, null, null
        )
        Thread {
            drain()
        }.start()

    }

    private fun drain() {
        val bufferInfo = MediaCodec.BufferInfo()
        while (true) {
            val index = codec.dequeueOutputBuffer(bufferInfo, 10_000)

            if (index >= 0) {
                val outBuffer = codec.getOutputBuffer(index) ?: continue
                val data = ByteArray(bufferInfo.size)
                outBuffer.get(data)
                server.sendData(data)
                codec.releaseOutputBuffer(index, false)
            }
        }
    }

}