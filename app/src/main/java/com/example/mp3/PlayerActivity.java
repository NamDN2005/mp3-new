
package com.example.mp3;

import android.content.ComponentName;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.MediaMetadata;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;

import com.bumptech.glide.Glide;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

public class PlayerActivity extends AppCompatActivity {

    private MediaController mediaController;
    private ArrayList<Track> trackQueue = new ArrayList<>();
    private int currentTrackIndex;

    private ImageView albumArtImageView;
    private TextView trackTitleTextView;
    private TextView trackArtistTextView;
    private SeekBar playerSeekBar;
    private TextView currentTimeTextView;
    private TextView totalTimeTextView;
    private ImageButton shuffleButton;
    private ImageButton previousButton;
    private ImageButton playPauseButton;
    private ImageButton nextButton;
    private ImageButton repeatButton;
    private ImageButton minimizePlayerButton;

    private RecentsManager recentsManager;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateProgressAction;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        recentsManager = new RecentsManager(this);

        // Initialize views
        albumArtImageView = findViewById(R.id.album_art_image_view);
        trackTitleTextView = findViewById(R.id.player_track_title);
        trackArtistTextView = findViewById(R.id.player_track_artist);
        playerSeekBar = findViewById(R.id.player_seek_bar);
        currentTimeTextView = findViewById(R.id.player_current_time);
        totalTimeTextView = findViewById(R.id.player_total_time);
        shuffleButton = findViewById(R.id.shuffle_button);
        previousButton = findViewById(R.id.previous_button);
        playPauseButton = findViewById(R.id.play_pause_button);
        nextButton = findViewById(R.id.next_button);
        repeatButton = findViewById(R.id.repeat_button);
        minimizePlayerButton = findViewById(R.id.minimize_player_button);

        if (getIntent().hasExtra("tracks")) {
            ArrayList<Track> tracks = (ArrayList<Track>) getIntent().getSerializableExtra("tracks");
            if (tracks != null) {
                trackQueue.clear();
                trackQueue.addAll(tracks);
            }
            currentTrackIndex = getIntent().getIntExtra("currentTrackIndex", 0);
        }


        setupButtonClickListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        initializeMediaController();
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(updateProgressAction);
        if (mediaController != null) {
            mediaController.release();
            mediaController = null;
        }
    }

    private void initializeMediaController() {
        SessionToken sessionToken = new SessionToken(this, new ComponentName(this, PlaybackService.class));
        ListenableFuture<MediaController> controllerFuture = new MediaController.Builder(this, sessionToken).buildAsync();

        controllerFuture.addListener(() -> {
            try {
                mediaController = controllerFuture.get();
                if (mediaController == null) return;

                mediaController.addListener(playerListener);

                // If the queue has been passed from another activity, set it to the controller.
                if (!trackQueue.isEmpty()) {
                    ArrayList<MediaItem> mediaItems = new ArrayList<>();
                    for (Track track : trackQueue) {
                        mediaItems.add(new MediaItem.Builder()
                                .setUri(track.getData())
                                .setMediaId(track.getData())
                                .setMediaMetadata(new MediaMetadata.Builder()
                                        .setTitle(track.getTitle())
                                        .setArtist(track.getArtist())
                                        .setArtworkUri(Uri.parse(track.getAlbumArtUri()))
                                        .build())
                                .build());
                    }
                    mediaController.setMediaItems(mediaItems, currentTrackIndex, 0);
                    mediaController.prepare();
                    mediaController.play();
                }


                syncUiWithController();

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error connecting to media service", Toast.LENGTH_SHORT).show();
            }
        }, MoreExecutors.directExecutor());
    }

    private final Player.Listener playerListener = new Player.Listener() {
        @Override
        public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
            syncUiWithController();
            Track currentTrack = getCurrentTrack();
            if (currentTrack != null) {
                recentsManager.addRecent(currentTrack);
            }
        }

        @Override
        public void onIsPlayingChanged(boolean isPlaying) {
            playPauseButton.setImageResource(isPlaying ? R.drawable.ic_pause : R.drawable.ic_play);
            if (isPlaying) {
                handler.post(updateProgressAction);
            } else {
                handler.removeCallbacks(updateProgressAction);
            }
        }

        @Override
        public void onShuffleModeEnabledChanged(boolean shuffleModeEnabled) {
            shuffleButton.setAlpha(shuffleModeEnabled ? 1.0f : 0.5f);
        }

        @Override
        public void onRepeatModeChanged(int repeatMode) {
            updateRepeatButton(repeatMode);
        }

        @Override
        public void onPlaybackStateChanged(int playbackState) {
            if (playbackState == Player.STATE_READY) {
                updateDuration(mediaController.getDuration());
            }
        }
    };

    private void syncUiWithController() {
        if (mediaController == null) return;
        updateUiForCurrentTrack();
        updateDuration(mediaController.getDuration());
        updateRepeatButton(mediaController.getRepeatMode());
        playPauseButton.setImageResource(mediaController.isPlaying() ? R.drawable.ic_pause : R.drawable.ic_play);
        shuffleButton.setAlpha(mediaController.getShuffleModeEnabled() ? 1.0f : 0.5f);

        updateProgressAction = () -> {
            if (mediaController != null && mediaController.isPlaying()) {
                long currentPosition = mediaController.getCurrentPosition();
                playerSeekBar.setProgress((int) currentPosition);
                currentTimeTextView.setText(formatDuration(currentPosition));
            }
            handler.postDelayed(updateProgressAction, 500);
        };
        handler.post(updateProgressAction);
    }

    private void setupButtonClickListeners() {
        minimizePlayerButton.setOnClickListener(v -> finish());

        playPauseButton.setOnClickListener(v -> {
            if(mediaController == null) return;
            if (mediaController.isPlaying()) {
                mediaController.pause();
            } else {
                mediaController.play();
            }
        });

        nextButton.setOnClickListener(v -> {
            if(mediaController != null) mediaController.seekToNextMediaItem();
        });

        previousButton.setOnClickListener(v -> {
            if(mediaController != null) mediaController.seekToPreviousMediaItem();
        });

        shuffleButton.setOnClickListener(v -> {
            if(mediaController != null) mediaController.setShuffleModeEnabled(!mediaController.getShuffleModeEnabled());
        });

        repeatButton.setOnClickListener(v -> {
            if(mediaController == null) return;
            int nextRepeatMode = (mediaController.getRepeatMode() + 1) % 3;
            mediaController.setRepeatMode(nextRepeatMode);
        });

        playerSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    currentTimeTextView.setText(formatDuration(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacks(updateProgressAction);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if(mediaController != null) {
                    mediaController.seekTo(seekBar.getProgress());
                    handler.post(updateProgressAction);
                }
            }
        });
    }

    private void updateUiForCurrentTrack() {
        if (mediaController == null) return;
        MediaItem mediaItem = mediaController.getCurrentMediaItem();
        if (mediaItem == null) {
            trackTitleTextView.setText("Chưa chọn bài hát");
            trackArtistTextView.setText("");
            albumArtImageView.setImageResource(R.mipmap.ic_launcher);
            return;
        }

        MediaMetadata metadata = mediaItem.mediaMetadata;
        trackTitleTextView.setText(metadata.title);
        trackArtistTextView.setText(metadata.artist);

        Glide.with(this)
                .load(metadata.artworkUri)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(albumArtImageView);
    }
    
    private void updateDuration(long duration) {
        if (duration > 0) {
            playerSeekBar.setMax((int) duration);
            totalTimeTextView.setText(formatDuration(duration));
        }
    }

    private void updateRepeatButton(int repeatMode) {
         switch (repeatMode) {
            case Player.REPEAT_MODE_ONE:
                repeatButton.setAlpha(1.0f);
                repeatButton.setImageResource(R.drawable.ic_repeat_one);
                break;
            case Player.REPEAT_MODE_ALL:
                repeatButton.setAlpha(1.0f);
                repeatButton.setImageResource(R.drawable.ic_repeat);
                break;
            default: // REPEAT_MODE_OFF
                repeatButton.setAlpha(0.5f);
                repeatButton.setImageResource(R.drawable.ic_repeat);
                break;
        }
    }

    private String formatDuration(long durationMs) {
        long seconds = (durationMs / 1000) % 60;
        long minutes = (durationMs / (1000 * 60)) % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    private Track getCurrentTrack() {
        if (mediaController == null || trackQueue.isEmpty()) return null;

        MediaItem currentItem = mediaController.getCurrentMediaItem();
        if (currentItem == null || currentItem.mediaId == null) return null;

        for (Track track : trackQueue) {
            if (Objects.equals(track.getData(), currentItem.mediaId)) {
                return track;
            }
        }
        return null;
    }
}
