package com.halil.ozel.photosapp.api;

import com.halil.ozel.photosapp.data.ResponsePhotos;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/** NetworkModule adds the API key and the JSON format to every request. */
public interface FlickrService {
    @GET("?method=flickr.photos.getRecent")
    Call<ResponsePhotos> getRecentPhotos(
            @Query("per_page") int perPage,
            @Query("page") int page
    );
}
