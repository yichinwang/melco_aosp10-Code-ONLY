/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class RearCameraStatusProcessorTest {
    @Mock
    private IRearCameraStatusProcessorListener mListenerMock1;

    @Mock
    private IRearCameraStatusProcessorListener mListenerMock2;

    private List<IRearCameraStatusProcessorListener> mListeners;
    private RearCameraStatusProcessor mProcessor;

    @Before
    public void setUp() {
        mListeners = new ArrayList<>();
        mListeners.add(mListenerMock1);
        mListeners.add(mListenerMock2);
    }

    @Test
    public void onRearCameraStateChange() throws RemoteException {
        mProcessor = new RearCameraStatusProcessor(mListeners);

        final ERearCameraDisplayState state = ERearCameraDisplayState.REAR_CAMERA_DISPLAYED;
        mProcessor.onRearCameraDisplayStateChanged(state);

        verify(mListenerMock1, times(1)).onRearCameraStatusChanged(state);
        verify(mListenerMock2, times(1)).onRearCameraStatusChanged(state);
    }

    @Test
    public void rearCameraStateNotChanged() throws RemoteException {
        mProcessor = new RearCameraStatusProcessor(mListeners);

        final ERearCameraDisplayState state = ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED;
        mProcessor.onRearCameraDisplayStateChanged(state);

        verify(mListenerMock1, times(0)).onRearCameraStatusChanged(state);
        verify(mListenerMock2, times(0)).onRearCameraStatusChanged(state);
    }

    @Test(expected = NullPointerException.class)
    public void invalidListenerListTest() {
        mProcessor = new RearCameraStatusProcessor(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidListenerTest() {
        mListeners.add(null);
        mProcessor = new RearCameraStatusProcessor(mListeners);
    }
}