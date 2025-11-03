package com.example.mp3;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;

import java.util.ArrayList;
import java.util.List;

public class TrackAdapter extends RecyclerView.Adapter<TrackAdapter.TrackViewHolder> {

    private List<Track> tracks;
    private final Context context;
    private final FavoritesManager favoritesManager;
    private final PlaylistManager playlistManager;

    public TrackAdapter(List<Track> tracks, Context context) {
        this.tracks = tracks;
        this.context = context;
        this.favoritesManager = new FavoritesManager(context);
        this.playlistManager = new PlaylistManager(context);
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
                .placeholder(R.mipmap.ic_launcher_round)
                .error(R.mipmap.ic_launcher_round)
                .into(holder.trackAlbumArt);

        holder.optionsMenu.setOnClickListener(v -> showPopupMenu(v, track));

        holder.itemView.setOnClickListener(v -> {
            ArrayList<Track> tracksToPlay = new ArrayList<>(tracks);
            Intent intent = new Intent(context, PlayerActivity.class);
            intent.putExtra("tracks", tracksToPlay);  // Track phải Serializable
            intent.putExtra("currentTrackIndex", position);
            context.startActivity(intent);
        });

    }

    private void showPopupMenu(View view, Track track) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.getMenuInflater().inflate(R.menu.track_options, popupMenu.getMenu());

        MenuItem favoriteItem = popupMenu.getMenu().findItem(R.id.action_add_to_favorites);
        if (favoritesManager.isFavorite(track)) {
            favoriteItem.setTitle("Xóa khỏi Yêu thích");
        } else {
            favoriteItem.setTitle("Thêm vào Yêu thích");
        }

        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_add_to_favorites) {
                toggleFavoriteStatus(track);
                return true;
            } else if (itemId == R.id.action_add_to_playlist) {
                showAddToPlaylistDialog(track);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private void toggleFavoriteStatus(Track track) {
        if (favoritesManager.isFavorite(track)) {
            favoritesManager.removeFavorite(track);
            Toast.makeText(context, "Đã xóa khỏi Yêu thích", Toast.LENGTH_SHORT).show();
        } else {
            favoritesManager.addFavorite(track);
            Toast.makeText(context, "Đã thêm vào Yêu thích", Toast.LENGTH_SHORT).show();
        }
    }

    private void showAddToPlaylistDialog(Track track) {
        List<Playlist> playlists = playlistManager.getAllPlaylists();
        String[] playlistNames = new String[playlists.size()];
        for (int i = 0; i < playlists.size(); i++) {
            playlistNames[i] = playlists.get(i).getName();
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Chọn Playlist");
        builder.setItems(playlistNames, (dialog, which) -> {
            String selectedPlaylistName = playlistNames[which];
            playlistManager.addTrackToPlaylist(selectedPlaylistName, track);
            Toast.makeText(context, "Đã thêm vào '" + selectedPlaylistName + "'", Toast.LENGTH_SHORT).show();
        });
        builder.show();
    }

    private void playTracks(ArrayList<Track> tracksToPlay, int startIndex) {
        SessionToken sessionToken = new SessionToken(context, new ComponentName(context, PlaybackService.class));
        ListenableFuture<MediaController> controllerFuture = new MediaController.Builder(context, sessionToken).buildAsync();
        controllerFuture.addListener(() -> {
            try {
                MediaController mediaController = controllerFuture.get();
                ArrayList<MediaItem> mediaItems = new ArrayList<>();
                for (Track track : tracksToPlay) {
                    MediaItem.Builder mediaItemBuilder = new MediaItem.Builder()
                            .setUri(track.getData())
                            .setMediaId(track.getData()) // <--- thêm dòng này
                            .setMediaMetadata(new MediaMetadata.Builder()
                                    .setTitle(track.getTitle())
                                    .setArtist(track.getArtist())
                                    .setArtworkUri(Uri.parse(track.getAlbumArtUri()))
                                    .build());
                    mediaItems.add(mediaItemBuilder.build());
                }
                mediaController.setMediaItems(mediaItems, startIndex, 0);
                mediaController.prepare();
                mediaController.play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, MoreExecutors.directExecutor());
    }

    @Override
    public int getItemCount() {
        return tracks.size();
    }

    public void updateList(List<Track> newList) {
        tracks.clear();
        tracks.addAll(newList);
        notifyDataSetChanged();
    }

    public static class TrackViewHolder extends RecyclerView.ViewHolder {
        public final ImageView trackAlbumArt;
        public final TextView trackTitle;
        public final TextView trackArtist;
        public final ImageButton optionsMenu;

        public TrackViewHolder(@NonNull View itemView) {
            super(itemView);
            trackAlbumArt = itemView.findViewById(R.id.track_album_art);
            trackTitle = itemView.findViewById(R.id.track_title);
            trackArtist = itemView.findViewById(R.id.track_artist);
            optionsMenu = itemView.findViewById(R.id.track_options_menu);
        }
    }
}
