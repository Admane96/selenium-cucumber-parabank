package com.amineadmane.parabank.config;

/**
 * Central configuration. Every value can be overridden from the command line,
 * e.g. {@code mvn test -Dbrowser=firefox -Dheadless=false -Dbase.url=http://localhost:8080/parabank}.
 */
public final class Config {

    private Config() {
    }

    public static String baseUrl() {
        String url = System.getProperty("base.url", "https://parabank.parasoft.com/parabank");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String browser() {
        return System.getProperty("browser", "chrome").toLowerCase();
    }

    public static boolean headless() {
        return Boolean.parseBoolean(System.getProperty("headless", "true"));
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(System.getProperty("timeout.seconds", "15"));
    }
}
