package com.bluemoon.resort.ui.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.bluemoon.resort.R;
import com.bluemoon.resort.data.AmenityModel;
import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.databinding.DialogAmenityDetailBinding;
import com.bluemoon.resort.ui.ResortNavigator;
import com.bluemoon.resort.ui.glass.AppleMotion;

/**
 * Dialog displaying full amenity details, opening hours, highlights, and booking trigger.
 */
public class AmenityDetailDialogFragment extends DialogFragment {

    public static final String TAG = "AmenityDetailDialog";
    private static final String ARG_AMENITY_ID = "amenity_id";

    private DialogAmenityDetailBinding binding;
    @Nullable
    private ResortNavigator navigator;

    @NonNull
    public static AmenityDetailDialogFragment newInstance(int amenityId) {
        AmenityDetailDialogFragment fragment = new AmenityDetailDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_AMENITY_ID, amenityId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof ResortNavigator) {
            navigator = (ResortNavigator) context;
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        navigator = null;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.Theme_HotelTheBlueMoon_Dialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogAmenityDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int amenityId = getArguments() != null ? getArguments().getInt(ARG_AMENITY_ID, -1) : -1;
        AmenityModel amenity = HotelRepository.getAmenity(amenityId);
        if (amenity == null) {
            dismiss();
            return;
        }

        binding.ivAmenityImage.setImageResource(amenity.getImageRes());
        binding.ivAmenityImage.setContentDescription(amenity.getTitle());
        binding.tvTitle.setText(amenity.getTitle());
        binding.tvHours.setText("Hours: " + amenity.getOpeningHours());
        binding.tvFullDesc.setText(amenity.getFullDesc());

        binding.highlightsContainer.removeAllViews();
        int vPad = dpToPx(4);
        int endPad = dpToPx(8);
        for (String highlight : amenity.getHighlights()) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, vPad, 0, vPad);

            TextView check = new TextView(requireContext());
            check.setText("✓");
            check.setTextColor(ContextCompat.getColor(requireContext(), R.color.resort_gold_500));
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            check.setTypeface(null, android.graphics.Typeface.BOLD);
            check.setPadding(0, 0, endPad, 0);

            TextView text = new TextView(requireContext());
            text.setText(highlight);
            text.setTextColor(ContextCompat.getColor(requireContext(), R.color.slate_800));
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            text.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ));

            row.addView(check);
            row.addView(text);
            binding.highlightsContainer.addView(row);
        }

        binding.btnClose.setOnClickListener(v -> dismiss());
        binding.btnDismiss.setOnClickListener(v -> dismiss());
        binding.btnBookExperience.setOnClickListener(v -> {
            dismiss();
            if (navigator != null) {
                navigator.openBookingDialog("single", HotelRepository.STAY_NIGHT);
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            Window window = dialog.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            AppleMotion.applyDialogBackdropBlur(window, 0.42f);
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.94f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics()
        ));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
