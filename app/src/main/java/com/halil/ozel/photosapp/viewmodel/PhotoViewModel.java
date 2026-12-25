package com.halil.ozel.photosapp.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.halil.ozel.photosapp.data.Photo;
import com.halil.ozel.photosapp.data.ResponsePhotos;
import com.halil.ozel.photosapp.repository.PhotoRepository;
import com.halil.ozel.photosapp.utils.Constants;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import retrofit2.Call;

@HiltViewModel
public class PhotoViewModel extends ViewModel {
    private final PhotoRepository repository;
    private final MutableLiveData<List<Photo>> photos = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<PhotoRepository.Failure> error = new MutableLiveData<>();

    // New uploads push photos to the next page, so the same photo can arrive twice.
    private final Map<String, Photo> photosById = new LinkedHashMap<>();
    private int loadedPages = 0;
    private boolean lastPageReached = false;
    private Call<ResponsePhotos> call;

    @Inject
    public PhotoViewModel(PhotoRepository repository) {
        this.repository = repository;
        loadNextPage();
    }

    /** A page only counts as loaded after it arrived, so a failed page is tried again. */
    public void loadNextPage() {
        if (Boolean.TRUE.equals(loading.getValue()) || lastPageReached) {
            return;
        }
        load(loadedPages + 1);
    }

    /** Keeps the photos on the screen until the first page is back. */
    public void refresh() {
        if (call != null) {
            call.cancel();
        }
        lastPageReached = false;
        load(1);
    }

    private void load(int page) {
        loading.setValue(true);
        error.setValue(null);
        call = repository.getPhotos(Constants.ITEMS_PER_PAGE, page, new PhotoRepository.PhotosCallback() {
            @Override
            public void onPhotos(@NonNull List<Photo> newPhotos) {
                if (page == 1) {
                    photosById.clear();
                }
                for (Photo photo : newPhotos) {
                    photosById.putIfAbsent(photo.getId(), photo);
                }
                loadedPages = page;
                lastPageReached = newPhotos.isEmpty();
                loading.setValue(false);
                photos.setValue(new ArrayList<>(photosById.values()));
            }

            @Override
            public void onFailure(@NonNull PhotoRepository.Failure failure) {
                loading.setValue(false);
                error.setValue(failure);
            }
        });
    }

    public LiveData<List<Photo>> getPhotos() {
        return photos;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    /** The reason of the last failure, or null. */
    public LiveData<PhotoRepository.Failure> getError() {
        return error;
    }

    @Override
    protected void onCleared() {
        if (call != null) {
            call.cancel();
        }
    }
}
