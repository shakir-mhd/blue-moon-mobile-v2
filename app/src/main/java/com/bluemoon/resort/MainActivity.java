package com.bluemoon.resort;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.ui.ResortNavigator;
import com.bluemoon.resort.ui.dialogs.AmenityDetailDialogFragment;
import com.bluemoon.resort.ui.dialogs.BookingDialogFragment;
import com.bluemoon.resort.ui.dialogs.GalleryLightboxDialogFragment;
import com.bluemoon.resort.ui.glass.AppleMotion;
import com.bluemoon.resort.ui.glass.LiquidGlassContainer;
import com.bluemoon.resort.ui.glass.LiquidGlassNavBar;
import com.bluemoon.resort.ui.screens.AmenitiesFragment;
import com.bluemoon.resort.ui.screens.ContactFragment;
import com.bluemoon.resort.ui.screens.HomeFragment;
import com.bluemoon.resort.ui.screens.PricingFragment;
import com.bluemoon.resort.ui.screens.RoomsFragment;
import com.google.android.material.navigationrail.NavigationRailView;

/**
 * Host activity managing adaptive phone/tablet Liquid Glass navigation and shared dialogs.
 */
public class MainActivity extends AppCompatActivity implements ResortNavigator {

    private static final String KEY_SELECTED_TAB_ID = "selected_tab_id";
    private static final String KEY_PRICING_TARGET_ROOM = "pricing_target_room";

    private int selectedTabId = R.id.nav_home;
    @Nullable
    private String pricingTargetRoom = null;

    @Nullable
    private LiquidGlassNavBar glassBottomNav;
    @Nullable
    private NavigationRailView navigationRail;
    private boolean updatingNavSelection = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        if (savedInstanceState != null) {
            selectedTabId = savedInstanceState.getInt(KEY_SELECTED_TAB_ID, R.id.nav_home);
            pricingTargetRoom = savedInstanceState.getString(KEY_PRICING_TARGET_ROOM);
        }

        glassBottomNav = findViewById(R.id.glass_bottom_nav);
        navigationRail = findViewById(R.id.navigation_rail);

        attachGlassBackdrops();
        applySystemBarInsets();
        setupTopAndRailActions();
        setupNavigation();

        if (savedInstanceState == null) {
            showTabFragment(selectedTabId);
        } else {
            syncNavSelection(selectedTabId);
        }
    }

    private void attachGlassBackdrops() {
        View fragmentContainer = findViewById(R.id.fragment_container);
        View topBar = findViewById(R.id.top_bar_container);
        View railContainer = findViewById(R.id.nav_rail_container);

        if (topBar instanceof LiquidGlassContainer topGlass) {
            topGlass.setBackdropSource(fragmentContainer);
        }
        if (glassBottomNav != null) {
            glassBottomNav.setBackdropSource(fragmentContainer);
        }
        if (railContainer instanceof LiquidGlassContainer railGlass) {
            railGlass.setBackdropSource(fragmentContainer);
        }
    }

    private void applySystemBarInsets() {
        View topBar = findViewById(R.id.top_bar_container);
        View railContainer = findViewById(R.id.nav_rail_container);
        View fragmentContainer = findViewById(R.id.fragment_container);
        View rootLayout = findViewById(R.id.root_layout);
        float density = getResources().getDisplayMetrics().density;

        final LiquidGlassNavBar navBar = glassBottomNav;
        if (topBar != null && navBar != null) {
            int topH = Math.round(12 * density);
            int topTop = Math.round(8 * density);
            int navH = Math.round(14 * density);
            int navBottom = Math.round(12 * density);

            ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                updateMargins(topBar, bars.left + topH, bars.top + topTop, bars.right + topH, 0);
                updateMargins(navBar, bars.left + navH, 0, bars.right + navH, bars.bottom + navBottom);
                return insets;
            });
        } else if (railContainer != null && fragmentContainer != null) {
            int railPad = Math.round(12 * density);
            ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                updateMargins(railContainer, bars.left + railPad, bars.top + railPad, 0, bars.bottom + railPad);
                fragmentContainer.setPadding(0, bars.top, bars.right, 0);
                return insets;
            });
        }
    }

    private void updateMargins(@NonNull View view, int left, int top, int right, int bottom) {
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams lp) {
            if (lp.leftMargin != left || lp.topMargin != top || lp.rightMargin != right || lp.bottomMargin != bottom) {
                lp.setMargins(left, top, right, bottom);
                view.setLayoutParams(lp);
            }
        }
    }

    private void setupTopAndRailActions() {
        View topReserveBtn = findViewById(R.id.btn_reserve_top);
        if (topReserveBtn != null) {
            AppleMotion.attachPressScale(topReserveBtn);
            topReserveBtn.setOnClickListener(v -> openBookingDialog("single", HotelRepository.STAY_NIGHT));
        }
        View railBookBtn = findViewById(R.id.btn_book_rail);
        if (railBookBtn != null) {
            AppleMotion.attachPressScale(railBookBtn);
            railBookBtn.setOnClickListener(v -> openBookingDialog("single", HotelRepository.STAY_NIGHT));
        }
    }

    private void setupNavigation() {
        if (glassBottomNav != null) {
            glassBottomNav.setOnTabSelectedListener(id -> {
                if (updatingNavSelection || id == selectedTabId) {
                    return;
                }
                if (id != R.id.nav_pricing) {
                    pricingTargetRoom = null;
                }
                selectedTabId = id;
                showTabFragment(id);
            });
        }
        if (navigationRail != null) {
            navigationRail.setOnItemSelectedListener(item -> {
                if (updatingNavSelection) {
                    return true;
                }
                int id = item.getItemId();
                if (id == selectedTabId) {
                    return true;
                }
                if (id != R.id.nav_pricing) {
                    pricingTargetRoom = null;
                }
                selectedTabId = id;
                AppleMotion.performTickHaptic(navigationRail);
                showTabFragment(id);
                return true;
            });
        }
    }

    private void syncNavSelection(int tabId) {
        updatingNavSelection = true;
        if (glassBottomNav != null) {
            glassBottomNav.setSelectedTabId(tabId, true);
        }
        if (navigationRail != null) {
            navigationRail.setSelectedItemId(tabId);
        }
        updatingNavSelection = false;
    }

    private void showTabFragment(int tabId) {
        Fragment fragment;
        if (tabId == R.id.nav_rooms) {
            fragment = new RoomsFragment();
        } else if (tabId == R.id.nav_pricing) {
            fragment = PricingFragment.newInstance(pricingTargetRoom);
        } else if (tabId == R.id.nav_amenities) {
            fragment = new AmenitiesFragment();
        } else if (tabId == R.id.nav_contact) {
            fragment = new ContactFragment();
        } else {
            fragment = new HomeFragment();
        }

        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, fragment)
                .commit();

        refreshGlassBackdrops();
    }

    private void refreshGlassBackdrops() {
        View topBar = findViewById(R.id.top_bar_container);
        View railContainer = findViewById(R.id.nav_rail_container);
        if (topBar instanceof LiquidGlassContainer topGlass) {
            topGlass.refreshBackdropFor(450L);
        }
        if (glassBottomNav != null) {
            glassBottomNav.refreshBackdropFor(450L);
        }
        if (railContainer instanceof LiquidGlassContainer railGlass) {
            railGlass.refreshBackdropFor(450L);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB_ID, selectedTabId);
        outState.putString(KEY_PRICING_TARGET_ROOM, pricingTargetRoom);
    }

    @Override
    public void navigateToRooms() {
        pricingTargetRoom = null;
        selectedTabId = R.id.nav_rooms;
        syncNavSelection(selectedTabId);
        showTabFragment(selectedTabId);
    }

    @Override
    public void navigateToPricing(@Nullable String targetRoomId) {
        pricingTargetRoom = targetRoomId;
        selectedTabId = R.id.nav_pricing;
        syncNavSelection(selectedTabId);
        showTabFragment(selectedTabId);
    }

    @Override
    public void navigateToAmenities() {
        pricingTargetRoom = null;
        selectedTabId = R.id.nav_amenities;
        syncNavSelection(selectedTabId);
        showTabFragment(selectedTabId);
    }

    @Override
    public void openAmenityDetail(int amenityId) {
        if (getSupportFragmentManager().findFragmentByTag(AmenityDetailDialogFragment.TAG) != null) {
            return;
        }
        AmenityDetailDialogFragment.newInstance(amenityId)
                .show(getSupportFragmentManager(), AmenityDetailDialogFragment.TAG);
    }

    @Override
    public void openGalleryLightbox(int initialIndex) {
        if (getSupportFragmentManager().findFragmentByTag(GalleryLightboxDialogFragment.TAG) != null) {
            return;
        }
        GalleryLightboxDialogFragment.newInstance(initialIndex)
                .show(getSupportFragmentManager(), GalleryLightboxDialogFragment.TAG);
    }

    @Override
    public void openBookingDialog(@NonNull String roomId, @NonNull String stayType) {
        if (getSupportFragmentManager().findFragmentByTag(BookingDialogFragment.TAG) != null) {
            return;
        }
        BookingDialogFragment.newInstance(roomId, stayType)
                .show(getSupportFragmentManager(), BookingDialogFragment.TAG);
    }
}
