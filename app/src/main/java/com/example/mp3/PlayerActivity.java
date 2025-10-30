package com.example.mp3;

import android.content.ComponentName;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;
import androidx.media3.ui.PlayerView;

import com.bumptech.glide.Glide;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;

import java.util.ArrayList;

public class PlayerActivity extends AppCompatActivity {

    private MediaController mediaController;
    private ArrayList<Track> tracks;
    private int currentTrackIndex;

    private PlayerView playerView;
    private ImageView albumArtImageView;
    private TextView trackTitleTextView;
    private TextView trackArtistTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        // Initialize views
        playerView = findViewById(R.id.player_view);
        albumArtImageView = findViewById(R.id.album_art_image_view);
        trackTitleTextView = findViewById(R.id.player_track_title);
        trackArtistTextView = findViewById(R.id.player_track_artist);

        // Get track data from intent
        tracks = (ArrayList<Track>) getIntent().getSerializableExtra("tracks");
        currentTrackIndex = getIntent().getIntExtra("currentTrackIndex", 0);
    }

    @Override
    protected void onStart() {
        super.onStart();
        SessionToken sessionToken = new SessionToken(this, new ComponentName(this, PlaybackService.class));
        ListenableFuture<MediaController> controllerFuture = new MediaController.Builder(this, sessionToken).buildAsync();

        controllerFuture.addListener(() -> {
            try {
                mediaController = controllerFuture.get();
                playerView.setPlayer(mediaController);

                mediaController.addListener(new Player.Listener() {
                    @Override
                    public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
                        currentTrackIndex = mediaController.getCurrentMediaItemIndex();
                        updateUiForCurrentTrack();
                    }
                });

                // Only set media items if the player is new or has no items
                if (mediaController.getMediaItemCount() == 0) {
                    ArrayList<MediaItem> mediaItems = new ArrayList<>();
                    for (Track track : tracks) {
                        MediaItem.Builder mediaItemBuilder = new MediaItem.Builder()
                                .setUri(track.getData())
                                .setMediaMetadata(new androidx.media3.common.MediaMetadata.Builder()
                                        .setTitle(track.getTitle())
                                        .setArtist(track.getArtist())
                                        .setArtworkUri(Uri.parse(track.getAlbumArtUri()))
                                        .build());
                        mediaItems.add(mediaItemBuilder.build());
                    }
                    mediaController.setMediaItems(mediaItems, currentTrackIndex, 0);
                    mediaController.prepare();
                    mediaController.play();
                }

                updateUiForCurrentTrack();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, MoreExecutors.directExecutor());
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mediaController != null) {
            mediaController.release();
        }
    }

    private void updateUiForCurrentTrack() {
        if (mediaController == null || tracks == null || tracks.isEmpty()) return;
        
        currentTrackIndex = mediaController.getCurrentMediaItemIndex();
        if (currentTrackIndex < 0 || currentTrackIndex >= tracks.size()) return;

        Track currentTrack = tracks.get(currentTrackIndex);
        trackTitleTextView.setText(currentTrack.getTitle());
        trackArtistTextView.setText(currentTrack.getArtist());

        Uri albumArtUri = Uri.parse(currentTrack.getAlbumArtUri());
        Glide.with(this)
                .load(albumArtUri)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(albumArtImageView);
    }
}
