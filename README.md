# DHAN Accessibility Plugin

A user-controlled Android Accessibility bridge for DHAN AI QUEEN, built as a Capacitor 7 plugin.

## Implemented source capabilities

- Open Android Accessibility settings.
- Check whether the accessibility service is enabled.
- Read visible, non-password screen text when explicitly requested.
- Click a matching visible text label when explicitly requested.
- Perform requested tap and swipe gestures.

## Current development status

The TypeScript and Android Java source files are present.
TypeScript checks and builds have passed locally.

Android compilation, device installation, accessibility enablement,
and real-device testing have not yet been verified.

## Safety

- The user must enable the Android Accessibility service manually.
- The service must remain visible, user-controlled, and interruptible.
- No automatic background tapping or screen collection.
- Never bypass CAPTCHA, identity verification, anti-bot systems,
  offer tracking, or human-only task requirements.
- Screen content is not intentionally uploaded or stored by this plugin.
