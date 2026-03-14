package android.util;

import java.util.ArrayList;
import java.util.List;

public class Log {
    private static final List<String> mMessageList = new ArrayList<>();

    public static boolean isLoggable(String var0, int var1) {
        return true;
    }

    public static int d(String var0, String var1) {
        synchronized (mMessageList) {
            mMessageList.add(var1);
        }
        return 0;
    }

    public static int i(String var0, String var1) {
        synchronized (mMessageList) {
            mMessageList.add(var1);
        }
        return 0;
    }

    public static int e(String var0, String var1) {
        synchronized (mMessageList) {
            mMessageList.add(var1);
        }
        return 0;
    }

    public static int e(String var0, String var1, Throwable var2) {
        synchronized (mMessageList) {
            mMessageList.add(var1);
        }
        return 0;
    }

    public static synchronized void resetMessageList() {
        mMessageList.clear();
    }

    public static synchronized boolean checkIfMessageLogged(String message) {
        return mMessageList.contains(message);
    }

    public static synchronized String pullMessage() {
        String result = "";
        if (!mMessageList.isEmpty()) {
            result = mMessageList.get(0);
            mMessageList.remove(0);
        }
        return result;
    }
}
