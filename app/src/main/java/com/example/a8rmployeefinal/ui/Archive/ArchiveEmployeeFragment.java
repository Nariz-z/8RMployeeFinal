package com.example.a8rmployeefinal.ui.Archive;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.a8rmployeefinal.Model.Employee;
import com.example.a8rmployeefinal.api.ApiResponse;
import com.example.a8rmployeefinal.api.RetrofitClient;
import com.example.a8rmployeefinal.databinding.FragmentArchiveEmployeeBinding;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ArchiveEmployeeFragment extends Fragment {

    private FragmentArchiveEmployeeBinding binding;
    private ArchiveEmployeeAdapter archiveAdapter;
    private Call<List<Employee>> currentFetchCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentArchiveEmployeeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        setupSearch();
        fetchArchivedEmployees(null); // Initial fetch

        binding.buttonBack.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
    }

    private void setupRecyclerView() {
        archiveAdapter = new ArchiveEmployeeAdapter();
        binding.recyclerViewArchive.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewArchive.setAdapter(archiveAdapter);

        // --- THIS IS THE UPDATED LISTENER FOR THE RETRIEVE BUTTON ---
        archiveAdapter.setOnRetrieveClickListener(employee -> {
            String fullName = employee.getFirstName() + " " + employee.getLastName();
            Toast.makeText(getContext(), "Retrieving " + fullName + "...", Toast.LENGTH_SHORT).show();

            // Make the API call to the retrieve_employee.php script
            Call<ApiResponse> call = RetrofitClient.getApiService().retrieveEmployee(employee.getId());
            call.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(getContext(), response.body().getMessage(), Toast.LENGTH_LONG).show();
                        if ("success".equals(response.body().getStatus())) {
                            // On success, refresh the archive list to show the employee has been removed
                            fetchArchivedEmployees(null);
                        }
                    } else {
                        Toast.makeText(getContext(), "Retrieve failed. Server returned an error.", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable t) {
                    Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void setupSearch() {
        binding.editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { fetchArchivedEmployees(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchArchivedEmployees(@Nullable String searchTerm) {
        if (currentFetchCall != null && currentFetchCall.isExecuted()) {
            currentFetchCall.cancel();
        }

        currentFetchCall = RetrofitClient.getApiService().getArchivedEmployees(searchTerm);
        currentFetchCall.enqueue(new Callback<List<Employee>>() {
            @Override
            public void onResponse(Call<List<Employee>> call, Response<List<Employee>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    archiveAdapter.updateList(response.body());
                } else {
                    Toast.makeText(getContext(), "Failed to fetch archived employees", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Employee>> call, Throwable t) {
                if (!call.isCanceled()) {
                    Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (currentFetchCall != null) {
            currentFetchCall.cancel();
        }
        binding = null;
    }
}