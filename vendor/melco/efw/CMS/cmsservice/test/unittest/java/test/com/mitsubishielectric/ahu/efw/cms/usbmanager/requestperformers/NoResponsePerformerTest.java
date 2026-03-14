/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

public class NoResponsePerformerTest extends BaseLogCompareTest {

    public void testPerformerResponse() {
        IRequestPerformer performer = new NoResponsePerformer();
        Result result = performer.perform(0);
        assertEquals(UsbModeResponse.DEPRECATED, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }

}
