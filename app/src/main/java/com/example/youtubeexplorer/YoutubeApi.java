package com.example.youtubeexplorer;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class YoutubeApi {

    private static final String API_KEY = BuildConfig.YOUTUBE_API_KEY;
    private static final String BASE_URL = "https://www.googleapis.com/youtube/v3/search";
    private static final int MAX_RESULTS = 20;

    private YoutubeApi() {
    }

    public static List<VideoItem> search(String query) throws IOException {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
        String urlString = BASE_URL
                + "?part=snippet"
                + "&type=video"
                + "&q=" + encodedQuery
                + "&maxResults=" + MAX_RESULTS
                + "&key=" + API_KEY;

        HttpURLConnection connection = (HttpURLConnection) new URL(urlString).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        try {
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                String body = readStream(connection.getInputStream());
                return parseVideos(body);
            } else {
                String errorBody = readStream(connection.getErrorStream());
                throw new IOException(extractErrorMessage(errorBody, responseCode));
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String readStream(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    private static String extractErrorMessage(String errorBody, int responseCode) {
        try {
            JSONObject json = new JSONObject(errorBody);
            JSONObject error = json.getJSONObject("error");
            return error.getString("message");
        } catch (Exception e) {
            return "Request failed with HTTP " + responseCode;
        }
    }

    private static List<VideoItem> parseVideos(String body) throws IOException {
        List<VideoItem> results = new ArrayList<>();
        try {
            JSONObject json = new JSONObject(body);
            JSONArray items = json.getJSONArray("items");
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);
                String videoId = item.getJSONObject("id").getString("videoId");
                JSONObject snippet = item.getJSONObject("snippet");

                String title = snippet.optString("title", "");
                String description = snippet.optString("description", "");
                String channelTitle = snippet.optString("channelTitle", "");
                String publishedAt = snippet.optString("publishedAt", "");

                JSONObject thumbnails = snippet.getJSONObject("thumbnails");
                JSONObject thumbnail = thumbnails.has("medium")
                        ? thumbnails.getJSONObject("medium")
                        : thumbnails.getJSONObject("default");
                String thumbnailUrl = thumbnail.getString("url");

                results.add(new VideoItem(videoId, title, description, channelTitle, publishedAt, thumbnailUrl));
            }
        } catch (Exception e) {
            throw new IOException("Could not parse the server response.", e);
        }
        return results;
    }
}
