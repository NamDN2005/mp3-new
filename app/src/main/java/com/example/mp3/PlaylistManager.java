package com.example.mp3;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class PlaylistManager {

    private static final String PREFS_NAME = "PlaylistPrefs";
    private static final String PLAYLISTS_KEY = "Playlists";
    private final SharedPreferences sharedPreferences;
    private final Gson gson = new Gson();

    public PlaylistManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public List<Playlist> getAllPlaylists() {
        String json = sharedPreferences.getString(PLAYLISTS_KEY, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<Playlist>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void saveAllPlaylists(List<Playlist> playlists) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String json = gson.toJson(playlists);
        editor.putString(PLAYLISTS_KEY, json);
        editor.apply();
    }

    public void createPlaylist(String name) {
        List<Playlist> playlists = getAllPlaylists();
        for (Playlist playlist : playlists) {
            if (playlist.getName().equalsIgnoreCase(name)) {
                // Playlist with this name already exists, do nothing.
                return;
            }
        }
        playlists.add(new Playlist(name));
        saveAllPlaylists(playlists);
    }

    public void addTrackToPlaylist(String playlistName, Track track) {
        List<Playlist> playlists = getAllPlaylists();
        for (Playlist playlist : playlists) {
            if (playlist.getName().equals(playlistName)) {
                playlist.addTrack(track);
                saveAllPlaylists(playlists);
                return;
            }
        }
    }

    public void removeTrackFromPlaylist(String playlistName, Track track) {
        List<Playlist> playlists = getAllPlaylists();
        for (Playlist playlist : playlists) {
            if (playlist.getName().equals(playlistName)) {
                playlist.removeTrack(track);
                saveAllPlaylists(playlists);
                return;
            }
        }
    }

    public void deletePlaylist(String playlistName) {
        List<Playlist> playlists = getAllPlaylists();
        for (int i = 0; i < playlists.size(); i++) {
            if ( playlists.get(i).getName().equals(playlistName)) {
                playlists.remove(i);
                saveAllPlaylists(playlists);
                return;
            }
        }
    }
}
