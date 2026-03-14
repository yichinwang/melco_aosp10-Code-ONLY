/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.FEATURE_NOT_AVAILABLE_ASSIST_CALL;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;

import org.junit.Assert;
import org.junit.Test;

public class EErrorPopupPriorityTest {

    @Test
    public void testGetPriorityForInvalidPopup() {
        Assert.assertEquals(PopupConstants.SHOW_PRIORITY_MIN,
                EErrorPopupPriority.fromPopupName(FEATURE_NOT_AVAILABLE_ASSIST_CALL));
    }

    @Test
    public void testGetPriorityForCorrectPopup() {
        Assert.assertEquals(EErrorPopupPriority.LOW_PRIORITY.getPriority(),
                EErrorPopupPriority.fromPopupName(BUB_DOWN_FAIL_STS_POPUP));
    }
}
