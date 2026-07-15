package com.example.youtubeexplorer;

import android.content.Context;
import android.os.AsyncTask;

import java.lang.ref.WeakReference;
import java.util.List;

public class FetchVideosTask extends AsyncTask<String, Void, List<VideoItem>> {

    private final WeakReference<Context> contextRef;
    private final VideoViewModel viewModel;
    private String query;
    private String errorMessage;

    public FetchVideosTask(Context context, VideoViewModel viewModel) {
        this.contextRef = new WeakReference<>(context.getApplicationContext());
        this.viewModel = viewModel;
    }

    @Override
    protected void onPreExecute() {
        viewModel.setLoading(true);
    }

    @Override
    protected List<VideoItem> doInBackground(String... params) {
        query = params[0];
        try {
            return YoutubeApi.search(query);
        } catch (Exception e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    @Override
    protected void onPostExecute(List<VideoItem> result) {
        viewModel.setLoading(false);
        Context context = contextRef.get();

        if (result != null) {
            viewModel.setVideos(result);
            viewModel.setLastQuery(query);
            viewModel.setErrorMessage(null);
            if (context != null) {
                NotificationHelper.showSuccess(context, result.size(), query);
            }
        } else {
            viewModel.setErrorMessage(errorMessage != null ? errorMessage : "Unknown error");
            if (context != null) {
                NotificationHelper.showError(context, errorMessage);
            }
        }
    }
}
