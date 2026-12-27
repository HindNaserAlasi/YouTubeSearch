package com.example.youtubesearch;

import android.net.Uri;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class NetworkUtils {

    private static final String TAG = "NetworkUtils";
    private static final String BASE_URL = "https://www.googleapis.com/youtube/v3/search";
    private static final int MAX_RESULTS = 25;

    // Returns the JSON as a string, or null if the connection failed.
    public static String searchVideos(String query, String order, String duration) {
        HttpURLConnection connection = null;
        BufferedReader reader = null;

        try {
            // Build the search URL (this also encodes spaces and Arabic letters).
            Uri uri = Uri.parse(BASE_URL).buildUpon()
                    .appendQueryParameter("part", "snippet")
                    .appendQueryParameter("type", "video")
                    .appendQueryParameter("q", query)
                    .appendQueryParameter("maxResults", String.valueOf(MAX_RESULTS))
                    .appendQueryParameter("order", order)
                    .appendQueryParameter("videoDuration", duration)
                    .appendQueryParameter("key", BuildConfig.API_KEY)
                    .build();

            // Open the connection.
            URL url = new URL(uri.toString());
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.connect();

            // If there is an error (like a wrong key) the JSON comes in the error stream.
            InputStream stream;
            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                stream = connection.getInputStream();
            } else {
                stream = connection.getErrorStream();
            }
            if (stream == null) {
                return "";
            }

            // Read the response line by line.
            reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
            return builder.toString();

        } catch (IOException e) {
            Log.e(TAG, "Connection error", e);
            return null;
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
