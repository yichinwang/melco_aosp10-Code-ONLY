/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

/**
 * Mock of Binder class from android.os SDK
 */
public class Binder implements IBinder {
    public static int getCallingPid() {
        return 1;
    }
}
