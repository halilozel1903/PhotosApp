package com.halil.ozel.photosapp.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.halil.ozel.photosapp.BuildConfig;
import com.halil.ozel.photosapp.api.FlickrService;
import com.halil.ozel.photosapp.data.Photo;
import com.halil.ozel.photosapp.data.ResponsePhotos;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@Singleton
public class PhotoRepository {

    public enum Failure { MISSING_KEY, NETWORK, SERVICE }

    /** Exactly one of the two methods is called, on the main thread. */
    public interface PhotosCallback {
        void onPhotos(@NonNull List<Photo> photos);

        void onFailure(@NonNull Failure failure);
    }

    private final FlickrService flickrService;

    @Inject
    public PhotoRepository(FlickrService flickrService) {
        this.flickrService = flickrService;
    }

    /** Returns the running call, so the caller can cancel it, or null when there is no API key. */
    @Nullable
    public Call<ResponsePhotos> getPhotos(int perPage, int page, @NonNull PhotosCallback callback) {
        if (BuildConfig.FLICKR_API_KEY.isEmpty()) {
            callback.onFailure(Failure.MISSING_KEY);
            return null;
        }
        Call<ResponsePhotos> call = flickrService.getRecentPhotos(perPage, page);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ResponsePhotos> call, @NonNull Response<ResponsePhotos> response) {
                // Flickr reports errors, such as a wrong key, with status 200 and no photos.
                ResponsePhotos body = response.body();
                if (body != null && body.getPhotos() != null && body.getPhotos().getPhoto() != null) {
                    callback.onPhotos(body.getPhotos().getPhoto());
                } else {
                    callback.onFailure(Failure.SERVICE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponsePhotos> call, @NonNull Throwable t) {
                if (!call.isCanceled()) {
                    callback.onFailure(Failure.NETWORK);
                }
            }
        });
        return call;
    }
}
