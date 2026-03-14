/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
public class FeatureSetServiceWrapperUnitTests {
    FeatureSetServiceWrapper mFeatureSetServiceWrapper;

    @Mock IBinder mBinder;
    @Mock IFeatureSetService mIFeatureSetService;

    @Before
    public void init() {
        mFeatureSetServiceWrapper = new FeatureSetServiceWrapper();
        when(IFeatureSetService.Stub.asInterface(mBinder)).thenReturn(mIFeatureSetService);
        assertEquals(Boolean.TRUE, mFeatureSetServiceWrapper.setFeatureSetServiceBinder(mBinder));
    }

    @Test
    public void getMarketArea() throws Exception {
        when(mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId()))
                .thenReturn(1);
        assertEquals(1, mFeatureSetServiceWrapper.getMarketArea());
    }

    @Test
    public void getMarketAreaRemoteException() throws Exception {
        when(mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId()))
                .thenThrow(RemoteException.class);
        assertEquals(-1, mFeatureSetServiceWrapper.getMarketArea());
    }

    @Test
    public void getGeographicalRegion() throws Exception {
        when(mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId()))
                .thenReturn(11);
        assertEquals(11, mFeatureSetServiceWrapper.getGeographicalRegion());
    }

    @Test
    public void getGeographicalRegionRemoteException() throws Exception {
        when(mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId()))
                .thenThrow(RemoteException.class);
        assertEquals(-1, mFeatureSetServiceWrapper.getGeographicalRegion());
    }

    @Test
    public void getMarketAreaFeatureSetServiceNull() {
        Whitebox.setInternalState(mFeatureSetServiceWrapper, "mFeatureSetService", (Object[]) null);
        assertEquals(-1, mFeatureSetServiceWrapper.getMarketArea());
    }

    @Test
    public void getGeographicalRegionFeatureSetServiceNull() {
        Whitebox.setInternalState(mFeatureSetServiceWrapper, "mFeatureSetService", (Object[]) null);
        assertEquals(-1, mFeatureSetServiceWrapper.getGeographicalRegion());
    }
}
