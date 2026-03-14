/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.IAudioRequestProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge.IConciergeProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx.IDataTxProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.IIvaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.ILteStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection.INetConnectionProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.IWiFiDeviceListProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.IWifiErrorProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessor;

import java.util.List;

/**
 * This is interface of abstract factory which purpose is to create V-Cpu notification receivers
 */
public interface ICpuReceiverFactory {
    /**
     * creates call state receiver
     * @param processor
     */
    List<CmdReceiverPair> createCallStateReceiver (ICallStateProcessor processor);

    /**
     * creates sos call type receiver
     * @param processor
     */
    CmdReceiverPair createSosCallStateReceiver(ISosCallStateProcessor processor);

    /**
     * creates net connection receiver
     * @param processor
     */
    CmdReceiverPair createNetConnectionReceiver (INetConnectionProcessor processor);

    /**
     * creates wifi status receiver
     * @param processor
     */
    CmdReceiverPair createWiFiStatusReceiver (IWiFiStatusProcessor processor);

    /**
     * creates wifi ssid receiver
     * @param processor
     */
    CmdReceiverPair createWiFiSSIDReceiver (IWiFiSsidNotificationProcessor processor);

    /**
     * creates LTE status receiver
     * @param processor
     */
    CmdReceiverPair createLteStatusReceiver (ILteStatusProcessor processor);

    /**
     * creates data tx receiver
     * @param processor
     */
    CmdReceiverPair createDataTxReceiver (IDataTxProcessor processor);

    /**
     * creates provisioning receiver
     * @param processor
     */
    CmdReceiverPair createProvisioningReceiver (IProvisioningProcessor processor);

    /**
     * creates concierge receiver
     * @param processor
     */
    CmdReceiverPair createConciergeReceiver (IConciergeProcessor processor);

    /**
     * creates wifi fail receiver
     * @param processor
     */
    CmdReceiverPair createWiFiFailReceiver (IWiFiFailProcessor processor);

    /**
     * creates bub fail receiver
     * @param processor
     */
    CmdReceiverPair createBubFailReceiver (IBubFailProcessor processor);

    /**
     * creates gps fail receiver
     * @param processor
     */
    CmdReceiverPair createGpsFailReceiver (IGpsFailProcessor processor);

    /**
     * creates sos fail receiver
     * @param processor
     */
    CmdReceiverPair createSosFailReceiver (ISosFailProcessor processor);

    /**
     * creates system fail receiver
     * @param processor
     */
    CmdReceiverPair createSystemFailReceiver (ISystemFailProcessor processor);

    /**
     * creates signal strength receiver
     * @param processor
     */
    CmdReceiverPair createSignalStrengthReceiver (ISignalStrengthProcessor processor);

    /**
     * create wifi devices list change receiver
     * @param processor
     */
    CmdReceiverPair createWiFiDeviceListChangeReceiver (IWiFiDeviceListProcessor processor);

    /**
     * creates audio request receiver
     * @param processor
     */
    CmdReceiverPair createAudioRequestReceiver(IAudioRequestProcessor processor);

    /**
     * creates IVA status updates receiver
     * @param processor
     */
    CmdReceiverPair createIVAStatusReceiver(IIvaStatusProcessor processor);

    /**
     * Creates WiFi error notification message receiver.
     * @param processor - WiFi error processor
     */
    CmdReceiverPair createWifiErrorReceiver(IWifiErrorProcessor processor);
}
