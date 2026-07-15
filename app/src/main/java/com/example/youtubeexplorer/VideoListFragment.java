package com.example.youtubeexplorer;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.List;

public class VideoListFragment extends Fragment implements VideoAdapter.OnVideoActionListener {

    private VideoViewModel viewModel;
    private VideoAdapter adapter;
    private OnVideoSelectedListener selectionListener;

    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView textMessage;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnVideoSelectedListener) {
            selectionListener = (OnVideoSelectedListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_video_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(VideoViewModel.class);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        progressBar = view.findViewById(R.id.progressBar);
        textMessage = view.findViewById(R.id.textMessage);

        adapter = new VideoAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::refresh);

        viewModel.getVideos().observe(getViewLifecycleOwner(), this::onVideosChanged);
        viewModel.getLoading().observe(getViewLifecycleOwner(), this::onLoadingChanged);
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::onErrorChanged);
    }

    private void onVideosChanged(List<VideoItem> videos) {
        adapter.setItems(videos);
        if (!videos.isEmpty()) {
            textMessage.setVisibility(View.GONE);
        } else if (Boolean.FALSE.equals(viewModel.getLoading().getValue())) {
            textMessage.setText(R.string.no_results);
            textMessage.setVisibility(View.VISIBLE);
        }
    }

    private void onLoadingChanged(boolean isLoading) {
        swipeRefresh.setRefreshing(isLoading);
        progressBar.setVisibility(isLoading && adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        if (isLoading) {
            textMessage.setVisibility(View.GONE);
        }
    }

    private void onErrorChanged(String message) {
        if (message != null && adapter.getItemCount() == 0) {
            textMessage.setText(message);
            textMessage.setVisibility(View.VISIBLE);
        }
    }

    private void refresh() {
        new FetchVideosTask(requireContext(), viewModel).execute(viewModel.getLastQuery());
    }

    @Override
    public void onViewDetails(VideoItem item) {
        viewModel.selectVideo(item);
        if (selectionListener != null) {
            selectionListener.onVideoSelected();
        }
    }

    @Override
    public void onWatch(VideoItem item) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(item.getWatchUrl())));
    }
}
