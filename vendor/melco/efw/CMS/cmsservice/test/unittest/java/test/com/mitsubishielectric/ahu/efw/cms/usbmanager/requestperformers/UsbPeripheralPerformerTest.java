/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_OTG_MODE_PERIPHERAL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.cms.ICmsContext;

import org.junit.Before;
import org.junit.Test;

public class UsbPeripheralPerformerTest {

    private static final int PORT_NUM = 1;

    private ICmsContext mCmsContext;
    private UsbPeripheralPerformer mPerformer;

    @Before
    public void setUp() {
        mCmsContext = mock(ICmsContext.class);
        mPerformer = new UsbPeripheralPerformer(mCmsContext);
    }

    @Test
    public void testPerform() {
        Result result = mPerformer.perform(PORT_NUM);

        verify(mCmsContext).setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(PORT_NUM));
        verify(mCmsContext).setSystemProperty(SYS_OTG_MODE, SYS_OTG_MODE_PERIPHERAL);
        assertEquals(SUCCEED, result.getStatus());
    }
}
