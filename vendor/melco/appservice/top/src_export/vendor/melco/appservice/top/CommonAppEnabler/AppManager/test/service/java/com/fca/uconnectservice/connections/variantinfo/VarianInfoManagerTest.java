/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.variantinfo;

import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_OFF;
import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_ON;
import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_SNA;
import static com.fca.uconnectservice.connections.AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.reflect.Whitebox.setInternalState;

import android.content.Context;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IVariantInfo;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VarianInfoManager.class,
        MLog.class,
        IVariantInfo.class,
        AppManagerLoader.class,
        IFcaVariantInfoService.class,
        AppManagerService.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class VarianInfoManagerTest {

    private static final int OTHER_INT_VAL = 777;

    private static final int INT_VAL = 42;

    private VarianInfoManager mManager;
    private IVariantInfo mIVariantInfoMock;
    private Context mContextMock;

    @Before
    public void createInstance() throws Exception {
        mManager = VarianInfoManager.getInstance();
        // reset fields manually as VarianInfoManager is a singleton
        setInternalState(mManager, "mIsTbmPresenceCached", false, VarianInfoManager.class);
        setInternalState(mManager, "mTbmPresent", PROPERTY_NOT_SUPPORTED_VALUE,
                VarianInfoManager.class);
        mManager.setVariantInfo(null);

        mIVariantInfoMock = mock(IVariantInfo.class);
        mockStatic(MLog.class);
        mockStatic(AppManagerService.class);
        mContextMock = mock(Context.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
    }

    @Test
    public void REF_30805_UT_001_getTBMPresent_not_chached()
            throws SecurityException, PropertyNotSupported {
        setupTbmPresentInViManager();

        assertEquals(INT_VAL, mManager.getTBMPresent());
    }

    @Test
    public void REF_30805_UT_002_getTBMPresent_chached()
            throws SecurityException, PropertyNotSupported {
        setupTbmPresentInViManager();
        mManager.getTBMPresent();

        assertEquals(INT_VAL, mManager.getTBMPresent());
    }

    @Test
    public void REF_30805_UT_003_getTBMPresent_propertyNotSupported()
            throws SecurityException, PropertyNotSupported {
        when(mIVariantInfoMock.getTBMPresent()).thenThrow(PropertyNotSupported.class);
        mManager.setVariantInfo(mIVariantInfoMock);

        assertEquals(PROPERTY_NOT_SUPPORTED_VALUE, mManager.getTBMPresent());

        // verify that isTbmPresenceCached has been set to true
        mIVariantInfoMock = mock(IVariantInfo.class);
        when(mIVariantInfoMock.getTBMPresent()).thenReturn(INT_VAL);
        mManager.setVariantInfo(mIVariantInfoMock);

        assertEquals(PROPERTY_NOT_SUPPORTED_VALUE, mManager.getTBMPresent());

        verify(mIVariantInfoMock, never()).getTBMPresent();
    }

    @Test
    public void REF_30805_UT_004_getTBMPresent_nulled_variant_info() {
        mManager.setVariantInfo(null);

        assertEquals(PROPERTY_NOT_SUPPORTED_VALUE, mManager.getTBMPresent());
    }

    @Test
    public void REF_30805_UT_005_getTBMPresentAvoidingCache()
            throws SecurityException, PropertyNotSupported {
        setupTbmPresentInViManager();

        assertEquals(INT_VAL, mManager.getTBMPresentAvoidingCache());
    }

    @Test
    public void REF_30805_UT_006_getTBMPresentAvoidingCache_propertyNotSupported()
            throws SecurityException, PropertyNotSupported {
        when(mIVariantInfoMock.getTBMPresent()).thenThrow(PropertyNotSupported.class);
        mManager.setVariantInfo(mIVariantInfoMock);

        assertEquals(PROPERTY_NOT_SUPPORTED_VALUE,
                mManager.getTBMPresentAvoidingCache());
    }

    @Test
    public void REF_30805_UT_007_getTBMPresentAvoidingCache_nulled_variant_info() {
        mManager.setVariantInfo(null);

        assertEquals(PROPERTY_NOT_SUPPORTED_VALUE, mManager.getTBMPresentAvoidingCache());
    }

    @Test
    public void REF_30805_UT_008_setCachedTBMPresent()
            throws SecurityException, PropertyNotSupported {
        setupTbmPresentInViManager();

        mManager.setCachedTBMPresent(OTHER_INT_VAL);

        assertEquals(OTHER_INT_VAL, mManager.getTBMPresent());
        verify(mIVariantInfoMock, never()).getTBMPresent();
    }

    @Test
    public void REF_30805_UT_009_isConnected_false() {
        assertFalse(mManager.isConnected());
    }

    @Test
    public void REF_30805_UT_010_isConnected_true() {
        int[] testData = new int[] {
            Integer.MIN_VALUE,
            Integer.MAX_VALUE,
            INT_VAL,
            OTHER_INT_VAL,
            VALUE_STATE_OFF,
            VALUE_STATE_ON,
            VALUE_STATE_SNA
        };

        for (int val : testData) {
            mManager.setCachedTBMPresent(val);
            assertTrue(mManager.isConnected());
        }
    }

    private void setupTbmPresentInViManager() throws PropertyNotSupported {
        when(mIVariantInfoMock.getTBMPresent()).thenReturn(INT_VAL);
        mManager.setVariantInfo(mIVariantInfoMock);
    }

}
