/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.vpsnotification;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class VpsAdapterTest {

    private VpsAdapter mVpsAdapter;

    @Mock
    private IAppResumeListener mAppResumeListenerMock;

    @Mock
    private IAppRestartListener mAppRestartListenerMock;

    @Mock
    private IAppStartListener mAppStartListenerMock;

    @Mock
    private IAppStopListener mAppStopListenerMock;

    @Mock
    private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;

    @Mock
    private IStartupListener mStartupListener;

    @Before
    public void CreateVpsAdapter() {
        List<IAppResumeListener> appResumeListeners = new ArrayList<>();
        appResumeListeners.add(mAppResumeListenerMock);
        List<IAppRestartListener> appRestartListeners = new ArrayList<>();
        appRestartListeners.add(mAppRestartListenerMock);
        List<IAppStartListener> appStartListeners = new ArrayList<>();
        appStartListeners.add(mAppStartListenerMock);
        List<IAppStopListener> appStopListeners = new ArrayList<>();
        appStopListeners.add(mAppStopListenerMock);

        mVpsAdapter = new VpsAdapter(appResumeListeners,
                appRestartListeners,
                appStartListeners,
                appStopListeners,
                mVehiclePowerServiceManagerMock,
                mStartupListener);
    }

    @Test (expected = IllegalArgumentException.class)
    public void createInstanceWithNullIAppResumeListener() {
        new VpsAdapter(Collections.singletonList(null),
                Collections.singletonList(mAppRestartListenerMock),
                Collections.singletonList(mAppStartListenerMock),
                Collections.singletonList(mAppStopListenerMock),
                mVehiclePowerServiceManagerMock, mStartupListener);
    }

    @Test (expected = IllegalArgumentException.class)
    public void createInstanceWithNullIAppRestartListener() {
        new VpsAdapter(Collections.singletonList(mAppResumeListenerMock),
                Collections.singletonList(null),
                Collections.singletonList(mAppStartListenerMock),
                Collections.singletonList(mAppStopListenerMock),
                mVehiclePowerServiceManagerMock, mStartupListener);
    }

    @Test (expected = IllegalArgumentException.class)
    public void createInstanceWithNullIAppStartListener() {
        new VpsAdapter(Collections.singletonList(mAppResumeListenerMock),
                Collections.singletonList(mAppRestartListenerMock),
                Collections.singletonList(null),
                Collections.singletonList(mAppStopListenerMock),
                mVehiclePowerServiceManagerMock, mStartupListener);
    }

    @Test (expected = IllegalArgumentException.class)
    public void createInstanceWithNullIAppStopListener() {
        new VpsAdapter(Collections.singletonList(mAppResumeListenerMock),
                Collections.singletonList(mAppRestartListenerMock),
                Collections.singletonList(mAppStartListenerMock),
                Collections.singletonList(null),
                mVehiclePowerServiceManagerMock, mStartupListener);
    }

    /**
     * Verifies that the function onAppStart()
     * can be called from interface IAppStartListener.
     */
    @Test
    public void onAppStartCallTest() throws RemoteException {
        // Action
        mVpsAdapter.onAppStart();
        mVpsAdapter.onAppStart();

        // Verification
        verify(mAppStartListenerMock, times(2)).onAppStart();
        Mockito.verify(mVehiclePowerServiceManagerMock, Mockito.times(1))
                .startComplete(Const.TBM_SERVICE);
    }

    /**
     * Verifies that the function onAppRestart()
     * can be called from interface IAppRestartListener.
     */
    @Test
    public void onAppRestartCallTest() throws RemoteException {
        // Action
        mVpsAdapter.onAppRestart();

        // Verification
        verify(mAppRestartListenerMock, times(1)).onAppRestart();
        verify(mVehiclePowerServiceManagerMock).restartCompleteApp(Const.TBM_SERVICE);
    }

    /**
     * Verifies that the function onAppStop()
     * can be called from interface IAppStopListener.
     */
    @Test
    public void onAppStopCallTest() throws RemoteException {
        // Action
        mVpsAdapter.onAppStop();

        // Verification
        verify(mAppStopListenerMock, times(1)).onAppStop();
        verify(mVehiclePowerServiceManagerMock).stopCompleteApp(Const.TBM_SERVICE);
    }

    /**
     * Verifies that the function onAppResume()
     * can be called from interface IAppResumeListener.
     */
    @Test
    public void onAppResumeCallTest() throws RemoteException {
        // Action
        mVpsAdapter.onAppResume();
        mVpsAdapter.onAppResume();

        // Verification
        verify(mAppResumeListenerMock, times(2)).onAppResume();
        verify(mStartupListener, times(1)).onStartUp();
        verify(mVehiclePowerServiceManagerMock, times(2)).resumeCompleteApp(Const.TBM_SERVICE);
    }

    /**
     * Verifies that the function subscribeApp()
     * can be called from interface VehiclePowerServiceManager.
     */
    @Test
    public void subscribeAppCallTest() {
        // Arrangements
        List<IAppResumeListener> appResumeListeners = new ArrayList<>();
        appResumeListeners.add(mAppResumeListenerMock);
        List<IAppRestartListener> appRestartListeners = new ArrayList<>();
        appRestartListeners.add(mAppRestartListenerMock);
        List<IAppStartListener> appStartListeners = new ArrayList<>();
        appStartListeners.add(mAppStartListenerMock);
        List<IAppStopListener> appStopListeners = new ArrayList<>();
        appStopListeners.add(mAppStopListenerMock);

        // Action
        VpsAdapter vpsAdapter = new VpsAdapter(appResumeListeners,
                appRestartListeners,
                appStartListeners,
                appStopListeners,
                mVehiclePowerServiceManagerMock, mStartupListener);
        Mockito.verifyZeroInteractions(mVehiclePowerServiceManagerMock);
    }

    /**
     * Verifies that the VpsAdapter module will not be created
     * and no interface functions will be called if any pointer is null
     */
    @Test(expected = NullPointerException.class)
    public void interfaceFunctionsNoCall() {
        // Action
        VpsAdapter vpsAdapter = new VpsAdapter(null, null, null, null, null, null);
    }
}

