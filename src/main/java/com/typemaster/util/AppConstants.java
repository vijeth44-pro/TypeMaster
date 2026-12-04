package com.typemaster.util;

/**
 * Shared application-wide immutable constants and configuration defaults.
 * Demonstrates use of static and final keywords.
 */
public final class AppConstants {

    public static final String APP_TITLE = "TypeMaster";
    public static final String APP_SUBTITLE = "Java-Based Typing Speed Test & Performance Tracker";
    public static final String APP_VERSION = "1.0.0";

    public static final double CHARS_PER_WORD = 5.0;

    public static final int DURATION_30_SEC = 30;
    public static final int DURATION_1_MIN = 60;
    public static final int DURATION_2_MIN = 120;

    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 50;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_PASSAGE_LENGTH = 25;

    public static final int DEFAULT_WINDOW_WIDTH = 1040;
    public static final int DEFAULT_WINDOW_HEIGHT = 720;

    public static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/typemaster?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static final String DEFAULT_DB_USER = "root";
    public static final String DEFAULT_DB_PASSWORD = "";

    private AppConstants() {
        // Utility class: prevent instantiation
    }
}
