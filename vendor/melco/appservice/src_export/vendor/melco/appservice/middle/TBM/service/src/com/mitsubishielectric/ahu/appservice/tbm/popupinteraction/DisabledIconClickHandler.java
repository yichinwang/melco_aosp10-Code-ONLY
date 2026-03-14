/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.FEATURE_NOT_AVAILABLE_ASSIST_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.FEATURE_NOT_AVAILABLE_EMERGENCY_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.ICON_DISABLED_BROADCAST_ACTION;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.ICON_DISABLED_EXTRA_KEY;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class DisabledIconClickHandler extends BroadcastReceiver {

    private static final int DEFAULT_DISABLING_STATUS = -1;
    private final ITbmPopupManager mPopupManager;

    public DisabledIconClickHandler(ITbmPopupManager tbmPopupManager) {
        mPopupManager = tbmPopupManager;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (ICON_DISABLED_BROADCAST_ACTION.equals(action)) {
            int extraData = intent.getIntExtra(ICON_DISABLED_EXTRA_KEY, DEFAULT_DISABLING_STATUS);
            if (extraData != DEFAULT_DISABLING_STATUS) {
                TbmPopupConstants.IconState state = TbmPopupConstants.IconState.fromInt(extraData);
                switch (state) {
                    case DISABLED_BY_ECALL:
                        mPopupManager.show(FEATURE_NOT_AVAILABLE_EMERGENCY_CALL);
                        break;
                    case DISABLED_BY_ACALL:
                        mPopupManager.show(FEATURE_NOT_AVAILABLE_ASSIST_CALL);
                        break;
                    default:
                        break;
                }
            }
        }
    }
}
