# YouTube Video Search App

**Mobile App Development 2 – Assignment 2**

An Android application developed in Java that uses the YouTube Data API v3 to search for videos and display up to 25 results in a RecyclerView.

## Features

- Search for videos using a keyword or the keyboard search action.
- Display video titles, descriptions, channel names, publication dates and times, and thumbnails.
- Sort results by relevance, view count, rating, or publication date.
- Filter results by video duration.
- Show a progress indicator while fetching results.
- Handle empty input, network errors, no results, missing or invalid API keys, and API quota errors.

## Technologies Used

- Java and XML
- Android Studio and AndroidX
- YouTube Data API v3
- HttpURLConnection and AsyncTask
- JSON parsing
- RecyclerView and CardView
- Glide

## Project Structure

- `MainActivity.java`: Handles the user interface, search, JSON parsing, and loading and error states.
- `NetworkUtils.java`: Builds API requests and retrieves search results.
- `Video.java`: Represents video information.
- `VideoAdapter.java`: Displays video results and loads thumbnails using Glide.

## How to Run

1. Clone or download the repository and open the project in Android Studio.
2. Use JDK 17 and install Android SDK 34 if required.
3. Obtain a valid API key with YouTube Data API v3 enabled, or use the key provided for the assignment.
4. Open the `local.properties` file in the project root (create it if needed) and add the following line:

   ```properties
   YOUTUBE_API_KEY=your_api_key_here
   ```

5. Sync the project with Gradle.
6. Run the application on an emulator or Android device with Android 7.0 (API 24) or later and an internet connection.

The API key is configured locally and is not included in the public repository. Do not commit `local.properties`.
