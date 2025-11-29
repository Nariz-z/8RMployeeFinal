package com.example.a8rmployeefinal.ui.Dashboard;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a8rmployeefinal.databinding.FragmentDashboardBinding;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        setupObservers();
        setupChart();

        return binding.getRoot();
    }

    private void setupObservers() {
        viewModel.getDashboardData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                updateStatistics(data);
                updateChart(data.getMonthlyHires());
                updateSummary(data);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            // TODO: Show/hide loading indicator
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                // TODO: Show error message
            }
        });

        // Load data
        viewModel.loadDashboardData();
    }

    private void updateStatistics(DashboardData data) {
        binding.tvActiveCount.setText(String.valueOf(data.getActiveCount()));
        binding.tvArchivedCount.setText(String.valueOf(data.getArchivedCount()));
        binding.tvRecentHires.setText(String.valueOf(data.getRecentHires()));
        binding.tvTotalEmployees.setText(String.valueOf(data.getTotalEmployees()));
    }

    private void setupChart() {
        // Initial chart setup will be done when data is loaded
    }

    private void updateChart(List<MonthlyHire> monthlyData) {
        if (monthlyData == null || monthlyData.isEmpty()) {
            return;
        }

        ArrayList<Entry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < monthlyData.size(); i++) {
            MonthlyHire hire = monthlyData.get(i);
            entries.add(new Entry(i, hire.getCount()));
            labels.add(hire.getMonthName());
        }

        LineDataSet dataSet = new LineDataSet(entries, "Employees Hired");
        dataSet.setColor(Color.parseColor("#2563eb"));
        dataSet.setCircleColor(Color.parseColor("#2563eb"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(true);
        dataSet.setCircleHoleColor(Color.WHITE);
        dataSet.setCircleHoleRadius(2f);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#2563eb"));
        dataSet.setFillAlpha(13);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawValues(false);

        LineData lineData = new LineData(dataSet);

        binding.hiringTrendChart.setData(lineData);
        binding.hiringTrendChart.getDescription().setEnabled(false);
        binding.hiringTrendChart.getLegend().setEnabled(false);

        // X Axis
        XAxis xAxis = binding.hiringTrendChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setTextColor(Color.parseColor("#94a3b8"));
        xAxis.setTextSize(11f);
        xAxis.setGranularity(1f);

        // Left Y Axis
        binding.hiringTrendChart.getAxisLeft().setDrawGridLines(true);
        binding.hiringTrendChart.getAxisLeft().setGridColor(Color.parseColor("#f1f5f9"));
        binding.hiringTrendChart.getAxisLeft().setTextColor(Color.parseColor("#94a3b8"));
        binding.hiringTrendChart.getAxisLeft().setTextSize(11f);
        binding.hiringTrendChart.getAxisLeft().setAxisMinimum(0f);
        binding.hiringTrendChart.getAxisLeft().setGranularity(1f);

        // Right Y Axis
        binding.hiringTrendChart.getAxisRight().setEnabled(false);

        // Chart interaction
        binding.hiringTrendChart.setTouchEnabled(true);
        binding.hiringTrendChart.setDragEnabled(true);
        binding.hiringTrendChart.setScaleEnabled(false);
        binding.hiringTrendChart.animateX(1000);
        binding.hiringTrendChart.invalidate();
    }

    private void updateSummary(DashboardData data) {
        float activeRate = 0f;
        float archiveRate = 0f;
        float growthRate = 0f;

        if (data.getTotalEmployees() > 0) {
            activeRate = (float) data.getActiveCount() / data.getTotalEmployees() * 100;
            archiveRate = (float) data.getArchivedCount() / data.getTotalEmployees() * 100;
        }

        if (data.getActiveCount() > 0) {
            growthRate = (float) data.getRecentHires() / data.getActiveCount() * 100;
        }

        binding.tvActiveRate.setText(String.format(Locale.getDefault(), "%.1f%%", activeRate));
        binding.tvArchiveRate.setText(String.format(Locale.getDefault(), "%.1f%%", archiveRate));
        binding.tvGrowthRate.setText(String.format(Locale.getDefault(), "%.1f%%", growthRate));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}