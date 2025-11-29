package com.example.a8rmployeefinal.ui.Remittances;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.a8rmployeefinal.Model.Employee;
import com.example.a8rmployeefinal.R;
import com.example.a8rmployeefinal.api.ApiResponse;
import com.example.a8rmployeefinal.api.ApiService;
import com.example.a8rmployeefinal.api.RetrofitClient;
import com.example.a8rmployeefinal.databinding.FragmentAddRemittanceBinding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddRemittanceFragment extends DialogFragment {

    private static final String TAG = "RemittanceEmail";
    private FragmentAddRemittanceBinding binding;
    private final int MAX_REMITTANCE_FIELDS = 3;
    private HashMap<String, Integer> employeeMap = new HashMap<>();
    private HashMap<Integer, String> employeeEmailMap = new HashMap<>();
    private HashMap<Integer, String> employeeNameMap = new HashMap<>();
    private OnRemittanceAddedListener listener;

    public interface OnRemittanceAddedListener {
        void onRemittanceAdded();
    }

    public void setOnRemittanceAddedListener(OnRemittanceAddedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddRemittanceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }


    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            // Make the dialog window background transparent
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            // Set dialog to 85% of screen width and 70% of screen height
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.85);
            int height = (int) (getResources().getDisplayMetrics().heightPixels * 0.70);
            dialog.getWindow().setLayout(width, height);

            // Center the dialog
            dialog.getWindow().setGravity(Gravity.CENTER);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupInitialState();
        setupListeners();
    }

    private void setupInitialState() {
        fetchEmployeesForSearch();
        addEmployeeSection();
    }

    private void fetchEmployeesForSearch() {
        Log.d(TAG, "========================================");
        Log.d(TAG, "=== FETCHING EMPLOYEES ===");

        ApiService apiService = RetrofitClient.getApiService();
        apiService.getEmployees(null, null).enqueue(new Callback<List<Employee>>() {
            @Override
            public void onResponse(@NonNull Call<List<Employee>> call, @NonNull Response<List<Employee>> response) {
                Log.d(TAG, "API Response Code: " + response.code());
                Log.d(TAG, "API Response Success: " + response.isSuccessful());

                if (response.isSuccessful() && response.body() != null) {
                    employeeMap.clear();
                    employeeEmailMap.clear();
                    employeeNameMap.clear();

                    List<Employee> employees = response.body();
                    Log.d(TAG, "Total employees received: " + employees.size());
                    Log.d(TAG, "========================================");

                    int withEmail = 0;
                    int withoutEmail = 0;

                    for (Employee employee : employees) {
                        int id = employee.getId();
                        String firstName = employee.getFirstName();
                        String lastName = employee.getLastName();
                        String email = employee.getEmail();

                        String fullName = lastName + ", " + firstName;

                        // Log each employee
                        Log.d(TAG, "Employee #" + id);
                        Log.d(TAG, "  First Name: " + (firstName != null ? firstName : "NULL"));
                        Log.d(TAG, "  Last Name: " + (lastName != null ? lastName : "NULL"));
                        Log.d(TAG, "  Full Name: " + fullName);
                        Log.d(TAG, "  Email: " + (email != null ? email : "NULL"));
                        Log.d(TAG, "  Email isEmpty: " + (email != null ? email.isEmpty() : "N/A"));
                        Log.d(TAG, "  Email length: " + (email != null ? email.length() : 0));

                        employeeMap.put(fullName, id);
                        employeeNameMap.put(id, fullName);

                        // Check if email is valid
                        if (email != null && !email.trim().isEmpty() && !email.equalsIgnoreCase("null")) {
                            String trimmedEmail = email.trim();
                            employeeEmailMap.put(id, trimmedEmail);
                            withEmail++;
                            Log.d(TAG, "  ✓ Email ADDED to map: " + trimmedEmail);
                        } else {
                            withoutEmail++;
                            Log.w(TAG, "  ✗ NO VALID EMAIL for this employee");
                        }
                        Log.d(TAG, "----------------------------------------");
                    }

                    Log.d(TAG, "========================================");
                    Log.d(TAG, "SUMMARY:");
                    Log.d(TAG, "  Total employees: " + employees.size());
                    Log.d(TAG, "  With valid email: " + withEmail);
                    Log.d(TAG, "  Without email: " + withoutEmail);
                    Log.d(TAG, "  Employee map size: " + employeeMap.size());
                    Log.d(TAG, "  Email map size: " + employeeEmailMap.size());
                    Log.d(TAG, "  Email map contents: " + employeeEmailMap.toString());
                    Log.d(TAG, "========================================");

                    if (withoutEmail > 0) {
                        Toast.makeText(getContext(),
                                "Warning: " + withoutEmail + " employee(s) don't have email addresses",
                                Toast.LENGTH_LONG).show();
                    }

                    updateAllEmployeeAdapters();
                } else {
                    Log.e(TAG, "Failed to fetch employees");
                    Log.e(TAG, "Response code: " + response.code());
                    if (response.errorBody() != null) {
                        try {
                            Log.e(TAG, "Error body: " + response.errorBody().string());
                        } catch (Exception e) {
                            Log.e(TAG, "Could not read error body", e);
                        }
                    }
                    Toast.makeText(getContext(), "Failed to load employees", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Employee>> call, @NonNull Throwable t) {
                Log.e(TAG, "========================================");
                Log.e(TAG, "NETWORK ERROR fetching employees");
                Log.e(TAG, "Error: " + t.getMessage(), t);
                Log.e(TAG, "========================================");
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateAllEmployeeAdapters() {
        List<String> employeeNames = new ArrayList<>(employeeMap.keySet());
        java.util.Collections.sort(employeeNames);

        for (int i = 0; i < binding.employeeSectionsContainer.getChildCount(); i++) {
            View employeeSection = binding.employeeSectionsContainer.getChildAt(i);
            AutoCompleteTextView employeeNameField = employeeSection.findViewById(R.id.autoCompleteEmployeeName);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_dropdown_item_1line, employeeNames);
            employeeNameField.setAdapter(adapter);
        }
    }

    private void setupListeners() {
        binding.closeButton.setOnClickListener(v -> dismiss());
        binding.addEmployeeButton.setOnClickListener(v -> addEmployeeSection());
        binding.submitButton.setOnClickListener(v -> collectAndSubmitData());
    }

    private void addEmployeeSection() {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View employeeView = inflater.inflate(R.layout.list_item_employee_remittance_section, binding.employeeSectionsContainer, false);

        AutoCompleteTextView employeeNameField = employeeView.findViewById(R.id.autoCompleteEmployeeName);
        List<String> employeeNames = new ArrayList<>(employeeMap.keySet());
        java.util.Collections.sort(employeeNames);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_dropdown_item_1line, employeeNames);
        employeeNameField.setAdapter(adapter);
        employeeNameField.setThreshold(1);

        AutoCompleteTextView monthSpinner = employeeView.findViewById(R.id.spinnerMonthCovered);
        String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        monthSpinner.setAdapter(monthAdapter);

        AutoCompleteTextView yearSpinner = employeeView.findViewById(R.id.spinnerYearCovered);
        ArrayList<String> years = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear; i >= currentYear - 10; i--) {
            years.add(Integer.toString(i));
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearSpinner.setAdapter(yearAdapter);
        yearSpinner.setText(String.valueOf(currentYear), false);

        LinearLayout remittanceFieldsContainer = employeeView.findViewById(R.id.remittanceFieldsContainer);

        addRemittanceField(remittanceFieldsContainer, employeeView);

        ImageButton addRemittanceButton = employeeView.findViewById(R.id.addRemittanceFieldButton);
        addRemittanceButton.setOnClickListener(v -> {
            if (remittanceFieldsContainer.getChildCount() < MAX_REMITTANCE_FIELDS) {
                addRemittanceField(remittanceFieldsContainer, employeeView);
            } else {
                Toast.makeText(getContext(), "Maximum 3 remittances per employee", Toast.LENGTH_SHORT).show();
            }
        });

        ImageButton removeEmployeeButton = employeeView.findViewById(R.id.removeEmployeeButton);
        if (binding.employeeSectionsContainer.getChildCount() == 0) {
            removeEmployeeButton.setVisibility(View.GONE);
        }
        removeEmployeeButton.setOnClickListener(v -> binding.employeeSectionsContainer.removeView(employeeView));

        binding.employeeSectionsContainer.addView(employeeView);
    }

    private void addRemittanceField(LinearLayout container, View employeeView) {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View rowView = inflater.inflate(R.layout.list_item_add_remittance_row, container, false);

        AutoCompleteTextView typeSpinner = rowView.findViewById(R.id.spinnerRemittanceType);
        String[] remittanceTypes = {"SSS", "Pag-IBIG", "PhilHealth"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, remittanceTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(adapter);

        ImageButton deleteButton = rowView.findViewById(R.id.deleteButton);
        deleteButton.setVisibility(container.getChildCount() > 0 ? View.VISIBLE : View.GONE);
        deleteButton.setOnClickListener(v -> {
            container.removeView(rowView);
            ImageButton addButton = employeeView.findViewById(R.id.addRemittanceFieldButton);
            addButton.setEnabled(true);
        });

        container.addView(rowView);

        ImageButton addButton = employeeView.findViewById(R.id.addRemittanceFieldButton);
        if (container.getChildCount() >= MAX_REMITTANCE_FIELDS) {
            addButton.setEnabled(false);
        }
    }

    private void collectAndSubmitData() {
        List<Map<String, Object>> allEmployeeRemittances = new ArrayList<>();

        for (int i = 0; i < binding.employeeSectionsContainer.getChildCount(); i++) {
            View employeeSection = binding.employeeSectionsContainer.getChildAt(i);

            AutoCompleteTextView employeeNameField = employeeSection.findViewById(R.id.autoCompleteEmployeeName);
            AutoCompleteTextView monthSpinner = employeeSection.findViewById(R.id.spinnerMonthCovered);
            AutoCompleteTextView yearSpinner = employeeSection.findViewById(R.id.spinnerYearCovered);
            LinearLayout remittanceContainer = employeeSection.findViewById(R.id.remittanceFieldsContainer);

            String employeeName = employeeNameField.getText().toString();
            String monthStr = monthSpinner.getText().toString();
            String yearStr = yearSpinner.getText().toString();

            if (employeeName.isEmpty()) {
                Toast.makeText(getContext(), "Please select employee for section " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }

            Integer employeeId = employeeMap.get(employeeName);
            if (employeeId == null) {
                Toast.makeText(getContext(), "Invalid employee selected in section " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }

            if (monthStr.isEmpty() || yearStr.isEmpty()) {
                Toast.makeText(getContext(), "Please select month and year for " + employeeName, Toast.LENGTH_SHORT).show();
                return;
            }

            String[] monthNames = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
            int monthInt = Arrays.asList(monthNames).indexOf(monthStr) + 1;

            List<Map<String, String>> remittances = new ArrayList<>();
            for (int j = 0; j < remittanceContainer.getChildCount(); j++) {
                View remittanceRow = remittanceContainer.getChildAt(j);
                AutoCompleteTextView typeSpinner = remittanceRow.findViewById(R.id.spinnerRemittanceType);
                EditText amountEditText = remittanceRow.findViewById(R.id.editTextAmount);

                String type = typeSpinner.getText().toString();
                String amount = amountEditText.getText().toString();

                if (type.isEmpty() || amount.isEmpty()) {
                    Toast.makeText(getContext(), "Please fill all remittance fields for " + employeeName, Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    double amountValue = Double.parseDouble(amount);
                    if (amountValue <= 0) {
                        Toast.makeText(getContext(), "Amount must be greater than 0 for " + employeeName, Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(getContext(), "Invalid amount for " + employeeName, Toast.LENGTH_SHORT).show();
                    return;
                }

                Map<String, String> remittance = new HashMap<>();
                remittance.put("type", type);
                remittance.put("amount", amount);
                remittances.add(remittance);
            }

            if (remittances.isEmpty()) {
                Toast.makeText(getContext(), "Please add at least one remittance for " + employeeName, Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> employeeData = new HashMap<>();
            employeeData.put("employee_id", employeeId);
            employeeData.put("month_covered", monthInt);
            employeeData.put("year_covered", Integer.parseInt(yearStr));
            employeeData.put("remittances", remittances);

            allEmployeeRemittances.add(employeeData);
        }

        if (allEmployeeRemittances.isEmpty()) {
            Toast.makeText(getContext(), "Please add at least one employee", Toast.LENGTH_SHORT).show();
            return;
        }

        submitRemittances(allEmployeeRemittances);
    }

    private void submitRemittances(List<Map<String, Object>> employeeRemittances) {
        ApiService apiService = RetrofitClient.getApiService();

        final int[] successCount = {0};
        final int[] failureCount = {0};
        final int totalCount = employeeRemittances.size();
        final List<Integer> successfulEmployeeIds = new ArrayList<>();

        for (Map<String, Object> employeeData : employeeRemittances) {
            final int employeeId = (int) employeeData.get("employee_id");

            apiService.addRemittances(employeeData).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        successCount[0]++;
                        successfulEmployeeIds.add(employeeId);
                    } else {
                        failureCount[0]++;
                    }
                    checkCompletion();
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    failureCount[0]++;
                    checkCompletion();
                }

                private void checkCompletion() {
                    if (successCount[0] + failureCount[0] == totalCount) {
                        if (failureCount[0] == 0) {
                            sendEmailNotifications(successfulEmployeeIds, employeeRemittances);
                            Toast.makeText(getContext(), "All remittances added successfully!", Toast.LENGTH_LONG).show();
                            if (listener != null) {
                                listener.onRemittanceAdded();
                            }
                            dismiss();
                        } else if (successCount[0] > 0) {
                            sendEmailNotifications(successfulEmployeeIds, employeeRemittances);
                            Toast.makeText(getContext(), successCount[0] + " of " + totalCount + " remittances added successfully", Toast.LENGTH_LONG).show();
                            if (listener != null) {
                                listener.onRemittanceAdded();
                            }
                            dismiss();
                        } else {
                            Toast.makeText(getContext(), "Failed to add remittances", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
        }
    }

    private void sendEmailNotifications(List<Integer> employeeIds, List<Map<String, Object>> employeeRemittances) {
        if (employeeIds.isEmpty()) {
            Log.w(TAG, "No employee IDs to send emails to");
            return;
        }

        ApiService apiService = RetrofitClient.getApiService();

        Log.d(TAG, "========================================");
        Log.d(TAG, "=== EMAIL NOTIFICATION STARTED ===");
        Log.d(TAG, "Total employees to notify: " + employeeIds.size());
        Log.d(TAG, "Employee IDs: " + employeeIds.toString());
        Log.d(TAG, "Email map at notification time: " + employeeEmailMap.toString());

        int emailsSent = 0;
        int emailsSkipped = 0;

        for (int employeeId : employeeIds) {
            Log.d(TAG, "----------------------------------------");
            Log.d(TAG, "Processing employee ID: " + employeeId);

            String email = employeeEmailMap.get(employeeId);
            String employeeName = employeeNameMap.get(employeeId);

            Log.d(TAG, "Employee name: " + (employeeName != null ? employeeName : "NULL"));
            Log.d(TAG, "Employee email from map: " + (email != null ? email : "NULL"));
            Log.d(TAG, "Email map contains key " + employeeId + ": " + employeeEmailMap.containsKey(employeeId));

            if (email == null || email.trim().isEmpty() || email.equalsIgnoreCase("null")) {
                Log.w(TAG, "⚠️ SKIPPING - No valid email for employee ID: " + employeeId + " (" + employeeName + ")");
                emailsSkipped++;
                continue;
            }

            // Find the remittance data for this employee
            Map<String, Object> employeeData = null;
            for (Map<String, Object> data : employeeRemittances) {
                if ((int) data.get("employee_id") == employeeId) {
                    employeeData = data;
                    break;
                }
            }

            if (employeeData == null) {
                Log.w(TAG, "⚠️ SKIPPING - No remittance data found for employee ID: " + employeeId);
                emailsSkipped++;
                continue;
            }

            // Prepare email data
            Map<String, Object> emailData = new HashMap<>();
            emailData.put("email", email);
            emailData.put("employee_id", employeeId);
            emailData.put("month_covered", employeeData.get("month_covered"));
            emailData.put("year_covered", employeeData.get("year_covered"));
            emailData.put("remittances", employeeData.get("remittances"));

            Log.d(TAG, "✓ Sending email to: " + email);
            Log.d(TAG, "Email payload: " + emailData.toString());

            emailsSent++;

            // Send email notification
            apiService.sendRemittanceEmail(emailData).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    Log.d(TAG, "Email API Response Code: " + response.code());

                    if (response.isSuccessful() && response.body() != null) {
                        Log.d(TAG, "Response Body Success: " + response.body().isSuccess());
                        Log.d(TAG, "Response Body Message: " + response.body().getMessage());

                        if (response.body().isSuccess()) {
                            Log.d(TAG, "✓✓✓ SUCCESS: Email sent to " + email);
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "✓ Email sent to " + employeeName, Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Log.e(TAG, "✗ API returned success=false: " + response.body().getMessage());
                        }
                    } else {
                        try {
                            String errorBody = response.errorBody() != null ? response.errorBody().string() : "No error body";
                            Log.e(TAG, "✗ Failed response for " + email);
                            Log.e(TAG, "Error Body: " + errorBody);
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading error body", e);
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    Log.e(TAG, "✗✗✗ NETWORK ERROR sending email to: " + email);
                    Log.e(TAG, "Error: " + t.getMessage(), t);
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Network error for " + employeeName, Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        Log.d(TAG, "========================================");
        Log.d(TAG, "Email Summary:");
        Log.d(TAG, "  Emails to send: " + emailsSent);
        Log.d(TAG, "  Emails skipped: " + emailsSkipped);
        Log.d(TAG, "========================================");

        if (emailsSkipped > 0 && getContext() != null) {
            Toast.makeText(getContext(),
                    "⚠️ " + emailsSkipped + " employee(s) don't have email addresses",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}