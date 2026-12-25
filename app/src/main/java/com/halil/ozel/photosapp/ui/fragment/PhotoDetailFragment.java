package com.halil.ozel.photosapp.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.navigation.Navigation;

import com.halil.ozel.photosapp.R;
import com.halil.ozel.photosapp.data.local.FavoritePhoto;
import com.halil.ozel.photosapp.data.local.FavoritesManager;
import com.halil.ozel.photosapp.databinding.FragmentPhotoDetailBinding;
import com.halil.ozel.photosapp.utils.Constants;
import com.halil.ozel.photosapp.utils.ImageLoader;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PhotoDetailFragment extends Fragment {
    private FragmentPhotoDetailBinding binding;
    private String posterUrl;
    private String photoId;
    private String title;

    @Inject
    FavoritesManager favoritesManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPhotoDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            posterUrl = getArguments().getString(Constants.EXTRA_POSTER_URL);
            photoId = getArguments().getString(Constants.EXTRA_PHOTO_ID, posterUrl); // Use URL as fallback ID
            title = getArguments().getString(Constants.EXTRA_TITLE, "");
            binding.ivPhotoDetail.setContentDescription(title);
            if (posterUrl != null) {
                ImageLoader.loadDetailImage(binding.ivPhotoDetail, posterUrl);
            }
        }

        setupMenu();

        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() != null && !getActivity().isFinishing()) {
                Navigation.findNavController(v).navigateUp();
            }
        });

        binding.btnFavorite.setOnClickListener(v -> toggleFavorite());

        updateFavoriteButton();
    }

    private void setupMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_photo_detail, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                if (menuItem.getItemId() == R.id.action_share) {
                    sharePhoto();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void toggleFavorite() {
        if (photoId == null || posterUrl == null) {
            return;
        }
        
        if (favoritesManager.isFavorite(photoId)) {
            favoritesManager.removeFavorite(photoId);
            if (getContext() != null) {
                Toast.makeText(getContext(), R.string.removed_from_favorites, Toast.LENGTH_SHORT).show();
            }
        } else {
            FavoritePhoto favorite = new FavoritePhoto(photoId, posterUrl, title);
            favoritesManager.addFavorite(favorite);
            if (getContext() != null) {
                Toast.makeText(getContext(), R.string.added_to_favorites, Toast.LENGTH_SHORT).show();
            }
        }
        updateFavoriteButton();
    }

    private void updateFavoriteButton() {
        if (photoId == null || binding == null) {
            return;
        }
        
        if (favoritesManager.isFavorite(photoId)) {
            binding.btnFavorite.setImageResource(android.R.drawable.star_big_on);
            binding.btnFavorite.setContentDescription(getString(R.string.remove_favorite));
        } else {
            binding.btnFavorite.setImageResource(android.R.drawable.star_big_off);
            binding.btnFavorite.setContentDescription(getString(R.string.add_to_favorites));
        }
    }

    private void sharePhoto() {
        if (posterUrl == null) {
            return;
        }
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, title)
                .putExtra(Intent.EXTRA_TEXT, posterUrl);
        startActivity(Intent.createChooser(send, getString(R.string.share)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
