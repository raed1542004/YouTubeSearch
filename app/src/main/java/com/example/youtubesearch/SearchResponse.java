package com.example.youtubesearch;

import java.util.ArrayList;

public class SearchResponse {
    public static final int STATUS_OK = 0;
    public static final int STATUS_NETWORK_ERROR = 1;
    public static final int STATUS_INVALID_API_KEY = 2;
    public static final int STATUS_QUOTA_EXCEEDED = 3;
    public static final int STATUS_API_ERROR = 4;

    private final ArrayList<VideoItem> mVideos;
    private final int mStatus;

    public SearchResponse(ArrayList<VideoItem> videos, int status) {
        mVideos = videos;
        mStatus = status;
    }

    public ArrayList<VideoItem> getVideos() {
        return mVideos;
    }

    public int getStatus() {
        return mStatus;
    }
}
