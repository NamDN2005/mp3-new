package com.example.mp3;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class RecentsManager {

    private static final String PREFS_NAME = "RecentPrefs";
    private static final String RECENTS_KEY = "Recents";
    private static final int MAX_RECENTS = 50; // Keep history of last 50 tracks

    private final SharedPreferences sharedPreferences;
    private final Gson gson = new Gson();

    public RecentsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public List<Track> getRecents() {
        String json = sharedPreferences.getString(RECENTS_KEY, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<Track>>() {}.getType();
        return gson.fromJson(json, type);
    }

    private void saveRecents(List<Track> recents) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String json = gson.toJson(recents);
        editor.putString(RECENTS_KEY, json);
        editor.apply();
    }

    public void addRecent(Track track) {
        List<Track> recents = getRecents();

        // Remove any existing instance of the same track to avoid duplicates
        for (int i = 0; i < recents.size(); i++) {
            if (recents.get(i).getData().equals(track.getData())) {
                recents.remove(i);
                break;
            }
        }

        // Add the new track to the top of the list
        recents.add(0, track);

        // Limit the history size
        if (recents.size() > MAX_RECENTS) {
            recents = recents.subList(0, MAX_RECENTS);
        }

        saveRecents(recents);
    }
}
