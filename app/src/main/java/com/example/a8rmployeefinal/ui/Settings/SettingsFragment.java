package com.example.a8rmployeefinal.ui.Settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.a8rmployeefinal.Authentication.LoginActivity;
import com.example.a8rmployeefinal.R;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Get the NavController for navigation
        final NavController navController = Navigation.findNavController(view);

        // Find buttons by their IDs
        Button buttonOverview = view.findViewById(R.id.button_overview);
        Button buttonLogs = view.findViewById(R.id.button_logs);
        Button buttonArchive = view.findViewById(R.id.button_archive);
        Button buttonLogout = view.findViewById(R.id.button_logout_settings);

        // Set click listeners to navigate to the correct fragments
        buttonOverview.setOnClickListener(v -> navController.navigate(R.id.action_settingsFragment_to_overviewFragment));
        buttonLogs.setOnClickListener(v -> navController.navigate(R.id.action_settingsFragment_to_modificationsFragment));
        buttonArchive.setOnClickListener(v -> navController.navigate(R.id.action_settingsFragment_to_archiveFragment));

        // Set the logout functionality
        buttonLogout.setOnClickListener(v -> {
            // Clear the saved login state from SharedPreferences
            SharedPreferences sharedPreferences = getActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("isLoggedIn", false);
            editor.apply();

            // Navigate back to the Login screen and clear the app's history
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            getActivity().finish();
        });
    }
}