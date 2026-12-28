package com.bluemoon.resort.ui.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.viewpager2.widget.ViewPager2;

import com.bluemoon.resort.R;
import com.bluemoon.resort.data.GalleryItem;
import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.databinding.DialogGalleryLightboxBinding;
import com.bluemoon.resort.ui.adapters.GalleryPagerAdapter;
import com.bluemoon.resort.ui.glass.AppleMotion;

import java.util.List;

/**
 * Full-screen swipeable photo lightbox dialog with caption and navigation controls.
 */
public class GalleryLightboxDialogFragment extends DialogFragment {

    public static final String TAG = "GalleryLightboxDialog";
    private static final String ARG_INITIAL_INDEX = "initial_index";
    private static final String KEY_CURRENT_INDEX = "current_index";

    private DialogGalleryLightboxBinding binding;
    private List<GalleryItem> items;
    private int currentIndex = 0;

    @NonNull
    public static GalleryLightboxDialogFragment newInstance(int initialIndex) {
        GalleryLightboxDialogFragment fragment = new GalleryLightboxDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_INITIAL_INDEX, initialIndex);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.Theme_HotelTheBlueMoon_FullscreenDialog);
        items = HotelRepository.getGallery();

        int rawIndex = savedInstanceState != null
                ? savedInstanceState.getInt(KEY_CURRENT_INDEX, 0)
                : (getArguments() != null ? getArguments().getInt(ARG_INITIAL_INDEX, 0) : 0);
        currentIndex = Math.max(0, Math.min(rawIndex, items.size() - 1));
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogGalleryLightboxBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        GalleryPagerAdapter adapter = new GalleryPagerAdapter(items);
        binding.vpGallery.setAdapter(adapter);
        binding.vpGallery.setCurrentItem(currentIndex, false);
        updateCaption(currentIndex);

        binding.vpGallery.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                currentIndex = position;
                updateCaption(position);
            }
        });

        binding.btnClose.setOnClickListener(v -> dismiss());
        binding.btnPrev.setOnClickListener(v -> {
            int next = currentIndex > 0 ? currentIndex - 1 : items.size() - 1;
            binding.vpGallery.setCurrentItem(next, true);
        });
        binding.btnNext.setOnClickListener(v -> {
            int next = currentIndex < items.size() - 1 ? currentIndex + 1 : 0;
            binding.vpGallery.setCurrentItem(next, true);
        });
    }

    private void updateCaption(int position) {
        GalleryItem item = items.get(position);
        binding.tvCaption.setText(item.getTitle());
        binding.tvCounter.setText((position + 1) + " of " + items.size());
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            Window window = dialog.getWindow();
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            AppleMotion.applyDialogBackdropBlur(window, 0.78f);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_CURRENT_INDEX, currentIndex);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
