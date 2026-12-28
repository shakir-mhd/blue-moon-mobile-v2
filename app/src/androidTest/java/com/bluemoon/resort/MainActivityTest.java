package com.bluemoon.resort;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

/**
 * Instrumented Espresso tests verifying navigation tabs and booking dialog launch.
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void homeScreenDisplaysHeroAndCta() {
        onView(withText("BOOK YOUR STAY NOW")).check(matches(isDisplayed()));
    }

    @Test
    public void switchingBottomNavTabsDisplaysExpectedHeaders() {
        onView(withId(R.id.nav_rooms)).perform(click());
        onView(withText("Rooms & Accommodation")).check(matches(isDisplayed()));

        onView(withId(R.id.nav_pricing)).perform(click());
        onView(withText("Room Tariffs & Stay Options")).check(matches(isDisplayed()));

        onView(withId(R.id.nav_amenities)).perform(click());
        onView(withText("Amenities & Wellness")).check(matches(isDisplayed()));

        onView(withId(R.id.nav_contact)).perform(click());
        onView(withText("Contact Us")).check(matches(isDisplayed()));
    }

    @Test
    public void tappingReserveOpensBookingDialog() {
        onView(withId(R.id.btn_hero_book)).perform(click());
        onView(withText("Select Room Type")).check(matches(isDisplayed()));
        onView(withId(R.id.btn_close)).perform(click());
    }
}
