/**
 * @file        MediaInfotainmentStateManagerTest.java
 * @brief       This file contains the Junit test cases for MediaInfotainmentStateManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhinand P
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Class contains the JUnit test cases for MediaServiceManager class.
 * All the test cases for methods in the MediaServiceManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class MediaInfotainmentStateManagerTest {

    /**
     * instance of MediaInfotainmentStateManager
     */
    MediaInfotainmentStateManager mMediaInfotainmentStateManager;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    @Mock
    IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of IMediaInfotainmentStateListener.
     */
    @Mock
    MediaInfotainmentStateManager.IMediaInfotainmentStateListener mMediaInfotainmentStateListener;

    /**
     * Variable to store object of IAudioModeChangeListener
     */
    @Mock
    IAudioModeChangeListener mAudioModeChangeListener;

    /**
     * Variable to store object of ISystemStateListener
     */
    @Mock
    ISystemStateListener mSystemStateListener;

    /**
     * Variable to store object of ISStateChangeListener
     */
    @Mock
    ISStateChangeListener mStateChangeListener;

    /**
     * Member variable for storing context.
     */
    @Mock
    Context mContext;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);

        mMediaInfotainmentStateManager = MediaInfotainmentStateManager.getInstance();
        Whitebox.setInternalState(mMediaInfotainmentStateManager,
                "mInfotainmentStateManagerService", mInfotainmentStateManagerService);
        Whitebox.setInternalState(mMediaInfotainmentStateManager,
                "mMediaInfotainmentStateListener", mMediaInfotainmentStateListener);
        Whitebox.setInternalState(mMediaInfotainmentStateManager,
                "mAudioModeChangeListener", mAudioModeChangeListener);
        Whitebox.setInternalState(mMediaInfotainmentStateManager,
                "mSystemStateListener", mSystemStateListener);
        Whitebox.setInternalState(mMediaInfotainmentStateManager,
                "mStateChangeListener", mStateChangeListener);
        Whitebox.setInternalState(mMediaInfotainmentStateManager,
                "mContext", mContext);
    }

    /**
     * @brief Method to test onServiceConnected and onServiceDisconnected.
     */
    @Test
    public void test_onServiceConnected_onServiceDisconnected() throws RemoteException {
        ServiceConnection serviceConnection
                = Whitebox.getInternalState(mMediaInfotainmentStateManager, "mServiceConnection");
        IBinder iBinder = mock(IBinder.class);
        ComponentName name = mock(ComponentName.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(iBinder)).thenReturn(mInfotainmentStateManagerService);
        serviceConnection.onServiceConnected(name, iBinder);
        doThrow(RemoteException.class).when(mInfotainmentStateManagerService).subscribeAudioMode(mAudioModeChangeListener);
        serviceConnection.onServiceConnected(name, iBinder);
        serviceConnection.onServiceDisconnected(name);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void test_init() throws RemoteException {
        Context context = mock(Context.class);
        MediaInfotainmentStateManager.IMediaInfotainmentStateListener mediaInfotainmentStateListener
                = mock(MediaInfotainmentStateManager.IMediaInfotainmentStateListener.class);
        mMediaInfotainmentStateManager.init(context, mediaInfotainmentStateListener);
        Whitebox.setInternalState(mMediaInfotainmentStateManager,
                "mInfotainmentStateManagerService", (Object) null);
        mMediaInfotainmentStateManager.init(context, mediaInfotainmentStateListener);
    }
}