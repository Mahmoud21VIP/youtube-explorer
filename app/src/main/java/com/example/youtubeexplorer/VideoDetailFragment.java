package com.example.youtubeexplorer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;

public class VideoDetailFragment extends Fragment {

    private VideoViewModel viewModel;

    private ScrollView scrollDetail;
    private TextView textEmpty;
    private ImageView imageThumbnail;
    private TextView textTitle;
    private TextView textChannel;
    private TextView textPublished;
    private TextView textDescription;
    private View buttonWatch;

    private VideoItem currentItem;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_video_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(VideoViewModel.class);

        scrollDetail = view.findViewById(R.id.scrollDetail);
        textEmpty = view.findViewById(R.id.textDetailEmpty);
        imageThumbnail = view.findViewById(R.id.imageDetailThumbnail);
        textTitle = view.findViewById(R.id.textDetailTitle);
        textChannel = view.findViewById(R.id.textDetailChannel);
        textPublished = view.findViewById(R.id.textDetailPublished);
        textDescription = view.findViewById(R.id.textDetailDescription);
        buttonWatch = view.findViewById(R.id.buttonWatch);

        buttonWatch.setOnClickListener(v -> {
            if (currentItem != null) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(currentItem.getWatchUrl())));
            }
        });

        viewModel.getSelectedVideo().observe(getViewLifecycleOwner(), this::bindVideo);
    }

    private void bindVideo(@Nullable VideoItem item) {
        currentItem = item;
        if (item == null) {
            scrollDetail.setVisibility(View.GONE);
            textEmpty.setVisibility(View.VISIBLE);
            return;
        }

        scrollDetail.setVisibility(View.VISIBLE);
        textEmpty.setVisibility(View.GONE);

        textTitle.setText(item.getTitle());
        textChannel.setText(item.getChannelTitle());
        textPublished.setText(item.getPublishedAt());
        textDescription.setText(item.getDescription());

        Glide.with(imageThumbnail.getContext())
                .load(item.getThumbnailUrl())
                .placeholder(R.drawable.thumbnail_placeholder)
                .centerCrop()
                .into(imageThumbnail);
    }
}
