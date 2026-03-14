/*
 * Copyright (C) 2006 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package android.util;

public final class Log {

    public static final int VERBOSE = 2;

    public static final int DEBUG = 3;

    public static final int INFO = 4;

    public static final int WARN = 5;

    public static final int ERROR = 6;

    public static final int ASSERT = 7;

    private Log() {}

    public static int printMarker(String markerTAG) {
        return 0;
    }

    public static int v(String tag, String msg) {
        return 0;
    }

    public static int v(String tag, String msg, Throwable tr) {
        return 0;
    }

    public static int d(String tag, String msg) {
        msg("D", tag, msg);
        return 0;
    }

    public static int d(String tag, String msg, Throwable tr) {
        return 0;
    }

    public static int i(String tag, String msg) {
        return 0;
    }

    public static int i(String tag, String msg, Throwable tr) {
        return 0;
    }

    public static int w(String tag, String msg) {
        return 0;
    }

    public static int w(String tag, String msg, Throwable tr) {
        return 0;
    }

    public static boolean isLoggable(String tag, int level) {
        return true;
    }

    public static int w(String tag, Throwable tr) {
        return 0;
    }

    public static int e(String tag, String msg) {
        return 0;
    }

    public static int e(String tag, String msg, Throwable tr) {
        String level = "E";
        msg(level, tag, msg);
        if (tr != null) {
            msg(level, tag, "Exception: " + tr.getMessage());
        }
        return 0;
    }

    public static int wtf(String tag, String msg) {
        return 0;
    }

    public static int wtfStack(String tag, String msg) {
        return 0;
    }

    public static int wtf(String tag, Throwable tr) {
        return 0;
    }

    public static int wtf(String tag, String msg, Throwable tr) {
        return 0;
    }

    static int wtf(
            int logId, String tag, String msg, Throwable tr, boolean localStack, boolean system) {
        return 0;
    }

    public static String getStackTraceString(Throwable tr) {
        return "";
    }

    public static int println(int priority, String tag, String msg) {
        return 0;
    }

    public static int printlns(int bufID, int priority, String tag, String msg, Throwable tr) {
        return 0;
    }

    private static void msg(String level, String tag, String message) {
        System.out.println(level + "/ " + tag + ": " + message);
    }
}
