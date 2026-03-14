/**
 * @file        AlexaScreenInterfaceTest.java
 * Class for testing AlexaScreenInterface.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;


/**
 * @brief   Implementation for AlexaScreenInterfaceTest.java class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AlexaAdapterLog.class})
public class AlexaScreenInterfaceTest {

    /**
     * Variable to store the value of screen interface.
     */
    private AlexaScreenInterface mScreenInterface;

    /**
     * Variable to store the value of adapter log.
     */
    private AlexaAdapterLog mAlexaAdapterLog;

    /**
     * variable to store the object of screen listener.
     */
    List<IAlexaAdapterScreenListener> mListeners = new ArrayList<>();

    /**
     * Variable to store the value of status.
     */
    private boolean mStatus;

    /**
     * Variable to store the object of screen listener.
     */
    private IAlexaAdapterScreenListener mScreenListener;

    /**
     * Set up method for unit test.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        mAlexaAdapterLog = mock(AlexaAdapterLog.class);
        when(AlexaAdapterLog.getLogInstance())
                .thenReturn(mAlexaAdapterLog);
        MockitoAnnotations.openMocks(this);
        mScreenInterface = AlexaScreenInterface.getInstance();
        Whitebox.setInternalState(mScreenInterface, "mAlexaScreenAppListeners", mListeners);
        mStatus = Whitebox.getInternalState(mScreenInterface, "mStatus");
        mScreenListener = mock(IAlexaAdapterScreenListener.class);
        mListeners.add(mScreenListener);
    }

    /**
     * Method to test screen listener.
     */
    @Test
    public void test_addScreenListener() throws RemoteException {
        IAlexaAdapterScreenListener listener = mock(IAlexaAdapterScreenListener.class);
        mScreenInterface.addScreenListener(listener);
        assertTrue(mListeners.contains(listener));
        verify(listener).onDisplayCardStatusChanged(mStatus);
        verify(mScreenListener).onDisplayCardStatusChanged(mStatus);
    }

    /**
     * Method to test screen listener.
     */
    @Test
    public void test_addScreenListener_listenerNull() throws RemoteException {
        IAlexaAdapterScreenListener listener = mock(IAlexaAdapterScreenListener.class);
        mScreenInterface.addScreenListener(null);
        assertFalse(mListeners.contains(listener));
        verify(listener, never()).onDisplayCardStatusChanged(mStatus);
        verify(mScreenListener, never()).onDisplayCardStatusChanged(mStatus);
    }

    /**
     * Method to test get instance
     */
    @Test
    public void test_getInstance() {
        assertEquals(mScreenInterface, AlexaScreenInterface.getInstance());
    }

    /**
     * Method to test display card status.
     */
    @Test
    public void test_setDisplayCardStatus() throws RemoteException {
        mScreenInterface.setDisplayCardStatus(true);
        verify(mScreenListener).onDisplayCardStatusChanged(true);
        assertTrue(Whitebox.getInternalState(mScreenInterface, "mStatus"));
    }

    /**
     * Method to test display card status.
     */
    @Test
    public void test_setDisplayCardStatus_remoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mScreenListener).onDisplayCardStatusChanged(true);
        mScreenInterface.setDisplayCardStatus(true);
        verify(mScreenListener).onDisplayCardStatusChanged(true);
        assertTrue(Whitebox.getInternalState(mScreenInterface, "mStatus"));
    }
}