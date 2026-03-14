/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static com.mitsubishielectric.ahu.efw.ecucertservice.Common.ECU_ALIAS;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ECUMaterialCreatorUnitTest {

    @Mock IECUConnector ecuConnector;

    @Mock IAndroidKeyStore androidKeyStoreWrapper;

    @Test
    public void generateECUMaterial() {
        when(androidKeyStoreWrapper.isKeyEntry(ECU_ALIAS)).thenReturn(true);

        ECUMaterialCreator ECUMaterialCreator =
                new ECUMaterialCreator(ecuConnector, androidKeyStoreWrapper);

        assertEquals(true, ECUMaterialCreator.generateECUMaterial(25));
    }

    @Test
    public void generateECUMaterialIsKeyEntryError() {
        when(androidKeyStoreWrapper.isKeyEntry(ECU_ALIAS)).thenReturn(false);
        when(ecuConnector.restoreKey(25, ECU_ALIAS)).thenReturn(true);

        ECUMaterialCreator ECUMaterialCreator =
                new ECUMaterialCreator(ecuConnector, androidKeyStoreWrapper);

        assertEquals(true, ECUMaterialCreator.generateECUMaterial(25));
    }

    @Test
    public void generateECUMaterialRestoreKeyError() {
        when(androidKeyStoreWrapper.isKeyEntry(ECU_ALIAS)).thenReturn(false);
        when(ecuConnector.restoreKey(25, ECU_ALIAS)).thenReturn(false);
        when(androidKeyStoreWrapper.generateRSAKeyPair(ECU_ALIAS)).thenReturn(true);
        when(ecuConnector.storeKey(25, ECU_ALIAS)).thenReturn(true);

        ECUMaterialCreator ECUMaterialCreator =
                new ECUMaterialCreator(ecuConnector, androidKeyStoreWrapper);

        assertEquals(true, ECUMaterialCreator.generateECUMaterial(25));
    }

    @Test
    public void generateECUMaterialGenerateRsaKeyError() {
        when(androidKeyStoreWrapper.isKeyEntry(ECU_ALIAS)).thenReturn(false);
        when(ecuConnector.restoreKey(25, ECU_ALIAS)).thenReturn(false);
        when(androidKeyStoreWrapper.generateRSAKeyPair(ECU_ALIAS)).thenReturn(false);

        ECUMaterialCreator ECUMaterialCreator =
                new ECUMaterialCreator(ecuConnector, androidKeyStoreWrapper);

        assertEquals(false, ECUMaterialCreator.generateECUMaterial(25));
    }

    @Test
    public void generateECUMaterialStoreKeyError() {
        when(androidKeyStoreWrapper.isKeyEntry(ECU_ALIAS)).thenReturn(false);
        when(ecuConnector.restoreKey(25, ECU_ALIAS)).thenReturn(false);
        when(androidKeyStoreWrapper.generateRSAKeyPair(ECU_ALIAS)).thenReturn(true);
        when(ecuConnector.storeKey(25, ECU_ALIAS)).thenReturn(false);

        ECUMaterialCreator ECUMaterialCreator =
                new ECUMaterialCreator(ecuConnector, androidKeyStoreWrapper);

        assertEquals(false, ECUMaterialCreator.generateECUMaterial(25));
    }

    @Test
    public void generateECUMaterialWrongManagerId() {
        ECUMaterialCreator ECUMaterialCreator =
                new ECUMaterialCreator(ecuConnector, androidKeyStoreWrapper);

        assertEquals(false, ECUMaterialCreator.generateECUMaterial(-1));
    }
}
