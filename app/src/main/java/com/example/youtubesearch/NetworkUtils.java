package com.example.youtubesearch;

import android.net.Uri;
import android.util.Log;

import androidx.core.text.HtmlCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class NetworkUtils {

    private static final String LOG_TAG = NetworkUtils.class.getSimpleName();
    private static final String YOUTUBE_SEARCH_BASE_URL =
            "https://www.googleapis.com/youtube/v3/search";
    private static final String PARAM_PART = "part";
    private static final String PARAM_TYPE = "type";
    private static final String PARAM_QUERY = "q";
    private static final String PARAM_MAX_RESULTS = "maxResults";
    private static final String PARAM_ORDER = "order";
    private static final String PARAM_DURATION = "videoDuration";
    private static final String PARAM_KEY = "key";

    private static final String DEFAULT_MAX_RESULTS = "20";
    private static final String API_KEY = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";

    static SearchResponse fetchVideos(String searchQuery, String sortOrder, String videoDuration) {
        if (API_KEY.trim().isEmpty()) {
            return new SearchResponse(new ArrayList<>(), SearchResponse.STATUS_INVALID_API_KEY);
        }

        HttpURLConnection urlConnection = null;
        try {
            Uri.Builder uriBuilder = Uri.parse(YOUTUBE_SEARCH_BASE_URL).buildUpon()
                    .appendQueryParameter(PARAM_PART, "snippet")
                    .appendQueryParameter(PARAM_TYPE, "video")
                    .appendQueryParameter(PARAM_QUERY, searchQuery)
                    .appendQueryParameter(PARAM_MAX_RESULTS, DEFAULT_MAX_RESULTS)
                    .appendQueryParameter(PARAM_ORDER, sortOrder)
                    .appendQueryParameter(PARAM_KEY, API_KEY);

            if (videoDuration != null && !videoDuration.equals("any")) {
                uriBuilder.appendQueryParameter(PARAM_DURATION, videoDuration);
            }

            URL requestURL = new URL(uriBuilder.build().toString());
            urlConnection = (HttpURLConnection) requestURL.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.setConnectTimeout(15000);
            urlConnection.setReadTimeout(10000);
            urlConnection.connect();

            int responseCode = urlConnection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                String jsonString = readStream(urlConnection.getInputStream());
                ArrayList<VideoItem> videos = parseVideosJson(jsonString);
                return new SearchResponse(videos, SearchResponse.STATUS_OK);
            }

            String errorBody = readStream(urlConnection.getErrorStream());
            Log.e(LOG_TAG, "HTTP " + responseCode + ": " + errorBody);

            if (responseCode == HttpURLConnection.HTTP_BAD_REQUEST
                    || responseCode == HttpURLConnection.HTTP_FORBIDDEN) {
                if (errorBody.contains("API_KEY_INVALID") || errorBody.contains("keyInvalid")
                        || errorBody.contains("API key not valid")) {
                    return new SearchResponse(new ArrayList<>(), SearchResponse.STATUS_INVALID_API_KEY);
                }
                if (errorBody.contains("quotaExceeded")) {
                    return new SearchResponse(new ArrayList<>(), SearchResponse.STATUS_QUOTA_EXCEEDED);
                }
            }

            return new SearchResponse(new ArrayList<>(), SearchResponse.STATUS_API_ERROR);

        } catch (IOException e) {
            Log.e(LOG_TAG, "Network error while searching YouTube", e);
            return new SearchResponse(new ArrayList<>(), SearchResponse.STATUS_NETWORK_ERROR);
        } catch (JSONException e) {
            Log.e(LOG_TAG, "Failed to parse YouTube response", e);
            return new SearchResponse(new ArrayList<>(), SearchResponse.STATUS_API_ERROR);
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    private static String readStream(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    private static ArrayList<VideoItem> parseVideosJson(String rawJson) throws JSONException {
        ArrayList<VideoItem> videos = new ArrayList<>();
        JSONObject root = new JSONObject(rawJson);
        JSONArray itemsArray = root.optJSONArray("items");
        if (itemsArray == null) {
            return videos;
        }

        for (int i = 0; i < itemsArray.length(); i++) {
            JSONObject entry = itemsArray.getJSONObject(i);
            JSONObject snippet = entry.optJSONObject("snippet");
            if (snippet == null) {
                continue;
            }

            JSONObject idObject = entry.optJSONObject("id");
            String videoId = idObject != null ? idObject.optString("videoId", "") : "";

            String title = decodeHtml(snippet.optString("title", ""));
            String description = decodeHtml(snippet.optString("description", ""));
            String channelTitle = decodeHtml(snippet.optString("channelTitle", ""));
            String publishTime = formatPublishDate(snippet.optString("publishedAt", ""));
            String thumbnailUrl = extractThumbnailUrl(snippet.optJSONObject("thumbnails"));

            videos.add(new VideoItem(
                    videoId, title, description, channelTitle, publishTime, thumbnailUrl));
        }

        return videos;
    }

    private static String extractThumbnailUrl(JSONObject thumbnails) {
        if (thumbnails == null) {
            return "";
        }
        JSONObject preferred = thumbnails.optJSONObject("high");
        if (preferred == null) {
            preferred = thumbnails.optJSONObject("medium");
        }
        if (preferred == null) {
            preferred = thumbnails.optJSONObject("default");
        }
        return preferred != null ? preferred.optString("url", "") : "";
    }

    private static String decodeHtml(String text) {
        if (text.isEmpty()) {
            return text;
        }
        return HtmlCompat.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY).toString();
    }

    private static String formatPublishDate(String isoTimestamp) {
        if (isoTimestamp.isEmpty()) {
            return "";
        }
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        parser.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            Date parsedDate = parser.parse(isoTimestamp);
            if (parsedDate != null) {
                SimpleDateFormat formatter = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                return formatter.format(parsedDate);
            }
        } catch (ParseException ignored) {
        }
        return isoTimestamp.length() >= 10 ? isoTimestamp.substring(0, 10) : isoTimestamp;
    }
}
