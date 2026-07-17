package com.example;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.google.android.material.materialswitch.MaterialSwitch;

public class SettingsFragment extends Fragment {

    private MaterialSwitch switchDarkMode, switchNotifications, switchSound, switchVibration;
    private View cardAbout;
    private View itemHelpCenter, itemSendFeedback, itemPrivacyPolicy, itemTermsConditions;
    private SettingsManager settingsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        settingsManager = new SettingsManager(requireContext());

        switchDarkMode = view.findViewById(R.id.switch_dark_mode);
        switchNotifications = view.findViewById(R.id.switch_notifications);
        switchSound = view.findViewById(R.id.switch_sound);
        switchVibration = view.findViewById(R.id.switch_vibration);
        cardAbout = view.findViewById(R.id.card_about);

        itemHelpCenter = view.findViewById(R.id.item_help_center);
        itemSendFeedback = view.findViewById(R.id.item_send_feedback);
        itemPrivacyPolicy = view.findViewById(R.id.item_privacy_policy);
        itemTermsConditions = view.findViewById(R.id.item_terms_conditions);

        loadSettings();

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settingsManager.setDarkMode(isChecked);
            AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> settingsManager.setNotificationsEnabled(isChecked));
        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> settingsManager.setSoundEnabled(isChecked));
        switchVibration.setOnCheckedChangeListener((buttonView, isChecked) -> settingsManager.setVibrationEnabled(isChecked));

        cardAbout.setOnClickListener(v -> startActivity(new Intent(requireContext(), AboutActivity.class)));

        itemHelpCenter.setOnClickListener(v -> startActivity(new Intent(requireContext(), HelpCenterActivity.class)));
        itemSendFeedback.setOnClickListener(v -> sendFeedback());
        itemPrivacyPolicy.setOnClickListener(v -> startActivity(new Intent(requireContext(), PrivacyPolicyActivity.class)));
        itemTermsConditions.setOnClickListener(v -> startActivity(new Intent(requireContext(), TermsActivity.class)));
    }

    private void loadSettings() {
        switchDarkMode.setChecked(settingsManager.isDarkMode());
        switchNotifications.setChecked(settingsManager.isNotificationsEnabled());
        switchSound.setChecked(settingsManager.isSoundEnabled());
        switchVibration.setChecked(settingsManager.isVibrationEnabled());
    }

    private void sendFeedback() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + getString(R.string.support_email)));
        intent.putExtra(Intent.EXTRA_SUBJECT, "FocusFlow Feedback");
        try {
            startActivity(Intent.createChooser(intent, "Send Feedback"));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "No email app found", Toast.LENGTH_SHORT).show();
        }
    }
}
