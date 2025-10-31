package com.example.mp3;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Playlist implements Serializable {
    private String name;
    private List<Track> tracks;

    public Playlist(String name) {
        this.name = name;
        this.tracks = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public List<Track> getTracks() {
        return tracks;
    }

    public void addTrack(Track track) {
        // Avoid adding duplicate tracks
        for (Track t : tracks) {
            if (t.getData().equals(track.getData())) {
                return;
            }
        }
        tracks.add(track);
    }

    public void removeTrack(Track track) {
        for (int i = 0; i < tracks.size(); i++) {
            if (tracks.get(i).getData().equals(track.getData())) {
                tracks.remove(i);
                break;
            }
        }
    }
}
