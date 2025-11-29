package com.example.a8rmployeefinal.ui.Remittances;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.a8rmployeefinal.databinding.DialogRemittanceDetailsBinding;
import java.util.Locale;

public class RemittanceDetailsDialogFragment extends DialogFragment {

    private DialogRemittanceDetailsBinding binding;

    public static RemittanceDetailsDialogFragment newInstance(String empName, String remittNo, String amount, String monthYear, String status, String type) {
        RemittanceDetailsDialogFragment fragment = new RemittanceDetailsDialogFragment();
        Bundle args = new Bundle();
        args.putString("empName", empName);
        args.putString("remittNo", remittNo);
        args.putString("amount", amount);
        args.putString("monthYear", monthYear);
        args.putString("status", status);
        args.putString("type", type);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogRemittanceDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.buttonClose.setOnClickListener(v -> dismiss());

        if (getArguments() != null) {
            binding.textViewDialogEmployeeName.setText(getArguments().getString("empName"));
            binding.textViewDialogRemittanceNo.setText(getArguments().getString("type") + " #: " + getArguments().getString("remittNo"));
            binding.textViewDialogMonthYear.setText("Month & Year Covered: " + getArguments().getString("monthYear"));
            binding.textViewDialogStatus.setText("Status: " + getArguments().getString("status"));

            double amountValue = 0.0;
            try { amountValue = Double.parseDouble(getArguments().getString("amount")); } catch (Exception e) {}
            String formattedAmount = String.format(Locale.getDefault(), "Amount: ₱ %.2f", amountValue);
            binding.textViewDialogAmount.setText(formattedAmount);
        }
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
}