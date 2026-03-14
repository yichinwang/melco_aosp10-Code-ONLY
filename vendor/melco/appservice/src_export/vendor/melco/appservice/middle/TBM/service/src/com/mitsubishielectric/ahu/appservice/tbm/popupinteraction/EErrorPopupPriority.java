/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;

enum EErrorPopupPriority {

    LOW_PRIORITY(3),
    ERROR_POPUP_DEFAULT_PRIORITY(7),
    ERROR_POPUP_HIGH_PRIORITY(9);

    private final int mPriority;

    EErrorPopupPriority(int priority) {
        mPriority = priority;
    }

    public int getPriority() {
        return mPriority;
    }

    static int fromPopupName(InternalPopupNames popupName) {
        int popupPriority = PopupConstants.SHOW_PRIORITY_MIN;
        switch (popupName) {
            case GPS_FAIL_STS_POPUP:
            case WIFI_FAIL_STS_POPUP:
            case BUB_DOWN_FAIL_STS_POPUP:
                popupPriority = LOW_PRIORITY.mPriority;
                break;
            case SYSTEM_FAIL_STS_POPUP:
            case SOS_FAIL_STS_POPUP:
            case BUB_MAINTENANCE_FAIL_STS_POPUP:
                popupPriority = ERROR_POPUP_DEFAULT_PRIORITY.mPriority;
                break;
            default:
                break;
        }
        return popupPriority;
    }
}
