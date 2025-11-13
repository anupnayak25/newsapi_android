package com.svvaap.newsapi;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.svvaap.newsapi.adapters.NewsAdapter;
import com.svvaap.newsapi.models.NewsArticle;
import com.svvaap.newsapi.models.NewsResponse;
import com.svvaap.newsapi.network.NewsRepository;

import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NewsAdapter adapter;
    private ProgressBar progressBar;
    private Spinner categorySpinner;

    private final NewsRepository repository = new NewsRepository();

    // Pagination
    private int page = 1;
    private final int pageSize = 20;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int totalResults = Integer.MAX_VALUE;

    private String currentCategory = "general";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        categorySpinner = findViewById(R.id.categorySpinner);

        adapter = new NewsAdapter(this);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(lm);
        recyclerView.setAdapter(adapter);

        // categories
        String[] categories = new String[] { "general", "business", "entertainment", "health", "science", "sports",
                "technology" };
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                Arrays.asList(categories));
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(spinnerAdapter);

        categorySpinner.setSelection(0);
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategory = categories[position];
                // reset and load
                page = 1;
                isLastPage = false;
                totalResults = Integer.MAX_VALUE;
                adapter.clear();
                loadNews(true);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // endless scrolling
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView rv, int dx, int dy) {
                super.onScrolled(rv, dx, dy);
                if (dy <= 0)
                    return;
                int visibleItemCount = lm.getChildCount();
                int totalItemCount = lm.getItemCount();
                int firstVisibleItemPosition = lm.findFirstVisibleItemPosition();

                if (!isLoading && !isLastPage) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 5) {
                        loadNews(false);
                    }
                }
            }
        });

        // initial load
        loadNews(true);
    }

    private void loadNews(boolean reset) {
        if (isLoading)
            return;
        isLoading = true;
        progressBar.setVisibility(View.VISIBLE);

        if (reset)
            page = 1;

        String apiKey = getString(R.string.news_api_key);
        // country=in to get only news from India
        repository.fetchTopHeadlines("in", currentCategory, page, pageSize, apiKey, new NewsRepository.NewsCallback() {
            @Override
            public void onSuccess(NewsResponse response) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    isLoading = false;
                    if (response.articles != null) {
                        adapter.addAll(response.articles);
                    }
                    totalResults = response.totalResults > 0 ? response.totalResults : Integer.MAX_VALUE;
                    int loaded = adapter.getItemCount();
                    if (loaded >= totalResults) {
                        isLastPage = true;
                    } else {
                        page++;
                    }
                });
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Failed to load news: " + t.getMessage(), Toast.LENGTH_SHORT)
                            .show();
                });
            }
        });
    }
}
