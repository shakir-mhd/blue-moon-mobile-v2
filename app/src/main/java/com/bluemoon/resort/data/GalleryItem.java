package com.bluemoon.resort.data;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

/**
 * Immutable model representing a gallery image and its caption.
 */
public final class GalleryItem {
    private final int id;
    @NonNull
    private final String title;
    @DrawableRes
    private final int imageRes;

    public GalleryItem(int id, @NonNull String title, @DrawableRes int imageRes) {
        this.id = id;
        this.title = title;
        this.imageRes = imageRes;
    }

    public int getId() {
        return id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @DrawableRes
    public int getImageRes() {
        return imageRes;
    }
}
