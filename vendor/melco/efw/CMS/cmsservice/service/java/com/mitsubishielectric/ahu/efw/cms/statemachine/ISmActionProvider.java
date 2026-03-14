/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.NonNull;

/** Provides action for edit and manage device information list. */
public interface ISmActionProvider {

    /**
     * Generate fail notification for device by id.
     *
     * <p>ACT_FAIL in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or notification can't be sent.
     */
    boolean generateFail(int deviceId);

    /**
     * Send notification about device by id.
     *
     * <p>ACT_NOTIFY DATA in StateTransitionTable.
     *
     * @param deviceId
     * @param data
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or notification can't be sent.
     */
    boolean notify(int deviceId, int data);

    /**
     * Set device state in state transition table.
     *
     * <p>ACT_GOTO STATE in StateTransitionTable.
     *
     * @param deviceId
     * @param state
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or state can't be set.
     */
    boolean setState(int deviceId, int state);

    /**
     * Set capability state for device by id.
     *
     * <p>ACT_ACTIVE_CAP VALUE in State Transition Table. ACT_DISACTIVE_CAP VALUE in State
     * Transition Table.
     *
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or capability is already reset.
     */
    boolean setCapabilityState(int deviceId, @NonNull String capability, int state);

    /**
     * Start Carplay for device by id.
     *
     * <p>ACT_START_CARPLAY in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Carplay is failed.
     */
    boolean startCarplay(int deviceId);

    /**
     * Start Carplay for device by id (connect or last mode projection).
     *
     * <p>ACT_START_CARPLAY_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Carplay is failed.
     */
    boolean startCarplayAuto(int deviceId);

    /**
     * Stop Carplay for device by id.
     *
     * <p>ACT_STOP_CARPLAY in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or stop Carplay is failed.
     */
    boolean stopCarplay(int deviceId);

    /**
     * Start Carplay over Wi-Fi for device by id.
     *
     * <p>ACT_WIFI_CARPLAY in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Carplay over Wi-Fi is failed.
     */
    boolean startWifiCarplay(int deviceId);

    /**
     * Start Carplay over Wi-Fi for device by id (connect or last mode projection).
     *
     * <p>ACT_WIFI_CARPLAY_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Carplay over Wi-Fi is failed.
     */
    boolean startWifiCarplayAuto(int deviceId);

    /**
     * Stop carplay over Wi-Fi for device by id.
     *
     * <p>ACT_STOP_WIFI_CARPLAY in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or stop Carplay over Wi-Fi is failed.
     */
    boolean stopWifiCarplay(int deviceId);

    /**
     * Start Carlife for device by id.
     *
     * <p>ACT_START_CARLIFE in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Carlife is failed.
     */
    boolean startCarlife(int deviceId);

    /**
     * Start Carlife for device by id (connect or last mode projection)
     *
     * <p>ACT_START_CARLIFE_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Carlife is failed.
     */
    boolean startCarlifeAuto(int deviceId);

    /**
     * Stop Carlife for device by id.
     *
     * <p>ACT_STOP_CARLIFE in StateTransitionTable.
     *
     * @param deviceIdcallback
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or stop Carlife is failed.
     */
    boolean stopCarlife(int deviceIdcallback);

    /**
     * Start Carlife over Wi-Fi for device by id.
     *
     * <p>ACT_START_WIFI_CARLIFE in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Carlife over Wi-Fi is failed.
     */
    boolean startWifiCarlife(int deviceId);

    /**
     * Start Carlife over Wi-Fi for device by id (connect or last mode projection)
     *
     * <p>ACT_START_WIFI_CARLIFE_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Carlife over Wi-Fi is failed.
     */
    boolean startWifiCarlifeAuto(int deviceId);

    /**
     * Stop Carlife ove Wi-Fi for device by id.
     *
     * <p>ACT_STOP_WIFI_CARLIFE in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or stop Carlife is failed.
     */
    boolean stopWifiCarlife(int deviceId);

    /**
     * Start Android Auto for device by id.
     *
     * <p>ACT_START_ANDROID_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Android Auto is failed.
     */
    boolean startAndroidAuto(int deviceId);

    /**
     * Start Android Auto for device by id (connect or last mode projection)
     *
     * <p>ACT_START_ANDROID_AUTO_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Android Auto is failed.
     */
    boolean startAndroidAutoAuto(int deviceId);

    /**
     * Stop Android Auto for device by id.
     *
     * <p>ACT_STOP_ANDROID_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or stop Android Auto is failed.
     */
    boolean stopAndroidAuto(int deviceId);

    /**
     * Start Android Auto over Wi-Fi for device by id.
     *
     * <p>ACT_START_WIFI_ANDROID_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Android Auto over Wi-Fi is failed.
     */
    boolean startWifiAndroidAuto(int deviceId);

    /**
     * Start Android Auto over Wi-Fi for device by id (connect or last mode projection)
     *
     * <p>ACT_START_WIFI_ANDROID_AUTO_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start Android Auto over Wi-Fi is failed.
     */
    boolean startWifiAndroidAutoAuto(int deviceId);

    /**
     * @param deviceId
     * @return
     */
    boolean startWifiAndroidAutoMd(int deviceId);
    /**
     * Stop Android Auto over Wi-Fi for device by id.
     *
     * <p>ACT_STOP_WIFI_ANDROID_AUTO in StateTransitionTable.
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or stop Android Auto over Wi-Fi is failed.
     */
    boolean stopWifiAndroidAuto(int deviceId);

    /**
     * No operation for device by id.
     *
     * <p>ACT_NOP in StateTransitionTable.
     *
     * @param deviceId
     * @return always <code>true</code>.
     */
    boolean nop(int deviceMng);

    /**
     * Disconnect bluetooth profile for device by id.
     *
     * <p>ACT_DISCONNECT_HFP in StateTransitionTable.
     *
     * @param deviceId
     * @param profile is a {@link BluetoothProfile} type.
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or device is not connected via profile.
     */
    boolean disconnectHfp(int deviceId);

    /**
     * Disconnect bluetooth profile for device by id.
     *
     * <p>ACT_DISCONNECT_A2DP in StateTransitionTable.
     *
     * @param deviceId
     * @param profile is a {@link BluetoothProfile} type.
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or device is not connected via profile.
     */
    boolean disconnectA2dp(int deviceId);

    /**
     * Stop wifi access point.
     *
     * <p>ACT_STOP_PROJECTION_AP
     */
    boolean stopProjectionAp();

    /**
     * Stop wifi access point.
     *
     * <p>ACT_DISABLE_WIFI_CLIENT_MODE
     */
    boolean disableWifiClientMode();

    /**
     * Start projection IPod for device by id.
     *
     * <p>ACT_START_IPOD
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or start projection IPod is failed.
     */
    boolean startIpod(int deviceId);

    /**
     * Stop projection IPod for device by id.
     *
     * <p>ACT_STOP_IPOD
     *
     * @param deviceId
     * @return <code>true</code> if operation is successfully done or <code>false</code> if device
     *     with id doesn't exist or stop projection IPod is failed.
     */
    boolean stopIpod(int deviceId);

    /**
     * Check is hotspot turned on with 5HGz.
     *
     * <p>ACT_IF AP_IS_5GHZ
     *
     * @return <code>true</code> if hotspot is started with 5GHz.
     */
    boolean is5HGzAp();

    /**
     * Check is device has MTP capability.
     *
     * <p>ACT_IF HAS_CAP_MTP
     *
     * @return <code>true</code> if device has the capability
     */
    boolean hasCapMtp(int deviceId);

    /**
     * Check is device has IPOD capability.
     *
     * <p>ACT_IF HAS_CAP_IPOD
     *
     * @return <code>true</code> if device has the capability
     */
    boolean hasCapIpod(int deviceId);

    /**
     * Disable HFP detection for device by id.
     *
     * <p>ACT_DISABLE_HFP_DETECTION
     *
     * @return <code>true</code> if operation is successfully done or <code>false</code> if HFP
     *     detection cannot be disabled.
     */
    boolean disableHtpDetection(int deviceId);

    /**
     * Enable HFP detection for device by id.
     *
     * <p>ACT_ENABLE_HFP_DETECTION
     *
     * @return <code>true</code> if operation is successfully done or <code>false</code> if HFP
     *     detection cannot be enabled.
     */
    boolean enableHtpDetection(int deviceId);

    /**
     * Disable A2DP detection for device by id.
     *
     * <p>ACT_DISABLE_A2DP_DETECTION
     *
     * @return <code>true</code> if operation is successfully done or <code>false</code> if A2DP
     *     detection cannot be disabled.
     */
    boolean disableA2dpDetection(int deviceId);

    /**
     * Enable A2DP detection for device by id.
     *
     * <p>ACT_ENABLE_A2DP_DETECTION
     *
     * @return <code>true</code> if operation is successfully done or <code>false</code> if A2DP
     *     detection cannot be enabled.
     */
    boolean enableA2dpDetection(int deviceId);

    /**
     * Start MTP for device by id.
     *
     * <p>ACT_START_MTP
     *
     * @return <code>true</code> if operation is successfully done or <code>false</code> if A2DP
     *     detection cannot be disabled.
     */
    boolean startMtp(int deviceId);

    /**
     * Stop MTP for device by id.
     *
     * <p>ACT_STOP_MTP
     *
     * @return <code>true</code> if operation is successfully done or <code>false</code> if A2DP
     *     detection cannot be enabled.
     */
    boolean stopMtp(int deviceId);

    /**
     * Reject A2DP connection
     *
     * @param state is incoming reject state value
     *     <p>ACT_REJECT_A2DP
     * @return <code>true</code> if operation is successfully done or <code>false</code> if A2DP
     *     rejection cannot be done.
     */
    boolean rejectA2dp(int state);

    /**
     * Wait for USB device reconnection after role switch
     *
     * @param deviceId is device ID which we wait
     *     <p>ACT_WAIT_USB_CONNECT
     * @return <code>true</code> if device is successfully attached or <code>false</code> if device
     *     wasn't reconnected before timeout elapsed
     */
    boolean waitForUsbAction(int deviceId);

    /**
     * Check is device CONNECTED with A2DP BT profile.
     *
     * <p>ACT_IF IS_A2DP_CONN
     *
     * @return <code>true</code> if device is connected
     */
    boolean isA2dpConnected(int deviceId);

    /**
     * Check is device connected with HFP BT profile.
     *
     * <p>ACT_IF IS_HFP
     *
     * @return <code>true</code> if device is connected
     */
    boolean isHfpConnected(int deviceId);

    /**
     * Set device to reject A2DP connections
     *
     * <p>ACT_REJECT_A2DP_FROM
     *
     * @param deviceId is projection device ID
     */
    boolean setProjectionA2dpRejectAddress(int deviceId);

    /**
     * Checks connection state via USB and in case if device is not connected generates
     * EV_DISCONNECT_USB and unset USB connection state of device.
     *
     * <p>ACT_CHECK_USB_STATE
     */
    boolean checkUsbState(int deviceId);

    boolean checkCapCarplayActive(int deviceId);
}
