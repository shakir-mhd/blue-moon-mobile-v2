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
import com.bluemoon.resort.data.RoomModel;
import com.bluemoon.resort.databinding.FragmentPricingBinding;
import com.bluemoon.resort.ui.ResortNavigator;
import com.bluemoon.resort.ui.adapters.PricingAdapter;
import com.bluemoon.resort.ui.glass.AppleMotion;

import java.util.List;

/**
 * Displays room tariffs with a Night vs Full Day (24h Flex) toggle and optional room highlight.
 */
public class PricingFragment extends Fragment {

    private static final String ARG_TARGET_ROOM = "target_room";
    private static final String KEY_BILLING_PERIOD = "billing_period";

    private FragmentPricingBinding binding;
    @Nullable
    private ResortNavigator navigator;
    @NonNull
    private String billingPeriod = HotelRepository.STAY_NIGHT;
    @Nullable
    private String targetRoomId;
    private PricingAdapter adapter;

    @NonNull
    public static PricingFragment newInstance(@Nullable String targetRoomId) {
        PricingFragment fragment = new PricingFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TARGET_ROOM, targetRoomId);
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
        if (getArguments() != null) {
            targetRoomId = getArguments().getString(ARG_TARGET_ROOM);
        }
        if (savedInstanceState != null) {
            billingPeriod = savedInstanceState.getString(KEY_BILLING_PERIOD, HotelRepository.STAY_NIGHT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPricingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int widthDp = getResources().getConfiguration().screenWidthDp;
        int columns = widthDp >= 900 ? 4 : (widthDp >= 600 ? 2 : 1);

        GridLayoutManager layoutManager = new GridLayoutManager(requireContext(), columns);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return position == 0 ? columns : 1;
            }
        });
        binding.rvPricing.setLayoutManager(layoutManager);

        View hostRoot = requireActivity().findViewById(R.id.root_layout);
        AppleMotion.applyFloatingScrollPadding(binding.rvPricing, hostRoot);

        List<RoomModel> rooms = HotelRepository.getRooms();
        adapter = new PricingAdapter(rooms, billingPeriod, targetRoomId, hostRoot, new PricingAdapter.OnPricingListener() {
            @Override
            public void onPeriodChanged(@NonNull String newPeriod) {
                billingPeriod = newPeriod;
                adapter.setBillingPeriod(newPeriod);
            }

            @Override
            public void onBookNow(@NonNull String roomId, @NonNull String stayType) {
                if (navigator != null) {
                    navigator.openBookingDialog(roomId, stayType);
                }
            }
        });
        binding.rvPricing.setAdapter(adapter);

        if (targetRoomId != null) {
            for (int i = 0; i < rooms.size(); i++) {
                if (rooms.get(i).getId().equalsIgnoreCase(targetRoomId)) {
                    final int scrollPos = i + 1;
                    binding.rvPricing.post(() -> {
                        if (binding != null) {
                            binding.rvPricing.smoothScrollToPosition(scrollPos);
                        }
                    });
                    break;
                }
            }
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_BILLING_PERIOD, billingPeriod);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
