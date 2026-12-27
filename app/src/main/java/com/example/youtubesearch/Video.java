package com.example.youtubesearch;

public class Video {

    private String mTitle;
    private String mDescription;
    private String mPublishTime;
    private String mChannelTitle;
    private String mThumbnailUrl;

    public Video(String title, String description, String publishTime,
                 String channelTitle, String thumbnailUrl) {
        mTitle = title;
        mDescription = description;
        mPublishTime = publishTime;
        mChannelTitle = channelTitle;
        mThumbnailUrl = thumbnailUrl;
    }

    public String getTitle() {
        return mTitle;
    }

    public String getDescription() {
        return mDescription;
    }

    public String getPublishTime() {
        return mPublishTime;
    }

    public String getChannelTitle() {
        return mChannelTitle;
    }

    public String getThumbnailUrl() {
        return mThumbnailUrl;
    }
}
