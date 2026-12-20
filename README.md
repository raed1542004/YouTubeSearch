# YouTube Video Search App

Android application built for Mobile App Development 2 (Assignment 2). It searches YouTube videos via the YouTube Data API v3 and displays results in a RecyclerView using Glide for thumbnails.

## Features
- Search YouTube videos by keyword (button click or keyboard search action)
- Displays video title, channel name, publish date, description, and thumbnail
- Sort results by relevance, view count, rating, or upload date
- Filter results by video duration (short, medium, long)
- Loading indicator and error handling (empty input, offline state, no results, invalid API key)
- Adaptive grid layout for portrait and landscape orientations

## Setup
1. Clone the repository and open it in Android Studio.
2. Allow Gradle to sync dependencies (`RecyclerView`, `CardView`, `Glide`).
3. Verify the API key in `app/src/main/java/com/example/youtubesearch/NetworkUtils.java`.
4. Run on an emulator or physical Android device with internet access.
