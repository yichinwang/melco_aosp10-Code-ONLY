package android.os;

public class Build {
    public static String TYPE = "user";

    public static synchronized void setBuildTypeDebug() {
        TYPE = "userdebug";
    }

    public static synchronized void setBuildTypeRelease() {
        TYPE = "user";
    }
}
