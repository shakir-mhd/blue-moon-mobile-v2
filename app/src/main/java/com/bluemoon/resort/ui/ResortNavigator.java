package com.bluemoon.resort.ui;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Shared navigation and modal dialog contract implemented by MainActivity.
 */
public interface ResortNavigator {
    void navigateToRooms();

    void navigateToPricing(@Nullable String targetRoomId);

    void navigateToAmenities();

    void openAmenityDetail(int amenityId);

    void openGalleryLightbox(int initialIndex);

    void openBookingDialog(@NonNull String roomId, @NonNull String stayType);
}
