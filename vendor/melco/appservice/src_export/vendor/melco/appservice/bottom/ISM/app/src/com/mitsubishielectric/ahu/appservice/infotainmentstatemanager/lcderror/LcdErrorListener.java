/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LEL_ON_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LEL_ON_STATUS_CHANGED_ERROR;

import com.mitsubishielectric.ahu.appservice.lcdstatus.daemon.V1_0.ELcdStatus;
import com.mitsubishielectric.ahu.appservice.lcdstatus.daemon.V1_0.ILcdStatusListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class is responsible for handling notifications from the LcdStatusDaemon */
public final class LcdErrorListener extends ILcdStatusListener.Stub {
    private final ILcdErrorProcessor mLcdErrorProcessor;

    public LcdErrorListener(ILcdErrorProcessor lcdErrorProcessor) {
        mLcdErrorProcessor =
                Objects.requireNonNull(
                        lcdErrorProcessor,
                        "LcdErrorListener: " + "ILcdErrorProcessor instance is null pointer.");
    }

    @Override
    public void onLcdStatusChanged(byte b) {
        if (b != ELcdStatus.ERROR) {
            MLog.i(ISM_FUNCTION_ID, LEL_ON_STATUS_CHANGED, ELcdStatus.toString(b));
        } else {
            MLog.i(ISM_FUNCTION_ID, LEL_ON_STATUS_CHANGED_ERROR);
            mLcdErrorProcessor.onLcdError();
        }
    }
}
