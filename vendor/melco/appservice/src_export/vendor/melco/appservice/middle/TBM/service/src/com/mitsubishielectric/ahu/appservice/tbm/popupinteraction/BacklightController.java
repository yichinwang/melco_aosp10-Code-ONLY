/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;


import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IIsmErrorCallNotification;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.BC_TURNOFF;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.BC_TURNON;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class implements internal realization of ON/OFF back light
 */
public final class BacklightController implements IBacklightController {

    private final IIsmErrorCallNotification mIsmCallNotification;
    private boolean mBacklightRequested;

    public BacklightController(IIsmErrorCallNotification ismCallErrorNotification) {
        mIsmCallNotification = Objects.requireNonNull(ismCallErrorNotification,
                "TBM.BacklightController: IIsmErrorCallNotification should be not null");
    }

    @Override
    public void turnOn() {
        MLog.i(TBM_FUNCTION_ID, BC_TURNON);
        mIsmCallNotification.eCallErrorStatusChanged(EECallErrorStatus.ON);
        mBacklightRequested = true;
    }

    @Override
    public void turnOff() {
        MLog.i(TBM_FUNCTION_ID, BC_TURNOFF);
        mIsmCallNotification.eCallErrorStatusChanged(EECallErrorStatus.OFF);
        mBacklightRequested = false;
    }

    @Override
    public boolean isBacklightRequested() {
        return mBacklightRequested;
    }
}
