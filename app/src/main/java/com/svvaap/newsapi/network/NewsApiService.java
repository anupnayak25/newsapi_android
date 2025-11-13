package com.svvaap.newsapi.network;

import com.svvaap.newsapi.models.NewsResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface NewsApiService {

    @GET("v2/top-headlines")
    Call<NewsResponse> getTopHeadlines(
            @Query("country") String country,
            @Query("category") String category,
            @Query("page") int page,
            @Query("pageSize") int pageSize,
            @Query("apiKey") String apiKey);
}
