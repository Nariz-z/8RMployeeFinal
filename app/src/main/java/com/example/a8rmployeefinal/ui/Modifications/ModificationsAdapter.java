package com.example.a8rmployeefinal.ui.Modifications;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.example.a8rmployeefinal.R;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ModificationsAdapter extends RecyclerView.Adapter<ModificationsAdapter.ModificationViewHolder> {

    private List<ModificationsLog> logList = new ArrayList<>();

    // ViewHolder class to hold the views for each item
    public static class ModificationViewHolder extends RecyclerView.ViewHolder {
        TextView textViewUser, textViewActionType, textViewTimestampDate, textViewTimestampTime, textViewDescription;

        public ModificationViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find all the TextViews from the list_item_modification.xml layout
            textViewUser = itemView.findViewById(R.id.textViewUser);
            textViewActionType = itemView.findViewById(R.id.textViewActionType);
            textViewTimestampDate = itemView.findViewById(R.id.textViewTimestampDate);
            textViewTimestampTime = itemView.findViewById(R.id.textViewTimestampTime);
            textViewDescription = itemView.findViewById(R.id.textViewDescription);
        }
    }

    @NonNull
    @Override
    public ModificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for each list item
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_modification, parent, false);
        return new ModificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ModificationViewHolder holder, int position) {
        // Get the data for the current row
        ModificationsLog currentLog = logList.get(position);

        // Set the data to the views
        holder.textViewUser.setText(currentLog.getUser());
        holder.textViewActionType.setText(currentLog.getActionType());
        holder.textViewDescription.setText(currentLog.getDescription());

        // --- Logic to split the timestamp into Date and Time ---
        String fullTimestamp = currentLog.getTimestamp();
        if (fullTimestamp != null && !fullTimestamp.isEmpty()) {
            String[] parts = fullTimestamp.split(" "); // Split by the space
            String date = parts.length > 0 ? parts[0] : "";
            String time = parts.length > 1 ? parts[1] : "";

            holder.textViewTimestampDate.setText(date);
            holder.textViewTimestampTime.setText(time);
        } else {
            holder.textViewTimestampDate.setText("");
            holder.textViewTimestampTime.setText("");
        }

        // --- ADD CLICK LISTENER HERE ---
        holder.itemView.setOnClickListener(v -> {
            // Convert timestamp string to milliseconds
            long timestampMillis = 0;
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss", Locale.getDefault());
                Date date = sdf.parse(fullTimestamp);
                if (date != null) {
                    timestampMillis = date.getTime();
                }
            } catch (ParseException e) {
                e.printStackTrace();
                timestampMillis = System.currentTimeMillis(); // Fallback to current time
            }

            // Create and show the dialog
            ChangelogDetailDialogFragment dialog = ChangelogDetailDialogFragment.newInstance(
                    currentLog.getUser(),
                    currentLog.getActionType(),
                    timestampMillis,
                    currentLog.getDescription()
            );

            // Show the dialog using the FragmentManager
            if (v.getContext() instanceof AppCompatActivity) {
                dialog.show(((AppCompatActivity) v.getContext()).getSupportFragmentManager(), "ChangelogDetailDialog");
            }
        });
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    // A helper method to update the data in the adapter and refresh the RecyclerView
    public void updateLogs(List<ModificationsLog> newLogList) {
        this.logList.clear();
        this.logList.addAll(newLogList);
        notifyDataSetChanged(); // This tells the RecyclerView to redraw itself
    }
}