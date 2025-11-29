package com.example.a8rmployeefinal.Navigation; // CORRECTED PACKAGE

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.example.a8rmployeefinal.R; // CORRECTED IMPORT
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SlidingIndicatorBottomNavigationView extends BottomNavigationView {

    private Drawable indicator;
    private final RectF indicatorRect = new RectF();

    private float indicatorWidth;
    private float indicatorPosition;
    private float targetPosition;

    private ValueAnimator animator;

    public SlidingIndicatorBottomNavigationView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public SlidingIndicatorBottomNavigationView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SlidingIndicatorBottomNavigationView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        indicator = ContextCompat.getDrawable(context, R.drawable.sliding_indicator_background);
        setBackground(null);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (indicator == null || indicatorWidth == 0) {
            return;
        }

        int viewHeight = getHeight();
        int itemHeight = getChildAt(0) != null ? getChildAt(0).getHeight() : viewHeight;
        float top = (viewHeight - itemHeight) / 2f;
        float bottom = (viewHeight + itemHeight) / 2f;

        indicatorRect.set(indicatorPosition, top, indicatorPosition + indicatorWidth, bottom);

        indicator.setBounds((int) indicatorRect.left, (int) indicatorRect.top, (int) indicatorRect.right, (int) indicatorRect.bottom);
        indicator.draw(canvas);
    }

    public void setIndicator(View targetView) {
        if (targetView == null) return;

        targetPosition = targetView.getLeft();
        indicatorWidth = targetView.getWidth();

        if (indicatorWidth == 0) return;

        if (animator != null && animator.isRunning()) {
            animator.cancel();
        }

        animator = ValueAnimator.ofFloat(indicatorPosition, targetPosition);
        animator.addUpdateListener(animation -> {
            indicatorPosition = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.setInterpolator(new FastOutSlowInInterpolator());
        animator.setDuration(350);
        animator.start();
    }

    public void setInitialIndicator(View targetView) {
        if (targetView == null) return;
        indicatorPosition = targetView.getLeft();
        targetPosition = indicatorPosition;
        indicatorWidth = targetView.getWidth();
        invalidate();
    }
}