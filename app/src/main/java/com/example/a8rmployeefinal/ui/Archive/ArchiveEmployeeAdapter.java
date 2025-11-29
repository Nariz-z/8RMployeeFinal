package com.example.a8rmployeefinal.ui.Archive;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.a8rmployeefinal.Model.Employee;
import com.example.a8rmployeefinal.databinding.ListItemArchiveEmployeeBinding;
import java.util.ArrayList;
import java.util.List;

public class ArchiveEmployeeAdapter extends RecyclerView.Adapter<ArchiveEmployeeAdapter.ArchiveViewHolder> {

    private final List<Employee> archivedEmployeeList = new ArrayList<>();
    private OnRetrieveClickListener listener;

    public interface OnRetrieveClickListener {
        void onRetrieveClick(Employee employee);
    }

    public void setOnRetrieveClickListener(OnRetrieveClickListener listener) {
        this.listener = listener;
    }

    public void updateList(List<Employee> newArchivedList) {
        this.archivedEmployeeList.clear();
        this.archivedEmployeeList.addAll(newArchivedList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ArchiveViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ArchiveViewHolder(ListItemArchiveEmployeeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ArchiveViewHolder holder, int position) {
        holder.bind(archivedEmployeeList.get(position));
    }

    @Override
    public int getItemCount() {
        return archivedEmployeeList.size();
    }

    class ArchiveViewHolder extends RecyclerView.ViewHolder {
        private final ListItemArchiveEmployeeBinding binding;

        public ArchiveViewHolder(ListItemArchiveEmployeeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.buttonRetrieve.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onRetrieveClick(archivedEmployeeList.get(position));
                }
            });
        }

        public void bind(Employee employee) {
            String fullName = employee.getFirstName() + " " + employee.getLastName();
            binding.textViewId.setText(String.valueOf(employee.getId()));
            binding.textViewName.setText(fullName);
            binding.textViewPosition.setText(employee.getPosition());
        }
    }
}