package com.example.mp3;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PlaylistTracksActivity extends AppCompatActivity {

    public static final String EXTRA_PLAYLIST_NAME = "EXTRA_PLAYLIST_NAME";

    private PlaylistManager playlistManager;
    private TrackAdapter trackAdapter;
    private String playlistName;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist_tracks);

        playlistManager = new PlaylistManager(this);
        playlistName = getIntent().getStringExtra(EXTRA_PLAYLIST_NAME);

        TextView playlistNameTitle = findViewById(R.id.playlist_name_title);
        ImageButton backButton = findViewById(R.id.back_button);
        recyclerView = findViewById(R.id.playlist_tracks_recycler_view);

        if (playlistName == null) {
            Toast.makeText(this, "Không tìm thấy playlist", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        playlistNameTitle.setText(playlistName);
        backButton.setOnClickListener(v -> finish());

        // Setup RecyclerView and Adapter once in onCreate
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        trackAdapter = new TrackAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(trackAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load/reload tracks every time the activity is resumed
        loadTracks();
    }

    private void loadTracks() {
        List<Track> tracksInPlaylist = new ArrayList<>();
        List<Playlist> allPlaylists = playlistManager.getAllPlaylists();
        for (Playlist playlist : allPlaylists) {
            if (playlist.getName().equals(playlistName)) {
                tracksInPlaylist = playlist.getTracks();
                break;
            }
        }
        trackAdapter.updateList(tracksInPlaylist);
        Toast.makeText(this, "Đã tải " + tracksInPlaylist.size() + " bài hát trong playlist.", Toast.LENGTH_SHORT).show();
    }
}
