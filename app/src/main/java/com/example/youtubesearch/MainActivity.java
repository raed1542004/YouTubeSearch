package com.example.youtubesearch;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String STATE_VIDEOS = "state_videos";
    private static final String STATE_STATUS_TEXT = "state_status_text";

    private static final String[] SORT_API_VALUES = {
            "relevance", "viewCount", "rating", "date"
    };
    private static final String[] DURATION_API_VALUES = {
            "any", "short", "medium", "long"
    };

    private EditText mSearchInput;
    private Button mSearchButton;
    private Spinner mSortSpinner;
    private Spinner mDurationSpinner;
    private RecyclerView mRecyclerView;
    private ProgressBar mLoadingProgress;
    private TextView mStatusText;

    private VideoAdapter mVideoAdapter;
    private ArrayList<VideoItem> mVideoList;
    private FetchVideosTask mActiveTask;

    private String mSelectedSort = SORT_API_VALUES[0];
    private String mSelectedDuration = DURATION_API_VALUES[0];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mSearchInput = findViewById(R.id.search_input);
        mSearchButton = findViewById(R.id.search_button);
        mSortSpinner = findViewById(R.id.sort_spinner);
        mDurationSpinner = findViewById(R.id.duration_spinner);
        mRecyclerView = findViewById(R.id.videos_recycler_view);
        mLoadingProgress = findViewById(R.id.loading_progress);
        mStatusText = findViewById(R.id.status_text);

        mVideoList = new ArrayList<>();
        mVideoAdapter = new VideoAdapter(this, mVideoList);

        int gridColumnCount = getResources().getInteger(R.integer.grid_column_count);
        mRecyclerView.setLayoutManager(new GridLayoutManager(this, gridColumnCount));
        mRecyclerView.setAdapter(mVideoAdapter);

        setupSearchTriggers();
        setupFilterSpinners();

        if (savedInstanceState != null) {
            restoreUiState(savedInstanceState);
        }
    }

    private void setupSearchTriggers() {
        mSearchButton.setOnClickListener(view -> triggerSearch());

        mSearchInput.setOnEditorActionListener((textView, actionId, keyEvent) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                triggerSearch();
                return true;
            }
            return false;
        });
    }

    private void setupFilterSpinners() {
        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String newSort = SORT_API_VALUES[mSortSpinner.getSelectedItemPosition()];
                String newDuration = DURATION_API_VALUES[mDurationSpinner.getSelectedItemPosition()];

                boolean filterChanged = !newSort.equals(mSelectedSort)
                        || !newDuration.equals(mSelectedDuration);

                mSelectedSort = newSort;
                mSelectedDuration = newDuration;

                if (filterChanged && !mSearchInput.getText().toString().trim().isEmpty()) {
                    triggerSearch();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };

        mSortSpinner.setOnItemSelectedListener(filterListener);
        mDurationSpinner.setOnItemSelectedListener(filterListener);
    }

    private void triggerSearch() {
        String searchQuery = mSearchInput.getText().toString().trim();
        hideKeyboard();

        if (searchQuery.isEmpty()) {
            mSearchInput.setError(getString(R.string.msg_empty_query));
            return;
        }
        mSearchInput.setError(null);

        if (!hasActiveNetwork()) {
            showErrorState(getString(R.string.msg_no_network));
            return;
        }

        if (mActiveTask != null) {
            mActiveTask.cancel(true);
        }
        mActiveTask = new FetchVideosTask(this);
        mActiveTask.execute(searchQuery, mSelectedSort, mSelectedDuration);
    }

    void showLoadingState() {
        mLoadingProgress.setVisibility(View.VISIBLE);
        mStatusText.setVisibility(View.GONE);
        mRecyclerView.setVisibility(View.GONE);
    }

    void displaySearchResponse(SearchResponse searchResponse) {
        mLoadingProgress.setVisibility(View.GONE);

        int status = searchResponse.getStatus();
        if (status == SearchResponse.STATUS_NETWORK_ERROR) {
            showErrorState(getString(R.string.msg_no_network));
            return;
        }
        if (status == SearchResponse.STATUS_INVALID_API_KEY) {
            showErrorState(getString(R.string.msg_invalid_api_key));
            return;
        }
        if (status == SearchResponse.STATUS_QUOTA_EXCEEDED) {
            showErrorState(getString(R.string.msg_quota_exceeded));
            return;
        }
        if (status != SearchResponse.STATUS_OK) {
            showErrorState(getString(R.string.msg_request_failed));
            return;
        }

        ArrayList<VideoItem> fetchedVideos = searchResponse.getVideos();
        if (fetchedVideos.isEmpty()) {
            showErrorState(getString(R.string.msg_no_results));
            return;
        }

        mStatusText.setVisibility(View.GONE);
        mRecyclerView.setVisibility(View.VISIBLE);
        mVideoAdapter.updateVideos(fetchedVideos);
        mRecyclerView.scrollToPosition(0);
    }

    private void showErrorState(String message) {
        mLoadingProgress.setVisibility(View.GONE);
        mVideoAdapter.updateVideos(new ArrayList<>());
        mRecyclerView.setVisibility(View.GONE);
        mStatusText.setText(message);
        mStatusText.setVisibility(View.VISIBLE);
    }

    private boolean hasActiveNetwork() {
        ConnectivityManager connMgr =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connMgr == null) {
            return false;
        }
        NetworkInfo networkInfo = connMgr.getActiveNetworkInfo();
        return networkInfo != null && networkInfo.isConnected();
    }

    private void hideKeyboard() {
        InputMethodManager inputManager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        View focusedView = getCurrentFocus();
        if (inputManager != null && focusedView != null) {
            inputManager.hideSoftInputFromWindow(
                    focusedView.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        }
    }

    @SuppressWarnings("unchecked")
    private void restoreUiState(Bundle savedInstanceState) {
        ArrayList<VideoItem> savedVideos =
                (ArrayList<VideoItem>) savedInstanceState.getSerializable(STATE_VIDEOS);
        String savedStatus = savedInstanceState.getString(STATE_STATUS_TEXT, "");

        if (savedVideos != null && !savedVideos.isEmpty()) {
            mVideoAdapter.updateVideos(savedVideos);
            mRecyclerView.setVisibility(View.VISIBLE);
            mStatusText.setVisibility(View.GONE);
        } else if (!savedStatus.isEmpty()) {
            showErrorState(savedStatus);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_VIDEOS, mVideoList);
        if (mStatusText.getVisibility() == View.VISIBLE) {
            outState.putString(STATE_STATUS_TEXT, mStatusText.getText().toString());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mActiveTask != null) {
            mActiveTask.cancel(true);
        }
    }
}
