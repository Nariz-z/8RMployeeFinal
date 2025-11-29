package com.example.a8rmployeefinal.ui.Employee;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.a8rmployeefinal.Model.Employee;
import com.example.a8rmployeefinal.R;
import com.example.a8rmployeefinal.databinding.FragmentEmployeeListBinding;
import java.util.ArrayList;
import java.util.List;

public class EmployeeListFragment extends Fragment {

    private FragmentEmployeeListBinding binding;
    private EmployeeAdapter employeeAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentEmployeeListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        loadAndDisplayData();

        binding.fabAddEmployee.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_employeeListFragment_to_addEmployeeFragment);
        });
    }

    private void setupRecyclerView() {
        employeeAdapter = new EmployeeAdapter();
        binding.recyclerViewEmployees.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewEmployees.setAdapter(employeeAdapter);

        // Set up click listeners for archive functionality if needed
        employeeAdapter.setOnArchiveClickListener(employee -> {
            // Handle archive click if you have this functionality
            // For example: archiveEmployee(employee);
        });
    }

    private void loadAndDisplayData() {
        List<Employee> employees = new ArrayList<>();

        // --- THIS IS THE CORRECTED LINE ---
        // We now use the full constructor from your Employee.java model.
        // Pass empty strings "" for the fields you don't need for this example.
        employees.add(new Employee(
                "Ruth Ann",           // firstName
                "Concepcion",         // lastName
                "xx",                 // employeeId
                "Office Manager",     // position
                "Active",             // status
                "", "", "", "","", "", 0.0, "", "", "", "", "", "" // Other fields
        ));

        employeeAdapter.updateList(employees);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}