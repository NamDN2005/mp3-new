package com.example.mp3;

import java.io.Serializable;

public class Track implements Serializable {
    private final String title;
    private final String artist;
    private final String data;
    private final String albumArtUri;

    public Track(String title, String artist, String data, String albumArtUri) {
        this.title = title;
        this.artist = artist;
        this.data = data;
        this.albumArtUri = albumArtUri;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getData() {
        return data;
    }

    public String getAlbumArtUri() {
        return albumArtUri;
    }
}
