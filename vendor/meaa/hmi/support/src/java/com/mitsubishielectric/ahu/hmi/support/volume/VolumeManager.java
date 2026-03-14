/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.volume;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.UserHandle;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;

import com.mitsubishielectric.ahu.hmi.support.common.SLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISecondaryUserServiceProvider;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISystemUserServiceCallback;

import java.util.Arrays;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 02.07.19.
 */

final public class VolumeManager {

    private static final String TAG = VolumeManager.class.getSimpleName();

    private static final String SYSTEM_UI_PACKAGE_NAME = "com.android.systemui";
    private static final String VOLUME_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.volume.VolumeService";
    private static final String SECONDARY_USER_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.support.SecondaryUserServiceProvider";
    private static final int TRY_ON_SERVICE_CONNECTED_DELAY = 200;

    private IVolumeInterface mService;
    private ISecondaryUserServiceProvider mSecondaryUserServiceProvider;
    private ServiceConnection mConnection;
    private IVolumeCallback mCallback;
    private InternalHandler mHandler;
    private VolumeManagerListener mListener;
    private volatile boolean mIsAttached;
    private volatile boolean isConstructorFinishedWork;
    private Handler mServiceConnectionHandler = new Handler(Looper.getMainLooper());

    public VolumeManager(Context context, VolumeManagerListener listener) {
        init(listener);
        final String serviceName = isSystemUser() ? VOLUME_SERVICE_CLASS_NAME :
                SECONDARY_USER_SERVICE_CLASS_NAME;
        bind(context, new ComponentName(SYSTEM_UI_PACKAGE_NAME, serviceName));
        SLog.initLogdog(Logger.MEAA_APP_HMI_FUNCTION_ID);
        SLog.d(TAG, "constructor: " + context + " listener " + listener + this);
        isConstructorFinishedWork = true;
    }

    private void bind(Context context, ComponentName componentName) {
        Intent intent = new Intent();
        intent.setComponent(componentName);
        context.bindService(intent, mConnection, Context.BIND_AUTO_CREATE);
    }

    private void init(VolumeManagerListener listener) {
        mListener = listener;
        initConnectionListener();
        initCallback();
        initHandler(listener);
    }

    private static boolean isSystemUser() {
        return UserHandle.myUserId() == UserHandle.SYSTEM.getIdentifier();
    }

    private void initHandler(VolumeManagerListener listener) {
        mHandler = new InternalHandler();
        mHandler.setVolumeManagerListener(listener);
    }

    private void initCallback() {
        mCallback = new IVolumeCallback.Stub() {
            @Override
            public void onDropDownButtonClick() throws RemoteException {
                mHandler.obtainMessage(InternalHandler.DROP_DOWN_BUTTON_CLICK_MSG).sendToTarget();
            }

            public void onGroupChangeVolume(int volumeGroup, int volumeLevel) throws RemoteException {
                mHandler.sendMessage(InternalHandler.prepareMassage(mHandler, volumeGroup, volumeLevel));
            }
        };
    }

    private void initConnectionListener() {
        mConnection = new ServiceConnection() {
            public void onServiceConnected(ComponentName className,
                                           IBinder service) {
                tryOnServiceConnected(className, service);
            }

            public void onServiceDisconnected(ComponentName className) {
                SLog.d(TAG, "onServiceDisconnected: " + className);
                mServiceConnectionHandler.removeCallbacksAndMessages(className);
                mService = null;
                if (mListener != null) {
                    mListener.onDetachedFromService();
                }
                mIsAttached = false;
                SLog.i(TAG, "onServiceDisconnected deAttached");
            }
        };
    }

    private void rescheduleTryOnServiceConnected(ComponentName className,
                                                 IBinder service) {
        SLog.d(TAG, "rescheduleTryOnServiceConnected() ");
        mServiceConnectionHandler.postAtTime(() -> {
            tryOnServiceConnected(className, service);
        }, className, SystemClock.uptimeMillis() + TRY_ON_SERVICE_CONNECTED_DELAY);
    }

    private void tryOnServiceConnected(ComponentName className,
                                       IBinder service) {
        SLog.d(TAG, "tryOnServiceConnected() ");
        if(!isConstructorFinishedWork) {
            rescheduleTryOnServiceConnected(className, service);
            return;
        }
        SLog.d(TAG, "onServiceConnected: " + className + " " + Thread.currentThread().getName());
        if (className.getClassName().equals(VOLUME_SERVICE_CLASS_NAME)) {
            serviceReady(service);
        } else if (className.getClassName().equals(SECONDARY_USER_SERVICE_CLASS_NAME)) {
            mSecondaryUserServiceProvider = ISecondaryUserServiceProvider.Stub.asInterface(service);
            retrieveSystemVolumeService();
        } else {
            //no-op
        }
    }

    private void serviceReady(IBinder service) {
        SLog.i(TAG, "serviceReady " + service);
        mService = IVolumeInterface.Stub.asInterface(service);
        setCallback(mCallback);
        if (mListener != null) {
            SLog.i(TAG, "serviceReady mListener=" + mListener);
            mIsAttached = (mService != null);
            mListener.onAttachedToService();
        }
        SLog.i(TAG, "serviceReady mIsAttached=" + mIsAttached);
    }

    private void retrieveSystemVolumeService() {
        final ISystemUserServiceCallback serviceCallBack = new ISystemUserServiceCallback.Stub() {
            @Override
            public void onServiceUp(IBinder service, ComponentName serviceName) {
                SLog.d(TAG, "Get Service " + serviceName + " for user " + UserHandle.myUserId());
                serviceReady(service);
            }

            @Override
            public void onServiceDown(ComponentName serviceName) {
                mConnection.onServiceDisconnected(serviceName);
            }
        };
        try {
            mSecondaryUserServiceProvider.bindSystemUserService(serviceCallBack,
                    new ComponentName(SYSTEM_UI_PACKAGE_NAME, VOLUME_SERVICE_CLASS_NAME));
        } catch (RemoteException e) {
            SLog.w(TAG, "Can't get service:");
        }
    }

    private void setCallback(IVolumeCallback callback) {
        SLog.i(TAG, "setCallback: " + mService);
        if (mService != null) {
            try {
                mService.registerCallback(callback);
            } catch (RemoteException e) {
                SLog.w(TAG, "setCallback: error");
            }
        }
    }

    public boolean isAttached() {
        return mIsAttached;
    }

    public void setVolumeRange(int volumeMinValue, int volumeMaxValue) {
        try {
            SLog.i(TAG, "setVolumeRange: mService=" + mService + ", min=" + volumeMinValue + ",max=" + volumeMaxValue);
            mService.setVolumeRange(volumeMinValue, volumeMaxValue);
        } catch (RemoteException e) {
            SLog.w(TAG, "setVolumeRange: error");
        }
    }

    /**
     * Method for display single popup windows when user change volume level
     * @param group group to which belong to windows pop up
     * @param volumeLevel level of related volume group
     */
    public void showVolumePopup(EVolumeGroup group, int volumeLevel) {
        try {
            SLog.i(TAG, "showVolumePopup: mService=" + mService
                    + ",volumeLevel=" + volumeLevel
                    + ",channelGroup = " + group);
            mService.showVolumePopup(group.getGroup(), volumeLevel);
        } catch (RemoteException e) {
            SLog.w(TAG, "showVolumePopup: error");
        }
    }

    /**
     * Method for display expanded popup windows when user click on show expanded volume popup
     * @param currentVolumeGroup volume group which user change current value
     * @param volumes array of volume levels for different volume group
     * @param groups arrays of Volume group which display in expanded popup
     */
    public void showExpandedVolumePopup(EVolumeGroup currentVolumeGroup, int[] volumes,
                                        EVolumeGroup[] groups) {
        int groupIds[] = new int[groups.length];
        for (int i = 0; i < groups.length; i++) {
            groupIds[i] = groups[i].getGroup();
        }
        try {
            SLog.i(TAG, "showExpandedVolumePopup: mService=" + mService
                    + ",currentVolumeGroup=" + currentVolumeGroup
                    + ", groups:" + Arrays.toString(groups));
            mService.showExpandedVolumePopup(currentVolumeGroup.getGroup(), volumes, groupIds);
        } catch (RemoteException e) {
            SLog.w(TAG, "showExpandedVolumePopup: error");
        }
    }

    /**
     * Method for close volume popup windows
     */
    public void closeVolumePopup() {
        try {
            SLog.i(TAG, "closeVolumePopup: mService=" + mService);
            mService.closeVolumePopup();
        } catch (RemoteException e) {
            SLog.w(TAG, "closeVolumePopup: error");
        }
    }

    /**
     * Method for display single popup windows when user change volume level
     *
     * @param volumeGroup group to which belong to windows pop up
     * @param volumeLevel level of conresponding volume
     * @param channelIcon drawable resource id of corresponded volume group
     */
    @Deprecated
    public void showVolumePopup(int volumeGroup, int volumeLevel, int channelIcon) {
        if (volumeGroup < EVolumeGroup.VOLUME_GROUP_ENTERTAINMENT.getGroup()
                || volumeGroup > EVolumeGroup.VOLUME_GROUP_RINGTONE.getGroup()) {
            SLog.w(TAG, "volumeGroup is not correct: " + volumeGroup);
            return;
        }
        try {
            SLog.i(TAG, "showVolumePopup: mService=" + mService + ",volumeGroup=" + volumeGroup + ",volumeLevel=" + volumeLevel+ ",channelIcon=" + channelIcon);
            mService.showVolumePopup(volumeGroup, volumeLevel);
        } catch (RemoteException e) {
            SLog.w(TAG, "showVolumePopup: error");
        }
    }

    /**
     * Method for display expanded popup windows when user click on show
     * expanded volume popup
     *
     *
     * @param currentVolumeGroup volume group which user change current
     * @param volumes array of volume level for differnt volume group
     * @param channelIcons drawable resource ids of corresponded volume group
     */
    @Deprecated
    public void showExpandedVolumePopup(int currentVolumeGroup, int[] volumes,
                                        int[] channelIcons) {
        SLog.d(TAG, String.format("showExpandedVolumePopup: volume: {%s}; channels: {%s}",
                Arrays.toString(volumes),
                Arrays.toString(channelIcons)));
        int groupIds[] = new int[channelIcons.length];
        for (int i = 0; i < channelIcons.length; i++) {
            groupIds[i] = findGroupIdByChannelIcon(channelIcons[i]);
        }
        try {
            SLog.i(TAG, "showExpandedVolumePopup: mService=" + mService + ",currentVolumeGroup=" + currentVolumeGroup);
            mService.showExpandedVolumePopup(currentVolumeGroup, volumes, groupIds);
        } catch (RemoteException e) {
            SLog.w(TAG, "showExpandedVolumePopup: error");
        }
    }

    private int findGroupIdByChannelIcon(int channelIcon) {
        for (EVolumeGroup group : EVolumeGroup.values()) {
            if (group.getIconResourceId() == channelIcon
                    || group.getIconResourceExpandedId() == channelIcon) {
                return group.getGroup();
            }
        }
        SLog.w(TAG, "Not found id with channel icon " + channelIcon);
        return -1;
    }

    /**
     * Method for checking whether volume popup is shown,
     * expanded volume popup is shown or popup is inactive
     *
     * @return int 0 - volume popup is inactive or exception has happened
     *         int 1 - volume popup is shown
     *         int 2 - expanded volume popup is inactive
     */
    public int getVolumeBarShowState() {
        try {
            SLog.i(TAG, "getVolumeBarShowState");
            return mService.getVolumeBarShowState();
        } catch (RemoteException e) {
            SLog.w(TAG, "getVolumeBarShowState: error");
        }
        return 0;
    }

    public void onStop() {
        setCallback(null);
    }

    public interface VolumeManagerListener {
        void onAttachedToService();
        void onDetachedFromService();
        void onDropDownClick();
        void onGroupChangeVolume(int volumeGroup, int volumeLevel);
    }

    /**
     * These positions of labels are matched with AudioModeManager's constants
     * public static final int VOLUME_GROUP_ENTERTAINMENT = 0;
     * public static final int VOLUME_GROUP_NAVIGATION = 1;
     * public static final int VOLUME_GROUP_PHONE = 2;
     * public static final int VOLUME_GROUP_VR = 3;
     * public static final int VOLUME_GROUP_RINGTONE = 4
     */

    public enum EVolumeGroup {

        VOLUME_GROUP_ENTERTAINMENT(0,
                hmi.common.resources.R.drawable.ic_popup_notification_media_volume_active,
                hmi.common.resources.R.drawable.ic_popup_notification_expanded_media_volume,
                "media_volume_media_text_status_bar"),
        VOLUME_GROUP_NAVIGATION(1,
                hmi.common.resources.R.drawable.ic_popup_notification_navigation_volume_active,
                hmi.common.resources.R.drawable.ic_popup_notification_expanded_navigation_volume,
                "navigation_audio_volume_level_status_bar"),
        VOLUME_GROUP_PHONE(2,
                hmi.common.resources.R.drawable.ic_popup_notification_phone_volume_active,
                hmi.common.resources.R.drawable.ic_popup_notification_expanded_phone_volume,
                "status_bar_volume_phone_call_text"),
        VOLUME_GROUP_VR(3,
                hmi.common.resources.R.drawable.ic_popup_notification_vr_volume_active,
                hmi.common.resources.R.drawable.ic_popup_notification_expanded_vr_volume,
                "vr_audio_volume_level_status_bar"),
        VOLUME_GROUP_RINGTONE(4,
                hmi.common.resources.R.drawable.ic_popup_notification_phone_ring_volume_active,
                hmi.common.resources.R.drawable.ic_popup_notification_expanded_ring_volume,
                "status_bar_volume_phone_ring_text");

        private final int mGroup;

        private final String mLabelResourceName;
        private final int mIconResourceId;
        private final int mIconResourceExpandedId;

        EVolumeGroup(int group,
                     int iconResourceId,
                     int iconResourceExpandedId,
                     String labelResourceName) {
            mGroup = group;
            mIconResourceId = iconResourceId;
            mIconResourceExpandedId = iconResourceExpandedId;
            mLabelResourceName = labelResourceName;
        }

        public int getGroup() {
            return mGroup;
        }

        public int getIconResourceId() {
            return mIconResourceId;
        }

        public int getIconResourceExpandedId() {
            return mIconResourceExpandedId;
        }

        public String getLabelResourceName() {
            return mLabelResourceName;
        }
    }
}
