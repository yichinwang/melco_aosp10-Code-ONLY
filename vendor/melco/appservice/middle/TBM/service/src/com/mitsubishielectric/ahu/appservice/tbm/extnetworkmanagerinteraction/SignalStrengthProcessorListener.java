/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_ON_SIGNAL_STRENGTH;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

public final class SignalStrengthProcessorListener implements ISignalStrengthProcessorListener,
        ITbmCellularStatusProvider {

    private final ITbmEntityController mEntityController;
    private boolean mTbmCellAvailable;

    public SignalStrengthProcessorListener(ITbmEntityController controller) {
        Objects.requireNonNull(controller, "TBM.SignalStrengthProcessorListener: " +
                               "ITbmEntityController shouldn't be null");
        mEntityController = controller;
        mTbmCellAvailable = false;
    }

    @Override
    public void onSignalStrengthChanged(ESignalStrength signalStrength) {
        MLog.i(TBM_FUNCTION_ID, TBM_EXNTM_ON_SIGNAL_STRENGTH, signalStrength.getValue());
        switch (signalStrength) {
            case SIGNAL_STRENGTH_LEVEL_1:
            case SIGNAL_STRENGTH_LEVEL_2:
            case SIGNAL_STRENGTH_LEVEL_3:
            case SIGNAL_STRENGTH_LEVEL_4:
            case SIGNAL_STRENGTH_LEVEL_5:
                mTbmCellAvailable = true;
                break;
            case SIGNAL_STRENGTH_LEVEL_0:
            case SIGNAL_STRENGTH_LEVEL_SNA:
            default:
                mTbmCellAvailable = false;
        }
        mEntityController.setEntityAvailable(mTbmCellAvailable);
    }

    @Override
    public boolean isTbmCellularAvailable() {
        return mTbmCellAvailable;
    }
}
