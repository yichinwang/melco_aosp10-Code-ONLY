/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.ATL_HI;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.AtlHiAudioRequestReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.IAudioRequestProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.AtlHiBubFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.AtlHiCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge.IConciergeProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx.IDataTxProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.AtlHiGpsFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.AtlHiIvaStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.IIvaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.AtlHiLteStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.ILteStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection.INetConnectionProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.AtlHiProvisioningReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.AtlHiSignalStrengthReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.AtlHiSosCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.AtlHiSosFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.AtlHiSystemFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.AtlHiWiFiDeviceListReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.IWiFiDeviceListProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.IWifiErrorProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.WifiErrorNotificationValidator;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.WifiErrorReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.AtlHiWiFiFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.WiFiSSIDNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.AltHiWiFiStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Collections;
import java.util.List;

/**
 * This is concrete factory which creates ICpuNotificationReceivers for AtlHi CAN architecture
 */
public final class AtlHiCpuReceiverFactory implements ICpuReceiverFactory {

    private static final int TBM_COMMAND_ID = 0x40;
    private static final int SC_FD2_SUB_SCMD = 0x82;
    private static final int FD2_SUB_CMD = 0x83;
    private static final int FD1_SUB_CMD = 0x89;
    private static final int STATUS_TBM_SUBCMD_WIFI_SSID = 0x91;
    private static final int WIFI_ERROR_SUB_CMD = 0x92;
    private static final int WIFI_CONNECTED_DEV_LIST_CHANGE = 0x93;

    private final ICpuCommandValidator mValidator = CommandValidatorBuilder.getValidator(ATL_HI);
    private final ICpuCommandValidator mWifiErrorValidator = new WifiErrorNotificationValidator();

    @Override
    public List<CmdReceiverPair> createCallStateReceiver(ICallStateProcessor processor) {
        return Collections.singletonList(new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AtlHiCallStateReceiver(processor, mValidator)));
    }

    @Override
    public CmdReceiverPair createSosCallStateReceiver(ISosCallStateProcessor processor) {
        return new CmdReceiverPair(getCommand(FD1_SUB_CMD),
                new AtlHiSosCallStateReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createNetConnectionReceiver(INetConnectionProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createWiFiStatusReceiver(IWiFiStatusProcessor processor) {
        return new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AltHiWiFiStatusReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createWiFiSSIDReceiver(IWiFiSsidNotificationProcessor processor) {
        return new CmdReceiverPair(getCommand(STATUS_TBM_SUBCMD_WIFI_SSID),
                new WiFiSSIDNotificationReceiver(processor, ATL_HI));
    }

    @Override
    public CmdReceiverPair createLteStatusReceiver(ILteStatusProcessor processor) {
        return new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AtlHiLteStatusReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createDataTxReceiver(IDataTxProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createProvisioningReceiver(IProvisioningProcessor processor) {
        return new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AtlHiProvisioningReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createConciergeReceiver(IConciergeProcessor processor) {
        return null;
    }

    @Override
    public CmdReceiverPair createWiFiFailReceiver(IWiFiFailProcessor processor) {
        return new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AtlHiWiFiFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createBubFailReceiver(IBubFailProcessor processor) {
        return new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AtlHiBubFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createGpsFailReceiver(IGpsFailProcessor processor) {
        return new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AtlHiGpsFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createSosFailReceiver(ISosFailProcessor processor) {
        return new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AtlHiSosFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createSystemFailReceiver(ISystemFailProcessor processor) {
        return new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AtlHiSystemFailReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createSignalStrengthReceiver(ISignalStrengthProcessor processor) {
        return new CmdReceiverPair(getCommand(SC_FD2_SUB_SCMD),
                new AtlHiSignalStrengthReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createWiFiDeviceListChangeReceiver(IWiFiDeviceListProcessor processor) {
        return new CmdReceiverPair(getCommand(WIFI_CONNECTED_DEV_LIST_CHANGE),
                new AtlHiWiFiDeviceListReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createAudioRequestReceiver(IAudioRequestProcessor processor) {
        return new CmdReceiverPair(getCommand(FD2_SUB_CMD),
                                   new AtlHiAudioRequestReceiver(processor, mValidator));
    }

    @Override
    public CmdReceiverPair createIVAStatusReceiver(IIvaStatusProcessor processor) {
        return new CmdReceiverPair(getCommand(FD1_SUB_CMD),
                                   new AtlHiIvaStatusReceiver(processor, mValidator));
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
