package com.example.a8rmployeefinal.Navigation;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import com.example.a8rmployeefinal.Model.Employee;
import com.example.a8rmployeefinal.api.ApiResponse;
import com.example.a8rmployeefinal.api.RetrofitClient;
import com.example.a8rmployeefinal.databinding.FragmentEmployeeDetailDialogBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmployeeDetailsDialogFragment extends DialogFragment {

    private static final String TAG = "EmployeeDetailsDialog";
    private static final String ARG_EMPLOYEE = "employee_object";
    private Employee employee;
    private boolean isEditMode = false;
    private FragmentEmployeeDetailDialogBinding binding;

    public interface OnEmployeeUpdateListener { void onEmployeeUpdated(Employee updatedEmployee); }
    private OnEmployeeUpdateListener updateListener;

    public static EmployeeDetailsDialogFragment newInstance(Employee employee) {
        EmployeeDetailsDialogFragment fragment = new EmployeeDetailsDialogFragment();
        Bundle args = new Bundle();
        args.putParcelable(ARG_EMPLOYEE, employee);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnEmployeeUpdateListener(OnEmployeeUpdateListener listener) { this.updateListener = listener; }

    public static void showDialog(FragmentManager fragmentManager, Employee employee) {
        if (fragmentManager.findFragmentByTag("employee_details_dialog") != null) return;
        EmployeeDetailsDialogFragment dialog = newInstance(employee);
        dialog.show(fragmentManager, "employee_details_dialog");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            employee = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                    getArguments().getParcelable(ARG_EMPLOYEE, Employee.class) :
                    getArguments().getParcelable(ARG_EMPLOYEE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEmployeeDetailDialogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (employee == null) { dismiss(); return; }
        setupPositionSpinner();
        setFieldsReadOnly();
        populateFields();
        binding.buttonClose.setOnClickListener(v -> dismiss());
        setupEditUpdateButton();
    }

    private void setupEditUpdateButton() {
        binding.buttonUpdateEmployee.setText("Edit Employee");
        binding.buttonUpdateEmployee.setOnClickListener(v -> {
            if (!isEditMode) {
                isEditMode = true;
                binding.buttonUpdateEmployee.setText("Update Employee");
                makeFieldsEditable();
                Toast.makeText(getContext(), "Edit mode enabled", Toast.LENGTH_SHORT).show();
            } else {
                updateEmployeeData();
            }
        });
    }

    private void updateEmployeeData() {
        if (employee == null) return;

        String address = binding.textViewDetailAddress.getText().toString().trim();
        String email = binding.textViewDetailEmail.getText().toString().trim();
        String contact = binding.textViewDetailContact.getText().toString().trim();
        String position = binding.spinnerDetailPosition.getSelectedItem().toString();
        String project = binding.textViewDetailProject.getText().toString().trim();
        String dailyRate = binding.textViewDetailDailyRate.getText().toString().trim();
        String sss = binding.textViewDetailSss.getText().toString().trim();
        String pagibig = binding.textViewDetailPagibig.getText().toString().trim();
        String philhealth = binding.textViewDetailPhilhealth.getText().toString().trim();
        String emergencyName = binding.textViewDetailEmergencyName.getText().toString().trim();
        String emergencyContact = binding.textViewDetailEmergencyContact.getText().toString().trim();
        String emergencyAddress = binding.textViewDetailEmergencyAddress.getText().toString().trim();

        binding.buttonUpdateEmployee.setEnabled(false);
        binding.buttonUpdateEmployee.setText("Updating...");

        String employeeIdToUpdate = String.valueOf(employee.getId());

        Call<ApiResponse> call = RetrofitClient.getApiService().updateEmployee(
                employeeIdToUpdate, address, email, contact, position, project, dailyRate, sss, pagibig,
                philhealth, emergencyName, emergencyContact, emergencyAddress
        );

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                binding.buttonUpdateEmployee.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(getContext(), "Employee updated successfully!", Toast.LENGTH_SHORT).show();
                    updateLocalEmployeeObject(address, email, contact, position, project, dailyRate, sss, pagibig, philhealth, emergencyName, emergencyContact, emergencyAddress);
                    isEditMode = false;
                    binding.buttonUpdateEmployee.setText("Edit Employee");
                    setFieldsReadOnly();
                    if (updateListener != null) updateListener.onEmployeeUpdated(employee);
                } else {
                    handleApiError(response);
                }
            }
            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                binding.buttonUpdateEmployee.setEnabled(true);
                binding.buttonUpdateEmployee.setText("Update Employee");
                Log.e(TAG, "Network failure: " + t.getMessage(), t);
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateLocalEmployeeObject(String address, String email, String contact, String position, String project, String dailyRate, String sss, String pagibig, String philhealth, String emergencyName, String emergencyContact, String emergencyAddress) {
        employee.setAddress(address);
        employee.setEmail(email);
        employee.setContact(contact);
        employee.setPosition(position);
        employee.setProject(project);
        try { employee.setDailyRate(Double.parseDouble(dailyRate)); } catch (Exception e) {/*ignore*/}
        employee.setSss(sss);
        employee.setPagibig(pagibig);
        employee.setPhilhealth(philhealth);
        employee.setEmergencyName(emergencyName);
        employee.setEmergencyContact(emergencyContact);
        employee.setEmergencyAddress(emergencyAddress);
    }

    private void handleApiError(Response<ApiResponse> response) {
        binding.buttonUpdateEmployee.setText("Update Employee");
        String errorMessage = "Update failed.";
        if (response.body() != null && response.body().getMessage() != null) {
            errorMessage = response.body().getMessage();
        } else if (response.errorBody() != null) {
            try { errorMessage = "Server error: " + response.code() + " " + response.errorBody().string(); } catch (Exception e) {/*ignore*/}
        }
        Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
        Log.e(TAG, "API Error: " + errorMessage);
    }

    private void setupPositionSpinner() {
        String[] positions = {"Engineer", "Technician", "Project In-Charge", "Project Engineer", "Office Manager", "Liaison Officer", "Manager", "Project Manager", "Document Controller", "Supervisor", "Safety Officer", "Foreman", "Lead-Man Technician"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, positions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerDetailPosition.setAdapter(adapter);
    }

    private void setFieldsReadOnly() { makeFieldsEditable(false, Color.GRAY); }
    private void makeFieldsEditable() { makeFieldsEditable(true, Color.BLACK); }

    private void makeFieldsEditable(boolean editable, int color) {
        setFieldProperties(binding.textViewDetailAddress, editable, color);
        setFieldProperties(binding.textViewDetailEmail, editable, color);
        setFieldProperties(binding.textViewDetailContact, editable, color);
        setFieldProperties(binding.textViewDetailProject, editable, color);
        setFieldProperties(binding.textViewDetailDailyRate, editable, color);
        setFieldProperties(binding.textViewDetailSss, editable, color);
        setFieldProperties(binding.textViewDetailPagibig, editable, color);
        setFieldProperties(binding.textViewDetailPhilhealth, editable, color);
        setFieldProperties(binding.textViewDetailEmergencyName, editable, color);
        setFieldProperties(binding.textViewDetailEmergencyContact, editable, color);
        setFieldProperties(binding.textViewDetailEmergencyAddress, editable, color);
        binding.spinnerDetailPosition.setEnabled(editable);
    }

    private void setFieldProperties(TextView field, boolean editable, int color) {
        field.setFocusable(editable);
        field.setFocusableInTouchMode(editable);
        field.setClickable(editable);
        field.setTextColor(color);
        if (field instanceof EditText) ((EditText) field).setCursorVisible(editable);
    }

    private void populateFields() {
        if (employee == null) return;
        binding.textViewDetailFirstName.setText(employee.getFirstName());
        binding.textViewDetailLastName.setText(employee.getLastName());
        binding.textViewDetailId.setText("ID: " + employee.getId());
        binding.textViewDetailAddress.setText(employee.getAddress());
        binding.textViewDetailEmail.setText(employee.getEmail());
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) binding.spinnerDetailPosition.getAdapter();
        int pos = adapter.getPosition(employee.getPosition());
        binding.spinnerDetailPosition.setSelection(pos >= 0 ? pos : 0);
        binding.textViewDetailContact.setText(employee.getContact());
        binding.textViewDetailBirthDate.setText(employee.getBirthDate());
        binding.textViewDetailStatus.setText(employee.getStatus());
        binding.textViewDetailDateHired.setText(employee.getDateHired());
        binding.textViewDetailProject.setText(employee.getProject());
        binding.textViewDetailDailyRate.setText(String.valueOf(employee.getDailyRate()));
        binding.textViewDetailSss.setText(employee.getSss());
        binding.textViewDetailPagibig.setText(employee.getPagibig());
        binding.textViewDetailPhilhealth.setText(employee.getPhilhealth());
        binding.textViewDetailEmergencyName.setText(employee.getEmergencyName());
        binding.textViewDetailEmergencyContact.setText(employee.getEmergencyContact());
        binding.textViewDetailEmergencyAddress.setText(employee.getEmergencyAddress());
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}