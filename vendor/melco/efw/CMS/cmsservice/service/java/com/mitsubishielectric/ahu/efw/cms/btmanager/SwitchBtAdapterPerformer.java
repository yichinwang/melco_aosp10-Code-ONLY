/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState.convertAospConstantToBtAdapterState;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.EnableActionEnum.DO_SWITCH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.SWITCH_BT_ADAPTER_PERFORMER;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.ISwitchPerformer;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;

public class SwitchBtAdapterPerformer implements ISwitchPerformer {

    private static final LogdogCMS mLog = new LogdogCMSImpl(SWITCH_BT_ADAPTER_PERFORMER);
    private final BtAdapterWrapper mBtAdapterWrapper;

    public SwitchBtAdapterPerformer(@NonNull BtAdapterWrapper btAdapterWrapper) {
        mBtAdapterWrapper = btAdapterWrapper;
    }

    /**
     * Performs switching BT adapter state.
     *
     * @param action performs switch on if action is true and switch off otherwise.
     */
    @Override
    public boolean doSwitch(boolean action) {
        boolean result;
        mLog.i(DO_SWITCH, "action: " + action);
        if (action) {
            result = mBtAdapterWrapper.enable();
        } else {
            result = mBtAdapterWrapper.disable();
        }
        mLog.i(DO_SWITCH, result);
        return result;
    }

    @Override
    public AdapterState getState() {
        return convertAospConstantToBtAdapterState(mBtAdapterWrapper.getBtAdapterState());
    }
}
