
package com.revisemate;

public class ThemeManager {

    private static boolean darkMode = false;

    // Change the current theme
    public static void setDarkMode(boolean enabled) {
        darkMode = enabled;
    }

    // Check the current theme
    public static boolean isDarkMode() {
        return darkMode;
    }

    // Background colors
    public static String background() {
        return darkMode ? "#202522" : "#F5F1EB";
    }

    public static String cardBackground() {
        return darkMode ? "#2D3530" : "#FFFFFF";
    }

    // Text colors
    public static String text() {
        return darkMode ? "#F2EEE7" : "#3B302A";
    }

    public static String mutedText() {
        return darkMode ? "#B7BDB6" : "#80736A";
    }

    // Accent colors
    public static String accent() {
        return darkMode ? "#84977D" : "#9BAA91";
    }

    public static String border() {
        return darkMode ? "#465149" : "#E8E0D7";
    }

    public static String button() {
        return darkMode ? "#84977D" : "#3B302A";
    }

    public static String buttonText() {
        return darkMode ? "#202522" : "#FFFFFF";
    }
    public static String sidebarBackground() {
    return darkMode ? "#252D28" : "#E9E1D8";
}
}
