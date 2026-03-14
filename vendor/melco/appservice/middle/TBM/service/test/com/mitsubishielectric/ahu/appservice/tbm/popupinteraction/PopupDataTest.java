/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

import org.junit.Test;

import static org.junit.Assert.*;

public class PopupDataTest {

    private final boolean mDefaultBackLightOn = true;
    private final boolean mDefaultBackLightOff = true;
    private final ExtPopupReqInfo mDefaultExtPopupReqInfo = new ExtPopupReqInfo();

    private PopupData mPopupData = new PopupData(mDefaultBackLightOn, mDefaultBackLightOff,
            TbmPopupConstants.INVALID_LAYOUT_ID, mDefaultExtPopupReqInfo);

    @Test
    public void getBacklightOn() {
        assertEquals(mDefaultBackLightOn, mPopupData.getBacklightOn());
    }

    @Test
    public void setBacklightOn() {
        final boolean backLightOn = false;
        mPopupData.setBacklightOn(backLightOn);
        assertEquals(backLightOn, mPopupData.getBacklightOn());

        mPopupData.setBacklightOn(true);
        assertTrue(mPopupData.getBacklightOn());
    }

    @Test
    public void getBacklightOff() {
        assertEquals(mDefaultBackLightOff, mPopupData.getBacklightOff());
    }

    @Test
    public void setBacklightOff() {
        final boolean backLightOff = false;
        mPopupData.setBacklightOff(backLightOff);
        assertEquals(backLightOff, mPopupData.getBacklightOff());

        mPopupData.setBacklightOff(true);
        assertTrue(mPopupData.getBacklightOff());
    }

    @Test
    public void getExtPopupReqInfo() {
        assertEquals(mDefaultExtPopupReqInfo, mPopupData.getExtPopupReqInfo());
    }

    @Test
    public void setExtPopupReqInfo() {
        final ExtPopupReqInfo newExtPopupReqInfo = new ExtPopupReqInfo();
        mPopupData.setExtPopupReqInfo(newExtPopupReqInfo);

        assertEquals(newExtPopupReqInfo, mPopupData.getExtPopupReqInfo());
    }
}
