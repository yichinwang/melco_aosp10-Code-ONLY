/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters;

import android.annotation.NonNull;
import android.app.ActivityManager;
import android.app.TaskStackListener;
import android.content.ComponentName;
import android.content.Context;
import android.os.RemoteException;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/*
 * This class is used for all operations with the system and AOSP.
 * Context is used as an external dependency for this adapter unit because it is
 * required for many operations with the system and could be managed in the same
 * way as an interface of an external dependency.
 */
public final class AospAdapter implements ICaeAdapter<Context> {

    public final static String EMPTY_STRING = "";

    // Early Loading Singletone
    private final static AospAdapter INSTANCE = new AospAdapter();

    private Context mContext = null;

    private final Set<ITopActivityChangeListener> mTopActivityChangeListeners = ConcurrentHashMap.newKeySet();
    private final TaskStackListener mTaskStackListener = new TaskStackListener() {
        @Override
        public void onTaskStackChanged() {
            String pkgName = getTopActivityPackageName();

            for (ITopActivityChangeListener listener : mTopActivityChangeListeners) {
                listener.onTopActivityChanged(pkgName);
            }
        }
    };

    private AospAdapter() { }

    public static AospAdapter getInstance() {
        return INSTANCE;
    }

    @Override
    public boolean initializeConnection(Context context) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mContext = context;
        return true;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            mContext = null;
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mContext != null;
    }

    public long getTimestamp() {
        return System.currentTimeMillis();
    }

    public String getTopActivityPackageName() {
        String packageName = EMPTY_STRING;

        try {
            ActivityManager.StackInfo focusedStackInfo
                    = ActivityManager.getService().getFocusedStackInfo();

            if (focusedStackInfo != null) {
                ComponentName topActivity = focusedStackInfo.topActivity;
                if (topActivity != null) {
                    packageName = topActivity.getPackageName();
                }
            }
        } catch (RemoteException e) {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }

        return packageName;
    }

    public synchronized void startActivityStackListener(
            @NonNull ITopActivityChangeListener callback) {
        if (mTopActivityChangeListeners.isEmpty()) {
            try {
                ActivityManager.getService().registerTaskStackListener(mTaskStackListener);
            } catch (RemoteException e) {
                MLog.e(FcaEventNotificationServiceLog.FUNC_ID,
                        FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                        Utils.getLastMethodFromThrowable(e));
            }
        }

        mTopActivityChangeListeners.add(callback);
    }

    public synchronized void stopActivityStackListener(
            @NonNull ITopActivityChangeListener callback) {
        mTopActivityChangeListeners.remove(callback);

        if (mTopActivityChangeListeners.isEmpty()) {
            try {
                ActivityManager.getService().unregisterTaskStackListener(mTaskStackListener);
            } catch (RemoteException e) {
                MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                        FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                        Utils.getLastMethodFromThrowable(e));
            }
        }
    }

    public double getPhysicalDisplaySize() {
        double diagonalInches = 0.0D;

        if (isAdapterInitialized()) {
            WindowManager wm =
                    (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
            Display display = wm.getDefaultDisplay();

            DisplayMetrics metrics = new DisplayMetrics();
            display.getRealMetrics(metrics);

            double xInches = (double) metrics.widthPixels / metrics.xdpi;
            double yInches = (double) metrics.heightPixels / metrics.ydpi;
            diagonalInches = Math.sqrt(Math.pow(xInches, 2) + Math.pow(yInches, 2));
        }

        return diagonalInches;
    }

    public interface ITopActivityChangeListener {
        void onTopActivityChanged(String topActivityPkgName);
    }
}
