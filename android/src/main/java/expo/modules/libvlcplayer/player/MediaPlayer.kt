package expo.modules.libvlcplayer.player

import android.content.res.AssetFileDescriptor
import android.graphics.Matrix
import android.net.Uri
import android.util.Size
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import expo.modules.libvlcplayer.LibVlcPlayerView
import expo.modules.libvlcplayer.constants.MediaPlayerConstants
import expo.modules.libvlcplayer.enums.VideoContentFit
import expo.modules.libvlcplayer.managers.MediaPlayerManager
import expo.modules.libvlcplayer.records.AudioTrack
import expo.modules.libvlcplayer.records.Dialog
import expo.modules.libvlcplayer.records.MediaTracks
import expo.modules.libvlcplayer.records.Metadata
import expo.modules.libvlcplayer.records.Slave
import expo.modules.libvlcplayer.records.SubtitleTrack
import expo.modules.libvlcplayer.records.VideoTrack
import expo.modules.libvlcplayer.utils.SurfaceTextureKeeper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer.Event
import org.videolan.libvlc.MediaPlayer.EventListener
import org.videolan.libvlc.interfaces.IMedia
import org.videolan.libvlc.util.VLCVideoLayout
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import org.videolan.libvlc.Dialog as VLCDialog
import org.videolan.libvlc.Media as VLCMedia
import org.videolan.libvlc.MediaPlayer as VLCMediaPlayer

class MediaPlayer(
  val view: LibVlcPlayerView,
) {
  private val context = view.context

  val video: VLCVideoLayout = VLCVideoLayout(context)

  var libVlc: LibVLC? = null
  var mediaPlayer: VLCMediaPlayer? = null
  var vlcDialog: VLCDialog? = null

  private var libVlcDispatcher: CoroutineDispatcher? = null
  private var sourceFd: AssetFileDescriptor? = null
  private var surfaceKeeper: SurfaceTextureKeeper? = null
    set(value) {
      field?.release()
      field = value
    }

  private var pStartTime: Long = 0L
  var pPausable: Boolean = false

  var firstPlay: Boolean = false
  var skipRepeat: Boolean = false
  var shouldInit: Boolean = false

  val hasVideoSize: Boolean
    get() {
      val video = getVideoTrack() ?: return false
      return video.width > 0 && video.height > 0
    }

  val hasVideoTrack: Boolean
    get() = mediaPlayer?.getSelectedTrack(IMedia.Track.Type.Video) != null

  val hasMediaVolume: Boolean
    get() {
      val volume = mediaPlayer?.getVolume() ?: 0
      return volume > 0
    }

  fun initPlayer() {
    if (!shouldInit) return

    if (view.source != null) {
      destroyPlayer()
      createPlayer()
      MediaPlayerManager.mediaPlaybackManager.updatePlaybackSource(view)
    } else {
      view.destroyPlayer()
    }
  }

  @Suppress("OPT_IN_USAGE")
  private fun createPlayer() {
    libVlc = LibVLC(context, view.options)
    setDialogCallbacks()
    mediaPlayer = MediaPlayerCompat(libVlc!!)
    setPlayerListener()
    libVlcDispatcher = Dispatchers.IO.limitedParallelism(1)

    val source = view.source
    val autoplay = view.autoplay

    try {
      URI(source)
    } catch (_: Exception) {
      view.onEncounteredError(mapOf("message" to "Invalid source, media could not be set"))
      return
    }

    val media = createMedia(libVlc!!, source!!)
    setMediaListener(media)
    if (!autoplay) media.addOption(":start-paused")
    mediaPlayer!!.setMedia(media)
    addPlayerSlaves(view.slaves)
    attachPlayer()
    mediaPlayer!!.play()
    if (!autoplay) media.addOption(":no-start-paused")
    media.release()

    pStartTime = view.startTime
    firstPlay = true
    shouldInit = false
  }

  private fun createMedia(
    libVlc: LibVLC,
    source: String,
  ): VLCMedia {
    @Suppress("UseKtx")
    val uri = Uri.parse(source)

    val afd =
      when (uri.scheme) {
        "content" -> openContentFd(uri)
        null -> openRawFd(source)
        else -> null
      }

    return afd?.let { fd -> VLCMedia(libVlc, fd) } ?: VLCMedia(libVlc, uri)
  }

  private fun openContentFd(uri: Uri): AssetFileDescriptor? {
    sourceFd =
      try {
        context.contentResolver.openAssetFileDescriptor(uri, "r")
      } catch (_: Exception) {
        null
      }

    return sourceFd
  }

  private fun openRawFd(source: String): AssetFileDescriptor? {
    val id = getSourceId(source) ?: return null

    sourceFd =
      try {
        context.resources.openRawResourceFd(id)
      } catch (_: Exception) {
        null
      }

    return sourceFd
  }

  @Suppress("DiscouragedApi")
  private fun getSourceId(source: String): Int? =
    context.resources
      .getIdentifier(source, "raw", context.packageName)
      .takeIf { id -> id != 0 }

  fun addPlayerSlaves(slaves: List<Slave>) {
    mediaPlayer?.let { player ->
      slaves.forEach { slave ->
        val type =
          if (slave.type == "subtitle") {
            IMedia.Slave.Type.Subtitle
          } else {
            IMedia.Slave.Type.Audio
          }
        val source = slave.source
        val selected = slave.selected ?: false

        try {
          URI(source)
        } catch (_: Exception) {
          view.onEncounteredError(
            mapOf("message" to "Invalid slave, $source could not be added"),
          )
          return@forEach
        }

        player.addSlave(type, getSourceUri(source), selected)
      }
    }
  }

  private fun getSourceUri(source: String): Uri {
    @Suppress("UseKtx")
    val uri = Uri.parse(source)
    val id = getSourceId(source) ?: return uri

    val cacheDir = File(context.cacheDir, MediaPlayerConstants.SOURCE_CACHE_DIR)
    val file = File(cacheDir, source)

    try {
      cacheDir.mkdirs()
      context.resources.openRawResource(id).use { input ->
        FileOutputStream(file).use { output -> input.copyTo(output) }
      }
    } catch (_: Exception) {
      return uri
    }

    return Uri.fromFile(file)
  }

  fun destroyPlayer() {
    detachPlayer()
    releasePlayer()
    libVlc = null
    mediaPlayer = null
    vlcDialog = null
    libVlcDispatcher = null
    sourceFd = null
    pStartTime = 0L
    pPausable = false
    firstPlay = false
    skipRepeat = false
    shouldInit = false
    MediaPlayerManager.audioFocusManager.updateAudioFocus()
    MediaPlayerManager.keepAwakeManager.deactivate(view)
  }

  private fun releasePlayer() {
    libVlcDispatcher?.let { dispatcher ->
      val vlc = libVlc
      val player = mediaPlayer
      val fd = sourceFd

      player?.setEventListener(null) // Must run before release

      CoroutineScope(dispatcher).launch {
        vlc?.release()
        player?.release()
        fd?.close()
      }
    }
  }

  fun resetPlayer() {
    detachPlayer()
    attachPlayer()
  }

  private fun attachPlayer() {
    attachPlayerView(video)
    addPlayerView(video)
  }

  private fun detachPlayer() {
    detachPlayerView()

    if (view.windowVisibility == View.VISIBLE) {
      removePlayerView(video)
    }
  }

  private fun attachPlayerView(layout: VLCVideoLayout) {
    mediaPlayer?.let { player ->
      val attached = player.getVLCVout().areViewsAttached()

      if (!attached) {
        player.attachViews(
          layout,
          MediaPlayerConstants.DISPLAY_MANAGER,
          MediaPlayerConstants.ENABLE_SUBTITLES,
          MediaPlayerConstants.USE_TEXTURE_VIEW,
        )
        surfaceKeeper = getTextureView(layout)?.let { texture -> SurfaceTextureKeeper(texture) }
      }
    }
  }

  private fun detachPlayerView() {
    mediaPlayer?.let { player ->
      val attached = player.getVLCVout().areViewsAttached()

      if (attached) {
        player.detachViews()
        surfaceKeeper = null
      }
    }
  }

  fun reparentPlayerView(parent: ViewGroup) {
    val current = video.parent as? ViewGroup

    if (current != parent) {
      current?.removeView(video)
      parent.addView(video)
    }
  }

  private fun addPlayerView(layout: VLCVideoLayout) {
    val parent = layout.parent as? ViewGroup

    if (parent == null) {
      view.addView(layout)
    }
  }

  private fun removePlayerView(layout: VLCVideoLayout) {
    val parent = layout.parent as? ViewGroup

    if (parent != null) {
      view.removeView(layout)
    }
  }

  fun getTextureView(layout: VLCVideoLayout): TextureView? =
    layout.findViewById(org.videolan.R.id.texture_video)

  fun setupPlayer() {
    view.post {
      mediaPlayer?.let { player ->
        setPlayerScale()
        player.setRate(view.rate.toFloat())
        if (pStartTime > 0) player.setTime(pStartTime)

        // Negative volume workaround
        retryUntil {
          mediaPlayer?.setVolume(view.pVolume)

          return@retryUntil false
        }

        retryUntil {
          if (hasMediaVolume) {
            MediaPlayerManager.audioFocusManager.updateAudioFocus()
          }

          return@retryUntil hasMediaVolume
        }

        MediaPlayerManager.mediaPlaybackManager.updatePlaybackPosition(
          view,
          time = pStartTime.takeIf { time -> time > 0 },
          rate = view.rate.toFloat(),
        )

        pStartTime = 0L
      }
    }
  }

  fun setPlayerTracks() {
    mediaPlayer?.let { player ->
      fun selectTrack(
        index: Int,
        type: Int,
      ) {
        val tracks = player.getTracks(type)
        val track = tracks?.getOrNull(index)

        if (index == -1) {
          player.unselectTrackType(type)
        } else if (track != null) {
          player.selectTrack(track.id)
        }
      }

      val audioTrack = view.tracks?.audio
      val videoTrack = view.tracks?.video
      val spuTrack = view.tracks?.subtitle

      audioTrack?.let { track -> selectTrack(track, IMedia.Track.Type.Audio) }
      videoTrack?.let { track -> selectTrack(track, IMedia.Track.Type.Video) }
      spuTrack?.let { track -> selectTrack(track, IMedia.Track.Type.Text) }
    }
  }

  fun setPlayerDelays() {
    mediaPlayer?.let { player ->
      val audioDelay = view.delays?.audio
      val spuDelay = view.delays?.subtitle

      audioDelay?.let { delay -> player.setAudioDelay(delay * 1_000) }
      spuDelay?.let { delay -> player.setSpuDelay(delay * 1_000) }
    }
  }

  fun setPlayerScale() {
    mediaPlayer?.let { player ->
      if (view.scale > 0) {
        player.setScale(view.scale.toFloat())
      } else {
        player.setVideoScale(VLCMediaPlayer.ScaleType.SURFACE_BEST_FIT)
      }
    }
  }

  fun setContentFit() {
    view.post {
      getTextureView(video)?.let { textureView ->
        val matrix = Matrix()

        val video =
          getVideoTrack()
            ?.let { track -> getVideoSize(track) }
            ?.takeIf { size -> size.width > 0 && size.height > 0 }

        if (video != null) {
          val viewWidth = textureView.width.toFloat()
          val viewHeight = textureView.height.toFloat()

          val videoWidth = video.width.toFloat()
          val videoHeight = video.height.toFloat()

          val viewAspect = viewWidth / viewHeight
          val videoAspect = videoWidth / videoHeight

          val pivotX = viewWidth / 2f
          val pivotY = viewHeight / 2f

          when (view.contentFit) {
            VideoContentFit.CONTAIN -> {
              // No scaling required
            }

            VideoContentFit.COVER -> {
              val scale =
                if (videoAspect > viewAspect) {
                  videoAspect / viewAspect
                } else {
                  viewAspect / videoAspect
                }

              matrix.setScale(scale, scale, pivotX, pivotY)
            }

            VideoContentFit.FILL -> {
              var scaleX = 1f
              var scaleY = 1f

              if (videoAspect > viewAspect) {
                scaleY = videoAspect / viewAspect
              } else {
                scaleX = viewAspect / videoAspect
              }

              matrix.setScale(scaleX, scaleY, pivotX, pivotY)
            }
          }
        }

        textureView.setTransform(matrix)
      }

      MediaPlayerManager.pictureInPictureManager.updatePipParams(view)
    }
  }

  fun withPlayer(
    message: String = "Player not available",
    block: (VLCMediaPlayer) -> Unit,
  ) {
    val player = mediaPlayer

    if (player != null) {
      block(player)
    } else {
      view.onEncounteredError(mapOf("message" to message))
    }
  }

  fun withPlayerAsync(
    message: String = "Player not available",
    block: (VLCMediaPlayer) -> Unit,
  ) {
    val dispatcher = libVlcDispatcher
    val player = mediaPlayer

    if (dispatcher != null && player != null) {
      CoroutineScope(dispatcher).launch {
        block(player)
      }
    } else {
      view.onEncounteredError(mapOf("message" to message))
    }
  }

  inline fun <reified T : VLCDialog> withDialog(block: (T) -> Unit) {
    when (val dialog = vlcDialog) {
      is T -> {
        vlcDialog = null
        block(dialog)
      }

      else -> {
        view.onEncounteredError(mapOf("message" to "Dialog not available"))
      }
    }
  }

  fun onStartPictureInPicture() {
    view.onPictureInPictureStart(Unit)
    MediaPlayerManager.pictureInPictureManager.layoutForPipEnter(view)
  }

  fun onStopPictureInPicture() {
    view.onPictureInPictureStop(Unit)
    MediaPlayerManager.pictureInPictureManager.layoutForPipExit(view)
  }

  fun getVideoTrack(): IMedia.VideoTrack? =
    mediaPlayer?.getSelectedTrack(IMedia.Track.Type.Video) as? IMedia.VideoTrack

  fun getVideoSize(track: IMedia.VideoTrack): Size {
    var width = track.width
    var height = track.height

    if (track.sarNum > 0 && track.sarDen > 0) {
      if (track.sarNum >= track.sarDen) {
        width = (width.toLong() * track.sarNum / track.sarDen).toInt()
      } else {
        height = (height.toLong() * track.sarDen / track.sarNum).toInt()
      }
    }

    return when (track.orientation) {
      IMedia.VideoTrack.Orientation.LeftTop,
      IMedia.VideoTrack.Orientation.LeftBottom,
      IMedia.VideoTrack.Orientation.RightTop,
      IMedia.VideoTrack.Orientation.RightBottom,
      -> Size(height, width)

      else -> Size(width, height)
    }
  }

  fun getMetadata(): Metadata {
    val media = mediaPlayer?.getMedia() ?: return Metadata()

    val title = media.getMeta(IMedia.Meta.Title)
    val artist = media.getMeta(IMedia.Meta.Artist)
    val album = media.getMeta(IMedia.Meta.Album)
    val artworkURL = media.getMeta(IMedia.Meta.ArtworkURL)

    media.release()

    return Metadata(
      title = title,
      artist = artist,
      album = album,
      artworkURL = artworkURL,
    )
  }

  fun getMediaTracks(): MediaTracks {
    val player = mediaPlayer ?: return MediaTracks()

    val audios =
      player
        .getTracks(
          IMedia.Track.Type.Audio,
        )?.mapIndexed { index, track ->
          val audio = track as? IMedia.AudioTrack
          val channels = audio?.channels ?: 0
          val language = track.language ?: MediaPlayerConstants.UNDETERMINED_LANGUAGE

          AudioTrack(
            id = index,
            name = track.name,
            language = language,
            channels = channels,
            selected = track.selected,
          )
        } ?: emptyList()
    val videos =
      player
        .getTracks(
          IMedia.Track.Type.Video,
        )?.mapIndexed { index, track ->
          val video = track as? IMedia.VideoTrack
          val size = video?.let(::getVideoSize)
          val width = size?.width ?: 0
          val height = size?.height ?: 0
          val frameRate =
            if (video != null && video.frameRateDen != 0) {
              video.frameRateNum.toDouble() / video.frameRateDen.toDouble()
            } else {
              0.0
            }
          val bitrate = track.bitrate
          val language = track.language ?: MediaPlayerConstants.UNDETERMINED_LANGUAGE

          VideoTrack(
            id = index,
            name = track.name,
            language = language,
            width = width,
            height = height,
            frameRate = frameRate,
            bitrate = bitrate,
            selected = track.selected,
          )
        } ?: emptyList()
    val subtitles =
      player
        .getTracks(
          IMedia.Track.Type.Text,
        )?.mapIndexed { index, track ->
          val language = track.language ?: MediaPlayerConstants.UNDETERMINED_LANGUAGE

          SubtitleTrack(
            id = index,
            name = track.name,
            language = language,
            selected = track.selected,
          )
        } ?: emptyList()

    val disableAudioTrack =
      AudioTrack(
        id = -1,
        name = "Disable",
        selected = audios.none { track -> track.selected },
      )
    val disableVideoTrack =
      VideoTrack(
        id = -1,
        name = "Disable",
        selected = videos.none { track -> track.selected },
      )
    val disableSubtitleTrack =
      SubtitleTrack(
        id = -1,
        name = "Disable",
        selected = subtitles.none { track -> track.selected },
      )

    val audio = listOf(disableAudioTrack) + audios
    val video = listOf(disableVideoTrack) + videos
    val subtitle = listOf(disableSubtitleTrack) + subtitles

    return MediaTracks(
      audio = audio,
      video = video,
      subtitle = subtitle,
    )
  }

  fun retryUntil(
    maxRetries: Int = MediaPlayerConstants.MAX_RETRY_COUNT,
    retry: Int = 0,
    block: (isLastAttempt: Boolean) -> Boolean,
  ) {
    val isLastAttempt = retry >= maxRetries
    val isDone = block(isLastAttempt)

    if (!isDone && !isLastAttempt) {
      val wait = if (retry > 0) MediaPlayerConstants.RETRY_INTERVAL_MS else 0L

      view.postDelayed({
        retryUntil(maxRetries, retry + 1, block)
      }, wait)
    }
  }
}

private fun MediaPlayer.setPlayerListener() {
  mediaPlayer?.let { player ->
    player.setEventListener(
      EventListener { event ->
        val type = event.type

        when (type) {
          Event.Buffering -> {
            view.onBuffering(mapOf("value" to event.getBuffering() / 100))
          }

          Event.Playing,
          Event.Paused,
          Event.Stopped,
          -> {
            val willRepeat = type == Event.Stopped && view.repeat && !skipRepeat

            if (type == Event.Playing) {
              view.onPlaying(Unit)

              if (firstPlay) {
                setupPlayer()
                setPlayerTracks()
                setPlayerDelays()

                firstPlay = false
              }

              skipRepeat = false
            }

            if (type == Event.Paused) {
              view.onPaused(Unit)
            }

            if (type == Event.Stopped) {
              view.onStopped(Unit)
              resetPlayer()

              if (willRepeat) {
                view.play()
              }

              firstPlay = true
            }

            if (!willRepeat) {
              MediaPlayerManager.mediaPlaybackManager.refreshPlaybackView(view)
            }

            MediaPlayerManager.audioFocusManager.updateAudioFocus()
            MediaPlayerManager.keepAwakeManager.toggleKeepAwake(view)
            MediaPlayerManager.pictureInPictureManager.refreshPipView(view)
          }

          Event.EncounteredError -> {
            view.onEncounteredError(mapOf("message" to "Player encountered an error"))
            skipRepeat = true
          }

          Event.TimeChanged -> {
            view.onTimeChanged(mapOf("value" to player.getTime()))
          }

          Event.PositionChanged -> {
            view.onPositionChanged(mapOf("value" to player.getPosition()))
          }

          Event.SeekableChanged -> {
            view.onSeekableChanged(mapOf("value" to event.getSeekable()))
            MediaPlayerManager.mediaPlaybackManager.updatePlaybackCapabilities(view)
            MediaPlayerManager.pictureInPictureManager.updatePipParams(view)
          }

          Event.PausableChanged -> {
            pPausable = event.getPausable()
            view.onPausableChanged(mapOf("value" to pPausable))
            MediaPlayerManager.mediaPlaybackManager.updatePlaybackCapabilities(view)
            MediaPlayerManager.pictureInPictureManager.updatePipParams(view)
          }

          Event.LengthChanged -> {
            view.onLengthChanged(mapOf("value" to event.getLengthChanged()))
            MediaPlayerManager.mediaPlaybackManager.updatePlaybackMetadata(view)
          }

          Event.ESAdded -> {
            view.onESAdded(getMediaTracks())
          }

          Event.ESDeleted -> {
            view.onESDeleted(getMediaTracks())
          }

          Event.ESSelected -> {
            view.onESSelected(getMediaTracks())

            if (event.getEsChangedType() == IMedia.Track.Type.Video) {
              setContentFit()
              MediaPlayerManager.keepAwakeManager.toggleKeepAwake(view)
            }
          }

          Event.RecordChanged -> {
            view.onRecordChanged(mapOf("path" to event.getRecordPath()))
          }
        }
      },
    )
  }
}

private fun MediaPlayer.setMediaListener(media: VLCMedia) {
  media.setEventListener(
    IMedia.EventListener { event ->
      when (event.type) {
        IMedia.Event.MetaChanged -> {
          view.onMetaChanged(getMetadata())
          MediaPlayerManager.mediaPlaybackManager.updatePlaybackMetadata(view)
        }
      }
    },
  )
}

private fun MediaPlayer.setDialogCallbacks() {
  libVlc?.let { libVlc ->
    VLCDialog.setCallbacks(
      libVlc,
      object : VLCDialog.Callbacks {
        override fun onDisplay(dialog: VLCDialog.ErrorMessage) {
          vlcDialog = dialog

          val dialog =
            Dialog(
              type = "error",
              title = dialog.getTitle(),
              text = dialog.getText(),
            )

          view.onDialogDisplay(dialog)
        }

        override fun onDisplay(dialog: VLCDialog.LoginDialog) {
          vlcDialog = dialog

          val dialog =
            Dialog(
              type = "login",
              title = dialog.getTitle(),
              text = dialog.getText(),
            )

          view.onDialogDisplay(dialog)
        }

        override fun onDisplay(dialog: VLCDialog.QuestionDialog) {
          vlcDialog = dialog

          val dialog =
            Dialog(
              type = "question",
              title = dialog.getTitle(),
              text = dialog.getText(),
              cancelText = dialog.getCancelText(),
              action1Text = dialog.getAction1Text(),
              action2Text = dialog.getAction2Text(),
            )

          view.onDialogDisplay(dialog)
        }

        override fun onDisplay(dialog: VLCDialog.ProgressDialog) {
          vlcDialog = dialog

          val dialog =
            Dialog(
              type = "progress",
              title = dialog.getTitle(),
              text = dialog.getText(),
              cancelText = dialog.getCancelText(),
            )

          view.onDialogDisplay(dialog)
        }

        override fun onProgressUpdate(dialog: VLCDialog.ProgressDialog) {
          view.onDialogProgress(mapOf("value" to dialog.getPosition()))
        }

        override fun onCanceled(dialog: VLCDialog) {
          val prevDialog = vlcDialog

          if (prevDialog == dialog) {
            view.onDialogCanceled(Unit)
            vlcDialog = null
          }
        }
      },
    )
  }
}
