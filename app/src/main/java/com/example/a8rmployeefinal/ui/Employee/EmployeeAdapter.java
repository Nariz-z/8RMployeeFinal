package com.example.a8rmployeefinal.ui.Employee;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a8rmployeefinal.Model.Employee;
import com.example.a8rmployeefinal.Navigation.EmployeeDetailsDialogFragment;
import com.example.a8rmployeefinal.api.ApiResponse;
import com.example.a8rmployeefinal.api.RetrofitClient;
import com.example.a8rmployeefinal.databinding.EmployeeListItemBinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    private final List<Employee> employeeListFull = new ArrayList<>();
    private final List<Employee> employeeListFiltered = new ArrayList<>();
    private OnItemClickListener itemClickListener;
    private OnArchiveClickListener archiveClickListener;

    public interface OnItemClickListener {
        void onItemClick(Employee employee);
    }

    public interface OnArchiveClickListener {
        void onArchiveClick(Employee employee);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setOnArchiveClickListener(OnArchiveClickListener listener) {
        this.archiveClickListener = listener;
    }

    public EmployeeAdapter() {
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        EmployeeListItemBinding binding = EmployeeListItemBinding.inflate(inflater, parent, false);
        return new EmployeeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        Employee employee = employeeListFiltered.get(position);
        holder.bind(employee);
    }

    @Override
    public int getItemCount() {
        return employeeListFiltered.size();
    }

    public void updateList(List<Employee> newEmployeeList) {
        employeeListFiltered.clear();
        employeeListFull.clear();

        // Sort the list alphabetically by last name, then first name
        List<Employee> sortedList = new ArrayList<>(newEmployeeList);
        Collections.sort(sortedList, new Comparator<Employee>() {
            @Override
            public int compare(Employee e1, Employee e2) {
                // Compare by last name first
                int lastNameComparison = e1.getLastName().compareToIgnoreCase(e2.getLastName());
                if (lastNameComparison != 0) {
                    return lastNameComparison;
                }
                // If last names are the same, compare by first name
                return e1.getFirstName().compareToIgnoreCase(e2.getFirstName());
            }
        });

        employeeListFiltered.addAll(sortedList);
        employeeListFull.addAll(sortedList);
        notifyDataSetChanged();
    }

    // --- NEW METHOD TO BE ADDED ---
    // This method removes an employee from the lists and updates the UI
    public void removeItem(Employee employee) {
        int position = employeeListFiltered.indexOf(employee);
        if (position > -1) {
            employeeListFiltered.remove(position);
            employeeListFull.remove(employee);
            notifyItemRemoved(position);
        }
    }

    public void filter(String text) {
        employeeListFiltered.clear();
        if (text.isEmpty()) {
            employeeListFiltered.addAll(employeeListFull);
        } else {
            String filterPattern = text.toLowerCase(Locale.getDefault()).trim();
            for (Employee item : employeeListFull) {
                String fullName = (item.getFirstName() + " " + item.getLastName()).toLowerCase(Locale.getDefault());
                if (fullName.contains(filterPattern)) {
                    employeeListFiltered.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    class EmployeeViewHolder extends RecyclerView.ViewHolder {
        private final EmployeeListItemBinding binding;

        public EmployeeViewHolder(EmployeeListItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // FIXED: Single click listener that prevents double dialogs
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Employee employee = employeeListFiltered.get(position);

                    // Fetch fresh employee data from server
                    String employeeId = String.valueOf(employee.getId());
                    Call<ApiResponse> call = RetrofitClient.getApiService().getEmployee(employeeId);

                    call.enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                                Employee freshEmployee = response.body().getEmployee();
                                if (freshEmployee != null) {
                                    // FIXED: Use the safe showDialog method to prevent duplicates
                                    EmployeeDetailsDialogFragment.showDialog(
                                            ((AppCompatActivity) v.getContext()).getSupportFragmentManager(),
                                            freshEmployee
                                    );
                                } else {
                                    Toast.makeText(v.getContext(), "Employee data is empty", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                String errorMsg = response.body() != null ? response.body().getMessage() : "Failed to load employee details";
                                Toast.makeText(v.getContext(), errorMsg, Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            Toast.makeText(v.getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

                    // REMOVED: This was causing the double dialog
                    // Don't call itemClickListener here as it likely creates another dialog
                    // If you need the listener for other purposes, make sure it doesn't show a dialog
                }
            });

            binding.buttonAction.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (archiveClickListener != null && position != RecyclerView.NO_POSITION) {
                    archiveClickListener.onArchiveClick(employeeListFiltered.get(position));
                }
            });
        }

        public void bind(Employee employee) {
            String fullName = employee.getLastName() + ", " + employee.getFirstName();
            binding.textViewName.setText(fullName);
            binding.textViewPosition.setText(employee.getPosition());
            binding.textViewStatus.setText(employee.getStatus());
        }
    }
}