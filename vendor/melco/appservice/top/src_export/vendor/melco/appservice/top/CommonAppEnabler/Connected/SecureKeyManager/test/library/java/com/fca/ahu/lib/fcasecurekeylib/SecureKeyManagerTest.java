/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcasecurekeylib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import android.os.RemoteException;

import com.fca.ahu.lib.fcasecurekeylib.SecureKeyManager;
import com.fca.uconnect.managers.ISecureKeyManager;
import com.mitsubishielectric.ahu.appservice.fcasecurekeyserviceinterface.IFcaSecureKeyService;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class SecureKeyManagerTest {

    private final String SOME_KEY = "key";
    private final String EMPTY_STRING = "";

    @Mock IFcaSecureKeyService mIFcaSecureKeyServiceMock;

    @Test
    public void REF_8404_UT_001_constructorTest() {
        assertNotNull(new SecureKeyManager(mIFcaSecureKeyServiceMock));
    }

    @Test
    public void REF_8404_UT_002_getManagerVersion() {
        assertEquals(new SecureKeyManager(mIFcaSecureKeyServiceMock).getManagerVersion(),
                ISecureKeyManager.version);
    }

    @Test
    public void REF_8404_UT_003_getUPDCKeyAlias() throws Exception {
        SecureKeyManager manager = new SecureKeyManager(mIFcaSecureKeyServiceMock);

        when(mIFcaSecureKeyServiceMock.getUPDCKeyAlias()).thenReturn(SOME_KEY);

        assertEquals(manager.getUPDCKeyAlias(), SOME_KEY);
    }

    @Test
    public void REF_8404_UT_004_getUPDCKeyAlias_remoteException() throws Exception {
        SecureKeyManager manager = new SecureKeyManager(mIFcaSecureKeyServiceMock);

        doThrow(RemoteException.class).when(mIFcaSecureKeyServiceMock).getUPDCKeyAlias();

        assertEquals(manager.getUPDCKeyAlias(), EMPTY_STRING);
    }
}
