/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PNET_WIFI_STATE_VALIDATION_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class PNetWiFiStatusReceiver implements ICpuNotificationReceiver {

    private static final byte WIFI_OFF = 0;
    private static final byte WIFI_ON = 1;
    private static final byte WIFI_SNA = 3;
    private static final int WIFI_STATE_DATA_INDEX = 3;

    private final IWiFiStatusProcessor mWiFiStatusProcessor;
    private final ICpuCommandValidator mValidator;

    public PNetWiFiStatusReceiver(IWiFiStatusProcessor listener,
            ICpuCommandValidator validator) {
        mWiFiStatusProcessor = listener;
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            byte wifiStateValue = command.data[WIFI_STATE_DATA_INDEX];
            EWifiStatus wifiStatus = null;
            switch (wifiStateValue) {
                case WIFI_OFF:
                    wifiStatus = EWifiStatus.WIFI_STS_OFF;
                    break;
                case WIFI_ON:
                    wifiStatus = EWifiStatus.WIFI_STS_ON;
                    break;
                case WIFI_SNA:
                    wifiStatus = EWifiStatus.WIFI_STS_SNA;
                    break;
                default:
                    break;
            }
            if (wifiStatus != null) {
                mWiFiStatusProcessor.onWiFiStatus(wifiStatus);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, PNET_WIFI_STATE_VALIDATION_ERROR);
        }
    }
}
