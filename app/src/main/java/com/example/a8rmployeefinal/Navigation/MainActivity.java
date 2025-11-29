package com.example.a8rmployeefinal.Navigation;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.a8rmployeefinal.R;
import com.example.a8rmployeefinal.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflate the layout using View Binding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // --- THIS IS THE CRITICAL CODE THAT MAKES THE BUTTONS CLICKABLE ---

        // 1. Find the NavHostFragment, which manages all your other fragments.
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        // 2. Get the NavController from the NavHostFragment.
        NavController navController = navHostFragment.getNavController();

        // 3. Link the BottomNavigationView to the NavController.
        // This single line of code automatically handles all the clicks and navigation.
        NavigationUI.setupWithNavController(binding.bottomNavView, navController);
    }
}