package com.example.a8rmployeefinal.ui.Modifications;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.a8rmployeefinal.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChangelogDetailDialogFragment extends DialogFragment {

    private static final String ARG_USER = "user";
    private static final String ARG_ACTION_TYPE = "action_type";
    private static final String ARG_TIMESTAMP = "timestamp";
    private static final String ARG_DESCRIPTION = "description";

    private String user;
    private String actionType;
    private long timestamp;
    private String description;

    public static ChangelogDetailDialogFragment newInstance(
            String user,
            String actionType,
            long timestamp,
            String description
    ) {
        ChangelogDetailDialogFragment fragment = new ChangelogDetailDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USER, user);
        args.putString(ARG_ACTION_TYPE, actionType);
        args.putLong(ARG_TIMESTAMP, timestamp);
        args.putString(ARG_DESCRIPTION, description);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            user = getArguments().getString(ARG_USER, "");
            actionType = getArguments().getString(ARG_ACTION_TYPE, "");
            timestamp = getArguments().getLong(ARG_TIMESTAMP, 0);
            description = getArguments().getString(ARG_DESCRIPTION, "");
        }
        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_Material_Light_Dialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_changelog_detail_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Populate views with data
        TextView userTextView = view.findViewById(R.id.dialogTextViewUser);
        TextView actionTypeTextView = view.findViewById(R.id.dialogTextViewActionType);
        TextView descriptionTextView = view.findViewById(R.id.dialogTextViewDescription);
        TextView dateTextView = view.findViewById(R.id.dialogTextViewTimestampDate);
        TextView timeTextView = view.findViewById(R.id.dialogTextViewTimestampTime);
        Button closeButton = view.findViewById(R.id.buttonCloseDialog);

        userTextView.setText(user);
        actionTypeTextView.setText(actionType);
        descriptionTextView.setText(description);

        // Format timestamp
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault());
        Date date = new Date(timestamp);

        dateTextView.setText(dateFormat.format(date));
        timeTextView.setText(timeFormat.format(date));

        // Close button
        closeButton.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }
}

