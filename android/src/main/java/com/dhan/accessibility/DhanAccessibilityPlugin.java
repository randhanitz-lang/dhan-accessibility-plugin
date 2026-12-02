package com.dhan.accessibility;

import android.content.ComponentName;
import android.content.Intent;
import android.provider.Settings;
import android.text.TextUtils;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.JSObject;

@CapacitorPlugin(name = "DhanAccessibility")
public class DhanAccessibilityPlugin extends Plugin {

    @PluginMethod
    public void openAccessibilitySettings(PluginCall call) {
        Intent intent = new Intent(
            Settings.ACTION_ACCESSIBILITY_SETTINGS
        );
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(intent);
        call.resolve();
    }

    @PluginMethod
    public void getStatus(PluginCall call) {
        String enabledServices = Settings.Secure.getString(
            getContext().getContentResolver(),
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );

        ComponentName component = new ComponentName(
            getContext(),
            DhanAccessibilityService.class
        );

        String expected = component.flattenToString();

        boolean enabled = false;

        if (!TextUtils.isEmpty(enabledServices)) {
            TextUtils.SimpleStringSplitter splitter =
                new TextUtils.SimpleStringSplitter(':');

            splitter.setString(enabledServices);

            while (splitter.hasNext()) {
                if (expected.equalsIgnoreCase(splitter.next())) {
                    enabled = true;
                    break;
                }
            }
        }

        JSObject result = new JSObject();
        result.put("enabled", enabled);
        call.resolve(result);
    }

    @PluginMethod
    public void readScreen(PluginCall call) {
        DhanAccessibilityService service =
            DhanAccessibilityService.getInstance();

        if (service == null) {
            call.reject("Enable DHAN Accessibility in Android Settings first.");
            return;
        }

        JSObject result = new JSObject();
        result.put("text", new org.json.JSONArray(
            service.readVisibleText()
        ));
        call.resolve(result);
    }

    @PluginMethod
    public void clickText(PluginCall call) {
        String text = call.getString("text");

        if (text == null || text.trim().isEmpty()) {
            call.reject("A visible text label is required.");
            return;
        }

        DhanAccessibilityService service =
            DhanAccessibilityService.getInstance();

        if (service == null) {
            call.reject("Accessibility service is not enabled.");
            return;
        }

        JSObject result = new JSObject();
        result.put("clicked", service.clickText(text));
        call.resolve(result);
    }

    @PluginMethod
    public void tap(PluginCall call) {
        Double x = call.getDouble("x");
        Double y = call.getDouble("y");

        if (x == null || y == null) {
            call.reject("Both x and y coordinates are required.");
            return;
        }

        DhanAccessibilityService service =
            DhanAccessibilityService.getInstance();

        if (service == null) {
            call.reject("Accessibility service is not enabled.");
            return;
        }

        service.tap(x.floatValue(), y.floatValue(), success -> {
            JSObject result = new JSObject();
            result.put("performed", success);
            call.resolve(result);
        });
    }

    @PluginMethod
    public void swipe(PluginCall call) {
        Double sx = call.getDouble("startX");
        Double sy = call.getDouble("startY");
        Double ex = call.getDouble("endX");
        Double ey = call.getDouble("endY");

        if (sx == null || sy == null || ex == null || ey == null) {
            call.reject("All four swipe coordinates are required.");
            return;
        }

        Long duration = call.getLong("duration", 500L);

        DhanAccessibilityService service =
            DhanAccessibilityService.getInstance();

        if (service == null) {
            call.reject("Accessibility service is not enabled.");
            return;
        }

        service.swipe(
            sx.floatValue(), sy.floatValue(),
            ex.floatValue(), ey.floatValue(),
            duration == null ? 500L : duration,
            success -> {
                JSObject result = new JSObject();
                result.put("performed", success);
                call.resolve(result);
            }
        );
    }
}
