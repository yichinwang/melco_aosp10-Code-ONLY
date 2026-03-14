/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.IAudioRequestProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge.IConciergeProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx.IDataTxProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.ILteStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection.INetConnectionProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.IWiFiDeviceListChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessorListener;

/**
 * This interface provides all internal subscriptions for V-CPU updates
 */
public interface IInternalVcpuSubscription {
    /**
     * subscribe for call state updates
     * @param listener
     */
    void subscribeCallState(ICallStateProcessorListener listener);

    /**
     * subscribe for sos call updates
     * @param listener
     */
    void subscribeSosCallState(ISosCallStateProcessorListener listener);

    /**
     * subscribe for net connection updates
     * @param listener
     */
    void subscribeNetConnection(INetConnectionProcessorListener listener);

    /**
     * subscribe for WiFi status updates
     * @param listener
     */
    void subscribeWifiStatus(IWiFiStatusProcessorListener listener);

    /**
     * subscribe for lte status updates
     * @param listener
     */
    void subscribeLteStatus(ILteStatusProcessorListener listener);

    /**
     * subscribe for data tx updates
     * @param listener
     */
    void subscribeDataTx(IDataTxProcessorListener listener);

    /**
     * subscribe for provisioning updates
     * @param listener
     */
    void subscribeProvisioning(IProvisioningProcessorListener listener);

    /**
     * subscribe for concierge updates
     * @param listener
     */
    void subscribeConcierge(IConciergeProcessorListener listener);

    /**
     * subscribe for WiFi fail updates
     * @param listener
     */
    void subscribeWiFiFail(IWiFiFailProcessorListener listener);

    /**
     * subscribe for Bub fail updates
     * @param listener
     */
    void subscribeBubFail(IBubFailProcessorListener listener);

    /**
     * subscribe for gps fail updates
     * @param listener
     */
    void subscribeGpsFail(IGpsFailProcessorListener listener);

    /**
     * subscribe for sos fail updates
     * @param listener
     */
    void subscribeSosFail(ISosFailProcessorListener listener);

    /**
     * subscribe for system fail updates
     * @param listener
     */
    void subscribeSystemFail(ISystemFailProcessorListener listener);

    /**
     * subscribe for signal strength updates
     * @param listener
     */
    void subscribeSignalStrength(ISignalStrengthProcessorListener listener);

    /**
     * subscribe for wifi devices list change
     * @param listener
     */
    void subscribeWiFiDeviceListChange(IWiFiDeviceListChangeListener listener);

    /**
     * subscribe for WiFi SSID updates
     * @param listener
     */
    void subscribeWifiSsid(IWiFiSsidChangeListener listener);

    /**
     * subscribe for audio requests
     * @param listener
     */
    void subscribeAudioRequest(IAudioRequestProcessorListener listener);
}
