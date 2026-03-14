/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import android.annotation.NonNull;
import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.TaskStackListener;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ActivityManagerAdapter implements ICaeAdapter<IActivityManager> {

    private RemoteCallbackList<IFCAIUserDataCallback> mAidlUserDataCallbacks
            = new RemoteCallbackList<>();
    private Handler mAidlCallbacksEventsHandler = null;

    private final static ActivityManagerAdapter INSTANCE = new ActivityManagerAdapter();

    /**
     * Variable contains reference of IActivityManager.
     */
    private IActivityManager mActivityManager = null;

    /**
     * Variable stores last determined projection status
     */
    private AtomicBoolean mLastProjectionStatus = new AtomicBoolean(false);

    /**
     * Variable contains the list of package names of Activities active state of which must be detected.
     */
    private static final List<String> sTargetActivitiesList = Arrays.asList(
        "com.mitsubishielectric.ahu.appservice.showprojection"
    );

    /**
     * Implementation of android.app.ITaskStackListener to listen task stack changes from
     *      ActivityManagerService.
     */
    private final TaskStackListener mTaskStackListener = new TaskStackListener() {

        @Override
        public void onTaskStackChanged() {
            mAidlCallbacksEventsHandler.post(() -> {
                onTaskStackChangedAsync();
            });
        }

        private void onTaskStackChangedAsync() {
            try {
                boolean isProjectionActive = determineCurrentProjectionStatus();

                // process an update on the condition that the previous projection status
                // is different from the one that has been notified
                if (mLastProjectionStatus.compareAndSet(!isProjectionActive, isProjectionActive)) {
                    MLog.i(FcaUserDataServiceLog.FUNC_ID,
                            FcaUserDataServiceLog.LOG_ID_ON_PROJECTION_STATUS_CHANGED,
                            isProjectionActive ? 1 : 0);

                    // notify clients about the current projection state
                    for (int i = mAidlUserDataCallbacks.beginBroadcast() - 1; i >= 0; i--) {
                        try {
                            mAidlUserDataCallbacks.getBroadcastItem(i).
                                    onProjectionStatusChange(isProjectionActive);
                        } catch (RemoteException e) {
                            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                                    FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_TASK_STACK_CHANGED_BROADCAST);
                        }
                    }
                    mAidlUserDataCallbacks.finishBroadcast();
                }
            } catch (RemoteException e) {
                MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_TASK_STACK_CHANGED_GET_STACK_INFO);
            }
        }
    };

    private ActivityManagerAdapter() {}

    public static ActivityManagerAdapter getInstance() {
        return INSTANCE;
    }

    public void initializeCallback(Handler mAidlUserDataHandler,
            RemoteCallbackList<IFCAIUserDataCallback> fcaRemoteCbList) {
        mAidlCallbacksEventsHandler = mAidlUserDataHandler;
        mAidlUserDataCallbacks = fcaRemoteCbList;
    }

    @Override
    public boolean initializeConnection(@NonNull IActivityManager activityManager) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }
        mActivityManager = activityManager;
        boolean result = false;
        /**
         * Register a listener to monitor updates on
         * the current tasks (activities) stack.
         */
        try {
            mActivityManager.registerTaskStackListener(mTaskStackListener);

            // determine initial value of projection status
            mLastProjectionStatus.set(determineCurrentProjectionStatus());
            result = true;
        } catch (RemoteException e) {
            MLog.e(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_CREATE);
        }
        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mActivityManager.unregisterTaskStackListener(mTaskStackListener);
            } catch (RemoteException e) {
                MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_DESTROY);
            } finally {
                mActivityManager = null;
            }
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mActivityManager != null && mAidlCallbacksEventsHandler != null;
    }

    public boolean getProjectionStatus() {
        return mLastProjectionStatus.get();
    }


    // if RemoteException is thrown, a client makes decision about it by itself
    private boolean determineCurrentProjectionStatus() throws RemoteException {
        // retrieve current top activity component from ActivityManagerService
        // and determine current projection status
        ActivityManager.StackInfo focusedStackInfo = mActivityManager.getFocusedStackInfo();

        // just log warning and return false if null is obtained
        if (focusedStackInfo == null) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_FOCUSED_STACK_INFO_IS_NULL);
            return false;
        }

        if (focusedStackInfo.topActivity == null) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_FOCUSED_STACK_INFO_TOP_ACTIVITY_IS_NULL);
            return false;
        }

        return sTargetActivitiesList.contains(focusedStackInfo.topActivity.getPackageName());
    }
}
