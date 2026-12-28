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
import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.data.RoomModel;
import com.bluemoon.resort.ui.glass.AppleMotion;

import java.util.List;

/**
 * RecyclerView adapter displaying the Rooms header banner and room cards.
 */
public class RoomsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnRoomActionListener {
        void onBookNow(@NonNull String roomId);

        void onViewTariffs(@NonNull String roomId);
    }

    public static final int VIEW_TYPE_HEADER = 0;
    public static final int VIEW_TYPE_ITEM = 1;

    private final List<RoomModel> rooms;
    @Nullable
    private final View hostRoot;
    private final OnRoomActionListener listener;

    public RoomsAdapter(
            @NonNull List<RoomModel> rooms,
            @Nullable View hostRoot,
            @NonNull OnRoomActionListener listener
    ) {
        this.rooms = rooms;
        this.hostRoot = hostRoot;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? VIEW_TYPE_HEADER : VIEW_TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            View v = inflater.inflate(R.layout.item_rooms_header, parent, false);
            return new HeaderVH(v);
        }
        View v = inflater.inflate(R.layout.item_room_card, parent, false);
        return new RoomVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderVH) {
            ((HeaderVH) holder).bind(hostRoot);
        } else if (holder instanceof RoomVH) {
            RoomModel room = rooms.get(position - 1);
            ((RoomVH) holder).bind(room, listener);
        }
    }

    @Override
    public int getItemCount() {
        return rooms.size() + 1;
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

    static class RoomVH extends RecyclerView.ViewHolder {
        private final ImageView image;
        private final TextView badge;
        private final TextView name;
        private final TextView price;
        private final TextView desc;
        private final TextView capacity;
        private final TextView size;
        private final TextView bed;
        private final View btnBook;
        private final View btnTariffs;

        RoomVH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.iv_room_image);
            badge = itemView.findViewById(R.id.tv_luxury_badge);
            name = itemView.findViewById(R.id.tv_room_name);
            price = itemView.findViewById(R.id.tv_room_price);
            desc = itemView.findViewById(R.id.tv_room_desc);
            capacity = itemView.findViewById(R.id.tv_spec_capacity);
            size = itemView.findViewById(R.id.tv_spec_size);
            bed = itemView.findViewById(R.id.tv_spec_bed);
            btnBook = itemView.findViewById(R.id.btn_book_now);
            btnTariffs = itemView.findViewById(R.id.btn_view_tariffs);

            AppleMotion.attachPressScale(btnBook);
            AppleMotion.attachPressScale(btnTariffs);
        }

        void bind(@NonNull RoomModel room, @NonNull OnRoomActionListener listener) {
            image.setImageResource(room.getImageRes());
            image.setContentDescription(room.getName());
            badge.setVisibility(room.isLuxuryChoice() ? View.VISIBLE : View.GONE);
            name.setText(room.getName());
            price.setText(HotelRepository.formatLKR(room.getPriceNight()));
            desc.setText(room.getDescription());
            capacity.setText(room.getCapacity() + (room.getCapacity() == 1 ? " Guest" : " Guests"));
            size.setText(room.getSizeSqm() + " m²");
            bed.setText(room.getBedConfig());

            btnBook.setOnClickListener(v -> listener.onBookNow(room.getId()));
            btnTariffs.setOnClickListener(v -> listener.onViewTariffs(room.getId()));
        }
    }
}
