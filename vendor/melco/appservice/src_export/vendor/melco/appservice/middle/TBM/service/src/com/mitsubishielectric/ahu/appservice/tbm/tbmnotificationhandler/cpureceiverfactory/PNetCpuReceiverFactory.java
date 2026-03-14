/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.IAudioRequestProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.PNetAudioRequestReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.PNetBubFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.PNetCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge.IConciergeProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx.IDataTxProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.PNetGpsFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.IIvaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.PNetIvaStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.ILteStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.PNetLteStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection.INetConnectionProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.PNetProvisioningReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.PNetSignalStrengthReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.PNetSosFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.PNetSystemFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.AtlMiWiFiDeviceListReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.IWiFiDeviceListProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.IWifiErrorProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.WifiErrorReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.PNetWiFiFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.WiFiSSIDNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.PNetWiFiStatusReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Arrays;
import java.util.List;

public final class PNetCpuReceiverFactory implements ICpuReceiverFactory {

    private static final int TBM_COMMAND_ID = 0x40;
    private static final int GLOB_CON_MSG_ID = 0x94;
    private static final int GLOB_CON2_MSG_ID = 0x95;
    private static final int STATUS_TBM_SUBCMD_WIFI_SSID = 0x84;
    private static final int WIFI_CONNECTED_DEV_LIST_CHANGE = 0x86;
    private static final int WIFI_ERROR_SUB_CMD = 0x92;

    private final ICpuCommandValidator mValidator = CommandValidatorBuilder.getValidator(PNET);

    @Override
    public List<CmdReceiverPair> createCallStateReceiver(ICallStateProcessor processor) {
        PNetCallStateReceiver callStateReceiver = new PNetCallStateReceiver(processor, mValidator);
        return Arrays.asList(
                new CmdReceiverPair(getCommand(GLOB_CON_MSG_ID), callStateReceiver),
                new CmdReceiverPair(getCommand(GLOB_CON2_MSG_ID), callStateReceiver));
    }

    @Override
    public CmdReceiverPair createSosCallStateReceiver(ISosCallStateProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createNetConnectionReceiver(INetConnectionProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createWiFiStatusReceiver(IWiFiStatusProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON2_MSG_ID),
                new PNetWiFiStatusReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createWiFiSSIDReceiver(IWiFiSsidNotificationProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD_WIFI_SSID),
                new WiFiSSIDNotificationReceiver(processor, PNET));
    }

    @Override
    public CmdReceiverPair createLteStatusReceiver(ILteStatusProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON_MSG_ID),
                new PNetLteStatusReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createDataTxReceiver(IDataTxProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createProvisioningReceiver(IProvisioningProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON_MSG_ID),
                new PNetProvisioningReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createConciergeReceiver(IConciergeProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createWiFiFailReceiver(IWiFiFailProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON_MSG_ID),
                new PNetWiFiFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createBubFailReceiver(IBubFailProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON_MSG_ID),
                new PNetBubFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createGpsFailReceiver(IGpsFailProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON_MSG_ID),
                new PNetGpsFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createSosFailReceiver(ISosFailProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON_MSG_ID),
                new PNetSosFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createSystemFailReceiver(ISystemFailProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON_MSG_ID),
                new PNetSystemFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createSignalStrengthReceiver(ISignalStrengthProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON_MSG_ID),
                new PNetSignalStrengthReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createWiFiDeviceListChangeReceiver(IWiFiDeviceListProcessor processor) {
        return new CmdReceiverPair(getCommand(WIFI_CONNECTED_DEV_LIST_CHANGE),
                new AtlMiWiFiDeviceListReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createAudioRequestReceiver(IAudioRequestProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON2_MSG_ID),
                new PNetAudioRequestReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createIVAStatusReceiver(IIvaStatusProcessor processor) {
        return new CmdReceiverPair(getCommand(GLOB_CON2_MSG_ID),
                new PNetIvaStatusReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createWifiErrorReceiver(IWifiErrorProcessor processor) {
        return new CmdReceiverPair(getCommand(WIFI_ERROR_SUB_CMD),
                new WifiErrorReceiver(processor, mValidator));
    }

    private CpuCommand getCommand(int subCmd) {
        return new CpuCommand(TBM_COMMAND_ID, subCmd, null);
    }
}
