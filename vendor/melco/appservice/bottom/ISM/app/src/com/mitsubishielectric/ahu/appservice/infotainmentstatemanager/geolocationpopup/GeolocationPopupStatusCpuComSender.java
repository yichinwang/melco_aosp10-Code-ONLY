/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.GLPS_SEND_NEW_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class sends notification to V-CPU about geolocation popup status changed */
public final class GeolocationPopupStatusCpuComSender
        implements IGeolocationPopupStatusProcessorListener {

    private final ICpuCommandFactory mCpuCommandFactory;
    private final ICpuComSender mCpuCommandSender;

    public GeolocationPopupStatusCpuComSender(ICpuCommandFactory factory, ICpuComSender sender) {
        mCpuCommandFactory =
                Objects.requireNonNull(
                        factory, "GeolocationPopupStatusCpuComSender: CpuCommandFactory is null");
        mCpuCommandSender =
                Objects.requireNonNull(
                        sender, "GeolocationPopupStatusCpuComSender: CpuCommandSender is null");
    }

    /* sends notification to V-CPU about geolocation popup status change */
    @Override
    public void onGeolocationPopupStatusChanged(EGeolocationPopupStatus status) {
        MLog.i(ISM_FUNCTION_ID, GLPS_SEND_NEW_STATUS, status.toString());
        mCpuCommandSender.sendCommand(
                mCpuCommandFactory.createGeolocationPopupStatusCommand(status));
    }
}
