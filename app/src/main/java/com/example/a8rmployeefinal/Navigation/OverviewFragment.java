package com.example.a8rmployeefinal.Navigation; // Use your actual package name

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton; // Import the ImageButton class

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.a8rmployeefinal.R; // Use your actual R file path

/**
 * This fragment displays the detailed overview, vision, mission, etc.
 * It includes a back arrow to return to the main menu.
 */
public class OverviewFragment extends Fragment {

    public OverviewFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment, which contains the arrow button
        return inflater.inflate(R.layout.fragment_overview, container, false); // Make sure this layout file name is correct
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- FUNCTIONALITY FOR THE ARROW BACK BUTTON ---

        // 1. Find the arrow ImageButton from the layout by its ID.
        //    Ensure your ImageButton in the XML has android:id="@+id/button_back"
        ImageButton backButton = view.findViewById(R.id.button_back);

        // 2. Set a click listener on the arrow button.
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 3. Get the NavController for the current view.
                NavController navController = Navigation.findNavController(v);

                // 4. Pop the back stack. This is the standard way to go "back"
                //    to the previous fragment (which is the SettingsFragment).
                navController.popBackStack();
            }
        });
    }
}