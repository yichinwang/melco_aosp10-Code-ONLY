/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.service.CmsComponent;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import java.util.List;

/** Interface of ConnectionManager's BluetoothManager component. */
public interface IBtManager extends CmsComponent {

    /** Returns Bluetooth MAC address of local adapter. */
    @Nullable
    String getAddress();

    /** Returns Bluetooth name of local adapter. */
    @Nullable
    String getName();

    /** Setups permissions for Bluetooth and enables Bluetooth adapter. */
    boolean switchBtMode(@NonNull WirelessModeInfo info);

    /** Returns permissions and state of Bluetooth adapter. */
    @NonNull
    WirelessModeInfo getWirelessMode();

    /**
     * Turns off Bluetooth
     *
     * @param stateResolver - callback for checking bt module state. This callback will be called
     *     once. Result of callback can be one of the {@link Constants.WirelessSwitcherEvent}
     *     constants.
     */
    void turnOffWireless(@Nullable IConnectionManagementServiceCallback stateResolver);

    /**
     * Turns on Bluetooth
     *
     * @param stateResolver - callback for checking wireless modules state. This callback will be
     *     called once. Result of callback can be one of the {@link Constants.WirelessSwitcherEvent}
     *     constants.
     */
    void turnOnWireless(@Nullable IConnectionManagementServiceCallback stateResolver);

    /**
     * Suspends Bluetooth after saving configuration
     *
     * @param suspendNum - wireless stop number
     * @param callback - callback for checking bt module state. This callback will be called once.
     *     Result of callback can be one of the {@link Constants.WirelessSwitcherEvent} constants.
     */
    void suspendWireless(int suspendNum, @Nullable IConnectionManagementServiceCallback callback);

    /**
     * Restores Bluetooth after saving configuration
     *
     * @param suspendNum - wireless stop number
     * @param callback - callback for checking bt module state. This callback will be called once.
     *     Result of callback can be one of the {@link Constants.WirelessSwitcherEvent} constants.
     */
    void restoreWireless(int suspendNum, @Nullable IConnectionManagementServiceCallback callback);

    @NonNull
    BluetoothProfileListenerAdapter getBtProfileAdapter();

    /**
     * Remove bond (pairing) with the remote device.
     *
     * @param deviceId id of {@link DeviceInformation} associated with remote device
     * @return true on success, false on error
     */
    boolean removeBond(int deviceId);

    /**
     * Updates wireless according to property list
     *
     * @param btPropList - bt properties list in format [SYS_PROP_OPTION, ADAPTER_STATE_OPTION]*
     * @param cb - callback for checking bt modules state. Result of callback can be one of the
     *     {@link Constants.WirelessSwitcherEvent} constants.
     */
    void updateBtState(
            @NonNull List<String> btPropList, @Nullable IConnectionManagementServiceCallback cb);
}
