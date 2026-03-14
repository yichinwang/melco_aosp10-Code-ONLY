/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

/**
 * Mock of Binder class from android.os SDK
 */
public class Build {
    public static class VERSION {
        public static final String RELEASE = "testrelease";
    }

    public static String getSerial() {
        return "12345";
    }
}
