package com.example.a8rmployeefinal.Navigation;

import static java.security.AccessController.getContext;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.a8rmployeefinal.Model.Employee;
import com.example.a8rmployeefinal.R;
import com.example.a8rmployeefinal.api.ApiResponse;
import com.example.a8rmployeefinal.api.ApiService;
import com.example.a8rmployeefinal.api.RetrofitClient;
import com.example.a8rmployeefinal.databinding.FragmentEmployeeBinding;
import com.example.a8rmployeefinal.ui.Employee.EmployeeAdapter;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmployeeFragment extends Fragment implements EmployeeDetailsDialogFragment.OnEmployeeUpdateListener {

    private static final String TAG = "EmployeeFragment";
    private FragmentEmployeeBinding binding;
    private EmployeeAdapter employeeAdapter;
    private Call<List<Employee>> currentApiCall;

    private String currentSearchTerm = "";
    private String currentPositionFilter = null;

    public EmployeeFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEmployeeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerView(view);
        setupSearchAndButtons(view);
        fetchEmployees();
    }

    private void fetchEmployees() {
        if (currentApiCall != null && !currentApiCall.isExecuted()) {
            currentApiCall.cancel();
        }

        currentApiCall = RetrofitClient.getApiService().getEmployees(currentSearchTerm, currentPositionFilter);
        currentApiCall.enqueue(new Callback<List<Employee>>() {
            @Override
            public void onResponse(@NonNull Call<List<Employee>> call, @NonNull Response<List<Employee>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    employeeAdapter.updateList(response.body());
                    Log.d(TAG, "Employee list updated with " + response.body().size() + " employees");
                } else {
                    Toast.makeText(getContext(), "Failed to fetch employees", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to fetch employees: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Employee>> call, @NonNull Throwable t) {
                if (!call.isCanceled()) {
                    Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Network error fetching employees: " + t.getMessage());
                }
            }
        });
    }

    private void setupRecyclerView(View view) {
        employeeAdapter = new EmployeeAdapter();
        binding.employeeRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.employeeRecyclerView.setAdapter(employeeAdapter);

        // Add item click listener to show employee details dialog
        employeeAdapter.setOnItemClickListener(employee -> {
            Log.d(TAG, "Opening dialog for employee: " + employee.getFirstName() + " " + employee.getLastName());

            // Create and show the dialog, passing this fragment as the listener
            EmployeeDetailsDialogFragment dialog = EmployeeDetailsDialogFragment.newInstance(employee);
            dialog.setOnEmployeeUpdateListener(this); // Set the callback listener
            dialog.show(getChildFragmentManager(), "employee_details_dialog");
        });

        // Archive functionality
        employeeAdapter.setOnArchiveClickListener(employee -> {
            showArchiveConfirmationDialog(employee);
        });
    }

    private void showArchiveConfirmationDialog(Employee employee) {
        String employeeName = employee.getFirstName() + " " + employee.getLastName();

        new AlertDialog.Builder(requireContext())
                .setTitle("Archive Employee")
                .setMessage("Are you sure you want to archive " + employeeName + "?")
                .setPositiveButton("Archive", (dialog, which) -> {
                    archiveEmployee(employee);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

    private void archiveEmployee(Employee employee) {
        Log.d(TAG, "Archiving employee: " + employee.getFirstName() + " " + employee.getLastName());
        Log.d(TAG, "Employee ID: " + employee.getId());

        // Show loading message
        Toast.makeText(getContext(), "Archiving employee...", Toast.LENGTH_SHORT).show();

        // Call archive API
        Call<ApiResponse> call = RetrofitClient.getApiService().archiveEmployee(employee.getId());

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                Log.d(TAG, "Archive API response code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    Log.d(TAG, "Archive API success: " + apiResponse.isSuccess());
                    Log.d(TAG, "Archive API message: " + apiResponse.getMessage());

                    if (apiResponse.isSuccess()) {
                        // Success - remove from list and show message
                        employeeAdapter.removeItem(employee);
                        Toast.makeText(getContext(), "Employee archived successfully", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Employee archived and removed from list");
                    } else {
                        // API returned error
                        String errorMsg = apiResponse.getMessage() != null ? apiResponse.getMessage() : "Archive failed";
                        Toast.makeText(getContext(), "Archive failed: " + errorMsg, Toast.LENGTH_LONG).show();
                        Log.e(TAG, "Archive failed: " + errorMsg);
                    }
                } else {
                    // HTTP error
                    String errorMsg = "HTTP " + response.code();
                    if (response.errorBody() != null) {
                        try {
                            errorMsg += ": " + response.errorBody().string();
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading error body", e);
                        }
                    }
                    Toast.makeText(getContext(), "Archive failed: " + errorMsg, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Archive HTTP error: " + errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Archive network error: " + t.getMessage(), t);
            }
        });
    }

    private void setupSearchAndButtons(View view) {
        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchTerm = s.toString();
                fetchEmployees();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.filterButton.setOnClickListener(v -> showFilterDialog());

        binding.addEmployeeButton.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.action_employeeFragment_to_addEmployeeFragment);
        });
    }

    private void showFilterDialog() {
        final String[] positions = {
                "All Positions", "Engineer", "Technician", "Project In-Charge", "Project Engineer",
                "Office Manager", "Liaison Officer", "Manager", "Project Manager",
                "Document Controller", "Supervisor", "Safety Officer", "Foreman", "Lead-Man Technician"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Filter by Position");

        builder.setItems(positions, (dialog, which) -> {
            if (which == 0) {
                currentPositionFilter = null;
                Toast.makeText(getContext(), "Filter cleared", Toast.LENGTH_SHORT).show();
            } else {
                currentPositionFilter = positions[which];
                Toast.makeText(getContext(), "Filtering by: " + currentPositionFilter, Toast.LENGTH_SHORT).show();
            }
            fetchEmployees();
        });

        builder.setNegativeButton("Exit", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.show();
    }

    // Implement the callback interface method
    @Override
    public void onEmployeeUpdated(Employee updatedEmployee) {
        Log.d(TAG, "Employee updated callback received for: " + updatedEmployee.getFirstName() + " " + updatedEmployee.getLastName());

        // Refresh the employee list to show updated data
        fetchEmployees();

        Toast.makeText(getContext(), "Employee list refreshed", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh the list when returning to this fragment
        Log.d(TAG, "Fragment resumed, refreshing employee list");
        fetchEmployees();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (currentApiCall != null && !currentApiCall.isExecuted()) {
            currentApiCall.cancel();
        }
        binding = null;
    }
}