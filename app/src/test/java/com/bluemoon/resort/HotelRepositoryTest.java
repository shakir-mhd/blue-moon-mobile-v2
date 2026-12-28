package com.bluemoon.resort;

import com.bluemoon.resort.data.AmenityModel;
import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.data.RoomModel;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying HotelRepository data integrity, pricing math,
 * reference generation, and input validation.
 */
public class HotelRepositoryTest {

    @Test
    public void roomsListHasAllFourRooms() {
        List<RoomModel> rooms = HotelRepository.getRooms();
        assertEquals(4, rooms.size());
        assertEquals("single", rooms.get(0).getId());
        assertEquals("double", rooms.get(1).getId());
        assertEquals("suite", rooms.get(2).getId());
        assertTrue(rooms.get(2).isLuxuryChoice());
        assertEquals("family", rooms.get(3).getId());
    }

    @Test
    public void getRoomIsCaseInsensitiveWithFallback() {
        assertEquals("Suite Room", HotelRepository.getRoom("SUITE").getName());
        assertEquals("Single Room", HotelRepository.getRoom("unknown").getName());
        assertEquals("Single Room", HotelRepository.getRoom(null).getName());
    }

    @Test
    public void amenitiesListIsCompleteAndLookupWorks() {
        assertEquals(8, HotelRepository.getAmenities().size());
        AmenityModel pool = HotelRepository.getAmenity(1);
        assertNotNull(pool);
        assertEquals("An Infinite-edge Pool", pool.getTitle());
        assertNull(HotelRepository.getAmenity(999));
    }

    @Test
    public void galleryAndReviewsArePopulated() {
        assertEquals(6, HotelRepository.getGallery().size());
        assertEquals(4, HotelRepository.getReviews().size());
    }

    @Test
    public void pricingCalculationMatchesExpectedNightAndDayTotals() {
        RoomModel suite = HotelRepository.getRoom("suite");
        long nightSubtotal = HotelRepository.calculateSubtotal(suite, HotelRepository.STAY_NIGHT, 3);
        assertEquals(150000L, nightSubtotal);
        assertEquals(27000L, HotelRepository.calculateTax(nightSubtotal));

        long daySubtotal = HotelRepository.calculateSubtotal(suite, HotelRepository.STAY_DAY, 2);
        assertEquals(160000L, daySubtotal);
        assertEquals(28800L, HotelRepository.calculateTax(daySubtotal));
    }

    @Test
    public void pricingCalculationClampsOutOfRangeNights() {
        RoomModel single = HotelRepository.getRoom("single");
        assertEquals(10000L, HotelRepository.calculateSubtotal(single, HotelRepository.STAY_NIGHT, 0));
        assertEquals(10000L, HotelRepository.calculateSubtotal(single, HotelRepository.STAY_NIGHT, -5));
        assertEquals(300000L, HotelRepository.calculateSubtotal(single, HotelRepository.STAY_NIGHT, 99));
    }

    @Test
    public void formatLKRFormatsCurrencyCorrectly() {
        assertEquals("LKR 0", HotelRepository.formatLKR(0L));
        assertEquals("LKR 999", HotelRepository.formatLKR(999L));
        assertEquals("LKR 10,000", HotelRepository.formatLKR(10000L));
        assertEquals("LKR 100,000", HotelRepository.formatLKR(100000L));
        assertEquals("LKR 12,345,678", HotelRepository.formatLKR(12345678L));
        assertEquals("-LKR 100,000", HotelRepository.formatLKR(-100000L));
    }

    @Test
    public void bookingReferenceMatchesExpectedPattern() {
        String ref = HotelRepository.generateBookingReference();
        assertTrue("Expected BMN-XXXXXX-2026 format, got: " + ref,
                ref.matches("^BMN-\\d{6}-2026$"));
    }

    @Test
    public void emailValidationAcceptsValidAndRejectsInvalid() {
        assertTrue(HotelRepository.isValidEmail("guest@example.com"));
        assertTrue(HotelRepository.isValidEmail("  user.name+tag@domain.co.uk "));
        assertFalse(HotelRepository.isValidEmail(""));
        assertFalse(HotelRepository.isValidEmail(null));
        assertFalse(HotelRepository.isValidEmail("not-an-email"));
        assertFalse(HotelRepository.isValidEmail("missing@domain"));
    }

    @Test
    public void phoneValidationAcceptsValidAndRejectsInvalid() {
        assertTrue(HotelRepository.isValidPhone("+94 717 224 755"));
        assertTrue(HotelRepository.isValidPhone("0717224755"));
        assertFalse(HotelRepository.isValidPhone("abc"));
        assertFalse(HotelRepository.isValidPhone("123"));
        assertFalse(HotelRepository.isValidPhone(null));
    }
}
