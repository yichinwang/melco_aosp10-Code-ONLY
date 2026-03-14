/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AapController.java
/// @brief    AapController.
/// @details  AapController.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Message;
import android.os.Process;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.os.SystemClock;
import android.hardware.usb.UsbDevice;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiInfo;

import com.google.android.projection.proto.Protos.KeyCode;
import com.google.android.projection.proto.Protos.MessageStatus;
import com.google.android.projection.proto.Protos.SessionConfiguration;
import com.google.android.projection.proto.Protos.DriverPosition;
import com.google.android.projection.protocol.CarWifiStub;
import com.google.android.projection.protocol.GalReceiver;
import com.google.android.projection.protocol.Transport;
import com.google.android.projection.protocol.Transport.StopReason;
import com.google.android.projection.transport.TransportFactory;
import com.google.android.projection.transport.TransportFactory.FactoryHandle;
import com.google.android.projection.protocol.CarWifi;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audio.AapAudioManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.FocusReqType;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.bluetooth.AapBluetoothManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.bluetooth.AapRfcommConnection;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.navigation.NavigationFocusManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalInitParameter;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalIntegration;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.InstrumentClusterListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.vehicledata.VehicleDataManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.video.AapVideoManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.SurfaceData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.PhoneNotificationController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.MobileDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.input.HandleInputEvent;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.WifiConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.StateManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.decrypt.DecryptKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.FocusStateType;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.AapAudioFocusManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.InstrumentClusterListener.SentAaTbtInfoListener;

import java.lang.StringBuilder;
import java.util.BitSet;
import java.io.IOException;
import java.util.List;
import java.util.HashMap;
import java.util.Set;
import java.util.Map;
import java.util.Random;
import java.io.File;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public final class AapController implements TransportFactory.Callback {
    private static final String TAG = AapController.class.getSimpleName();
    private static final int MAX_FACTORY_ID_VALUE = 10000;
    private static final long KEY_CALLBACK_DEBOUNCE_DELAY = 500;
    public static final int[] DEFAULT_WIFI_5G_CHANNELS = {5180};

    private static final int  AAP_LONG_PRESS_MAX_TIME_COUNT = 50;
    private static final int  AAP_LONG_PRESS_MAX_TIME = 10;

    private boolean mIsVrKeyUp = false;
    private boolean mIsKeyDown = false;
    private boolean mIsJudgeLongPress = false;
    private boolean mIsSubscribeVr = false;

    /**
     * The thread check timeout of judge vr long press.
     */
    private JudgeLongPressThread mJudgeLongPressThread = null;

    /**
     * Finish Show Activity Broadcast Action Name.
     */
    private static final String FINISH_SHOW_ACTIVITY_ACTION
            = "com.mitsubishielectric.ahu.appservice.showprojection.displayactivity.RECEIVER_FINISH_ACTION";

    private boolean mIsStartSimulation = false;
    private boolean mIsConnecteDelay = false;
    private boolean mIsMdRequestConnect = false;
    private boolean mIsVrRunningInScreenOff = false;
    private boolean mIsInTcpSetup = false;
    private boolean mIsCancelConnect = false;
    private boolean mIsStartTcpServer = false;
    private boolean mIsStartGal = false;
    private boolean mIsVrLongPress = false;

    private long mLastNextKeyEventTime = 0;
    private long mLastPreKeyEventTime = 0;

    private static AapController mAapController;

    private final Object mLock = new Object();
    private final Object mStartTcpLock = new Object();
    private final Object mConnectingLock = new Object();
    private TransportFactory mTransportFactory;
    private FactoryHandle mTransportHandle;
    private Context mContext = null;
    private StatusChangeListener mStatusChangeListener;
    private Transport mTransport;
    private GalIntegration mGal; // protected by mLock.
    private VehicleDataManager mSensorDispatcher;
    private Handler mHandler;
    private AapVideoManager mAapVideoManager;
    private HandleInputEvent mHandleInputEvent;
    private AapBluetoothManager mAapBluetoothManager;
    private AapAudioManager mAapAudioManager;
    private InstrumentClusterListener mInstrumentClusterListener;
    private NavigationFocusManager mNavigationFocusManager;
    private CheckFirstUseThread mCheckFirstUseThread = null;
    private DeviceMirrorDevice mLinkDevice = null;
    private DeviceMirrorDevice mConnectingDevice = null;
    private Map<BluetoothDevice, AapRfcommConnection> mAapWirelessLinkMap
        = new HashMap<BluetoothDevice, AapRfcommConnection>();
    private DeviceMirrorConst.DeviceMirrorStatus mLinkStatus
        = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT;
    private HashMap<Integer, Integer> mChannelFrequencyMap = new HashMap<Integer, Integer>();
    private WifiConnectInfo mWifiConnectInfo = null;
    private DeviceMirrorConst.LinkErrorCode mFailedError = DeviceMirrorConst
            .LinkErrorCode.NO_ERROR_CODE;
    private Semaphore mWaitByebyeSemaphore = new Semaphore(0);
    private BluetoothConst.BtPhoneStatus mCurrentBtCallStatus = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
    private GalReceiver.CarInfo mCarInfo = null;

    private static int mCurrFactoryId = 0;
    private static int mCurrWifiPort = AapConfig.WIFI_PORT_FIRST;

    private WifiConfiguration mDefaultWifiInfo = null;
    private String mDefaultWifiMacAddress = null;
    private ResourceManager mResourceManager = null;
    private BluetoothController mBluetoothController = null;
    private VehicleDataProvider mVehicleDataProvider = null;
    private HardKeyManager mHardKeyManager = null;
    private int mCurKeyAction = 0;
    private int mHandleKeyAction = 0;
    private int mNotHandleKeyAction = 0;
    private boolean mIs500BevCar = false;
    private boolean mIsDuringRequestAoa = false;
    private boolean mIsSendFinishBroadcast = false;

    /**
     * Init main handler.
     */
    private void initHandler() {
        new Thread() {
            @Override
            public void run() {
                Looper.prepare();
                Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO);
                mHandler = new Handler();
                Looper.loop();
            }
        }.start();
    }

    public AapController() {
        mAapBluetoothManager = AapBluetoothManager.getInstance();
        initHandler();
    }

    /**
     * Get instance of aap controller.
     */
    public static synchronized AapController getInstance() {
        if (mAapController == null) {
            mAapController = new AapController();
        }
        return mAapController;
    }

    /**
     * init instance of manager.
     */
    public void init(VehicleDataProvider vehicleDataProvider,
        ResourceManager resourceManager,
        BluetoothController bluetoothController,
        HardKeyManager hardKeyManager) {
        mVehicleDataProvider = vehicleDataProvider;
        mResourceManager = resourceManager;
        mBluetoothController = bluetoothController;
        mHardKeyManager = hardKeyManager;
        mAapBluetoothManager.setBluetoothController(mBluetoothController);
        initChannelFrequencyMap();
    }

    /**
     * Init the Aap.
     */
    public void initAap(TransportFactory factory, int wifiPort) {
        LogUtil.info(TAG,"initAap is context:" + mContext + " wifiPort:" + wifiPort);
        initCarInfo();
        mIsSendFinishBroadcast = false;
        mCurrFactoryId++;
        if (mCurrFactoryId > MAX_FACTORY_ID_VALUE) {
            mCurrFactoryId = 0;
        }
        mWaitByebyeSemaphore = new Semaphore(0);
        mAapBluetoothManager.setAapController(getInstance());
        mAapVideoManager = AapVideoManager.getInstance();
        mAapAudioManager = AapAudioManager.getInstance();
        mHandleInputEvent = HandleInputEvent.getInstance(mContext);
        mInstrumentClusterListener = InstrumentClusterListener.getInstance(
            SubDisplayManager.getInstance());
        LogUtil.info(TAG,"InstrumentClusterListener.getInstance");
        mInstrumentClusterListener.registerSentAaTbtInfoListenerr(mSentAaTbtInfoListener);
        mInstrumentClusterListener.setContext(mContext);
        mSensorDispatcher = VehicleDataManager.getInstance();
        registerVideoDataListener();
        mCurrWifiPort = wifiPort;
        mIsInTcpSetup = false;
        mIsCancelConnect = false;
        mIsVrLongPress = false;
        synchronized (this) {
            if (factory == null) {
                mTransportFactory = TransportFactory.builder().setContext(mContext)
                    .setTcpListenPort(mCurrWifiPort)
                    .setFactoryId(mCurrFactoryId).build();
                LogUtil.info(TAG, "initAap mCurrFactoryId:" + mCurrFactoryId);
            } else {
                mTransportFactory = factory;
            }
        }
        if (mVehicleDataProvider != null) {
            String vehicleMode = mVehicleDataProvider.getVehicleMode();
            if (vehicleMode != null && vehicleMode.equals(VehicleConst.BEV_332)) {
                mIs500BevCar = true;
            } else {
                mIs500BevCar = false;
            }
        }
        mGal = GalIntegration.getInstance();
        mSensorDispatcher.initSensorManager(mContext, mGal, mVehicleDataProvider);
        mNavigationFocusManager = NavigationFocusManager.getInstance(mGal, mContext);
        mAapBluetoothManager.setResourceManager(mResourceManager);
        mFailedError = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
        StateManager.getInstance().resetAllState();
    }

    /**
     * Cancel wireless AA.
     *
     * @param device link device info.
     */
    public void cancelConnect(DeviceMirrorDevice device) {
        LogUtil.info(TAG,"cancelConnect device:" + device);
        LogUtil.info(TAG,"cancelConnect mIsInTcpSetup:" + mIsInTcpSetup);
        if (mIsInTcpSetup) {
            LogUtil.info(TAG, "cancelConnect in waiting MD connect TCP, Skip it");
        } else {
            mIsCancelConnect = true;
            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_DEACTIVATED;
            if (mStatusChangeListener != null) {
                mStatusChangeListener.onPhoneManagerStatusChanged(device, mLinkStatus,
                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
            }
        }
    }

    private static final int SPLIT_MAC_ADDRESS_INDEX_0 = 0;
    private static final int SPLIT_MAC_ADDRESS_INDEX_3 = 3;
    private static final int SPLIC_MAC_ADDRESS_LENGTH = 6;

    /**
     * Get wifi ap mac address according to wifi mac address.
     */
    public static String getDefaultWifiApMac(String wifiMac) {
        LogUtil.debug(TAG, "getDefaultWifiApMac wifiMac: " + wifiMac);
        String[] splitMacAddress = wifiMac.split(":");
        if (splitMacAddress.length == SPLIC_MAC_ADDRESS_LENGTH) {
            if (splitMacAddress[SPLIT_MAC_ADDRESS_INDEX_0].equals("00")) {
                splitMacAddress[SPLIT_MAC_ADDRESS_INDEX_0] = "02";
            }
            if (splitMacAddress[SPLIT_MAC_ADDRESS_INDEX_3].equals("fd")) {
                splitMacAddress[SPLIT_MAC_ADDRESS_INDEX_3] = "7e";
            }
            StringBuilder modified = new StringBuilder();
            int index = 0;
            for (index = 0; index < SPLIC_MAC_ADDRESS_LENGTH - 1; index++) {
                modified.append(splitMacAddress[index]);
                modified.append(":");
            }
            modified.append(splitMacAddress[index]);
            String modifiedMac = modified.toString();
            LogUtil.debug(TAG, "getDefaultWifiApMac modified mac: " + modifiedMac);
            return modifiedMac;
        } else {
            LogUtil.error(TAG, "Invalid mac wifi address: " + wifiMac);
            return null;
        }
    }

    /**
     * Get current wifi port.
     */
    public static int getCurrWifiPort() {
        LogUtil.info(TAG, "getCurrWifiPort " + mCurrWifiPort);
        return mCurrWifiPort;
    }

    /**
     * Get current wifi port.
     */
    public WifiConnectInfo getWifiApInfo() {
        return mWifiConnectInfo;
    }

    /**
     * Get the reason for sending WifiStartRequest.
     */
    public String getStartRequestReason() {
        String startRequestReasonStr = null;
        if (mStatusChangeListener != null && mConnectingDevice != null) {
            startRequestReasonStr = mStatusChangeListener.getStartRequestReason(mConnectingDevice.getDeviceId());
        }
        return startRequestReasonStr;
    }

    /**
     * Get the sensor isavailable through the sensorType CACSS-13458.
     */
    public boolean getSensorIsAvailable(int sensorFeatureId) {
        boolean isAvailable = false;
        if (mStatusChangeListener != null) {
            isAvailable = mStatusChangeListener.getSensorIsAvailable(sensorFeatureId);
        }
        return isAvailable;
    }

    // for test start;

    private SurfaceData mSurfaceData;
    private DeviceMirrorConst.ShowMode mShowMode;
    public static final String NAVI_SIMULATION_TEST_START = "AAP_NAVI_SIMULATION_TEST_START";
    public static final String NAVI_SIMULATION_TEST_END = "AAP_NAVI_SIMULATION_TEST_END";
    public static final String DUMP_AUDIO_TEST_START = "AAP_DUMP_AUDIO_TEST_START";
    public static final String DUMP_AUDIO_TEST_END = "AAP_DUMP_AUDIO_TEST_END";

    private BroadcastReceiver reveiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            LogUtil.info(TAG, "Test: action:" + action);
            if (action.equals(NAVI_SIMULATION_TEST_START)) {
                LogUtil.info(TAG, "Test: onReceive AAP_NAVI_SIMULATION_TEST_START");
                if (mSensorDispatcher != null && !mIsStartSimulation) {
                    LogUtil.info(TAG,"Test: startSimulationGuidance mIsStartSimulation:"
                            + mIsStartSimulation);
                    mSensorDispatcher.startSimulationGuidance();
                    mIsStartSimulation = true;
                }
            }
            if (action.equals(NAVI_SIMULATION_TEST_END)) {
                LogUtil.info(TAG, "Test: onReceive AAP_NAVI_SIMULATION_TEST_END");
                if (mSensorDispatcher != null && mIsStartSimulation) {
                    LogUtil.info(TAG,"Test: stopSimulationGuidance mIsStartSimulation:"
                            + mIsStartSimulation);
                    mSensorDispatcher.stopSimulationGuidance();
                    mIsStartSimulation = false;
                }
            }
            if (action.equals(DUMP_AUDIO_TEST_START)) {
                LogUtil.info(TAG, "Test: onReceive AAP_DUMP_AUDIO_TEST_START");
                if (mAapAudioManager != null) {
                    LogUtil.info(TAG,"Test: Start dumping audio !");
                    mAapAudioManager.setTtsStreamSwitcher(true);
                    mAapAudioManager.setMediaStreamSwitcher(true);
                    mAapAudioManager.setRecorderStreamSwitcher(true);
                }
            }
            if (action.equals(DUMP_AUDIO_TEST_END)) {
                LogUtil.info(TAG, "Test: onReceive AAP_DUMP_AUDIO_TEST_END");
                if (mAapAudioManager != null) {
                    LogUtil.info(TAG,"Test: Stop dumping audio !");
                    mAapAudioManager.setTtsStreamSwitcher(false);
                    mAapAudioManager.setMediaStreamSwitcher(false);
                    mAapAudioManager.setRecorderStreamSwitcher(false);
                    mAapAudioManager.closeDataFile();
                }
            }
        }
    };

    private void registerReceiver() {
        LogUtil.info(TAG,"Test: register receiver!");
        IntentFilter intent = new IntentFilter();
        intent.addAction(NAVI_SIMULATION_TEST_START);
        intent.addAction(NAVI_SIMULATION_TEST_END);
        intent.addAction(DUMP_AUDIO_TEST_START);
        intent.addAction(DUMP_AUDIO_TEST_END);
        mContext.registerReceiver(reveiver,intent);
    }

    /**
     * Get current connext.
     *
     * @param context context.
     */
    public void setContext(Context context) {
        mContext = context;
    }

    /**
     * for test.
     */
    public void setVideoInfo(DeviceMirrorDevice linkDevice, DeviceMirrorConst.ShowMode showMode,
                             SurfaceData surfaceData) {
        LogUtil.info(TAG,"setVideoInfo surface:" + surfaceData.getSurface());
        mSurfaceData = surfaceData;
        mShowMode = showMode;
    }
    // for test end;

    /**
     * Hu request show video.
     * @param linkDevice link device info.
     * @return show state.
     */
    public int show(DeviceMirrorDevice linkDevice, DeviceMirrorConst.ShowMode showMode,
                             SurfaceData surfaceData) {
        LogUtil.info(TAG,"showVideo surface :" + surfaceData.getSurface()
            + " Width:" + surfaceData.getWidth()
            + " Height:" + surfaceData.getHeight());
        if (mAapVideoManager != null && isAapConnected()) {
            mAapVideoManager.showVideo(surfaceData.getSurface(),
                surfaceData.getWidth(), surfaceData.getHeight());
        }
        return 0;
    }

    /**
     * Hu request hide video.
     * @param linkDevice link device info.
     * @return hide state.
     */
    public int hide(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG,"hide video is invoke~");
        if (mAapVideoManager != null && isAapConnected()) {
            mAapVideoManager.hideVideo();
        }
        return 0;
    }

    /**
     * Hu send toch event.
     * @param event touch motionevnet.
     */
    public void screenTouchEvent(MotionEvent event) {
        if (mHandleInputEvent != null && isAapConnected()) {
            mHandleInputEvent.onTouch(event);
        }
    }

    /**
     * Hu send  hardkey event.
     * @param event keyevent.
     */
    public void hardKeyEvent(KeyEvent event) {

    }

    /**
     * Hu finish setup wifi channel.
     * @param wifiConnectInfo.
     */
    public void notifiWifiChannelSetupFinish(WifiConnectInfo wifiConnectInfo,
        boolean isSuccess) {
        if (!isSuccess) {
            LogUtil.info(TAG, "notifiWifiChannelSetupFinish failed:" + isSuccess);
            if (mConnectingDevice != null) {
                mLinkStatus = DeviceMirrorConst
                    .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
                if (mStatusChangeListener != null) {
                    mStatusChangeListener.onPhoneManagerStatusChanged(mConnectingDevice, mLinkStatus,
                        DeviceMirrorConst.LinkErrorCode.ERROR_WIFI_START_FAILED);
                }
                LogUtil.info(TAG, "notifiWifiChannelSetupFinish failed mIsMdRequestConnect:"
                    + mIsMdRequestConnect);
                if (mIsMdRequestConnect) {
                    mIsMdRequestConnect = false;
                    AapRfcommConnection rfcomm = mAapWirelessLinkMap.get(
                                    mConnectingDevice.getBluetoothDevice());
                    LogUtil.info(TAG, "notifiWifiChannelSetupFinish failed rfcomm:"
                        + rfcomm);
                    if (rfcomm != null) {
                        rfcomm.sendMdStartFailedResponse();
                    }
                }
            }
            return;
        }

        if (wifiConnectInfo != null) {
            mWifiConnectInfo = wifiConnectInfo;
            LogUtil.info(TAG, "notifiWifiChannelSetupFinish mWifiConnectInfo:" + mWifiConnectInfo);
        }
        if (mConnectingDevice == null || mConnectingDevice.getBluetoothDevice() == null) {
            LogUtil.error(TAG, "notifiWifiChannelSetupFinish invalid mConnectingDevice: "
                + mConnectingDevice);
            return;
        }
        if (wifiConnectInfo == null) {
            LogUtil.info(TAG, "ap setup wifiConnectInfo is null ,connect failed");
            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_CONNECT_FAILED;
            if (mStatusChangeListener != null) {
                mStatusChangeListener.onPhoneManagerStatusChanged(mConnectingDevice, mLinkStatus,
                    DeviceMirrorConst.LinkErrorCode.ERROR_WIFI_START_FAILED);
            }
            return;
        }
        AapRfcommConnection connection = mAapWirelessLinkMap.get(
            mConnectingDevice.getBluetoothDevice());
        if (connection != null) {
            LogUtil.info(TAG, "notifiWifiChannelSetupFinish start");
            connection.wifiApSetUpFinish(wifiConnectInfo);
        } else {
            LogUtil.error(TAG, "notifiWifiChannelSetupFinish invalid rfcomm connection: "
                + mConnectingDevice.getBluetoothDevice());
        }
    }

    /**
     * Update wifi AP info when it's changed.
     * @param device.
     */
    public void notifyMdWirelessAaStart(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "notifyMdWirelessAaStart device:" + device);
        if (device != null) {
            if (mIsMdRequestConnect) {
                AapRfcommConnection connection = mAapWirelessLinkMap.get(
                        device.getBluetoothDevice());
                if (connection != null) {
                    LogUtil.info(TAG, "notifyMdWirelessAaStart");
                    connection.notifyMdWirelessAaStart(device);
                }
            }
        }
    }

    /**
     * Update wifi AP info when it's changed.
     */
    public void updateWifiApInfo(WifiConnectInfo wifiConnectInfo) {
        if (wifiConnectInfo != null) {
            mWifiConnectInfo = wifiConnectInfo;
            LogUtil.info(TAG, "updateWifiApInfo mWifiConnectInfo:" + mWifiConnectInfo);
            if (mIsMdRequestConnect) {
                AapRfcommConnection connection = mAapWirelessLinkMap.get(
                    mConnectingDevice.getBluetoothDevice());
                if (connection != null) {
                    LogUtil.info(TAG, "updateWifiApInfo start");
                    connection.wifiApSetUpFinish(wifiConnectInfo);
                }
            }
        }
    }

    /**
     * Update wireless socket.
     * @param bluetoothSocket bluetoothSocket.
     */
    public void updateWirelessSocket(BluetoothSocket bluetoothSocket) {
        LogUtil.verbose(TAG, "updateWirelessSocket socket: " + bluetoothSocket);
        if (bluetoothSocket != null) {
            AapRfcommConnection connection = mAapWirelessLinkMap.get(
                bluetoothSocket.getRemoteDevice());
            if (connection != null) {
                connection.updateWirelessSocket(bluetoothSocket);
            }
        }
    }

    /**
     * Update wireless device.
     * @param linkDevice link device info.
     */
    public void updateWirelessDevice(DeviceMirrorDevice linkDevice) {
        LogUtil.verbose(TAG, "updateWirelessDevice linkDevice: " + linkDevice);
        mConnectingDevice = linkDevice;
    }

    /**
     * Connect wireless delay.
     * @param bluetoothSocket bluetoothSocket.
     * @param linkDevice link device info.
     */
    public void connectWirelessDelay(BluetoothSocket bluetoothSocket,
        DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "connectWirelessDelay is invoke");
        mIsConnecteDelay = true;
        mConnectingDevice = linkDevice;
        checkSupportAapWireless(bluetoothSocket, linkDevice);
        synchronized (mStartTcpLock) {
            LogUtil.info(TAG, "connectWirelessDelay mIsCancel:" + mIsCancelConnect
                + " start Get socket:" + mIsStartTcpServer);
            if (!mIsStartTcpServer) {
                mIsStartTcpServer = true;
                initAap(null, AapConfig.WIFI_PORT_FIRST);
                if (!mIsCancelConnect) {
                    startTcpServerMode();
                } else {
                    mIsCancelConnect = false;
                }
            } else {
                LogUtil.info(TAG, "connectWirelessDelay clear mFailedError status");
                mFailedError = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
            }
        }
    }

    /**
     * Check device if support wireless AA.
     * @param bluetoothSocket bluetoothSocket.
     * @param linkDevice link device info.
     */
    public boolean checkSupportAapWireless(BluetoothSocket bluetoothSocket,
        final DeviceMirrorDevice linkDevice) {
        LogUtil.verbose(TAG, "checkSupportAapWireless socket: " + bluetoothSocket);
        LogUtil.verbose(TAG, " linkDevice: " + linkDevice);
        LogUtil.verbose(TAG, " mAapBluetoothManager:" + mAapBluetoothManager);
        if (linkDevice == null) {
            LogUtil.info(TAG, "checkSupportAapWireless linkDevice is null");
            return false;
        }
        AapRfcommConnection connection = getRfcommConnection(linkDevice, bluetoothSocket);
        if (connection != null) {
            connection.sendVersionRequestMessage();
            return true;
        } else {
            return false;
        }
    }

    /**
      * Get corresponding AapRfcommConnection of a BluetoothDevice.
      *
      */
    public AapRfcommConnection getRfcommConnection(
        DeviceMirrorDevice device, BluetoothSocket bluetoothSocket) {
        LogUtil.debug(TAG, "getRfcomm device: " + device);
        LogUtil.debug(TAG, "getRfcomm socket: " + bluetoothSocket);
        if (device == null) {
            LogUtil.error(TAG, "Invalid device to get rfcomm connection");
            return null;
        }
        BluetoothDevice btDevice = device.getBluetoothDevice();
        if (btDevice == null) {
            LogUtil.error(TAG, "Invalid bt device to get rfcomm connection");
            return null;
        }
        AapRfcommConnection connection = mAapWirelessLinkMap.get(btDevice);
        if (connection != null) {
            LogUtil.debug(TAG, "Already has a connection for bt device: " + btDevice);
            if (bluetoothSocket != null) {
                LogUtil.info(TAG, "Update rfcomm connection: " + connection
                    + " with a new socket: " + bluetoothSocket);
                connection.updateWirelessSocket(bluetoothSocket);
            }
            return connection;
        } else {
            LogUtil.debug(TAG, "Create a new connection for bt device:" + btDevice);
            AapRfcommConnection rfcommConnection = new AapRfcommConnection(
                device, bluetoothSocket);
            mAapWirelessLinkMap.put(btDevice, rfcommConnection);
            rfcommConnection.registerRfcommConnectCallbacks(
                new AapRfcommConnection.RfcommConnectCallbacks() {

                    @Override
                    public void notifyConnetTimeout(DeviceMirrorDevice device) {
                        LogUtil.info(TAG, "notifyConnetTimeout : " + device);
                        LogUtil.info(TAG, "notifyConnetTimeout Connecting: "
                            + mConnectingDevice);
                        if (mConnectingDevice != null
                            && mConnectingDevice.equals(device)) {
                            if (mLinkStatus == DeviceMirrorConst
                                .DeviceMirrorStatus.LINK_STATUS_ACTIVATING) {
                                if (mTransportHandle != null) {
                                    try {
                                        mTransportHandle.interrupt();
                                    } catch (Exception exception) {
                                        LogUtil.warning(TAG, "Failed to interrupt tcp "
                                                +  exception.toString());
                                    }
                                }
                            }
                            mLinkStatus = DeviceMirrorConst
                                .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
                            if (mStatusChangeListener != null) {
                                mStatusChangeListener.onPhoneManagerStatusChanged(device, mLinkStatus,
                                    DeviceMirrorConst.LinkErrorCode.ERROR_WIFI_START_FAILED);
                            }
                        }
                    }

                    @Override
                    public void notifyWifiSupportState(DeviceMirrorDevice device,
                        boolean support, String seriNum) {
                        LogUtil.info(TAG, "notifyWifiSupportState support:" + support
                            + " seriNum:" + seriNum + " linkDevice:" + device);
                        LogUtil.info(TAG, "mIsConnecteDelay:" + mIsConnecteDelay
                            + " mIsMdRequestConnect:" + mIsMdRequestConnect
                            + " mLinkStatus:" + mLinkStatus);
                        if (mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                                .LINK_STATUS_ACTIVATED) {
                            if (device != null) {
                                device.setStatus(mLinkStatus.ordinal());
                            }
                        }
                        if (mStatusChangeListener != null) {
                            mStatusChangeListener.notifiSupportAapWirelessResult(
                                device, support, seriNum);
                        }
                        if (mIsMdRequestConnect) {
                            mIsConnecteDelay = false;
                        }
                        if (mIsConnecteDelay && mConnectingDevice != null
                            && mConnectingDevice.equals(device)) {
                            mIsConnecteDelay = false;
                            connecting(mConnectingDevice);
                        }
                    }

                    @Override
                    public void notifySetupTcpConnect(DeviceMirrorDevice device,
                        boolean isMdRequest) {
                        LogUtil.info(TAG, "notifySetupTcpConnect start:" + isMdRequest
                            + " is md connect: " + mIsMdRequestConnect
                            + " is Cancel: " + mIsCancelConnect);
                        LogUtil.info(TAG, "SetupTcp device: " + device);
                        if (mConnectingDevice != null && mConnectingDevice.equals(device)) {
                            if (!mIsCancelConnect) {
                                startTcpServerMode();
                            }
                            if (mIsCancelConnect) {
                                mIsCancelConnect = false;
                            }
                        }
                    }

                    @Override
                    public void notifyRfcommDisconnect(DeviceMirrorDevice device) {
                        LogUtil.info(TAG, "notifyRfcommDisconnect start:" + device
                            + " mIsInTcpSetup:" + mIsInTcpSetup);
                        if (device != null) {
                            delRfcommConnection(device.getBluetoothDevice());
                        }
                        if (mStatusChangeListener != null) {
                            mStatusChangeListener.onVehicleReqRfcommDisconnect(device);
                        }
                        if ((!mIsInTcpSetup || mIsConnecteDelay)
                            && device != null
                            && mConnectingDevice != null
                            && mConnectingDevice.equals(device)
                            && mConnectingDevice.isWireLessLink()
                            && mConnectingDevice.getStatus() == DeviceMirrorConst
                            .DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()) {
                            mIsConnecteDelay = false;
                            LogUtil.debug(TAG,
                                "RFCOMM is disconnected notify connect failed");
                            mFailedError = DeviceMirrorConst.LinkErrorCode.ERROR_TCP_CONNECTION_FAILURE;
                            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
                            if (mStatusChangeListener != null) {
                                mStatusChangeListener.onPhoneManagerStatusChanged(
                                    device, mLinkStatus, mFailedError);
                            }
                        }
                    }

                    @Override
                    public void notifyMdRequestWifiStart(DeviceMirrorDevice device, boolean isTimeout) {
                        LogUtil.info(TAG, "notifyMdRequestWifiStart isTimeout:" + isTimeout
                                + " device:" + device);
                        mIsMdRequestConnect = true;
                        if (mStatusChangeListener != null && !isTimeout) {
                            mStatusChangeListener.onPhoneManagerSetupWifiAp(device, true);
                        }
                        if (mStatusChangeListener != null) {
                            mStatusChangeListener.notifyMdRequestWifiStart(device, isTimeout);
                        }
                    }

                    @Override
                    public int[] getWifiChannels() {
                        int[] channels =  getSupportedChannels();
                        return changeChannelToFrequency(channels);
                    }

                });
            return rfcommConnection;
        }
    }

    /**
      * Delete the AapRfcommConnection of a BluetoothDevice.
      *
      */
    public void delRfcommConnection(BluetoothDevice device) {
        LogUtil.info(TAG, "delRfcommConnection device: " + device);
        AapRfcommConnection connection = mAapWirelessLinkMap.get(device);
        if (connection != null) {
            connection.unRegisterRfcommConnectCallbacks();
            mAapWirelessLinkMap.remove(device);
        }
    }

    /**
      * This method is notify Bt Discovery Finished.
      *
      */
    public void notifyBtDiscoveryFinished() {
        LogUtil.info(TAG, "notifyBtDiscoveryFinished is invoke!");
    }

    /**
      * This method is notify Bt phone state.
      *
      */
    public void notifyPhoneCallState(boolean callstate) {
        AapAudioFocusManager.getInstance().notifyPhoneCallState(callstate);
        if (GalReceiver.VOICE_RECOGNITION_STATE_STARTED
            == StateManager.getInstance().getVoiceSessionState()) {
            mAapAudioManager.pauseAudioRecorder();
        }
    }

    /**
      * This method is only used by Aap.
      * Notifi Android Auto the status of Aoa switch.
      *
      * @param aoaStatus StatusConst.AoaStatus value.
      * @param linkDevice the linkdevice info.
      */
    public void notifyAoaSwitchResult(StatusConst.AoaStatus aoaStatus,
        DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG,"notifyAoaSwitchResult state:" + aoaStatus
            + " device: " + linkDevice);
        LogUtil.info(TAG,"notifyAoaSwitchResult linkDevice:" + mConnectingDevice);
        if (linkDevice == null) {
            LogUtil.error(TAG, "notifyAoaSwitchResult invalid device");
            if (mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING) {
                mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
            }
            return;
        }
        if (aoaStatus == StatusConst.AoaStatus.AOA_STATUS_SUCCESS) { //success
            if (linkDevice != null && linkDevice.equals(linkDevice)) {
                LogUtil.info(TAG,"notifyAoaSwitchResult linkType:"
                    + linkDevice.getLinkType()
                    + " mIsDuringRequestAoa:" + mIsDuringRequestAoa);
                if (!mIsDuringRequestAoa) {
                    return;
                }
                mIsDuringRequestAoa = false;
                if (linkDevice.getLinkType()
                    == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal()) {
                    mConnectingDevice = linkDevice;
                    LogUtil.info(TAG, "startHostMode start");
                    startHostMode(mConnectingDevice.getUsbDevice());
                }
            }
        } else { //failed
            LogUtil.info(TAG,"AOA change failed");
            if (mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING) {
                mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
            }
        }
    }

    /**
     * CarLife, CarPlay, and AndroidAuto implement their own connection.
     *
     * @param device link device info.
     * @return connect state
     */
    public DeviceMirrorConst.DeviceMirrorStatus connecting(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "Start connect with mLinkStatus:" + mLinkStatus);
        if (device != null) {
            if (mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING) {
                LogUtil.info(TAG, "Start connect durring disconneting, return failed");
                return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
            }
            LogUtil.info(TAG, "connecting type:" + device.getLinkType());
            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING;
            mConnectingDevice = device;
            if (mStatusChangeListener != null) {
                mStatusChangeListener.onPhoneManagerStatusChanged(mConnectingDevice, mLinkStatus,
                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
            }
            synchronized (mConnectingLock) {
                if (mLinkStatus != DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING) {
                    LogUtil.info(TAG, "Start connect durring disconneting, return");
                    return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
                }
                LogUtil.info(TAG, "Start connecting");
                if (device.getLinkType() == DeviceMirrorConst.DeviceMirrorType
                        .DEVICE_MIRROR_TYPE_WIRE.ordinal()) {
                    initAap(null, AapConfig.WIFI_PORT_FIRST);
                    mIsDuringRequestAoa = true;
                    LogUtil.info(TAG, "connecting onVehicleReqAoaMode Start");
                    if (mStatusChangeListener != null) {
                        mStatusChangeListener.onVehicleReqAoaMode(device,
                            DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO);
                    }
                    LogUtil.info(TAG, "connecting onVehicleReqAoaMode end");
                } else if (device.getLinkType() == DeviceMirrorConst.DeviceMirrorType
                        .DEVICE_MIRROR_TYPE_WIRELESS.ordinal()) {
                    synchronized (mStartTcpLock) {
                        LogUtil.info(TAG, "connecting mIsCancelConnect:" + mIsCancelConnect
                            + " start Get socket:" + mIsStartTcpServer);
                        if (!mIsStartTcpServer) {
                            mIsStartTcpServer = true;
                            initAap(null, AapConfig.WIFI_PORT_FIRST);
                            if (!mIsCancelConnect) {
                                startTcpServerMode();
                            } else {
                                mIsCancelConnect = false;
                            }
                        } else {
                            LogUtil.info(TAG, "connecting clear mFailedError status");
                            mFailedError = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
                        }
                    }
                    if (mStatusChangeListener != null) {
                        mStatusChangeListener.onPhoneManagerSetupWifiAp(mConnectingDevice, false);
                    }
                    connectHfpDuringRfcommConnected(mConnectingDevice.getBluetoothDevice());
                }
            }
            return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING;
        }
        return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
    }

    /**
     * CarLife, CarPlay, and AndroidAuto implement their own disconnect.
     *
     * @param device link device info.
     * @return connect state
     */
    public DeviceMirrorConst.DeviceMirrorStatus disconnecting(DeviceMirrorDevice device) {
        LogUtil.verbose(TAG,"Start disconnect mLinkStatus: " + mLinkStatus
            + " mIsStartGal:" + mIsStartGal);
        if (device != null) {
            if (device.isWireLessLink()) {
                if (mTransportHandle != null) {
                    try {
                        LogUtil.info(TAG, "disconnecting interrupt get tcp socket");
                        mTransportHandle.interrupt();
                    } catch (Exception exception) {
                        LogUtil.warning(TAG, "disconnecting attempt to establish"
                                +  exception.toString());
                    }
                }
            } else if (device.isWireLink()) {
                mIsDuringRequestAoa = false;
            }
        }
        if (isAapConnected()) {
            if (mGal != null && mGal.galReceiver != null) {
                mGal.galReceiver.sendByeByeRequest(GalReceiver.BYEBYE_REASON_USER_SELECTION);
            }
            try {
                if (mWaitByebyeSemaphore != null && mWaitByebyeSemaphore.tryAcquire(
                        AapConfig.WAIT_TIME_BYE_RESPONSE_TIMEOUT, TimeUnit.MILLISECONDS)) {
                    LogUtil.info(TAG, "disconnecting byebye response wait 2s");
                } else {
                    LogUtil.info(TAG, "disconnecting byebye Timeout wait 2s");
                }
            } catch (InterruptedException exception) {
                LogUtil.info(TAG, "disconnecting byebye InterruptedException");
                Thread.currentThread().interrupt();
            }
            synchronized (mLock) {
                if (mGal != null) {
                    mGal.stop(StopReason.HU_BYEBYE);
                }
                if (mTransport != null) {
                    LogUtil.info(TAG, "disconnecting release mTransport stop in synchroniezed lock");
                    mTransport.stopTransport(StopReason.HU_BYEBYE);
                }
            }
        } else {
            synchronized (mConnectingLock) {
                if (mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING) {
                    mConnectingDevice = device;
                    if (mIsStartGal) {
                        synchronized (mLock) {
                            LogUtil.info(TAG, "disconnecting stop Gal in synchroniezed lock");
                            if (mGal != null) {
                                mGal.stop(StopReason.CONNECTION_TERMINATED);
                            }
                            if (mTransport != null) {
                                mTransport.stopTransport(StopReason.CONNECTION_DISCONNECTED);
                            }
                        }
                    } else {
                        LogUtil.info(TAG, "disconnecting notify failed status");
                        mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
                        DeviceMirrorConst.LinkErrorCode errorCode
                            = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
                        releaseConnection(errorCode);
                        if (mStatusChangeListener != null) {
                            mStatusChangeListener.onPhoneManagerStatusChanged(mConnectingDevice,
                                mLinkStatus, errorCode);
                        }
                        mConnectingDevice = null;
                    }
                } else {
                    LogUtil.info(TAG, "disconnecting  status is not activating, notify failed status");
                    DeviceMirrorConst.LinkErrorCode errorCode
                        = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
                    releaseConnection(errorCode);
                    if (mStatusChangeListener != null) {
                        mStatusChangeListener.onPhoneManagerStatusChanged(mConnectingDevice,
                            mLinkStatus, errorCode);
                    }
                    mConnectingDevice = null;
                }
            }
        }
        return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AVAILABLE;
    }

    /**
     * Get CarPlay Connect Type.
     *
     * @return current carplay connect type.
     */
    public int getCarPlayConnectType() {
        return DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_NULL
            .ordinal();
    }


    /**
     * This method is only used by Aap.
     * ims Phone status change.
     *
     * @param status ims phone status.
     */
    public void onImsPhoneCallState(BluetoothConst.BtPhoneStatus status) {
        LogUtil.verbose(TAG,"onImsPhoneCallState is invoke status:" + status);
        if (!isAapConnected()) {
            LogUtil.info(TAG,"AA is not connect updateImsPhoneStatus:" + status);
            AapAudioFocusManager.updateImsPhoneStatus(status);
        } else {
            if (mAapBluetoothManager != null) {
                mAapBluetoothManager.onImsPhoneCallState(status);
            }
        }
    }

    /**
     * This method is only used by Aap.
     * Bt Phone status change.
     *
     * @param address Bt phone address.
     * @param status Bt phone status.
     */
    public void onPhoneStatusChange(String address,
        BluetoothConst.BtPhoneStatus status) {
        mCurrentBtCallStatus = status;
        LogUtil.verbose(TAG,"onPhoneStatusChange status is:" + status);
        LogUtil.debug(TAG, "onPhoneStatusChange: "
            + StateManager.getInstance().getPhoneRunningInPowerOffState()
            + " " + StateManager.getInstance().isVideoShowing());
        PhoneNotificationController.getInstance().updatePhoneStatus(address, status);
        boolean isVrRunningInPowerOff = StateManager.getInstance()
            .getVrRunningInPowerOffState();
        boolean isPhoneStateByRunningVr = StateManager.getInstance()
            .getPhoneStateByRunningVr();
        LogUtil.debug(TAG, "onPhoneStatusChange isVrRunningInPowerOff: "
            + isVrRunningInPowerOff
            + " isPhoneStateByRunningVr:" + isPhoneStateByRunningVr);
        if (mResourceManager != null) {
            if (isVrRunningInPowerOff || isPhoneStateByRunningVr) {
                if (status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE) {
                    StateManager.getInstance().setVrRunningInPowerOffState(false);
                    StateManager.getInstance().setPhoneStateByRunningVr(false);
                    LogUtil.info(TAG, "onPhoneStatusChange set phone call STATUS_OFF");
                    mResourceManager.phoneCallStateChanged(
                        ResourceConst.PhoneStatus.STATUS_OFF);
                }
            }
        }
        if (!isAapConnected()) {
            LogUtil.info(TAG,"AA is not connect, updateBtPhoneStatus:" + status);
            AapAudioFocusManager.updateBtPhoneStatus(status);
        } else {
            if (mAapBluetoothManager != null) {
                mAapBluetoothManager.onPhoneStatusChange(address, status);
            }
            if (mResourceManager != null) {
                LogUtil.debug(TAG, "onPhoneStatusChange is in power off: "
                    + mResourceManager.isInPowerOff());
                if (mResourceManager.isInPowerOff()
                    && status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                    LogUtil.info(TAG, "onPhoneStatusChange: change to display ON and phone call on");
                    StateManager.getInstance().setPhoneRunningInPowerOffState(true);
                    mResourceManager.phoneDisplayStateChanged(
                        ResourceConst.PhoneDisplayStatus.STATUS_ON);
                    mResourceManager.phoneCallStateChanged(
                        ResourceConst.PhoneStatus.STATUS_ON);
                    mResourceManager.setStartCheckScreenChange(true);
                } else if (status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE) {
                    if (StateManager.getInstance().getPhoneRunningInPowerOffState()) {
                        LogUtil.info(TAG, "onPhoneStatusChange: change to phone call off ");
                        mResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                    }
                    StateManager.getInstance().setPhoneRunningInPowerOffState(false);
                }
            }
        }
    }

    /**
     * This method is only used by Aap.
     * Bt pair request with address and pinCode.
     *
     * @param address The phone device address.
     * @param pinCode The phone device pin code.
     */
    public boolean onPairRequest(String address, String pinCode) {
        LogUtil.verbose(TAG,"onPairRequest is invoke address:" + address
            + " pinCode: " + pinCode);
        if (mAapBluetoothManager != null && isAapConnected()) {
            return mAapBluetoothManager.onPairRequest(address,pinCode);
        }
        return false;
    }

    /**
     * The method of getting metadata from Android Auto or CarPlay.
     *
     * @return ProjectionMediaMetadata metadata of Android Auto, CarPlay.
     */
    public ProjectionMediaMetadata getMediaMetadata() {
        if (mInstrumentClusterListener != null && isAapConnected()) {
            return mInstrumentClusterListener.getAapMediaMetadata();
        }
        return null;
    }

    /**
     * The method of update media meta data.
     *
     */
    public void updateMediaMetaData() {
        updateAapMediaMetaData();
    }

    /**
     * The method of update media meta data.
     *
     */
    public void updateAapMediaMetaData() {
        if (mInstrumentClusterListener != null) {
            mInstrumentClusterListener.updateMediaMetaData();
        }
    }

    /**
     * This method is only used by Aap.
     * Bt profile change.
     *
     * @param address bt address.
     * @param profile bt profile.
     * @param status  connect state.
     */
    public void onProfileChange(String address,
                                String profile, BluetoothConst.ProfileStatus status) {
        LogUtil.verbose(TAG,"onProfileChange is invoke address:" + address
            + " profile: " + profile + " ProfileStatus: " + status);
        if (mAapBluetoothManager != null) {
            mAapBluetoothManager.onProfileChange(address, profile, status);
            PhoneNotificationController.getInstance().updateBluetoothConnectState(
                BluetoothConst.ProfileStatus.PROFILE_STATUS_CONNECTED == status);
        }
    }

    /**
     * Start use the USB host mode.
     * @param device Usb device.
     */
    private void startHostMode(UsbDevice device) {
        LogUtil.info(TAG, "startHostMode is invoke! " + device);
        synchronized (this) {
            if (mTransportFactory != null) {
                try {
                    LogUtil.info(TAG, "Starting in host mode");
                    mTransportFactory.open(device, this);
                } catch (IOException exception) {
                    LogUtil.error(TAG, "Failed to start connection with " + device, exception);
                }
            }
        }
    }

    private static final int MAX_WAIT_TCP_CLOSE_TIME = 1000;

    private static final int WAIT_VCPU_STARTS_UP_TIME = 100;

    /**
     * Start with wifi mode.
     */
    private void startTcpServerMode() {
        LogUtil.debug(TAG, "Getting tcp socket mTransportHandle: " + mTransportHandle);
        LogUtil.debug(TAG, "mTransportFactory: " + mTransportFactory);
        mIsInTcpSetup = true;
        synchronized (this) {
            if (mTransportFactory != null) {
                try {
                    LogUtil.info(TAG, "Getting TCP socket on port "
                        + getCurrWifiPort());
                    mTransportHandle = mTransportFactory.open(null, this);
                } catch (IOException exception) {
                    LogUtil.error(TAG, "Failed to get TCP socket on port "
                        +  exception.toString());
                }
            }
        }
    }

    /**
     * quit ShowProjection.
     */
    public void quitAapDisplayActivity() {
        LogUtil.info(TAG, "quitAapDisplayActivity is invoke");
        mIsSendFinishBroadcast = true;
        Intent finishShowActivityIntent = new Intent();
        finishShowActivityIntent.setAction(FINISH_SHOW_ACTIVITY_ACTION);
        mContext.sendBroadcast(finishShowActivityIntent);
    }


    /**
     * release the connection with md.
     */
    private synchronized void releaseConnection(DeviceMirrorConst.LinkErrorCode error) {
        LogUtil.debug(TAG, "releaseConnection --- mLinkStatus: " + mLinkStatus);
        mInstrumentClusterListener.clearNavigation();
        mInstrumentClusterListener.unregisterSentAaTbtInfoListener();
        boolean isNeedReportStatus = true;
        if (mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_DEACTIVATED
            || mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_CONNECT_FAILED
            || mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_CONNECT_ERROR
            || mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_DEACTIVATING) {
            LogUtil.info(TAG, "Already disconnect, do not report status");
            isNeedReportStatus = false;
        }
        mIsStartGal = false;
        mIsVrLongPress = false;
        synchronized (mStartTcpLock) {
            mIsStartTcpServer = false;
        }
        if (mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_AAP_FRX) {
            if (mResourceManager != null) {
                LogUtil.info(TAG, "disconnect cancel frx popup");
                mResourceManager.cancelCurrentPopupWindow();
            }
        }
        if (isNeedReportStatus) {
            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING;
            if (mStatusChangeListener != null) {
                mStatusChangeListener.onPhoneManagerStatusChanged(mLinkDevice, mLinkStatus, error);
            }
        }
        quitAapDisplayActivity();
        LogUtil.debug(TAG, "releaseConnection --- isNeedReportStatus: " + isNeedReportStatus);
        if (error == DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE) {
            if (mLinkDevice != null) {
                release(mLinkDevice.getUsbDevice());
            }
            if (isNeedReportStatus) {
                mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED;
                if (mStatusChangeListener != null) {
                    mStatusChangeListener.onPhoneManagerStatusChanged(mLinkDevice, mLinkStatus,
                        DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                }
            }
        } else {
            if (mLinkDevice != null) {
                release(mLinkDevice.getUsbDevice());
            }
            if (isNeedReportStatus) {
                mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
                if (mStatusChangeListener != null) {
                    mStatusChangeListener.onPhoneManagerStatusChanged(mLinkDevice, mLinkStatus, error);
                }
            }
        }
        mFailedError = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
        if (mAapBluetoothManager != null) {
            mAapBluetoothManager.onDisconnected();
        }
    }

    /**
     * Check if ui is changed after AA disconnect.
     */
    private void checkUiChanged() {
        new Thread() {
            private boolean isVrRunningInPowerOff = StateManager.getInstance().getVrRunningInPowerOffState();
            private boolean isPhoneStateByRunningVr = StateManager.getInstance().getPhoneStateByRunningVr();
            private boolean isStop = false;
            public void run() {
                while (!isStop && (isVrRunningInPowerOff || isPhoneStateByRunningVr)) {
                    isVrRunningInPowerOff = StateManager.getInstance().getVrRunningInPowerOffState();
                    isPhoneStateByRunningVr = StateManager.getInstance().getPhoneStateByRunningVr();
                    if (mResourceManager != null) {
                        if (mResourceManager.getScreenChangeState()) {
                            LogUtil.debug(TAG, "check ui is changed,set phone display off");
                            mResourceManager.phoneDisplayStateChanged(
                                ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                            isStop = true;
                            break;
                        }
                        SystemClock.sleep(AapConfig.SLEEP_10);
                    }
                }
            }
        }.start();
    }

    /**
     * release the related services.
     */
    protected void release(UsbDevice device) {
        LogUtil.info(TAG, "release is invoke!");
        mIsDuringRequestAoa = false;
        if (mResourceManager != null && mAapBluetoothManager != null) {
            boolean isVrRunningInPowerOff = StateManager.getInstance().getVrRunningInPowerOffState();
            boolean isPhoneStateByRunningVr = StateManager.getInstance().getPhoneStateByRunningVr();
            if (isVrRunningInPowerOff || isPhoneStateByRunningVr) {
                if (!mAapBluetoothManager.isCurrentDeviceCalling()) {
                    if (mResourceManager.getScreenChangeState()) {
                        LogUtil.info(TAG, "release and set phone display STATUS_OFF");
                        mResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                        mResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                    } else {
                        mResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                        mResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                    }
                    StateManager.getInstance().setVrRunningInPowerOffState(false);
                    StateManager.getInstance().setPhoneStateByRunningVr(false);
                } else {
                    LogUtil.info(TAG, "release phone in current phone calling, start check if ui changed");
                    checkUiChanged();
                }
            }
            mResourceManager.unblockKeysDuringAaVr();
        }
        synchronized (this) {
            if (mTransportFactory != null) {
                mTransportFactory.shutdown(device);
                mTransportFactory = null;
            }
        }
        if (mAapVideoManager != null) {
            mAapVideoManager.releaseVideoAndHandler();
            mAapVideoManager = null;
        }
        if (mAapAudioManager != null) {
            mAapAudioManager.releaseAudio();
            mAapAudioManager = null;
        }
        if (mInstrumentClusterListener != null) {
            LogUtil.info(TAG, "release clear media state and meta data");
            mInstrumentClusterListener.clearMediaStateAndMetaData();
        }
        if (mAapBluetoothManager != null) {
            String phoneAddress = mAapBluetoothManager.getPhoneAddress();
            if (phoneAddress != null) {
                LogUtil.info(TAG, "release set BT invisible");
                mAapBluetoothManager.requestSetHuInvisible(phoneAddress);
            }
        }
        synchronized (mLock) {
            if (mGal != null) {
                mGal.destroy();
                mGal = null;
                mTransport = null;
            }
        }
        if (mSensorDispatcher != null) {
            mSensorDispatcher.releaseSensor();
            mSensorDispatcher = null;
        }
        stopCheckFirstUseThread();
        unregisterVideoDataListener();
        unregisterHardKeyListener();
        StateManager.getInstance().setVideoShowing(false);
        StateManager.getInstance().setPhoneRunningInPowerOffState(false);
        // StateManager.getInstance().setVrRunningInPowerOffState(false);
        // StateManager.getInstance().setPhoneStateByRunningVr(false);
        // for test start
        mIsStartSimulation = false;
        // for test end
        if (mHandleInputEvent != null) {
            mHandleInputEvent.setTouchDebugSwitcher(false);
        }
    }

    public static final int WIFI_AP_MODE_AA_5G = 2;

    public int[] getSupportedChannels() {
        if (mStatusChangeListener != null) {
            return mStatusChangeListener.getSupportedWiFiChannels(WIFI_AP_MODE_AA_5G);
        }
        return null;
    }

    /**
     * Get car info.
     */
    public GalReceiver.CarInfo getCarInfo() {
        if (mCarInfo != null) {
            LogUtil.verbose(TAG, "mCarInfo manufacturer:" + mCarInfo.manufacturer
                + " model:" + mCarInfo.model
                + " modelYear:" + mCarInfo.modelYear
                + " vehicleId:" + mCarInfo.vehicleId
                + " driverPosition:" + mCarInfo.driverPosition
                + " \n headUnitMake:" + mCarInfo.headUnitMake
                + " headUnitModel:" + mCarInfo.headUnitModel
                + " headUnitSoftwareBuild:" + mCarInfo.headUnitSoftwareBuild
                + " headUnitSoftwareVersion:" + mCarInfo.headUnitSoftwareVersion
                + " \n canPlayNativeMediaDuringVr:" + mCarInfo.canPlayNativeMediaDuringVr
                + " sessionConfiguration:" + mCarInfo.sessionConfiguration
                + " displayName:" + mCarInfo.displayName);
        }
        return mCarInfo;
    }

    /**
     * Init car info.
     */
    private void initCarInfo() {
        LogUtil.verbose(TAG, "init car info mVehicleDataProvider is null:" + (mVehicleDataProvider == null));
        if (mVehicleDataProvider != null) {
            String model = mVehicleDataProvider.getModeName();
            if (model == null) {
                LogUtil.verbose(TAG, "Gal model is null,set default value");
                model = "NULL";
            }
            if (mVehicleDataProvider.checkModelThroughYear()) {
                LogUtil.verbose(TAG, "model is 5211");
                model = VehicleConst.RENEGADE_MCA_5211;
            }
            String year = mVehicleDataProvider.getYear();
            if (year == null) {
                LogUtil.verbose(TAG, "Gal year is null,set default value");
                year = "NULL";
            }
            String vehicleId = mVehicleDataProvider.getSerialNumber();
            if (vehicleId == null) {
                LogUtil.verbose(TAG, "Gal vehicleId is null,set default value");
                vehicleId = "NULL";
            } else {
                vehicleId += String.valueOf(getVehicleIdSuffix());
            }
            String huSwVersion = mVehicleDataProvider.getHuSoftwareVersion();
            if (huSwVersion == null) {
                LogUtil.verbose(TAG, "Gal huSwVersion is null,set default value");
                huSwVersion = "NULL";
            }
            String huMake = "Mitsubishi Electric Corporation";
            String huSwBuild = "multi";
            // CACAQ-6727 Use R1L for HU Model
            // String huModel = vdp.getHuMode();
            String huModel = "R1L";
            String displayName = "Uconnect";
            int driverPosition = mVehicleDataProvider.getDriverPosition();
            if (driverPosition != DriverPosition.DRIVER_POSITION_LEFT.getNumber()
                && driverPosition != DriverPosition.DRIVER_POSITION_RIGHT.getNumber()
                && driverPosition != DriverPosition.DRIVER_POSITION_CENTER.getNumber()
                && driverPosition != DriverPosition.DRIVER_POSITION_UNKNOWN.getNumber()) {
                LogUtil.verbose(TAG, "Gal driverPosition is null,set default value");
                driverPosition = DriverPosition.DRIVER_POSITION_LEFT.getNumber();
            }
            int sessionConfiguration = 0;
            String manafacturer = mVehicleDataProvider.getManufacturer();
            if (manafacturer == null) {
                LogUtil.verbose(TAG, "Gal manafacturer is null,set default value");
                manafacturer = "NULL";
            }
            boolean canPlayNativeMediaDuringVr = false;
            mCarInfo = new GalReceiver.CarInfo(manafacturer, model, year, vehicleId,
                    driverPosition, huMake, huModel,huSwBuild, huSwVersion,
                    canPlayNativeMediaDuringVr, sessionConfiguration, displayName);
        }
    }

    /**
     * Start the Gal receiver.
     */
    private void startGal() {
        LogUtil.verbose(TAG,"start Gal is invoke:" + mGal);
        if (mGal == null) {
            return;
        }
        List<Integer> supportedSensors = null;
        // CACAQ-9059 Add support 3 axis Accelerometer and 3 axis Gyro sensor.
        int[] sensors = null;
        if (mSensorDispatcher != null) {
            mSensorDispatcher.registerSensorListener();
            supportedSensors = mSensorDispatcher.getSupportedSensors();
            sensors = new int[supportedSensors.size()];
            for (int i = 0; i < supportedSensors.size(); ++i) {
                sensors[i] = supportedSensors.get(i);
            }
        }

        if (mAapBluetoothManager != null
            && mAapAudioManager != null
            && mAapVideoManager != null) {
            GalInitParameter galInitParameter = new GalInitParameter();
            galInitParameter.setCarBluetoothAddress(
                    mAapBluetoothManager.getCarBluetoothAddress());
            galInitParameter.setSupportedBluetoothPairingMethods(
                    mAapBluetoothManager.getSupportedBluetoothPairingMethods());
            galInitParameter.setSupportedSensors(sensors);
            galInitParameter.setProjectionListener(
                    mAapVideoManager.getProjectionListener());
            galInitParameter.setAutoStartProjection(false);
            galInitParameter.setAudioListeners(
                    mAapAudioManager.getAudioListener());
            galInitParameter.setAudioSourceListener(
                    mAapAudioManager.getAudioSourceListener());
            galInitParameter.setAppMessageListener(mAppMessageListener);
            galInitParameter.setAudioFocusListener(
                    mAapAudioManager.getAudioFocusListener());
            galInitParameter.setProjectedModeIconReceiver(
                    mProjectedModeIconReceiver);
            galInitParameter.setByeByeHandler(mByeByeHandler);
            galInitParameter.setBluetoothEventListener(
                    mAapBluetoothManager.bluetoothEventListener);
            galInitParameter.setInstrumentClusterListener(mInstrumentClusterListener);
            galInitParameter.setAudioFocusManager(
                    mAapAudioManager.getAapAudioFocusManager());
            galInitParameter.setCarInfo(mCarInfo);
            // galInitParameter.setRadio(new RadioStub());
            CarWifiStub carWifiStub = null;
            String carWifiBssid = null;
            int[] apChannels = getSupportedChannels();
            int[] apFrequency = changeChannelToFrequency(apChannels);
            if (apFrequency != null && apFrequency.length > 0) {
                if (mWifiConnectInfo != null) {
                    carWifiStub = new CarWifiStub(
                        mWifiConnectInfo.getWifiSsid(),
                        mWifiConnectInfo.getWifiPassword(),
                        mWifiConnectInfo.getWifiSecurityType(),
                        CarWifi.ACCESSPOINT_STATIC,
                        apFrequency);
                    carWifiBssid = mWifiConnectInfo.getHostBssid();
                    LogUtil.verbose(TAG,"start Gal getWifiSsid:"
                        + mWifiConnectInfo.getWifiSsid()
                        + " getHostBssid:" + carWifiBssid
                        + " securityType:" + mWifiConnectInfo.getWifiSecurityType()
                        + " accessPoint:" + CarWifi.ACCESSPOINT_STATIC);
                } else {
                    if (mDefaultWifiInfo == null || mDefaultWifiMacAddress == null) {
                        // Get default wifi ap info
                        WifiManager wifiMgr = (WifiManager) mContext.getSystemService(
                            Context.WIFI_SERVICE);
                        if (wifiMgr != null) {
                            mDefaultWifiInfo = wifiMgr.getWifiApConfiguration();
                            WifiInfo info = wifiMgr.getConnectionInfo();
                            if (info != null) {
                                mDefaultWifiMacAddress = info.getMacAddress();
                            }
                        }
                        if (mDefaultWifiInfo != null) {
                            LogUtil.debug(TAG, "Get default AP info SSID: "
                                + mDefaultWifiInfo.SSID);
                        } else {
                            LogUtil.error(TAG, "Can't get default wifi ap info");
                        }
                        if (mDefaultWifiMacAddress != null) {
                            LogUtil.debug(TAG, "Get default wifi mac address: "
                                + mDefaultWifiMacAddress);
                            mDefaultWifiMacAddress = getDefaultWifiApMac(mDefaultWifiMacAddress);
                        } else {
                            LogUtil.error(TAG, "Can't get default wifi mac address");
                        }
                    }
                    if (mDefaultWifiInfo != null) {
                        BitSet securityBit = mDefaultWifiInfo.allowedKeyManagement;
                        int securityType = CarWifi.WPA2_PERSONAL;
                        // if (!securityBit.get(WifiConfiguration.KeyMgmt.WPA2_PSK)) {
                        //     securityType = CarWifi.OPEN;
                        // }
                        carWifiStub = new CarWifiStub(mDefaultWifiInfo.SSID,
                            mDefaultWifiInfo.preSharedKey,
                            securityType,
                            CarWifi.ACCESSPOINT_STATIC,
                            apFrequency);
                    } else {
                        carWifiStub = new CarWifiStub(apFrequency);
                    }
                    if (mDefaultWifiMacAddress != null) {
                        carWifiBssid = mDefaultWifiMacAddress;
                    } else {
                        carWifiBssid = "00:11:22:aa:bb:cc"; // fake car wifi BSSID
                    }
                }
                galInitParameter.setCarWifiBssid(carWifiBssid);
                galInitParameter.setCarWifi(carWifiStub);
            } else {
                galInitParameter.setCarWifiBssid(null);
                galInitParameter.setCarWifi(null);
            }
            galInitParameter.setHandler(mHandler);
            String rootCert = DecryptKeyManager.getInstance(mContext).getRootCert();
            if (rootCert == null) {
                LogUtil.error(TAG, "rootCert is null");
                return;
            }
            galInitParameter.setRootCert(rootCert);
            String clientCert = DecryptKeyManager.getInstance(mContext).getClientCert();
            if (clientCert == null) {
                LogUtil.error(TAG, "clientCert is null");
                return;
            }
            galInitParameter.setClientCert(clientCert);
            String privateKey = DecryptKeyManager.getInstance(mContext).getPrivateKey();
            if (privateKey == null) {
                LogUtil.error(TAG, "privateKey is null");
                return;
            }
            galInitParameter.setPrivateKey(privateKey);
            galInitParameter.setEnablePingTimeouts(true);
            LogUtil.error(TAG, "startGal mode is " + mVehicleDataProvider.getMode());
            galInitParameter.setCurrentFuelType(mVehicleDataProvider.getFuelType(), mIs500BevCar,
                    mVehicleDataProvider.getMode());
            galInitParameter.setValidConnectorTypes(mIs500BevCar);
            boolean isWire = isWireConnect(mLinkDevice);
            mGal.init(galInitParameter, isWire, mVehicleDataProvider);
            mGal.registerCarService();
            mAapVideoManager.initVideoManager(mContext, mGal, mResourceManager);
            mAapAudioManager.initAudioManager(mContext, mGal, mResourceManager, isWire);
            if (!isWire) {
                mAapBluetoothManager.initWirelessPhoneAddr();
            }
            mAapBluetoothManager.setConnectType(isWire);
            mHandleInputEvent.initInputEvent();
            LogUtil.verbose(TAG,"start Gal is start");
            mGal.start(mTransport);
            LogUtil.verbose(TAG,"start Gal is end");
            mIsStartGal = true;
            PhoneNotificationController.getInstance().setLinkType(isWire);
        }
    }

    @Override
    public void onConnected(int factoryId, final Transport transport) {
        LogUtil.debug(TAG, "Transport connected mLinkDevice:" + mLinkDevice);
        LogUtil.debug(TAG, "Transport connected id: " + factoryId
            + " Curr id:" + mCurrFactoryId);
        if (factoryId == mCurrFactoryId) {
            mTransportHandle = null;
            mLinkDevice = mConnectingDevice;
            mTransport = transport;
            mIsMdRequestConnect = false;
            synchronized (mStartTcpLock) {
                mIsStartTcpServer = false;
            }
            startGal();
        }
    }

    @Override
    public void onDisconnected(int factoryId) {
        LogUtil.debug(TAG, "Transport onDisconnected id: " + factoryId
            + " Curr id:" + mCurrFactoryId);
        if (factoryId != mCurrFactoryId) {
            return;
        }
        mIsMdRequestConnect = false;
        synchronized (mStartTcpLock) {
            mIsStartTcpServer = false;
        }
        if (isWireConnect(mConnectingDevice)) {
            synchronized (mLock) {
                if (mTransport != null) {
                    LogUtil.info(TAG, "onDisconnected usb detached mTransport stop in synchroniezed lock");
                    mTransport.stopTransport(StopReason.CONNECTION_DISCONNECTED);
                }
            }
        }
        if (!isWireConnect(mConnectingDevice) && mLinkStatus
            == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING) {
            LogUtil.verbose(TAG, "wireless Transport connect timeout");
            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
            if (mStatusChangeListener != null) {
                mStatusChangeListener.onPhoneManagerStatusChanged(mConnectingDevice, mLinkStatus,
                    DeviceMirrorConst.LinkErrorCode.ERROR_WIFI_START_FAILED);
            }
        }
        PhoneNotificationController.getInstance().setLinkType(false);
    }

    /**
     * check is it a wired connection.
     */
    private boolean isWireConnect(DeviceMirrorDevice device) {
        boolean isWire = false;
        if (device != null) {
            isWire = device.getLinkType() == DeviceMirrorConst
                .DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE
                .ordinal();
        }
        return isWire;
    }

    private final GalReceiver.AppMessageListener mAppMessageListener
        = new GalReceiver.AppMessageListener() {
            @Override
        public void onNavigationFocusRequest(final int focusType) {
                LogUtil.info(TAG, "onNavigationFocusRequest: " + focusType);
                mNavigationFocusManager.handleNavigationFocusRequest(focusType);
            }

            @Override
        public void onVoiceSessionNotification(int state) {
                LogUtil.debug(TAG, "onVoiceSessionNotification start, state:" + state);
                int isUniqueCoreSteeringWheel
                    = VehicleDataProvider.getInstance(mContext).getUniqueCoreSteeringWheelStatus();
                if (mAapAudioManager != null) {
                    mAapAudioManager.setVoiceSessionState(state);
                    int audioFocusState = StateManager.getInstance().getCurrentMdFocusReq();
                    if (state == GalReceiver.VOICE_RECOGNITION_STATE_STARTED) {
                        LogUtil.info(TAG, "onVoiceSessionNotification start");
                        stopNativeNaviPlay();
                        if (mHardKeyManager != null) {
                            if (!mIsSubscribeVr) {
                                boolean isHasNativeVr = mSensorDispatcher.isHasNativeNaviVr();
                                LogUtil.info(TAG, "onVoiceSessionNotification "
                                    + " isHasNativeVr: " + isHasNativeVr
                                    + " isUniqueCoreSteeringWheel:" + isUniqueCoreSteeringWheel);
                                if (isHasNativeVr) {
                                    mIsSubscribeVr = true;
                                    if (mSensorDispatcher != null) {
                                        if (mSensorDispatcher.isSpecialHandleMode()) {
                                            if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                                                mHardKeyManager.subscribePhoneAnswerKey();
                                            } else if (isUniqueCoreSteeringWheel
                                                    == VehicleConst.ABSENT) {
                                                mHardKeyManager.subscribeVoiceKey();
                                            }
                                        } else if (mSensorDispatcher.isDt25()) {
                                            mHardKeyManager.subscribePhoneAnswerKey();
                                        } else {
                                            mHardKeyManager.subscribeAndroidAutoVrKey();
                                        }
                                    }
                                }
                            }
                        }
                        requestMicFocus();
                        if (mResourceManager != null) {
                            if (mResourceManager.isInScreenOff()) {
                                LogUtil.debug(TAG, "onVoiceSessionNotification start in screenoff ");
                                mIsVrRunningInScreenOff = true;
                                mResourceManager.setDeviceMirroringRunning(true);
                            }
                            if (mResourceManager.isInPowerOff()
                                && !StateManager.getInstance().getVrRunningInPowerOffState()) {
                                LogUtil.debug(TAG, "onVoiceSessionNotification start in powerOff");
                                StateManager.getInstance().setVrRunningInPowerOffState(true);
                                mResourceManager.setStartCheckScreenChange(true);
                                mResourceManager.phoneDisplayStateChanged(
                                    ResourceConst.PhoneDisplayStatus.STATUS_ON);
                                mResourceManager.phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                                // CACDF-25223 Wait 100ms here to make sure VCPU starts up
                                SystemClock.sleep(WAIT_VCPU_STARTS_UP_TIME);
                            } else if (!mResourceManager.isInPowerOff()
                                && !StateManager.getInstance().getVrRunningInPowerOffState()) {
                                StateManager.getInstance().setPhoneStateByRunningVr(true);
                                mResourceManager.phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                            }
                            mResourceManager.blockKeysDuringAaVr();
                        }
                    } else {
                        if (mHardKeyManager != null) {
                            if (mIsSubscribeVr) {
                                mIsSubscribeVr = false;
                                if (mSensorDispatcher != null) {
                                    if (mSensorDispatcher.isSpecialHandleMode()) {
                                        if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                                            mHardKeyManager.unsubscribePhoneAnswerKey();
                                        } else if (isUniqueCoreSteeringWheel
                                            == VehicleConst.ABSENT) {
                                            mHardKeyManager.unsubscribeVoiceKey();
                                        }
                                    } else if (mSensorDispatcher.isDt25()) {
                                        mHardKeyManager.unsubscribePhoneAnswerKey();
                                    } else {
                                        mHardKeyManager.unsubscribeAndroidAutoVrKey();
                                    }
                                }
                            }
                        }
                        // releaseMicFocus();
                        mAapAudioManager.pauseAudioRecorder();
                        if (mAapAudioManager.getVrPlayState() == AapConfig.VR_PLAY_STOP) {
                            LogUtil.info(TAG, "onVoiceSessionNotification end, release focus in MD release");
                            // mAapAudioManager.getAapAudioFocusManager().mdAudioFocusReq(
                            //        FocusReqType.STOP_VR_REQ);
                            if (StateManager.getInstance().getMdCurrentFocusState()
                                == FocusStateType.AUDIO_FOCUS_STATE_GAIN) {
                                StateManager.getInstance().setCurrentMdFocusReq(
                                    GalReceiver.AUDIO_FOCUS_GAIN);
                            }
                        }
                        if (mResourceManager != null) {
                            if (mIsVrRunningInScreenOff) {
                                mIsVrRunningInScreenOff = false;
                                LogUtil.debug(TAG, "onVoiceSessionNotification end in screenoff callstate:"
                                    + mCurrentBtCallStatus);
                                if (mCurrentBtCallStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                                    StateManager.getInstance().setPhoneRunningInScreenOffState(true);
                                } else {
                                    mResourceManager.setDeviceMirroringRunning(false);
                                }
                            }
                            boolean isVrRunningInPowerOff = StateManager.getInstance()
                                .getVrRunningInPowerOffState();
                            if (isVrRunningInPowerOff) {
                                boolean vrFocus = StateManager.getInstance().getVrFocusState();
                                boolean naviFocus = StateManager.getInstance().getNaviFocusState();
                                LogUtil.debug(TAG, "onVoiceSessionNotification end in poweroff vrFocus: " + vrFocus
                                    + " naviFocus:" + naviFocus);
                                if (!vrFocus && !naviFocus) {
                                    if (mAapBluetoothManager != null) {
                                        if (!mAapBluetoothManager.isCurrentDeviceCalling()) {
                                            LogUtil.debug(TAG, "onVoiceSession end in powerOff is not in calling");
                                            mResourceManager.phoneCallStateChanged(
                                                ResourceConst.PhoneStatus.STATUS_OFF);
                                            mResourceManager.phoneDisplayStateChanged(
                                                ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                                            StateManager.getInstance().setVrRunningInPowerOffState(false);
                                        }
                                    }
                                }
                            } else if (StateManager.getInstance().getPhoneStateByRunningVr()) {
                                if (mAapBluetoothManager != null) {
                                    if (!mAapBluetoothManager.isCurrentDeviceCalling()) {
                                        StateManager.getInstance().setPhoneStateByRunningVr(false);
                                        mResourceManager.phoneCallStateChanged(
                                            ResourceConst.PhoneStatus.STATUS_OFF);
                                    }
                                }
                            }
                            mResourceManager.unblockKeysDuringAaVr();
                        }
                        boolean isRealNavi = StateManager.getInstance().isRealNavi();
                        LogUtil.debug(TAG, "onVoiceSessionNotification audioFocusState: "
                            + audioFocusState + " isRealNavi:" + isRealNavi);
                        if (audioFocusState == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK
                            && isRealNavi) {
                            LogUtil.debug(TAG, "onVoiceSessionNotification release navi focus when may duck");
                            mAapAudioManager.getAapAudioFocusManager().mdAudioFocusReq(
                                   FocusReqType.STOP_VR_REQ);
                            StateManager.getInstance().setRealNavi(false);
                        }
                    }
                }
                LogUtil.debug(TAG, "onVoiceSessionNotification end");
            }

            @Override
        public void onBatteryStatusNotification(int batteryLevel,
                int timeRemainingS, boolean batteryCritical) {
                LogUtil.debug(TAG,
                        "onBatteryStatusNotification start:Battery status: " + batteryLevel
                        +  " percent remaining/" + timeRemainingS + " seconds remaining");
                LogUtil.debug(TAG,
                        "onBatteryStatusNotification batteryCritical: " + batteryCritical);
                if (mLinkDevice != null
                    && mLinkDevice.getLinkType() == DeviceMirrorConst
                        .DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS.ordinal()) {
                    LogUtil.debug(TAG, "onBatteryStatusNotification wirelss need show popup");
                    if (mStatusChangeListener != null) {
                        mStatusChangeListener.onPhoneManagerBatteryStatusNotification(batteryLevel,
                            timeRemainingS,batteryCritical);
                    }
                }
                LogUtil.debug(TAG, "onBatteryStatusNotification end");
            }

            @Override
        public void onUnrecoverableError(MessageStatus status) {
                LogUtil.error(TAG, "onUnrecoverableError start error " + status
                        + ". Shutting down.");
                if (status == MessageStatus.STATUS_AUTHENTICATION_FAILURE_CERT_NOT_YET_VALID
                        || status == MessageStatus.STATUS_AUTHENTICATION_FAILURE_CERT_EXPIRED) {
                    mFailedError = DeviceMirrorConst.LinkErrorCode
                        .ERROR_AUTHENTICATION_FAILURE_CERT_NOT_YET_VALID;
                } else {
                    mFailedError = DeviceMirrorConst.LinkErrorCode.ERROR_UNRECOVERABLE_ERROR;
                }
                if (mGal != null && mGal.galReceiver != null) {
                    LogUtil.error(TAG, "Received unrecoverable send byebye request to md");
                    mGal.galReceiver.sendByeByeRequest(
                        GalReceiver.BYEBYE_REASON_USER_SELECTION);
                    try {
                        if (mWaitByebyeSemaphore != null && mWaitByebyeSemaphore.tryAcquire(
                                AapConfig.WAIT_TIME_BYE_RESPONSE_TIMEOUT, TimeUnit.MILLISECONDS)) {
                            LogUtil.info(TAG, "onUnrecoverableError byebye response wait 2s");
                        } else {
                            LogUtil.info(TAG, "onUnrecoverableError byebye Timeout wait 2s");
                        }
                    } catch (InterruptedException exception) {
                        LogUtil.info(TAG, "onUnrecoverableError byebye InterruptedException");
                        Thread.currentThread().interrupt();
                    }
                    mGal.stop(StopReason.CONNECTION_ERROR);
                }
                if (mLinkDevice != null
                    && mLinkDevice.getLinkType()
                        == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal()) {
                    if (mStatusChangeListener != null) {
                        mStatusChangeListener.onVehicleReqResetUsb(mLinkDevice,
                            DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO);
                    }
                } else {
                    // TODO: wifi connect error.
                }
                LogUtil.error(TAG, "onUnrecoverableError end");
            }

            @Override
        public void onDisconnected(Transport.StopReason stopReason) {
                LogUtil.debug(TAG, "onDisconnected start Shuting down GAL/transport: "
                        + stopReason + ". mFailedError: " + mFailedError);
                if (stopReason != StopReason.MD_BYEBYE) {
                    if (stopReason == StopReason.PING_TIMEOUT) {
                        mFailedError = DeviceMirrorConst.LinkErrorCode.ERROR_PING_TIMEOUT;
                    } else if (stopReason == StopReason.USER_SWITCH) {
                        mFailedError = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
                    } else if (stopReason == StopReason.CONNECTION_ERROR
                        && mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                            .LINK_STATUS_ACTIVATING) {
                        if (mFailedError != DeviceMirrorConst.LinkErrorCode
                                .ERROR_AUTHENTICATION_FAILURE_CERT_NOT_YET_VALID) {
                            LogUtil.info(TAG, "Shutting down connect error show fail message");
                            mFailedError =
                                    DeviceMirrorConst.LinkErrorCode.ERROR_TCP_CONNECTION_FAILURE;
                        }
                    }
                }
                synchronized (mLock) {
                    if (mGal != null) {
                        LogUtil.debug(TAG, "Stop gal receiver after disconnected");
                        mGal.stop(StopReason.CONNECTION_TERMINATED);
                    }
                }
                releaseConnection(mFailedError);
                mConnectingDevice = null;
                if (stopReason == StopReason.PING_TIMEOUT
                    || stopReason == StopReason.MD_BYEBYE
                    || stopReason == StopReason.USER_SWITCH) {
                    if (mLinkDevice.getLinkType() == DeviceMirrorConst
                        .DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal()) {
                        LogUtil.info(TAG, "Shutting down and reset usb");
                        if (mStatusChangeListener != null) {
                            mStatusChangeListener.onVehicleReqResetUsb(mLinkDevice,
                                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO);
                        }
                    }
                }
                LogUtil.debug(TAG, "onDisconnected end");
            }

            @Override
        public void onPoorWirelessNetworkConnectivity() {
                LogUtil.warning(TAG, "Wireless connectivity is poor");
                if (mStatusChangeListener != null) {
                    mStatusChangeListener.onPhoneManagerPoorWirelessNetworkConnectivity();
                }
            }
        };

    public final GalReceiver.ProjectedModeIconReceiver mProjectedModeIconReceiver
         = new GalReceiver.ProjectedModeIconReceiver() {
             @Override
        public void setProjectedModeIcon(byte[] iconArray, String label) {
                 LogUtil.debug(TAG, "setProjectedModeIcon is start ");
                 registerHardKeyListener();
                 if (mSensorDispatcher != null) {
                     LogUtil.info(TAG, "startSendDrivingStatusThread is start ");
                     mSensorDispatcher.startSendDrivingStatus();
                     LogUtil.info(TAG, "reportVehicleData is start ");
                     mSensorDispatcher.reportVehicleData();
                     LogUtil.info(TAG, "startSendVehicleThread is start ");
                     mSensorDispatcher.startSendVehicleThread();
                     if (mSensorDispatcher.checkSimulationFileExists()) {
                         LogUtil.info(TAG, "Simulation File is exists ");
                         mSensorDispatcher.startSimulationGuidance();
                     }
                 }
                 if (mAapAudioManager != null) {
                     File micFile = new File("/sdcard/dumpmic");
                     if (micFile.exists()) {
                         LogUtil.debug(TAG, "Enable dumping mic audio data");
                         mAapAudioManager.setRecorderStreamSwitcher(true);
                     }
                     File audioFile = new File("/sdcard/dumpaudio");
                     if (audioFile.exists()) {
                         LogUtil.debug(TAG, "Enable dumping audio sink data");
                         mAapAudioManager.setMediaStreamSwitcher(true);
                         mAapAudioManager.setTtsStreamSwitcher(true);
                     }
                 }
                 if (mHandleInputEvent != null) {
                     File debugTouch = new File("/sdcard/debugtouch");
                     if (debugTouch.exists()) {
                         mHandleInputEvent.setTouchDebugSwitcher(true);
                     }
                 }
                 startCheckFirstUseThread();
                 if (mResourceManager != null) {
                     if (mResourceManager.getAaLastAudioFocusState()) {
                         LogUtil.debug(TAG, "AA connect success update metadata");
                         updateAapMediaMetaData();
                     }
                 }
                 LogUtil.debug(TAG, "setProjectedModeIcon is end ");
             }
         };

    private final GalReceiver.ByeByeHandler mByeByeHandler
        = new GalReceiver.ByeByeHandler() {
            @Override
        public void onByeByeRequest(int reason) {
                LogUtil.debug(TAG, "onByeByeRequest start with reason " + reason);
                if (mGal != null && mGal.galReceiver != null) {
                    mGal.galReceiver.sendByeByeResponse();
                    if (reason == GalReceiver.BYEBYE_REASON_USER_SELECTION) {
                        LogUtil.info(TAG, "received MD SELECTION ByeByeRequest");
                        mFailedError = DeviceMirrorConst.LinkErrorCode.ERROR_USER_SELECT_DISCONNECT;
                    } else if (reason == GalReceiver.BYEBYE_REASON_NOT_SUPPORTED
                        || reason == GalReceiver.BYEBYE_REASON_NOT_CURRENTLY_SUPPORTED) {
                        if (mStatusChangeListener != null) {
                            mStatusChangeListener.onPhoneManagerNotSupportAa(mLinkDevice);
                        }
                        mFailedError = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
                    } else {
                        mFailedError = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
                    }
                    if (mHandler != null) {
                        mHandler.postDelayed(() -> {
                            LogUtil.debug(TAG, "onByeByeRequest mGal.stop");
                            if (mGal != null) {
                                mGal.stop(StopReason.MD_BYEBYE);
                            }
                        }, AapConfig.SLEEP_100);
                    } else {
                        mGal.stop(StopReason.MD_BYEBYE);
                    }
                }
                LogUtil.debug(TAG, "onByeByeRequest end");
            }

            @Override
        public void onByeByeResponse() {
                LogUtil.info(TAG, "received ByeByeResponse");
                if (mWaitByebyeSemaphore != null) {
                    mWaitByebyeSemaphore.release();
                }
            }
        };

    /**
     * Start check first use thread.
     */
    private void startCheckFirstUseThread() {
        LogUtil.verbose(TAG, "startCheckFirstUseThread is invoke!");
        if (mCheckFirstUseThread != null) {
            stopCheckFirstUseThread();
            LogUtil.verbose(TAG, "startCheckFirstUseThread stop Thread");
        }
        mCheckFirstUseThread = new CheckFirstUseThread();
        mCheckFirstUseThread.start();
    }

    /**
     * Stop check first use thread.
     */
    private void stopCheckFirstUseThread() {
        LogUtil.verbose(TAG, "stopCheckFirstUseThread is invoke!");
        if (mCheckFirstUseThread != null) {
            try {
                mCheckFirstUseThread.finish();
                mCheckFirstUseThread.join();
            } catch (InterruptedException exception) {
                exception.printStackTrace();
                LogUtil.info(TAG, "stopCheckFirstUseThread InterruptedException");
                Thread.currentThread().interrupt();
            }
            mCheckFirstUseThread = null;
        }
    }

    public class CheckFirstUseThread extends Thread {
        private boolean checkFirstUseFlag = true;
        private int cnt = 0;

        public void finish() {
            checkFirstUseFlag = false;
            cnt = 0;
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "CheckFirstUseThread run cnt: " + cnt);
            boolean isNotifyActivated = false;
            boolean isNotifyFrx = false;
            while (checkFirstUseFlag) {
                if (cnt < AapConfig.CHECK_COUNT) {
                    if (mAapVideoManager != null
                        && mAapVideoManager.isVideoSetUp()
                        && mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                            .LINK_STATUS_ACTIVATING) {
                        isNotifyActivated = true;
                        LogUtil.verbose(TAG, "Check has video data in 3s");
                        mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED;
                        if (mStatusChangeListener != null) {
                            mStatusChangeListener.onPhoneManagerStatusChanged(mLinkDevice, mLinkStatus,
                                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                        }
                        finish();
                        break;
                    }
                    cnt ++;
                    SystemClock.sleep(AapConfig.SLEEP_10);
                } else {
                    if (mAapVideoManager != null
                            && !mAapVideoManager.isVideoSetUp()
                            && mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                                .LINK_STATUS_ACTIVATING) {
                        isNotifyFrx = true;
                        LogUtil.verbose(TAG, "Check Video is SetUp show first page.");
                        mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AAP_FRX;
                        if (mStatusChangeListener != null) {
                            mStatusChangeListener.onPhoneManagerStatusChanged(mLinkDevice, mLinkStatus,
                                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                        }
                    }
                    finish();
                }
            }
            if (!isNotifyActivated && !isNotifyFrx) {
                LogUtil.verbose(TAG, "CheckFirstUseThread isNotifyActivated: "
                        + isNotifyActivated);
                LogUtil.verbose(TAG, "CheckFirstUseThread isNotifyFrx: " + isNotifyFrx);
                if (mAapVideoManager != null
                    && mAapVideoManager.isVideoSetUp()
                    && mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_ACTIVATING) {
                    LogUtil.verbose(TAG, "Check has video data in 1s backup");
                    mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED;
                    if (mStatusChangeListener != null) {
                        mStatusChangeListener.onPhoneManagerStatusChanged(mLinkDevice, mLinkStatus,
                            DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                    }
                }
            }
            // CACDF-148058 ReceiverLib1.7 wireless AA do not request PairingRequest,
            // Call disconnectWirelessAaA2dp when wireless AA connected
            if (mAapBluetoothManager != null) {
                mAapBluetoothManager.disconnectWirelessAaA2dp();
            }
            LogUtil.verbose(TAG, "Check video data more than 3s, exit thread.");
        }
    }

    /**
     * register videoData Listener.
     */
    private void registerVideoDataListener() {
        LogUtil.verbose(TAG, "registerVideoDataListener is invoke~");
        if (mAapVideoManager != null) {
            mAapVideoManager.registerVideoDataListener(
                new AapVideoManager.VideoDataListener() {
                    @Override
                    public void receiveVideoData() {
                        LogUtil.verbose(TAG, "Aap has receiveVideoData");
                    }

                    @Override
                    public void videoHasSetup() {
                        LogUtil.verbose(TAG, "videoHasSetup is setup mLinkStatus:" + mLinkStatus);
                        if (getLinkStatus() == DeviceMirrorConst.DeviceMirrorStatus
                                .LINK_STATUS_AAP_FRX) {
                            if (mResourceManager != null) {
                                LogUtil.verbose(TAG, "Aap connect success cancel frx popup");
                                mResourceManager.cancelCurrentPopupWindow();
                            }
                            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus
                                    .LINK_STATUS_ACTIVATED;
                            if (mStatusChangeListener != null) {
                                mStatusChangeListener.onPhoneManagerStatusChanged(mLinkDevice, mLinkStatus,
                                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                            }
                        }
                    }
                });
        }
    }

    /**
     * unregister VideoData Listener.
     */
    private void unregisterVideoDataListener() {
        LogUtil.verbose(TAG, "unregisterVideoDataListener is invoke~");
        if (mAapVideoManager != null) {
            mAapVideoManager.unregisterVideoDataListener();
        }
    }

    /**
     * Get Link Status.
     */
    public DeviceMirrorConst.DeviceMirrorStatus getLinkStatus() {
        return mLinkStatus;
    }

    /**
     * judge aap connect Status.
     */
    public boolean isAapConnected() {
        return ((getLinkStatus() == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATED)
                || (getLinkStatus() == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_AAP_FRX)
                || mIsStartGal);
    }

    /**
     * judge aap Status.
     */
    public boolean isAapBusy() {
        DeviceMirrorConst.DeviceMirrorStatus status = getLinkStatus();
        LogUtil.verbose(TAG, "isAapBusy status is :" + status);
        return ((status == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATED)
                || (status == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_AAP_FRX)
                || (status == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATING)
                || (status == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_DEACTIVATING)
                || (status == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_AAP_USERSWITCH));
    }


    /**
     * judge aap connect from HU side.
     *
     */
    public  boolean isHuConnect() {
        LogUtil.verbose(TAG, "isHuConnect device :" + mConnectingDevice);
        return (mConnectingDevice != null
                && mConnectingDevice.getStatus() == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal());
    }

    /**
     * judge whether DMM connecting,connected or disconnecting.
     *
     */
    public boolean isHuBusy() {
        LogUtil.verbose(TAG, "isHuBusy");
        boolean isHuBusy = false;
        if (mStatusChangeListener != null) {
            isHuBusy = mStatusChangeListener.isHuBusy();
        }
        return isHuBusy;
    }

    /**
     * show Mirror Hmi.
     *
     * @param mode show hmi mode.
     */
    public void showMirrorHmi(DeviceMirrorConst.HmiLastMode mode) {
        LogUtil.verbose(TAG, "showMirrorHmi mode is :" + mode);
        if (!isAapConnected()) {
            LogUtil.verbose(TAG, "showMirrorHmi aap do not connected return.");
            return;
        }
        if (mGal != null && mGal.mainDisplayInputSource != null) {
            switch (mode) {
                case MIRROR_MEDIA:
                    mGal.mainDisplayInputSource.sendKeyEvent(KeyCode.KEYCODE_MEDIA.getNumber(), true);
                    mGal.mainDisplayInputSource.sendKeyEvent(KeyCode.KEYCODE_MEDIA.getNumber(), false);
                    break;
                case MIRROR_PHONE:
                    mGal.mainDisplayInputSource.sendKeyEvent(KeyCode.KEYCODE_TEL.getNumber(), true);
                    mGal.mainDisplayInputSource.sendKeyEvent(KeyCode.KEYCODE_TEL.getNumber(), false);
                    break;
                default:
                    ResourceManager.getInstance().showProjectionScreen(true, 0, 0);
                    break;
            }
        }
    }

    /**
     * Send media play hardkey to Md.
     *
     * @param isDown  true: down false: up.
     */
    public void sendMediaPlayKey(boolean isDown) {
        if (isAapConnected()) {
            LogUtil.verbose(TAG, "sendMediaPlayKey isDown :" + isDown);
            if (mHandleInputEvent != null) {
                mHandleInputEvent.sendPlayKey(isDown);
            }
        }
    }

    /**
     * Send media pause hardkey to Md.
     *
     * @param isDown  true: down false: up.
     */
    public void sendMediaPauseKey(boolean isDown) {
        if (isAapConnected()) {
            LogUtil.verbose(TAG, "sendMediaPauseyKey isDown :" + isDown);
            if (mHandleInputEvent != null) {
                mHandleInputEvent.sendPauseKey(isDown);
            }
        }
    }

    /**
     * Send Vr hardkey to Md.
     *
     * @param isDown  true: down false: up.
     */
    public  void sendVrKey(boolean isDown) {
        if (mGal != null && mGal.mainDisplayInputSource != null && isAapConnected()) {
            LogUtil.verbose(TAG, "sendVrKey isDown :" + isDown);
            mGal.mainDisplayInputSource.sendKeyEvent(
                KeyCode.KEYCODE_SEARCH.getNumber(), isDown);
        }
    }

    private final HardKeyManager.HardKeyListener mHardKeyListener
        = new HardKeyManager.HardKeyListener() {
            @Override
        public void onHardKeyEvent(int key, int value, int priority) {
                int voiceState = StateManager.getInstance().getVoiceSessionState();
                LogUtil.verbose(TAG, "onHardKeyEvent  key:" + key
                    + " value:" + value
                    + " mIsVrLongPress:" + mIsVrLongPress
                    + " voiceState:" + voiceState);
                if (key == EKey.VOICE_RECOGNITION || key == EKey.PHONE_ANSWER) {
                    if (mSensorDispatcher != null) {
                        boolean isHasNativeVr = mSensorDispatcher.isHasNativeNaviVr();
                        LogUtil.info(TAG, "onHardKeyEvent isHasNativeVr: " + isHasNativeVr);
                        if (!isHasNativeVr) {
                            hanldeVrHardKey(key, value, priority);
                        }
                    }
                } else {
                    if (isAapConnected()) {
                        mHandleInputEvent.handleKeyEvent(key, value, priority);
                    } else {
                        LogUtil.info(TAG, "Do not handle hard key if AA is disconnecting");
                    }
                }
            }
        };

    /**
     * Handle VR HardKey.
     */
    private void hanldeVrHardKey(int key, int value, int priority) {
        if (mHandleInputEvent != null) {
            mCurKeyAction = value;
            if (mResourceManager != null) {
                if (mResourceManager.isInCameraRear()) {
                    if (mCurKeyAction == EKeyAction.RELEASE
                        && mHandleKeyAction == EKeyAction.PRESS) {
                        LogUtil.verbose(TAG, "VR key up in camera need handle");
                    } else {
                        LogUtil.verbose(TAG, "VR key down not handle in camera");
                        mNotHandleKeyAction = mCurKeyAction;
                        return;
                    }
                } else {
                    if (mNotHandleKeyAction == EKeyAction.PRESS
                        && mCurKeyAction == EKeyAction.RELEASE) {
                        LogUtil.verbose(TAG, "VR key up not handle after camera");
                        mNotHandleKeyAction = 0;
                        return;
                    }
                }
            }
            mHandleKeyAction = mCurKeyAction;
            if (isAapConnected()) {
                mHandleInputEvent.handleKeyEvent(key, value, priority);
            } else {
                LogUtil.info(TAG, "Do not handle hard key if AA is disconnecting");
            }
        }
    }

    /**
     * register HardKey Listener.
     */
    private void registerHardKeyListener() {
        LogUtil.verbose(TAG, "registerHardKeyListener is invoke~");
        if (mHardKeyManager != null) {
            mHardKeyManager.registerHardKeyListener(mHardKeyListener);
        }
    }

    /**
     * unregister HardKey Listener.
     */
    private void unregisterHardKeyListener() {
        LogUtil.verbose(TAG, "unregisterHardKeyListener is invoke~");
        if (mHardKeyManager != null) {
            mHardKeyManager.unregisterHardKeyListener(mHardKeyListener);
        }
    }

    private static final String VEHICLE_ID = "vehicle_id";
    private static final int RANDOM_RANGE = 1000;

    private int getVehicleIdSuffix() {
        SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                    mContext.getPackageName(), Context.MODE_PRIVATE);
        int vehicleIdSuffix = sharedPreferences.getInt(VEHICLE_ID, -1);
        if (vehicleIdSuffix == -1) {
            LogUtil.info(TAG, "Regenerate VehicleId Suffix");
            Random random = new Random();
            vehicleIdSuffix = random.nextInt(RANDOM_RANGE);
            Editor editor = sharedPreferences.edit();
            editor.putInt(VEHICLE_ID, vehicleIdSuffix);
            editor.commit();
        }
        LogUtil.info(TAG, "VehicleId Suffix is " + vehicleIdSuffix);
        return vehicleIdSuffix;
    }

    /**
     * Send next song key to Md.
     *
     */
    public void next() {
        long now = SystemClock.uptimeMillis();
        if (now < (mLastNextKeyEventTime + KEY_CALLBACK_DEBOUNCE_DELAY)) {
            LogUtil.info(TAG, "Ignore operation due to sendNextKey in 500ms");
            return;
        }
        mLastNextKeyEventTime = now;
        LogUtil.info(TAG, "next");
        if (mHandleInputEvent != null && isAapConnected()) {
            mHandleInputEvent.sendNextKey(true);
            mHandleInputEvent.sendNextKey(false);
        }
    }

    /**
     * Send previous song key to Md.
     *
     */
    public void previous() {
        long now = SystemClock.uptimeMillis();
        if (now < (mLastPreKeyEventTime + KEY_CALLBACK_DEBOUNCE_DELAY)) {
            LogUtil.info(TAG, "Ignore operation due to sendPreviousKey in 500ms");
            return;
        }
        mLastPreKeyEventTime = now;
        LogUtil.info(TAG, "previous");
        if (mHandleInputEvent != null && isAapConnected()) {
            mHandleInputEvent.sendPreviousKey(true);
            mHandleInputEvent.sendPreviousKey(false);
        }
    }

    /**
     * Send playOrPause song key to Md.
     *
     */
    public void playOrPause() {
        LogUtil.info(TAG, "playOrPause not support");
    }

    /**
     * Get current music status.
     *
     * @return musicStatus  current music status.
     */
    public int getMusicStatus() {
        int musicStatus = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
        if (mInstrumentClusterListener != null) {
            musicStatus = mInstrumentClusterListener.getAapMediaPlayState();
        }
        LogUtil.info(TAG, "getMusicStatus musicStatus : " + musicStatus);
        return musicStatus;
    }

    /**
     * Send play key to Md.
     *
     */
    public void play() {
        LogUtil.info(TAG, "play");
        int musicStatus = getMusicStatus();
        LogUtil.info(TAG, "play is media start:" + StateManager.getInstance().isMediaStart());
        if (mHandleInputEvent != null && isAapConnected()
            && (musicStatus != DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING.ordinal()
            || !StateManager.getInstance().isMediaStart())) {
            mHandleInputEvent.sendPlayKey(true);
            mHandleInputEvent.sendPlayKey(false);
        }
    }

    /**
     * Send pause key to Md.
     *
     */
    public void pause() {
        LogUtil.info(TAG, "pause");
        if (mHandleInputEvent != null && isAapConnected()) {
            mHandleInputEvent.sendPauseKey(true);
            mHandleInputEvent.sendPauseKey(false);
        }
    }

    /**
     * onBluetoothBondStateChanged.
     *
     * @param state  bond state.
     * @param device  BluetoothDevice.
     */
    public void onBluetoothBondStateChanged(int state,BluetoothDevice device) {
        if (mAapBluetoothManager != null) {
            mAapBluetoothManager.onBluetoothBondStateChanged(state,device);
        }
    }

    /**
     * notify surface destoryed.
     */
    public void notifySurfaceDestoryed() {
        LogUtil.info(TAG, "Suface is destoryed");
        if (mAapVideoManager != null) {
            mAapVideoManager.hideVideo();
        }
    }

    public boolean getFinishBroadcastFlag() {
        LogUtil.info(TAG, "getFinishBroadcastFlag :" + mIsSendFinishBroadcast);
        return mIsSendFinishBroadcast;
    }

    /**
     * int channel frequency map.
     */
    private void initChannelFrequencyMap() {
        if (mChannelFrequencyMap == null) {
            LogUtil.info(TAG, "initChannelFrequencyMap failed");
            return;
        }
        mChannelFrequencyMap.put(1, 2412);
        mChannelFrequencyMap.put(2, 2417);
        mChannelFrequencyMap.put(3, 2422);
        mChannelFrequencyMap.put(4, 2427);
        mChannelFrequencyMap.put(5, 2432);
        mChannelFrequencyMap.put(6, 2437);
        mChannelFrequencyMap.put(7, 2442);
        mChannelFrequencyMap.put(8, 2447);
        mChannelFrequencyMap.put(9, 2452);
        mChannelFrequencyMap.put(10, 2457);
        mChannelFrequencyMap.put(11, 2462);
        mChannelFrequencyMap.put(12, 2467);
        mChannelFrequencyMap.put(13, 2472);
        mChannelFrequencyMap.put(14, 2484);
        mChannelFrequencyMap.put(36, 5180);
        mChannelFrequencyMap.put(40, 5200);
        mChannelFrequencyMap.put(44, 5220);
        mChannelFrequencyMap.put(48, 5240);
        mChannelFrequencyMap.put(52, 5260);
        mChannelFrequencyMap.put(56, 5280);
        mChannelFrequencyMap.put(60, 5300);
        mChannelFrequencyMap.put(64, 5320);
        mChannelFrequencyMap.put(100, 5500);
        mChannelFrequencyMap.put(104, 5520);
        mChannelFrequencyMap.put(108, 5540);
        mChannelFrequencyMap.put(112, 5560);
        mChannelFrequencyMap.put(116, 5580);
        mChannelFrequencyMap.put(120, 5600);
        mChannelFrequencyMap.put(124, 5620);
        mChannelFrequencyMap.put(128, 5640);
        mChannelFrequencyMap.put(132, 5660);
        mChannelFrequencyMap.put(136, 5680);
        mChannelFrequencyMap.put(140, 5700);
        mChannelFrequencyMap.put(144, 5720);
        mChannelFrequencyMap.put(149, 5745);
        mChannelFrequencyMap.put(153, 5765);
        mChannelFrequencyMap.put(157, 5785);
        mChannelFrequencyMap.put(161, 5805);
        mChannelFrequencyMap.put(165, 5825);
    }

    /**
     * Change channel to frequency.
     * @param channel  channel array.
     * @return frequency array.
     */
    private int[] changeChannelToFrequency(int[] channel) {
        LogUtil.info(TAG, "changeChannelToFrequency");
        int[] frequency = null;
        if (channel != null && channel.length > 0) {
            LogUtil.info(TAG, "changeChannelToFrequency channel length:" + channel.length);
            frequency = new int[channel.length];
            for (int count = 0; count < channel.length; count++) {
                if (mChannelFrequencyMap != null
                    && mChannelFrequencyMap.containsKey(channel[count])) {
                    frequency[count] = mChannelFrequencyMap.get(channel[count]);
                    LogUtil.info(TAG, "changeChannelToFrequency frequency["
                        + count + "] = " + frequency[count]
                        + " Channel[" + count + "] = " + channel[count]);
                }
            }
        }
        return frequency;
    }

    public interface StatusChangeListener {
        public void onPhoneManagerStatusChanged(DeviceMirrorDevice linkDevice,
            DeviceMirrorConst.DeviceMirrorStatus linkStatus,
            DeviceMirrorConst.LinkErrorCode errorCode);

        public void onPhoneManagerBatteryStatusNotification(
            int batteryLevel,int timeRemainingS, boolean batteryCritical);

        public void onPhoneManagerSetupWifiAp(DeviceMirrorDevice linkDevice,
            boolean isMdRequest);

        public void onPhoneManagerPoorWirelessNetworkConnectivity();

        public void onPhoneManagerNotSupportAa(DeviceMirrorDevice linkDevice);

        public void onVehicleReqAoaMode(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorMode linkMode);

        public void onVehicleReqRfcommDisconnect(DeviceMirrorDevice linkDevice);

        public void onVehicleReqResetUsb(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorMode linkMode);

        public void notifiSupportAapWirelessResult(DeviceMirrorDevice linkDevice,
            boolean support, String seriNum);

        public int[] getSupportedWiFiChannels(int mode);

        public void sentAaTbtInfo(int infoCode, String textInformation, int[] turnByTurnInformation);

        public void notifyMdRequestWifiStart(DeviceMirrorDevice mirrorDevice, boolean isTimeout);

        public boolean isHuBusy();

        public void clearAaLocalIpcMediaInfo();

        public String getStartRequestReason(int deviceId);

        public boolean getSensorIsAvailable(int sensorFeatureId);

    }

    /**
     * register StatusChanage Listener.
     */
    public void registerStatusChangeListener(StatusChangeListener listener) {
        mStatusChangeListener = listener;
    }

    /**
     * unregister StatusChanage Listener.
     */
    public void unregisterStatusChangeListener() {
        mStatusChangeListener = null;
    }

    public void clearAaLocalIpcMediaInfo() {
        mStatusChangeListener.clearAaLocalIpcMediaInfo();
    }

    /**
     * Check And Request Aa Audio.
     */
    public void checkAndRequestAaAudio() {
        new Thread() {
            public void run() {
                if (mResourceManager != null) {
                    LogUtil.debug(TAG, "checkAndRequestAaAudio is invoke");
                    mResourceManager.checkAndRequestAaAudio();
                }
            }
        }.start();
    }

    /**
     * Request mic focus in voice session R08-275.
     */
    private void requestMicFocus() {
        LogUtil.debug(TAG, "voice session request mic focus.");
        boolean hasMicFocus = StateManager.getInstance().getMicFocusState();
        LogUtil.debug(TAG, "requestMicFocus hasMicFocus: " + hasMicFocus);
        if (!hasMicFocus) {
            int result = -1;
            if (mResourceManager != null) {
                result = mResourceManager.requestMicFocus(ResourceConst
                    .MicFocusRequest.MICFOCUS_REQUEST_ANDROIDAUTO_VR);
                LogUtil.debug(TAG, "requestMicFocus request : " + result);
            }
            if (result == ResourceConst
                    .MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal()) {
                StateManager.getInstance().setMicFocusState(true);
            } else {
                LogUtil.debug(TAG, "voice session can not get mic focus.");
                StateManager.getInstance().setMicFocusState(false);
            }
        }
    }

    /**
     * Release mic focus in voice session R08-277.
     */
    private void releaseMicFocus() {
        if (mResourceManager != null) {
            boolean hasMicFocus = StateManager.getInstance().getMicFocusState();
            LogUtil.debug(TAG, "releaseMicFocus hasMicFocus: " + hasMicFocus);
            if (hasMicFocus) {
                int ret = mResourceManager.requestMicFocus(ResourceConst
                    .MicFocusRequest.MICFOCUS_RELEASE_ANDROIDAUTO_VR);
                LogUtil.debug(TAG, "releaseMicFocus result: " + ret);
                if (ret == ResourceConst
                        .MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal()) {
                    StateManager.getInstance().setMicFocusState(false);
                }
            }
        }
    }

    /**
     * Stop Native navi play.
     */
    public void stopNativeNaviPlay() {
        if (mResourceManager == null) {
            LogUtil.verbose(TAG, "stopNativeNaviPlay mResourceManager is null return");
            return;
        }
        boolean isTomTomNaviPlay = AapAudioFocusManager.getInstance().getTomTomNaviState();
        boolean naviFocus = StateManager.getInstance().getNaviFocusState();
        boolean hasFocus = mResourceManager.getAaLastAudioFocusState();
        LogUtil.verbose(TAG, "stopNativeNaviPlay isTomTomNaviPlay:" + isTomTomNaviPlay
                + "naviFocus:" + naviFocus + " hasFocus:" + hasFocus);
        // add for CACDF-122654,only call cancelInterrupt
        // when source is media and TomTom navi play.
        if (isTomTomNaviPlay && hasFocus) {
            mResourceManager.cancelInterrupt();
        }
    }

    /**
     * Connect HFP during same device rfcomm connected.
     * @param device  bluetooth device.
     */
    private void connectHfpDuringRfcommConnected(BluetoothDevice device) {
        LogUtil.verbose(TAG, "connectHfpDuringRfcommConnected start device:" + device);
        if (device != null && device.getAddress() != null) {
            AapRfcommConnection connection = mAapWirelessLinkMap.get(device);
            boolean isHfpConnected = BluetoothController.getInstance().isHfpConnected(device);
            if (connection != null && !isHfpConnected) {
                LogUtil.verbose(TAG, "connectHfpDuringRfcommConnected connectHfp");
                BluetoothController.getInstance().connectHfp(device.getAddress());
            }
        }
        LogUtil.verbose(TAG, "connectHfpDuringRfcommConnected end");
    }

    /**
     * Get current AA device.
     */
    public DeviceMirrorDevice getCurrentDevice() {
        return mLinkDevice;
    }

    private SentAaTbtInfoListener mSentAaTbtInfoListener = new SentAaTbtInfoListener() {
        @Override
        public void sentAaTbtInfo(int infoCode, String textInformation, int[] turnByTurnInformation) {
            mStatusChangeListener.sentAaTbtInfo(infoCode, textInformation, turnByTurnInformation);
        }
    };

    /**
     * onVrHwKeyChanged.
     */
    public void onVrHwKeyChanged(boolean status) {
        boolean isNativeVrStart = AapAudioFocusManager.getInstance().getNativeVrState();
        if (isNativeVrStart) {
            LogUtil.verbose(TAG, "onVrHwKeyChanged isNativeVrStart");
            return;
        }
        if (status) {  //  press:true
            mIsVrLongPress = false;
            if (GalReceiver.VOICE_RECOGNITION_STATE_ENDED == StateManager.getInstance().getVoiceSessionState()) {
                LogUtil.verbose(TAG, "onVrHwKeyChanged VOICE_RECOGNITION_STATE_ENDED");
                // Judge whether long press or not when voice session is not start
                mIsVrKeyUp = false;
                mIsJudgeLongPress = true;
                startJudgeLongPressThread();
            } else {
                mIsKeyDown = true;
                mIsJudgeLongPress = false;
                // Send key when voice session is start
                LogUtil.verbose(TAG, "onVrHwKeyChanged sendVrKey true");
                sendVrKey(status);
            }
        } else {  //  release:false
            LogUtil.verbose(TAG, "onVrHwKeyChanged mIsJudgeLongPress: " + mIsJudgeLongPress
                + " mIsVrLongPress: " + mIsVrLongPress);
            mIsKeyDown = false;
            mIsVrKeyUp = true;
            // Do not send search key up when start voice session by long press
            if (!mIsVrLongPress) {
                // Do not send key up when short press search key
                if (!mIsJudgeLongPress) {
                    LogUtil.verbose(TAG, "onVrHwKeyChanged sendVrKey false");
                    sendVrKey(status);
                }
            }
        }
    }

    /**
     * Start ResetUsb Thread.
     */
    public void startJudgeLongPressThread() {
        LogUtil.verbose(TAG, "startJudgeLongPressThread is invoke!");
        mJudgeLongPressThread = new JudgeLongPressThread();
        if (mJudgeLongPressThread != null) {
            mJudgeLongPressThread.start();
        }
    }

    public class JudgeLongPressThread extends Thread {
        @Override
        public void run() {
            LogUtil.verbose(TAG, "judgeLongPressThread mIsVrKeyUp " + mIsVrKeyUp
                + " mIsJudgeLongPress " + mIsJudgeLongPress);
            for (int index = 0; index < AAP_LONG_PRESS_MAX_TIME_COUNT; index++) {
                if (mIsVrKeyUp) {
                    // Key is UP, short press release VR hard key
                    LogUtil.verbose(TAG, "JudgeLongPressThread break");
                    break;
                } else {
                    try {
                        Thread.sleep(AAP_LONG_PRESS_MAX_TIME);  //  sleep 500ms
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                        LogUtil.info(TAG, "JudgeLongPressThread InterruptedException");
                        Thread.currentThread().interrupt();
                    }
                }
            }
            // Long press timer > 500ms send long press event
            if (!mIsVrKeyUp) {
                mIsVrLongPress = true;
                if (mGal != null && mGal.mainDisplayInputSource != null) {
                    LogUtil.verbose(TAG, "judgeLongPressThread sendKeyLongEvent");
                    mGal.mainDisplayInputSource.sendKeyLongEvent(KeyCode.KEYCODE_SEARCH.getNumber());
                }
            }
            LogUtil.verbose(TAG, "judgeLongPressThread exit");
        }
    }
}
