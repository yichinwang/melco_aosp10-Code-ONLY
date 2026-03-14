/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.fssadapter;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class FssAdapterTest {

    @Mock
    private IFeatureSetService mFeatureSetService;

    @Spy
    private final IFssConnector mFssConnector = new MockFssConnector();

    private FssAdapter mFssAdapter;

    @Before
    public void setUp() {
        mFssAdapter = new FssAdapter(mFssConnector);
    }

    @Test
    public void testGetMarketAreaSuccessfully() throws RemoteException {
        int marketAreaValue = 1;
        Mockito.when(mFeatureSetService.getIntFeature(
                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId())).thenReturn(marketAreaValue);
        Assert.assertEquals(EMarketArea.EMEA, mFssAdapter.getMarketArea());
    }

    @Test
    public void testGetMarketAreaBinderIsNull() {
        Mockito.when(mFssConnector.getFeatureSetService()).thenReturn(null);
        Assert.assertEquals(EMarketArea.UNKNOWN, mFssAdapter.getMarketArea());
    }

    @Test
    public void testGetMarketAreaRemoteException() throws RemoteException {
        Mockito.doThrow(new RemoteException()).when(mFeatureSetService)
                .getIntFeature(Mockito.anyInt());
        Assert.assertEquals(EMarketArea.UNKNOWN, mFssAdapter.getMarketArea());
    }

    @Test
    public void testIsHybridButtonAvailableSuccess() throws RemoteException {
        int availableValue = 1;
        Mockito.when(mFeatureSetService.getIntFeature(
                FeatureSet.FEATURE_UNIQUE_CORE_STEERING_WHEEL.getFeatureId()))
                .thenReturn(availableValue);
        Assert.assertTrue(mFssAdapter.isHybridButtonAvailable());
    }

    @Test
    public void testIsHybridButtonAvailableBinderIsNull() {
        Mockito.when(mFssConnector.getFeatureSetService()).thenReturn(null);
        Assert.assertFalse(mFssAdapter.isHybridButtonAvailable());
    }

    @Test
    public void testIsHybridButtonAvailableRemoteException() throws RemoteException {
        Mockito.doThrow(new RemoteException()).when(mFeatureSetService)
                .getIntFeature(Mockito.anyInt());
        Assert.assertFalse(mFssAdapter.isHybridButtonAvailable());
    }

    private class MockFssConnector implements IFssConnector {

        @Override
        public IFeatureSetService getFeatureSetService() {
            return mFeatureSetService;
        }
    }
}
