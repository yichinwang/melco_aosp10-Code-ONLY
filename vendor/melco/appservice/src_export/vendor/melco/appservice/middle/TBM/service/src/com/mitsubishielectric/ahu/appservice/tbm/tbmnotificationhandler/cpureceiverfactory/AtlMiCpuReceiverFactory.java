/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.ATL_MI;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.AtlMiAudioRequestReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.IAudioRequestProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.AtlMiBubFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.AtlMiCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge.IConciergeProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx.IDataTxProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.AtlMiGpsFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.AtlMiIvaStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.IIvaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.AtlMiLteStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.ILteStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection.INetConnectionProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.AtlMiProvisioningReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.AtlMiSignalStrengthReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.AtlMiSosCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.AtlMiSosFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.AtlMiSystemFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.AtlMiWiFiDeviceListReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.IWiFiDeviceListProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.IWifiErrorProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.WifiErrorNotificationValidator;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.WifiErrorReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.AtlMiWiFiFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.WiFiSSIDNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.AltMiWiFiStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Collections;
import java.util.List;

/**
 * This is concrete factory which creates ICpuNotificationReceivers for AtlMi CAN architecture
 */
public final class AtlMiCpuReceiverFactory implements ICpuReceiverFactory {

    private static final int TBM_COMMAND_ID = 0x40;
    private static final int STATUS_TBM_SUBCMD = 0x81;
    private static final int WIFI_CONNECTED_DEV_LIST_CHANGE = 0x86;
    private static final int STATUS_TBM_SUBCMD_WIFI_SSID = 0x84;
    private static final int WIFI_ERROR_SUB_CMD = 0x92;

    private final ICpuCommandValidator mValidator = CommandValidatorBuilder.getValidator(ATL_MI);
    private final ICpuCommandValidator mWifiErrorValidator = new WifiErrorNotificationValidator();

    @Override
    public List<CmdReceiverPair> createCallStateReceiver(ICallStateProcessor processor) {
        return Collections.singletonList(new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiCallStateReceiver(processor, mValidator)));
    }

    @Override
    public CmdReceiverPair createSosCallStateReceiver(ISosCallStateProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiSosCallStateReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createNetConnectionReceiver(INetConnectionProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createWiFiStatusReceiver(IWiFiStatusProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AltMiWiFiStatusReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createWiFiSSIDReceiver(IWiFiSsidNotificationProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD_WIFI_SSID),
                new WiFiSSIDNotificationReceiver(processor, ATL_MI));
    }

    @Override
    public CmdReceiverPair createLteStatusReceiver(ILteStatusProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiLteStatusReceiver (processor, mValidator));
    }

    @Override
    public CmdReceiverPair createDataTxReceiver(IDataTxProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createProvisioningReceiver(IProvisioningProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiProvisioningReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createConciergeReceiver(IConciergeProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createWiFiFailReceiver(IWiFiFailProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiWiFiFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createBubFailReceiver(IBubFailProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiBubFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createGpsFailReceiver(IGpsFailProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiGpsFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createSosFailReceiver(ISosFailProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiSosFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createSystemFailReceiver(ISystemFailProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiSystemFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createSignalStrengthReceiver(ISignalStrengthProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiSignalStrengthReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createWiFiDeviceListChangeReceiver(IWiFiDeviceListProcessor processor) {
        return new CmdReceiverPair(getCommand(WIFI_CONNECTED_DEV_LIST_CHANGE),
                new AtlMiWiFiDeviceListReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createAudioRequestReceiver(IAudioRequestProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiAudioRequestReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createIVAStatusReceiver(IIvaStatusProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD),
                new AtlMiIvaStatusReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createWifiErrorReceiver(IWifiErrorProcessor processor) {
        return new CmdReceiverPair(getCommand(WIFI_ERROR_SUB_CMD),
                new WifiErrorReceiver(processor, mWifiErrorValidator));
    }

    private CpuCommand getCommand(int subCmd) {
        return new CpuCommand(TBM_COMMAND_ID, subCmd, null);
    }
}
