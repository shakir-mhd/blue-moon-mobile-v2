package com.bluemoon.resort.ui.screens;

import android.content.Context;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bluemoon.resort.R;
import com.bluemoon.resort.data.AmenityModel;
import com.bluemoon.resort.data.GalleryItem;
import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.data.ReviewModel;
import com.bluemoon.resort.data.RoomModel;
import com.bluemoon.resort.databinding.FragmentHomeBinding;
import com.bluemoon.resort.ui.ResortNavigator;
import com.bluemoon.resort.ui.glass.AppleMotion;
import androidx.core.content.ContextCompat;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

/**
 * Landing screen displaying hero banner, about preview, featured rooms,
 * signature amenities, gallery grid, guest testimonials, and CTA banner.
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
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
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View hostRoot = requireActivity().findViewById(R.id.root_layout);
        AppleMotion.applyFloatingScrollPadding(binding.homeScroll, hostRoot);
        AppleMotion.applyFloatingTopHeaderInset(binding.headerTextGroup, hostRoot);

        AppleMotion.attachPressScale(binding.btnHeroBook);
        AppleMotion.attachPressScale(binding.btnExploreRooms);
        AppleMotion.attachPressScale(binding.btnViewAllRooms);
        AppleMotion.attachPressScale(binding.btnViewAllAmenities);
        AppleMotion.attachPressScale(binding.btnBottomReserve);

        binding.btnHeroBook.setOnClickListener(v -> {
            if (navigator != null) {
                navigator.openBookingDialog("single", HotelRepository.STAY_NIGHT);
            }
        });
        binding.btnExploreRooms.setOnClickListener(v -> {
            if (navigator != null) {
                navigator.navigateToRooms();
            }
        });
        binding.btnViewAllRooms.setOnClickListener(v -> {
            if (navigator != null) {
                navigator.navigateToRooms();
            }
        });
        binding.btnViewAllAmenities.setOnClickListener(v -> {
            if (navigator != null) {
                navigator.navigateToAmenities();
            }
        });
        binding.btnBottomReserve.setOnClickListener(v -> {
            if (navigator != null) {
                navigator.openBookingDialog("single", HotelRepository.STAY_NIGHT);
            }
        });

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        populateFeaturedRooms(inflater);
        populateFeaturedAmenities(inflater);
        populateGalleryGrid();
        populateReviews(inflater);
    }

    private void populateFeaturedRooms(@NonNull LayoutInflater inflater) {
        binding.featuredRoomsContainer.removeAllViews();
        List<RoomModel> rooms = HotelRepository.getRooms();
        int count = Math.min(2, rooms.size());
        for (int i = 0; i < count; i++) {
            RoomModel room = rooms.get(i);
            View card = inflater.inflate(R.layout.item_home_room, binding.featuredRoomsContainer, false);

            ImageView image = card.findViewById(R.id.iv_room_image);
            TextView name = card.findViewById(R.id.tv_room_name);
            TextView price = card.findViewById(R.id.tv_room_price);
            TextView desc = card.findViewById(R.id.tv_room_desc);
            View btnBook = card.findViewById(R.id.btn_book_now);
            View btnTariffs = card.findViewById(R.id.btn_view_tariffs);

            image.setImageResource(room.getImageRes());
            image.setContentDescription(room.getName());
            name.setText(room.getName());
            price.setText(HotelRepository.formatLKR(room.getPriceNight()) + " / night");
            desc.setText(room.getDescription());

            btnBook.setOnClickListener(v -> {
                if (navigator != null) {
                    navigator.openBookingDialog(room.getId(), HotelRepository.STAY_NIGHT);
                }
            });
            btnTariffs.setOnClickListener(v -> {
                if (navigator != null) {
                    navigator.navigateToPricing(room.getId());
                }
            });
            AppleMotion.attachPressScale(btnBook);
            AppleMotion.attachPressScale(btnTariffs);

            binding.featuredRoomsContainer.addView(card);
        }
    }

    private void populateFeaturedAmenities(@NonNull LayoutInflater inflater) {
        binding.featuredAmenitiesContainer.removeAllViews();
        List<AmenityModel> amenities = HotelRepository.getAmenities();
        int count = Math.min(3, amenities.size());
        for (int i = 0; i < count; i++) {
            AmenityModel amenity = amenities.get(i);
            View card = inflater.inflate(R.layout.item_home_amenity, binding.featuredAmenitiesContainer, false);

            ImageView image = card.findViewById(R.id.iv_amenity_image);
            TextView title = card.findViewById(R.id.tv_amenity_title);
            TextView desc = card.findViewById(R.id.tv_amenity_desc);

            image.setImageResource(amenity.getImageRes());
            image.setContentDescription(amenity.getTitle());
            title.setText(amenity.getTitle());
            desc.setText(amenity.getShortDesc());

            card.setOnClickListener(v -> {
                if (navigator != null) {
                    navigator.openAmenityDetail(amenity.getId());
                }
            });
            AppleMotion.attachPressScale(card);

            binding.featuredAmenitiesContainer.addView(card);
        }
    }

    private void populateGalleryGrid() {
        binding.galleryGridContainer.removeAllViews();
        List<GalleryItem> gallery = HotelRepository.getGallery();
        int gapPx = dpToPx(10);
        int heightPx = dpToPx(134);
        int cornerPx = dpToPx(16);

        for (int i = 0; i < gallery.size(); i += 2) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rowParams.bottomMargin = gapPx;
            row.setLayoutParams(rowParams);

            for (int col = 0; col < 2; col++) {
                int idx = i + col;
                if (idx >= gallery.size()) {
                    View spacer = new View(requireContext());
                    LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(0, heightPx, 1f);
                    spacerParams.setMarginStart(gapPx / 2);
                    row.addView(spacer, spacerParams);
                    continue;
                }
                GalleryItem item = gallery.get(idx);
                MaterialCardView card = new MaterialCardView(requireContext());
                card.setRadius(cornerPx);
                card.setCardElevation(dpToPx(1));
                card.setStrokeWidth(dpToPx(1));
                card.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.glass_hairline));
                card.setClickable(true);
                card.setFocusable(true);
                AppleMotion.attachPressScale(card);

                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(0, heightPx, 1f);
                if (col == 0) {
                    cardParams.setMarginEnd(gapPx / 2);
                } else {
                    cardParams.setMarginStart(gapPx / 2);
                }
                card.setLayoutParams(cardParams);

                ImageView iv = new ImageView(requireContext());
                iv.setLayoutParams(new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                ));
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setImageResource(item.getImageRes());
                iv.setContentDescription(item.getTitle());
                card.addView(iv);

                final int selectedIndex = idx;
                card.setOnClickListener(v -> {
                    if (navigator != null) {
                        navigator.openGalleryLightbox(selectedIndex);
                    }
                });
                row.addView(card);
            }
            binding.galleryGridContainer.addView(row);
        }
    }

    private void populateReviews(@NonNull LayoutInflater inflater) {
        binding.reviewsContainer.removeAllViews();
        List<ReviewModel> reviews = HotelRepository.getReviews();
        int count = Math.min(2, reviews.size());
        int starSize = dpToPx(16);

        for (int i = 0; i < count; i++) {
            ReviewModel review = reviews.get(i);
            View card = inflater.inflate(R.layout.item_home_review, binding.reviewsContainer, false);

            LinearLayout starsContainer = card.findViewById(R.id.stars_container);
            TextView comment = card.findViewById(R.id.tv_review_comment);
            ImageView avatar = card.findViewById(R.id.iv_review_avatar);
            TextView author = card.findViewById(R.id.tv_review_author);
            TextView role = card.findViewById(R.id.tv_review_role);

            starsContainer.removeAllViews();
            for (int s = 0; s < review.getRating(); s++) {
                ImageView star = new ImageView(requireContext());
                star.setImageResource(R.drawable.ic_star);
                star.setContentDescription(null);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(starSize, starSize);
                star.setLayoutParams(lp);
                starsContainer.addView(star);
            }

            comment.setText("\"" + review.getComment() + "\"");
            avatar.setImageResource(review.getAvatarRes());
            avatar.setContentDescription(review.getAuthorName());
            author.setText(review.getAuthorName());
            role.setText(review.getRole());

            binding.reviewsContainer.addView(card);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        ));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
