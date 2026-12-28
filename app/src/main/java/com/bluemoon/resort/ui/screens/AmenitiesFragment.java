package com.bluemoon.resort.ui.screens;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bluemoon.resort.R;
import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.databinding.FragmentAmenitiesBinding;
import com.bluemoon.resort.ui.ResortNavigator;
import com.bluemoon.resort.ui.adapters.AmenitiesAdapter;
import com.bluemoon.resort.ui.glass.AppleMotion;

/**
 * Displays all resort amenities and facilities in an adaptive 1-, 2-, or 3-column grid.
 */
public class AmenitiesFragment extends Fragment {

    private FragmentAmenitiesBinding binding;
    @Nullable
    private ResortNavigator navigator;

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

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAmenitiesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int widthDp = getResources().getConfiguration().screenWidthDp;
        int columns = widthDp >= 900 ? 3 : (widthDp >= 600 ? 2 : 1);

        GridLayoutManager layoutManager = new GridLayoutManager(requireContext(), columns);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return position == 0 ? columns : 1;
            }
        });
        binding.rvAmenities.setLayoutManager(layoutManager);

        View hostRoot = requireActivity().findViewById(R.id.root_layout);
        AppleMotion.applyFloatingScrollPadding(binding.rvAmenities, hostRoot);

        AmenitiesAdapter adapter = new AmenitiesAdapter(HotelRepository.getAmenities(), hostRoot, amenityId -> {
            if (navigator != null) {
                navigator.openAmenityDetail(amenityId);
            }
        });
        binding.rvAmenities.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
