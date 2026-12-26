package expo.modules.libvlcplayer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.Surface
import android.view.ViewGroup
import expo.modules.kotlin.AppContext
import expo.modules.kotlin.viewevent.EventDispatcher
import expo.modules.kotlin.views.ExpoView
import expo.modules.libvlcplayer.constants.MediaPlayerConstants
import expo.modules.libvlcplayer.enums.AudioMixingMode
import expo.modules.libvlcplayer.enums.VideoContentFit
import expo.modules.libvlcplayer.managers.MediaPlayerManager
import expo.modules.libvlcplayer.player.MediaPlayer
import expo.modules.libvlcplayer.records.Delays
import expo.modules.libvlcplayer.records.Dialog
import expo.modules.libvlcplayer.records.MediaTracks
import expo.modules.libvlcplayer.records.Metadata
import expo.modules.libvlcplayer.records.PlayerProps
import expo.modules.libvlcplayer.records.Slave
import expo.modules.libvlcplayer.records.Tracks
import expo.modules.libvlcplayer.utils.MediaAction
import org.videolan.libvlc.interfaces.IMedia
import org.videolan.libvlc.util.VLCVideoLayout
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.reflect.KMutableProperty0
import org.videolan.libvlc.Dialog as VLCDialog
import org.videolan.libvlc.MediaPlayer as VLCMediaPlayer

typealias NullableMap = Map<String, Any?>

@Suppress("ViewConstructor")
class LibVlcPlayerView(
  context: Context,
  appContext: AppContext,
) : ExpoView(context, appContext) {
  override val shouldUseAndroidLayout: Boolean = true

  private val player: MediaPlayer = MediaPlayer(this)

  val mediaPlayer: VLCMediaPlayer?
    get() = player.mediaPlayer
  val video: VLCVideoLayout
    get() = player.video
  val isPausable: Boolean
    get() = player.pPausable

  val onBuffering by EventDispatcher()
  val onPlaying by EventDispatcher<Unit>()
  val onPaused by EventDispatcher<Unit>()
  val onStopped by EventDispatcher<Unit>()
  val onEncounteredError by EventDispatcher()
  val onTimeChanged by EventDispatcher()
  val onPositionChanged by EventDispatcher()
  val onSeekableChanged by EventDispatcher()
  val onPausableChanged by EventDispatcher()
  val onLengthChanged by EventDispatcher()
  val onESAdded by EventDispatcher<MediaTracks>()
  val onESDeleted by EventDispatcher<MediaTracks>()
  val onESSelected by EventDispatcher<MediaTracks>()
  val onSnapshotTaken by EventDispatcher()
  val onRecordChanged by EventDispatcher<NullableMap>()
  val onMetaChanged by EventDispatcher<Metadata>()
  val onDialogDisplay by EventDispatcher<Dialog>()
  val onDialogProgress by EventDispatcher()
  val onDialogCanceled by EventDispatcher<Unit>()
  val onForeground by EventDispatcher<Unit>()
  val onBackground by EventDispatcher<Unit>()
  val onPictureInPictureStart by EventDispatcher<Unit>()
  val onPictureInPictureStop by EventDispatcher<Unit>()

  init {
    MediaPlayerManager.registerExpoView(this)
  }

  var source: String? = null
    set(value) {
      val oldValue = field
      field = value

      if (value != oldValue) {
        player.shouldInit = true
      }
    }

  var metadata: Metadata? = null
    set(value) {
      field = value
      MediaPlayerManager.mediaPlaybackManager.updatePlaybackMetadata(this)
    }

  var options: List<String> = emptyList()
    set(value) {
      val oldValue = field
      field = value

      if (value != oldValue) {
        player.shouldInit = true
      }
    }

  var slaves: List<Slave> = emptyList()
    set(value) {
      val oldValue = field
      val newSlaves =
        value.filter { slave ->
          oldValue.none { existing ->
            existing.type == slave.type && existing.source == slave.source
          }
        }

      field = value

      if (!newSlaves.isEmpty()) {
        player.addPlayerSlaves(newSlaves)
      }
    }

  var tracks: Tracks? = null
    set(value) {
      field = value
      player.setPlayerTracks()
    }

  var delays: Delays? = null
    set(value) {
      field = value
      player.setPlayerDelays()
    }

  var scale: Double = MediaPlayerConstants.DEFAULT_PLAYER_SCALE
    set(value) {
      field = value
      player.setPlayerScale()
    }

  var contentFit: VideoContentFit = VideoContentFit.CONTAIN
    set(value) {
      field = value
      player.setContentFit()
    }

  var rate: Double = MediaPlayerConstants.DEFAULT_PLAYER_RATE
    set(value) {
      field = value
      val newRate = value.toFloat()
      mediaPlayer?.setRate(newRate)
      MediaPlayerManager.mediaPlaybackManager.updatePlaybackPosition(this, rate = newRate)
    }

  var startTime: Long = MediaPlayerConstants.DEFAULT_PLAYER_TIME

  var volume: Int = MediaPlayerConstants.MAX_PLAYER_VOLUME
    set(value) {
      val oldValue = field
      field = value

      if (!mute) {
        mediaPlayer?.setVolume(value)

        val hadVolume = oldValue > 0
        val hasVolume = value > 0

        if (hadVolume != hasVolume) {
          MediaPlayerManager.audioFocusManager.updateAudioFocus()
        }
      }
    }

  var mute: Boolean = false
    set(value) {
      field = value
      mediaPlayer?.setVolume(pVolume)
      MediaPlayerManager.audioFocusManager.updateAudioFocus()
    }

  val pVolume: Int
    get() = if (mute) MediaPlayerConstants.MIN_PLAYER_VOLUME else volume

  var repeat: Boolean = false

  var autoplay: Boolean = true

  var audioMixingMode: AudioMixingMode = AudioMixingMode.AUTO
    set(value) {
      field = value
      MediaPlayerManager.audioFocusManager.updateAudioFocus()
    }

  var keepScreenAwake: Boolean = true
    set(value) {
      field = value
      MediaPlayerManager.keepAwakeManager.toggleKeepAwake(this)
    }

  val shouldKeepAwake: Boolean
    get() = keepScreenAwake && mediaPlayer?.isPlaying() == true && player.hasVideoTrack

  val canPlayInBackground: Boolean
    get() =
      playInBackground && MediaPlayerManager.mediaPlaybackManager.isBackgroundPlaybackSupported

  val isPlaybackView: Boolean
    get() = canPlayInBackground && MediaPlayerManager.mediaPlaybackManager.isPlaybackView(this)

  val isPipView: Boolean
    get() = MediaPlayerManager.pictureInPictureManager.isPipView(this)

  var playInBackground: Boolean = false
    set(value) {
      val oldValue = field
      field = value

      if (value != oldValue) {
        MediaPlayerManager.mediaPlaybackManager.updatePlaybackView(this)
      }
    }

  var pictureInPicture: Boolean = false
    set(value) {
      val oldValue = field
      field = value

      if (value != oldValue) {
        MediaPlayerManager.pictureInPictureManager.updatePipView(this)
      }
    }

  fun deinit() {
    MediaPlayerManager.unregisterExpoView(this)
    destroyPlayer()
  }

  override fun onSizeChanged(
    w: Int,
    h: Int,
    oldw: Int,
    oldh: Int,
  ) {
    super.onSizeChanged(w, h, oldw, oldh)
    player.setContentFit()
  }

  fun getTextureView(layout: VLCVideoLayout) = player.getTextureView(layout)

  fun reparentPlayerView(parent: ViewGroup) = player.reparentPlayerView(parent)

  fun initPlayer() = player.initPlayer()

  fun destroyPlayer() {
    player.destroyPlayer()
    MediaPlayerManager.mediaPlaybackManager.removePlaybackView(this)
    MediaPlayerManager.pictureInPictureManager.removePipView(this)
  }

  fun getMediaMetadata() = player.getMetadata()

  fun onStartPictureInPicture() = player.onStartPictureInPicture()

  fun onStopPictureInPicture() = player.onStopPictureInPicture()

  fun update(props: PlayerProps) {
    setIfChanged(::source, props.source)
    setIfChanged(::metadata, props.metadata)
    setIfChanged(::options, props.options)
    setIfChanged(::slaves, props.slaves)
    setIfChanged(::tracks, props.tracks)
    setIfChanged(::delays, props.delays)
    setIfChanged(::scale, props.scale)
    setIfChanged(::contentFit, props.contentFit)
    setIfChanged(::rate, props.rate)
    setIfChanged(::startTime, props.startTime)
    setIfChanged(::volume, props.volume)
    setIfChanged(::mute, props.mute)
    setIfChanged(::repeat, props.repeat)
    setIfChanged(::autoplay, props.autoplay)
    setIfChanged(::audioMixingMode, props.audioMixingMode)
    setIfChanged(::keepScreenAwake, props.keepScreenAwake)
    setIfChanged(::playInBackground, props.playInBackground)
    setIfChanged(::pictureInPicture, props.pictureInPicture)
    initPlayer()
  }

  fun play() {
    player.withPlayerAsync { mediaPlayer ->
      mediaPlayer.play()
    }
  }

  fun pause() {
    player.withPlayerAsync { mediaPlayer ->
      mediaPlayer.pause()
    }
  }

  fun stop() {
    player.skipRepeat = true

    player.withPlayerAsync { mediaPlayer ->
      if (!mediaPlayer.isReleased) {
        mediaPlayer.stop()
      }
    }
  }

  fun setTime(time: Double) {
    withSeekablePlayer { mediaPlayer ->
      mediaPlayer.setTime(time.toLong())
      time.toLong()
    }
  }

  fun setPosition(position: Double) {
    withSeekablePlayer { mediaPlayer ->
      mediaPlayer.setPosition(position.toFloat())
      (position * mediaPlayer.getLength()).toLong()
    }
  }

  fun seekBy(offset: Long) {
    mediaPlayer?.let { player ->
      setTime((player.getTime() + offset).toDouble())
    }
  }

  private fun withSeekablePlayer(seek: (VLCMediaPlayer) -> Long) {
    player.withPlayer { mediaPlayer ->
      if (!mediaPlayer.isSeekable()) {
        onEncounteredError(mapOf("message" to "Media not seekable"))
        return@withPlayer
      }

      MediaPlayerManager.mediaPlaybackManager.updatePlaybackPosition(this, time = seek(mediaPlayer))
    }
  }

  fun handleMediaAction(action: MediaAction) {
    when (action) {
      MediaAction.REWIND -> seekBy(-MediaPlayerConstants.SEEK_STEP_MS)
      MediaAction.PLAY -> play()
      MediaAction.PAUSE -> pause()
      MediaAction.FORWARD -> seekBy(MediaPlayerConstants.SEEK_STEP_MS)
    }
  }

  fun takeSnapshot(path: String) {
    val message = "Snapshot could not be taken"

    try {
      if (!player.hasVideoSize) throw Exception()

      val texture = getTextureView(video) ?: throw Exception()
      val track = player.getVideoTrack() ?: throw Exception()
      val size = player.getVideoSize(track)

      val scale =
        minOf(
          texture.width.toFloat() / size.width,
          texture.height.toFloat() / size.height,
        )
      val width = (size.width * scale).toInt()
      val height = (size.height * scale).toInt()
      val left = (texture.width - width) / 2
      val top = (texture.height - height) / 2
      val rect = Rect(left, top, left + width, top + height)

      val surface = Surface(texture.surfaceTexture)
      val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)

      PixelCopy.request(
        surface,
        rect,
        bitmap,
        { result ->
          try {
            if (result != PixelCopy.SUCCESS) throw Exception()
            onSnapshotTaken(mapOf("path" to saveSnapshot(path, bitmap)))
          } catch (_: OutOfMemoryError) {
            onEncounteredError(mapOf("message" to message))
          } catch (_: Exception) {
            onEncounteredError(mapOf("message" to message))
          } finally {
            surface.release()
            bitmap.recycle()
          }
        },
        Handler(Looper.getMainLooper()),
      )
    } catch (_: Exception) {
      onEncounteredError(mapOf("message" to message))
    }
  }

  private fun saveSnapshot(
    path: String,
    bitmap: Bitmap,
  ): String {
    val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd-HH'h'mm'm'ss's'", Locale.US)
    val timestamp = simpleDateFormat.format(Calendar.getInstance().time)
    val media = mediaPlayer?.getMedia()
    val title = media?.getMeta(IMedia.Meta.Title) ?: ""
    val nowPlaying = media?.getMeta(IMedia.Meta.NowPlaying) ?: ""
    val fileName = "vlc-snapshot-$timestamp-$title-$nowPlaying".sanitizeFileName() + ".png"
    val file = File(path, fileName)
    val saved =
      try {
        FileOutputStream(file).use { stream ->
          bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
      } catch (_: OutOfMemoryError) {
        false
      } catch (_: Exception) {
        false
      }

    media?.release()

    if (!saved) {
      file.delete()
      throw Exception()
    }

    return file.absolutePath
  }

  fun startRecording(path: String) {
    player.withPlayer(message = "Media could not be recorded") { mediaPlayer ->
      mediaPlayer.record(File(path).path, true)
    }
  }

  fun stopRecording() {
    player.withPlayer(message = "Media could not be recorded") { mediaPlayer ->
      mediaPlayer.record(null, false)
    }
  }

  fun postAction(action: Int) {
    player.withDialog<VLCDialog.QuestionDialog> { dialog ->
      dialog.postAction(action)
    }
  }

  fun postLogin(
    username: String,
    password: String?,
    store: Boolean? = false,
  ) {
    player.withDialog<VLCDialog.LoginDialog> { dialog ->
      dialog.postLogin(username, password ?: "", store ?: false)
    }
  }

  fun dismiss() {
    player.withDialog<VLCDialog> { dialog ->
      dialog.dismiss()
    }
  }

  fun startPictureInPicture() {
    MediaPlayerManager.pictureInPictureManager.startPictureInPicture(this)
  }
}

private fun <T> setIfChanged(
  property: KMutableProperty0<T>,
  value: T,
) {
  if (property.get() != value) {
    property.set(value)
  }
}

private fun String.sanitizeFileName(): String {
  val sanitized =
    map { char -> if (char < ' ' || char in "/:\\*\"?|<>") '_' else char }
      .joinToString("")
  val trimmed = sanitized.trimEnd(' ')

  return trimmed + "_".repeat(sanitized.length - trimmed.length)
}
