/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

/**
 * This class is responsible for store popup data
 */
final class PopupData {

    private boolean mBacklightOn;
    private boolean mBacklightOff;
    private ExtPopupReqInfo mExtPopupReqInfo;
    private int mLayoutId;

    PopupData(boolean backlightOn, boolean backlightOff,
            int layoutId, ExtPopupReqInfo extPopupReqInfo) {
        mBacklightOn = backlightOn;
        mBacklightOff = backlightOff;
        mLayoutId = layoutId;
        mExtPopupReqInfo = extPopupReqInfo;
    }

    boolean getBacklightOn() {
        return mBacklightOn;
    }

    void setBacklightOn(boolean backlightOn) {
        mBacklightOn = backlightOn;
    }

    boolean getBacklightOff() {
        return mBacklightOff;
    }

    void setBacklightOff(boolean backlightOff) {
        mBacklightOff = backlightOff;
    }

    ExtPopupReqInfo getExtPopupReqInfo() {
        return mExtPopupReqInfo;
    }

    void setExtPopupReqInfo(ExtPopupReqInfo reqInfo) {
        mExtPopupReqInfo = reqInfo;
    }

    int getLayoutId() {
        return mLayoutId;
    }
}
