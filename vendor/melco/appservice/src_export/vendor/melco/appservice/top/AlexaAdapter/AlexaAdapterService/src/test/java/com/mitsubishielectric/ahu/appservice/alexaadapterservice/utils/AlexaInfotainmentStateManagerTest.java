/**
 * @file        AlexaInfotainmentStateManagerTest.java
 * Class used to test alexa infotainment state manager.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Class used to test alexa infotainment state manager.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, EAudioMode.class,
        EISState.class, ESystemState.class, AlexaInfotainmentStateManager.class})
public class AlexaInfotainmentStateManagerTest {


    /**
     * Variable to store the object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the object of AlexaAdapterLog.
     */
    @Mock
    private AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of IInfotainmentStateManagerService.
     */
    @Mock
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store the object of InfotainmentStateListener.
     */
    @Mock
    private AlexaInfotainmentStateManager.InfotainmentStateListener mAlexaInfotainmentStateListener;

    /**
     * Variable to store the object of IAudioModeChangeListener.
     */
    private IAudioModeChangeListener mAudioModeChangeListener;

    /**
     * Variable to store the object of ISystemStateListener.
     */
    private ISystemStateListener mSystemStateListener;

    /**
     * Variable to store the object of ISStateChangeListener.
     */
    private ISStateChangeListener mStateChangeListener;

    /**
     * Variable to store object of Rear camera change listener.
     */
    private IRearCameraDisplayStateListener mIRearCameraStateListener;

    /**
     * Variable to store the object of ServiceConnection.
     */
    private ServiceConnection mServiceConnection;

    /**
     * Variable to store the object of AlexaInfotainmentStateManager.
     */
    private AlexaInfotainmentStateManager mAlexaInfotainmentStateManager;

    /**
     * Method to setup test app.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(EISState.class);
        PowerMockito.mockStatic(EAudioMode.class);
        PowerMockito.mockStatic(ESystemState.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils", mLogUtility);
        mAlexaInfotainmentStateManager = AlexaInfotainmentStateManager.getInstance();
        Whitebox.setInternalState(AlexaInfotainmentStateManager.class, "sInstance",
                mAlexaInfotainmentStateManager);
        MockitoAnnotations.openMocks(this);
        mContext = mock(Context.class);
        mInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        mAlexaInfotainmentStateListener = mock(AlexaInfotainmentStateManager.InfotainmentStateListener.class);
        Whitebox.setInternalState(mAlexaInfotainmentStateManager, "mLogUtility",
                mLogUtility);
        Whitebox.setInternalState(mAlexaInfotainmentStateManager, "mContext",
                mContext);
        Whitebox.setInternalState(mAlexaInfotainmentStateManager, "mAlexaInfotainmentStateListener",
                mAlexaInfotainmentStateListener);
        mIRearCameraStateListener = Whitebox.getInternalState(mAlexaInfotainmentStateManager,
                "mIRearCameraStateListener");
    }

    /**
     * Method test getInstance.
     */
    @Test
    public void test_getInstance() {
        AlexaInfotainmentStateManager result = AlexaInfotainmentStateManager.getInstance();
        assertEquals(mAlexaInfotainmentStateManager, result);
    }

    /**
     * Method test init_infotainmentStateManagerService.
     */
    @Test
    public void test_init_infotainmentStateManagerService() {
        Whitebox.setInternalState(mAlexaInfotainmentStateManager, "mInfotainmentStateManagerService",
                mInfotainmentStateManagerService);
        mAlexaInfotainmentStateManager.init(mContext, mAlexaInfotainmentStateListener);
        verify(mAlexaInfotainmentStateListener).notifyServiceConnected();
    }

    /**
     * Method test init_mediaInfotainmentStateListener_null.
     */
    @Test
    public void test_init_mediaInfotainmentStateListener_null() {
        Whitebox.setInternalState(mAlexaInfotainmentStateManager, "mInfotainmentStateManagerService",
                mInfotainmentStateManagerService);
        mAlexaInfotainmentStateManager.init(mContext, null);
        verify(mAlexaInfotainmentStateListener, never()).notifyServiceConnected();
    }

    /**
     * Method test init_infotainmentStateManagerService_null.
     */
    @Test
    public void test_init_infotainmentStateManagerService_null() {
        Whitebox.setInternalState(mAlexaInfotainmentStateManager, "mInfotainmentStateManagerService",
                (Object) null);
        mAlexaInfotainmentStateManager.init(mContext, mAlexaInfotainmentStateListener);
        verify(mAlexaInfotainmentStateListener, never()).notifyServiceConnected();
        verify(mContext).bindService(any(), any(), anyInt());
    }

    /**
     * Method test audioModeChangeListener.
     */
    @Test
    public void test_audioModeChangeListener() throws RemoteException {
        mAudioModeChangeListener = mock(IAudioModeChangeListener.class);
        mAudioModeChangeListener = Whitebox.getInternalState(mAlexaInfotainmentStateManager,
                "mAudioModeChangeListener");
        EAudioMode mock = mock(EAudioMode.class);
        mAudioModeChangeListener.onAudioModeChange(mock);
        verify(mAlexaInfotainmentStateListener).onAudioModeChange(mock);
    }

    /**
     * Method test stateChangeListener.
     */
    @Test
    public void test_stateChangeListener() throws RemoteException {
        mStateChangeListener = mock(ISStateChangeListener.class);
        mStateChangeListener = Whitebox.getInternalState(mAlexaInfotainmentStateManager,
                "mStateChangeListener");
        EISState mock = mock(EISState.class);
        mStateChangeListener.onISStateChange(mock);
        verify(mAlexaInfotainmentStateListener).onEisStateChange(mock);
    }

    /**
     * Method test systemStateListener.
     */
    @Test
    public void test_systemStateListener() throws RemoteException {
        mSystemStateListener = mock(ISystemStateListener.class);
        mSystemStateListener = Whitebox.getInternalState(mAlexaInfotainmentStateManager,
                "mSystemStateListener");
        ESystemState mock = mock(ESystemState.class);
        mSystemStateListener.onSystemStateChange(mock);
        verify(mAlexaInfotainmentStateListener).onSystemStateChange(mock);
    }


    /**
     * Method test serviceConnection.
     */
    @Test
    public void test_serviceConnection() throws RemoteException {
        mServiceConnection = Whitebox.getInternalState(mAlexaInfotainmentStateManager,
                "mServiceConnection");
        IBinder iBinder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(iBinder))
                .thenReturn(mInfotainmentStateManagerService);
        when(mInfotainmentStateManagerService.getRearCameraDisplayState())
                .thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        mServiceConnection.onServiceConnected(componentName, iBinder);
        verify(mAlexaInfotainmentStateListener).notifyServiceConnected();
        verify(mInfotainmentStateManagerService).subscribeRearCameraDisplayState(mIRearCameraStateListener);
        ERearCameraDisplayState displayState = Whitebox.getInternalState(mAlexaInfotainmentStateManager, "mDisplayState");
        assertEquals(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED, displayState);
    }

    /**
     * Method test serviceConnection.
     */
    @Test
    public void test_serviceConnection_throwsException() {
        mServiceConnection = Whitebox.getInternalState(mAlexaInfotainmentStateManager,
                "mServiceConnection");
        IBinder iBinder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(iBinder))
                .thenReturn(mInfotainmentStateManagerService);
        mServiceConnection.onServiceConnected(componentName, iBinder);
        verify(mAlexaInfotainmentStateListener).notifyServiceConnected();
    }

    /**
     * Method test serviceDisconnection.
     */
    @Test
    public void test_serviceDisconnection() {
        mServiceConnection = Whitebox.getInternalState(mAlexaInfotainmentStateManager,
                "mServiceConnection");
        IBinder iBinder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(iBinder))
                .thenReturn(mInfotainmentStateManagerService);
        mServiceConnection.onServiceDisconnected(componentName);
        verify(mContext).unbindService(mServiceConnection);
    }

    /**
     * Method to test display status change.
     */
    @Test
    public void test_displayStatusChanged() throws RemoteException {
        ERearCameraDisplayState cameraDisplayed = ERearCameraDisplayState.REAR_CAMERA_DISPLAYED;
        mIRearCameraStateListener.onRearCameraDisplayStateChanged(cameraDisplayed);
        verify(mAlexaInfotainmentStateListener).onRearCameraDisplayStateChanged(cameraDisplayed);
    }

    /**
     * Method to test get display status change.
     */
    @Test
    public void test_getDisplayStatusChanged() throws RemoteException {
        Whitebox.setInternalState(mAlexaInfotainmentStateManager, "mInfotainmentStateManagerService",
                mInfotainmentStateManagerService);
        ERearCameraDisplayState displayed = ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED;
        when(mInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(displayed);
        Whitebox.setInternalState(mAlexaInfotainmentStateManager, "mDisplayState", displayed);
        assertEquals(displayed, mAlexaInfotainmentStateManager.getDisplayState());
    }
}