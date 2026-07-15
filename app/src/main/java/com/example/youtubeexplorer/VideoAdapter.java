package com.example.youtubeexplorer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    public interface OnVideoActionListener {
        void onViewDetails(VideoItem item);

        void onWatch(VideoItem item);
    }

    private final List<VideoItem> items = new ArrayList<>();
    private final OnVideoActionListener listener;

    public VideoAdapter(OnVideoActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<VideoItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoItem item = items.get(position);

        holder.title.setText(item.getTitle());
        holder.channel.setText(item.getChannelTitle());
        holder.published.setText(item.getPublishedAt());

        Glide.with(holder.thumbnail.getContext())
                .load(item.getThumbnailUrl())
                .placeholder(R.drawable.thumbnail_placeholder)
                .centerCrop()
                .into(holder.thumbnail);

        holder.itemView.setOnClickListener(v -> listener.onViewDetails(item));

        holder.buttonMore.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(v.getContext(), v);
            popupMenu.inflate(R.menu.menu_item_popup);
            popupMenu.setOnMenuItemClickListener(menuItem -> {
                int id = menuItem.getItemId();
                if (id == R.id.action_view_details) {
                    listener.onViewDetails(item);
                    return true;
                } else if (id == R.id.action_watch) {
                    listener.onWatch(item);
                    return true;
                }
                return false;
            });
            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        final ImageView thumbnail;
        final TextView title;
        final TextView channel;
        final TextView published;
        final View buttonMore;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            thumbnail = itemView.findViewById(R.id.imageThumbnail);
            title = itemView.findViewById(R.id.textTitle);
            channel = itemView.findViewById(R.id.textChannel);
            published = itemView.findViewById(R.id.textPublished);
            buttonMore = itemView.findViewById(R.id.buttonMore);
        }
    }
}
