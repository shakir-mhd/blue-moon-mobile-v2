package com.bluemoon.resort.data;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable model representing a resort amenity or facility.
 */
public final class AmenityModel {
    private final int id;
    @NonNull
    private final String title;
    @NonNull
    private final String shortDesc;
    @NonNull
    private final String fullDesc;
    @DrawableRes
    private final int imageRes;
    @NonNull
    private final String openingHours;
    @NonNull
    private final List<String> highlights;

    public AmenityModel(
            int id,
            @NonNull String title,
            @NonNull String shortDesc,
            @NonNull String fullDesc,
            @DrawableRes int imageRes,
            @NonNull String openingHours,
            @NonNull List<String> highlights
    ) {
        this.id = id;
        this.title = title;
        this.shortDesc = shortDesc;
        this.fullDesc = fullDesc;
        this.imageRes = imageRes;
        this.openingHours = openingHours;
        this.highlights = Collections.unmodifiableList(new ArrayList<>(highlights));
    }

    public int getId() {
        return id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @NonNull
    public String getShortDesc() {
        return shortDesc;
    }

    @NonNull
    public String getFullDesc() {
        return fullDesc;
    }

    @DrawableRes
    public int getImageRes() {
        return imageRes;
    }

    @NonNull
    public String getOpeningHours() {
        return openingHours;
    }

    @NonNull
    public List<String> getHighlights() {
        return highlights;
    }
}
