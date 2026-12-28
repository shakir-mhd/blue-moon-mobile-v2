package com.bluemoon.resort.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bluemoon.resort.R;

import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * In-memory repository supplying resort rooms, amenities, gallery, reviews,
 * pricing calculations, and input validation helpers.
 */
public final class HotelRepository {

    public static final String STAY_NIGHT = "night";
    public static final String STAY_DAY = "day";
    public static final double TAX_RATE = 0.18;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[+]?[0-9\\s\\-()]{7,20}$");

    private static final List<RoomModel> ROOMS = Collections.unmodifiableList(Arrays.asList(
            new RoomModel(
                    "single",
                    "Single Room",
                    "Our single rooms are complemented with modern and luxurious amenities for a wonderful stay.",
                    1,
                    28,
                    "1 Single Bed",
                    10000L,
                    20000L,
                    Arrays.asList(
                            "Standard Check-in & Check-out",
                            "Complimentary High-speed WiFi",
                            "Access to Beach & Infinity Pool",
                            "Welcome Drink upon Arrival"
                    ),
                    Arrays.asList(
                            "24-Hour Flexible Check-in/out",
                            "Complimentary Gourmet Breakfast",
                            "Access to Beach & Infinity Pool",
                            "Mini Bar Refilled Daily",
                            "10% Spa Treatment Discount"
                    ),
                    R.drawable.room_single,
                    false
            ),
            new RoomModel(
                    "double",
                    "Double Room",
                    "We offer double rooms designed with a vibrant touch to enhance your spirits for a happening holiday.",
                    2,
                    38,
                    "1 King Bed",
                    20000L,
                    40000L,
                    Arrays.asList(
                            "Standard Check-in & Check-out",
                            "Complimentary High-speed WiFi",
                            "Access to Gym & Sea-view Deck",
                            "Premium Tea & Coffee Setup"
                    ),
                    Arrays.asList(
                            "24-Hour Flexible Check-in/out",
                            "Complimentary Breakfast & Dinner",
                            "Access to Gym & Sea-view Deck",
                            "Mini Bar Refilled Daily",
                            "20% Spa & Massage Discount",
                            "Priority Restaurant Booking"
                    ),
                    R.drawable.room_double,
                    false
            ),
            new RoomModel(
                    "suite",
                    "Suite Room",
                    "This is the second-highest ranked room in our hotel that offers luxury with the most advanced amenities.",
                    2,
                    54,
                    "1 Super King Bed",
                    50000L,
                    80000L,
                    Arrays.asList(
                            "Panoramic Ocean-view Balcony",
                            "Private Jacuzzi Bath",
                            "24/7 Butler Service on Call",
                            "Airport Pickup Service Included",
                            "Access to VIP Executive Lounge"
                    ),
                    Arrays.asList(
                            "24-Hour Flexible Check-in/out",
                            "All-inclusive Buffet (All Meals)",
                            "Private Jacuzzi & Premium Spa Bath",
                            "24/7 Dedicated Personal Butler",
                            "Complimentary Luxury Airport Transfers",
                            "Free Entry to Private Beach Club",
                            "Champagne Bottle on Check-in"
                    ),
                    R.drawable.room_suite,
                    true
            ),
            new RoomModel(
                    "family",
                    "Family Room",
                    "Our signature expansive residency, allowing families to live like royalty.",
                    4,
                    72,
                    "2 Queen Beds",
                    100000L,
                    150000L,
                    Arrays.asList(
                            "Interconnecting Rooms & Living Area",
                            "Full Kitchenette & Dining Table",
                            "Kids Play Area & Club Access",
                            "Direct Beach Walkout Access"
                    ),
                    Arrays.asList(
                            "24-Hour Flexible Check-in/out",
                            "All-Inclusive Family Buffet Plan",
                            "Dedicated Private Resort Concierge",
                            "Private Beach Cabana Booking",
                            "Round-trip Luxury Van Transfers",
                            "Complimentary Laundry Service",
                            "Private Beachside BBQ Setup"
                    ),
                    R.drawable.room_family,
                    false
            )
    ));

    private static final List<AmenityModel> AMENITIES = Collections.unmodifiableList(Arrays.asList(
            new AmenityModel(
                    1,
                    "An Infinite-edge Pool",
                    "Experience the joy of swimming in our infinity-edge pool that gives you a picturesque ocean view.",
                    "Our signature infinite-edge pool seamlessly blends with the ocean horizon, offering an unparalleled swimming experience. Relax on premium sun loungers, enjoy signature cocktails from the swim-up bar, or watch the sunset over the coast.",
                    R.drawable.amenity_pool,
                    "6:00 AM - 10:00 PM",
                    Arrays.asList(
                            "Complimentary poolside towels & refreshments",
                            "Swim-up bar with signature cocktails & mocktails",
                            "Submerged in-water loungers & sunset viewing deck",
                            "Lifeguard on duty during all operational hours"
                    )
            ),
            new AmenityModel(
                    2,
                    "An Iconic Spa",
                    "Set forth on an exquisite wellness journey to refresh, re-energize and rejuvenate at our iconic spa.",
                    "Escape to our world-class spa sanctuary, designed to restore balance to your body and mind. We offer bespoke therapies, custom facials, and traditional Ayurvedic massages performed by certified wellness experts.",
                    R.drawable.amenity_spa,
                    "9:00 AM - 8:00 PM",
                    Arrays.asList(
                            "Private steam and cedarwood sauna rooms",
                            "Complimentary herbal teas & aromatherapy on arrival",
                            "Certified Ayurvedic & international wellness therapists",
                            "Couples treatment suites with private plunge pool"
                    )
            ),
            new AmenityModel(
                    3,
                    "Luxurious Rooms",
                    "Our rooms are more than just a place to stay. The relaxing ambience will keep you happy all through.",
                    "Every room and suite at Blue Moon is crafted with elegant design, modern automated features, and premium linens to ensure a restful stay. Enjoy panoramic views and 24/7 personal service.",
                    R.drawable.amenity_rooms,
                    "24 Hours Accessible",
                    Arrays.asList(
                            "Private balcony with unobstructed sea or garden views",
                            "Smart ambient lighting and climate control",
                            "24/7 personalized room service & gourmet mini bar",
                            "Plush Egyptian cotton linens and pillow menu"
                    )
            ),
            new AmenityModel(
                    4,
                    "Private Sandy Beach",
                    "Direct access to Unawatuna's golden sand and calm ocean waves.",
                    "Step directly from resort lawns onto the soft sands of Unawatuna Bay. Enjoy private shaded cabanas, beachside beverage service, and complimentary water sports gear.",
                    R.drawable.amenity_beach,
                    "Sunrise to Sunset",
                    Arrays.asList(
                            "Private reserved beach loungers and shaded cabanas",
                            "Snorkeling gear & paddleboards complimentary",
                            "Beachside cocktail & fresh coconut service"
                    )
            ),
            new AmenityModel(
                    5,
                    "High-speed WiFi Everywhere",
                    "Stay connected with uninterrupted high-speed internet across the entire resort.",
                    "Whether lounging poolside or relaxing on your balcony, enjoy seamless 500+ Mbps connectivity for remote work, streaming, or video calls.",
                    R.drawable.amenity_wifi,
                    "24/7 Available",
                    Arrays.asList(
                            "Dedicated gigabit fiber backbone throughout resort",
                            "Seamless roaming across all indoor and outdoor areas",
                            "Executive workspace desks with universal sockets"
                    )
            ),
            new AmenityModel(
                    6,
                    "Gourmet Ocean Dining",
                    "Authentic Sri Lankan delicacies and international fine dining by award-winning chefs.",
                    "Indulge in fresh seafood catches of the day, authentic Ceylon spices, wood-fired artisan pizzas, and curated cellar wines right beside the waves.",
                    R.drawable.amenity_food,
                    "6:30 AM - 11:30 PM",
                    Arrays.asList(
                            "Fresh daily seafood display and live teppanyaki counter",
                            "Romantic candlelight beach dining setups on request",
                            "Comprehensive vegetarian, vegan and gluten-free menus"
                    )
            ),
            new AmenityModel(
                    7,
                    "24/7 Resort Concierge",
                    "Personalized excursion bookings, transport arrangements, and round-the-clock service.",
                    "Our experienced local guides and dedicated concierge team ensure your holiday is effortlessly smooth, from airport pickup to whale watching tours in Mirissa.",
                    R.drawable.amenity_concierge,
                    "24 Hours Daily",
                    Arrays.asList(
                            "Private luxury vehicle and airport transfers",
                            "Custom Galle Fort heritage and wildlife safari tours",
                            "24-hour luggage assistance and currency exchange"
                    )
            ),
            new AmenityModel(
                    8,
                    "Banquet & Conference Hall",
                    "State-of-the-art facilities for destination weddings, corporate summits, and private galas.",
                    "Host grand celebrations or high-profile corporate retreats in our ocean-facing air-conditioned banquet hall equipped with ultra-HD projection and professional sound systems.",
                    R.drawable.amenity_conference,
                    "By Reservation",
                    Arrays.asList(
                            "Capacity for up to 350 guests with multiple stage setups",
                            "Ultra-HD laser projection and synchronized audio",
                            "Dedicated culinary team and banquet coordination"
                    )
            )
    ));

    private static final List<GalleryItem> GALLERY = Collections.unmodifiableList(Arrays.asList(
            new GalleryItem(1, "Ocean View Loungers & Sun Deck", R.drawable.gallery_1),
            new GalleryItem(2, "Seaside Dining & Romantic Evenings", R.drawable.gallery_2),
            new GalleryItem(3, "Cliffside Terrace & Panoramic Bay", R.drawable.hero_bg),
            new GalleryItem(4, "Master Ocean Suite Interior", R.drawable.room_single),
            new GalleryItem(5, "Shade Sail Beach Deck", R.drawable.gallery_3),
            new GalleryItem(6, "Ayurvedic Spa & Serenity Courtyard", R.drawable.about_spa)
    ));

    private static final List<ReviewModel> REVIEWS = Collections.unmodifiableList(Arrays.asList(
            new ReviewModel(
                    1,
                    "EMILY HUNT",
                    "Leisure Traveler",
                    "An unforgettable holiday in Unawatuna! The ocean view from our suite was mesmerizing and the staff catered to every single request with the warmest hospitality.",
                    R.drawable.avatar_1,
                    5
            ),
            new ReviewModel(
                    2,
                    "MORGAN JONATHAN",
                    "Luxury Enthusiast",
                    "The infinity pool at sunset is unmatched. From authentic local seafood to the soothing spa therapies, Hotel The Blue Moon truly defines coastal luxury.",
                    R.drawable.avatar_2,
                    5
            ),
            new ReviewModel(
                    3,
                    "DAVID & SOPHIA",
                    "Honeymooners",
                    "We booked the Suite Room for our honeymoon and were blown away. The private jacuzzi and candlelit beach dinner were beyond magical!",
                    R.drawable.avatar_3,
                    5
            ),
            new ReviewModel(
                    4,
                    "MICHAEL T.",
                    "Family Vacation",
                    "Traveling with two kids can be stressful, but the Family Room was huge, connected, and right by the beach. The staff made everyone feel like royalty.",
                    R.drawable.avatar_4,
                    5
            )
    ));

    private HotelRepository() {
        // Utility repository class
    }

    @NonNull
    public static List<RoomModel> getRooms() {
        return ROOMS;
    }

    @NonNull
    public static List<AmenityModel> getAmenities() {
        return AMENITIES;
    }

    @NonNull
    public static List<GalleryItem> getGallery() {
        return GALLERY;
    }

    @NonNull
    public static List<ReviewModel> getReviews() {
        return REVIEWS;
    }

    @NonNull
    public static String formatLKR(long amount) {
        DecimalFormat df = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US));
        String formatted = df.format(amount);
        return formatted.startsWith("-") ? "-LKR " + formatted.substring(1) : "LKR " + formatted;
    }

    @NonNull
    public static RoomModel getRoom(@Nullable String id) {
        if (id != null) {
            for (RoomModel room : ROOMS) {
                if (room.getId().equalsIgnoreCase(id)) {
                    return room;
                }
            }
        }
        return ROOMS.get(0);
    }

    @Nullable
    public static AmenityModel getAmenity(int id) {
        for (AmenityModel amenity : AMENITIES) {
            if (amenity.getId() == id) {
                return amenity;
            }
        }
        return null;
    }

    @NonNull
    public static String generateBookingReference() {
        int randomNum = 100000 + SECURE_RANDOM.nextInt(899999);
        return "BMN-" + randomNum + "-2026";
    }

    public static long calculateSubtotal(@NonNull RoomModel room, @NonNull String stayType, int nights) {
        int safeNights = Math.max(1, Math.min(nights, 30));
        long rate = STAY_DAY.equalsIgnoreCase(stayType) ? room.getPriceDay() : room.getPriceNight();
        return rate * safeNights;
    }

    public static long calculateTax(long subtotal) {
        return (long) (subtotal * TAX_RATE);
    }

    public static boolean isValidEmail(@Nullable String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(@Nullable String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }
}
