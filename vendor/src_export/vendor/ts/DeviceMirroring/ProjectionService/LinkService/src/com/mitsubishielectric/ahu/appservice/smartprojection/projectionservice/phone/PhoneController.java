///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    PhoneController.java
/// @brief   The parent controller of projection class.
/// @details The parent controller of projection class.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.CommonUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DeviceStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device.DeviceManager;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The parent controller of projection class.
 */
public abstract class PhoneController {
    public static final String TAG = "PhoneController";
    /**
     * Connection type for disconnect connected device.
     */
    public static final int TYPE_CONNECT_NEED_DISCONNECT = 0;
    /**
     * Connection type for show HMI mirror.
     */
    public static final int TYPE_CONNECT_SHOW_MIRROR_HMI = 1;
    /**
     * Connection type for connect new device directly.
     */
    public static final int TYPE_CONNECT_START_CONNECT = 2;

    protected Context mContext;
    protected LinkController mLinkController;
    protected PhoneManager mPhoneManager;
    /**
     * The sleep time for wait thread .
     */
    private static final int SLEEP_TIME_WAIT_DISCONNECT = 100;
    /**
     * The count of wait deactivated .
     */
    private static final int WAIT_DEACTIVATED_COUNT = 80;

    /**
     * The method of init.
     *
     * @param context        Context object.
     * @param linkController LinkController object.
     */
    public void init(Context context, LinkController linkController) {
        mContext = context;
        mLinkController = linkController;
    }

    /**
     * The method of init PhoneManager object.
     *
     * @param phoneManager PhoneManager object.
     */
    public void initPhoneManager(PhoneManager phoneManager) {
        mPhoneManager = phoneManager;
    }


    /**
     * The method of connect Android Auto or CarPlay.
     *
     * @param linkDevice The phone device.
     * @return 0: Allow to call the method of connect .
     */
    public abstract int connect(DeviceMirrorDevice linkDevice);

    /**
     * The method of disconnect Android Auto or CarPlay.
     *
     * @param linkDevice The phone device.
     * @param connectErrorCode Connect error code.
     * @return 0: Allow to call the method of disconnect .
     */
    public abstract int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode);

    /**
     * Whether support the projection .
     *
     * @param linkDevice The remote device.
     * @return true:support,false:not support;
     */
    public abstract boolean checkSupportDevice(DeviceMirrorDevice linkDevice);

    /**
     * Returns the device in deviceStatusList.
     *
     * @param linkDevice       The remote device.
     * @param deviceStatusList Device status list in memory.
     * @return The device in deviceStatusList.
     */
    public abstract DeviceMirrorDevice getTargetDevice(
            DeviceMirrorDevice linkDevice,
            ConcurrentHashMap<DeviceMirrorDevice, DeviceStatus> deviceStatusList);

    /**
     * Start to connect device.
     *
     * @param device The remote device.
     */
    public abstract void startConnectDevice(DeviceMirrorDevice device);

    /**
     * Return is the same device.
     *
     * @param device1 The first device.
     * @param device2 The second device.
     * @return true:The same device.
     */
    public abstract boolean isSameDevice(DeviceMirrorDevice device1, DeviceMirrorDevice device2);

    /**
     * Common connection method for all.
     * It need to wait the disconnection finish of connected device.
     *
     * @param newDevice  The new device
     * @param deviceList Connecting,Connected,disconnecting device list.
     */
    public void startConnect(DeviceMirrorDevice newDevice, List<DeviceMirrorDevice> deviceList) {
        if (deviceList != null && !deviceList.isEmpty()) {
            LogUtil.info(TAG, "startConnect deviceList:" + deviceList.size());
            //for (int i = 0 ; i < deviceList.size(); i++) {
            //    DeviceMirrorDevice device = deviceList.get(i);
            //    LogUtil.info(TAG,"startConnect item device:" + device);
            //}
            DeviceMirrorDevice oldDevice = deviceList.remove(0);
            conn(oldDevice, newDevice, deviceList);
        } else {
            conn(null, newDevice, null);
        }
    }

    private void showMirrorHmi() {
        if (mLinkController != null) {
            mLinkController.showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
        }
    }

    private void conn(DeviceMirrorDevice oldDevice, DeviceMirrorDevice newDevice,
                      List<DeviceMirrorDevice> deviceList) {
        DeviceState state = null;
        if (oldDevice != null) {
            int status = oldDevice.getStatus();
            LogUtil.info(TAG, "conn status:" + status);
            LogUtil.info(TAG, "conn oldDevice:" + oldDevice);
            if (status == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_ACTIVATED.ordinal() || status == DeviceMirrorConst
                    .DeviceMirrorStatus.LINK_STATUS_AAP_FRX.ordinal()
                    || status == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_ACTIVATING.ordinal()) {
                state = new ConnectedState();
            } else if (status == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_DEACTIVATING.ordinal()) {
                state = new DisconnectingState();
            } else {
                LogUtil.info(TAG, "startConnectDevice else");
                state = new OtherState();
            }
            if (state != null) {
                state.startConnect(oldDevice, newDevice, deviceList);
            }
        } else {
            LogUtil.info(TAG, "startConnectDevice and no oldDevice.");
            startConnectDevice(newDevice);
        }
    }


    private abstract class DeviceState {
        /**
         * The flag of thread of monitor disconnection
         * for the connected device.
         */
        private boolean mIsWaitDisconnect;

        protected abstract void startConnect(DeviceMirrorDevice oldDevice, DeviceMirrorDevice
                newDevice, List<DeviceMirrorDevice> deviceList);


        private void disConnectDevice(DeviceMirrorDevice device) {
            if (mLinkController != null) {
                mLinkController.disConnect(device, StatusConst.ConnectErrorCode.INVALID_CODE);
            }
        }


        protected void waitForDisconnecting(final DeviceMirrorDevice oldDevice,
                                            final DeviceMirrorDevice newDevice,
                                            List<DeviceMirrorDevice> deviceList,
                                            boolean needDisConnDevice) {
            LogUtil.info(TAG, "waitForDisconnecting start:" + needDisConnDevice);

            if (needDisConnDevice) {
                disConnectDevice(oldDevice);
            }

            mIsWaitDisconnect = true;
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    int waitCount = 0;
                    DeviceMirrorConst.DeviceMirrorStatus currStatus = null;
                    while (mIsWaitDisconnect) {
                        waitCount ++;
                        if (waitCount >= WAIT_DEACTIVATED_COUNT) {
                            LogUtil.info(TAG, "waitForDisconnectResult waitCount:"
                                    + waitCount + " tiemout");
                            mIsWaitDisconnect = false;
                            if (oldDevice != null) {
                                oldDevice.setStatus(DeviceMirrorConst
                                        .DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal());
                            }
                        }
                        if (mLinkController != null) {
                            DeviceManager deviceManager = mLinkController.getDeviceManager();
                            if (deviceManager != null) {
                                DeviceMirrorConst.DeviceMirrorStatus connectedStatus
                                        = deviceManager.getDeviceMirrorStatus(oldDevice);
                                if (connectedStatus != currStatus) {
                                    currStatus = connectedStatus;
                                    LogUtil.info(TAG, "waitForDisconnectResult connectedStatus:"
                                            + connectedStatus);
                                }
                                if (connectedStatus == DeviceMirrorConst
                                        .DeviceMirrorStatus.LINK_STATUS_DEACTIVATED
                                    || connectedStatus == DeviceMirrorConst
                                        .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED
                                    || connectedStatus == DeviceMirrorConst
                                        .DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR) {
                                    if (newDevice.getUsbDevice() != null
                                            && oldDevice != null
                                            && oldDevice.getUsbDevice() != null
                                            && newDevice.isWireLink(newDevice.getLinkType())
                                            && oldDevice.isWireLink(oldDevice.getLinkType())
                                            && newDevice.getUsbDevice().getSerialNumber().equals(
                                            oldDevice.getUsbDevice().getSerialNumber())) {
                                        if (mLinkController.mIsWaitResetUsbFlg == false
                                                && mLinkController.mSwitchSameDevice != null) {
                                            LogUtil.info(TAG, "waitForDisconnectResult connectCarlifeDevice!");
                                            newDevice.setUsbDevice(mLinkController.mSwitchSameDevice);
                                            if (deviceList != null && !deviceList.isEmpty()) {
                                                LogUtil.info(TAG, "waitForDisconnectResult "
                                                        + " connectedDeviceList:" + deviceList.size());
                                                DeviceMirrorDevice device = deviceList.remove(0);
                                                startConnect(device, newDevice, deviceList);
                                                mIsWaitDisconnect = false;
                                            } else {
                                                LogUtil.info(TAG, "waitForDisconnectResult"
                                                        + " connected empty");
                                                new Thread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        startConnectDevice(newDevice);
                                                    }
                                                }).start();
                                                mIsWaitDisconnect = false;
                                            }
                                        }
                                    } else {
                                        LogUtil.info(TAG, "waitForDisconnectResult connectDevice");
                                        if (deviceList != null && !deviceList.isEmpty()) {
                                            LogUtil.info(TAG, "waitForDisconnectResult "
                                                    + " connectedDeviceList:" + deviceList.size());
                                            DeviceMirrorDevice device = deviceList.remove(0);
                                            startConnect(device, newDevice, deviceList);
                                            mIsWaitDisconnect = false;
                                        } else {
                                            LogUtil.info(TAG, "waitForDisconnectResult"
                                                    + " connected empty");
                                            new Thread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    startConnectDevice(newDevice);
                                                }
                                            }).start();
                                            mIsWaitDisconnect = false;
                                        }
                                    }
                                }
                                CommonUtil.sleep(SLEEP_TIME_WAIT_DISCONNECT);
                            }
                        }
                    }
                }
            });
            thread.start();
        }

    }

    private class ConnectingState extends DeviceState {

        @Override
        public void startConnect(DeviceMirrorDevice oldDevice, DeviceMirrorDevice
                newDevice, List<DeviceMirrorDevice> deviceList) {
            //If the status of device is connecting , disconnect old device and connect new device
            LogUtil.info(TAG, "ConnectingState");
        }
    }

    private class ConnectedState extends DeviceState {
        @Override
        public void startConnect(DeviceMirrorDevice oldDevice, DeviceMirrorDevice
                newDevice, List<DeviceMirrorDevice> deviceList) {
            LogUtil.info(TAG, "ConnectedState");
            int newLinkType = DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_NULL.ordinal();
            int newMode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_NULL.toNumber();
            if (newDevice != null) {
                newLinkType = newDevice.getLinkType();
                newMode = newDevice.getCurrentMode();
            }
            int connectedLinkType = DeviceMirrorConst.DeviceMirrorType
                    .DEVICE_MIRROR_TYPE_NULL.ordinal();
            int connectedMode = DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_NULL.toNumber();
            if (oldDevice != null) {
                connectedLinkType = oldDevice.getLinkType();
                connectedMode = oldDevice.getCurrentMode();
            }
            int connType = TYPE_CONNECT_START_CONNECT;
            if (oldDevice != null) {
                if (isSameDevice(oldDevice, newDevice)) {
                    if (newMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_IPOD.toNumber()
                            && connectedMode == DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                        connType = TYPE_CONNECT_NEED_DISCONNECT;
                    } else if (newMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARPLAY.toNumber()
                            && connectedMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                        connType = TYPE_CONNECT_NEED_DISCONNECT;
                    } else if (newMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD
                            .toNumber() && connectedMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                        //When the same iPod connected,continue connect iPod,do nothing.
                        LogUtil.info(TAG, "When the same iPod connected,"
                                + "continue connect iPod,do nothing");
                        return;
                    } else if (newMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE
                            .toNumber() && connectedMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                        connType = TYPE_CONNECT_NEED_DISCONNECT;
                    } else if (newMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE
                            .toNumber() && connectedMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                        connType = TYPE_CONNECT_NEED_DISCONNECT;
                    } else if (newMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE
                            .toNumber() && connectedMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                        connType = TYPE_CONNECT_NEED_DISCONNECT;
                    } else {
                        connType = TYPE_CONNECT_SHOW_MIRROR_HMI;
                    }
                } else {
                    if (newMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                        if (connectedMode == DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()
                                || connectedMode == DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                            connType = TYPE_CONNECT_NEED_DISCONNECT;
                        } else {
                            connType = TYPE_CONNECT_START_CONNECT;
                        }
                    } else if (newMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                        /*if (connectedMode != DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                            connType = TYPE_CONNECT_NEED_DISCONNECT;
                        }*/
                        if (mLinkController != null) {
                            if (mLinkController.isNeedDisconnectWhenConnectNew(newDevice, oldDevice)
                                 || connectedMode != DeviceMirrorConst.DeviceMirrorMode
                                 .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                                connType = TYPE_CONNECT_NEED_DISCONNECT;
                            } else {
                                connType = TYPE_CONNECT_START_CONNECT;
                            }
                        } else {
                            LogUtil.info(TAG, "mLinkController is null error");
                            return;
                        }
                    } else if (newMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                        connType = TYPE_CONNECT_START_CONNECT;
                    } else if (newMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                        if (connectedMode != DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                            connType = TYPE_CONNECT_NEED_DISCONNECT;
                        }
                    }
                }
            }
            LogUtil.info(TAG, "startConnect newDevice:" + newDevice
                    + " connectedDevice:" + oldDevice);
            LogUtil.info(TAG, "newLinkType:" + newLinkType + " mode:" + newMode);
            LogUtil.info(TAG, "connectedLinkType:" + connectedLinkType
                    + " connectedMode:" + connectedMode);
            LogUtil.info(TAG, "connType :" + connType);

            if (deviceList != null && !deviceList.isEmpty()) {
                LogUtil.info(TAG, "connectedDeviceList :" + deviceList.size());
                if (connType == TYPE_CONNECT_START_CONNECT) {
                    DeviceMirrorDevice device = deviceList.remove(0);
                    startConnect(device, newDevice, deviceList);
                } else if (connType == TYPE_CONNECT_SHOW_MIRROR_HMI) {
                    showMirrorHmi();
                    DeviceMirrorDevice device = deviceList.remove(0);
                    startConnect(device, newDevice, deviceList);
                } else if (connType == TYPE_CONNECT_NEED_DISCONNECT) {
                    waitForDisconnecting(oldDevice, newDevice, deviceList, true);
                }
            } else {
                LogUtil.info(TAG, "connectedDeviceList is empty");
                if (connType == TYPE_CONNECT_START_CONNECT) {
                    startConnectDevice(newDevice);
                } else if (connType == TYPE_CONNECT_SHOW_MIRROR_HMI) {
                    showMirrorHmi();
                } else if (connType == TYPE_CONNECT_NEED_DISCONNECT) {
                    waitForDisconnecting(oldDevice, newDevice, null, true);
                }
            }
        }
    }

    private class DisconnectingState extends DeviceState {
        @Override
        public void startConnect(DeviceMirrorDevice oldDevice, DeviceMirrorDevice
                newDevice, List<DeviceMirrorDevice> deviceList) {
            LogUtil.info(TAG, "DisconnecttingState");
            waitForDisconnecting(oldDevice, newDevice, deviceList, false);
        }
    }


    private class OtherState extends DeviceState {
        @Override
        public void startConnect(DeviceMirrorDevice oldDevice, DeviceMirrorDevice
                newDevice, List<DeviceMirrorDevice> deviceList) {
            LogUtil.info(TAG, "OtherState ");
            if (deviceList != null && !deviceList.isEmpty()) {
                DeviceMirrorDevice device = deviceList.remove(0);
                LogUtil.info(TAG, "OtherState startConnect oldDevice:"
                     + device + " newDevice:" + newDevice);
                startConnect(device, newDevice, deviceList);
            } else {
                LogUtil.info(TAG, "OtherState startConnectDevice:" + newDevice);
                startConnectDevice(newDevice);
            }
        }
    }
}
