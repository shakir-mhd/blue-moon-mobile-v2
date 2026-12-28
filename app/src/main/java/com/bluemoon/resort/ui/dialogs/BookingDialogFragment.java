package com.bluemoon.resort.ui.dialogs;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.bluemoon.resort.R;
import com.bluemoon.resort.data.BookingRecord;
import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.data.RoomModel;
import com.bluemoon.resort.databinding.DialogBookingBinding;
import com.bluemoon.resort.ui.glass.AppleMotion;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * 3-step room reservation dialog with live pricing breakdown, date pickers,
 * input validation, and confirmation summary with booking reference.
 */
public class BookingDialogFragment extends DialogFragment {

    public static final String TAG = "BookingDialog";
    private static final String ARG_ROOM_ID = "room_id";
    private static final String ARG_STAY_TYPE = "stay_type";

    private static final String KEY_STEP = "step";
    private static final String KEY_ROOM_ID = "selected_room_id";
    private static final String KEY_STAY_TYPE = "selected_stay_type";
    private static final String KEY_CHECK_IN = "check_in";
    private static final String KEY_CHECK_OUT = "check_out";
    private static final String KEY_NIGHTS = "nights";
    private static final String KEY_REF = "booking_ref";
    private static final String KEY_GUEST_NAME = "guest_name";
    private static final String KEY_GUEST_EMAIL = "guest_email";
    private static final String KEY_GUEST_PHONE = "guest_phone";

    private DialogBookingBinding binding;

    private int step = 1;
    private String selectedRoomId = "single";
    private String selectedStayType = HotelRepository.STAY_NIGHT;
    private String checkInDate = "2026-11-15";
    private String checkOutDate = "2026-11-18";
    private int nightsCount = 3;
    private String confirmedRef = "";
    private String confirmedGuestName = "";
    private String confirmedEmail = "";
    private String confirmedPhone = "";

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @NonNull
    public static BookingDialogFragment newInstance(@NonNull String roomId, @NonNull String stayType) {
        BookingDialogFragment fragment = new BookingDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ROOM_ID, roomId);
        args.putString(ARG_STAY_TYPE, stayType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.Theme_HotelTheBlueMoon_Dialog);

        if (savedInstanceState != null) {
            step = savedInstanceState.getInt(KEY_STEP, 1);
            selectedRoomId = savedInstanceState.getString(KEY_ROOM_ID, "single");
            selectedStayType = savedInstanceState.getString(KEY_STAY_TYPE, HotelRepository.STAY_NIGHT);
            checkInDate = savedInstanceState.getString(KEY_CHECK_IN, "2026-11-15");
            checkOutDate = savedInstanceState.getString(KEY_CHECK_OUT, "2026-11-18");
            nightsCount = savedInstanceState.getInt(KEY_NIGHTS, 3);
            confirmedRef = savedInstanceState.getString(KEY_REF, "");
            confirmedGuestName = savedInstanceState.getString(KEY_GUEST_NAME, "");
            confirmedEmail = savedInstanceState.getString(KEY_GUEST_EMAIL, "");
            confirmedPhone = savedInstanceState.getString(KEY_GUEST_PHONE, "");
        } else if (getArguments() != null) {
            selectedRoomId = getArguments().getString(ARG_ROOM_ID, "single");
            selectedStayType = getArguments().getString(ARG_STAY_TYPE, HotelRepository.STAY_NIGHT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogBookingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnClose.setOnClickListener(v -> dismiss());
        binding.btnDone.setOnClickListener(v -> dismiss());

        setupRoomDropdown();
        setupStayToggle();
        setupDatePickers();
        setupNightsStepper();
        setupNavigationButtons();

        binding.etCheckIn.setText(checkInDate);
        binding.etCheckOut.setText(checkOutDate);

        updateStayToggleUI();
        updatePricingSummary();
        renderStep();
    }

    private void setupRoomDropdown() {
        List<RoomModel> rooms = HotelRepository.getRooms();
        List<String> labels = new ArrayList<>();
        for (RoomModel room : rooms) {
            labels.add(room.getName() + " (" + HotelRepository.formatLKR(room.getPriceNight()) + "/night)");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                labels
        );
        binding.actvRoomType.setAdapter(adapter);
        updateRoomDropdownLabel();

        binding.actvRoomType.setOnItemClickListener((parent, view, position, id) -> {
            selectedRoomId = rooms.get(position).getId();
            updateRoomDropdownLabel();
            updatePricingSummary();
        });
    }

    private void updateRoomDropdownLabel() {
        RoomModel room = HotelRepository.getRoom(selectedRoomId);
        boolean isNight = HotelRepository.STAY_NIGHT.equals(selectedStayType);
        long rate = isNight ? room.getPriceNight() : room.getPriceDay();
        String label = room.getName() + " (" + HotelRepository.formatLKR(rate) + "/"
                + (isNight ? "night" : "day") + ")";
        binding.actvRoomType.setText(label, false);
    }

    private void setupStayToggle() {
        binding.btnStayNight.setOnClickListener(v -> {
            selectedStayType = HotelRepository.STAY_NIGHT;
            updateStayToggleUI();
            updateRoomDropdownLabel();
            updatePricingSummary();
        });
        binding.btnStayDay.setOnClickListener(v -> {
            selectedStayType = HotelRepository.STAY_DAY;
            updateStayToggleUI();
            updateRoomDropdownLabel();
            updatePricingSummary();
        });
    }

    private void updateStayToggleUI() {
        boolean isNight = HotelRepository.STAY_NIGHT.equals(selectedStayType);
        binding.btnStayNight.setBackgroundResource(isNight ? R.drawable.bg_segment_navy : 0);
        binding.btnStayNight.setTextColor(ContextCompat.getColor(requireContext(),
                isNight ? R.color.white : R.color.slate_700));

        binding.btnStayDay.setBackgroundResource(isNight ? 0 : R.drawable.bg_segment_gold);
        binding.btnStayDay.setTextColor(ContextCompat.getColor(requireContext(),
                isNight ? R.color.slate_700 : R.color.white));

        binding.tvStayNote.setText(isNight
                ? "Standard Stay: Check-in from 2:00 PM, Check-out by 11:00 AM."
                : "Ultimate Stay: Dynamic 24-hour cycle from your check-in time.");
    }

    private void setupDatePickers() {
        binding.etCheckIn.setOnClickListener(v -> showDatePicker(true));
        binding.etCheckOut.setOnClickListener(v -> showDatePicker(false));
    }

    private void showDatePicker(boolean isCheckIn) {
        Calendar cal = Calendar.getInstance();
        String currentStr = isCheckIn ? checkInDate : checkOutDate;
        try {
            Date parsed = dateFormat.parse(currentStr);
            if (parsed != null) {
                cal.setTime(parsed);
            }
        } catch (ParseException ignored) {
            // Fall back to today
        }

        DatePickerDialog picker = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, dayOfMonth, 0, 0, 0);
                    chosen.set(Calendar.MILLISECOND, 0);
                    String formatted = dateFormat.format(chosen.getTime());
                    if (isCheckIn) {
                        checkInDate = formatted;
                        binding.etCheckIn.setText(checkInDate);
                    } else {
                        checkOutDate = formatted;
                        binding.etCheckOut.setText(checkOutDate);
                    }
                    recalculateNightsFromDates();
                    updatePricingSummary();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        picker.show();
    }

    private void recalculateNightsFromDates() {
        try {
            Date inDate = dateFormat.parse(checkInDate);
            Date outDate = dateFormat.parse(checkOutDate);
            if (inDate != null && outDate != null && outDate.after(inDate)) {
                long diffMs = outDate.getTime() - inDate.getTime();
                long days = TimeUnit.MILLISECONDS.toDays(diffMs);
                nightsCount = (int) Math.max(1, Math.min(days, 30));
            }
        } catch (ParseException ignored) {
            // Keep existing nightsCount
        }
    }

    private void setupNightsStepper() {
        binding.btnNightsMinus.setOnClickListener(v -> {
            if (nightsCount > 1) {
                nightsCount--;
                updatePricingSummary();
            }
        });
        binding.btnNightsPlus.setOnClickListener(v -> {
            if (nightsCount < 30) {
                nightsCount++;
                updatePricingSummary();
            }
        });
    }

    private void updatePricingSummary() {
        RoomModel room = HotelRepository.getRoom(selectedRoomId);
        boolean isNight = HotelRepository.STAY_NIGHT.equals(selectedStayType);
        long rate = isNight ? room.getPriceNight() : room.getPriceDay();
        long subtotal = HotelRepository.calculateSubtotal(room, selectedStayType, nightsCount);
        long tax = HotelRepository.calculateTax(subtotal);
        long total = subtotal + tax;

        binding.tvNightsCount.setText(String.valueOf(nightsCount));
        binding.tvSummaryDuration.setText(nightsCount + (isNight ? " Nights" : " Full Days"));
        binding.tvSummarySubtotalLabel.setText("Subtotal (" + HotelRepository.formatLKR(rate) + " x " + nightsCount + "):");
        binding.tvSummarySubtotal.setText(HotelRepository.formatLKR(subtotal));
        binding.tvSummaryTax.setText(HotelRepository.formatLKR(tax));
        binding.tvSummaryTotal.setText(HotelRepository.formatLKR(total));
    }

    private void setupNavigationButtons() {
        binding.btnNextStep.setOnClickListener(v -> {
            step = 2;
            renderStep();
        });
        binding.btnBackStep.setOnClickListener(v -> {
            step = 1;
            renderStep();
        });
        binding.btnConfirm.setOnClickListener(v -> validateAndConfirm());
    }

    private void validateAndConfirm() {
        String firstName = getTrimmedText(binding.etFirstName.getText());
        String lastName = getTrimmedText(binding.etLastName.getText());
        String email = getTrimmedText(binding.etGuestEmail.getText());
        String phone = getTrimmedText(binding.etGuestPhone.getText());
        String specialRequests = getTrimmedText(binding.etSpecialRequests.getText());

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            showValidationError("Please fill in all required fields (*).");
            return;
        }
        if (!HotelRepository.isValidEmail(email)) {
            showValidationError("Please enter a valid email address.");
            return;
        }
        if (!HotelRepository.isValidPhone(phone)) {
            showValidationError("Please enter a valid phone / WhatsApp number.");
            return;
        }

        binding.tvValidationError.setVisibility(View.GONE);
        RoomModel room = HotelRepository.getRoom(selectedRoomId);
        long subtotal = HotelRepository.calculateSubtotal(room, selectedStayType, nightsCount);
        long tax = HotelRepository.calculateTax(subtotal);
        long total = subtotal + tax;

        BookingRecord record = new BookingRecord(
                HotelRepository.generateBookingReference(),
                selectedRoomId,
                room.getName(),
                selectedStayType,
                checkInDate,
                checkOutDate,
                2,
                0,
                firstName,
                lastName,
                email,
                phone,
                specialRequests,
                nightsCount,
                subtotal,
                tax,
                total
        );

        confirmedRef = record.getReference();
        confirmedGuestName = record.getFirstName() + " " + record.getLastName();
        confirmedEmail = record.getEmail();
        confirmedPhone = record.getPhone();
        step = 3;
        renderStep();
    }

    private void showValidationError(@NonNull String message) {
        binding.tvValidationError.setText(message);
        binding.tvValidationError.setVisibility(View.VISIBLE);
    }

    private void renderStep() {
        binding.layoutStep1.setVisibility(step == 1 ? View.VISIBLE : View.GONE);
        binding.layoutStep2.setVisibility(step == 2 ? View.VISIBLE : View.GONE);
        binding.layoutStep3.setVisibility(step == 3 ? View.VISIBLE : View.GONE);

        if (step == 1) {
            binding.tvStepSubtitle.setText("Step 1 of 3: Dates & Accommodations");
        } else if (step == 2) {
            binding.tvStepSubtitle.setText("Step 2 of 3: Guest Information");
        } else {
            binding.tvStepSubtitle.setText("Step 3 of 3: Reservation Confirmed");
            RoomModel room = HotelRepository.getRoom(selectedRoomId);
            boolean isNight = HotelRepository.STAY_NIGHT.equals(selectedStayType);
            long subtotal = HotelRepository.calculateSubtotal(room, selectedStayType, nightsCount);
            long total = subtotal + HotelRepository.calculateTax(subtotal);

            binding.tvBookingRef.setText(confirmedRef.isEmpty() ? "BMN-2026" : confirmedRef);
            binding.tvConfirmGuest.setText("Guest: " + confirmedGuestName);
            binding.tvConfirmRoom.setText("Room: " + room.getName() + " ("
                    + (isNight ? "One Night Plan" : "24H Full Day Flex Plan") + ")");
            binding.tvConfirmDates.setText("Dates: " + checkInDate + " to " + checkOutDate
                    + " (" + nightsCount + (isNight ? " Nights)" : " Full Days)"));
            binding.tvConfirmTotal.setText("Total Amount: " + HotelRepository.formatLKR(total));
            binding.tvConfirmNote.setText("We have recorded your reservation. Our reception team will reach out via email ("
                    + confirmedEmail + ") or phone (" + confirmedPhone + ") shortly.");
        }
    }

    @NonNull
    private static String getTrimmedText(@Nullable CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            Window window = dialog.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            AppleMotion.applyDialogBackdropBlur(window, 0.42f);
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.94f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_STEP, step);
        outState.putString(KEY_ROOM_ID, selectedRoomId);
        outState.putString(KEY_STAY_TYPE, selectedStayType);
        outState.putString(KEY_CHECK_IN, checkInDate);
        outState.putString(KEY_CHECK_OUT, checkOutDate);
        outState.putInt(KEY_NIGHTS, nightsCount);
        outState.putString(KEY_REF, confirmedRef);
        outState.putString(KEY_GUEST_NAME, confirmedGuestName);
        outState.putString(KEY_GUEST_EMAIL, confirmedEmail);
        outState.putString(KEY_GUEST_PHONE, confirmedPhone);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
