package com.example.youtubesearch;

import java.io.Serializable;

public class VideoItem implements Serializable {
    private final String mVideoId;
    private final String mTitle;
    private final String mDescription;
    private final String mChannelTitle;
    private final String mPublishTime;
    private final String mThumbnailUrl;

    public VideoItem(String videoId, String title, String description,
                     String channelTitle, String publishTime, String thumbnailUrl) {
        mVideoId = videoId;
        mTitle = title;
        mDescription = description;
        mChannelTitle = channelTitle;
        mPublishTime = publishTime;
        mThumbnailUrl = thumbnailUrl;
    }

    public String getVideoId() {
        return mVideoId;
    }

    public String getTitle() {
        return mTitle;
    }

    public String getDescription() {
        return mDescription;
    }

    public String getChannelTitle() {
        return mChannelTitle;
    }

    public String getPublishTime() {
        return mPublishTime;
    }

    public String getThumbnailUrl() {
        return mThumbnailUrl;
    }
}
