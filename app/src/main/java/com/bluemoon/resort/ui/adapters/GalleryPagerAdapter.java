package com.bluemoon.resort.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bluemoon.resort.R;
import com.bluemoon.resort.data.GalleryItem;

import java.util.List;

/**
 * ViewPager2 adapter displaying full-screen gallery photos inside the lightbox.
 */
public class GalleryPagerAdapter extends RecyclerView.Adapter<GalleryPagerAdapter.PageVH> {

    private final List<GalleryItem> items;

    public GalleryPagerAdapter(@NonNull List<GalleryItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public PageVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gallery_page, parent, false);
        return new PageVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PageVH holder, int position) {
        GalleryItem item = items.get(position);
        holder.image.setImageResource(item.getImageRes());
        holder.image.setContentDescription(item.getTitle());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class PageVH extends RecyclerView.ViewHolder {
        private final ImageView image;

        PageVH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.iv_gallery_photo);
        }
    }
}
