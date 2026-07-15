package com.example.youtubeexplorer;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class VideoViewModel extends ViewModel {

    private final MutableLiveData<List<VideoItem>> videos = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<VideoItem> selectedVideo = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private String lastQuery = "android development";

    public LiveData<List<VideoItem>> getVideos() {
        return videos;
    }

    public LiveData<VideoItem> getSelectedVideo() {
        return selectedVideo;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public String getLastQuery() {
        return lastQuery;
    }

    public void setLastQuery(String query) {
        this.lastQuery = query;
    }

    public void setLoading(boolean isLoading) {
        loading.setValue(isLoading);
    }

    public void setVideos(List<VideoItem> list) {
        videos.setValue(list);
        if (!list.isEmpty() && (selectedVideo.getValue() == null
                || !list.contains(selectedVideo.getValue()))) {
            selectedVideo.setValue(list.get(0));
        } else if (list.isEmpty()) {
            selectedVideo.setValue(null);
        }
    }

    public void selectVideo(VideoItem item) {
        selectedVideo.setValue(item);
    }

    public void setErrorMessage(String message) {
        errorMessage.setValue(message);
    }
}
