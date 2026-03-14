/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils.leak;

import android.content.Context;
import android.os.Debug;
import android.os.SystemProperties;
import android.widget.Toast;

import com.android.systemui.util.leak.LeakDetector;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 * Dumps data to debug leaks and posts a toast.
 */
public final class MeaaLeakReporter {
    private static final String TAG = MeaaLeakReporter.class.getSimpleName();

    private static final String LEAK_DIR = "meaa_leak";
    private static final String LEAK_HPROF = "leak.hprof";
    private static final String LEAK_DUMP = "leak.dump";

    private final Context mContext;
    private final LeakDetector mLeakDetector;

    public MeaaLeakReporter(Context context, LeakDetector leakDetector) {
        mContext = context;
        mLeakDetector = leakDetector;
    }

    /**
     * Dumps data to debug leaks and posts a toast.
     * @param garbageCount - number of leaked objects
     */
    public void dumpLeak(int garbageCount) {
        try {
            File leakDir = new File(mContext.getCacheDir(), LEAK_DIR);
            leakDir.mkdir();

            File hprofFile = new File(leakDir, LEAK_HPROF);
            Debug.dumpHprofData(hprofFile.getAbsolutePath());

            File dumpFile = new File(leakDir, LEAK_DUMP);
            try (FileOutputStream fos = new FileOutputStream(dumpFile)) {
                PrintWriter w = new PrintWriter(fos);
                w.print("Build: ");
                w.println(SystemProperties.get("ro.build.description"));
                w.println();
                w.flush();
                mLeakDetector.dump(fos.getFD(), w, new String[0]);
                w.close();
            }

            Toast.makeText(mContext, String.format("Memory Leak Detected\n " +
                    "SystemUI has detected %d leaked objects.", garbageCount), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            GLog.w(TAG, "Couldn't dump heap for leak");
        }
    }
}
