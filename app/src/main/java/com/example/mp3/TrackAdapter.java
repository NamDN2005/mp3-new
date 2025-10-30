package com.example.mp3;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class TrackAdapter extends RecyclerView.Adapter<TrackAdapter.TrackViewHolder> {

    private final List<Track> tracks;

    public TrackAdapter(List<Track> tracks) {
        this.tracks = tracks;
    }

    @NonNull
    @Override
    public TrackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.track_item, parent, false);
        return new TrackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrackViewHolder holder, int position) {
        Track track = tracks.get(position);
        holder.trackTitle.setText(track.getTitle());
        holder.trackArtist.setText(track.getArtist());

        Uri albumArtUri = Uri.parse(track.getAlbumArtUri());
        Glide.with(holder.itemView.getContext())
                .load(albumArtUri)
                .placeholder(R.mipmap.ic_launcher_round) // A round placeholder
                .error(R.mipmap.ic_launcher_round)
                .into(holder.trackAlbumArt);

        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, PlayerActivity.class);
            intent.putExtra("tracks", new ArrayList<>(tracks));
            intent.putExtra("currentTrackIndex", position);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return tracks.size();
    }

    public static class TrackViewHolder extends RecyclerView.ViewHolder {
        public final ImageView trackAlbumArt;
        public final TextView trackTitle;
        public final TextView trackArtist;

        public TrackViewHolder(@NonNull View itemView) {
            super(itemView);
            trackAlbumArt = itemView.findViewById(R.id.track_album_art);
            trackTitle = itemView.findViewById(R.id.track_title);
            trackArtist = itemView.findViewById(R.id.track_artist);
        }
    }


}
