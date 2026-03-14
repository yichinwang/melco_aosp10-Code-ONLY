/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// ActivityManager.java
package android.app;

import android.content.ComponentName;

import java.util.List;

public class ActivityManager {

    /**
     * Information you can retrieve about an ActivityStack in the system.
     * @hide
     */
    public static class StackInfo {
        public ComponentName topActivity;
    }

    /**
     * Returns a list of application processes that are running on the device.
     */
    public List<RunningAppProcessInfo> getRunningAppProcesses() {
        return null;
    }
    /**
     * Information you can retrieve about a running process.
     */
    public static class RunningAppProcessInfo {
        /**
         * The name of the process that this object is associated with
         */
        public String processName;

        /**
         * The pid of this process; 0 if none
         */
        public int pid;
    }

    /**
     * @hide
     */
    public static IActivityManager getService() {
        return null;
    }
}
