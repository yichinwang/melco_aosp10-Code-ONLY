/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils.leak;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;

import com.android.systemui.Dependency;
import com.android.systemui.SystemUI;
import com.android.systemui.util.leak.LeakDetector;
import com.android.systemui.util.leak.TrackedGarbage;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 * <p>
 * Suite of tools to periodically inspect the System UI heap for memory leaks
 */

public final class MeaaGarbageMonitor {
    private static final String TAG = MeaaGarbageMonitor.class.getSimpleName();

    private static final long GARBAGE_INSPECTION_INTERVAL = 5 * 60 * 1000L; // 5min
    private static final int GARBAGE_ALLOWANCE = 1;

    private final Handler mHandler;
    private TrackedGarbage mTrackedGarbage;
    private final MeaaLeakReporter mLeakReporter;

    public MeaaGarbageMonitor(Looper bgLooper, LeakDetector leakDetector,
                              MeaaLeakReporter leakReporter) {
        mHandler = bgLooper != null ? new Handler(bgLooper) : null;
        // @Check
        //mTrackedGarbage = leakDetector.getTrackedGarbage();
        mLeakReporter = leakReporter;
    }

    private void start() {
        if (mTrackedGarbage == null) {
            return;
        }

        scheduleInspectGarbage(this::inspectGarbage);
    }

    private void scheduleInspectGarbage(Runnable runnable) {
        mHandler.postAtTime(runnable, TAG, SystemClock.uptimeMillis() + GARBAGE_INSPECTION_INTERVAL);
    }

    public void forceInspectGarbage() {
        mHandler.removeCallbacksAndMessages(TAG);
        mHandler.post(this::inspectGarbage);
    }

    private void inspectGarbage() {
        GLog.d(TAG, "inspectGarbage: countOldGarbage() = " + mTrackedGarbage.countOldGarbage());
        if (mTrackedGarbage.countOldGarbage() >= GARBAGE_ALLOWANCE) {
            Runtime.getRuntime().gc();

            // Allow some time to for ReferenceQueue to catch up.
            scheduleReinspectGarbage(this::reinspectGarbageAfterGc);
        }
        scheduleInspectGarbage(this::inspectGarbage);
    }

    private void scheduleReinspectGarbage(Runnable runnable) {
        mHandler.postAtTime(runnable, TAG, SystemClock.uptimeMillis() + 100);
    }

    private void reinspectGarbageAfterGc() {
        int count = mTrackedGarbage.countOldGarbage();
        GLog.d(TAG, "reinspectGarbageAfterGc: count " + count);
        if (count >= GARBAGE_ALLOWANCE) {
            if (SystemProperties.getBoolean("debug.enable_meaa_leak_reporting", false)) {
                mLeakReporter.dumpLeak(count);
            }
        }
    }

    public static class Service extends SystemUI {

        private static final boolean ENABLED = Build.IS_DEBUGGABLE;
        private static final String FORCE_ENABLE = "sysui_force_garbage_monitor";
        private static final String MEAA_RUN_TEST_LEAK_MEMORY = "MEAA_RUN_TEST_LEAK_MEMORY";

        private MeaaGarbageMonitor mGarbageMonitor;
        private BroadcastReceiver mReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                Dependency.get(MeaaGarbageMonitor.class).forceInspectGarbage();
            }
        };

        @Override
        public void start() {
            boolean forceEnable = Settings.Secure.getInt(mContext.getContentResolver(),
                    FORCE_ENABLE, 0) != 0;
            if (!ENABLED && !forceEnable) {
                return;
            }

            mContext.registerReceiver(mReceiver, new IntentFilter(MEAA_RUN_TEST_LEAK_MEMORY));
            mGarbageMonitor = Dependency.get(MeaaGarbageMonitor.class);
            mGarbageMonitor.start();
        }
    }
}
