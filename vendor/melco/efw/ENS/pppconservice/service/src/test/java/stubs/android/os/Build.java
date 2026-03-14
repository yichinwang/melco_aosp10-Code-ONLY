package android.os;

public class Build {
    public static String TYPE = "userdebug";

    public static void setUserdebugBuildType() {
        TYPE = "userdebug";
    }

    public static void setReleaseBuildType() {
        TYPE = "release";
    }
}
