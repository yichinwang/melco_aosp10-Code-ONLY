/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsdClientImplEnum.GET_AP_CHANNEL_LIST2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsdClientImplEnum.GET_AP_CURRENT_CHANNEL2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsdClientImplEnum.GET_AP_RSSI;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsdClientImplEnum.REQUEST_AOAP_CARLIFE_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsdClientImplEnum.REQUEST_AOAP_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsdClientImplEnum.REQUEST_CARPLAY_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CMSD_CLIENT_IMPL;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiConnectedDevice;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Provides API for interaction with cmsd native daemon. */
public class CmsdClientImpl implements ICmsdClient {
    private static final String RSSI_PATTERN = "^.[a-fA-F0-9:]{17}. .*[-+0-9].";
    /**
     * Example: before parsing(String): [10:7b:44:bb:ba:11] [-83] after parsing(List):
     * 10:7b:44:bb:ba:11, -83
     */
    private static final int RSSI_PARAMETERS_SIZE = 2;

    private static final int TIMEOUT_MS = 500;
    private static final LogdogCMS mLog = new LogdogCMSImpl(CMSD_CLIENT_IMPL);
    private final ICmsSocket mReceiveThread;

    public CmsdClientImpl(@NonNull ICmsSocket socketThread) {
        mReceiveThread = socketThread;
        mReceiveThread.launch();
        registerInvalidMsgListener();
    }

    /** {@link ICmsdClient#getApChannelList(String)} */
    @Override
    @NonNull
    public int[] getApChannelList(@NonNull String interfaceName) {
        mLog.m(GET_AP_CHANNEL_LIST2, interfaceName);
        ApChannelListCmdListener listener = new ApChannelListCmdListener();
        byte[] data = interfaceName.getBytes(Charset.defaultCharset());
        mReceiveThread.requestPerformCmd(CmsMsgType.GET_AP_CHANNEL_LIST_MSG, data, listener);
        int[] result = listener.getResult(TIMEOUT_MS);
        mLog.i(GET_AP_CHANNEL_LIST2, result);
        return result;
    }

    /** {@link ICmsdClient#getApCurrentChannel(String)} */
    @Override
    public int getApCurrentChannel(@NonNull String interfaceName) {
        mLog.m(GET_AP_CURRENT_CHANNEL2, interfaceName);
        ApCurrentChannelCmdListener listener = new ApCurrentChannelCmdListener();
        byte[] data = interfaceName.getBytes(Charset.defaultCharset());
        mReceiveThread.requestPerformCmd(CmsMsgType.GET_AP_CURRENT_CHANNEL_MSG, data, listener);
        int result = listener.getResult(TIMEOUT_MS);
        mLog.i(GET_AP_CURRENT_CHANNEL2, result);
        return result;
    }

    /** {@link ICmsdClient#getApRssi(String)} */
    @Override
    @NonNull
    public List<WifiConnectedDevice> getApRssi(@NonNull String interfaceName) {
        List<WifiConnectedDevice> result = new ArrayList<>();

        mLog.m(GET_AP_RSSI, interfaceName);
        ApGetRssiCmdListener listener = new ApGetRssiCmdListener();
        byte[] data = interfaceName.getBytes(Charset.defaultCharset());
        mReceiveThread.requestPerformCmd(CmsMsgType.GET_AP_RSSI_MSG, data, listener);
        byte[] commandGetRssiOutput = listener.getResult(TIMEOUT_MS);

        mLog.i(GET_AP_RSSI, "commandGetRssiOutput: " + new String(commandGetRssiOutput));
        String[] lines = new String(commandGetRssiOutput).split("\n");

        for (String line : lines) {
            if (line.matches(RSSI_PATTERN)) {
                List<String> rssiRecord =
                        Arrays.asList(
                                line.replaceAll("\\[", "").replaceAll("\\]", "").trim().split(" "));

                if (rssiRecord.size() == RSSI_PARAMETERS_SIZE) {
                    result.add(
                            new WifiConnectedDevice(
                                    rssiRecord.get(0),
                                    CmsUtils.getIntegerFromString(rssiRecord.get(1), 0)));
                } else {
                    mLog.w(GET_AP_RSSI, "wrong number of arguments while parsing");
                }
            }
        }

        return result;
    }

    /** {@link ICmsdClient#getMhDescriptor(String)} */
    @Override
    @NonNull
    public byte[] getMhDescriptor(@NonNull String deviceName) {
        MediaHubDescriptorCmdListener listener = new MediaHubDescriptorCmdListener();
        byte[] data = deviceName.getBytes(Charset.defaultCharset());
        mReceiveThread.requestPerformCmd(CmsMsgType.READ_MH_DESCRIPTOR, data, listener);
        return listener.getResult(TIMEOUT_MS);
    }

    /** {@link ICmsdClient#registerListener(ICmsdListener)} */
    @Override
    public void registerListener(@NonNull ICmsdListener listener) {
        UEventListener uEventListener = new UEventListener(listener);
        mReceiveThread.subscribe(CmsMsgType.UEVENT_MSG, uEventListener);
    }

    /** {@link ICmsdClient#unregisterListener(ICmsdListener)} */
    @Override
    public void unregisterListener(@NonNull ICmsdListener listener) {
        mReceiveThread.unsubscribe(listener);
    }

    @Override
    public boolean requestAoapMode(@NonNull String deviceDescriptor) {
        mLog.m(REQUEST_AOAP_MODE, deviceDescriptor);
        AoapModeListener listener = new AoapModeListener();
        byte[] data = deviceDescriptor.getBytes(Charset.defaultCharset());
        mLog.i(REQUEST_AOAP_MODE, data);
        mReceiveThread.requestPerformCmd(CmsMsgType.REQUEST_USB_AOAP_MODE, data, listener);
        return listener.getResult(TIMEOUT_MS);
    }

    @Override
    public boolean requestCarplayMode(@NonNull String deviceDescriptor) {
        mLog.m(REQUEST_CARPLAY_MODE, deviceDescriptor);
        CarplayModeListener listener = new CarplayModeListener();
        byte[] data = deviceDescriptor.getBytes(Charset.defaultCharset());
        mLog.i(REQUEST_CARPLAY_MODE, data);
        mReceiveThread.requestPerformCmd(CmsMsgType.REQUEST_USB_CARPLAY_MODE, data, listener);
        return listener.getResult(TIMEOUT_MS);
    }

    @Override
    public boolean requestAoapCarlifeMode(@NonNull String deviceDescriptor) {
        mLog.m(REQUEST_AOAP_CARLIFE_MODE, deviceDescriptor);
        AoapCarlifeModeListener listener = new AoapCarlifeModeListener();
        byte[] data = deviceDescriptor.getBytes(Charset.defaultCharset());
        mReceiveThread.requestPerformCmd(CmsMsgType.REQUEST_USB_AOAP_CARLIFE_MODE, data, listener);
        return listener.getResult(TIMEOUT_MS);
    }

    @Override
    public boolean requestPeripheralCarlifeMode(@NonNull String deviceDescriptor) {
        CarplayModeListener listener = new CarplayModeListener();
        byte[] data = deviceDescriptor.getBytes(Charset.defaultCharset());
        mReceiveThread.requestPerformCmd(
                CmsMsgType.REQUEST_USB_PERIPHERAL_CARLIFE_MODE, data, listener);
        return listener.getResult(TIMEOUT_MS);
    }

    private void registerInvalidMsgListener() {
        mReceiveThread.subscribe(CmsMsgType.INVALID_MSG, new InvalidCommandListener());
    }
}
