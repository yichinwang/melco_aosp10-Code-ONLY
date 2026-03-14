/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.ELocationState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.ILocationControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.storage.ILocationConfigProvider;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class LocationControlVpsListenerTest {

    private LocationControlVpsListener mLocationControlVpsListener;

    @Mock ILocationControl mLocationControlMock;

    @Mock ILocationConfigProvider mILocationConfigProviderMock;

    @Before
    public void createLocationControlVpsListener() {
        mockStatic(MLog.class);

        mLocationControlVpsListener =
                new LocationControlVpsListener(mLocationControlMock, mILocationConfigProviderMock);
    }

    /** Verifies that the function loadLocationState() is called and Location function is enabled */
    @Test
    public void onAppStartLastLocationStateIsEnabledTest() throws InterruptedException {
        // Arrangement
        when(mILocationConfigProviderMock.loadLocationState()).thenReturn(ELocationState.ENABLED);

        // Action
        mLocationControlVpsListener.onAppStart();
        Thread.sleep(100);

        // Verification
        verify(mILocationConfigProviderMock, times(1)).loadLocationState();
        verify(mLocationControlMock, times(1)).enableLocation();
    }

    /**
     * Verifies that the function loadLocationState() is called and Location function is enabled
     * even if the last stored Location state is DISABLED
     */
    @Test
    public void onAppStartLastLocationStateIsDisabledTest() throws InterruptedException {
        // Arrangement
        when(mILocationConfigProviderMock.loadLocationState()).thenReturn(ELocationState.DISABLED);

        // Action
        mLocationControlVpsListener.onAppStart();
        Thread.sleep(100);

        // Verification
        verify(mILocationConfigProviderMock, times(1)).loadLocationState();
        verify(mLocationControlMock, times(1)).enableLocation();
    }

    /** Verifies that the function loadLocationState() is called and Location function is enabled */
    @Test
    public void onAppRestartLastLocationStateIsEnabledTest() throws InterruptedException {
        // Arrangement
        when(mILocationConfigProviderMock.loadLocationState()).thenReturn(ELocationState.ENABLED);

        // Action
        mLocationControlVpsListener.onAppRestart();
        Thread.sleep(100);

        // Verification
        verify(mILocationConfigProviderMock, times(1)).loadLocationState();
        verify(mLocationControlMock, times(1)).enableLocation();
    }

    /**
     * Verifies that the function loadLocationState() is called and Location function is enabled
     * even if the last stored Location state is DISABLED
     */
    @Test
    public void onAppRestartLastLocationStateIsDisabledTest() throws InterruptedException {
        // Arrangement
        when(mILocationConfigProviderMock.loadLocationState()).thenReturn(ELocationState.DISABLED);

        // Action
        mLocationControlVpsListener.onAppRestart();
        Thread.sleep(100);

        // Verification
        verify(mILocationConfigProviderMock, times(1)).loadLocationState();
        verify(mLocationControlMock, times(1)).enableLocation();
    }

    /** Verifies that the function loadLocationState() is called and Location function is enabled */
    @Test
    public void onAppResumeLastLocationStateIsEnabledTest() throws InterruptedException {
        // Arrangement
        when(mILocationConfigProviderMock.loadLocationState()).thenReturn(ELocationState.ENABLED);

        // Action
        mLocationControlVpsListener.onAppResume();
        Thread.sleep(100);

        // Verification
        verify(mILocationConfigProviderMock, times(1)).loadLocationState();
        verify(mLocationControlMock, times(1)).enableLocation();
    }

    /**
     * Verifies that the function loadLocationState() is called and Location function is enabled
     * even if the last stored Location state is DISABLED
     */
    @Test
    public void onAppResumeLastLocationStateIsDisabledTest() throws InterruptedException {
        // Arrangement
        when(mILocationConfigProviderMock.loadLocationState()).thenReturn(ELocationState.DISABLED);

        // Action
        mLocationControlVpsListener.onAppResume();
        Thread.sleep(100);

        // Verification
        verify(mILocationConfigProviderMock, times(1)).loadLocationState();
        verify(mLocationControlMock, times(1)).enableLocation();
    }

    /**
     * Verifies that the function saveLocationState() can be called from the interface
     * ILocationConfigProvider and the functions disableLocation() and getCurrentLocationState() can
     * be called from the interface ILocationControl.
     */
    @Test
    public void onAppStopDisableLocationTestCall() {
        // Arrangement
        when(mLocationControlMock.getCurrentLocationState()).thenReturn(ELocationState.ENABLED);

        // Action
        mLocationControlVpsListener.onAppStop();

        // Verification
        verify(mLocationControlMock, times(1)).getCurrentLocationState();
        verify(mILocationConfigProviderMock, times(1)).saveLocationState(ELocationState.ENABLED);
        verify(mLocationControlMock, times(1)).disableLocation();
    }
}
