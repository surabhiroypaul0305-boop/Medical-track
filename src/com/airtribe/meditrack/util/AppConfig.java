package com.airtribe.meditrack.util;

public class AppConfig {

    private static final AppConfig INSTANCE;

    // static block: runs once, when the class is first loaded (eager)
    static {
        INSTANCE = new AppConfig();
    }

    private final String appName = "MediTrack";
    private final String defaultDuration = "30 min";
    private boolean loadDataOnStart = false;

    private AppConfig() {
    }

    public static AppConfig getInstance() {
        return INSTANCE;
    }

    public String getAppName() {
        return appName;
    }

    public String getDefaultDuration() {
        return defaultDuration;
    }

    public boolean isLoadDataOnStart() {
        return loadDataOnStart;
    }

    public void setLoadDataOnStart(boolean loadDataOnStart) {
        this.loadDataOnStart = loadDataOnStart;
    }
}
