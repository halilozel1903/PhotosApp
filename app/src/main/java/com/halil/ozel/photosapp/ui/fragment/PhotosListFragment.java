package com.halil.ozel.photosapp.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.halil.ozel.photosapp.BuildConfig;
import com.halil.ozel.photosapp.R;
import com.halil.ozel.photosapp.databinding.FragmentPhotosListBinding;
import com.halil.ozel.photosapp.ui.adapter.PhotosAdapter;
import com.halil.ozel.photosapp.utils.Constants;
import com.halil.ozel.photosapp.viewmodel.PhotoViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PhotosListFragment extends Fragment {
    private FragmentPhotosListBinding binding;
    private PhotosAdapter photosAdapter;
    private PhotoViewModel viewModel;
    private GridLayoutManager gridLayoutManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPhotosListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupMenu();
        setupRecyclerView();
        setupViewModel();
        setupScrollListener();
        setupSwipeRefresh();
    }

    private void setupMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_main, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int itemId = menuItem.getItemId();
                if (itemId == R.id.action_favorites) {
                    Navigation.findNavController(binding.getRoot())
                            .navigate(R.id.action_photosListFragment_to_favoritesFragment);
                    return true;
                } else if (itemId == R.id.action_about) {
                    showAboutDialog();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void setupRecyclerView() {
        if (getContext() == null || binding == null) {
            return;
        }
        
        gridLayoutManager = new GridLayoutManager(requireContext(), Constants.GRID_COLUMNS);
        binding.rvPhotos.setHasFixedSize(true);
        binding.rvPhotos.setLayoutManager(gridLayoutManager);

        photosAdapter = new PhotosAdapter(photo -> {
            if (binding != null) {
                // Navigate to detail fragment
                Bundle bundle = new Bundle();
                bundle.putString(Constants.EXTRA_POSTER_URL, photo.getImageUrl());
                bundle.putString(Constants.EXTRA_PHOTO_ID, photo.getId());
                bundle.putString(Constants.EXTRA_TITLE, photo.getTitle());
                Navigation.findNavController(binding.getRoot())
                        .navigate(R.id.action_photosListFragment_to_photoDetailFragment, bundle);
            }
        });
        binding.rvPhotos.setAdapter(photosAdapter);
    }

    private void setupViewModel() {
        if (getActivity() == null) {
            return;
        }
        
        viewModel = new ViewModelProvider(this).get(PhotoViewModel.class);

        viewModel.getPhotos().observe(getViewLifecycleOwner(), photos -> photosAdapter.submitList(photos));

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean firstLoad = loading && photosAdapter.getItemCount() == 0;
            binding.pbPhoto.setVisibility(firstLoad ? View.VISIBLE : View.GONE);
            if (!loading) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });

        // With photos on the screen an error is a short message, without photos it takes their place.
        viewModel.getError().observe(getViewLifecycleOwner(), failure -> {
            boolean hasPhotos = photosAdapter.getItemCount() > 0;
            binding.emptyView.setVisibility(failure != null && !hasPhotos ? View.VISIBLE : View.GONE);
            if (failure == null) {
                return;
            }
            int message = switch (failure) {
                case MISSING_KEY -> R.string.error_missing_key;
                case NETWORK -> R.string.error_network;
                case SERVICE -> R.string.error_generic;
            };
            if (hasPhotos) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            } else {
                binding.emptyView.setText(message);
            }
        });
    }

    private void setupScrollListener() {
        binding.rvPhotos.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                int lastVisible = gridLayoutManager.findLastVisibleItemPosition();
                if (dy > 0 && lastVisible >= photosAdapter.getItemCount() - Constants.VIEW_THRESHOLD) {
                    viewModel.loadNextPage();
                }
            }
        });
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void showAboutDialog() {
        if (getContext() == null) return;

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_about, null);
        ((TextView) dialogView.findViewById(R.id.tvVersion))
                .setText(getString(R.string.version, BuildConfig.VERSION_NAME));
        builder.setView(dialogView);
        builder.setPositiveButton(android.R.string.ok, (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}
