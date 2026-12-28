package com.bluemoon.resort.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bluemoon.resort.R;
import com.bluemoon.resort.data.AmenityModel;
import com.bluemoon.resort.ui.glass.AppleMotion;

import java.util.List;

/**
 * RecyclerView adapter displaying the Amenities header banner and facility cards.
 */
public class AmenitiesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnAmenityClickListener {
        void onAmenityClicked(int amenityId);
    }

    private final List<AmenityModel> amenities;
    @Nullable
    private final View hostRoot;
    private final OnAmenityClickListener listener;

    public AmenitiesAdapter(
            @NonNull List<AmenityModel> amenities,
            @Nullable View hostRoot,
            @NonNull OnAmenityClickListener listener
    ) {
        this.amenities = amenities;
        this.hostRoot = hostRoot;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? 0 : 1;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == 0) {
            return new HeaderVH(inflater.inflate(R.layout.item_amenities_header, parent, false));
        }
        return new AmenityVH(inflater.inflate(R.layout.item_amenity_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderVH) {
            ((HeaderVH) holder).bind(hostRoot);
        } else if (holder instanceof AmenityVH) {
            AmenityModel amenity = amenities.get(position - 1);
            ((AmenityVH) holder).bind(amenity, listener);
        }
    }

    @Override
    public int getItemCount() {
        return amenities.size() + 1;
    }

    static class HeaderVH extends RecyclerView.ViewHolder {
        private final View headerTextGroup;
        private boolean insetApplied = false;

        HeaderVH(@NonNull View itemView) {
            super(itemView);
            headerTextGroup = itemView.findViewById(R.id.header_text_group);
        }

        void bind(@Nullable View hostRoot) {
            if (!insetApplied && headerTextGroup != null) {
                insetApplied = true;
                AppleMotion.applyFloatingTopHeaderInset(headerTextGroup, hostRoot);
            }
        }
    }

    static class AmenityVH extends RecyclerView.ViewHolder {
        private final ImageView image;
        private final TextView hours;
        private final TextView title;
        private final TextView desc;

        AmenityVH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.iv_amenity_image);
            hours = itemView.findViewById(R.id.tv_hours);
            title = itemView.findViewById(R.id.tv_amenity_title);
            desc = itemView.findViewById(R.id.tv_amenity_desc);

            AppleMotion.attachPressScale(itemView);
        }

        void bind(@NonNull AmenityModel amenity, @NonNull OnAmenityClickListener listener) {
            image.setImageResource(amenity.getImageRes());
            image.setContentDescription(amenity.getTitle());
            hours.setText(amenity.getOpeningHours());
            title.setText(amenity.getTitle());
            desc.setText(amenity.getShortDesc());
            itemView.setOnClickListener(v -> listener.onAmenityClicked(amenity.getId()));
        }
    }
}
