package com.example.mp3;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder> {

    // Listener interface to communicate clicks back to the Activity
    public interface OnPlaylistInteractionListener {
        void onPlaylistClicked(Playlist playlist);
        void onPlaylistLongClicked(Playlist playlist);
    }

    private final List<Playlist> playlists;
    private final OnPlaylistInteractionListener listener;

    public PlaylistAdapter(List<Playlist> playlists, OnPlaylistInteractionListener listener) {
        this.playlists = playlists;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlaylistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new PlaylistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaylistViewHolder holder, int position) {
        Playlist playlist = playlists.get(position);
        holder.playlistName.setText(playlist.getName());

        // Handle regular click to open playlist
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPlaylistClicked(playlist);
            }
        });

        // Handle long click to delete playlist
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onPlaylistLongClicked(playlist);
                return true; // Consume the long click
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return playlists.size();
    }

    public void updateList(List<Playlist> newList) {
        playlists.clear();
        playlists.addAll(newList);
        notifyDataSetChanged();
    }

    public static class PlaylistViewHolder extends RecyclerView.ViewHolder {
        public final TextView playlistName;

        public PlaylistViewHolder(@NonNull View itemView) {
            super(itemView);
            playlistName = itemView.findViewById(android.R.id.text1);
        }
    }
}
