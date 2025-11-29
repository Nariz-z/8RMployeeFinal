package com.example.a8rmployeefinal.ui.Remittances;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.a8rmployeefinal.Model.Remittance;
import com.example.a8rmployeefinal.R;
import com.example.a8rmployeefinal.api.RetrofitClient;
import com.example.a8rmployeefinal.databinding.FragmentRemittanceListBinding;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RemittanceListFragment extends Fragment {

    private static final String TAG = "RemittanceAPI";
    private static final String ARG_REMITTANCE_TYPE = "remittance_type";
    private String remittanceType;
    private FragmentRemittanceListBinding binding;
    private RemittanceAdapter adapter;
    private Call<List<Remittance>> currentApiCall;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    public static RemittanceListFragment newInstance(String remittanceType) {
        RemittanceListFragment fragment = new RemittanceListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_REMITTANCE_TYPE, remittanceType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            remittanceType = getArguments().getString(ARG_REMITTANCE_TYPE);
        }
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRemittanceListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.textViewTitle.setText(remittanceType);
        setupDropdowns();
        setupRecyclerView();
        setupFiltersAndSearch();
        fetchRemittances();
    }

    private void setupDropdowns() {
        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.months_array, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerMonth.setAdapter(monthAdapter);

        ArrayList<String> years = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        years.add("All Years");
        for (int i = currentYear; i >= currentYear - 10; i--) {
            years.add(Integer.toString(i));
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerYear.setAdapter(yearAdapter);
    }

    // --- START: MODIFIED METHOD ---
    private void setupRecyclerView() {
        adapter = new RemittanceAdapter();
        binding.recyclerViewRemittances.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewRemittances.setAdapter(adapter);

        // This is the essential logic that was missing.
        // It listens for clicks from the adapter and shows the details dialog.
        adapter.setOnItemClickListener(remittance -> {
            RemittanceDetailsDialogFragment dialogFragment = RemittanceDetailsDialogFragment.newInstance(
                    remittance.getEmployeeName(),
                    remittance.getRemittanceNo(),
                    remittance.getAmount(),
                    remittance.getMonthCovered(),
                    remittance.getStatus(),
                    remittance.getRemittanceType()
            );
            dialogFragment.show(getParentFragmentManager(), "RemittanceDetailsDialog");
        });
    }
    // --- END: MODIFIED METHOD ---

    private void setupFiltersAndSearch() {
        // Search bar logic (debounced)
        binding.editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchHandler.removeCallbacks(searchRunnable);
            }
            @Override public void afterTextChanged(Editable s) {
                searchRunnable = () -> fetchRemittances();
                searchHandler.postDelayed(searchRunnable, 300);
            }
        });

        // Dropdown listeners
        binding.spinnerMonth.setOnItemClickListener((parent, view, position, id) -> fetchRemittances());
        binding.spinnerYear.setOnItemClickListener((parent, view, position, id) -> fetchRemittances());

        // Add a click listener to the "ADD" button
        binding.buttonAdd.setOnClickListener(v -> {
            // Create an instance of your dialog fragment
            AddRemittanceFragment dialogFragment = new AddRemittanceFragment();
            // Show the dialog modally over the current screen
            dialogFragment.show(getParentFragmentManager(), "AddRemittanceDialog");
        });


    }

    private void fetchRemittances() {
        // Your existing fetchRemittances logic (this is correct)
        if (remittanceType == null) return;
        if (currentApiCall != null && currentApiCall.isExecuted()) {
            currentApiCall.cancel();
        }
        String searchTerm = binding.editTextSearch.getText().toString();
        String month = null;
        String selectedMonth = binding.spinnerMonth.getText().toString();
        if (!selectedMonth.equals("All Months") && !selectedMonth.isEmpty()) {
            List<String> monthNames = Arrays.asList(getResources().getStringArray(R.array.months_array));
            int monthIndex = monthNames.indexOf(selectedMonth);
            if (monthIndex > 0) {
                month = String.valueOf(monthIndex);
            }
        }
        String year = null;
        String selectedYear = binding.spinnerYear.getText().toString();
        if (!selectedYear.equals("All Years") && !selectedYear.isEmpty()) {
            year = selectedYear;
        }
        Log.d(TAG, "Fetching remittances with Type: " + remittanceType + ", Search: " + searchTerm + ", Month: " + month + ", Year: " + year);
        currentApiCall = RetrofitClient.getApiService().getRemittances(remittanceType, searchTerm, month, year);
        currentApiCall.enqueue(new Callback<List<Remittance>>() {
            @Override
            public void onResponse(@NonNull Call<List<Remittance>> call, @NonNull Response<List<Remittance>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateList(response.body());
                } else {
                    Toast.makeText(getContext(), "Failed to fetch data. Code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<Remittance>> call, @NonNull Throwable t) {
                if(!call.isCanceled()){
                    Toast.makeText(getContext(), "Network Error", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        searchHandler.removeCallbacks(searchRunnable);
        if (currentApiCall != null) {
            currentApiCall.cancel();
        }
        binding = null;
    }
}