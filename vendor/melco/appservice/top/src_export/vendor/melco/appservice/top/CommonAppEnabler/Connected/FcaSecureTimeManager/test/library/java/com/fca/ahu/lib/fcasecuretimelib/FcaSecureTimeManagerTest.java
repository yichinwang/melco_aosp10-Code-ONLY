/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcasecuretimelib;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import android.os.RemoteException;

import com.fca.uconnect.managers.IFcaSecureTimeManager;
import com.mitsubishielectric.ahu.appservice.fcasecuretimeserviceinterface.IFcaSecureTimeService;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class FcaSecureTimeManagerTest {

    @Mock private IFcaSecureTimeService mIFcaSecureTimeService;

    @Test
    public void REF_8413_UT_001_getManagerVersion() {
        FcaSecureTimeManager service = new FcaSecureTimeManager(mIFcaSecureTimeService);
        assertEquals(service.getManagerVersion(), IFcaSecureTimeManager.version);
    }

    @Test
    public void REF_8413_UT_002_getTimeMilli() throws Exception {
        FcaSecureTimeManager service = new FcaSecureTimeManager(mIFcaSecureTimeService);

        final long providedTime = 5;
        when(mIFcaSecureTimeService.getTimeMilli()).thenReturn(providedTime);

        assertEquals(service.getTimeMilli(), providedTime);
    }

    @Test
    public void REF_8413_UT_003_getTimeMilli_throwRemoteException() throws Exception {
        FcaSecureTimeManager service = new FcaSecureTimeManager(mIFcaSecureTimeService);

        final long invalidTime = 0;
        doThrow(RemoteException.class).when(mIFcaSecureTimeService).getTimeMilli();

        assertEquals(service.getTimeMilli(), invalidTime);
    }
}
