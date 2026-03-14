/**
 * @file        AlexaAppListenerTest.java
 * Class used to test alexa app listener methods.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import android.os.SharedMemory;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Class used to test alexa app listener methods.
 */
public class AlexaAppListenerTest {

    /**
     * Variable to store the mock List of IAlexaAdapterManagerListener.
     */
    @Mock
    private List<IAlexaAdapterManagerListener> mAlexaAdapterAppListeners;

    /**
     * Variable to store the mock instance of Object lock.
     */
    @Mock
    private Object mAdapterAppListenerLock;

    /**
     * Variable to store the mock instance of AlexaAppListener.
     */
    @InjectMocks
    private AlexaAppListener mAlexaAppListener;

    /**
     * Variable to store the mock instance of IAlexaAdapterManagerListener.
     */
    @Mock
    private IAlexaAdapterManagerListener mAdapterManagerListener;

    /**
     * Variable to store the instance of shared memory.
     */
    @Mock
    private SharedMemory mSharedMemory;

    /**
     * Method to test alexa app listener test.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        ArrayList<IAlexaAdapterManagerListener> listeners = new ArrayList<>();
        listeners.add(mAdapterManagerListener);
        Whitebox.setInternalState(mAlexaAppListener, "mAlexaAdapterAppListeners",
                listeners);
    }

    /**
     * Method to test on shared memory.
     */
    @Test
    public void test_onSharedMemory() {
        mAlexaAppListener.onSharedMemory(ImageType.COVER_ART, mSharedMemory);
        verify(mAdapterManagerListener, atMost(1))
                .onSharedMemory(ImageType.COVER_ART, mSharedMemory);
    }

    /**
     * Method to test on open alexa session.
     */
    @Test
    public void test_onOpenAlexaSession() {
        mAlexaAppListener.onOpenAlexaSession();
        verify(mAdapterManagerListener, atMost(1)).onOpenAlexaSession();
    }

    /**
     * Method to test on close alexa session.
     */
    @Test
    public void test_onCloseAlexaSession() {
        mAlexaAppListener.onCloseAlexaSession();
        verify(mAdapterManagerListener, atMost(1)).onCloseAlexaSession();
    }

    /**
     * Method to test on interrupt alexa session.
     */
    @Test
    public void test_onInterruptAlexaSession() {
        mAlexaAppListener.onInterruptAlexaSession();
        verify(mAdapterManagerListener, atMost(1)).onInterruptAlexaSession();
    }

    /**
     * Method to test on audio source action change.
     */
    @Test
    public void test_onAudioSourceActionChange() {
        int action = AlexaAdapterManager.ACTION_START;
        int sourceId = AlexaAdapterManager.MEDIA;
        mAlexaAppListener.onAudioSourceActionChange(sourceId, action);
        verify(mAdapterManagerListener, atMost(1))
                .onAudioSourceActionChange(sourceId, action);
    }

    /**
     * Method to test on car play connection state changed.
     */
    @Test
    public void test_onCarPlayConnectionStateChanged() {
        String deviceId = "deviceId";
        mAlexaAppListener.onCarPlayConnectionStateChanged(deviceId,
                CarPlayConnectionState.CONNECTED);
        verify(mAdapterManagerListener, atMost(1)).onCarPlayConnectionStateChanged(deviceId,
                CarPlayConnectionState.CONNECTED);
    }

    /**
     * Method to test on primary phone changed.
     */
    @Test
    public void test_onPrimaryPhoneChanged() {
        String deviceId = "deviceId";
        mAlexaAppListener.onPrimaryPhoneChanged(deviceId);
        verify(mAdapterManagerListener, atMost(1))
                .onPrimaryPhoneChanged(deviceId);
    }

    /**
     * Method to test on audio buffer ready.
     */
    @Test
    public void test_onAudioBufferReady() {
        mAlexaAppListener.onAudioBufferReady(mSharedMemory);
        verify(mAdapterManagerListener, atMost(1))
                .onAudioBufferReady(mSharedMemory);
    }

    /**
     * Method to test add adapter listener.
     */
    @Test
    public void test_addAdapterListener() {
        mAlexaAppListener.removeAdapterListener(mAdapterManagerListener);
        mAlexaAppListener.addAdapterListener(mAdapterManagerListener);
        assertFalse(mAlexaAppListener.isAppListEmpty());
    }

    /**
     * Method to test add adapter listener null.
     */
    @Test
    public void test_addAdapterListener_nullListener() {
        mAlexaAppListener.removeAdapterListener(mAdapterManagerListener);
        mAlexaAppListener.addAdapterListener(null);
        assertTrue(mAlexaAppListener.isAppListEmpty());
    }

    /**
     * Method to test remove adapter listener.
     */
    @Test
    public void test_removeAdapterListener() {
        mAlexaAppListener.removeAdapterListener(mAdapterManagerListener);
        assertTrue(mAlexaAppListener.isAppListEmpty());
    }

    /**
     * Method to test is app list empty.
     */
    @Test
    public void test_isAppListEmpty() {
        boolean result = mAlexaAppListener.isAppListEmpty();
        assertFalse(result);
    }

    /**
     * Method to test as binder.
     */
    @Test
    public void test_isAppListEmpty_appListenersNotEmpty() {
        Whitebox.setInternalState(mAlexaAppListener, "mAlexaAdapterAppListeners",
                mAlexaAdapterAppListeners);
        when(mAlexaAdapterAppListeners.isEmpty()).thenReturn(false);
        boolean result = mAlexaAppListener.isAppListEmpty();
        assertFalse(result);
    }
}