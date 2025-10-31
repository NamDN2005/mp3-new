package com.example.mp3;

import android.content.ComponentName;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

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
    private ImageButton favoriteButton;

    private FavoritesManager favoritesManager;
    private RecentsManager recentsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        favoritesManager = new FavoritesManager(this);
        recentsManager = new RecentsManager(this);

        playerView = findViewById(R.id.player_view);
        albumArtImageView = findViewById(R.id.album_art_image_view);
        trackTitleTextView = findViewById(R.id.player_track_title);
        trackArtistTextView = findViewById(R.id.player_track_artist);
        favoriteButton = findViewById(R.id.favorite_button);

        // The activity might be opened without intent extras if coming from a notification
        if (getIntent().hasExtra("tracks")) {
            tracks = (ArrayList<Track>) getIntent().getSerializableExtra("tracks");
            currentTrackIndex = getIntent().getIntExtra("currentTrackIndex", 0);
        }

        setupFavoriteButtonListener();
    }

    @Override
    protected void onStart() {
        super.onStart();
        initializeMediaController();
    }

    private void initializeMediaController() {
        SessionToken sessionToken = new SessionToken(this, new ComponentName(this, PlaybackService.class));
        ListenableFuture<MediaController> controllerFuture = new MediaController.Builder(this, sessionToken).buildAsync();

        controllerFuture.addListener(() -> {
            try {
                mediaController = controllerFuture.get();
                playerView.setPlayer(mediaController);

                mediaController.addListener(new Player.Listener() {
                    @Override
                    public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
                        updateUiForCurrentTrack();
                        Track currentTrack = getCurrentTrack();
                        if (currentTrack != null) {
                            recentsManager.addRecent(currentTrack);
                        }
                    }
                });

                // If PlayerActivity is opened from a list, set the new playlist
                if (tracks != null && !tracks.isEmpty()) {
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
                    // Clear tracks so it doesn't re-set the playlist on configuration change
                    tracks = null; 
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

    private void setupFavoriteButtonListener() {
        favoriteButton.setOnClickListener(v -> {
            Track currentTrack = getCurrentTrack();
            if (currentTrack == null) {
                Toast.makeText(this, "Không có bài hát nào đang phát", Toast.LENGTH_SHORT).show();
                return;
            }

            if (favoritesManager.isFavorite(currentTrack)) {
                favoritesManager.removeFavorite(currentTrack);
                favoriteButton.setImageResource(android.R.drawable.btn_star_big_off);
            } else {
                favoritesManager.addFavorite(currentTrack);
                favoriteButton.setImageResource(android.R.drawable.btn_star_big_on);
            }
        });
    }

    private void updateUiForCurrentTrack() {
        Track currentTrack = getCurrentTrack();
        if (currentTrack == null) {
            // Try to find track info from MediaController metadata
            if (mediaController != null && mediaController.getCurrentMediaItem() != null) {
                MediaItem mediaItem = mediaController.getCurrentMediaItem();
                trackTitleTextView.setText(mediaItem.mediaMetadata.title);
                trackArtistTextView.setText(mediaItem.mediaMetadata.artist);
                Glide.with(this).load(mediaItem.mediaMetadata.artworkUri).into(albumArtImageView);
                // You might need a way to get the full Track object to check favorite status
            }
            return;
        }

        trackTitleTextView.setText(currentTrack.getTitle());
        trackArtistTextView.setText(currentTrack.getArtist());

        Uri albumArtUri = Uri.parse(currentTrack.getAlbumArtUri());
        Glide.with(this)
                .load(albumArtUri)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(albumArtImageView);

        if (favoritesManager.isFavorite(currentTrack)) {
            favoriteButton.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            favoriteButton.setImageResource(android.R.drawable.btn_star_big_off);
        }
    }

    private Track getCurrentTrack() {
        if (mediaController == null) return null;
        
        MediaItem currentItem = mediaController.getCurrentMediaItem();
        if (currentItem == null) return null;
        
        return new Track(
            currentItem.mediaMetadata.title != null ? currentItem.mediaMetadata.title.toString() : "",
            currentItem.mediaMetadata.artist != null ? currentItem.mediaMetadata.artist.toString() : "",
            currentItem.mediaId != null ? currentItem.mediaId : "",
            currentItem.mediaMetadata.artworkUri != null ? currentItem.mediaMetadata.artworkUri.toString() : ""
        );
    }
}
