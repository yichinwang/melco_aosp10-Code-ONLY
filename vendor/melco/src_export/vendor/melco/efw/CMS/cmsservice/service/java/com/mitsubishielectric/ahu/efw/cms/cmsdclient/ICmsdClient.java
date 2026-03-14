/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiConnectedDevice;
import java.util.List;

/** Main interface of CmsdClient library. Contains friendly API to interact with cmsd. */
public interface ICmsdClient {

    /**
     * Retrieves information about supported Wi-Fi AP channels of interface.
     *
     * @return list of supported Wi-Fi AP channels
     */
    @NonNull
    int[] getApChannelList(@NonNull String interfaceName);

    /**
     * Retrieves current Wi-Fi AP channel of interface.
     *
     * @return current Wi-Fi AP channel
     */
    int getApCurrentChannel(@NonNull String interfaceName);

    /**
     * Retrieves MAC and RSSI information for current devices connected to a Wi-Fi AP interface.
     *
     * @return list of connected devices
     */
    @NonNull
    List<WifiConnectedDevice> getApRssi(@NonNull String interfaceName);

    /**
     * Retrieves media hub descriptor with libhostusb.
     *
     * @return array where the first byte is error code and following bytes are media hub descriptor
     */
    @NonNull
    byte[] getMhDescriptor(@NonNull String deviceName);

    /** Performs switch to AOAP mode. */
    boolean requestAoapMode(@NonNull String deviceDescriptor);

    /** Performs switch to Carplay mode. */
    boolean requestCarplayMode(@NonNull String deviceDescriptor);

    /** Performs switch to Aoap Carlife mode. */
    boolean requestAoapCarlifeMode(@NonNull String deviceDescriptor);

    /** Performs switch to peripheral Carlife mode. */
    boolean requestPeripheralCarlifeMode(@NonNull String deviceDescriptor);

    /**
     * Adds listener for notification from cmsd.
     *
     * @param listener - listener to register
     */
    void registerListener(@NonNull ICmsdListener listener);

    /**
     * Removes listener for notification from cmsd.
     *
     * @param listener - listener to remove
     */
    void unregisterListener(@NonNull ICmsdListener listener);
}
