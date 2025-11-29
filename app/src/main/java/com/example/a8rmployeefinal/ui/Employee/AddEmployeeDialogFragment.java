package com.example.a8rmployeefinal.ui.Employee;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.a8rmployeefinal.api.ApiResponse;
import com.example.a8rmployeefinal.api.RetrofitClient;
import com.example.a8rmployeefinal.databinding.FragmentAddEmployeeDialogBinding;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEmployeeDialogFragment extends DialogFragment {

    private static final String TAG = "AddEmployeeDialog";
    private FragmentAddEmployeeDialogBinding binding;
    private Calendar birthDateCalendar = Calendar.getInstance();
    private Calendar dateHiredCalendar = Calendar.getInstance();

    public AddEmployeeDialogFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEmployeeDialogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.buttonClose.setOnClickListener(v -> dismiss());
        binding.editTextBirthDate.setOnClickListener(v -> showDatePickerDialog(birthDateCalendar, binding.editTextBirthDate));
        binding.editTextDateHired.setOnClickListener(v -> showDatePickerDialog(dateHiredCalendar, binding.editTextDateHired));
        binding.buttonAddEmployee.setOnClickListener(v -> addEmployeeToServer());
    }

    private void addEmployeeToServer() {
        // Get all field values
        String firstName = binding.editTextFirstName.getText().toString().trim();
        String lastName = binding.editTextLastName.getText().toString().trim();
        String employeeId = binding.editTextEmployeeId.getText().toString().trim();
        String address = binding.editTextAddress.getText().toString().trim();
        String email = binding.editTextEmail.getText().toString().trim();
        String contactNo = binding.editTextContactNo.getText().toString().trim();
        String birthDate = binding.editTextBirthDate.getText().toString().trim();
        String status = binding.spinnerStatus.getSelectedItem().toString();
        String position = binding.spinnerPosition.getSelectedItem().toString();
        String dateHired = binding.editTextDateHired.getText().toString().trim();
        String dailyRate = binding.editTextDailyRate.getText().toString().trim();
        String assignedProject = binding.editTextAssignedProject.getText().toString().trim();
        String sssNo = binding.editTextSssNo.getText().toString().trim();
        String pagibigNo = binding.editTextPagibigNo.getText().toString().trim();
        String philhealthNo = binding.editTextPhilhealthNo.getText().toString().trim();
        String emergencyName = binding.editTextEmergencyName.getText().toString().trim();
        String emergencyContact = binding.editTextEmergencyContact.getText().toString().trim();
        String emergencyAddress = binding.editTextEmergencyAddress.getText().toString().trim();

        // Enhanced validation
        if (TextUtils.isEmpty(firstName)) {
            showToast("First Name is required");
            binding.editTextFirstName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(lastName)) {
            showToast("Last Name is required");
            binding.editTextLastName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(employeeId)) {
            showToast("Employee ID is required");
            binding.editTextEmployeeId.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            showToast("Email is required");
            binding.editTextEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email address");
            binding.editTextEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(birthDate)) {
            showToast("Birth Date is required");
            binding.editTextBirthDate.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(dateHired)) {
            showToast("Date Hired is required");
            binding.editTextDateHired.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(dailyRate)) {
            showToast("Daily Rate is required");
            binding.editTextDailyRate.requestFocus();
            return;
        }

        // Validate daily rate is numeric
        try {
            double rate = Double.parseDouble(dailyRate);
            if (rate <= 0) {
                showToast("Daily rate must be greater than zero");
                binding.editTextDailyRate.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            showToast("Daily rate must be a valid number");
            binding.editTextDailyRate.requestFocus();
            return;
        }

        // Validate contact number if provided
        if (!TextUtils.isEmpty(contactNo) && contactNo.length() < 10) {
            showToast("Contact number must be at least 10 digits");
            binding.editTextContactNo.requestFocus();
            return;
        }

        // Log the data being sent (for debugging)
        Log.d(TAG, "Adding employee with ID: " + employeeId);
        Log.d(TAG, "Name: " + firstName + " " + lastName);
        Log.d(TAG, "Email: " + email);
        Log.d(TAG, "Birth Date: " + birthDate);
        Log.d(TAG, "Date Hired: " + dateHired);
        Log.d(TAG, "Daily Rate: " + dailyRate);

        // Disable the button to prevent multiple submissions
        binding.buttonAddEmployee.setEnabled(false);
        binding.buttonAddEmployee.setText("Adding...");

        // Make API call (using employeeId as the manual ID)
        Call<ApiResponse> call = RetrofitClient.getApiService().addEmployee(
                employeeId, firstName, lastName, address, email, birthDate, contactNo, status, position,
                dateHired, dailyRate, assignedProject, sssNo, pagibigNo, philhealthNo,
                emergencyName, emergencyContact, emergencyAddress
        );

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                // Re-enable the button
                binding.buttonAddEmployee.setEnabled(true);
                binding.buttonAddEmployee.setText("Add Employee");

                Log.d(TAG, "Response code: " + response.code());
                Log.d(TAG, "Response message: " + response.message());

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    Log.d(TAG, "API Response: " + apiResponse.getMessage());
                    Log.d(TAG, "API Status: " + apiResponse.getStatus());

                    showToast(apiResponse.getMessage());

                    // Close dialog immediately on successful addition
                    if ("success".equals(apiResponse.getStatus()) ||
                            (apiResponse.getMessage() != null && apiResponse.getMessage().toLowerCase().contains("success"))) {
                        dismiss();
                        // TODO: Consider using a ViewModel or interface to refresh the employee list
                    }
                } else {
                    // Handle different error scenarios
                    String errorMsg = "Failed to add employee. ";

                    if (response.body() != null && response.body().getMessage() != null) {
                        errorMsg += response.body().getMessage();
                    } else if (response.errorBody() != null) {
                        try {
                            String errorBodyString = response.errorBody().string();
                            Log.e(TAG, "Error body: " + errorBodyString);
                            errorMsg += "Server error: " + errorBodyString;
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading error body", e);
                            errorMsg += "HTTP " + response.code() + ": " + response.message();
                        }
                    } else {
                        errorMsg += "HTTP " + response.code() + ": " + response.message();
                    }

                    Log.e(TAG, errorMsg);
                    showToast(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                // Re-enable the button
                binding.buttonAddEmployee.setEnabled(true);
                binding.buttonAddEmployee.setText("Add Employee");

                String errorMessage = "Network Error: " + t.getMessage();
                Log.e(TAG, errorMessage, t);
                showToast(errorMessage);
            }
        });
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
        }
    }

    private void showDatePickerDialog(Calendar calendar, EditText targetEditText) {
        DatePickerDialog.OnDateSetListener dateSetListener = (datePicker, year, month, day) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, day);
            updateDateField(calendar, targetEditText);
        };

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Set max date to today for birth date
        if (targetEditText == binding.editTextBirthDate) {
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        }

        datePickerDialog.show();
    }

    private void updateDateField(Calendar calendar, EditText targetEditText) {
        String myFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        targetEditText.setText(sdf.format(calendar.getTime()));
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.95);
            int height = ViewGroup.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(width, height);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}