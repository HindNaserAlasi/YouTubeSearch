package com.example.youtubesearch;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Html;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText mSearchInput;
    private Button mSearchButton;
    private Spinner mSortSpinner, mDurationSpinner;
    private ProgressBar mProgressBar;
    private TextView mMessageText;
    private RecyclerView mRecyclerView;

    private ArrayList<Video> mVideos = new ArrayList<>();
    private VideoAdapter mAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mSearchInput = findViewById(R.id.etSearch);
        mSearchButton = findViewById(R.id.btnSearch);
        mSortSpinner = findViewById(R.id.spinnerSort);
        mDurationSpinner = findViewById(R.id.spinnerDuration);
        mProgressBar = findViewById(R.id.progressBar);
        mMessageText = findViewById(R.id.tvMessage);
        mRecyclerView = findViewById(R.id.recyclerView);

        // Set up the RecyclerView.
        mAdapter = new VideoAdapter(this, mVideos);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        mRecyclerView.setAdapter(mAdapter);

        // Search from the keyboard button too.
        mSearchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    // The button is disabled while loading.
                    if (mSearchButton.isEnabled()) {
                        searchVideos(v);
                    }
                    return true;
                }
                return false;
            }
        });
    }

    // Click handler for the Search button.
    public void searchVideos(View view) {
        String query = mSearchInput.getText().toString().trim();

        if (query.isEmpty()) {
            mSearchInput.setError(getString(R.string.error_empty));
            return;
        }

        hideKeyboard();

        if (BuildConfig.API_KEY.isEmpty()) {
            showMessage(R.string.error_no_key);
            return;
        }

        // Get the selected sort and duration.
        String[] sortValues = getResources().getStringArray(R.array.sort_values);
        String[] durationValues = getResources().getStringArray(R.array.duration_values);
        String order = sortValues[mSortSpinner.getSelectedItemPosition()];
        String duration = durationValues[mDurationSpinner.getSelectedItemPosition()];

        // Start the search in the background.
        new SearchTask().execute(query, order, duration);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(mSearchInput.getWindowToken(), 0);
    }

    // Clear the list and show a message instead.
    private void showMessage(int messageId) {
        mVideos.clear();
        mAdapter.notifyDataSetChanged();
        mMessageText.setText(messageId);
        mMessageText.setVisibility(View.VISIBLE);
    }

    private void showResults(String json) {
        try {
            JSONObject root = new JSONObject(json);

            // Check if the API returned an error.
            if (root.has("error")) {
                String error = root.getJSONObject("error").optString("message");
                if (error.contains("API key")) {
                    showMessage(R.string.error_bad_key);
                } else if (error.contains("quota")) {
                    showMessage(R.string.error_quota);
                } else {
                    showMessage(R.string.error_general);
                }
                return;
            }

            JSONArray items = root.getJSONArray("items");
            if (items.length() == 0) {
                showMessage(R.string.error_no_results);
                return;
            }

            // Read the videos from the JSON.
            mVideos.clear();
            for (int i = 0; i < items.length(); i++) {
                JSONObject snippet = items.getJSONObject(i).getJSONObject("snippet");

                String title = fixText(snippet.getString("title"));
                String description = fixText(snippet.getString("description"));
                String channel = fixText(snippet.getString("channelTitle"));
                String date = formatDate(snippet.getString("publishedAt"));
                String image = snippet.getJSONObject("thumbnails")
                        .getJSONObject("high").getString("url");

                mVideos.add(new Video(title, description, date, channel, image));
            }
            mAdapter.notifyDataSetChanged();
            mRecyclerView.scrollToPosition(0);

        } catch (JSONException e) {
            e.printStackTrace();
            showMessage(R.string.error_general);
        }
    }

    // The API returns symbols like &#39; and &amp; inside the text.
    private String fixText(String text) {
        return Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString();
    }

    // 2025-10-05T14:30:00Z  ->  2025-10-05 14:30
    private String formatDate(String date) {
        if (date.length() < 16) {
            return date;
        }
        return date.substring(0, 16).replace("T", " ");
    }

    private class SearchTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            mProgressBar.setVisibility(View.VISIBLE);
            mMessageText.setVisibility(View.GONE);
            mSearchButton.setEnabled(false);
            mVideos.clear();
            mAdapter.notifyDataSetChanged();
        }

        @Override
        protected String doInBackground(String... params) {
            return NetworkUtils.searchVideos(params[0], params[1], params[2]);
        }

        @Override
        protected void onPostExecute(String json) {
            mProgressBar.setVisibility(View.GONE);
            mSearchButton.setEnabled(true);

            if (json == null) {
                showMessage(R.string.error_network);
            } else {
                showResults(json);
            }
        }
    }
}
