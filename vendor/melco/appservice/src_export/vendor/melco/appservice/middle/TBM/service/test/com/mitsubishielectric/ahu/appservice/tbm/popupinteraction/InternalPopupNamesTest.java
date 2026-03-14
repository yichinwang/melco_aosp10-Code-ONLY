/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class InternalPopupNamesTest {

    private InternalPopupNames mSosFailStsPopup = InternalPopupNames.SOS_FAIL_STS_POPUP;
    private InternalPopupNames mBubMaintenanceFailStspopup = InternalPopupNames.BUB_MAINTENANCE_FAIL_STS_POPUP;
    private InternalPopupNames mBubDownFailStsPopup = InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP;
    private InternalPopupNames mWifiFailStsPopup = InternalPopupNames.WIFI_FAIL_STS_POPUP;
    private InternalPopupNames mGpsFailStsPopup = InternalPopupNames.GPS_FAIL_STS_POPUP;
    private InternalPopupNames mSystemFailStsPopup = InternalPopupNames.SYSTEM_FAIL_STS_POPUP;
    private InternalPopupNames mCloseButton = InternalPopupNames.CLOSE_BUTTON;

    @Test
    public void getResManagerId() {
        assertEquals("tbm_sos_call_popup", mSosFailStsPopup.getResManagerId());
        assertEquals("tbm_bub_maintenance_fail_popup", mBubMaintenanceFailStspopup.getResManagerId());
        assertEquals("tbm_bub_down_fail_popup", mBubDownFailStsPopup.getResManagerId());
        assertEquals("tbm_wifi_fail_popup", mWifiFailStsPopup.getResManagerId());
        assertEquals("tbm_gps_fail_popup", mGpsFailStsPopup.getResManagerId());
        assertEquals("tbm_system_fail_popup", mSystemFailStsPopup.getResManagerId());
        assertEquals("tbm_closed_button", mCloseButton.getResManagerId());
    }
}
