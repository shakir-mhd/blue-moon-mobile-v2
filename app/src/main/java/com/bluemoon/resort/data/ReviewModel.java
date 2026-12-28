package com.bluemoon.resort.data;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

/**
 * Immutable model representing a guest review testimonial.
 */
public final class ReviewModel {
    private final int id;
    @NonNull
    private final String authorName;
    @NonNull
    private final String role;
    @NonNull
    private final String comment;
    @DrawableRes
    private final int avatarRes;
    private final int rating;

    public ReviewModel(
            int id,
            @NonNull String authorName,
            @NonNull String role,
            @NonNull String comment,
            @DrawableRes int avatarRes,
            int rating
    ) {
        this.id = id;
        this.authorName = authorName;
        this.role = role;
        this.comment = comment;
        this.avatarRes = avatarRes;
        this.rating = rating;
    }

    public int getId() {
        return id;
    }

    @NonNull
    public String getAuthorName() {
        return authorName;
    }

    @NonNull
    public String getRole() {
        return role;
    }

    @NonNull
    public String getComment() {
        return comment;
    }

    @DrawableRes
    public int getAvatarRes() {
        return avatarRes;
    }

    public int getRating() {
        return rating;
    }
}
