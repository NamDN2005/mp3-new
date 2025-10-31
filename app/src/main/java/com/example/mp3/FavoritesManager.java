package com.example.mp3;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FavoritesManager {

    private static final String PREFS_NAME = "FavoritePrefs";
    private static final String FAVORITES_KEY = "Favorites";
    private final SharedPreferences sharedPreferences;
    private final Gson gson = new Gson();

    public FavoritesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public List<Track> getFavorites() {
        String json = sharedPreferences.getString(FAVORITES_KEY, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<Track>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void saveFavorites(List<Track> favorites) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String json = gson.toJson(favorites);
        editor.putString(FAVORITES_KEY, json);
        editor.apply();
    }

    public boolean isFavorite(Track track) {
        List<Track> favorites = getFavorites();
        for (Track favoriteTrack : favorites) {
            if (favoriteTrack.getData().equals(track.getData())) {
                return true;
            }
        }
        return false;
    }

    public void addFavorite(Track track) {
        List<Track> favorites = getFavorites();
        if (!isFavorite(track)) {
            favorites.add(track);
            saveFavorites(favorites);
        }
    }

    public void removeFavorite(Track track) {
        List<Track> favorites = getFavorites();
        for (int i = 0; i < favorites.size(); i++) {
            if (favorites.get(i).getData().equals(track.getData())) {
                favorites.remove(i);
                break;
            }
        }
        saveFavorites(favorites);
    }
}
