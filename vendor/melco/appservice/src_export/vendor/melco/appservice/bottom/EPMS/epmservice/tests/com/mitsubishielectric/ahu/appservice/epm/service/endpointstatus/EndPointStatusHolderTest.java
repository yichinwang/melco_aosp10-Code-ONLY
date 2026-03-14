/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.EEndPointStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class EndPointStatusHolderTest {
    private EndPointStatusHolder mEndPointStatusHolder;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mEndPointStatusHolder = new EndPointStatusHolder();
    }

    @Test
    public void getDefaultEndPointStatus() {
        assertEquals(EEndPointStatus.UNCONFIRMED, mEndPointStatusHolder.getEndPointStatus());
    }

    @Test
    public void setEndPointStatus() {
        mEndPointStatusHolder.setEndPointStatus(EStartupResult.UNCONFIRMED);
        assertEquals(EEndPointStatus.UNCONFIRMED, mEndPointStatusHolder.getEndPointStatus());

        mEndPointStatusHolder.setEndPointStatus(EStartupResult.NO_ERROR_NORMAL_OPERATION);
        assertEquals(EEndPointStatus.NO_ERROR, mEndPointStatusHolder.getEndPointStatus());

        mEndPointStatusHolder.setEndPointStatus(EStartupResult.NO_ERROR_UNDER_UPDATE);
        assertEquals(EEndPointStatus.NO_ERROR, mEndPointStatusHolder.getEndPointStatus());

        mEndPointStatusHolder.setEndPointStatus(
                EStartupResult.FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED);
        assertEquals(
                EEndPointStatus.FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED,
                mEndPointStatusHolder.getEndPointStatus());

        mEndPointStatusHolder.setEndPointStatus(EStartupResult.BOOTLOADER_IS_CORRUPTED);
        assertEquals(
                EEndPointStatus.BOOTLOADER_IS_CORRUPTED, mEndPointStatusHolder.getEndPointStatus());
    }
}
