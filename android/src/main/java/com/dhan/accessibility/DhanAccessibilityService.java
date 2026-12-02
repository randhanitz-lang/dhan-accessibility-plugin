package com.dhan.accessibility;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.util.DisplayMetrics;

import java.util.ArrayList;
import java.util.List;

public class DhanAccessibilityService extends AccessibilityService {

    private static volatile DhanAccessibilityService instance;

    public interface GestureResult {
        void complete(boolean success);
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // No automatic actions or background screen collection.
    }

    @Override
    public void onInterrupt() {
        // Accessibility service interrupted by Android.
    }

    @Override
    public void onDestroy() {
        if (instance == this) instance = null;
        super.onDestroy();
    }

    public static DhanAccessibilityService getInstance() {
        return instance;
    }

    public List<String> readVisibleText() {
        List<String> result = new ArrayList<>();
        AccessibilityNodeInfo root = getRootInActiveWindow();

        if (root != null) {
            try {
                collectText(root, result);
            } finally {
                root.recycle();
            }
        }

        return result;
    }

    private void collectText(
        AccessibilityNodeInfo node,
        List<String> result
    ) {
        if (node == null || result.size() >= 150) return;

        if (node.isVisibleToUser() && !node.isPassword()) {
            CharSequence text = node.getText();
            CharSequence description = node.getContentDescription();

            addText(text, result);
            addText(description, result);
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            if (result.size() >= 150) break;
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                try {
                    collectText(child, result);
                } finally {
                    child.recycle();
                }
            }
        }
    }

    private void addText(CharSequence value, List<String> result) {
        if (value == null || result.size() >= 150) return;

        String text = value.toString().trim();

        if (!text.isEmpty() && !result.contains(text)) {
            result.add(text);
        }
    }

    public boolean clickText(String query) {
        if (query == null || query.trim().isEmpty()) return false;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return false;

        try {
            List<AccessibilityNodeInfo> matches =
                root.findAccessibilityNodeInfosByText(query);

            if (matches == null) return false;

            try {
                for (AccessibilityNodeInfo node : matches) {
                    if (node == null || node.isPassword()) continue;

                    AccessibilityNodeInfo current =
                        AccessibilityNodeInfo.obtain(node);

                    try {
                        for (int depth = 0;
                             current != null && depth < 8;
                             depth++) {

                            if (current.isClickable() && current.isEnabled()) {
                                return current.performAction(
                                    AccessibilityNodeInfo.ACTION_CLICK
                                );
                            }

                            AccessibilityNodeInfo parent = current.getParent();
                            current.recycle();
                            current = parent;
                        }
                    } finally {
                        if (current != null) current.recycle();
                    }
                }
            } finally {
                for (AccessibilityNodeInfo node : matches) {
                    if (node != null) node.recycle();
                }
            }

            return false;
        } finally {
            root.recycle();
        }
    }

    private boolean validPoint(float x, float y) {
        DisplayMetrics metrics =
            getResources().getDisplayMetrics();

        return x >= 0 && y >= 0
            && x < metrics.widthPixels
            && y < metrics.heightPixels;
    }

    public void tap(float x, float y, GestureResult callback) {
        if (!validPoint(x, y)) {
            callback.complete(false);
            return;
        }

        Path path = new Path();
        path.moveTo(x, y);

        GestureDescription gesture =
            new GestureDescription.Builder()
                .addStroke(
                    new GestureDescription.StrokeDescription(
                        path, 0, 100
                    )
                )
                .build();

        dispatchGesture(
            gesture,
            new GestureResultCallback() {
                @Override
                public void onCompleted(GestureDescription g) {
                    callback.complete(true);
                }

                @Override
                public void onCancelled(GestureDescription g) {
                    callback.complete(false);
                }
            },
            null
        );
    }

    public void swipe(
        float startX, float startY,
        float endX, float endY,
        long duration,
        GestureResult callback
    ) {
        if (!validPoint(startX, startY)
            || !validPoint(endX, endY)) {
            callback.complete(false);
            return;
        }

        long safeDuration = Math.max(100, Math.min(duration, 2000));

        Path path = new Path();
        path.moveTo(startX, startY);
        path.lineTo(endX, endY);

        GestureDescription gesture =
            new GestureDescription.Builder()
                .addStroke(
                    new GestureDescription.StrokeDescription(
                        path, 0, safeDuration
                    )
                )
                .build();

        dispatchGesture(
            gesture,
            new GestureResultCallback() {
                @Override
                public void onCompleted(GestureDescription g) {
                    callback.complete(true);
                }

                @Override
                public void onCancelled(GestureDescription g) {
                    callback.complete(false);
                }
            },
            null
        );
    }
}
