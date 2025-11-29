package com.example.a8rmployeefinal.ui.Remittances;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.a8rmployeefinal.Model.Remittance;
import com.example.a8rmployeefinal.databinding.ListItemRemittancesBinding;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RemittanceAdapter extends RecyclerView.Adapter<RemittanceAdapter.RemittanceViewHolder> {
    private final List<Remittance> remittanceList = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Remittance remittance);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void updateList(List<Remittance> newRemittances) {
        remittanceList.clear();
        remittanceList.addAll(newRemittances);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public RemittanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new RemittanceViewHolder(ListItemRemittancesBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull RemittanceViewHolder holder, int position) {
        holder.bind(remittanceList.get(position));
    }
    @Override public int getItemCount() { return remittanceList.size(); }

    private String formatNameAsLastFirst(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return fullName;
        }

        String[] nameParts = fullName.trim().split("\\s+");

        if (nameParts.length < 2) {
            return fullName;
        }

        String lastName = nameParts[nameParts.length - 1];
        StringBuilder firstName = new StringBuilder();

        for (int i = 0; i < nameParts.length - 1; i++) {
            if (i > 0) {
                firstName.append(" ");
            }
            firstName.append(nameParts[i]);
        }

        return lastName + ", " + firstName.toString();
    }

    class RemittanceViewHolder extends RecyclerView.ViewHolder {
        private final ListItemRemittancesBinding binding;
        public RemittanceViewHolder(ListItemRemittancesBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(remittanceList.get(position));
                }
            });
        }

        public void bind(Remittance remittance) {
            String formattedName = formatNameAsLastFirst(remittance.getEmployeeName());
            binding.textViewName.setText(formattedName);
            binding.textViewStatus.setText(remittance.getStatus());
            binding.textViewMonthYear.setText(remittance.getMonthCovered());

            double amountValue = 0.0;
            try { amountValue = Double.parseDouble(remittance.getAmount()); }
            catch (Exception e) { /* Fails gracefully */ }
            String formattedAmount = String.format(Locale.getDefault(), "₱ %.2f", amountValue);
            binding.textViewAmount.setText(formattedAmount);
        }
    }
}