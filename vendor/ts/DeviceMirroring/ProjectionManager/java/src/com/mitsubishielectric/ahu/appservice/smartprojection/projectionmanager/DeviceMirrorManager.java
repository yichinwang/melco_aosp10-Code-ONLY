///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkManager.java
/// @brief   The class for HMI call  .
/// @details HMI call LinkManager to communicate with LinkService.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager;

import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.os.IBinder;
import android.os.RemoteException;
import android.view.MotionEvent;
import android.view.Surface;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.LinkCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.LinkCommand;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxy;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.MusicStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.RecentListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.FavoriteListItem;

import java.util.List;
import java.util.Vector;

/**
 * HMI call LinkManager to communicate with LinkService.
 */

public class DeviceMirrorManager {
    /**
     * Service name.
     */
    public static final String SERVICE_NAME = DeviceMirrorConst.SERVICE_NAME;
    private static final String TAG = DeviceMirrorManager.class.getSimpleName() + " for HMI";
    /**
     * The action of LinkService.
     */
    private static final String LINK_SERVICE_ACTION = "com.mitsubishielectric.ahu.appservice.smartprojection.action.LinkService";
    /**
     * The package name of LinkService.
     */
    private static final String LINK_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.smartprojection";

    private IpodIapManagerProxy mIPodIapManagerProxy;

    private Context mContext;

    private static IBinder mIBinder = null;
    private static DeviceMirrorManager mInstance = null;

    private LinkCommand mLinkCommand;
    private List<DeviceMirrorListener> mLinkListenerList;

    private DeviceMirrorDevice mLinkDevice;

    private List<DeviceMirrorMediaDataListener> mMediaDataListenerList;

    private List<DeviceMirrorPhoneStatusListener> mPhoneStatusListenerList;

    private Object mLock = new Object();

    private static final int PHONE_CALL_ID_ZERO = 0;
    private int mActivedPhoneId;
    private List mActivedPhoneList;

    private DeviceMirrorManager(IBinder binder) {
        mLinkListenerList = new Vector<DeviceMirrorListener>();
        mMediaDataListenerList = new Vector<DeviceMirrorMediaDataListener>();
        mPhoneStatusListenerList = new Vector<DeviceMirrorPhoneStatusListener>();
        mActivedPhoneList = new Vector<Integer>();
        setInterface(binder);
    }

    /**
     * The method of init.
     *
     * @param context
     *         Context object.
     */
    public void init(Context context) {
        this.mContext = context;
        LogUtil.info(TAG, "init " + (context != null));
        //bindService();
    }



    /**
     * The method of release.
     */
    public void release() {
        LogUtil.info(TAG, "release clean all listeners");
        synchronized (mLock) {
            if (mLinkListenerList != null) {
                mLinkListenerList.clear();
            }

            if (null != mPhoneStatusListenerList) {
                mPhoneStatusListenerList.clear();
            }

            if (null != mMediaDataListenerList) {
                mMediaDataListenerList.clear();
            }
        }
        if (mLinkCommand != null) {
            try {
                mLinkCommand.removeLinkCallback(linkCallback);
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
            mLinkCommand = null;
        }
        synchronized (DeviceMirrorManager.class) {
            mInstance = null;
        }
        //unBindService();
    }

    /**
     * Get the method of the singleton object. For thread safety, so it needs to be synchronized.
     *
     * @return DeviceMirrorManager
     */
    public static synchronized DeviceMirrorManager getInstance() {
        if (mInstance == null) {
            LogUtil.init(LogUtil.FUNC_ID_LINK_SERVICE);
            LogUtil.info(TAG, "Get DeviceMirrorManager " + (mIBinder != null));
            mInstance = new DeviceMirrorManager(mIBinder);
        }
        return mInstance;
    }


    private LinkCallback.Stub linkCallback = new LinkCallback.Stub() {
        @Override
        public void onStatusChanged(DeviceMirrorDevice linkDevice,
                                    int linkStatus, int errorCode) throws RemoteException {
            LogUtil.info(TAG, "LinkCallback --- onStatusChanged --- linkStatus " + linkStatus
                + " " + (mLinkListenerList != null ? mLinkListenerList.size() : "null"));
            synchronized (mLock) {
                mLinkDevice = linkDevice;
                if (mLinkListenerList != null) {
                    int size = mLinkListenerList.size();
                    LogUtil.info(TAG, "onStatusChanged SIZE:" + size);
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.onStatusChanged(linkDevice, linkStatus, errorCode);
                        }
                    }
                }
            }
        }

        @Override
        public void onVideoFocusStatusChanged(int requestType) throws RemoteException {
            LogUtil.info(TAG, "LinkCallback --- onVideoFocusStatusChanged " + requestType
                + " " + (mLinkListenerList != null ? mLinkListenerList.size() : "null"));
            synchronized (mLock) {
                if (mLinkListenerList != null) {
                    int size = mLinkListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.onVideoFocusStatusChanged(requestType);
                        }
                    }
                }
            }
        }

        @Override
        public void startingSwitchMode(DeviceMirrorDevice device, int mode) throws
                RemoteException {
            LogUtil.info(TAG, "LinkCallback --- startingSwitchMode " + mode
                + " " + (mLinkListenerList != null ? mLinkListenerList.size() : "null"));
            synchronized (mLock) {
                if (mLinkListenerList != null) {
                    int size = mLinkListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.startingSwitchMode(device, mode);
                        }
                    }
                }
            }
        }

        @Override
        public void roleSwitchFinished(DeviceMirrorDevice device, boolean result) throws
                RemoteException {
            LogUtil.info(TAG, "LinkCallback --- roleSwitchFinished " + result
                + " " + (mLinkListenerList != null ? mLinkListenerList.size() : "null"));
            synchronized (mLock) {
                if (mLinkListenerList != null) {
                    int size = mLinkListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.roleSwitchFinished(device, result);
                        }
                    }
                }
            }
        }

        @Override
        public void startingResetUsbBus(DeviceMirrorDevice device) throws RemoteException {
            LogUtil.info(TAG, "LinkCallback --- startingResetUsbBus "
                + (mLinkListenerList != null ? mLinkListenerList.size() : "null"));
            synchronized (mLock) {
                if (mLinkListenerList != null) {
                    int size = mLinkListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.startingResetUsbBus(device);
                        }
                    }
                }
            }
        }

        @Override
        public void resetUsbFinished(DeviceMirrorDevice device) throws RemoteException {
            LogUtil.info(TAG, "LinkCallback --- resetUsbFinished "
                + (mLinkListenerList != null ? mLinkListenerList.size() : "null"));
            synchronized (mLock) {
                if (mLinkListenerList != null) {
                    int size = mLinkListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.resetUsbFinished(device);
                        }
                    }
                }
            }
        }

        @Override
        public void onDeviceNameUpdated(DeviceMirrorDevice device) throws RemoteException {
            LogUtil.info(TAG, "LinkCallback --- onDeviceNameUpdated "
                + (mLinkListenerList != null ? mLinkListenerList.size() : "null"));
            synchronized (mLock) {
                if (mLinkListenerList != null) {
                    int size = mLinkListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.onDeviceNameUpdated(device);
                        }
                    }
                }
            }
        }

        @Override
        public void notifyCarLifeProgressChange(int progress) throws RemoteException {
            LogUtil.info(TAG, "LinkCallback --- notifyCarLifeProgressChange");
            if (mLinkListenerList != null) {
                int size = mLinkListenerList.size();
                for (int i = 0; i < size; i++) {
                    DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                    if (linkListener != null) {
                        linkListener.notifyCarLifeProgressChange(progress);
                    }
                }
            }
        }

        @Override
        public void onMusicStatusChanged(int status) throws RemoteException {
            // LogUtil.info(TAG, "LinkCallback --- ontMusicStatusChanged");
            synchronized (mLock) {
                if (mMediaDataListenerList != null) {
                    int size = mMediaDataListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorMediaDataListener linkListener = mMediaDataListenerList.get(i);
                        if (linkListener != null) {
                            MusicStatus musicStatus = MusicStatus.values()[status];
                            linkListener.onMusicStatusChanged(musicStatus);
                        }
                    }
                }
            }
        }

        @Override
        public void onMediaMetadataChange(MediaMetadata metadata) throws RemoteException {
            //LogUtil.info(TAG, "LinkCallback --- onMediaMetadataChange metadata : " + metadata
            //    + " " + (mLinkListenerList != null ? mLinkListenerList.size() : "null"));
            synchronized (mLock) {
                if (mMediaDataListenerList != null) {
                    int size = mMediaDataListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorMediaDataListener linkListener = mMediaDataListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.onMediaMetadataChange(metadata);
                        }
                    }
                }
            }
        }

        @Override
        public void onMediaProgressChange(int progress) throws RemoteException {
            // LogUtil.info(TAG, "LinkCallback --- onMediaProgressChange progress : " + progress);
            synchronized (mLock) {
                if (mMediaDataListenerList != null) {
                    int size = mMediaDataListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorMediaDataListener linkListener = mMediaDataListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.onMediaProgressChange(progress);
                        }
                    }
                }
            }
        }

        @Override
        public void onPhoneStatusChanged(int callId, int status) throws RemoteException {
            LogUtil.info(TAG, "LinkCallback --- onPhoneStatusChanged status : "
                + status + " ,callId :" + callId + ", mActivedPhoneId: " + mActivedPhoneId);
            if (mActivedPhoneList == null) {
                LogUtil.info(TAG, "mActivedPhoneList is null");
                return;
            }
            if (status == DeviceMirrorConst.PhoneStatus.CALL_ACTIVED.toNumber()) {
                if (!mActivedPhoneList.contains(callId)) {
                    mActivedPhoneList.add(callId);
                }
                mActivedPhoneId = callId;
            } else {
                mActivedPhoneList.remove((Integer)callId);

                if (callId == PHONE_CALL_ID_ZERO) {
                    mActivedPhoneId = PHONE_CALL_ID_ZERO;
                    mActivedPhoneList.clear();
                } else if (callId == mActivedPhoneId) {
                    mActivedPhoneId = PHONE_CALL_ID_ZERO;
                }
            }
            LogUtil.info(TAG, "LinkCallback --- mActivedPhoneId: " + mActivedPhoneId
                + "mActivedPhoneList.isEmpty: " + mActivedPhoneList.isEmpty());
            synchronized (mLock) {
                if (mPhoneStatusListenerList != null) {
                    int size = mPhoneStatusListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorPhoneStatusListener linkListener = mPhoneStatusListenerList.get(i);
                        if (linkListener != null) {
                            //mActivedPhoneId == callId: means the current state is actived.
                            //mActivedPhoneId == PHONE_CALL_ID_ZERO: means the current state is not actived
                            //or callid is 0(DisConnect).
                            if (mActivedPhoneId == callId || mActivedPhoneId == PHONE_CALL_ID_ZERO) {
                                if (status == DeviceMirrorConst.PhoneStatus.CALL_ENDED.toNumber()) {
                                    //No phone is currently active, need to notify disconnect.
                                    if (mActivedPhoneList.isEmpty()) {
                                        LogUtil.info(TAG, "onPhoneStatusChanged DISCONNECT");
                                        linkListener.onPhoneStatusChanged(
                                            DeviceMirrorConst.PhoneStatus.PHONE_DISCONNECTED.toNumber());
                                    }
                                } else {
                                    linkListener.onPhoneStatusChanged(status);
                                }
                            }
                            linkListener.onPhoneStatusChanged(callId, status);
                        }
                    }
                }
            }
        }

        @Override
        public void onNotifyPhoneName(int callId, String name) throws RemoteException {
            LogUtil.info(TAG, "LinkCallback --- onNotifyPhoneName name : " + name + " ,callId :"
                + callId +  "mActivedPhoneId: " + mActivedPhoneId
                + "mActivedPhoneList.isEmpty: " + mActivedPhoneList.isEmpty());
            synchronized (mLock) {
                if (mPhoneStatusListenerList != null) {
                    int size = mPhoneStatusListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorPhoneStatusListener linkListener = mPhoneStatusListenerList.get(i);
                        if (linkListener != null) {
                            //When the current phone is activated, needs to notify the name change.
                            //When the current list does not activate the phone, need to notify the name change.
                            if (mActivedPhoneId == PHONE_CALL_ID_ZERO) {
                                if (mActivedPhoneList.isEmpty()) {
                                    linkListener.onNotifyPhoneName(name);
                                }
                            } else if (mActivedPhoneId == callId) {
                                linkListener.onNotifyPhoneName(name);
                            }
                            linkListener.onNotifyPhoneName(callId, name);
                        }
                    }
                }
            }
        }

        @Override
        public void onNotifyPhoneNumber(int callId, String num) throws RemoteException {
            LogUtil.info(TAG, "LinkCallback --- onNotifyPhoneNumber num : " + num + " ,callId :" + callId);
            synchronized (mLock) {
                if (mPhoneStatusListenerList != null) {
                    int size = mPhoneStatusListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorPhoneStatusListener linkListener = mPhoneStatusListenerList.get(i);
                        if (linkListener != null) {
                            if (mActivedPhoneId == PHONE_CALL_ID_ZERO) {
                                if (mActivedPhoneList.isEmpty()) {
                                    linkListener.onNotifyPhoneNumber(num);
                                }
                            } else if (mActivedPhoneId == callId) {
                                linkListener.onNotifyPhoneNumber(num);
                            }
                            linkListener.onNotifyPhoneNumber(callId, num);
                        }
                    }
                }
            }
        }

        @Override
        public void onNotifyPhoneCallTime(int callId, long seconds) throws RemoteException {
            synchronized (mLock) {
                if (mPhoneStatusListenerList != null) {
                    int size = mPhoneStatusListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorPhoneStatusListener linkListener = mPhoneStatusListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.onNotifyPhoneCallTime(callId, seconds);
                            linkListener.onNotifyPhoneCallTime(seconds);
                        }
                    }
                }
            }
        }

        @Override
        public void onNotifyPhoneMuteStatus(int status) throws RemoteException {
            synchronized (mLock) {
                if (mPhoneStatusListenerList != null) {
                    int size = mPhoneStatusListenerList.size();
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorPhoneStatusListener linkListener = mPhoneStatusListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.onNotifyPhoneMuteStatus(status);
                        }
                    }
                }
            }
        }
    };

    /**
     * Creates interface instance.
     *
     * @param binder
     *         IBinder instance of the SmartProjectionService
     */
    private void setInterface(IBinder binder) {
        LogUtil.info(TAG, "setInterface iBinder:" + binder);
        if (binder != null) {
            mLinkCommand = LinkCommand.Stub.asInterface(binder);
            LogUtil.info(TAG, "onServiceConnected mLinkCommand:" + (mLinkCommand == null));
            if (mLinkCommand != null) {
                try {
                    mLinkCommand.addLinkCallback(linkCallback);
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    /**
     * This method set binder interface to SmartProjectionService.
     *
     * @param binder
     *         This is binder interface to SmartProjectionService.
     */
    public static void setBinder(IBinder binder) {
        // Special case: sInstance is already created, but the service restarts
        // with the new IBinder and so interface must be updated too.
        // Better put this code here instead of calling it every getInstance().
        synchronized (DeviceMirrorManager.class) {
            mIBinder = binder;
            if (mInstance != null) {
                mInstance.setInterface(mIBinder);
            }
        }
    }

    private ServiceConnection mConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mLinkCommand = LinkCommand.Stub.asInterface(service);
            LogUtil.info(TAG, "onServiceConnected mLinkCommand:" + (mLinkCommand == null));
            if (mLinkCommand != null) {
                try {
                    mLinkCommand.addLinkCallback(linkCallback);
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
            }

            /**
             * Bind service will cost time and the HMI application can not get values from manager,
             * send a callback to hmi when the service connected.
             */
            synchronized (mLock) {
                if (mLinkListenerList != null && mLinkCommand != null) {
                    int size = mLinkListenerList.size();
                    LogUtil.info(TAG, "onServiceConnected SIZE:" + size);
                    int linkStatus = DeviceMirrorConst.DEFAULT_LINK_STATUS;
                    try {
                        linkStatus = mLinkCommand.getLinkStatus();
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "onServiceConnected --- getLinkStatus RemoteException ");
                        ex.printStackTrace();
                    }
                    LogUtil.info(TAG, "onServiceConnected link status:" + linkStatus);
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.onStatusChanged(mLinkDevice, linkStatus,
                                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE.ordinal());
                        }
                    }
                }
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtil.info(TAG, "onServiceConnected onServiceDisconnected:");
            /**
             * If there is a error of bind connect, give a link status
             * callback to HMI.
             */
            synchronized (mLock) {
                if (mLinkListenerList != null) {
                    int size = mLinkListenerList.size();
                    LogUtil.info(TAG, "onServiceDisconnected SIZE:" + size);
                    for (int i = 0; i < size; i++) {
                        DeviceMirrorListener linkListener = mLinkListenerList.get(i);
                        if (linkListener != null) {
                            linkListener.onStatusChanged(mLinkDevice,
                                    DeviceMirrorConst.DeviceMirrorStatus
                                            .LINK_STATUS_DEACTIVATED.ordinal(),
                                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE.ordinal());
                        }
                    }
                }
            }

            if (mLinkCommand != null) {
                try {
                    mLinkCommand.removeLinkCallback(linkCallback);
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
            }
        }
    };

    private boolean bindService() {
        if (mContext != null) {
            Intent intent = new Intent();
            intent.setAction(LINK_SERVICE_ACTION);
            intent.setPackage(LINK_PACKAGE_NAME);
            mContext.bindService(intent, mConnection, Context.BIND_AUTO_CREATE);
            LogUtil.info(TAG, "bindService after");
        }
        return false;
    }

    /**
     * Unbind service.
     */
    private void unBindService() {
        if (mContext != null) {
            mContext.unbindService(mConnection);
        }
    }


    /**
     * The method of connect Android Auto or CarPlay.
     *
     * @param linkDevice The LinkDevice will be connected.
     * @return true:connect successfully, false:connect failed.
     */
    public boolean connect(DeviceMirrorDevice linkDevice) {
        boolean result = false;
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "connect device");
                mLinkCommand.connect(linkDevice, true);
                result = true;
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "connect device exception");
                ex.printStackTrace();
            }
        }
        return result;
    }

    /**
     * Request< Connect CarPlay/AAP/iPod over USB ( Dev:A) >
     * Request to connect CarPlay or Android Auto via USB.
     *
     * @param linkDevice
     *         The device to connect to. See [DeviceMirrorDevice] sheet for details.
     * @param mode
     *         Connection mode: For details, see DeviceMirrorConst.DeviceMirrorMode. of
     *         [eviceMirrorDevice] sheet.
     *
     * @return true:connect successfully, false:connect failed.
     */
    public boolean connect(DeviceMirrorDevice linkDevice, int mode) {
        LogUtil.info(TAG, "connect setCurrentMode " + mode);
        boolean result = false;
        if (linkDevice != null) {
            linkDevice.setCurrentMode(mode);
        }
        result = connect(linkDevice);
        return result;
    }

    /**
     * Request< Connect CarPlay/AAP/iPod over USB ( Dev:A) >
     * Request to connect CarPlay or Android Auto via USB.
     *
     * @param linkDevice
     *         The device to connect to. See [DeviceMirrorDevice] sheet for details.
     * @param mode
     *         Connection mode: For details, see DeviceMirrorConst.DeviceMirrorMode. of
     *         [eviceMirrorDevice] sheet.
     * @param isNewDevice
     *         The device is new device flag, true :is new , false : not.
     *
     * @return true:connect successfully, false:connect failed.
     */
    public boolean connect(DeviceMirrorDevice linkDevice, int mode, boolean isNewDevice) {
        LogUtil.info(TAG, "connect setCurrentMode :" + mode);
        boolean result = false;
        if (linkDevice != null) {
            linkDevice.setCurrentMode(mode);
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "connect device isNewDevice : " + isNewDevice);
                mLinkCommand.connect(linkDevice, isNewDevice);
                result = true;
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "connect device exception");
                ex.printStackTrace();
            }
        }
        return result;
    }

    /**
     * Request< Disconnect CarPlay/AAP/iPod over USB ( Dev:A) >
     * Request to disconnect with specific device.
     *
     * @param linkDevice
     *         The LinkDevice will be disconnected.
     *
     * @return true:connect successfully, false:connect failed.
     */
    public boolean disconnect(DeviceMirrorDevice linkDevice) {
        boolean result = true;
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "disconnect device");
                mLinkCommand.disConnect(linkDevice);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "disconnect device exception");
                ex.printStackTrace();
                result = false;
            }
        }
        return result;
    }


    /**
     * Register listener of DeviceMirrorManager
     * Add a listener into DeviceMirrorManager to get notify from DeviceMirrorListener
     *
     * @param listener
     *         The listener will be added.
     */
    public void registerListener(DeviceMirrorListener listener) {
        LogUtil.info(TAG, "registerListener listener: " + (listener == null));
        synchronized (mLock) {
            if (mLinkListenerList != null && listener != null
                    && !mLinkListenerList.contains(listener)) {
                mLinkListenerList.add(listener);
            }
        }
    }

    /**
     * Unregister a listener of DeviceMirrorManager
     * Delete a listener of DeviceMirrorListener
     *
     * @param listener
     *         The listener will be removed.
     */
    public void unregisterListener(DeviceMirrorListener listener) {
        LogUtil.info(TAG, "unregisterListener listener: " + (listener == null));
        synchronized (mLock) {
            if (mLinkListenerList != null && !mLinkListenerList.isEmpty()
                    && listener != null && mLinkListenerList.contains(listener)) {
                mLinkListenerList.remove(listener);
            }
        }
    }

    /**
     * return IPodMangaer object.
     *
     * @return IPodManager object.
     */
    public IpodIapManagerProxy getIPodIapManagerProxy(Context context) {
        mIPodIapManagerProxy = IpodIapManagerProxy.getInstance(context);
        return mIPodIapManagerProxy;
    }

    /**
     * Notify projection application to show view.
     *
     * @param surface use for showing the projection screen.
     * @param width   width of Surface.
     * @param height  height of Surface.
     */
    public void show(Surface surface, int width, int height) {
        LogUtil.debug(TAG, "show projection application");
        if (mLinkCommand != null) {
            try {
                mLinkCommand.show(surface, width, height);
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * set surface when surface creat.
     * @param surface [description]
     */
    public void carPlayInitSurface(Surface surface) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "carPlayInitSurface");
                mLinkCommand.carPlayInitSurface(surface);
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * notify when carplay surface destoryed.
     */
    public void notifySurfaceDestoryed() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifySurfaceDestoryed");
                mLinkCommand.notifySurfaceDestoryed();
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify projection application to hide view.
     */
    public void hide() {
        LogUtil.debug(TAG, "hide projection application");
        if (mLinkCommand != null) {
            try {
                mLinkCommand.hide();
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Return the link status of current device.
     *
     * @return int link status of current device.
     */
    public int getLinkStatus() {
        int linkStatus = DeviceMirrorConst.DEFAULT_LINK_STATUS;
        if (mLinkCommand != null) {
            try {
                linkStatus = mLinkCommand.getLinkStatus();
            } catch (Exception ex) {
                LogUtil.info(TAG, "getLinkStatus RemoteException ");
                ex.printStackTrace();
            }
        }
        LogUtil.debug(TAG, "getLinkStatus --- linkStatus " + linkStatus);
        return linkStatus;
    }

    /**
     * Send MotionEvent to projection application.
     *
     * @param event send user operation to projection application.
     */
    public void screenTouchEvent(MotionEvent event) {
        // LogUtil.debug(TAG, "screenTouchEvent --- event " + event);
        if (mLinkCommand != null) {
            try {
                mLinkCommand.screenTouchEvent(event);
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Returns the device list.
     *
     * @return The list of device.
     */
    public List<DeviceMirrorDevice> getDeviceList() {
        List<DeviceMirrorDevice> deviceList = null;
        if (mLinkCommand != null) {
            try {
                deviceList = mLinkCommand.getDeviceList();
                LogUtil.info(TAG, "getDeviceList ");
                if (deviceList != null) {
                    LogUtil.info(TAG, "getDeviceList size:" + deviceList.size());
                }
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "getDeviceList RemoteException ");
                ex.printStackTrace();
            }
        }
        return deviceList;
    }

    /**
     * Returns the linkMode of current connecting device.
     *
     * @return The device list .
     */
    public int getCurrLinkMode() {
        int linkMode = DeviceMirrorConst.DEFAULT_LINK_MODE;
        if (mLinkCommand != null) {
            try {
                linkMode = mLinkCommand.getCurrLinkMode();
            } catch (Exception ex) {
                LogUtil.info(TAG, "getCurrLinkMode RemoteException ");
                ex.printStackTrace();
            }
        }
        return linkMode;
    }

    /**
     * Event< Attached Usb device >
     * USB attached event and the USB information (UsbDevice) which is defined in the AOSP class.
     *
     * @param device
     *         UsbDevice
     *
     * @deprecated onUsbDeviceAttach delete
     */
    public void onUsbDeviceAttach(UsbDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "UsbDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "onUsbDeviceAttach");
                mLinkCommand.onUsbDeviceAttach(device);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "onUsbDeviceAttach exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Event< Detached Usb device >
     * USB Detached event and the USB information (UsbDevice) which is defined in the AOSP class.
     *
     * @param device
     *         UsbDevice
     *
     * @deprecated onUsbDeviceDetach delete
     */
    public void onUsbDeviceDetach(UsbDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "UsbDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "onUsbDeviceDetach");
                mLinkCommand.onUsbDeviceDetach(device);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "onUsbDeviceDetach exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Connect VS-SPP device successful>.
     * As the Android Specification, the HFP must be connected before RFCOMM connection.
     * (Assumption) the HFP connection is the trigger of the RFCOMM connection from Android device.
     * The VS-SPP connected of the Bluetooth device.
     *
     * @param device
     *         BluetoothDevice
     *
     * @deprecated onBluetoothDeviceAttach delete
     */
    public void onBluetoothDeviceAttach(BluetoothDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "onBluetoothDeviceAttach");
                mLinkCommand.onBluetoothDeviceAttach(device);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "onBluetoothDeviceAttach exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notification of ConnectionManager when Bluetooth RFCOMM is disconnected with a device.
     *
     * @param device
     *         BluetoothDevice
     *
     * @deprecated onBluetoothDeviceDetach delete
     */
    public void onBluetoothDeviceDetach(BluetoothDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "onBluetoothDeviceDetach");
                mLinkCommand.onBluetoothDeviceDetach(device);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "onBluetoothDeviceDetach exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify < Firewall setting finished>
     * The Role Switch for Dev is the trigger for the firewall setting. Notify
     * DeviceMirrorManager when Firewall is set.
     * @deprecated notifyFirewallSettingFinished delete
     */
    public void notifyFirewallSettingFinished() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyFirewallSettingFinished");
                mLinkCommand.notifyFirewallSettingFinished();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyFirewallSettingFinished exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Request < waiting for Wireeless Android Auto or CarPlay [Dev:A] >
     * Start to connect Wireeless Android Auto or CarPlay.
     *
     * @param device
     *         LinkDevice
     */
    public boolean listenForWirelessDevice(DeviceMirrorDevice device) {
        boolean result = false;
        if (device == null) {
            LogUtil.error(TAG, "LinkDevice is null !");
            return result;
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "listenForWirelessDevice");
                mLinkCommand.listenForWirelessDevice(device, true);
                result = true;
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "listenForWirelessDevice exception:" + ex);
                ex.printStackTrace();
            }
        }
        return result;
    }

    /**
     * Request < waiting for Wireeless Android Auto or CarPlay [Dev:A] >
     * Start to connect Wireeless Android Auto or CarPlay.
     *
     * @param device
     *         LinkDevice
     * @param mode
     *         link mode : Carplay or Android Auto.
     */
    public boolean listenForWirelessDevice(DeviceMirrorDevice device, int mode) {
        boolean result = false;
        if (device == null) {
            LogUtil.error(TAG, "LinkDevice is null !");
            return result;
        }
        device.setCurrentMode(mode);
        result = listenForWirelessDevice(device);
        return result;
    }

    /**
     * Request < waiting for Wireeless Android Auto or CarPlay [Dev:A] >
     * Start to connect Wireeless Android Auto or CarPlay.
     *
     * @param device
     *         LinkDevice
     * @param mode
     *         link mode : Carplay or Android Auto.
     * @param requestType
     *         WireLess AA connect type, 0 :HU request connect , 1 : MD request connect.
     */
    public boolean listenForWirelessDevice(DeviceMirrorDevice device, int mode,
                                           int requestType) {
        boolean result = false;
        if (device == null) {
            LogUtil.error(TAG, "LinkDevice is null !");
            return result;
        }
        LogUtil.info(TAG, "listenForWirelessDevice requestType:" + requestType);
        device.setCurrentMode(mode);
        if (requestType == DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA) {
            result = listenForWirelessDevice(device);
        } else {
            if (mLinkCommand != null) {
                try {
                    LogUtil.info(TAG, "listenForWirelessDeviceMdReq");
                    mLinkCommand.listenForWirelessDeviceMdReq(device);
                    result = true;
                } catch (RemoteException ex) {
                    LogUtil.error(TAG, "listenForWirelessDevice exception");
                    ex.printStackTrace();
                }
            }
        }
        return result;
    }

    /**
     * Notify< Wi-Fi is connected with iPhone or Android Phone>
     * Wi-Fi is connected/disconnected with iPhone or Android Phone.
     *
     * @param mac
     *         The mac address of the connected/disconnected WiFi device
     * @param status
     *         1 - connected, 2 - disconnected
     *
     * @deprecated notifyWifiConnectStatus delete
     */
    public void notifyWifiConnectStatus(String mac, int status) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyWifiConnectStatus");
                mLinkCommand.notifyWifiConnectStatus(mac, status);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyWifiConnectStatus exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Bluetooth with other devices disconnected >
     * Notify DeviceMirrorManager that a Bluetooth device is disconnected.
     *
     * @param device
     *         The BluetoothDevice class of AOSP
     * @param status
     *         1 - connected, 2 - disconnected
     *
     * @deprecated notifyOtherBtDevicesStatus delete
     */
    public void notifyOtherBtDevicesStatus(BluetoothDevice device, int status) {
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyOtherBtDevicesStatus");
                mLinkCommand.notifyOtherBtDevicesStatus(device, status);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyOtherBtDevicesStatus exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< The device with lowest priority is deleted >
     * Notify DeviceMirrorManager that a Bluetooth paired device is deleted.
     *
     * @param device
     *         The BluetoothDevice class of AOSP
     *
     * @deprecated notifyBtDeviceDeleted delete
     */
    public void notifyBtDeviceDeleted(BluetoothDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyBtDeviceDeleted");
                mLinkCommand.notifyBtDeviceDeleted(device);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyBtDeviceDeleted exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Bluetooth visible for pairing & connecting>
     * Notify DeviceMirrorManager that Bluetooth of HU is ready to be paired and connected.
     *
     * @param scanMode
     *         BluetoothAdapter.
     *         int SCAN_MODE_NONE =20;
     *         int SCAN_MODE_CONNECTABLE=21;
     *         int SCAN_MODE_CONNECTABLE_DISCOVERABLE=22;
     *
     * @deprecated notifyBtVisibleStatus delete
     */
    public void notifyBtVisibleStatus(int scanMode) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyBtVisibleStatus");
                mLinkCommand.notifyBtVisibleStatus(scanMode);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyBtVisibleStatus exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Phone state change>
     * Notify DeviceMirrorManager that phone call state changes.
     *
     * @param callstate
     *         true: Phone is active;
     *         false: Phone is idle;
     *
     * @deprecated notifyPhoneCallStateToDMM delete
     */
    public void notifyPhoneCallStateToDMM(boolean callstate) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyPhoneCallStateToDMM callstate" + callstate);
                mLinkCommand.notifyPhoneCallState(callstate);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyPhoneCallStateToDMM exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Bluetooth pairing request (MAC) >
     * Notfy DeviceMirrorManager when there is a Bluetooth device requests to pair with HU.
     *
     * @param mac
     *         The MAC address of device which requests to pair with HU
     * @param passKey
     *         The passkey used to authenticate with device
     *
     * @deprecated notifyBluetoothPairingRequest delete
     */
    public void notifyBluetoothPairingRequest(String mac, String passKey) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyBluetoothPairingRequest");
                mLinkCommand.notifyBluetoothPairingRequest(mac, passKey);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyBluetoothPairingRequest exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Bluetooth HFP is connected (MAC) >
     * Notify DeviceMirrorManager that Bluetooth HFP is connected with a device.
     *
     * @param device
     *         The BluetoothDevice class of AOSP
     *
     * @deprecated notifiyBluetoothHfpConnected delete
     */
    public void notifiyBluetoothHfpConnected(BluetoothDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifiyBluetoothHfpConnected");
                mLinkCommand.notifiyBluetoothHfpConnected(device);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifiyBluetoothHfpConnected exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Bluetooth service discovery (Inquiry) done >
     * Notify the DeviceMirrorManager that the discovery of Bluetooth device is finished.
     */
    public void notifyBtDiscoveryFinished() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyBtDiscoveryFinished");
                mLinkCommand.notifyBtDiscoveryFinished();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyBtDiscoveryFinished exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Bluetooth disconnected >
     * Notify DeviceMirrorManager that the Bluetooth is disconnected or not after CarPlay
     * requests disableBluetooth.
     *
     * @param device
     *         The BluetoothDevice class of AOSP
     * @param status
     *         0 - success, -1 - failure
     *
     * @deprecated notifyBtDisconnected delete
     */
    public void notifyBtDisconnected(BluetoothDevice device, int status) {
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyBtDisconnected");
                mLinkCommand.notifyBtDisconnected(device, status);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyBtDisconnected exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Requirement from Diag  (1) Device SW Version
     * Get the SW version of the connected device which is currently active (the session is
     * established) as CarPlay, AndroidAuto or CarLife.
     *
     * @return null : No connected device, not null : the SW version of the connected device
     */
    public String getSoftwareVersion() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getSoftwareVersion");
                return mLinkCommand.getSoftwareVersion();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getSoftwareVersion exception");
                ex.printStackTrace();
            }
        }
        return null;
    }

    /**
     * Requirement from Diag  (2) Connection Status
     * Get the current active status of CarPlay, AndroidAuto or CarLife. (the session is
     * established or not).
     *
     * @return null : No connected device, not null : the current active device
     */
    public DeviceMirrorDevice getConnectedDevice() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getConnectedDevice");
                return mLinkCommand.getConnectedDevice();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getConnectedDevice exception");
                ex.printStackTrace();
            }
        }
        return null;
    }

    /**
     * Requirement from Diag  (2) Connection Status
     * Get the current active status of CarPlay, AndroidAuto or CarLife. (the session is
     * established or not).
     *
     * @return null : No connected device, not null : the current active device
     */
    public DeviceMirrorDevice getConnectedDeviceDmmInner() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getConnectedDeviceDmmInner");
                return mLinkCommand.getConnectedDeviceDmmInner();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getConnectedDeviceDmmInner exception");
                ex.printStackTrace();
            }
        }
        return null;
    }

    /**
     * Return the device list in memory.
     *
     * @return null : No connected device, not null : The device list in memory.
     */
    public List<DeviceMirrorDevice> getMemoryDeviceList() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getMemoryDeviceList");
                return mLinkCommand.getMemoryDeviceList();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getMemoryDeviceList exception");
                ex.printStackTrace();
            }
        }
        return null;
    }

    /**
     * OOBParing complete
     * Notify DeviceMirrorManager that the Bluetooth OOB pair is completed.
     *
     * @param device
     *         The BluetoothDevice class of AOSP
     * @param status
     *         0 - success, -1 - failure
     *
     * @deprecated notifyOobPairComplete delete
     */
    public void notifyOobPairComplete(BluetoothDevice device, int status) {
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyOobPairComplete");
                mLinkCommand.notifyOobPairComplete(device, status);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyOobPairComplete exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Wi-Fi AP is setup (SSID, Password)>
     * Wi-Fi AP is setup (SSID, Password).
     *
     * @param wifiAp
     *         Wifi AP info
     *
     * @deprecated notifyWifiApInfo delete
     */
    public void notifyWifiApInfo(WifiConfiguration wifiAp) {
        if (wifiAp == null) {
            LogUtil.error(TAG, "wifiAp is null !");
            return;
        }
        LogUtil.debug(TAG, "WifiAP SSID : " + wifiAp.SSID + " password : " + wifiAp.preSharedKey);
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyWifiApInfo");
                mLinkCommand.notifyWifiApInfo(wifiAp);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyWifiApInfo exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Notify< Bluetooth with other devices disconnected >
     * Notify DeviceMirrorManager that other Bluetooth devices are disconnected by
     * disconnectOtherBtDevices function.
     *
     * @param disconnectDevices
     *         The list of Bluetooth MAC address disconnected by disconnectOtherBtDevices function.
     */
    public void notifyBtDevicesDisconnected(String[] disconnectDevices) {
        if (disconnectDevices == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyOobPairComplete");
                mLinkCommand.notifyBtDevicesDisconnected(disconnectDevices);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyOobPairComplete exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * show mirror hmi.
     *
     * @param mode
     *         the last mode.{@link DeviceMirrorMode.HmiLastMode}
     */
    public void showMirrorHmi(DeviceMirrorConst.HmiLastMode mode) {
        if (mode == null) {
            LogUtil.error(TAG, "showMirrorHMI lastMode is null !");
            return;
        }
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "showMirrorHMI mode : " + mode);
                mLinkCommand.showMirrorHmi(mode.ordinal());
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "showMirrorHMI exception : " + ex.toString());
                ex.printStackTrace();
            }
        }
    }

    /**
     * Play next SmartProjection music.
     */
    public void next() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "next");
                mLinkCommand.next();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "next exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Play previous SmartProjection music.
     */
    public void previous() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "previous");
                mLinkCommand.previous();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "previous exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Get SmartProjection music static.
     *
     * @returnSmartProjection music static.
     */
    public MusicStatus getMusicStatus() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getMusicStatus");
                int status = mLinkCommand.getMusicStatus();
                return MusicStatus.values()[status];
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getMusicStatus exception");
                ex.printStackTrace();
            }
        }
        return MusicStatus.MUSIC_STATUS_NOT_START;
    }

    /**
     * Play SmartProjection music through carplay hid.
     */
    public void hidPlay() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "hidPlay");
                mLinkCommand.hidPlay();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "hidPlay exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Play SmartProjection music.
     */
    public void play() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "play");
                mLinkCommand.play();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "play exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Pause SmartProjection music.
     */
    public void pause() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "pause");
                mLinkCommand.pause();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "pause exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Get Cur MediaMetadata.
     *
     * @return MediaMetadata
     */
    public MediaMetadata getMediaMetadata() {
        MediaMetadata data = null;
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getMediaMetadata");
                data = mLinkCommand.getMediaMetadata();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getMediaMetadata exception");
                ex.printStackTrace();
            }
        }
        LogUtil.debug(TAG, "getMediaMetadata data :" + data);
        return data;
    }

    /**
     * Register  Media data listener of DeviceMirrorManager
     * Add a listener into DeviceMirrorManager to get notify from registerMediaDataListener.
     *
     * @param listener
     *         The listener will be added.
     */
    public void registerMediaDataListener(DeviceMirrorMediaDataListener listener) {
        LogUtil.info(TAG, "registerMediaDataListener listener: " + (listener == null));
        synchronized (mLock) {
            if (mMediaDataListenerList != null && listener != null
                    && !mMediaDataListenerList.contains(listener)) {
                mMediaDataListenerList.add(listener);
            }
        }
    }

    /**
     * Unregister a Media data listener of DeviceMirrorManager
     * Delete a listener of DeviceMirrorListener.
     *
     * @param listener
     *         The listener will be removed.
     */
    public void unregisterMediaDataListener(DeviceMirrorMediaDataListener listener) {
        LogUtil.info(TAG, "unregisterMediaDataListener listener: " + (listener == null));
        synchronized (mLock) {
            if (mMediaDataListenerList != null && !mMediaDataListenerList.isEmpty()
                    && listener != null && mMediaDataListenerList.contains(listener)) {
                mMediaDataListenerList.remove(listener);
            }
        }
    }

    /**
     * FastForward SmartProjection music.
     */
    public void fastForward() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "fastForward");
                mLinkCommand.fastForward();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "fastForward exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * FastRewind SmartProjection music.
     */
    public void fastRewind() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "fastRewind");
                mLinkCommand.fastRewind();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "fastRewind exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * StopFastForwardOrRewind SmartProjection music.
     */
    public void stopFastForwardOrRewind() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "stopFastForwardOrRewind");
                mLinkCommand.stopFastForwardOrRewind();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "stopFastForwardOrRewind exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * ChangeShuffle SmartProjection music.
     */
    public void changeShuffle() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "changeShuffle");
                mLinkCommand.changeShuffle();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "changeShuffle exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Return shuffle mode.
     */
    public int getShuffleMode() {
        int mode = 0 ;
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getShuffleMode");
                mode = mLinkCommand.getShuffleMode();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getShuffleMode exception");
                ex.printStackTrace();
            }
        }
        return mode;
    }

    /**
     * changeRepeat SmartProjection music.
     */
    public void changeRepeat() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "changeRepeat");
                mLinkCommand.changeRepeat();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "changeRepeat exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Retrun repeate mode .
     */
    public int getRepeatMode() {
        int mode = 0 ;
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getRepeatMode");
                mode = mLinkCommand.getRepeatMode();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getRepeatMode exception");
                ex.printStackTrace();
            }
        }
        return mode;
    }

    /**
     * Register  phone status listener of DeviceMirrorManager
     * Add a listener into DeviceMirrorManager to get notify from registerPhoneStatusListener.
     *
     * @param listener
     *         The listener will be added.
     */
    public void registerPhoneStatusListener(DeviceMirrorPhoneStatusListener listener) {
        LogUtil.info(TAG, "registerPhoneStatusListener listener: " + (listener == null));
        synchronized (mLock) {
            if (mPhoneStatusListenerList != null && listener != null
                    && !mPhoneStatusListenerList.contains(listener)) {
                mPhoneStatusListenerList.add(listener);
            }
        }
    }

    /**
     * Unregister a phone status listener of DeviceMirrorManager
     * Delete a listener of DeviceMirrorListener.
     *
     * @param listener
     *         The listener will be removed.
     */
    public void unregisterPhoneStatusListener(DeviceMirrorPhoneStatusListener listener) {
        LogUtil.info(TAG, "unregisterPhoneStatusListener listener: " + (listener == null));
        synchronized (mLock) {
            if (mPhoneStatusListenerList != null && !mPhoneStatusListenerList.isEmpty()
                    && listener != null && mPhoneStatusListenerList.contains(listener)) {
                mPhoneStatusListenerList.remove(listener);
            }
        }
    }

    /**
     * set hook status to iPhone .
     * param status:
     *     0: accept
     *     1: reject
     */
    public void setPhoneHookStatus(int status) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "setPhoneHookStatus: " + status);
                mLinkCommand.setPhoneHookStatus(status);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "setPhoneHookStatus exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * set hook status to iPhone .
     * param status:
     *     0: accept
     *     1: reject
     * param press:
     *     0: release
     *     1: press
     */
    public void setPhoneCallHookStatus(int status, int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "setPhoneCallHookStatus: " + status);
                mLinkCommand.setPhoneCallHookStatus(status, press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "setPhoneCallHookStatus exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * set hold status to iPhone .
     * param status:
     *     0: un-hold
     *     1: hold
     */
    public void setPhoneHoldStatus(int status) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "setPhoneHoldStatus: " + status);
                mLinkCommand.setPhoneHoldStatus(status);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "setPhoneHoldStatus exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * set hold status to iPhone .
     * param status:
     *     0: un-hold
     *     1: hold
     * param press:
     *     0: release
     *     1: press
     */
    public void setPhoneCallHoldStatus(int status, int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "setPhoneCallHoldStatus: " + status);
                mLinkCommand.setPhoneCallHoldStatus(status, press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "setPhoneCallHoldStatus exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * set mute status to iPhone .
     * param status:
     *     0: un-mute
     *     1: mute
     */
    public void setPhoneMuteStatus(int status) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "setPhoneMuteStatus: " + status);
                mLinkCommand.setPhoneMuteStatus(status);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "setPhoneMuteStatus exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * set mute status to iPhone .
     * param status:
     *     0: un-mute
     *     1: mute
     * param press:
     *     0: release
     *     1: press
     */
    public void setPhoneCallMuteStatus(int status, int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "setPhoneCallMuteStatus: " + status);
                mLinkCommand.setPhoneCallMuteStatus(status, press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "setPhoneCallMuteStatus exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * swap phone .
     */
    public void swapPhone() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "swapPhone");
                mLinkCommand.swapPhone();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "swapPhone exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * merge phone .
     */
    public void mergePhone() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "mergePhone");
                mLinkCommand.mergePhone();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "mergePhone exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * dial To number .
     */
    public void dialTo(String num) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "dialTo" + num);
                mLinkCommand.dialTo(num);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "dialTo exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * end phone .
     */
    public void endPhone() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "endPhone");
                mLinkCommand.endPhone();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "endPhone exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * end phone .
     * param press:
     *     0: release
     *     1: press
     */
    public void endPhoneCall(int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "endPhoneCall");
                mLinkCommand.endPhoneCall(press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "endPhoneCall exception");
            }
        }
    }

    /**
     * cancel device connection .
     */
    public void cancelDeviceConnection(DeviceMirrorDevice device) {
        if (null != mLinkCommand) {
            try {
                LogUtil.info(TAG, "Cancel device connection");
                mLinkCommand.cancelDeviceConnection(device);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "cancelDeviceConnection exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Unsubscribe HMI Keys.
     */
    public void unsubscribeHmiKeys() {
        if (null != mLinkCommand) {
            try {
                LogUtil.info(TAG, "Unsubscribe HMI Keys.");
                mLinkCommand.unsubscribeHmiKeys();
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "unsubscribeHmiKeys exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Subscribe HMI Keys.
     */
    public void subscribeHmiKeys() {
        if (null != mLinkCommand) {
            try {
                LogUtil.info(TAG, "Subscribe HMI Keys.");
                mLinkCommand.subscribeHmiKeys();
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "subscribeHmiKeys exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Play next SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void nextCarPlay(int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "nextCarPlay");
                mLinkCommand.nextCarPlay(press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "nextCarPlay exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Play previous SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void previousCarPlay(int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "previousCarPlay");
                mLinkCommand.previousCarPlay(press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "previousCarPlay exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Play SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void playCarPlay(int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "playCarPlay");
                mLinkCommand.playCarPlay(press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "playCarPlay exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Pause SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void pauseCarPlay(int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "pauseCarPlay");
                mLinkCommand.pauseCarPlay(press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "pauseCarPlay exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * ChangeShuffle SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void changeShuffleCarPlay(int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "changeShuffleCarPlay");
                mLinkCommand.changeShuffleCarPlay(press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "changeShuffleCarPlay exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * changeRepeat SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void changeRepeatCarPlay(int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "changeRepeatCarPlay");
                mLinkCommand.changeRepeatCarPlay(press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "changeRepeatCarPlay exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Switch Projection Popup is shown .
     *
     * @param press
     *     0: shown
     *     1: dismiss because of x
     *     2: dismiss because of No
     *     3: dismiss because of Yes
     *     4: dismiss because of other reasons
     */
    public void switchDevPopupAction(int press) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "switchDevPopupAction : press " + press);
                mLinkCommand.switchDevPopupAction(press);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "switchDevPopupAction exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Favorite changed for CarPlay Device.
     *
     */
    public void changeFavorite() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "changeFavorite");
                mLinkCommand.changeFavorite();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "changeFavorite exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Start Carplay PhoneCall from Ipc.
     *
     */
    public void startCpPhoneCallFromIpc(int id, int type, int row) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "startCpPhoneCallFromIpc");
                mLinkCommand.startCpPhoneCallFromIpc(id, type, row);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "startCpPhoneCallFromIpc exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Change audio source to.
     */
    public int changeAudioSourceTo(int mode) {
        int ret = -1;
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "changeAudioSourceTo mode:" + mode);
                ret = mLinkCommand.changeAudioSourceTo(mode);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "changeAudioSourceTo exception");
                ex.printStackTrace();
            }
        }
        return ret;
    }

    /**
     * Get recent list.
     *
     */
    public List<RecentListItem> getCpRecentList() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getCpRecentList");
                return mLinkCommand.getCpRecentList();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getRecentList exception");
                ex.printStackTrace();
            }
        }
        return null;
    }

    /**
     * Get favorite list.
     *
     */
    public List<FavoriteListItem> getCpFavoriteList() {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "getCpFavoriteList");
                return mLinkCommand.getCpFavoriteList();
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "getFavoriteList exception");
                ex.printStackTrace();
            }
        }
        return null;
    }

    /**
     * Start CarPlay PhoneCall from Widget.
     * @param type type = 0 is recent, type = 1 is favorite.
     * @param row  row of recentlist, number of row is start from 1.
     */
    public void startCpPhoneCallFromWidget(int type, int row) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "startCpPhoneCallFromWidget");
                mLinkCommand.startCpPhoneCallFromWidget(type, row);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "startCpPhoneCallFromWidget exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * CMS notify DMM bt support change.
     * @param deviceId Device ID.
     * @param profileArray  BT support profile.
     */
    public void notifyBtSupportChange(int deviceId, int[] profileArray) {
        if (mLinkCommand != null) {
            try {
                LogUtil.info(TAG, "notifyBtSupportChange deviceId:" + deviceId);
                mLinkCommand.notifyBtSupportChange(deviceId, profileArray);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "notifyBtSupportChange exception");
                ex.printStackTrace();
            }
        }
    }
}
