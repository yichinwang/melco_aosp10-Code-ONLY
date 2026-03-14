///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkService.java
/// @brief   The service class
/// @details The Service for sdk call and it call LinkController.
///          The key of the projection module.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-01
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-01                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice;

import android.app.Service;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.content.ActivityNotFoundException;
import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.os.RemoteException;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.Message;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.Gravity;
import android.widget.Toast;
import android.content.BroadcastReceiver;
import android.os.Process;
import android.os.HandlerThread;
import android.content.ServiceConnection;
import android.content.ComponentName;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerService;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.LinkCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.LinkCommand;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.CommonUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.RecentListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.FavoriteListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.ProjectionProperties;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import java.util.List;
import java.util.Locale;

/**
 * The Service for sdk call and it call LinkController.
 */

public class LinkService extends Service {

    private static final String RECEIVER_PERMISSION = "com.mitsubishielectric.ahu.fw"
            + ".ACCESS_MELCO_SERVICES";
    private static final String REBOOT_INTENT_ACTION = Const.ESM_REBOOT_ACTION_INTENT;

    private static final int INIT_CONNECTION_MANAGEMENT_SERVICE = 0;
    private static final int NOTIFY_SERVICE_START_COMPLETE = 1;
    private static final int NOTIFY_ON_APP_START = 2;
    private static final int NOTIFY_ON_APP_STOP = 3;
    private static final int NOTIFY_ON_APP_RESTART = 4;
    private static final int NOTIFY_ON_APP_RESUME = 5;
    private static final int NOTIFY_UPDATE_SYSTEM_LANGUAGE = 6;
    private static final String TAG = "SmartProjectionService";
    private static final String ESM_SERVICE = Const.ESM_SERVICE;
    private static final String CONNECTION_MANAGEMENT_SERVICE = Const.CMS_SERVICE;
    private static final String VEHICLE_POWER_SERVICE = Const.VEHICLE_POWER_SERVICE;
    private static final int RETRY_TIME = 100;
    private static final String RESET_MFI_TPYE_LOW = "MFI_RESET:low";
    private static final String RESET_MFI_TPYE_HIGH = "MFI_RESET:high";
    private static final int DELAY_TIME_500 = 500;
    private static final int INIT_STATE_DEFAULT = 0;
    private static final int INIT_STATE_START = 1;
    private static final int INIT_STATE_END = 2;

    /**
     * SystemProperties key : debug smartprojection start.
     */
    private static final String DEBUG_SMARTPROJECTION_START = "debug.smartprojection.start";
    /**
     * SystemProperties value : debug smartprojection start.
     */
    private static final String DEBUG_SMARTPROJECTION_START_YES = "yes";
    /**
     * SystemProperties value : debug smartprojection not start.
     */
    private static final String DEBUG_SMARTPROJECTION_START_NO = "no";

    private boolean mIsGetCmsFlg = false;

    private boolean mIsSystemStart = false;

    private boolean mIsServiceStart = false;

    /**
     * The vehicle power start flag.
     */
    private boolean mIsVehiclePowerStart = false;

    /**
     * The system is userdebug version.
     */
    private boolean mIsUserDebug = false;

    /**
     * The system is app stop.
     */
    private boolean mIsAppStop = false;

    /**
     * mIsVehiclePowerStart operation lock.
     */
    private Object mLock = new Object();

    /**
     * VehiclePowerServiceManager is wrapper class of VehiclePowerService..
     */
    private VehiclePowerServiceManager mVehiclePowerServiceManager = null;

    /**
     * instance of VehiclePowerService.
     */
    private IVehiclePowerService mVehiclePowerService = null;

    /** No media is currently being played. */
    public static final int MEDIA_STATE_STOPPED = 1;

    /** Media is currently playing. */
    public static final int MEDIA_STATE_PLAYING = 2;

    /** Media is paused. */
    public static final int MEDIA_STATE_PAUSED = 3;

    /**phone package name. */
    private static final String PHONE_ITEM = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Click Carlife drawer icon Broadcast Action Name.
     */
    private static final String CARLIFE_DRAWER_ICON_ACTION
            = "com.mitsubishielectric.ahu.appservice.showprojection.TOUCH_CL_ICON_ACTION";

    /**
     * Show Carlife loading Broadcast Action Name.
     */
    private static final String SHOW_CARLIFE_LOADING_ACTION
            = "com.mitsubishielectric.ahu.appservice.showprojection.START_SWITCH_TO_CL";

    /**
     * Close Carlife loading Broadcast Action Name.
     */
    private static final String CLOSE_CARLIFE_LOADING_ACTION
            = "com.mitsubishielectric.ahu.appservice.showprojection.STOP_SWITCH_TO_CL";

    /**
     * IntentFilter Action of Secondary popup.
     */
    public static final String ACTION_SECONDARY_POPUP
            = "com.mitsubishielectric.ahu.app.phone.ACTION_SECONDARY_POPUP";


    /**
     * The binder object of communication with LinkManager.
     */
    private LinkCommandBinder mLinkCommandBinder = new LinkCommandBinder();

    /**
     * HMI Callback .
     */
    private RemoteCallbackList<LinkCallback> mLinkCallbackList
            = new RemoteCallbackList<LinkCallback>();

    /**
     * The LinkController object.
     */
    private LinkController mLinkController;
    private Context mContext = null;

    private LinkReceiver mLinkReceiver;

    private int mCurrentMediaState = -1;

    private int mServiceIntializedState = INIT_STATE_DEFAULT;

    private volatile boolean mIsWaitDisconnect;

    private StartHandler mHandler = null;
    private HandlerThread mHandlerThread = null;

    /**
     * The callback of LinkController and callback LinkManager (HMI).
     */
    private HmiListener hmiListener = new HmiListener() {
        @Override
        public void notifyShowToast(DeviceMirrorDevice device, String text) {
            showToast(device, text);
        }

        @Override
        public void onStatusChanged(DeviceMirrorDevice linkDevice, DeviceMirrorConst
                .DeviceMirrorStatus linkStatus, DeviceMirrorConst.LinkErrorCode errorCode) {
            LogUtil.info(TAG, "onStatusChanged linkStatus:" + linkStatus);

            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.info(TAG, "onStatusChanged size:" + size
                                + " errorCode:" + (errorCode == null));
                        String toastText = null;
                        if (linkStatus != null) {
                            if (errorCode != null
                                && (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR
                                || linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED)) {
                                toastText = linkStatus.toString() + "\n" + errorCode.toString();
                            } else {
                                toastText = linkStatus.toString();
                            }
                        }
                        showToast(linkDevice, toastText);
                        // Make sure status of device is correct
                        if (linkDevice != null && linkStatus != null) {
                            linkDevice.setStatus(linkStatus.ordinal());
                        }
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null
                                    && errorCode != null
                                    && linkStatus != null) {
                                LogUtil.info(TAG, "onStatusChanged and onStatusChanged:");
                                linkCallback.onStatusChanged(linkDevice, linkStatus.ordinal(),
                                        errorCode.ordinal());
                            }
                        }
                    } catch (RemoteException ex) {
                        LogUtil.info(TAG, "onStatusChanged RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "onStatusChanged RemoteException: ex2");
                        }

                    }
                }
            }

        }

        @Override
        public void onVideoFocusStatusChanged(int requestType) {
            LogUtil.debug(TAG, "onVideoFocusStatusChanged requestType:" + requestType);

            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.debug(TAG, "onVideoFocusStatusChanged size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.onVideoFocusStatusChanged(requestType);
                            }
                        }
                    } catch (RemoteException ex) {
                        LogUtil.info(TAG, "onVideoFocusStatusChanged RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "onVideoFocusStatusChanged RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void startingSwitchMode(DeviceMirrorDevice device, int mode) {
            LogUtil.debug(TAG, "startingSwitchMode mode:" + mode);

            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.debug(TAG, "startingSwitchMode size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.startingSwitchMode(device, mode);
                            }
                        }
                    } catch (RemoteException ex) {
                        LogUtil.info(TAG, "startingSwitchMode RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "startingSwitchMode RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void roleSwitchFinished(DeviceMirrorDevice device, boolean result) {
            LogUtil.debug(TAG, "roleSwitchFinished result:" + result);

            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.debug(TAG, "roleSwitchFinished size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.roleSwitchFinished(device, result);
                            }
                        }
                    } catch (RemoteException ex) {
                        LogUtil.info(TAG, "roleSwitchFinished RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "roleSwitchFinished RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void startingResetUsbBus(DeviceMirrorDevice device) {
            LogUtil.debug(TAG, "startingResetUsbBus start ! ");

            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.debug(TAG, "startingResetUsbBus size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.startingResetUsbBus(device);
                            }
                        }
                    } catch (RemoteException ex) {
                        LogUtil.info(TAG, "startingResetUsbBus RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "startingResetUsbBus RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void resetUsbFinished(DeviceMirrorDevice device) {
            LogUtil.debug(TAG, "resetUsbFinished start ! ");

            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.debug(TAG, "resetUsbFinished size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.resetUsbFinished(device);
                            }
                        }
                    } catch (RemoteException ex) {
                        LogUtil.info(TAG, "resetUsbFinished RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "resetUsbFinished RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void notifyMediaStatusChange(ProjectionMediaStatus mediaStatus) {
            // LogUtil.debug(TAG, "notifyMediaStatusChange mediaStatus:" + mediaStatus);
            if (mediaStatus != null) {
                int state = mediaStatus.getState();
                if (mCurrentMediaState != state) {
                    LogUtil.info(TAG,"currentMediaState:" + mCurrentMediaState + " state:" + state);
                    int mode = getConnectedMode();
                    int sourceInfo = -1;
                    boolean isForce = (mCurrentMediaState == MEDIA_STATE_PLAYING);
                    if (mode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                        sourceInfo = IpcManagerConstants.MediaInfoCode.ANDROID_AUTO;
                    } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                        sourceInfo = IpcManagerConstants.MediaInfoCode.CAR_PLAY;
                        isForce = false;
                    } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                        sourceInfo = IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE;
                    }
                    ProjectionMediaMetadata mediaMetadata = LinkController
                            .getInstance().getMediaMetadata();
                    String songName = "";
                    if (mediaMetadata != null) {
                        songName = mediaMetadata.getSong();
                    }
                    LogUtil.info(TAG,"sourceInfo: " + sourceInfo + " songName:" + songName
                            + " mode:" + mode + " isForce:" + isForce);

                    if (sourceInfo != -1) {
                        notifyIpcManagerServiceAudioStatus(sourceInfo, mediaMetadata,
                            isForce, mode);
                    }
                }
                mCurrentMediaState = state;
            }

            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null && mediaStatus != null) {
                    try {
                        int state = mediaStatus.getState();
                        switch (state) {
                            case MEDIA_STATE_STOPPED:
                                state = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START
                                    .ordinal();
                                break;
                            case MEDIA_STATE_PLAYING:
                                state = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING
                                    .ordinal();
                                break;
                            case MEDIA_STATE_PAUSED:
                                state = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PAUSED
                                    .ordinal();
                                break;
                            default:
                                state = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START
                                    .ordinal();
                                break;
                        }
                        int size = mLinkCallbackList.beginBroadcast();
                        // LogUtil.debug(TAG, "notifyMediaStatusChange size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.onMusicStatusChanged(state);
                            }
                        }
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyMediaStatusChange RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "notifyMediaStatusChange RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void notifyMediaMetadataChange(ProjectionMediaMetadata mediaMetadata) {
            //LogUtil.debug(TAG, "notifyMediaMetadataChange mediaMetadata:" + mediaMetadata);
            if (mediaMetadata != null) {
                String songName = mediaMetadata.getSong();
                int mode = getConnectedMode();
                int sourceInfo = -1;
                boolean isForce = (mCurrentMediaState == MEDIA_STATE_PLAYING);
                if (mode == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                    sourceInfo = IpcManagerConstants.MediaInfoCode.ANDROID_AUTO;
                } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                    sourceInfo = IpcManagerConstants.MediaInfoCode.CAR_PLAY;
                    isForce = false;
                } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    sourceInfo = IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE;
                }
                if (sourceInfo != -1) {
                    notifyIpcManagerServiceAudioStatus(sourceInfo, mediaMetadata, isForce, mode);
                }
            }
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null && mediaMetadata != null) {
                    try {
                        MediaMetadata metadata = new MediaMetadata();
                        metadata.setSong(mediaMetadata.getSong());
                        metadata.setAlbum(mediaMetadata.getAlbum());
                        metadata.setArtist(mediaMetadata.getArtist());
                        metadata.setDurationSeconds(mediaMetadata.getDurationSeconds());
                        metadata.setArtworkPath(mediaMetadata.getArtworkPath());
                        metadata.setAlbumArt(mediaMetadata.getAlbumArt());
                        metadata.setComposer(mediaMetadata.getComposer());
                        metadata.setGenrel(mediaMetadata.getGenrel());
                        metadata.setYear(mediaMetadata.getYear());
                        metadata.setTrackNumber(mediaMetadata.getTrackNumber());
                        metadata.setTotalTracks(mediaMetadata.getTotalTracks());
                        metadata.setShuffleMode(mediaMetadata.getShuffleMode());
                        metadata.setRepeatMode(mediaMetadata.getRepeatMode());
                        int size = mLinkCallbackList.beginBroadcast();
                        // LogUtil.debug(TAG, "notifyMediaMetadataChange size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.onMediaMetadataChange(metadata);
                            }
                        }
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyMediaMetadataChange RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "notifyMediaMetadataChange RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void notifyMediaProgressChange(int progress) {
            ProjectionMediaMetadata mediaMetadata = LinkController
                    .getInstance().getMediaMetadata();
            // LogUtil.debug(TAG, "notifyMediaProgressChange progress:" + progress
            //    + mediaMetadata);
            if (mediaMetadata != null) {
                mediaMetadata.setProgress(progress);
                notifyIpcManagerServiceCurrentTime(mediaMetadata);
            }
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        // LogUtil.debug(TAG, "notifyMediaProgressChange size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.onMediaProgressChange(progress);
                            }
                        }
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyMediaProgressChange RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "notifyMediaProgressChange RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void notifyCarLifeProgressChange(int progress) {
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                //linkCallback.notifyCarLifeProgressChange(progress);
                            }
                        }
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyCarLifeProgressChange RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "notifyMediaProgressChange  RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void notifyPhoneStatusChanged(int callId, PhoneStatus status) {
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.debug(TAG, "notifyPhoneStatusChanged size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.onPhoneStatusChanged(callId, status.toNumber());
                            }
                        }
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyPhoneStatusChanged RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "notifyPhoneStatusChanged RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void notifyPhoneName(int callId, String name) {
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.debug(TAG, "notifyPhoneName size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.onNotifyPhoneName(callId, name);
                            }
                        }
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyPhoneName RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "notifyPhoneName RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void notifyPhoneNumber(int callId, String num) {
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.debug(TAG, "notifyPhoneNumber size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.onNotifyPhoneNumber(callId, num);
                            }
                        }
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyPhoneNumber RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "notifyPhoneNumber RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void notifyPhoneCallTime(int callId, long seconds) {
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.onNotifyPhoneCallTime(callId, seconds);
                            }
                        }
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyPhoneCallTime RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "notifyPhoneCallTime RemoteException: ex2");
                        }

                    }
                }
            }
        }

        @Override
        public void notifyPhoneMuteStatus(int status) {
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    try {
                        int size = mLinkCallbackList.beginBroadcast();
                        LogUtil.debug(TAG, "notifyPhoneMuteStatus size:" + size);
                        for (int i = 0; i < size; i++) {
                            LinkCallback linkCallback = mLinkCallbackList.getBroadcastItem(i);
                            if (linkCallback != null) {
                                linkCallback.onNotifyPhoneMuteStatus(status);
                            }
                        }
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyPhoneMuteStatus RemoteException:");
                        ex.printStackTrace();
                    } finally {
                        try {
                            if (mLinkCallbackList != null) {
                                mLinkCallbackList.finishBroadcast();
                            }
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "notifyPhoneMuteStatus RemoteException: ex2");
                        }

                    }
                }
            }
        }
    };

    private void updateIapServiceLanguageConfig() {
        String str = Locale.getDefault().getLanguage();
        LogUtil.info(TAG, "updateIapServiceLanguageConfig language =" + str);
        if (mLinkController != null) {
            mLinkController.notifySystemLanguageChanged(str);
        }
    }

    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                ExtSrvManager.setBinder(intent.getBundleExtra(ESM_SERVICE).getBinder(ESM_SERVICE));
                //ExtSrvManager.getInstance().addService(DeviceMirrorConst.SERVICE_NAME,
                //        mLinkCommandBinder);
                LogUtil.info(TAG, "onReceive ExtSrvManager.getInstance().addService(TAG, "
                        + "mLinkCommandBinder);");
            } catch (RuntimeException ex) {
                LogUtil.error(TAG, "onReceive()", ex);
            }
        }
    };

    private final BroadcastReceiver mSysLocaleChangedBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(Intent.ACTION_LOCALE_CHANGED)) {
                LogUtil.info(TAG, "onReceive action=" + intent.getAction());
                updateIapServiceLanguageConfig();
            }
        }
    };

    private final BroadcastReceiver cmsBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.info(TAG, "cmsBroadcastReceiver onReceive:" + intent);
            registerToCms(intent);
        }
    };

    private final BroadcastReceiver mCarlifeIconBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.info(TAG, "mCarlifeIconBroadcastReceiver onReceive:" + intent);
            DeviceMirrorDevice connectedCarlifeDevice = mLinkController.getConnectedDevice();
            LogUtil.info(TAG, "mCarlifeIconBroadcastReceiver connectedCarlifeDevice:" + connectedCarlifeDevice);
            if (connectedCarlifeDevice != null && (connectedCarlifeDevice
                    .getCurrentMode() == DeviceMirrorConst
                    .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber())) {
                mLinkController.showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
            } else {
                Intent activityIntent = new Intent();
                activityIntent.setPackage(PHONE_ITEM);
                activityIntent.setAction("ACTION_ADD_CARLIFE_SHORTCUT");
                activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try {
                    startActivity(activityIntent);
                } catch (ActivityNotFoundException exception) {
                    LogUtil.warning(TAG, "handleCarlifeIconPress ActivityNotFound");
                }
            }
        }
    };

    private final BroadcastReceiver mCarlifeLoadingBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.info(TAG, "mCarlifeLoadingBroadcastReceiver onReceive:" + intent);
            if (intent != null) {
                String action = intent.getAction();
                if (SHOW_CARLIFE_LOADING_ACTION.equals(action)) {
                    mLinkController.controlClLoadingPopup(true);
                } else if (CLOSE_CARLIFE_LOADING_ACTION.equals(action)) {
                    mLinkController.controlClLoadingPopup(false);
                }
            }
        }
    };

    /**
     *  Secondary popup Broadcast receiver.
     */
    private final BroadcastReceiver mSecondaryPopupReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.info(TAG, "mSecondaryPopupReceiver onReceive:" + intent);
            if (intent != null) {
                String action = intent.getAction();
                if (ACTION_SECONDARY_POPUP.equals(action)) {
                    mLinkController.clickSecondaryPopup();
                }
            }
        }
    };

    /**
     *  Secondary popup Broadcast receiver.
     */
    private final BroadcastReceiver mFwServiceRebootReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.info(TAG, "mFwServiceRebootReceiver onReceive:" + intent);
            if (mLinkController != null) {
                mLinkController.fwServiceReboot(intent);
            }
        }
    };

    private void registerToCms(Intent intent) {
        IBinder cmsBinder = ExtSrvManager.getInstance().getService(CONNECTION_MANAGEMENT_SERVICE);
        LogUtil.info(TAG, "registerToCms cmsBinder:" + cmsBinder);
        // Your other logic
        if (cmsBinder != null) {
            ConnectionManagementServiceManager.setBinder(cmsBinder);
            ConnectionManagementServiceManager cmm = ConnectionManagementServiceManager
                    .getInstance();
            LogUtil.info(TAG, "registerToCms cmm:" + cmm);
            cmm.registerService(Constants.InteractionServiceIdentificator
                    .DEVICE_MIRROR_MANAGER, mLinkCommandBinder);
            if (mLinkController != null) {
                mLinkController.initConnectionManagementManager(cmm);
            }
        } else {
            if (mHandler != null) {
                mHandler.sendEmptyMessageDelayed(INIT_CONNECTION_MANAGEMENT_SERVICE, RETRY_TIME);
            }
        }
    }

    @Override
    public void onCreate() {
        LogUtil.info(TAG, "LinkService OnCreate start");
        super.onCreate();
        mContext = this;
        mHandlerThread = new HandlerThread("startHandler");
        mHandlerThread.start();
        mHandler = new StartHandler(mHandlerThread.getLooper());
        ProjectionProperties.getInstance().set(DEBUG_SMARTPROJECTION_START,
            DEBUG_SMARTPROJECTION_START_YES);
        mIsVehiclePowerStart = false;
        mIsGetCmsFlg = false;
        mServiceIntializedState = INIT_STATE_DEFAULT;
        mIsSystemStart = false;
        mIsServiceStart = false;
        LogUtil.info(TAG, "LinkService OnCreate end");
    }

    /**
     * init all on service start.
     */
    private void initAll() {
        IntentFilter intentFilter = new IntentFilter(REBOOT_INTENT_ACTION);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);

        IntentFilter cmsIntentFilter = new IntentFilter(Const.CMS_RESTART_ACTION_INTENT);
        registerReceiver(cmsBroadcastReceiver, cmsIntentFilter,
                Const.ACCESS_MELCO_SERVICES, null);

        IntentFilter carlifeIconIntentFilter = new IntentFilter(CARLIFE_DRAWER_ICON_ACTION);
        registerReceiver(mCarlifeIconBroadcastReceiver, carlifeIconIntentFilter,
                Const.ACCESS_MELCO_SERVICES, null);

        IntentFilter carlifeLoadingIntentFilter = new IntentFilter();
        carlifeLoadingIntentFilter.addAction(SHOW_CARLIFE_LOADING_ACTION);
        carlifeLoadingIntentFilter.addAction(CLOSE_CARLIFE_LOADING_ACTION);
        registerReceiver(mCarlifeLoadingBroadcastReceiver, carlifeLoadingIntentFilter,
                Const.ACCESS_MELCO_SERVICES, null);

        IntentFilter secondaryPopupIntentFilter = new IntentFilter(ACTION_SECONDARY_POPUP);
        registerReceiver(mSecondaryPopupReceiver, secondaryPopupIntentFilter,
                Const.ACCESS_MELCO_SERVICES, null);

        IntentFilter fwRebootIntentFilter = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwServiceRebootReceiver, fwRebootIntentFilter,
                Const.ACCESS_MELCO_SERVICES, null);

        LogUtil.info(TAG, "LinkService initAll:" + mContext);
        init();
        IntentFilter localeIntentFilter = new IntentFilter(Intent.ACTION_LOCALE_CHANGED);
        registerReceiver(mSysLocaleChangedBroadcastReceiver, localeIntentFilter);
        if (mHandler != null) {
            mHandler.sendEmptyMessageDelayed(NOTIFY_UPDATE_SYSTEM_LANGUAGE, DELAY_TIME_500);
        }

        String buildType = android.os.Build.TYPE;
        LogUtil.info(TAG, "LinkService initAll buildType:" + buildType);
        if (buildType != null && buildType.equals("userdebug")) {
            mIsUserDebug = true;
        }
    }

    public class StartHandler extends Handler {
        public StartHandler() {
            super();
        }

        public StartHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case INIT_CONNECTION_MANAGEMENT_SERVICE:
                    initCmsManager();
                    break;
                case NOTIFY_SERVICE_START_COMPLETE:
                    initVehiclePowerServiceManager();
                    break;
                case NOTIFY_ON_APP_START:
                    LinkService.this.onAppStart();
                    break;
                case NOTIFY_ON_APP_RESTART:
                    LinkService.this.onAppRestart();
                    break;
                case NOTIFY_ON_APP_RESUME:
                    LinkService.this.onAppResume();
                    break;
                case NOTIFY_ON_APP_STOP:
                    LinkService.this.onAppStop();
                    break;
                case NOTIFY_UPDATE_SYSTEM_LANGUAGE:
                    updateIapServiceLanguageConfig();
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Initialize the launch of SmartProjection.
     */
    private void smartProjectionStart() {
        synchronized (mLock) {
            if (!mIsVehiclePowerStart) {
                mIsVehiclePowerStart = true;
                new Thread() {
                    public void run() {
                        if (mLinkController != null) {
                            LogUtil.info(TAG, "mLinkController smartProjectionStart initSystemStart ! ");
                            mLinkController.setVehiclePowerStart(mIsVehiclePowerStart);
                            if (mIsGetCmsFlg) {
                                mLinkController.initSystemStart(true);
                            } else {
                                LogUtil.info(TAG, "LinkController has not CMS, so wait CMS init!");
                            }
                            mLinkController.resetMfi(RESET_MFI_TPYE_LOW);
                        }
                    }
                }.start();
            }
        }
    }

    /**
     * Receive APP_STOP notification. Release the resources of SmartProjection.
     */
    private void onAppStop() {
        LogUtil.info(TAG, "VehiclePowerServiceManager onAppStop ! ");
        synchronized (mLock) {
            mIsVehiclePowerStart = false;
            if (mLinkController != null) {
                mLinkController.setVehiclePowerStart(mIsVehiclePowerStart);
            }
        }
        //CACDF-15484
        if (mLinkController != null) {
            List<DeviceMirrorDevice> deviceList = mLinkController.getCurrDeviceList();
            disConnectDevice(deviceList);
        } else {
            LogUtil.info(TAG, "VehiclePowerServiceManager onAppStop , mLinkController is not init");
            mIsAppStop = true;
        }
    }

    private void disConnectDevice(List<DeviceMirrorDevice> connectedDeviceList) {
        if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
            LogUtil.info(TAG,"disConnectDevice size:" + connectedDeviceList.size());
            DeviceMirrorDevice device = connectedDeviceList.remove(0);
            LogUtil.info(TAG,"disConnectDevice device:" + device);
            if (device != null) {
                int status = device.getStatus();
                if (status == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_ACTIVATING.ordinal()
                        || status == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_ACTIVATED.ordinal()
                        || status == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_AAP_FRX.ordinal()) {
                    mLinkController.disConnect(device, StatusConst.ConnectErrorCode.ON_APP_STOP);
                    waitForDeviceDisconnected(device,connectedDeviceList);
                } else if (status == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_DEACTIVATING.ordinal()) {
                    waitForDeviceDisconnected(device,connectedDeviceList);
                } else {
                    LogUtil.info(TAG,"Continue to disconnect the next device!");
                    disConnectDevice(connectedDeviceList);
                }
            }
        } else {
            LogUtil.info(TAG,"disConnectDevice finish mIsAppStop:" + mIsAppStop);
            mLinkController.resetMfi(RESET_MFI_TPYE_HIGH);
            stopProcessingComplete();
            mIsAppStop = false;
        }
    }

    private void waitForDeviceDisconnected(DeviceMirrorDevice device,
                List<DeviceMirrorDevice> connectedDeviceList) {
        mIsWaitDisconnect = true;
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (mIsWaitDisconnect) {
                    if (mLinkController != null) {
                        DeviceMirrorConst.DeviceMirrorStatus status = mLinkController
                            .getDeviceMirrorStatus(device);
                        LogUtil.info(TAG,"waitForDeviceDisconnected status:" + status);
                        if (status == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED
                            || status == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED
                            || status == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR) {
                            mIsWaitDisconnect = false;
                            disConnectDevice(connectedDeviceList);
                            break;
                        }
                    }
                    CommonUtil.sleep(com.mitsubishielectric.ahu.appservice.smartprojection
                                .projectionservice.common.Const.RETRY_DEVICE_STASUT_TIME);
                }
            }
        });
        thread.start();
    }

    private void stopProcessingComplete() {
        try {
            //  todo for change VehiclePowerServiceManager func
            mVehiclePowerServiceManager.stopCompleteApp(DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
            LogUtil.info(TAG, "VehiclePowerServiceManager stopCompleteApp : "
                    + DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
        } catch (Exception re) {
            LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
        }
    }

    /**
     * Receive APP_RESTART notification. Initialize the launch of
     * SmartProjection.
     */
    private void onAppRestart() {
        LogUtil.info(TAG, "VehiclePowerServiceManager onAppRestart ! ");
        smartProjectionStart();
        try {
            //  todo for change VehiclePowerServiceManager func
            mVehiclePowerServiceManager
                    .restartCompleteApp(DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
            LogUtil.info(TAG, "VehiclePowerServiceManager restartCompleteApp : "
                    + DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
        } catch (Exception re) {
            LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
        }
    }

    /**
     * Receive APP_RESUME notification. Initialize the launch of
     * SmartProjection.
     */
    private void onAppResume() {
        LogUtil.info(TAG, "VehiclePowerServiceManager onAppResume ! ");
        smartProjectionStart();
        try {
            //  todo for change VehiclePowerServiceManager func
            mVehiclePowerServiceManager
                    .resumeCompleteApp(DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
            LogUtil.info(TAG, "VehiclePowerServiceManager resumeCompleteApp : "
                    + DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
        } catch (Exception re) {
            LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
        }
    }

    /**
     * Receive APP_START_COLDBOOT notification. Send a start notification to the
     * VehiclePowerServiceManager and initialize the launch of SmartProjection.
     */
    private void onAppStart() {
        LogUtil.info(TAG, "VehiclePowerServiceManager onAppStart ! " + mServiceIntializedState);
        try {
            //  todo for change VehiclePowerServiceManager func
            mVehiclePowerServiceManager
                    .startComplete(DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
            LogUtil.info(TAG, "VehiclePowerServiceManager startComplete : "
                    + DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
        } catch (Exception re) {
            LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
        }
        mIsSystemStart = true;
        if (mServiceIntializedState == INIT_STATE_END) {
            smartProjectionStart();
        }
    }

    /**
     * The listener for the VehiclePowerServiceManager, because the methods are
     * oneway, you need to use Handle to send messages, not to block threads.
     */
    private IVehiclePowerServiceListener.Stub mIVehiclePowerServiceListener
            = new IVehiclePowerServiceListener.Stub() {

                @Override
                public void onAppStart() throws RemoteException {
                    LogUtil.info(TAG, "Handler --- onAppStart! ");
                    if (mHandler != null) {
                        mHandler.sendEmptyMessage(NOTIFY_ON_APP_START);
                    }
                }

                @Override
                public void onAppRestart() throws RemoteException {
                    LogUtil.info(TAG, "Handler --- onAppRestart! ");
                    if (mHandler != null) {
                        mHandler.sendEmptyMessage(NOTIFY_ON_APP_RESTART);
                    }
                }

                @Override
                public void onAppStop() throws RemoteException {
                    LogUtil.info(TAG, "Handler --- onAppStop! ");
                    if (mHandler != null) {
                        mHandler.sendEmptyMessage(NOTIFY_ON_APP_STOP);
                    }
                }

                @Override
                public void onAppResume() throws RemoteException {
                    LogUtil.info(TAG, "Handler --- onAppResume! ");
                    if (mHandler != null) {
                        mHandler.sendEmptyMessage(NOTIFY_ON_APP_RESUME);
                    }
                }
            };

    /**
     * Initialize the VehiclePowerServiceManager.
     */
    private void initVehiclePowerServiceManager() {
        IBinder binder = ExtSrvManager.getInstance().getService(VEHICLE_POWER_SERVICE);
        LogUtil.info(TAG, "VehiclePowerServiceManager iBinder : " + binder);
        if (binder != null) {
            VehiclePowerServiceManager.setBinder(binder);
            mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
            IVehiclePowerService vehiclePowerService = IVehiclePowerService
                    .Stub.asInterface(binder);
            LogUtil.info(TAG,"vehiclePowerService:" + (vehiclePowerService == null)
                + " mServiceIntializedState:" + mServiceIntializedState);
            mVehiclePowerService = vehiclePowerService;
            if (mServiceIntializedState == INIT_STATE_END) {
                if (mLinkController != null) {
                    mLinkController.setVechilePowerService(mVehiclePowerService);
                }
            }
            try {
                //  todo for change VehiclePowerServiceManager func
                mVehiclePowerServiceManager.subscribeApp(
                    mIVehiclePowerServiceListener, DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
            } catch (Exception re) {
                LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
            }
        } else {
            if (mHandler != null) {
                mHandler.sendEmptyMessageDelayed(NOTIFY_SERVICE_START_COMPLETE, RETRY_TIME);
            }
        }
    }

    /**
     * Initialize the ConnectionManagementServiceManager.
     */
    private void initCmsManager() {
        IBinder binder = ExtSrvManager.getInstance().getService(CONNECTION_MANAGEMENT_SERVICE);
        LogUtil.info(TAG, "initConnectionManagementManager iBinder : " + binder);
        // CACDF-102280， fix did not call initConnectionManagementManager when mLinkController is NULL
        if ((binder != null) && (mLinkController != null)) {
            ConnectionManagementServiceManager.setBinder(binder);
            ConnectionManagementServiceManager cmm = ConnectionManagementServiceManager
                    .getInstance();
            cmm.registerService(Constants.InteractionServiceIdentificator
                    .DEVICE_MIRROR_MANAGER, mLinkCommandBinder);
            mLinkController.initConnectionManagementManager(cmm);
            mIsGetCmsFlg = true;
            if (mIsVehiclePowerStart) {
                new Thread() {
                    public void run() {
                        if (mLinkController != null) {
                            LogUtil.info(TAG, "mLinkController initSystemStart ! ");
                            mLinkController.initSystemStart(true);
                        }
                    }
                }.start();
            } else {
                LogUtil.info(TAG,
                        "mLinkController System has not start, so wait system start !");
            }
        } else {
            if (mHandler != null) {
                mHandler.sendEmptyMessageDelayed(INIT_CONNECTION_MANAGEMENT_SERVICE, RETRY_TIME);
            }
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        LogUtil.info(TAG, "onStartCommand() " + intent
            + " mServiceIntializedState " + mServiceIntializedState
            + " mIsServiceStart:" + mIsServiceStart
            + " mIsAppStop:" + mIsAppStop);
        if (!mIsServiceStart) {
            mIsServiceStart = true;
            onServiceStart(intent);
        }
        if (mServiceIntializedState == INIT_STATE_DEFAULT) {
            mServiceIntializedState = INIT_STATE_START;
            initAll();
            if (mIsSystemStart) {
                smartProjectionStart();
            }
            if (mVehiclePowerService != null) {
                LogUtil.info(TAG, "onStartCommand() init end call setVechilePowerService");
                if (mLinkController != null) {
                    mLinkController.setVechilePowerService(mVehiclePowerService);
                }
            }
            mServiceIntializedState = INIT_STATE_END;
        }
        if (mIsAppStop) {
            LogUtil.info(TAG, "onStartCommand() init end call onAppStop");
            mIsAppStop = false;
            onAppStop();
        }
        int result = super.onStartCommand(intent, flags, startId);
        LogUtil.info(TAG, "super.onStartCommand flags : " + flags + " startId : " + startId
                + " result : " + result);
        return START_STICKY;
    }

    private void onServiceStart(Intent intent) {
        if (intent != null) {
            try {
                IBinder esmBinder = intent.getExtras().getBinder(ESM_SERVICE);
                setupExternalServices(esmBinder);
            } catch (RuntimeException ex) {
                LogUtil.error(TAG, "onStartCommand()", ex);
            }
        } else {
            ServiceConnection connection = new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    setupExternalServices(service);
                    sendRestartIntent();
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {

                }
            };
            try {
                intent = CommonUtil.buildExplicitIntentForEsm();
                boolean result = bindService(intent, connection, Context.BIND_AUTO_CREATE);
                LogUtil.info(TAG, "Esm explicit bindService return " + result);
            } catch (Exception ex) {
                LogUtil.error(TAG, "Esm bind failed!", ex);
            }
        }
    }

    private void setupExternalServices(IBinder binder) {
        try {
            ExtSrvManager.setBinder(binder);
            LogUtil.info(TAG, "setupExternalServices;");
        } catch (RuntimeException ex) {
            LogUtil.error(TAG, "onStartCommand()", ex);
        }
        initCmsManager();
        initVehiclePowerServiceManager();
        // mHandler.sendEmptyMessage(INIT_CONNECTION_MANAGEMENT_SERVICE);
        // mHandler.sendEmptyMessage(NOTIFY_SERVICE_START_COMPLETE);
    }

    @Override
    public IBinder onBind(Intent intent) {
        LogUtil.info(TAG, "onBind. mIsServiceStart:" + mIsServiceStart);
        if (!mIsServiceStart) {
            mIsServiceStart = true;
            onServiceStart(null);
        }
        return mLinkCommandBinder;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (mLinkController != null) {
            mLinkController.onConfigurationChanged();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        LogUtil.info(TAG, "onDestroy.");
        ProjectionProperties.getInstance().set(DEBUG_SMARTPROJECTION_START,
            DEBUG_SMARTPROJECTION_START_NO);
        release();
        unregisterReceiver(mExtSrvMgnBroadcastReceiver);
        unregisterReceiver(cmsBroadcastReceiver);
        unregisterReceiver(mCarlifeIconBroadcastReceiver);
        unregisterReceiver(mCarlifeLoadingBroadcastReceiver);
        unregisterReceiver(mSecondaryPopupReceiver);
    }

    /**
     * The init method of LinkService.
     */
    private void init() {
        mLinkController = LinkController.getInstance();
        mLinkController.init(mContext);
        mLinkController.registServiceHmiCallback(hmiListener);
        mLinkReceiver = new LinkReceiver(mContext);
        mLinkReceiver.registerBroadcastReceiver();
        //mLinkCallbackList = new RemoteCallbackList<LinkCallback>();
    }

    /**
     * The release method of LinkService.
     */
    private void release() {
        LogUtil.info(TAG, "release ");
        if (mHandler != null) {
            mHandler.removeMessages(INIT_CONNECTION_MANAGEMENT_SERVICE);
            mHandler.removeMessages(NOTIFY_SERVICE_START_COMPLETE);
            mHandler.removeMessages(NOTIFY_ON_APP_START);
            mHandler.removeMessages(NOTIFY_ON_APP_RESTART);
            mHandler.removeMessages(NOTIFY_ON_APP_RESUME);
            mHandler.removeMessages(NOTIFY_ON_APP_STOP);
            mHandler = null;
        }
        if (mVehiclePowerServiceManager != null) {
            try {
                //  todo for change VehiclePowerServiceManager func
                mVehiclePowerServiceManager.unsubscribe(
                    mIVehiclePowerServiceListener, DeviceMirrorConst.SMART_PROJECTION_SERVICE_NAME);
                LogUtil.info(TAG, "mVehiclePowerServiceManager.unsubscribe !");
            } catch (Exception re) {
                LogUtil.error(TAG, "VehiclePowerServiceManager unsubscribe : " + re);
            }
            mVehiclePowerServiceManager = null;
        }
        mVehiclePowerService = null;
        if (mLinkController != null) {
            mLinkController.release();
            mLinkController.deinit();
            mLinkController = null;
        }
        mLinkReceiver.unregisterBroadcastReceiver();
    }

    /**
     * The binder of communication with LinkManager.
     */
    private class LinkCommandBinder extends LinkCommand.Stub {

        @Override
        public void addLinkCallback(LinkCallback linkCallback) throws RemoteException {
            LogUtil.info(TAG, "addLinkCallback!");
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    mLinkCallbackList.register(linkCallback);
                }
            }
        }

        @Override
        public void removeLinkCallback(LinkCallback linkCallback) throws RemoteException {
            LogUtil.info(TAG, "removeLinkCallback!");
            synchronized (mLinkCallbackList) {
                if (mLinkCallbackList != null) {
                    mLinkCallbackList.unregister(linkCallback);
                }
            }
        }

        @Override
        public void carPlayInitSurface(Surface surface) throws RemoteException {
            LogUtil.info(TAG, "show -->>" + surface);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null && surface != null) {
                mLinkController.carPlayInitSurface(surface);
            }
        }

        @Override
        public void notifySurfaceDestoryed() throws RemoteException {
            LogUtil.info(TAG, "notifySurfaceDestoryed");
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.notifySurfaceDestoryed();
            }
        }

        @Override
        public void show(Surface surface, int width, int height) throws RemoteException {
            LogUtil.info(TAG, "show -->>" + surface + " width:" + width + " height:" + height);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null && surface != null) {
                mLinkController.show(surface, width, height);
            }
        }

        @Override
        public void hide() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.hide();
            }
        }

        @Override
        public int connect(DeviceMirrorDevice linkDevice, boolean isNewDevice)
                throws RemoteException {
            int state = 0;
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return state;
            }
            if (mLinkController != null && linkDevice != null) {
                state = mLinkController.connect(linkDevice, isNewDevice);
            }
            return state;
        }

        @Override
        public int disConnect(DeviceMirrorDevice linkDevice) throws RemoteException {
            int state = 0;
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return state;
            }
            if (mLinkController != null && linkDevice != null) {
                state = mLinkController.disConnect(linkDevice, StatusConst.ConnectErrorCode.CMS_CALL_DISCONNECT);
                // LogUtil.info(TAG, "Workaround do not receive external disconnect events!");
            }
            return state;
        }

        @Override
        public void screenTouchEvent(MotionEvent event) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null && event != null) {
                mLinkController.screenTouchEvent(event);
            }
        }

        @Override
        public void hardKeyEvent(KeyEvent event) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null && event != null) {
                mLinkController.hardKeyEvent(event);
            }
        }

        @Override
        public List<DeviceMirrorDevice> getDeviceList() throws RemoteException {
            List<DeviceMirrorDevice> deviceList = null;
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return deviceList;
            }
            if (mLinkController != null) {
                deviceList = mLinkController.getDeviceList();
            }
            return deviceList;
        }

        @Override
        public int getCurrLinkMode() throws RemoteException {
            int linkMode = DeviceMirrorConst.DEFAULT_LINK_MODE;
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return linkMode;
            }
            if (mLinkController != null) {
                linkMode = mLinkController.getCurrLinkMode();
            }
            return linkMode;
        }

        @Override
        public int getLinkStatus() throws RemoteException {
            int linkStatus = DeviceMirrorConst.DEFAULT_LINK_STATUS;
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return linkStatus;
            }
            if (mLinkController != null) {
                linkStatus = mLinkController.getLinkStatus();
            }
            LogUtil.debug(TAG, "getLinkStatus:" + linkStatus);
            return linkStatus;
        }

        @Override
        public void onBluetoothDeviceAttach(BluetoothDevice device) throws RemoteException {
            if (mLinkController != null) {
                mLinkController.onBluetoothDeviceAttach(device);
            }
        }

        @Override
        public void onUsbDeviceAttach(UsbDevice device) throws RemoteException {
            if (mLinkController != null) {
                //mLinkController.onUsbDeviceAttach(device);
            }
        }

        @Override
        public void onUsbDeviceDetach(UsbDevice device) throws RemoteException {
            if (mLinkController != null) {
                //mLinkController.onUsbDeviceDetach(device);
            }
        }

        @Override
        public void onBluetoothDeviceDetach(BluetoothDevice device) throws RemoteException {
            if (mLinkController != null) {
                mLinkController.onBluetoothDeviceDetach(device);
            }
        }

        @Override
        public void notifyFirewallSettingFinished() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.notifyFirewallSettingFinished();
            }
        }

        @Override
        public void listenForWirelessDevice(DeviceMirrorDevice device, boolean isNewDevice)
                throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.listenForWirelessDevice(device, isNewDevice);
            }
        }

        @Override
        public void listenForWirelessDeviceMdReq(DeviceMirrorDevice device)
                throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.listenForWirelessDeviceMdReq(device);
            }
        }

        @Override
        public void notifyWifiConnectStatus(String mac, int status) throws RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyWifiConnectStatus(mac, status, null, -1);
            }
        }

        @Override
        public void notifyOtherBtDevicesStatus(BluetoothDevice device, int status) throws
                RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyOtherBtDevicesStatus(device, status);
            }
        }

        @Override
        public void notifyBtDeviceDeleted(BluetoothDevice device) throws RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyBtDeviceDeleted(device);
            }
        }

        @Override
        public void notifyBtVisibleStatus(int scanMode) throws RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyBtVisibleStatus(scanMode);
            }
        }

        @Override
        public void notifyPhoneCallState(boolean callstate) throws RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyPhoneCallState(callstate);
            }
        }

        @Override
        public void notifyBluetoothPairingRequest(String mac, String passKey) throws
                RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyBluetoothPairingRequest(mac, passKey);
            }
        }

        @Override
        public void notifiyBluetoothHfpConnected(BluetoothDevice device) throws RemoteException {
            if (mLinkController != null) {
                mLinkController.notifiyBluetoothHfpConnected(device);
            }
        }

        @Override
        public void notifyBtDiscoveryFinished() throws RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyBtDiscoveryFinished();
            }
        }

        @Override
        public void notifyBtDisconnected(BluetoothDevice device, int status) throws
                RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyBtDisconnected(device, status);
            }
        }

        @Override
        public String getSoftwareVersion() throws RemoteException {
            if (mLinkController != null) {
                return mLinkController.getSoftwareVersion();
            }
            return null;
        }

        @Override
        public DeviceMirrorDevice getConnectedDevice() throws RemoteException {
            if (mLinkController != null) {
                return mLinkController.getConnectedDevice();
            }
            return null;
        }

        @Override
        public DeviceMirrorDevice getConnectedDeviceDmmInner() throws RemoteException {
            if (mLinkController != null) {
                return mLinkController.getConnectedDeviceDmmInner();
            }
            return null;
        }

        @Override
        public void notifyOobPairComplete(BluetoothDevice device, int status) throws
                RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyOobPairComplete(device, status);
            }
        }

        @Override
        public void notifyWifiApInfo(WifiConfiguration wifiAp) throws RemoteException {
            if (mLinkController != null) {
                mLinkController.notifyWifiApInfo(wifiAp);
            }
        }

        @Override
        public List<DeviceMirrorDevice> getMemoryDeviceList() throws RemoteException {
            List<DeviceMirrorDevice> deviceList = null;
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return deviceList;
            }
            if (mLinkController != null) {
                deviceList = mLinkController.getMemoryDeviceList();
            }
            return deviceList;
        }

        @Override
        public void notifyBtDevicesDisconnected(String[] disconnectDevices) throws
                RemoteException {
            List<DeviceMirrorDevice> deviceList = null;
            if (mLinkController != null) {
                mLinkController.notifyBtDevicesDisconnected(disconnectDevices);
            }
        }

        @Override
        public void showMirrorHmi(int mode) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                DeviceMirrorConst.HmiLastMode lastMode = DeviceMirrorConst.HmiLastMode
                        .values()[mode];
                mLinkController.showMirrorHmi(lastMode);
            }
        }

        @Override
        public void next() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.next();
            }
        }

        @Override
        public void nextCarPlay(int press) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.nextCarPlay(press);
            }
        }

        @Override
        public void previous() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.previous();
            }
        }

        @Override
        public void previousCarPlay(int press) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.previousCarPlay(press);
            }
        }

        @Override
        public int getMusicStatus() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
            }
            if (mLinkController != null) {
                return mLinkController.getMusicStatus();
            }
            return DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
        }

        @Override
        public void hidPlay() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.hidPlay();
            }
        }

        @Override
        public void play() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.play();
            }
        }

        @Override
        public void playCarPlay(int press) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.playCarPlay(press);
            }
        }

        @Override
        public void pause() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.pause();
            }
        }

        @Override
        public void pauseCarPlay(int press) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.pauseCarPlay(press);
            }
        }

        @Override
        public void switchDevPopupAction(int press) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.switchDevPopupAction(press);
            }
        }

        @Override
        public void changeFavorite() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.changeFavorite();
            }
        }

        @Override
        public void startCpPhoneCallFromIpc(int id, int type, int row) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.startCpPhoneCallFromIpc(id, type, row);
            }
        }

        @Override
        public List<RecentListItem> getCpRecentList() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return null;
            }
            if (mLinkController != null) {
                return mLinkController.getCpRecentList();
            }
            return null;
        }

        @Override
        public List<FavoriteListItem> getCpFavoriteList() {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return null;
            }
            if (mLinkController != null) {
                return mLinkController.getCpFavoriteList();
            }
            return null;
        }

        @Override
        public void startCpPhoneCallFromWidget(int type, int row) {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.startCpPhoneCallFromWidget(type, row);
            }
        }

        @Override
        public void notifyBtSupportChange(int deviceId, int[] profileArray) {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.notifyBtSupportChange(deviceId, profileArray);
            }
        }

        @Override
        public MediaMetadata getMediaMetadata() {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return null;
            }
            MediaMetadata metadata = null;
            if (mLinkController != null) {
                ProjectionMediaMetadata mediaMetadata = mLinkController.getMediaMetadata();
                if (mediaMetadata != null) {
                    metadata = new MediaMetadata();

                    metadata.setSong(mediaMetadata.getSong());
                    metadata.setAlbum(mediaMetadata.getAlbum());
                    metadata.setArtist(mediaMetadata.getArtist());
                    metadata.setDurationSeconds(mediaMetadata.getDurationSeconds());
                    metadata.setArtworkPath(mediaMetadata.getArtworkPath());
                    metadata.setAlbumArt(mediaMetadata.getAlbumArt());
                    metadata.setComposer(mediaMetadata.getComposer());
                    metadata.setGenrel(mediaMetadata.getGenrel());
                    metadata.setYear(mediaMetadata.getYear());
                    metadata.setTrackNumber(mediaMetadata.getTrackNumber());
                    metadata.setTotalTracks(mediaMetadata.getTotalTracks());
                    metadata.setShuffleMode(mediaMetadata.getShuffleMode());
                    metadata.setRepeatMode(mediaMetadata.getRepeatMode());
                }
            }
            LogUtil.debug(TAG, "getMediaMetadata metadata :" + metadata);
            return metadata;
        }

        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android
                .os.RemoteException {
            try {
                super.onTransact(code, data, reply, flags);
            } catch (RuntimeException re) {
                re.printStackTrace();
                throw re;
            }
            return true;
        }

        @Override
        public void fastForward() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "fastForward vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.fastForward();
            }
        }

        @Override
        public void fastRewind() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "fastRewind vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.fastRewind();
            }
        }

        @Override
        public void stopFastForwardOrRewind() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "stopFastForwardOrRewind vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.stopFastForwardOrRewind();
            }
        }

        @Override
        public void changeShuffle() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "changeShuffle vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.changeShuffle();
            }
        }

        @Override
        public void changeShuffleCarPlay(int press) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "changeShuffle vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.changeShuffleCarPlay(press);
            }
        }

        @Override
        public int getShuffleMode() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "getShuffleMode vehicle power not start, so do nothing!");
                return -1;
            }
            if (mLinkController != null) {
                return mLinkController.getShuffleMode();
            }
            return -1;
        }

        @Override
        public void changeRepeat() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "changeRepeat vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.changeRepeat();
            }
        }

        @Override
        public void changeRepeatCarPlay(int press) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "changeRepeat vehicle power not start, so do nothing!");
                return;
            }
            if (mLinkController != null) {
                mLinkController.changeRepeatCarPlay(press);
            }
        }

        @Override
        public int getRepeatMode() throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "getRepeatMode vehicle power not start, so do nothing!");
                return -1;
            }
            if (mLinkController != null) {
                return mLinkController.getRepeatMode();
            }
            return -1;
        }

        @Override
        public void setPhoneHookStatus(int status) throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "setPhoneHookStatus" + status);
                mLinkController.setPhoneHookStatus(status);
            }
        }

        @Override
        public void setPhoneCallHookStatus(int status, int press) throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "setPhoneCallHookStatus" + status);
                mLinkController.setPhoneCallHookStatus(status, press);
            }
        }

        @Override
        public void setPhoneHoldStatus(int status) throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "setPhoneHoldStatus" + status);
                mLinkController.setPhoneHoldStatus(status);
            }
        }

        @Override
        public void setPhoneCallHoldStatus(int status, int press) throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "setPhoneCallHoldStatus" + status);
                mLinkController.setPhoneCallHoldStatus(status, press);
            }
        }

        @Override
        public void setPhoneMuteStatus(int status) throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "setPhoneMuteStatus" + status);
                mLinkController.setPhoneMuteStatus(status);
            }
        }

        @Override
        public void setPhoneCallMuteStatus(int status, int press) throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "setPhoneMuteStatus" + status);
                mLinkController.setPhoneCallMuteStatus(status, press);
            }
        }

        @Override
        public void swapPhone() throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "swapPhone");
                mLinkController.swapPhone();
            }
        }

        @Override
        public void mergePhone() throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "mergePhone");
                mLinkController.mergePhone();
            }
        }

        @Override
        public void dialTo(String num) throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "dialTo");
                mLinkController.dialTo(num);
            }
        }

        @Override
        public void endPhone() throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "endPhone");
                mLinkController.endPhone();
            }
        }

        @Override
        public void endPhoneCall(int press) throws RemoteException {
            if (mLinkController != null) {
                LogUtil.info(TAG, "endPhoneCall");
                mLinkController.endPhoneCall(press);
            }
        }

        @Override
        public void cancelDeviceConnection(DeviceMirrorDevice device) throws RemoteException {
            if (null != mLinkController) {
                LogUtil.info(TAG, "cancel device connection");
                mLinkController.cancelDeviceConnection(device);
            }
        }

        @Override
        public void unsubscribeHmiKeys() throws RemoteException {
            if (null != mLinkController) {
                LogUtil.info(TAG, "Unsubscribe HMI Keys.");
                mLinkController.unsubscribeHmiKeys();
            }
        }

        @Override
        public void subscribeHmiKeys() throws RemoteException {
            if (null != mLinkController) {
                LogUtil.info(TAG, "Subscribe HMI Keys.");
                mLinkController.subscribeHmiKeys();
            }
        }

        @Override
        public int changeAudioSourceTo(int mode) throws RemoteException {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "changeAudioSourceTo vehicle power not start, so do nothing!");
                return DeviceMirrorConst.RESULT_OTHER_FAILED;
            }
            if (mLinkController != null) {
                return mLinkController.changeAudioSourceTo(mode);
            }
            return DeviceMirrorConst.RESULT_OTHER_FAILED;
        }
    }

    private void sendRestartIntent() {
        LogUtil.info(TAG, "LinkService sendRestartIntent");
        Intent sendIntent = new Intent();
        sendIntent.setAction(DeviceMirrorConst.SMART_PROJECTION_RESTART_ACTION);
        sendBroadcastAsUser(sendIntent, Process.myUserHandle(), Const.ACCESS_MELCO_SERVICES);
    }


    private int getConnectedMode() {
        int mode = -1;
        if (mLinkController != null) {
            DeviceMirrorDevice connectedDevice = mLinkController.getCurrentDevice();
            if (connectedDevice != null) {
                mode = connectedDevice.getCurrentMode();
            }
        }
        return mode;
    }

    private synchronized void notifyIpcManagerServiceAudioStatus(int sourceInfo,
        ProjectionMediaMetadata mediaMetadata, boolean force, int mode) {
        LinkController.getInstance().notifyAudioStatus(sourceInfo, mediaMetadata, force, mode);
    }

    private void notifyIpcManagerServiceCurrentTime(ProjectionMediaMetadata mediaMetadata) {
        LinkController.getInstance().notifyIpcCurrentTime(mediaMetadata);
    }

    /**
     * Show toast in userdebug version only.
     * param text: toast content.
     *
     */
    private void showToast(DeviceMirrorDevice linkDevice, String text) {
        String toastText = text;
        if (mIsUserDebug) {
            // LogUtil.verbose(TAG, "showToast buildType :" + buildType);
            if (linkDevice != null && (linkDevice.isAapMode() || linkDevice.isCarPlayMode())) {
                if (linkDevice.isWireLink()) {
                    if (linkDevice.getUsbDevice() != null) {
                        toastText = linkDevice.getUsbDevice().getManufacturerName()
                            + " " + linkDevice.getUsbDevice().getProductName()
                            + "\n" + text;
                    }
                } else {
                    if (linkDevice.getBluetoothDevice() != null) {
                        toastText = linkDevice.getBluetoothDevice().getName() + "\n" + text;
                    }
                }
                showToast(toastText, Gravity.BOTTOM);
            } else if (linkDevice == null) {
                showToast(text, Gravity.BOTTOM);
            }
        }
    }

    /**
     * Show toast in userdebug version only.
     * param text: toast content.
     * param gravity: toast gravity.
     *
     */
    private void showToast(String text, int gravity) {
        LogUtil.error(TAG, "showToast() text='" + text + "', gravity=" + gravity);
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                int duration = Toast.LENGTH_SHORT;
                Toast popup = Toast.makeText(mContext, text, duration); // Toast needs context.
                popup.setGravity(gravity, 0, 0);
                popup.show();
            }
        });
    }
}
