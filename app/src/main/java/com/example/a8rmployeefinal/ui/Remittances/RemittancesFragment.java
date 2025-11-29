package com.example.a8rmployeefinal.ui.Remittances;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;
import com.example.a8rmployeefinal.databinding.FragmentRemittancesBinding;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class RemittancesFragment extends Fragment {

    private FragmentRemittancesBinding binding;
    private RemittancesPagerAdapter pagerAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRemittancesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pagerAdapter = new RemittancesPagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);

        // Connect the TabLayout to the ViewPager
        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> {
                    // =======================================================
                    // THIS IS THE CORRECTED ORDER FOR THE LABELS
                    // =======================================================
                    switch (position) {
                        case 0:
                            tab.setText("Pag-IBIG");
                            break;
                        case 1:
                            tab.setText("SSS");
                            break;
                        case 2:
                            tab.setText("PhilHealth");
                            break;
                    }
                }
        ).attach();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}