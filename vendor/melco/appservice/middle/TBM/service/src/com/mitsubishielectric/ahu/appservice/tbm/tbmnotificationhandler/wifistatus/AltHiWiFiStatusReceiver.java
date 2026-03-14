/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHWF_STS_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus.*;

/**
 * This class is intended to convert V-CPU command parameter "Wi-Fi status" into TBM
 * Service's internal format. This class is for Atlantis High CAN architecture.
 */
public final class AltHiWiFiStatusReceiver implements ICpuNotificationReceiver {
    private final int WIFI_OFF = 0;
    private final int WIFI_ON = 1;
    private final int WIFI_SNA = 3;
    private final static int WIFI_STATUS_POSITION = 32;
    private final ICpuCommandValidator mValidator;
    private final IWiFiStatusProcessor mIWiFiStatusProcessor;

    public AltHiWiFiStatusReceiver(IWiFiStatusProcessor wiFiStatusProcessor, ICpuCommandValidator
            validator) {
        mIWiFiStatusProcessor = Objects.requireNonNull(wiFiStatusProcessor, "TBM." +
                this.getClass().getSimpleName() + " " + IWiFiStatusProcessor.class.getSimpleName()
                + " argument is null");
        mValidator = Objects.requireNonNull(validator, "TBM." +
                this.getClass().getSimpleName() + " " + ICpuCommandValidator.class.getSimpleName()
                + " argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            final int wiFiStatus = (command.data[WIFI_STATUS_POSITION] & 0xFF);
            mIWiFiStatusProcessor.onWiFiStatus(fromInt(wiFiStatus));
        } else {
            MLog.w(TBM_FUNCTION_ID, AHWF_STS_INVALID_COMMAND);
        }
    }

    private EWifiStatus fromInt(int value) {
        switch (value) {
            case WIFI_OFF:
                return WIFI_STS_OFF;
            case WIFI_ON:
                return WIFI_STS_ON;
            case WIFI_SNA:
            default:
                return WIFI_STS_SNA;
        }
    }
}
