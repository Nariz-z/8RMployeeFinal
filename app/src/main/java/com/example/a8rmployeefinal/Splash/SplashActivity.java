package com.example.a8rmployeefinal.Splash;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.LinearInterpolator;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.a8rmployeefinal.Authentication.LoginActivity;
import com.example.a8rmployeefinal.Navigation.MainActivity;
import com.example.a8rmployeefinal.R;

public class SplashActivity extends AppCompatActivity {

    private Handler handler = new Handler(Looper.getMainLooper());
    private ValueAnimator gradientAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        // Start the gradient animation
        startGradientAnimation();

        // Use a Handler to delay the logic, showing the splash screen
        handler.postDelayed(() -> {
            // Stop the animation before leaving
            if (gradientAnimator != null) {
                gradientAnimator.cancel();
            }

            // Check login state
            SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);

            Intent intent;
            if (isLoggedIn) {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, 3000);
    }

    private void startGradientAnimation() {
        ConstraintLayout splashLayout = findViewById(R.id.splash_layout);

        // Define your gradient colors matching your blue, green, and yellow palette
        int[] colors1 = {0xFF1e40af, 0xFF10b981, 0xFF28a745}; // Blue to green
        int[] colors2 = {0xFF28a745, 0xFFfacc15, 0xFF10b981}; // Green to yellow to green
        int[] colors3 = {0xFF10b981, 0xFF1e40af, 0xFF0891b2}; // Green to blue to teal
        int[] colors4 = {0xFF1e40af, 0xFF0891b2, 0xFFfacc15}; // Blue to teal to yellow

        // Create gradient drawable
        GradientDrawable gradientDrawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                colors1
        );
        gradientDrawable.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        splashLayout.setBackground(gradientDrawable);

        // Create color arrays for animation
        int[][] colorSets = {colors1, colors2, colors3, colors4, colors1};

        gradientAnimator = ValueAnimator.ofFloat(0f, colorSets.length - 1);
        gradientAnimator.setDuration(6000); // 6 seconds for full cycle
        gradientAnimator.setInterpolator(new LinearInterpolator());
        gradientAnimator.setRepeatCount(ValueAnimator.INFINITE);
        gradientAnimator.setRepeatMode(ValueAnimator.RESTART);

        final ArgbEvaluator argbEvaluator = new ArgbEvaluator();

        gradientAnimator.addUpdateListener(animation -> {
            float position = (float) animation.getAnimatedValue();
            int index = (int) position;
            float fraction = position - index;

            if (index < colorSets.length - 1) {
                int[] currentColors = new int[3];
                for (int i = 0; i < 3; i++) {
                    currentColors[i] = (int) argbEvaluator.evaluate(
                            fraction,
                            colorSets[index][i],
                            colorSets[index + 1][i]
                    );
                }
                gradientDrawable.setColors(currentColors);
            }
        });

        gradientAnimator.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove any pending callbacks and stop animation
        handler.removeCallbacksAndMessages(null);
        if (gradientAnimator != null) {
            gradientAnimator.cancel();
        }
    }
}