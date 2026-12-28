package com.bluemoon.resort.ui.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bluemoon.resort.R;
import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.data.RoomModel;
import com.bluemoon.resort.ui.glass.AppleMotion;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Objects;

/**
 * RecyclerView adapter displaying the Pricing header with Night/Day toggle and tariff cards.
 */
public class PricingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnPricingListener {
        void onPeriodChanged(@NonNull String newPeriod);

        void onBookNow(@NonNull String roomId, @NonNull String stayType);
    }

    private final List<RoomModel> rooms;
    @NonNull
    private String billingPeriod;
    @Nullable
    private final String highlightedRoomId;
    @Nullable
    private final View hostRoot;
    private final OnPricingListener listener;

    public PricingAdapter(
            @NonNull List<RoomModel> rooms,
            @NonNull String billingPeriod,
            @Nullable String highlightedRoomId,
            @Nullable View hostRoot,
            @NonNull OnPricingListener listener
    ) {
        this.rooms = rooms;
        this.billingPeriod = billingPeriod;
        this.highlightedRoomId = highlightedRoomId;
        this.hostRoot = hostRoot;
        this.listener = listener;
    }

    public void setBillingPeriod(@NonNull String period) {
        if (!Objects.equals(this.billingPeriod, period)) {
            this.billingPeriod = period;
            notifyItemRangeChanged(0, getItemCount());
        }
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
            return new HeaderVH(inflater.inflate(R.layout.item_pricing_header, parent, false));
        }
        return new CardVH(inflater.inflate(R.layout.item_pricing_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderVH) {
            ((HeaderVH) holder).bind(billingPeriod, hostRoot, listener);
        } else if (holder instanceof CardVH) {
            RoomModel room = rooms.get(position - 1);
            boolean isHighlighted = room.getId().equalsIgnoreCase(highlightedRoomId);
            ((CardVH) holder).bind(room, billingPeriod, isHighlighted, listener);
        }
    }

    @Override
    public int getItemCount() {
        return rooms.size() + 1;
    }

    static class HeaderVH extends RecyclerView.ViewHolder {
        private final View headerTextGroup;
        private final TextView btnNight;
        private final TextView btnDay;
        private final TextView tvNote;
        private boolean insetApplied = false;

        HeaderVH(@NonNull View itemView) {
            super(itemView);
            headerTextGroup = itemView.findViewById(R.id.header_text_group);
            btnNight = itemView.findViewById(R.id.btn_toggle_night);
            btnDay = itemView.findViewById(R.id.btn_toggle_day);
            tvNote = itemView.findViewById(R.id.tv_duration_note);

            AppleMotion.attachPressScale(btnNight);
            AppleMotion.attachPressScale(btnDay);
        }

        void bind(@NonNull String period, @Nullable View hostRoot, @NonNull OnPricingListener listener) {
            if (!insetApplied && headerTextGroup != null) {
                insetApplied = true;
                AppleMotion.applyFloatingTopHeaderInset(headerTextGroup, hostRoot);
            }

            Context ctx = itemView.getContext();
            boolean isNight = HotelRepository.STAY_NIGHT.equals(period);

            btnNight.setBackgroundResource(isNight ? R.drawable.bg_pill_navy : 0);
            btnNight.setTextColor(ContextCompat.getColor(ctx, isNight ? R.color.white : R.color.slate_700));

            btnDay.setBackgroundResource(isNight ? 0 : R.drawable.bg_pill_gold);
            btnDay.setTextColor(ContextCompat.getColor(ctx, isNight ? R.color.slate_700 : R.color.resort_blue_950));

            tvNote.setText(isNight ? R.string.pricing_note_night : R.string.pricing_note_day);

            btnNight.setOnClickListener(v -> {
                AppleMotion.performTickHaptic(v);
                listener.onPeriodChanged(HotelRepository.STAY_NIGHT);
            });
            btnDay.setOnClickListener(v -> {
                AppleMotion.performTickHaptic(v);
                listener.onPeriodChanged(HotelRepository.STAY_DAY);
            });
        }
    }

    static class CardVH extends RecyclerView.ViewHolder {
        private final MaterialCardView card;
        private final ImageView image;
        private final TextView badge;
        private final TextView name;
        private final TextView price;
        private final TextView priceLabel;
        private final TextView desc;
        private final LinearLayout perksContainer;
        private final MaterialButton btnBook;

        CardVH(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.card_pricing);
            image = itemView.findViewById(R.id.iv_room_image);
            badge = itemView.findViewById(R.id.tv_luxury_badge);
            name = itemView.findViewById(R.id.tv_room_name);
            price = itemView.findViewById(R.id.tv_price);
            priceLabel = itemView.findViewById(R.id.tv_price_label);
            desc = itemView.findViewById(R.id.tv_room_desc);
            perksContainer = itemView.findViewById(R.id.perks_container);
            btnBook = itemView.findViewById(R.id.btn_book_now);

            AppleMotion.attachPressScale(btnBook);
        }

        void bind(
                @NonNull RoomModel room,
                @NonNull String period,
                boolean isHighlighted,
                @NonNull OnPricingListener listener
        ) {
            Context ctx = itemView.getContext();
            boolean isNight = HotelRepository.STAY_NIGHT.equals(period);
            long amount = isNight ? room.getPriceNight() : room.getPriceDay();
            List<String> perks = isNight ? room.getPerksNight() : room.getPerksDay();

            boolean emphasize = isHighlighted || room.isLuxuryChoice();
            card.setStrokeWidth(dpToPx(ctx, emphasize ? 2 : 1));
            card.setStrokeColor(ContextCompat.getColor(ctx,
                    emphasize ? R.color.resort_gold_400 : R.color.glass_hairline));
            card.setCardElevation(dpToPx(ctx, emphasize ? 4 : 1));

            image.setImageResource(room.getImageRes());
            image.setContentDescription(room.getName());
            badge.setVisibility(room.isLuxuryChoice() ? View.VISIBLE : View.GONE);
            name.setText(room.getName());
            price.setText(HotelRepository.formatLKR(amount));
            priceLabel.setText(isNight ? "Per Night Stay" : "Per Full Day Stay");
            desc.setText(room.getDescription());

            perksContainer.removeAllViews();
            int circleSize = dpToPx(ctx, 16);
            int marginEnd = dpToPx(ctx, 8);
            int vPad = dpToPx(ctx, 3);

            for (String perk : perks) {
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, vPad, 0, vPad);

                TextView check = new TextView(ctx);
                check.setLayoutParams(new LinearLayout.LayoutParams(circleSize, circleSize));
                check.setBackgroundResource(R.drawable.bg_check_circle);
                check.setGravity(Gravity.CENTER);
                check.setText("✓");
                check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9);
                check.setTextColor(ContextCompat.getColor(ctx, R.color.resort_gold_500));
                check.setTypeface(null, android.graphics.Typeface.BOLD);

                TextView text = new TextView(ctx);
                LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                );
                textLp.setMarginStart(marginEnd);
                text.setLayoutParams(textLp);
                text.setText(perk);
                text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                text.setTextColor(ContextCompat.getColor(ctx, R.color.slate_700));

                row.addView(check);
                row.addView(text);
                perksContainer.addView(row);
            }

            int btnColor = ContextCompat.getColor(ctx,
                    room.isLuxuryChoice() ? R.color.resort_gold_400 : R.color.resort_blue_950);
            int btnTextColor = ContextCompat.getColor(ctx,
                    room.isLuxuryChoice() ? R.color.resort_blue_950 : R.color.white);
            btnBook.setBackgroundTintList(ColorStateList.valueOf(btnColor));
            btnBook.setTextColor(btnTextColor);
            btnBook.setOnClickListener(v -> listener.onBookNow(room.getId(), period));
        }

        private static int dpToPx(@NonNull Context ctx, int dp) {
            return Math.round(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()
            ));
        }
    }
}
