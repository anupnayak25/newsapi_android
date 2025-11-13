package com.svvaap.newsapi.network;

import com.svvaap.newsapi.models.NewsResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewsRepository {

    private final NewsApiService api;

    public NewsRepository() {
        api = RetrofitClient.getClient().create(NewsApiService.class);
    }

    public interface NewsCallback {
        void onSuccess(NewsResponse response);

        void onError(Throwable t);
    }

    public void fetchTopHeadlines(String country, String category, int page, int pageSize, String apiKey,
            NewsCallback cb) {
        Call<NewsResponse> call = api.getTopHeadlines(country, category, page, pageSize, apiKey);
        call.enqueue(new Callback<NewsResponse>() {
            @Override
            public void onResponse(Call<NewsResponse> call, Response<NewsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    cb.onSuccess(response.body());
                } else {
                    cb.onError(new Exception("Empty response or error code: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<NewsResponse> call, Throwable t) {
                cb.onError(t);
            }
        });
    }
}
