package com.ejemplo.tomate;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public final class TomateAccessibilityService extends AccessibilityService {
    private static volatile TomateAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    @Override
    public void onDestroy() {
        if (instance == this) instance = null;
        super.onDestroy();
    }

    static boolean performJump() {
        TomateAccessibilityService service = instance;
        return service != null && service.tapGameArea();
    }

    private boolean tapGameArea() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false;
        DisplayMetrics metrics = new DisplayMetrics();
        ((WindowManager) getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(metrics);
        Path tap = new Path();
        tap.moveTo(metrics.widthPixels * 0.5f, metrics.heightPixels * 0.62f);
        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(tap, 0, 55);
        return dispatchGesture(new GestureDescription.Builder().addStroke(stroke).build(), null, null);
    }
}
