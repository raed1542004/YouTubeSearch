package com.example.youtubesearch;

import android.os.AsyncTask;

import java.lang.ref.WeakReference;

public class FetchVideosTask extends AsyncTask<String, Void, SearchResponse> {

    private final WeakReference<MainActivity> mActivityRef;

    public FetchVideosTask(MainActivity activity) {
        mActivityRef = new WeakReference<>(activity);
    }

    @Override
    protected void onPreExecute() {
        MainActivity activity = mActivityRef.get();
        if (activity != null && !activity.isFinishing()) {
            activity.showLoadingState();
        }
    }

    @Override
    protected SearchResponse doInBackground(String... params) {
        String searchQuery = params[0];
        String sortOrder = params[1];
        String videoDuration = params[2];
        return NetworkUtils.fetchVideos(searchQuery, sortOrder, videoDuration);
    }

    @Override
    protected void onPostExecute(SearchResponse searchResponse) {
        MainActivity activity = mActivityRef.get();
        if (activity == null || activity.isFinishing() || isCancelled()) {
            return;
        }
        activity.displaySearchResponse(searchResponse);
    }
}
