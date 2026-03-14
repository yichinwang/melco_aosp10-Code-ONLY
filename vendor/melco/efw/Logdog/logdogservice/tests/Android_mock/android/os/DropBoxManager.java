/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import java.io.InputStream;
import java.util.List;

/**
 * Mock of DropBoxManager class from android.os SDK
 */
public class DropBoxManager {
    public static class Entry {
        public String getTag() {
            return "";
        }
        public long getTimeMillis() {
            return 0;
        }
        public InputStream getInputStream() {
            return null;
        }
        public void close() {
        }
    }

    public DropBoxManager.Entry getNextEntry(String tag, long msec) {
        if (mEntries != null) {
            if (!mEntries.isEmpty()) {
                return mEntries.remove(0);
            }
        }
        return null;
    }

    public static List<DropBoxManager.Entry> mEntries;
}
