package com.example.a8rmployeefinal.ui.Employee;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.a8rmployeefinal.R;

public class AddEmployeeFragment extends Fragment {

    public AddEmployeeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_employee, container, false);
    }

    // --- NEW CODE ADDED HERE ---
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Find the "ADD" button from your layout
        Button addButton = view.findViewById(R.id.buttonAddEmployee);

        // Set a click listener on the button
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // In a real app, you would first get all the text from the EditTexts
                // and save the new employee to your database here.

                // After saving, show the success dialog
                showSuccessDialog(v);
            }
        });
    }

    private void showSuccessDialog(View view) {
        // Create the AlertDialog Builder
        new AlertDialog.Builder(requireContext())
                .setTitle("Success")
                .setMessage("Employee Successfully Added")
                .setCancelable(false) // Prevents dismissing the dialog by tapping outside
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // When the "OK" button is clicked, navigate back to the employee list
                        // popBackStack() is the correct way to go "back" to the previous screen.
                        Navigation.findNavController(view).popBackStack();
                    }
                })
                .show(); // Display the dialog
    }
}