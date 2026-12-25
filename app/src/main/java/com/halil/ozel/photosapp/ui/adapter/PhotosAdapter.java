package com.halil.ozel.photosapp.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.halil.ozel.photosapp.databinding.ItemPhotoBinding;
import com.halil.ozel.photosapp.data.Photo;
import com.halil.ozel.photosapp.utils.ImageLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PhotosAdapter extends RecyclerView.Adapter<PhotosAdapter.PhotosHolder> {

    private final OnPhotoClickListener listener;
    private List<Photo> photoList = new ArrayList<>();

    public interface OnPhotoClickListener {
        void onPhotoClick(Photo photo);
    }

    public PhotosAdapter(OnPhotoClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PhotosHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPhotoBinding binding = ItemPhotoBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new PhotosHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final PhotosHolder holder, int position) {
        Photo photo = photoList.get(position);
        holder.bind(photo);
    }

    @Override
    public int getItemCount() {
        return photoList.size();
    }

    public void submitList(List<Photo> newPhotos) {
        if (newPhotos != null) {
            DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new PhotoDiffCallback(this.photoList, newPhotos));
            this.photoList = new ArrayList<>(newPhotos);
            diffResult.dispatchUpdatesTo(this);
        }
    }

    public class PhotosHolder extends RecyclerView.ViewHolder {
        private final ItemPhotoBinding binding;

        public PhotosHolder(@NonNull ItemPhotoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Photo photo) {
            if (photo == null) {
                return;
            }

            String url = photo.getImageUrl();

            if (url != null) {
                binding.ivPhoto.setContentDescription(photo.getTitle());
                ImageLoader.loadImage(binding.ivPhoto, url);

                binding.getRoot().setOnClickListener(view -> {
                    if (listener != null) {
                        listener.onPhotoClick(photo);
                    }
                });
            } else {
                // Set placeholder if URL cannot be built
                binding.getRoot().setOnClickListener(null);
                binding.ivPhoto.setImageResource(com.halil.ozel.photosapp.R.drawable.ic_launcher_background);
            }
        }
    }

    // DiffUtil for efficient RecyclerView updates
    private static class PhotoDiffCallback extends DiffUtil.Callback {
        private final List<Photo> oldList;
        private final List<Photo> newList;

        public PhotoDiffCallback(List<Photo> oldList, List<Photo> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() {
            return oldList.size();
        }

        @Override
        public int getNewListSize() {
            return newList.size();
        }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            Photo oldPhoto = oldList.get(oldItemPosition);
            Photo newPhoto = newList.get(newItemPosition);
            if (oldPhoto == null || newPhoto == null || 
                oldPhoto.getId() == null || newPhoto.getId() == null) {
                return false;
            }
            return oldPhoto.getId().equals(newPhoto.getId());
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            Photo oldPhoto = oldList.get(oldItemPosition);
            Photo newPhoto = newList.get(newItemPosition);
            if (oldPhoto == null || newPhoto == null) {
                return oldPhoto == newPhoto;
            }
            return oldPhoto.getId() != null && oldPhoto.getId().equals(newPhoto.getId()) &&
                   Objects.equals(oldPhoto.getTitle(), newPhoto.getTitle());
        }
    }
}
