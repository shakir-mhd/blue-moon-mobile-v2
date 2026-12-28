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
import com.bluemoon.resort.databinding.FragmentRoomsBinding;
import com.bluemoon.resort.ui.ResortNavigator;
import com.bluemoon.resort.ui.adapters.RoomsAdapter;
import com.bluemoon.resort.ui.glass.AppleMotion;

/**
 * Displays all resort rooms in an adaptive 1- or 2-column grid.
 */
public class RoomsFragment extends Fragment {

    private FragmentRoomsBinding binding;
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
        binding = FragmentRoomsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int widthDp = getResources().getConfiguration().screenWidthDp;
        int columns = widthDp >= 700 ? 2 : 1;

        GridLayoutManager layoutManager = new GridLayoutManager(requireContext(), columns);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return position == 0 ? columns : 1;
            }
        });
        binding.rvRooms.setLayoutManager(layoutManager);

        View hostRoot = requireActivity().findViewById(R.id.root_layout);
        AppleMotion.applyFloatingScrollPadding(binding.rvRooms, hostRoot);

        RoomsAdapter adapter = new RoomsAdapter(HotelRepository.getRooms(), hostRoot, new RoomsAdapter.OnRoomActionListener() {
            @Override
            public void onBookNow(@NonNull String roomId) {
                if (navigator != null) {
                    navigator.openBookingDialog(roomId, HotelRepository.STAY_NIGHT);
                }
            }

            @Override
            public void onViewTariffs(@NonNull String roomId) {
                if (navigator != null) {
                    navigator.navigateToPricing(roomId);
                }
            }
        });
        binding.rvRooms.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
