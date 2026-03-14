///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IapController.java
/// @brief   iap controller
/// @details iap controller
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-26
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                 DESCRIPTION
/// 2018-06-26                  wangbaoli                 Create.
/////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.ipod;

import android.os.Bundle;
import android.os.Message;

import android.bluetooth.BluetoothAdapter;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayOobLinkKey;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.service.IpodConnectStatusListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayRecentInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayFavoriteInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IapController {

    private static final String TAG = IapController.class.getSimpleName();

    private static IapController gInstance;
    private IapNativeManager mIapNativeManager;
    private int mCurrentCpDeviceHandle = -1;
    private boolean mIsIpodActive = false;
    private boolean mIsCpActive = false;
    private int mAudioCardId = 1;
    private Map<String, IapListener> mIapListenerList = new HashMap<>();
    private Map<String, IpodConnectStatusListener> mIpodListeners = new HashMap<>();
    private int mCarPlayDeviceHandle = -1;
    private boolean mHasAddRoute = false;

    private static final int IAP_AUTH_TYPE_USB = 1;
    private static final int IAP_AUTH_TYPE_WIFI = 2;
    private static final int ALL_CALLBACK = 0;
    private static final int INIT_STATUS_CALLBACK = 1;
    private boolean mIpodInitStatus = false;
    private static final int SHIFT_LEN_8 = 8;

    private static final int IPOD_INIT_MODE = 0;
    private static final int CP_INIT_MODE = 1;
    private static final String IPOD_EVENT_NAME = "iPod";
    private static final String LINK_EVENT_NAME = "LinkController";
    private static final String CP_EVENT_NAME = "CarPlayIap2Manager";
    private static final int SPLIST_NO = 2;
    private static String mLastBluetoothAddress;

    public static final int ENGLISH_LANGUAGE = 1;
    public static final int CHINESE_LANGUAGE = 2;
    public static final int KOREAN_LANGUAGE = 3;
    public static final int OTHER_LANGUAGE = 4;
    private static final String ENGLISH_NAME = "en";
    private static final String CHINESE_NAME = "zh";
    private static final String KOREAN_NAME = "ko";
    private static final int LANGUAGE_CONFIG = 0;
    private int mCurrentLanguage = ENGLISH_LANGUAGE;

    private static final int WIRELESS_CARPLAY_NOT_ACTIVED = 0;

    private static Object lock = new Object();
    private final Object deviceHandleLock = new Object();
    Map<String, DeviceHandle> mDeviceHandleList = new HashMap<>();

    private static String mDeviceNode = "";

    // just for CACAQ-15998, Does the record support CarPlay via ipod
    private boolean mIssupportCarPlayViaIpod = false;

    public class DeviceHandle {
        public String mDeviceNode;
        public int mConnectMode;
        public int mPort;
        public int mhubPort;
        public int mDeviceHandle;
        public int mInitStatus;     // =1 is init ok,other is failed
        public int mTransportMode;
        public int mDeviceId;
        public String mSerialNum;
    }

    private IapListener mIapListener = (mode, data) -> {
        Message msg = ((Message)data);
        Bundle bundle = msg.getData();
        int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
        int returnMode = getConnectMode(deviceHandle);
        int deviceId = getDeviceId(deviceHandle);
        bundle.putInt(IpodIapConst.IAPDEVHANDLE, deviceHandle);
        msg.setData(bundle);
        String key;
        IapListener value;
        LogUtil.info(TAG, "mIapListener returnMode : " + returnMode
            + " msg.what: " + msg.what
            + " deviceHandle: " + deviceHandle
            + " mode: " + mode);
        if (returnMode == IPOD_INIT_MODE) {
            for (Map.Entry<String, IapListener> entry : mIapListenerList.entrySet()) {
                key = entry.getKey();
                value = entry.getValue();
                if (IPOD_EVENT_NAME.equals(key) || LINK_EVENT_NAME.equals(key)) {
                    value.onIapEvent(mode, msg);
                }
            }
        } else if (returnMode == CP_INIT_MODE
            || msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_DEINIT_STATUS) {
            for (Map.Entry<String, IapListener> entry : mIapListenerList.entrySet()) {
                key = entry.getKey();
                value = entry.getValue();
                if (CP_EVENT_NAME.equals(key) || LINK_EVENT_NAME.equals(key)) {
                    value.onIapEvent(mode, msg);
                }
                if (IPOD_EVENT_NAME.equals(key)
                    && (msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_TRACK_NUM
                    || msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_PB_UPDATE
                    || msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_NOWPLAY_PLAYBACK_LIST_UPDATE
                    || msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_TRACK_INDEX
                    || msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_MEDIA_UPDATEPROGRESS)) {
                    value.onIapEvent(mode, msg);
                }
            }
        }

        return ALL_CALLBACK;
    };

    /**
     * Get port .
     * @return port.
     */
    public int getPort(int handle) {
        synchronized (lock) {
            int port = -1;
            if (mDeviceHandleList.size() == 0) {
                return port;
            }
            for (DeviceHandle dh : mDeviceHandleList.values()) {
                if (handle == dh.mDeviceHandle) {
                    port = dh.mPort;
                    break;
                }
            }
            return port;
        }
    }

    /**
     * Get device id.
     * @return id.
     */
    public int getDeviceId(int handle) {
        synchronized (lock) {
            int id = -1;
            if (mDeviceHandleList.size() == 0) {
                return id;
            }
            for (DeviceHandle dh : mDeviceHandleList.values()) {
                if (handle == dh.mDeviceHandle) {
                    id = dh.mDeviceId;
                    break;
                }
            }
            return id;
        }
    }

    /**
     * Get connect mode .
     * @return mode.
     */
    public int getConnectMode(int handle) {
        synchronized (lock) {
            int mode = -1;
            if (mDeviceHandleList.size() == 0) {
                return mode;
            }
            for (DeviceHandle dh : mDeviceHandleList.values()) {
                if (handle == dh.mDeviceHandle) {
                    mode = dh.mConnectMode;
                    break;
                }
            }
            return mode;
        }
    }

    /**
     * Get transport mode .
     * @return mode.
     */
    public int getTransportModeByHandle(int handle) {
        synchronized (lock) {
            LogUtil.info(TAG, "getTransportModeByHandle deviceHandle : " + handle);
            int transportMode = -1;
            if (mDeviceHandleList.size() == 0) {
                return transportMode;
            }
            for (DeviceHandle dh : mDeviceHandleList.values()) {
                LogUtil.info(TAG, "getConnectMode mDeviceHandleList"
                        + " mDeviceHandle : " + dh.mDeviceHandle
                        + " mSerialNum : " + dh.mSerialNum
                        + " mConnectMode" + dh.mConnectMode
                        + " mPort : " + dh.mPort
                        + " mDeviceNode : " + dh.mDeviceNode
                        + " mInitStatus" + dh.mInitStatus
                        + " mTransportMode" + dh.mTransportMode);
                if (handle == dh.mDeviceHandle) {
                    transportMode = dh.mTransportMode;
                    break;
                }
            }
            return transportMode;
        }
    }

    public boolean getIpodConnectStatus() {
        LogUtil.info(TAG, "getIpodConnectStatus");
        return mIpodInitStatus;
    }

    private IapController() {
        mIapNativeManager = IapNativeManager.getInstance();
        mIapNativeManager.registerIapListener(mIapListener);
        mIapListenerList.clear();
        synchronized (lock) {
            mDeviceHandleList.clear();
        }
    }

    /**
     * get iap controller instance.
     *
     * @return instances
     */
    public static IapController getInstance() {
        if (gInstance != null) {
            return gInstance;
        }

        synchronized (IapController.class) {
            if (gInstance == null) {
                gInstance = new IapController();
            }
        }
        return gInstance;
    }

    /**
     * set iap listerner .
     *
     * @param name     listener name
     * @param listener listener
     * @return result
     */
    public int setIapListener(String name, IapListener listener) {
        if (name == null || name.isEmpty() || listener == null) {
            LogUtil.error(TAG, "setIapListener parameter is null!");
            return -1;
        }

        if (mIapListenerList.containsKey(name)) {
            LogUtil.debug(TAG, "setIapListener is contains,name=" + name);
            return 0;
        }

        mIapListenerList.put(name, listener);
        return 1;
    }

    /**
     * remove IapListener .
     *
     * @param name key
     * @return result
     */
    public int removeIapListener(String name) {
        if (name == null || name.isEmpty()) {
            LogUtil.error(TAG, "removeIapListener paramter is null!");
            return -1;
        }
        if (mIapListenerList.containsKey(name)) {
            mIapListenerList.remove(name);
        }
        return 1;
    }

    /**
     * set ipod connect status change listerner .
     *
     * @param name     listener name
     * @param listener listener
     * @return result
     */
    public int setIpodConnectStatusListener(String name, IpodConnectStatusListener listener) {
        LogUtil.info(TAG, "setIpodConnectStatusListener");
        if (name == null || name.isEmpty() || listener == null) {
            LogUtil.error(TAG, "setIpodConnectStatusListener parameter is null!");
            return -1;
        }

        if (mIpodListeners.containsKey(name)) {
            LogUtil.debug(TAG, "setIpodConnectStatusListener is contains,name=" + name);
            return 0;
        }

        mIpodListeners.put(name, listener);
        return 1;
    }

    /**
     * remove ipod connect status change listerner .
     *
     * @param name key
     * @return result
     */
    public int removeIpodConnectStatusListener(String name) {
        if (name == null || name.isEmpty()) {
            LogUtil.error(TAG, "removeIapListener paramter is null!");
            return -1;
        }
        if (mIpodListeners.containsKey(name)) {
            mIpodListeners.remove(name);
        }
        return 1;
    }

    /**
     * set iap connect status .
     *
     * @param mode mode.
     * @param msg Message.
     * @param ipodDevice ipod device.
     */
    public void setIapConnectStatus(int mode, Message msg, IpodDevice ipodDevice) {
        LogUtil.info(TAG, "setIapConnectStatus ipodDevice UsbDevice : "
                + ipodDevice.getUsbDevice()
                + " ipodDevice UsbPort : " + ipodDevice.getUsbPort()
                + " iPodDevice PortNo:" + ipodDevice.getPortNo());

        Bundle bundle = msg.getData();
        int connectStatus = (int)bundle.getLong(IpodIapConst.IAPDATA1);
        if (mode == IpodIapConst.IPODMODE && msg.what == IpodIapConst.IpodIapNotifyInfoType
                .IAP_INFO_TYPE_INIT_STATUS) {
            if (connectStatus == IpodIapConst.IpodConnectStatus.CONNECTED
                    || connectStatus == IpodIapConst.IpodConnectStatus.CONNECTED_DB_EMPTY) {
                mIpodInitStatus = true;
            } else {
                mIpodInitStatus = false;
            }
        } else if (mode == IpodIapConst.IPODMODE && msg.what == IpodIapConst.IpodIapNotifyInfoType
                .IAP_INFO_TYPE_DEINIT_STATUS) {
            if (connectStatus == IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal()) {
                mIpodInitStatus = false;
            }
        }
        msg.obj = ipodDevice;
        for (IpodConnectStatusListener listener : mIpodListeners.values()) {
            listener.onIpodConnectEvent(mode, msg);
        }
    }

    /**
     * get iapservice sort language.
     *
     * @return language
     */
    public int getCurrentLanguage() {
        return mCurrentLanguage;
    }

    private int convertLanguage(String language) {
        int ret = ENGLISH_LANGUAGE;
        if (CHINESE_NAME.contains(language)) {
            ret = CHINESE_LANGUAGE;
        } else if (KOREAN_NAME.contains(language)) {
            ret = KOREAN_LANGUAGE;
        } else {
            ret = ENGLISH_LANGUAGE;
        }
        return ret;
    }

    /**
     * notify iapservice system language changed.
     *
     * @param language language
     */
    public void notifyIapServiceSystemLanguageChanged(String language) {
        int code = convertLanguage(language);
        mCurrentLanguage = code;
        mIapNativeManager.iap_UpdateSystemConfig(0, LANGUAGE_CONFIG, code);
    }

    /**
     * get iap protocol version .
     *
     * @return version
     */
    public int iap_getVersion(int deviceHandle) {
        return mIapNativeManager.iap_getIapVersion(deviceHandle);
    }

    /**
     * get ipod audio card id .
     */
    public void iap_setIpodAudioCardId(int cardId) {
        mAudioCardId = cardId;
    }

    /**
     * iap init .
     *
     * @param iapDeviceConfig iapDeviceConfig.
     *
     * @return result   DeviceMirrorDevice linkDevice
     */
    public int iap_init(IapDeviceConfig iapDeviceConfig) {
        if (iapDeviceConfig == null) {
            LogUtil.info(TAG, "iap_init device config : null return -1");
            return -1;
        }
        if (iapDeviceConfig.getDeviceNode().isEmpty()) {
            LogUtil.info(TAG, "iap_init devnode : null return -1");
            return -1;
        }

        // In CACDF-88665, set a workround to solve the iap deinit isn't invoked
        // by checking the devnode in current java list. if the device node exist,
        // that's meaning that iap deinit isn't invoked in previous connect,
        // Add extra deinit calling for previous connection.
        if (checkDeviceNodeInCache(iapDeviceConfig.getDeviceNode())) {
            int prehandle = getDeviceHandle(iapDeviceConfig.getDeviceNode());
            LogUtil.info(TAG, "checkDeviceNodeInCache getDeviceHandle prehandle:  "
                + prehandle + "devnode " + iapDeviceConfig.getDeviceNode());
            iap_deinit(prehandle);

            // In CACDF-102010, add a workaround, if the device node is exist, delete it now.
            for (IpodConnectStatusListener listener : mIpodListeners.values()) {
                listener.onDeleteDeviceFromList(prehandle);
            }
        }

        // check is create
        int ret = mIapNativeManager.iap_isCreateIpodDevice(iapDeviceConfig.getDeviceNode(),
                iapDeviceConfig.getConnectMode(), iapDeviceConfig.getTransportMode());

        if (ret == 0) {
            return getDeviceHandle(iapDeviceConfig.getDeviceNode());
        }

        int handle = mIapNativeManager.iap_CreateIpodDevice(iapDeviceConfig);
        LogUtil.info(TAG, "iap_init iap_CreateIpodDevice handle : " + handle);

        if (handle < 0) {
            // create fialed!
            LogUtil.error(TAG, "iap_CreateIpodDevice failed! devnode = "
                    + iapDeviceConfig.getDeviceNode() + "err = " + handle);
            final int errorCode = -2;
            return errorCode;
        }
        // CACAQ-15498, Save CarPlay Device handle.
        // In case established wireless CarPlay first, then conneted same device over usb,
        // do not update device handle.
        int transportMode = iapDeviceConfig.getTransportMode();
        int isWirelessCarPlayActive = iapDeviceConfig.getWirelessCarPlayActive();
        if ((transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_WIFI)
            || ((transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_USB_CP)
            )) {
            if (isWirelessCarPlayActive == WIRELESS_CARPLAY_NOT_ACTIVED) {
                updateCarPlayDeviceHandle(handle);
            }

            // CACDF-102253 add workaround. because progressnotify is early than CP is connected.
            // so we set handle after iap init.
            if (mIssupportCarPlayViaIpod) {
                // CACDF-104122 this is just for some vehicle line.
                setCurrentCpDeviceHandle(getCarPlayDeviceHandle());
            }
        }

        LogUtil.info(TAG, "iap_init");
        String btAddr = iapDeviceConfig.getBtMacAddress();
        if (btAddr == null) {
            BluetoothAdapter btAdatper = BluetoothAdapter.getDefaultAdapter();
            btAddr = btAdatper.getAddress();
            if (btAddr == null) {
                btAddr = mLastBluetoothAddress;
            }
        }
        mLastBluetoothAddress = btAddr;
        LogUtil.info(TAG, "iap_init btAddr : " + btAddr);
        mIapNativeManager.iap_setAccessoryBtMacAddress(btAddr, handle);

        ret = mIapNativeManager.iap_init(handle);
        LogUtil.info(TAG, "iap_init mDeviceHandleList size : " + mDeviceHandleList.size());
        DeviceHandle info = new DeviceHandle();
        info.mDeviceNode = iapDeviceConfig.getDeviceNode();
        info.mConnectMode = iapDeviceConfig.getConnectMode();
        info.mPort = iapDeviceConfig.getIapPortNum();
        info.mhubPort = iapDeviceConfig.getHubPortNum();
        info.mDeviceId = iapDeviceConfig.getDeviceId();
        info.mDeviceHandle = handle;
        info.mInitStatus = ret;
        info.mSerialNum = iapDeviceConfig.getSerialNumber();
        info.mTransportMode = iapDeviceConfig.getTransportMode();
        addHandleToCache(info.mDeviceNode, info);

        return handle;
    }

    /**
     * update carplay device handle.
     *
     */
    public void updateCarPlayDeviceHandle(int deviceId) {
        LogUtil.info(TAG, "updateCarPlayDeviceHandle deviceId " + deviceId);
        synchronized (deviceHandleLock) {
            mCarPlayDeviceHandle = deviceId;
        }
    }

    /**
     * get carplay device handle.
     *
     */
    public int getCarPlayDeviceHandle() {
        LogUtil.info(TAG, "getCarPlayDeviceHandle deviceId " + mCarPlayDeviceHandle);
        synchronized (deviceHandleLock) {
            return mCarPlayDeviceHandle;
        }
    }

    /**
     * Add handle to cache.
     *
     */
    public void addHandleToCache(String node, DeviceHandle info) {
        synchronized (lock) {
            LogUtil.info(TAG, "addHandleToCache node : " + node + " DeviceHandle : " + info);
            // 不需要判断是否已经添加,如果添加过则会覆盖更新
            mDeviceHandleList.put(node, info);
            for (DeviceHandle dh : mDeviceHandleList.values()) {
                LogUtil.info(TAG, "addHandleToCache mDeviceHandleList"
                        + " mDeviceHandle : " + dh.mDeviceHandle
                        + " mSerialNum : " + dh.mSerialNum
                        + " mConnectMode" + dh.mConnectMode
                        + " mPort : " + dh.mPort
                        + " mDeviceNode : " + dh.mDeviceNode
                        + " mInitStatus" + dh.mInitStatus
                        + " mTransportMode" + dh.mTransportMode);
            }
            LogUtil.info(TAG, "addHandleToCache finish");
        }
    }

    /**
     * Remove handl from cache.
     *
     */
    public void removeHandleFromCache(int handle) {
        synchronized (lock) {
            LogUtil.info(TAG, "removeHandleFromCache handle : " + handle);
            LogUtil.info(TAG, "removeHandleFromCache mDeviceHandleList before size : "
                    + mDeviceHandleList.size());
            if (mDeviceHandleList.size() == 0) {
                return;
            }
            for (DeviceHandle dh : mDeviceHandleList.values()) {
                LogUtil.info(TAG, "getConnectMode mDeviceHandleList"
                        + " mDeviceHandle : " + dh.mDeviceHandle
                        + " mSerialNum : " + dh.mSerialNum
                        + " mConnectMode" + dh.mConnectMode
                        + " mPort : " + dh.mPort
                        + " mDeviceNode : " + dh.mDeviceNode
                        + " mInitStatus" + dh.mInitStatus
                        + " mTransportMode" + dh.mTransportMode);
                if (handle == dh.mDeviceHandle) {
                    mDeviceHandleList.remove(dh.mDeviceNode);
                    break;
                }
            }
            LogUtil.info(TAG, "removeHandleFromCache mDeviceHandleList after size : "
                    + mDeviceHandleList.size());
        }
    }

    /**
     * Check device is init.
     *
     * @param devnode
     *         devnode
     *
     * @return device is init
     */
    public int getDeviceIsInit(String devnode) {
        synchronized (lock) {
            if (!mDeviceHandleList.containsKey(devnode)) {
                return -1;
            }
            DeviceHandle info = mDeviceHandleList.get(devnode);
            return info.mInitStatus;
        }
    }

    /**
     * Get Device Handle.
     *
     * @param devnode
     *         devnode
     *
     * @return Device Handle
     */
    public int getDeviceHandle(String devnode) {
        synchronized (lock) {
            LogUtil.info(TAG, "getDeviceHandle devnode : " + devnode);
            if (!mDeviceHandleList.containsKey(devnode)) {
                LogUtil.info(TAG, "getDeviceHandle no contains key return : -1");
                return -1;
            }
            DeviceHandle info = mDeviceHandleList.get(devnode);
            LogUtil.info(TAG, "getDeviceHandle mDeviceHandle : " + info.mDeviceHandle);
            return info.mDeviceHandle;
        }
    }

    /**
     * check the device node exist in current list or not.
     *
     * @param devnode
     *         devnode
     *
     * @return ture(exist) false(no exist)
     */
    public boolean checkDeviceNodeInCache(String devnode) {
        synchronized (lock) {
            if (mDeviceHandleList.containsKey(devnode)) {
                return true;
            } else {
                return false;
            }
        }
    }

    /**
     * iap init authenticate .
     *
     * @return result
     */
    public int iap_initAuth(int deviceHandle) {
        return mIapNativeManager.iap_initAuth(deviceHandle);
    }

    /**
     * init play .
     *
     * @return result
     */
    public int iap_initPlay(int deviceHandle) {
        return mIapNativeManager.iap_initPlay(deviceHandle);
    }

    /**
     * iap deinit .
     *
     * @return result
     */
    public int iap_deinit(int deviceHandle) {
        LogUtil.info(TAG, "iap_deinit");
        LogUtil.info(TAG, "iap_deinit deviceHandle : " + deviceHandle);
        int ret = mIapNativeManager.iap_deinit(deviceHandle);
        LogUtil.info(TAG, "iap_deinit iap_deinit ret : " + ret);
        removeHandleFromCache(deviceHandle);
        // CACAQ-15498, clear CarPlay device handle when deinit.
        if (deviceHandle == getCarPlayDeviceHandle()) {
            updateCarPlayDeviceHandle(-1);
            setCurrentCpDeviceHandle(-1);
        }
        return ret;
    }

    public String iap_getDeviceName(int deviceHandle) {
        return mIapNativeManager.iap_getDeviceName(deviceHandle);
    }

    public int iap_playControl(int deviceHandle, int key) {
        LogUtil.info(TAG,"iap_playControl(int key) deviceHandle : " + deviceHandle);
        return mIapNativeManager.iap_playControl(deviceHandle, key);
    }

    public int iap_Call_InitiateCall(int handle, int[] val,
               byte[] destinationId, byte[] addressBookId) {
        return mIapNativeManager.iap_Call_InitiateCall(handle, val, destinationId, addressBookId);
    }

    public int iap_Call_EndCall(int handle, int acceptAction, byte[] callUuid) {
        return mIapNativeManager.iap_Call_EndCall(handle, acceptAction, callUuid);
    }

    public int iap_Call_SwapCalls(int handle) {
        return mIapNativeManager.iap_Call_SwapCalls(handle);
    }

    public int iap_Call_MergeCalls(int handle) {
        return mIapNativeManager.iap_Call_MergeCalls(handle);
    }

    /**
     * play the selected track in UI.
     *
     * @param trackId id
     * @return result
     */
    public int iap_playSong(int deviceHandle, int trackId) {
        return mIapNativeManager.iap_playSong(deviceHandle, trackId);
    }

    public int iap_getSampleRate(int deviceHandle) {
        return mIapNativeManager.iap_getSampleRate(deviceHandle);
    }

    public int iap_setPlayPosition(int deviceHandle, long position) {
        return mIapNativeManager.iap_setPlayPosition(deviceHandle, position);
    }

    public long iap_getPlayPosition(int deviceHandle) {
        return mIapNativeManager.iap_getPlayPosition(deviceHandle);
    }

    public long iap_getSongDuration(int deviceHandle) {
        return mIapNativeManager.iap_getSongDuration(deviceHandle);
    }

    public String iap_getPbText(int deviceHandle, int index) {
        return mIapNativeManager.iap_getPbText(deviceHandle, index);
    }

    /**
     * *NowPlaying track index .
     *
     * @return index
     */
    public long iap_getNowPlayingTrackIndex(int deviceHandle) {
        return mIapNativeManager.iap_getNowPlayingTrackIndex(deviceHandle);
    }

    /**
     * NowPlaying track number.
     *
     * @return track number
     */
    public long iap_getNumPlayingTracks(int deviceHandle) {
        return mIapNativeManager.iap_getNumPlayingTracks(deviceHandle);
    }

    public long iap_getChapterIndex(int deviceHandle) {
        return mIapNativeManager.iap_getChapterIndex(deviceHandle);
    }

    public long iap_getChapterCount(int deviceHandle) {

        return mIapNativeManager.iap_getChapterCount(deviceHandle);
    }

    public int iap_setShuffle(int deviceHandle, int shuffle) {
        return mIapNativeManager.iap_setShuffle(deviceHandle, shuffle);
    }

    public int iap_getShuffle(int deviceHandle) {
        return mIapNativeManager.iap_getShuffle(deviceHandle);
    }

    public int iap_setRepeat(int deviceHandle, int repeat) {
        return mIapNativeManager.iap_setRepeat(deviceHandle, repeat);
    }

    public int iap_getRepeat(int deviceHandle) {
        return mIapNativeManager.iap_getRepeat(deviceHandle);
    }

    public int iap_Call_MuteStatusUpdate(int deviceHandle, int muteStatus) {
        return mIapNativeManager.iap_Call_MuteStatusUpdate(deviceHandle, muteStatus);
    }

    public long iap_getArtworkSize(int deviceHandle) {
        return mIapNativeManager.iap_getArtworkSize(deviceHandle);
    }

    public int iap_getArtwork(int deviceHandle, long trackindex, byte[] data, int length) {
        return mIapNativeManager.iap_getArtwork(deviceHandle, trackindex, data, length);
    }

    public void iap_BtComponentInfo(int deviceHandle, int enable) {
        mIapNativeManager.iap_BtComponentInfo(deviceHandle, enable);
    }

    public void iap_startBtConnectionUpdates(int deviceHandle) {
        mIapNativeManager.iap_startBtConnectionUpdates(deviceHandle);
    }

    public void iap_stopBtConnectionUpdates(int deviceHandle) {
        mIapNativeManager.iap_stopBtConnectionUpdates(deviceHandle);
    }

    public int iap_setAccessoryBtMacAddress(String btAddr, int deviceHandle) {
        return mIapNativeManager.iap_setAccessoryBtMacAddress(btAddr, deviceHandle);
    }

    public int iap_getA2dpConnectionStatus(int deviceHandle) {
        return mIapNativeManager.iap_getA2dpConnectionStatus(deviceHandle);
    }

    public int iap_getHfpConnectionStatus(int deviceHandle) {
        return mIapNativeManager.iap_getHfpConnectionStatus(deviceHandle);
    }

    public long iap_getBtProfile(int deviceHandle) {
        return mIapNativeManager.iap_getBtProfile(deviceHandle);
    }

    public int iap_getPlayStatus(int deviceHandle) {
        return mIapNativeManager.iap_getPlayStatus(deviceHandle);
    }

    public int iap_resetMediaList(int deviceHandle) {
        return mIapNativeManager.iap_ResetMediaList(deviceHandle);
    }

    public int iap_selectMediaList(int deviceHandle, int index, int level) {
        return mIapNativeManager.iap_SelectMediaList(deviceHandle, index, level);
    }

    public IpodMediaInfo iap_getMediaList(int deviceHandle, int start, int count) {
        return mIapNativeManager.iap_GetMediaList(deviceHandle, start, count);
    }

    public IpodMediaInfo iap_getNowPlayingList(int deviceHandle, int start, int count) {
        return mIapNativeManager.iap_GetNowPlayingList(deviceHandle, start, count);
    }

    public byte[] iap_getCertificationData() {
        return mIapNativeManager.iap_getCertificationData();
    }


    public int iap_getSigData(byte[] inSigData,
                              int inSigSize,
                              byte[] outSigData,
                              int outSigSize) {
        return mIapNativeManager.iap_getSigData(inSigData, inSigSize, outSigData, outSigSize);
    }


    public int iap_setLocationInfo(int deviceHandle, byte[] sentence, int sentenceLen) {
        return mIapNativeManager.iap_setLocationInfo(deviceHandle, sentence, sentenceLen);
    }


    public int iap_startTelephony(int deviceHandle) {
        return mIapNativeManager.iap_startTelephony(deviceHandle);
    }


    public int iap_stopTelephony(int deviceHandle) {
        return mIapNativeManager.iap_stopTelephony(deviceHandle);
    }


    public byte[] iap_Tele_GetRemoteId(int deviceHandle) {
        return mIapNativeManager.iap_Tele_GetRemoteId(deviceHandle);
    }


    public byte[] iap_Tele_GetDisplayName(int deviceHandle) {
        return mIapNativeManager.iap_Tele_GetDisplayName(deviceHandle);
    }


    public byte[] iap_Tele_GetCallUuid(int deviceHandle) {
        return mIapNativeManager.iap_Tele_GetCallUuid(deviceHandle);
    }


    public byte[] iap_Tele_GetLabel(int deviceHandle) {
        return mIapNativeManager.iap_Tele_GetLabel(deviceHandle);
    }

    public byte[] iap_Tele_GetCarrierName(int deviceHandle) {
        return mIapNativeManager.iap_Tele_GetCarrierName(deviceHandle);
    }

    public int iap_Eap_SendData(int deviceHandle, int sessionId, byte[] data, int datalen) {
        return mIapNativeManager.iap_Eap_SendData(deviceHandle, sessionId, data, datalen);
    }

    public int iap_StartIpodAudio(int deviceHandle, int audioCardId) {
        return mIapNativeManager.iap_StartIpodAudio(deviceHandle, audioCardId);
    }

    public int iap_StopIpodAudio(int deviceHandle) {
        return mIapNativeManager.iap_StopIpodAudio(deviceHandle);
    }

    public IpodId3Info iap_getTrackInfo(int deviceHandle, int index) {
        return mIapNativeManager.iap_GetTrackInfo(deviceHandle,index);
    }

    public int iap_playSongList(int handle, int trackIndex, String[] pidlist) {
        return mIapNativeManager.iap_playSongList(handle, trackIndex, pidlist);
    }

    public int iap_playCurrentAllSongs(int handle, int bchangeMode) {
        return mIapNativeManager.iap_playCurrentAllSongs(handle,bchangeMode);
    }

    public int iap_shufflePlayCurrentAllSongs(int handle, int bchangeMode) {
        return mIapNativeManager.iap_shufflePlayCurrentAllSongs(handle, bchangeMode);
    }

    public IpodMediaInfo iap_getSubContentsAllMediaItems(int handle, int startIndex, int count) {
        return mIapNativeManager.iap_getSubContentsAllMediaItems(handle, startIndex, count);
    }

    public CarPlayRecentInfo iap_GetCarPlayRecentList(int deviceHandle, int start, int count) {
        LogUtil.info(TAG, "iap_GetCarPlayRecentList");
        return mIapNativeManager.iap_GetCarPlayRecentList(deviceHandle, start, count);
    }

    public CarPlayFavoriteInfo iap_GetCarPlayFavoriteList(int deviceHandle, int start, int count) {
        LogUtil.info(TAG, "iap_GetCarPlayFavoriteList");
        return mIapNativeManager.iap_GetCarPlayFavoriteList(deviceHandle, start, count);
    }

    /**
     * Update vehicle status.
     *
     */
    public int iap_startVehicleStatus(int handle, int engineType, int isLowFuelWarning,
        int rangeWarningValid, int rangeTypeValid) {
        LogUtil.info(TAG, "iap_startVehicleStatus engineType: " + engineType);
        return mIapNativeManager.iap_startVehicleStatus(handle, engineType,
            isLowFuelWarning, rangeWarningValid, rangeTypeValid);
    }


    /**
     * Using to add route interface.
     *
     */
    public void iap_AddRouteForWirrelessCarPlay(int deviceHandle) {
        int ret = -1;
        if (!mHasAddRoute && mIapNativeManager != null) {
            ret = mIapNativeManager.iap_AddRouteForWirrelessCarPlay(deviceHandle);
            if (ret >= 0) {
                mHasAddRoute = true;
            }
        }
        LogUtil.info(TAG, "iap_AddRouteForWirrelessCarPlay mHasAddRoute:" + mHasAddRoute
            + " ret: " + ret);
    }

    /**
     * Using to delete route interface.
     *
     */
    public void iap_DeleteRouteForWirrelessCarPlay(int deviceHandle) {
        int ret = -1;
        if (mHasAddRoute && mIapNativeManager != null) {
            ret = mIapNativeManager.iap_DeleteRouteForWirrelessCarPlay(deviceHandle);
            // CACDF-133007 Clear mHasAddRoute even if delete route failed
            mHasAddRoute = false;
        }
        LogUtil.info(TAG, "iap_DeleteRouteForWirrelessCarPlay mHasAddRoute:" + mHasAddRoute
            + " ret: " + ret);
    }

    /**
     * Switch the USB interface to Designated mode.
     *
     * @param mode
     *         usb mode
     */
    public void switchUsbMode(int mode) {
        mIapNativeManager.iap_UsbRoleSwitch(mode);
    }

    /**
     * Close up of iap authentication.
     *
     * @param linkDevice
     *         Apply iap to operate a USB object.
     */
    public void closeIapAuthenticate(DeviceMirrorDevice linkDevice) {
        String devnode = mDeviceNode;

        if (linkDevice == null) {
            LogUtil.error(TAG, "closeIapAuthenticate linkDevice == null");
            return;
        }
        LogUtil.info(TAG, "closeIapAuthenticate linkDevice : " + linkDevice.toString());

        int deviceHandle = -1;
        if (linkDevice != null) {
            deviceHandle = linkDevice.getDeviceHandle();
        }
        iap_deinit(deviceHandle);
    }

    /**
     * Using to up carplay interface.
     *
     */
    public void upCarPlayNetInf(int isWifiConnected, int usbPort) {
        LogUtil.info(TAG, "upCarPlayNetInf");
        if (mIapNativeManager != null) {
            mIapNativeManager.iap_upCarPlayNetInf(isWifiConnected, usbPort);
        }
    }

    /**
     * Exec Shell Cmd.
     *
     * @param cmd
     *         cmd char
     */
    public void execShellCmd(String cmd) {
        LogUtil.info(TAG, "execShellCmd : " + cmd);
        if (mIapNativeManager != null) {
            mIapNativeManager.iap_ExecShellCmd(cmd);
        }
    }

    /**
     * Start info update.
     *
     * @param handle
     *       handle of connected device.
     */
    public void startInfoUpdate(int handle) {
        LogUtil.info(TAG, "startInfoUpdate");
        if (mIapNativeManager != null) {
            mIapNativeManager.iap_StartInfoUpdate(handle);
        }
    }

    /**
     *  This method is used to set bt dev class.
     *
     */
    public void iap_oobSetAccessoryBtDevClass(int deviceHandle, int devClass) {
        LogUtil.info(TAG, "iap_oobSetAccessoryBtDevClass : " + devClass);
        if (mIapNativeManager != null) {
            mIapNativeManager.iap_oobSetAccessoryBtDevClass(deviceHandle, devClass);
        }
    }

    /**
     *  This method is used to set oob info save result.
     *
     */
    public void iap_oobSetCompletionInfo(int deviceHandle, int compRes) {
        LogUtil.info(TAG, "iap_oobSetCompletionInfo : " + compRes);
        if (mIapNativeManager != null) {
            mIapNativeManager.iap_oobSetCompletionInfo(deviceHandle, compRes);
        }
    }

    /**
     *  This method is used to get oob link key.
     *
     */
    public CarPlayOobLinkKey iap_oobGetLinkKey(int deviceHandle) {
        LogUtil.info(TAG, "iap_oobGetLinkKey");
        if (mIapNativeManager != null) {
            return mIapNativeManager.iap_oobGetLinkKey(deviceHandle);
        }
        return null;
    }

    /**
     *  This method is used to set wifi info.
     *
     */
    public int iap_setAccWifiInfo(int deviceHandle, List<String> spList, int securityType,
                                  int channel) {
        LogUtil.info(TAG, "iap_setAccWifiInfo");
        if (spList.size() != SPLIST_NO) {
            LogUtil.info(TAG, "iap_setAccWifiInfo list size error");
            return -1;
        }
        String ssid = spList.get(0);
        String passwd = spList.get(1);

        if (mIapNativeManager != null) {
            return mIapNativeManager.iap_setAccWifiInfo(deviceHandle,
                ssid, passwd, ((securityType << SHIFT_LEN_8) + channel));
        }
        return -1;
    }

    /**
     *  This method is used to launch iphone carlife app.
     *
     */
    public int iap_RequestAppLaunch(int deviceHandle, String appBundId, int appLaunchMethod) {
        LogUtil.info(TAG, "iap_RequestAppLaunch");
        return mIapNativeManager.iap_RequestAppLaunch(deviceHandle, appBundId, appLaunchMethod);
    }

    /**
     * set Device node string.
     */
    public void setDeviceNode(String devNode) {
        mDeviceNode = devNode;
    }

    /**
     * set current carplay device handle.
     */
    public void setCurrentCpDeviceHandle(int deviceHandle) {
        // for CACAQ-15498, when gen2(226 MCA) and gen3, this function will be called.
        LogUtil.info(TAG, "setCurrentCpDeviceHandle " + deviceHandle);
        mCurrentCpDeviceHandle = deviceHandle;
    }

    /**
     * get current carplay device handle.
     */
    public int getCurrentCpDeviceHandle() {
        LogUtil.info(TAG, "getCurrentCpDeviceHandle " + mCurrentCpDeviceHandle);
        return mCurrentCpDeviceHandle;
    }

    /**
     * set ipod active status.
     */
    public void setIpodActiveStatus(boolean active) {
        LogUtil.info(TAG, "setIpodActiveStatus " + active);
        mIsIpodActive = active;
    }

    /**
     * get ipod active status.
     */
    public boolean getIpodActiveStatus() {
        LogUtil.info(TAG, "getIpodActiveStatus " + mIsIpodActive);
        return mIsIpodActive;
    }

    /**
     * set carplay active status.
     */
    public void setCpActiveStatus(boolean active) {
        LogUtil.info(TAG, "setCpActiveStatus " + active);
        mIsCpActive = active;
    }

    /**
     * get carplay active status.
     */
    public boolean getCpActiveStatus() {
        LogUtil.info(TAG, "getCpActiveStatus " + mIsCpActive);
        return mIsCpActive;
    }

    /**
     * get the notify is CarPlay.
     */
    public boolean getIsCpNotify(int handle) {
        boolean ret = false;
        if (mCurrentCpDeviceHandle == handle) {
            return true;
        }

        return ret;
    }

    public void setIsSupportCarPlayUseIpod(boolean isSupport) {
        LogUtil.info(TAG, "setIsSupportCarPlayUseIpod:" + isSupport);
        mIssupportCarPlayViaIpod = isSupport;
    }

    /**
     *  CarPlay Start Session.
     */
    public void iap_CarPlayStartSession(int deviceHandle, CarPlayStartSessionInfo startSessionInfo) {
        LogUtil.info(TAG, "Iap_CarPlayStartSession");
        mIapNativeManager.iap_CarPlayStartSession(deviceHandle, startSessionInfo);
    }
}
