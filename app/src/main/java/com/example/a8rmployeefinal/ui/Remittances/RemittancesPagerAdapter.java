package com.example.a8rmployeefinal.ui.Remittances;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class RemittancesPagerAdapter extends FragmentStateAdapter {

    public RemittancesPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return RemittanceListFragment.newInstance("Pag-IBIG");
            case 1:
                return RemittanceListFragment.newInstance("SSS");
            case 2:
                return RemittanceListFragment.newInstance("PhilHealth");
            default:
                return RemittanceListFragment.newInstance("Pag-IBIG");
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}