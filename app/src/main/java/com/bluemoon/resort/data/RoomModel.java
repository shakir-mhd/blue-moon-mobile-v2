package com.bluemoon.resort.data;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable model representing a hotel room type and its stay packages.
 */
public final class RoomModel {
    @NonNull
    private final String id;
    @NonNull
    private final String name;
    @NonNull
    private final String description;
    private final int capacity;
    private final int sizeSqm;
    @NonNull
    private final String bedConfig;
    private final long priceNight;
    private final long priceDay;
    @NonNull
    private final List<String> perksNight;
    @NonNull
    private final List<String> perksDay;
    @DrawableRes
    private final int imageRes;
    private final boolean isLuxuryChoice;

    public RoomModel(
            @NonNull String id,
            @NonNull String name,
            @NonNull String description,
            int capacity,
            int sizeSqm,
            @NonNull String bedConfig,
            long priceNight,
            long priceDay,
            @NonNull List<String> perksNight,
            @NonNull List<String> perksDay,
            @DrawableRes int imageRes,
            boolean isLuxuryChoice
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.capacity = capacity;
        this.sizeSqm = sizeSqm;
        this.bedConfig = bedConfig;
        this.priceNight = priceNight;
        this.priceDay = priceDay;
        this.perksNight = Collections.unmodifiableList(new ArrayList<>(perksNight));
        this.perksDay = Collections.unmodifiableList(new ArrayList<>(perksDay));
        this.imageRes = imageRes;
        this.isLuxuryChoice = isLuxuryChoice;
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @NonNull
    public String getDescription() {
        return description;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getSizeSqm() {
        return sizeSqm;
    }

    @NonNull
    public String getBedConfig() {
        return bedConfig;
    }

    public long getPriceNight() {
        return priceNight;
    }

    public long getPriceDay() {
        return priceDay;
    }

    @NonNull
    public List<String> getPerksNight() {
        return perksNight;
    }

    @NonNull
    public List<String> getPerksDay() {
        return perksDay;
    }

    @DrawableRes
    public int getImageRes() {
        return imageRes;
    }

    public boolean isLuxuryChoice() {
        return isLuxuryChoice;
    }
}
