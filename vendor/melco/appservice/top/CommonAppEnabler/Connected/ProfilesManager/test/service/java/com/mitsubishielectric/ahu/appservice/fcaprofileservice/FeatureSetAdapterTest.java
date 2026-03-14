/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FeatureSetAdapterTest {

    @Mock private IFeatureSetService mIFeatureSetServiceMock;

    private FeatureSetAdapter mFeatureSetAdapterInstance;

    @Before
    public void setup() {
        mockStatic(MLog.class);

        mFeatureSetAdapterInstance = FeatureSetAdapter.getInstance();
    }

    @After
    public void resetSetup() throws Exception {
        mFeatureSetAdapterInstance.terminateConnection();
    }

    @Test
    public void REF_29591_UT_001_FeatureSetAdapter_getInstance() {
        assertNotNull(FeatureSetAdapter.getInstance());
    }

    @Test
    public void REF_29591_UT_002_FeatureSetAdapter_initializeConnection() {
        assertTrue(mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock));
        // coverage when the adapter already init
        assertTrue(mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock));
        assertTrue(mFeatureSetAdapterInstance.initializeConnection(null));
    }

    @Test
    public void REF_29591_UT_003_FeatureSetAdapter_terminateConnection() {
        assertTrue(mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock));
        assertTrue(mFeatureSetAdapterInstance.terminateConnection());
        // coverage when the adapter already terminate
        assertTrue(mFeatureSetAdapterInstance.terminateConnection());
    }

    @Test
    public void REF_29591_UT_004_FeatureSetAdapter_getAutoOnDriverComfortStatus_secondOption()
            throws Exception {
        mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock);
        when(mIFeatureSetServiceMock.getIntFeature(anyInt())).thenReturn(
                FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_SECOND_OPTION);

        assertEquals(FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_SECOND_OPTION,
                mFeatureSetAdapterInstance.getAutoOnDriverComfortStatus());
    }

    @Test
    public void REF_29591_UT_005_FeatureSetAdapter_getAutoOnDriverComfortStatus_thirdOption()
            throws Exception {
        mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock);
        when(mIFeatureSetServiceMock.getIntFeature(anyInt())).thenReturn(
                FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_THIRD_OPTION);

        assertEquals(FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_THIRD_OPTION,
                mFeatureSetAdapterInstance.getAutoOnDriverComfortStatus());
    }

    @Test
    public void REF_29591_UT_006_FeatureSetAdapter_getAutoOnDriverComfortStatus_invalidOption()
            throws Exception {
        mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock);
        when(mIFeatureSetServiceMock.getIntFeature(anyInt())).thenReturn(
                FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_INVALID);

        assertEquals(FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_INVALID,
                mFeatureSetAdapterInstance.getAutoOnDriverComfortStatus());
    }

    @Test
    public void REF_29591_UT_007_FeatureSetAdapter_getAutoOnDriverComfortStatus_RemoteException()
            throws Exception {
        mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock);
        doThrow(RemoteException.class).when(mIFeatureSetServiceMock).getIntFeature(anyInt());

        assertEquals(FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_INVALID,
                mFeatureSetAdapterInstance.getAutoOnDriverComfortStatus());
    }

    @Test
    public void REF_29591_UT_008_FeatureSetAdapter_getAutoOnDriverComfortStatus_adapterNotInit()
            throws Exception {
        mFeatureSetAdapterInstance.terminateConnection();

        assertEquals(FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_INVALID,
                mFeatureSetAdapterInstance.getAutoOnDriverComfortStatus());
        verify(mIFeatureSetServiceMock, never()).getIntFeature(anyInt());
    }

    @Test
    public void REF_29591_UT_009_FeatureSetAdapter_isAdapterInitialized_featureSetService_notNull()
    {
        mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock);
        assertTrue(mFeatureSetAdapterInstance.isAdapterInitialized());
    }

    @Test
    public void REF_29591_UT_010_FeatureSetAdapter_isAdapterInitialized_featureSetService_null() {
        assertFalse(mFeatureSetAdapterInstance.isAdapterInitialized());
    }
}
