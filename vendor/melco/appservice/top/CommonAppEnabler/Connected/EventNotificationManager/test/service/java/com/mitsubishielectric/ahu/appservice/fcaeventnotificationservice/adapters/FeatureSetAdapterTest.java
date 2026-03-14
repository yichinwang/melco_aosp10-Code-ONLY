/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FeatureSetAdapterTest {

    @Mock private IFeatureSetService mIFeatureSetServiceMock;

    private FeatureSetAdapter mFeatureSetAdapterInstance;

    @Before
    public void setup() {
        mockStatic(MLog.class);

        mFeatureSetAdapterInstance = FeatureSetAdapter.getInstance();
    }

    @Test
    public void REF_13813_UT_001_FeatureSetAdapter_getInstance() {
        assertNotNull(FeatureSetAdapter.getInstance());
    }

    @Test
    public void REF_13813_UT_002_FeatureSetAdapter_initializeConnection() {
        assertTrue(mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock));
        // coverage when the adapter already init
        assertTrue(mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock));
    }

    @Test
    public void REF_13813_UT_003_FeatureSetAdapter_terminateConnection() {
        assertTrue(mFeatureSetAdapterInstance.terminateConnection());
        // coverage when the adapter already terminate
        assertTrue(mFeatureSetAdapterInstance.terminateConnection());
    }

    @Test
    public void REF_13813_UT_004_FeatureSetAdapter_isEceFeatureEnabledTrue() throws Exception {
        mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock);
        when(mIFeatureSetServiceMock.getIntFeature(anyInt())).thenReturn(
                FeatureSetAdapter.MARKET_AREA_EMEA);

        assertTrue(mFeatureSetAdapterInstance.isEceFeatureEnabled());
    }

    @Test
    public void REF_13813_UT_005_FeatureSetAdapter_isEceFeatureEnabledFalse() throws Exception {
        mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock);
        when(mIFeatureSetServiceMock.getIntFeature(anyInt())).thenReturn(0);

        assertFalse(mFeatureSetAdapterInstance.isEceFeatureEnabled());
    }

    @Test
    public void REF_13813_UT_006_FeatureSetAdapter_isEceFeatureEnabled_throwRemoteException()
            throws Exception {
        mFeatureSetAdapterInstance.initializeConnection(mIFeatureSetServiceMock);
        doThrow(RemoteException.class).when(mIFeatureSetServiceMock).getIntFeature(anyInt());

        assertFalse(mFeatureSetAdapterInstance.isEceFeatureEnabled());

        verifyStatic(MLog.class);
        MLog.w(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION), anyString());
    }

    @Test
    public void REF_13813_UT_007_FeatureSetAdapter_isEceFeatureEnabled_adapterNotInit()
            throws Exception {
        mFeatureSetAdapterInstance.terminateConnection();

        assertFalse(mFeatureSetAdapterInstance.isEceFeatureEnabled());

        verify(mIFeatureSetServiceMock, never()).getIntFeature(anyInt());
    }
}
