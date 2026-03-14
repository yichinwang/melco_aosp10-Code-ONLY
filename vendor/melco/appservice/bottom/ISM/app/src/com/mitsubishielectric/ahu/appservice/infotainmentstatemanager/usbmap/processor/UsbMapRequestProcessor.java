/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.UMRP_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.UMRP_NOTIFY_NEW_STATUS;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IUsbMapStatusRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** This class process notifications about usb map status changes and notify internal listeners */
public final class UsbMapRequestProcessor
        implements IUsbMapStatusRequestProcessor, IVehiclePowerServiceStateListener {

    private final List<IUsbMapRequestStatusProcessorListener> mListeners;
    private EUsbMapUpdate mCurrentStatus = EUsbMapUpdate.NOT_AVAILABLE;

    public UsbMapRequestProcessor(List<IUsbMapRequestStatusProcessorListener> listeners) {
        mListeners =
                new ArrayList<>(
                        Objects.requireNonNull(
                                listeners,
                                "ISM.UsbMapRequestProcessor: List listeners should be not null"));
    }

    @Override
    public synchronized void onUsbMapStatusRequestNotification(EUsbMapUpdate status) {
        if (mCurrentStatus != status) {
            MLog.i(ISM_FUNCTION_ID, UMRP_NOTIFY_NEW_STATUS, status.toString());
            mCurrentStatus = status;

            for (IUsbMapRequestStatusProcessorListener listener : mListeners) {
                listener.onUsbMapRequestStatusChanged(status);
            }
        }
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    /** This method allows to set up transition parameter USB MAP Update status as NOT_AVAILABLE */
    @Override
    public synchronized void onAppStop() {
        final EUsbMapUpdate usbMapUpdate = EUsbMapUpdate.NOT_AVAILABLE;
        MLog.i(ISM_FUNCTION_ID, UMRP_APP_STOP, usbMapUpdate.toString());
        onUsbMapStatusRequestNotification(usbMapUpdate);
    }

    @Override
    public void onAppResume() {}
}
