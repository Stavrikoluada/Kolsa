package com.example.kolsa.presentation.ui.player

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.kolsa.R
import com.example.kolsa.databinding.FragmentPlayerBinding
import com.example.kolsa.di.AppModule
import com.example.kolsa.presentation.common.UiState
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import kotlinx.coroutines.launch

class PlayerFragment : Fragment() {

    private var _binding: FragmentPlayerBinding? = null
    private val binding get() = _binding!!
    private var exoPlayer: ExoPlayer? = null
    private lateinit var viewModel: PlayerViewModel
    private var controlsVisible = true
    private val hideHandler = Handler(Looper.getMainLooper())
    private var hideRunnable: Runnable = Runnable {
        if (controlsVisible && exoPlayer?.isPlaying == true) {
            hideControls()
        }
    }
    private var currentSpeed = 1.0f
    private val speedOptions = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    private var currentQuality = "Auto"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val getVideoUseCase = AppModule.provideGetVideoUseCase()
        val workoutId = arguments?.getInt("workoutId") ?: -1

        viewModel = PlayerViewModel(getVideoUseCase, workoutId)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlayerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initializePlayer()
        observeViewModel()
        setupCustomControls()
        setColorBars()
    }

    private fun setColorBars() {
        requireActivity().window.apply {
            statusBarColor = Color.BLACK
            navigationBarColor = Color.BLACK
        }
    }

    private fun initializePlayer() {
        val trackSelector = DefaultTrackSelector(requireContext())
        exoPlayer = ExoPlayer.Builder(requireContext())
            .setTrackSelector(trackSelector)
            .build()
            .apply {
                binding.playerView.player = this
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        when (playbackState) {
                            Player.STATE_BUFFERING -> showLoading(true)
                            Player.STATE_READY -> {
                                showLoading(false)
                                startHideControlsTimer()
                                updatePlayPauseButtons()
                            }
                            Player.STATE_ENDED -> { }
                        }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        updatePlayPauseButtons()
                        if (isPlaying) {
                            startHideControlsTimer()
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        showError("Ошибка воспроизведения: ${error.message}")
                    }
                })
            }
    }

    private fun setupCustomControls() {
        val rootView = binding.root

        val backButton = rootView.findViewById<View>(R.id.backButton)
        backButton?.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        val speedButton = rootView.findViewById<TextView>(R.id.speedButton)
        speedButton?.setOnClickListener {
            val currentIndex = speedOptions.indexOf(currentSpeed)
            val nextIndex = (currentIndex + 1) % speedOptions.size
            currentSpeed = speedOptions[nextIndex]

            exoPlayer?.let { player ->
                val currentParams = player.playbackParameters
                val newParams = currentParams.withSpeed(currentSpeed)
                player.setPlaybackParameters(newParams)
            }

            speedButton.text = "${currentSpeed}x"
        }

        val qualityButton = rootView.findViewById<TextView>(R.id.qualityButton)
        qualityButton?.setOnClickListener { view ->
            showQualityMenu(view)
        }

        val playButton = rootView.findViewById<ImageView>(R.id.exo_play)
        playButton?.setOnClickListener {
            exoPlayer?.play()
            updatePlayPauseButtons()
        }

        val pauseButton = rootView.findViewById<ImageView>(R.id.exo_pause)
        pauseButton?.setOnClickListener {
            exoPlayer?.pause()
            updatePlayPauseButtons()
        }

        updatePlayPauseButtons()

        binding.playerView.setOnClickListener {
            toggleControlsVisibility()
        }
    }

    private fun updatePlayPauseButtons() {
        val playButton = binding.root.findViewById<ImageView>(R.id.exo_play)
        val pauseButton = binding.root.findViewById<ImageView>(R.id.exo_pause)

        exoPlayer?.let { player ->
            val isPlaying = player.isPlaying
            playButton?.visibility = if (isPlaying) View.GONE else View.VISIBLE
            pauseButton?.visibility = if (isPlaying) View.VISIBLE else View.GONE
        }
    }

    private fun showQualityMenu(view: View) {
        val popupMenu = PopupMenu(requireContext(), view)
        popupMenu.inflate(R.menu.quality_menu)

        popupMenu.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.quality_auto -> {
                    currentQuality = "Auto"
                    applyQuality("Auto")
                    true
                }
                R.id.quality_1080p -> {
                    currentQuality = "1080p"
                    applyQuality("1080p")
                    true
                }
                R.id.quality_720p -> {
                    currentQuality = "720p"
                    applyQuality("720p")
                    true
                }
                R.id.quality_480p -> {
                    currentQuality = "480p"
                    applyQuality("480p")
                    true
                }
                R.id.quality_360p -> {
                    currentQuality = "360p"
                    applyQuality("360p")
                    true
                }
                else -> false
            }
        }

        popupMenu.show()
    }

    private fun applyQuality(quality: String) {
        exoPlayer?.let { oldPlayer ->
            val currentPosition = oldPlayer.currentPosition
            val wasPlaying = oldPlayer.isPlaying

            val trackSelector = DefaultTrackSelector(requireContext())
            val parameters = trackSelector.buildUponParameters()

            when (quality) {
                "Auto" -> {
                    parameters.setMaxVideoSize(Integer.MAX_VALUE, Integer.MAX_VALUE)
                    parameters.setMaxVideoBitrate(Integer.MAX_VALUE)
                    binding.root.findViewById<TextView>(R.id.qualityButton)?.text = "Auto"
                }
                "1080p" -> {
                    parameters.setMaxVideoSize(1920, 1080)
                    parameters.setMaxVideoBitrate(8000000)
                    binding.root.findViewById<TextView>(R.id.qualityButton)?.text = "1080p"
                }
                "720p" -> {
                    parameters.setMaxVideoSize(1280, 720)
                    parameters.setMaxVideoBitrate(4000000)
                    binding.root.findViewById<TextView>(R.id.qualityButton)?.text = "720p"
                }
                "480p" -> {
                    parameters.setMaxVideoSize(854, 480)
                    parameters.setMaxVideoBitrate(1500000)
                    binding.root.findViewById<TextView>(R.id.qualityButton)?.text = "480p"
                }
                "360p" -> {
                    parameters.setMaxVideoSize(640, 360)
                    parameters.setMaxVideoBitrate(500000)
                    binding.root.findViewById<TextView>(R.id.qualityButton)?.text = "360p"
                }
            }

            trackSelector.setParameters(parameters)

            val newPlayer = ExoPlayer.Builder(requireContext())
                .setTrackSelector(trackSelector)
                .build()

            val currentMediaItem = oldPlayer.currentMediaItem
            if (currentMediaItem != null) {
                newPlayer.setMediaItem(currentMediaItem)
                newPlayer.seekTo(currentPosition)
                newPlayer.prepare()
                if (wasPlaying) {
                    newPlayer.play()
                }
            }

            binding.playerView.player = newPlayer
            exoPlayer = newPlayer

            newPlayer.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    when (playbackState) {
                        Player.STATE_BUFFERING -> showLoading(true)
                        Player.STATE_READY -> {
                            showLoading(false)
                            startHideControlsTimer()
                            updatePlayPauseButtons()
                        }
                        Player.STATE_ENDED -> { }
                    }
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    updatePlayPauseButtons()
                    if (isPlaying) {
                        startHideControlsTimer()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    showError("Ошибка воспроизведения: ${error.message}")
                }
            })

            oldPlayer.release()
            updatePlayPauseButtons()
        }
    }

    private fun toggleControlsVisibility() {
        if (controlsVisible) {
            hideControls()
        } else {
            showControls()
        }
    }

    private fun showControls() {
        controlsVisible = true
        binding.playerView.showController()
        startHideControlsTimer()
    }

    private fun hideControls() {
        controlsVisible = false
        binding.playerView.hideController()
        hideHandler.removeCallbacks(hideRunnable)
    }

    private fun startHideControlsTimer() {
        hideHandler.removeCallbacks(hideRunnable)
        hideHandler.postDelayed(hideRunnable, 3000)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.videoState.collect { state ->
                when (state) {
                    is UiState.Loading -> showLoading(true)
                    is UiState.Success -> playVideo(state.data.link)
                    is UiState.Error -> showError(state.message)
                    else -> {}
                }
            }
        }
    }

    private fun playVideo(url: String) {
        val mediaItem = MediaItem.fromUri(url)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.prepare()
        exoPlayer?.play()
        binding.playerView.visibility = View.VISIBLE

        binding.playerView.showController()
        controlsVisible = true
        startHideControlsTimer()
        updatePlayPauseButtons()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        binding.errorText.text = message
        binding.errorText.visibility = View.VISIBLE
        binding.playerView.visibility = View.GONE
    }

    override fun onPause() {
        super.onPause()
        exoPlayer?.pause()
        updatePlayPauseButtons()
    }

    override fun onStop() {
        super.onStop()
        hideHandler.removeCallbacks(hideRunnable)
        exoPlayer?.release()
        exoPlayer = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        hideHandler.removeCallbacks(hideRunnable)
        restoreWhiteBars()
        _binding = null
    }

    private fun restoreWhiteBars() {
        requireActivity().window.apply {
            statusBarColor = Color.WHITE
            navigationBarColor = Color.WHITE
        }
    }

    companion object {
        private const val ARG_WORKOUT_ID = "workoutId"

        fun newInstance(workoutId: Int): PlayerFragment {
            return PlayerFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_WORKOUT_ID, workoutId)
                }
            }
        }
    }
}