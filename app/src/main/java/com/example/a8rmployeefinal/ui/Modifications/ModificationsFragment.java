package com.example.a8rmployeefinal.ui.Modifications;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation; // This is the required import
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.a8rmployeefinal.api.ApiService;
import com.example.a8rmployeefinal.api.RetrofitClient;
import com.example.a8rmployeefinal.databinding.FragmentModificationsBinding;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ModificationsFragment extends Fragment {

    private static final String TAG = "ChangelogAPI";
    private FragmentModificationsBinding binding;
    private ModificationsAdapter modificationsAdapter;

    public ModificationsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentModificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- THIS IS THE CORRECT BACK BUTTON LOGIC ---
        // It finds the backButton from your XML and tells it to navigate back.
        binding.backButton.setOnClickListener(v -> {
            // Because you navigated FROM Settings, popBackStack() will return TO Settings.
            Navigation.findNavController(v).popBackStack();
        });
        // --- END OF BACK BUTTON LOGIC ---

        setupRecyclerView();
        fetchModificationLogs();
    }

    private void setupRecyclerView() {
        modificationsAdapter = new ModificationsAdapter();
        binding.recyclerViewModifications.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewModifications.setAdapter(modificationsAdapter);
    }

    private void fetchModificationLogs() {
        Log.d(TAG, "Attempting to fetch logs from the server...");
        ApiService apiService = RetrofitClient.getApiService();
        Call<List<ModificationsLog>> call = apiService.getLogs();

        call.enqueue(new Callback<List<ModificationsLog>>() {
            @Override
            public void onResponse(@NonNull Call<List<ModificationsLog>> call, @NonNull Response<List<ModificationsLog>> response) {
                if (response.isSuccessful()) {
                    List<ModificationsLog> logs = response.body();
                    if (logs != null && !logs.isEmpty()) {
                        Log.d(TAG, "Success! Received " + logs.size() + " log entries.");
                        modificationsAdapter.updateLogs(logs);
                    } else {
                        Log.d(TAG, "Success, but the server returned an empty list.");
                        Toast.makeText(getContext(), "No modification logs found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "Server returned an error. Code: " + response.code());
                    Toast.makeText(getContext(), "Server Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<ModificationsLog>> call, @NonNull Throwable t) {
                Log.e(TAG, "API call failed completely. Error: " + t.getMessage(), t);
                Toast.makeText(getContext(), "Network Failure: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}