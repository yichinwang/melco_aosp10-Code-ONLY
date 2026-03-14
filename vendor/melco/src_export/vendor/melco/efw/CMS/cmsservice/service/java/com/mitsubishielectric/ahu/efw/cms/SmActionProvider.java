/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.hardware.usb.UsbManager.ACTION_USB_DEVICE_ATTACHED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.SM_ACTION_PROVIDER;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.DeferredActionsHandler.FOR_ALL_DEVICES;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.StateMachineNotifier.notifyBtDeviceAddForUsbConnectedDevice;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.NOTIFY_CONNECTION_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_A2DP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_HFP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.DISABLE_A2DP_DETECTION;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.DISABLE_HFP_DETECTION;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.MERGED_TO;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_MTP;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_USB_IPOD;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISPOSING;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.STANDBY;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiManager;
import android.os.Process;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothA2dpServerListener;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListener;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SmActionProviderEnum;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.statemachine.DeferredActionsHandler;
import com.mitsubishielectric.ahu.efw.cms.statemachine.ISmActionProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.common.Const;

/**
 * ISmDeviceManager implementation. Adopts and hides ConnectionManagementServiceImpl and
 * CallbackManger realization from CMS StateMachine.
 */
public final class SmActionProvider implements ISmActionProvider {

    private static final LogdogCMS mLog = new LogdogCMSImpl(SM_ACTION_PROVIDER);

    private static final int START_PROJECTION_TIMEOUT_IN_SECONDS = 90;
    /** Value is set according to CACDF-19184 */
    private static final int REATTACH_TIMEOUT_IN_SECONDS = 30;

    private static final int REATTACH_TIMEOUT_IN_MS = REATTACH_TIMEOUT_IN_SECONDS * 1000;
    private final ConnectionManagementServiceImpl mCmsBinder;
    private final CallbackManager mCallbackManager;
    private final ConnectionManagementService mContext;
    private final IDeviceInfoManager mDeviceInformationManager;

    public SmActionProvider(
            @NonNull ConnectionManagementServiceImpl cmsBinder,
            @NonNull CallbackManager callbackManager,
            @NonNull ConnectionManagementService context) {
        mCmsBinder = cmsBinder;
        mCallbackManager = callbackManager;
        mContext = context;
        mDeviceInformationManager = mContext.getLocalService(IDeviceInfoManager.class);
    }

    @Override
    public boolean generateFail(int deviceId) {
        mLog.m(SmActionProviderEnum.GENERATE_FAIL, deviceId);
        boolean result = false;
        DeviceInformation info = getDeviceInfo(deviceId);
        if (info != null) {
            mCallbackManager.notifyActFail(deviceId);
        }
        return result;
    }

    @Override
    public boolean notify(int deviceId, int data) {
        mLog.m(SmActionProviderEnum.NOTIFY, deviceId, data);
        boolean result = false;
        if (getDeviceInfo(deviceId) != null) {
            result = true;
        }
        return result;
    }

    @Override
    public boolean setState(int deviceId, int state) {
        mLog.m(SmActionProviderEnum.SET_STATE, deviceId, TransitionState.findStateByOrdinal(state));
        boolean result = false;
        DeviceInformation info = getDeviceInfo(deviceId);
        if (info != null) {
            TransitionState newState = TransitionState.findStateByOrdinal(state);
            if (newState != null) {
                info.setState(newState.name());
                result = true;
            }
        }

        return result;
    }

    @Override
    public boolean setCapabilityState(int deviceId, @NonNull String capability, int state) {
        mLog.m(SmActionProviderEnum.SET_CAPABILITY_STATE, deviceId, capability, state);
        return mCmsBinder.setCapabilityState(deviceId, capability, state);
    }

    @Override
    public boolean startCarplay(int deviceId) {
        mLog.m(SmActionProviderEnum.START_CARPLAY, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_CARPLAY_FORCE);
    }

    @Override
    public boolean startCarplayAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.START_CARPLAY_AUTO, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_CARPLAY_AUTO);
    }

    @Override
    public boolean stopCarplay(int deviceId) {
        mLog.m(SmActionProviderEnum.STOP_CARPLAY, deviceId);
        return requestProjectionStop(deviceId, Events.EV_STOP_CARPLAY_FORCE);
    }

    @Override
    public boolean startWifiCarplay(int deviceId) {
        mLog.m(SmActionProviderEnum.START_WIFI_CARPLAY, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_WIFI_CARPLAY_FORCE);
    }

    @Override
    public boolean startWifiCarplayAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.START_WIFI_CARPLAY_AUTO, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_WIFI_CARPLAY_AUTO);
    }

    @Override
    public boolean stopWifiCarplay(int deviceId) {
        mLog.m(SmActionProviderEnum.STOP_WIFI_CARPLAY, deviceId);
        return requestProjectionStop(deviceId, Events.EV_STOP_WIFI_CARPLAY_FORCE);
    }

    @Override
    public boolean startCarlife(int deviceId) {
        mLog.m(SmActionProviderEnum.START_CARLIFE, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_CARLIFE_FORCE);
    }

    @Override
    public boolean startCarlifeAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.START_CARLIFE, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_CARLIFE_AUTO);
    }

    @Override
    public boolean stopCarlife(int deviceId) {
        mLog.m(SmActionProviderEnum.STOP_CARLIFE, deviceId);
        return requestProjectionStop(deviceId, Events.EV_STOP_CARLIFE_FORCE);
    }

    @Override
    public boolean startWifiCarlife(int deviceId) {
        mLog.m(SmActionProviderEnum.START_WIFI_CARLIFE, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_WIFI_CARLIFE_FORCE);
    }

    @Override
    public boolean startWifiCarlifeAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.START_WIFI_CARLIFE, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_WIFI_CARLIFE_AUTO);
    }

    @Override
    public boolean stopWifiCarlife(int deviceId) {
        mLog.m(SmActionProviderEnum.STOP_WIFI_CARLIFE, deviceId);
        return requestProjectionStop(deviceId, Events.EV_STOP_WIFI_CARLIFE_FORCE);
    }

    @Override
    public boolean startAndroidAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.START_ANDROID_AUTO, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_ANDROID_AUTO_FORCE);
    }

    @Override
    public boolean startAndroidAutoAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.START_ANDROID_AUTO_AUTO, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_ANDROID_AUTO_AUTO);
    }

    @Override
    public boolean stopAndroidAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.STOP_ANDROID_AUTO, deviceId);
        return requestProjectionStop(deviceId, Events.EV_STOP_ANDROID_AUTO_FORCE);
    }

    @Override
    public boolean startWifiAndroidAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.START_WIFI_ANDROID_AUTO, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_WIFI_ANDROID_AUTO_FORCE);
    }

    @Override
    public boolean startWifiAndroidAutoAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.START_WIFI_ANDROID_AUTO, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_WIFI_ANDROID_AUTO_AUTO);
    }

    @Override
    public boolean stopWifiAndroidAuto(int deviceId) {
        mLog.m(SmActionProviderEnum.STOP_WIFI_ANDROID_AUTO, deviceId);
        return requestProjectionStop(deviceId, Events.EV_STOP_WIFI_ANDROID_AUTO_FORCE);
    }

    @Override
    public boolean startIpod(int deviceId) {
        mLog.m(SmActionProviderEnum.START_IPOD, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_IPOD_FORCE);
    }

    @Override
    public boolean stopIpod(int deviceId) {
        mLog.m(SmActionProviderEnum.STOP_IPOD, deviceId);
        return requestProjectionStop(deviceId, Events.EV_STOP_IPOD_FORCE);
    }

    @Override
    public boolean disconnectHfp(int deviceId) {
        mLog.m(SmActionProviderEnum.DISCONNECT_HFP, deviceId);
        return disconnectProfile(deviceId, BluetoothProfile.HEADSET_CLIENT);
    }

    @Override
    public boolean disconnectA2dp(int deviceId) {
        mLog.m(SmActionProviderEnum.DISCONNECT_A_2DP, deviceId);
        return disconnectProfile(deviceId, BluetoothProfile.A2DP_SINK);
    }

    @Override
    public boolean nop(int deviceId) {
        mLog.m(SmActionProviderEnum.NOP, deviceId);
        return true;
    }

    @Override
    public boolean disableHtpDetection(int deviceId) {
        mLog.m(SmActionProviderEnum.DISABLE_HTP_DETECTION, deviceId);
        boolean result = false;
        DeviceInformation di = getDeviceInfo(deviceId);
        if (di != null) {
            di.setExtraData(DISABLE_HFP_DETECTION, Boolean.toString(true));
            result = true;
        }
        return result;
    }

    @Override
    public boolean enableHtpDetection(int deviceId) {
        mLog.m(SmActionProviderEnum.ENABLE_HTP_DETECTION, deviceId);
        boolean result = false;
        DeviceInformation di = getDeviceInfo(deviceId);
        if (di != null) {
            di.setExtraData(DISABLE_HFP_DETECTION, Boolean.toString(false));
            result = true;
        }
        return result;
    }

    @Override
    public boolean disableA2dpDetection(int deviceId) {
        mLog.m(SmActionProviderEnum.DISABLE_A_2DP_DETECTION, deviceId);
        boolean result = false;
        DeviceInformation di = getDeviceInfo(deviceId);
        if (di != null) {
            di.setExtraData(DISABLE_A2DP_DETECTION, Boolean.toString(true));
            result = true;
        }
        return result;
    }

    @Override
    public boolean enableA2dpDetection(int deviceId) {
        mLog.m(SmActionProviderEnum.ENABLE_A_2DP_DETECTION, deviceId);
        boolean result = false;
        DeviceInformation di = getDeviceInfo(deviceId);
        if (di != null) {
            di.setExtraData(DISABLE_A2DP_DETECTION, Boolean.toString(false));
            result = true;
        }
        return result;
    }

    @Override
    public boolean stopProjectionAp() {
        mLog.m(SmActionProviderEnum.STOP_PROJECTION_AP);
        WifiManager manager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        return manager != null && manager.stopSoftAp();
    }

    @Override
    public boolean disableWifiClientMode() {
        mLog.m(SmActionProviderEnum.DISABLE_WIFI_CLIENT_MODE);

        WifiManager manager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        return manager != null && manager.setWifiEnabled(false);
    }

    @Override
    public boolean is5HGzAp() {
        WifiManager manager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        return CmsUtils.isWifiApEnabled(manager, WifiManager.WIFI_FREQUENCY_BAND_5GHZ);
    }

    @Override
    public boolean hasCapMtp(int deviceId) {
        boolean result = false;
        DeviceInformation di = getDeviceInfo(deviceId);
        if (di != null) {
            result = di.getCapabilities().contains(CAP_MTP);
        }
        return result;
    }

    @Override
    public boolean hasCapIpod(int deviceId) {
        boolean result = false;
        DeviceInformation di = getDeviceInfo(deviceId);
        if (di != null) {
            result = di.getCapabilities().contains(CAP_USB_IPOD);
        }
        return result;
    }

    @Override
    public boolean startMtp(int deviceId) {
        mLog.m(SmActionProviderEnum.START_MTP);
        return handleMtpBroadcast(deviceId, true);
    }

    @Override
    public boolean stopMtp(int deviceId) {
        mLog.m(SmActionProviderEnum.STOP_MTP, deviceId);
        return handleMtpBroadcast(deviceId, false);
    }

    @Override
    public boolean rejectA2dp(int state) {
        mLog.m(SmActionProviderEnum.REJECT_A_2DP, state);
        return handleRejectA2dp(state);
    }

    @Override
    public boolean setProjectionA2dpRejectAddress(int deviceId) {
        mLog.m(SmActionProviderEnum.SET_PROJECTION_A_2DP_REJECT_ADDRESS, deviceId);
        return handleSetProjectionA2dpRejectAddress(deviceId);
    }

    @Override
    public boolean checkUsbState(int deviceId) {
        mLog.m(SmActionProviderEnum.CHECK_USB_STATE, deviceId);
        boolean result = mCmsBinder.getUsbDeviceById(deviceId) != null;
        if (!result) {
            LocalCmsCallback cb = i -> mLog.i(SmActionProviderEnum.CHECK_USB_STATE, "r: " + i);
            mContext.getLocalService(IStateMachine.class)
                    .requestAction(deviceId, TransitionEvent.EV_DISCONNECT_USB, cb);

            IDeviceInfoManager deviceInfoMng = mContext.getLocalService(IDeviceInfoManager.class);
            DeviceInformation di = deviceInfoMng.getDeviceInformation(deviceId);

            deviceInfoMng.setConnected(deviceId, CONN_USB, false);
            mContext.getLocalService(ICallbackManager.class)
                    .changedDeviceStatus(deviceId, NOTIFY_CONNECTION_STATUS_CHANGED, di);
        }
        return result;
    }

    @Override
    public boolean checkCapCarplayActive(int deviceId) {
        mLog.i(SmActionProviderEnum.CHECK_CAP_CARPLAY_ACTIVE, "device: " + deviceId);
        boolean result = false;

        IDeviceInfoManager deviceInfoMng = mContext.getLocalService(IDeviceInfoManager.class);
        DeviceInformation device = deviceInfoMng.getDeviceInformation(deviceId);
        if (device != null && device.getCapabilityState(CAP_CARPLAY) == ACTIVE) {
            result = true;
        }

        mLog.i(SmActionProviderEnum.CHECK_CAP_CARPLAY_ACTIVE, "result: " + result);
        return result;
    }

    @Override
    public boolean startWifiAndroidAutoMd(int deviceId) {
        mLog.m(SmActionProviderEnum.CHECK_USB_STATE, deviceId);
        return requestProjectionStart(deviceId, Events.EV_START_WIFI_ANDROID_AUTO_MD);
    }

    @Override
    public boolean waitForUsbAction(int deviceId) {
        mLog.m(SmActionProviderEnum.WAIT_FOR_USB_ACTION, deviceId);
        LockableCmsCallback usbWait = new LockableCmsCallback();
        smWaitForUsbDevice(deviceId, usbWait);
        return usbWait.getResult(REATTACH_TIMEOUT_IN_SECONDS) == Constants.SUCCESS_STATUS;
    }

    @Override
    public boolean isA2dpConnected(int deviceId) {
        boolean result = false;
        DeviceInformation di = getDeviceInfo(deviceId);
        if (di != null) {
            result = di.getConnected().contains(CONN_A2DP);
        }
        return result;
    }

    @Override
    public boolean isHfpConnected(int deviceId) {
        boolean result = false;
        DeviceInformation di = getDeviceInfo(deviceId);
        if (di != null) {
            result = di.getConnected().contains(CONN_HFP);
        }
        return result;
    }

    private void smWaitForUsbDevice(int deviceId, @NonNull LockableCmsCallback cb) {
        new Thread(
                        () -> {
                            synchronized (mCmsBinder.getActionReceiver().getLock()) {
                                UsbDevice usbDevice = mCmsBinder.getUsbDeviceById(deviceId);
                                if (usbDevice == null) {
                                    mCmsBinder
                                            .getActionReceiver()
                                            .addAction(
                                                    ACTION_USB_DEVICE_ATTACHED,
                                                    intent -> smWaitForUsbDevice(deviceId, cb),
                                                    REATTACH_TIMEOUT_IN_MS);
                                } else {
                                    cb.onFinish(Constants.SUCCESS_STATUS);
                                }
                            }
                        })
                .start();
    }

    private boolean handleRejectA2dp(int state) {
        BluetoothA2dpServerListener a2dpServerListener =
                mContext.getLocalService(IBtManager.class).getBtProfileAdapter().getA2dpListener();

        if (state == Constants.TRUE_VALUE) {
            a2dpServerListener.reject(false);
        }
        a2dpServerListener.reject(CmsUtils.intToBoolean(state));

        if (state == Constants.FALSE_VALUE) {
            DeferredActionsHandler handler =
                    mContext.getLocalService(IStateMachine.class).getDeferredHandler();
            handler.removeAction(notifyBtDeviceAddForUsbConnectedDevice, FOR_ALL_DEVICES);
        }

        return true;
    }

    private boolean handleSetProjectionA2dpRejectAddress(int deviceId) {
        boolean result = false;
        DeviceInformation info = getDeviceInfo(deviceId);
        if (info != null) {
            String btAddress = info.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
            if (BluetoothAdapter.checkBluetoothAddress(btAddress)) {
                BluetoothA2dpServerListener a2dpListener =
                        mContext.getLocalService(IBtManager.class)
                                .getBtProfileAdapter()
                                .getA2dpListener();
                BluetoothDevice remoteDevice = mContext.getBtAdapter().getRemoteDevice(btAddress);
                a2dpListener.setProjectionA2dpRejectAddress(remoteDevice);
                a2dpListener.reject(true);
                result = true;
            } else {
                mLog.w(
                        SmActionProviderEnum.HANDLE_SET_PROJECTION_A_2DP_REJECT_ADDRESS,
                        btAddress + " is invalid MAC. Deferred call created.");

                DeferredActionsHandler handler =
                        mContext.getLocalService(IStateMachine.class).getDeferredHandler();
                handler.addAction(
                        () -> {
                            setProjectionA2dpRejectAddress(deviceId);
                        },
                        notifyBtDeviceAddForUsbConnectedDevice,
                        deviceId);
                result = true;
            }
        } else {
            mLog.w(
                    SmActionProviderEnum.HANDLE_SET_PROJECTION_A_2DP_REJECT_ADDRESS,
                    "DeviceInformation for " + deviceId + " was not found");
        }

        return result;
    }

    private boolean handleMtpBroadcast(int deviceId, boolean isUsbHandled) {
        boolean result = false;
        Intent mtpIntent = new Intent();
        mtpIntent.setComponent(
                new ComponentName(
                        "com.allgo.handler.mtpdevice",
                        "com.allgo.handler.mtpdevice.HandlerStarter"));
        DeviceInformation dev = getDeviceInfo(deviceId);
        UsbDevice usbDev = mCmsBinder.getUsbDeviceById(deviceId);
        if (dev != null && usbDev != null) {
            if (isUsbHandled) {
                mtpIntent.setAction(Const.CMS_START_MTP_ACTION_INTENT);
                mtpIntent.putExtra(UsbManager.EXTRA_DEVICE, usbDev);
            } else {
                mtpIntent.setAction(Const.CMS_STOP_MTP_ACTION_INTENT);
            }
            mContext.sendBroadcastAsUser(mtpIntent, Process.myUserHandle(), null);
            result = true;
        }
        return result;
    }

    private boolean disconnectProfile(int deviceId, int profile) {
        boolean result = false;
        DeviceInformation info = getDeviceInfo(deviceId);
        if (info != null) {
            String btAddress = info.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
            if (BluetoothAdapter.checkBluetoothAddress(btAddress)) {
                BluetoothProfileListener<?> profileListener =
                        mContext.getLocalService(IBtManager.class)
                                .getBtProfileAdapter()
                                .getProfileListener(profile);
                BluetoothDevice remoteDevice = mContext.getBtAdapter().getRemoteDevice(btAddress);

                if (remoteDevice != null
                        && profileListener.getConnectedDevices().contains(remoteDevice)) {
                    result = profileListener.disconnect(remoteDevice);
                } else {
                    result = true;
                }
            }
        }
        return result;
    }

    @Nullable
    private DeviceInformation getDeviceInfo(int deviceId) {
        DeviceInformation di = mDeviceInformationManager.getDeviceInformation(deviceId);
        if (di != null) {
            int redirectId =
                    CmsUtils.getIntegerFromString(di.getExtraData(MERGED_TO), INVALID_DEVICE_ID);
            if (redirectId != INVALID_DEVICE_ID && redirectId != deviceId) {
                di = getDeviceInfo(redirectId);
            }
        }
        return di;
    }

    private boolean requestProjectionStart(int deviceId, int action) {
        return requestProjection(deviceId, action);
    }

    private boolean requestProjectionStop(int deviceId, int action) {
        requestProjection(deviceId, action);
        // Projection stop cannot be unsuccessful
        // 1. DMM die during stopping projection then there is no reason to continue it
        // 2. DMM does not response and timeout happens CMS cannot also continue projection
        //    because it means DMM is unknown state and for fail-safe behavior better to clear CMS
        //    state (CACDF-20483)
        return true;
    }

    private boolean requestProjection(int deviceId, int action) {
        LockableCmsCallback resultCb = new LockableCmsCallback();
        boolean result = false;

        new Thread(() -> mCmsBinder.requestProjectionInternal(deviceId, action, resultCb)).start();

        int status = resultCb.getResult(START_PROJECTION_TIMEOUT_IN_SECONDS);
        if (status != Constants.SUCCESS_STATUS) {
            if (status == LockableCmsCallback.TIMEOUT_RESULT) {
                mContext.getMelcoService(FirewallWrapper.class).firewallAct(deviceId, false);
            }
            DeviceInformation dev = getDeviceInfo(deviceId);
            if (dev != null) {
                DeviceInformationManager devInfoManager =
                        (DeviceInformationManager) mDeviceInformationManager;
                dev.getCapabilityStatus().entrySet().stream()
                        .filter(capStat -> (capStat.getValue() & (STANDBY | DISPOSING)) != 0)
                        .forEach(
                                cap ->
                                        devInfoManager.setCapabilityState(
                                                dev.getId(), cap.getKey(), DISACTIVE));
            }
        } else {
            result = true;
        }
        return result;
    }
}
