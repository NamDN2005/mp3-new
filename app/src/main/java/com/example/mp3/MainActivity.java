package com.example.mp3;

import android.Manifest;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;

public class MainActivity extends AppCompatActivity implements PlaylistAdapter.OnPlaylistInteractionListener {

    private List<Track> allTracks = new ArrayList<>();
    private TrackAdapter trackAdapter;
    private PlaylistAdapter playlistAdapter;
    private FavoritesManager favoritesManager;
    private RecentsManager recentsManager;
    private PlaylistManager playlistManager;

    private int currentListState = R.id.navigation_home;

    private TextView screenTitle;
    private BottomNavigationView bottomNavigationView;
    private SearchView searchView;
    private Button createPlaylistButton;
    private RecyclerView recyclerView;

    // Mini Player Views
    private ConstraintLayout miniPlayerContainer;
    private ImageView miniAlbumArt;
    private TextView miniTrackTitle;
    private ImageButton miniPlayPauseButton;
    private ImageButton miniPrevButton;
    private ImageButton miniNextButton;

    private MediaController mediaController;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Toast.makeText(this, "Permission granted!", Toast.LENGTH_SHORT).show();
                    scanForMusic();
                } else {
                    Toast.makeText(this, "Permission denied. Cannot access media files.", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Managers
        favoritesManager = new FavoritesManager(this);
        recentsManager = new RecentsManager(this);
        playlistManager = new PlaylistManager(this);

        // Initialize Views
        screenTitle = findViewById(R.id.screen_title);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        searchView = findViewById(R.id.search_view);
        createPlaylistButton = findViewById(R.id.create_playlist_button);
        recyclerView = findViewById(R.id.tracks_recycler_view);

        // Initialize Mini Player Views
        miniPlayerContainer = findViewById(R.id.mini_player_container);
        miniAlbumArt = findViewById(R.id.mini_album_art);
        miniTrackTitle = findViewById(R.id.mini_track_title);
        miniPlayPauseButton = findViewById(R.id.mini_play_pause_button);
        miniPrevButton = findViewById(R.id.mini_prev_button);
        miniNextButton = findViewById(R.id.mini_next_button);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        trackAdapter = new TrackAdapter(new ArrayList<>(), this);
        playlistAdapter = new PlaylistAdapter(new ArrayList<>(), this);

        // Setup UI components
        setupSearchView();
        setupBottomNavigation();
        setupCreatePlaylistButton();
        setupMiniPlayer();
        requestPermissions();
    }

    @Override
    protected void onStart() {
        super.onStart();
        initializeMediaController();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateTrackList();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mediaController != null) {
            mediaController.release();
            mediaController = null;
        }
    }

    // Playlist Interaction Listener Implementation
    @Override
    public void onPlaylistClicked(Playlist playlist) {
        Intent intent = new Intent(this, PlaylistTracksActivity.class);
        intent.putExtra(PlaylistTracksActivity.EXTRA_PLAYLIST_NAME, playlist.getName());
        startActivity(intent);
    }

    @Override
    public void onPlaylistLongClicked(Playlist playlist) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa Playlist")
                .setMessage("Bạn có chắc muốn xóa playlist '" + playlist.getName() + "'?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    playlistManager.deletePlaylist(playlist.getName());
                    updateTrackList(); // Refresh the view
                    Toast.makeText(this, "Đã xóa playlist '" + playlist.getName() + "'", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void initializeMediaController() {
        SessionToken sessionToken = new SessionToken(this, new ComponentName(this, PlaybackService.class));
        ListenableFuture<MediaController> controllerFuture = new MediaController.Builder(this, sessionToken).buildAsync();
        controllerFuture.addListener(() -> {
            try {
                mediaController = controllerFuture.get();
                mediaController.addListener(new Player.Listener() {
                    @Override
                    public void onIsPlayingChanged(boolean isPlaying) {
                        updateMiniPlayerState();
                    }

                    @Override
                    public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
                        updateMiniPlayerState();
                    }
                });
                updateMiniPlayerState();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, MoreExecutors.directExecutor());
    }

    private void updateMiniPlayerState() {
        if (mediaController == null || mediaController.getMediaItemCount() == 0) {
            miniPlayerContainer.setVisibility(View.GONE);
            return;
        }

        miniPlayerContainer.setVisibility(View.VISIBLE);
        MediaItem currentItem = mediaController.getCurrentMediaItem();
        if (currentItem != null && currentItem.mediaMetadata != null) {
            miniTrackTitle.setText(currentItem.mediaMetadata.title);
            Glide.with(this)
                    .load(currentItem.mediaMetadata.artworkUri)
                    .placeholder(R.mipmap.ic_launcher_round)
                    .into(miniAlbumArt);
        }

        if (mediaController.isPlaying()) {
            miniPlayPauseButton.setImageResource(android.R.drawable.ic_media_pause);
        } else {
            miniPlayPauseButton.setImageResource(android.R.drawable.ic_media_play);
        }

        miniPrevButton.setEnabled(mediaController.hasPreviousMediaItem());
        miniNextButton.setEnabled(mediaController.hasNextMediaItem());
    }

    private void setupMiniPlayer() {
        miniPlayPauseButton.setOnClickListener(v -> {
            if (mediaController != null) {
                if (mediaController.isPlaying()) {
                    mediaController.pause();
                } else {
                    mediaController.play();
                }
            }
        });

        miniPrevButton.setOnClickListener(v -> {
            if (mediaController != null) {
                mediaController.seekToPreviousMediaItem();
            }
        });

        miniNextButton.setOnClickListener(v -> {
            if (mediaController != null) {
                mediaController.seekToNextMediaItem();
            }
        });

        miniPlayerContainer.setOnClickListener(v -> {
            Intent intent = new Intent(this, PlayerActivity.class);
            startActivity(intent);
        });
    }

    private void setupCreatePlaylistButton() {
        createPlaylistButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Tên Playlist mới");

            final EditText input = new EditText(this);
            input.setInputType(InputType.TYPE_CLASS_TEXT);
            builder.setView(input);

            builder.setPositiveButton("Tạo", (dialog, which) -> {
                String playlistName = input.getText().toString().trim();
                if (!playlistName.isEmpty()) {
                    playlistManager.createPlaylist(playlistName);
                    updateTrackList();
                }
            });
            builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());

            builder.show();
        });
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (currentListState != R.id.navigation_playlists) filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (currentListState != R.id.navigation_playlists) filter(newText);
                return true;
            }
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            currentListState = item.getItemId();
            updateTrackList();
            return true;
        });
    }

    private void updateTrackList() {
        if (currentListState == R.id.navigation_playlists) {
            screenTitle.setText("Playlists");
            searchView.setVisibility(View.GONE);
            createPlaylistButton.setVisibility(View.VISIBLE);
            recyclerView.setAdapter(playlistAdapter);
            playlistAdapter.updateList(playlistManager.getAllPlaylists());
        } else {
            searchView.setVisibility(View.VISIBLE);
            createPlaylistButton.setVisibility(View.GONE);
            recyclerView.setAdapter(trackAdapter);

            if (currentListState == R.id.navigation_favorites) {
                screenTitle.setText("Yêu thích");
                trackAdapter.updateList(favoritesManager.getFavorites());
            } else if (currentListState == R.id.navigation_recents) {
                screenTitle.setText("Gần đây");
                trackAdapter.updateList(recentsManager.getRecents());
            } else { // Home
                screenTitle.setText("Trang chủ");
                trackAdapter.updateList(allTracks);
            }
        }
    }

    private void filter(String query) {
        List<Track> sourceList;
        if (currentListState == R.id.navigation_favorites) {
            sourceList = favoritesManager.getFavorites();
        } else if (currentListState == R.id.navigation_recents) {
            sourceList = recentsManager.getRecents();
        } else {
            sourceList = allTracks;
        }

        List<Track> filteredList = new ArrayList<>();
        if (query.isEmpty()) {
            filteredList.addAll(sourceList);
        } else {
            String filterPattern = query.toLowerCase().trim();
            for (Track track : sourceList) {
                if (track.getTitle().toLowerCase().contains(filterPattern) ||
                        track.getArtist().toLowerCase().contains(filterPattern)) {
                    filteredList.add(track);
                }
            }
        }
        trackAdapter.updateList(filteredList);
    }

    private void requestPermissions() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_AUDIO;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            scanForMusic();
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private void scanForMusic() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            List<Track> scannedTracks = new ArrayList<>();
            ContentResolver contentResolver = getContentResolver();
            Uri musicUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            String[] projection = {
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.DATA,
                    MediaStore.Audio.Media.ALBUM_ID
            };

            Cursor cursor = contentResolver.query(musicUri, projection, null, null, null);

            if (cursor != null) {
                int titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
                int artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                int albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID);

                Uri sArtworkUri = Uri.parse("content://media/external/audio/albumart");

                while (cursor.moveToNext()) {
                    String title = cursor.getString(titleColumn);
                    String artist = cursor.getString(artistColumn);
                    String data = cursor.getString(dataColumn);
                    long albumId = cursor.getLong(albumIdColumn);
                    Uri albumArtUri = ContentUris.withAppendedId(sArtworkUri, albumId);

                    scannedTracks.add(new Track(title, artist, data, albumArtUri.toString()));
                }
                cursor.close();
            }

            handler.post(() -> {
                allTracks.clear();
                allTracks.addAll(scannedTracks);
                updateTrackList();
            });
        });
    }
}