package com.bluemoon.resort.ui.screens;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bluemoon.resort.R;
import com.bluemoon.resort.data.HotelRepository;
import com.bluemoon.resort.databinding.FragmentContactBinding;
import com.bluemoon.resort.ui.glass.AppleMotion;

/**
 * Contact & enquiry screen with safe implicit intents for phone/email and validated form.
 */
public class ContactFragment extends Fragment {

    private static final String KEY_IS_SUBMITTED = "is_submitted";
    private static final String KEY_SUBMITTED_EMAIL = "submitted_email";
    private static final String RESORT_PHONE_URI = "tel:+94717224755";
    private static final String RESORT_EMAIL_URI = "mailto:shakirvta01@gmail.com";

    private FragmentContactBinding binding;
    private boolean isSubmitted = false;
    private String submittedEmail = "";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            isSubmitted = savedInstanceState.getBoolean(KEY_IS_SUBMITTED, false);
            submittedEmail = savedInstanceState.getString(KEY_SUBMITTED_EMAIL, "");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentContactBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View hostRoot = requireActivity().findViewById(R.id.root_layout);
        AppleMotion.applyFloatingScrollPadding(binding.contactScroll, hostRoot);
        AppleMotion.applyFloatingTopHeaderInset(binding.headerTextGroup, hostRoot);

        AppleMotion.attachPressScale(binding.cardCall);
        AppleMotion.attachPressScale(binding.cardEmail);
        AppleMotion.attachPressScale(binding.btnSubmitMessage);
        AppleMotion.attachPressScale(binding.btnSendAnother);

        binding.cardCall.setOnClickListener(v -> launchDialer());
        binding.cardEmail.setOnClickListener(v -> launchEmailClient());
        binding.btnSubmitMessage.setOnClickListener(v -> submitForm());
        binding.btnSendAnother.setOnClickListener(v -> resetForm());

        renderSubmissionState();
    }

    private void launchDialer() {
        Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse(RESORT_PHONE_URI));
        try {
            startActivity(dialIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.error_no_dialer, Toast.LENGTH_SHORT).show();
        }
    }

    private void launchEmailClient() {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse(RESORT_EMAIL_URI));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Reservation Enquiry - Hotel The Blue Moon");
        try {
            startActivity(emailIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.error_no_email, Toast.LENGTH_SHORT).show();
        }
    }

    private void submitForm() {
        String name = getTrimmedText(binding.etName.getText());
        String email = getTrimmedText(binding.etEmail.getText());
        String subject = getTrimmedText(binding.etSubject.getText());

        if (name.isEmpty() || email.isEmpty() || subject.isEmpty()) {
            showError("Please fill in all required fields (*).");
            return;
        }
        if (!HotelRepository.isValidEmail(email)) {
            showError("Please enter a valid email address.");
            return;
        }

        binding.tvContactError.setVisibility(View.GONE);
        submittedEmail = email;
        isSubmitted = true;
        renderSubmissionState();
    }

    private void resetForm() {
        isSubmitted = false;
        submittedEmail = "";
        binding.etName.setText("");
        binding.etEmail.setText("");
        binding.etSubject.setText("");
        binding.etMessage.setText("");
        binding.tvContactError.setVisibility(View.GONE);
        renderSubmissionState();
    }

    private void showError(@NonNull String message) {
        binding.tvContactError.setText(message);
        binding.tvContactError.setVisibility(View.VISIBLE);
    }

    private void renderSubmissionState() {
        if (isSubmitted) {
            binding.layoutContactForm.setVisibility(View.GONE);
            binding.layoutContactSuccess.setVisibility(View.VISIBLE);
            binding.tvSuccessDetail.setText(
                    "Thank you for contacting Hotel The Blue Moon. Our reception desk will review your enquiry and respond to "
                            + submittedEmail + " shortly."
            );
        } else {
            binding.layoutContactForm.setVisibility(View.VISIBLE);
            binding.layoutContactSuccess.setVisibility(View.GONE);
        }
    }

    @NonNull
    private static String getTrimmedText(@Nullable CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_IS_SUBMITTED, isSubmitted);
        outState.putString(KEY_SUBMITTED_EMAIL, submittedEmail);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
