/**
 * @file        AlexaAppNotificationTest.java
 * Class used to alexa app notification.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.alexaapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Class used to alexa app notification.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, SharedMemory.class})
public class AlexaAppNotificationTest {

    /**
     * Variable to store the object of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<IAlexaAppListener> mAlexaAppListeners;

    /**
     * Variable to store the object of IAlexaAppListener.
     */
    @Mock
    private IAlexaAppListener mAlexaAppListener;

    /**
     * Variable to store the object of AlexaAppNotification.
     */
    private AlexaAppNotification mAlexaAppNotification;

    /**
     * Variable to store the instance of RemoteCallbackList.
     */
    @Mock
    private AppServiceEventHandler mHandler;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        AlexaAdapterLog adapterLog = mock(AlexaAdapterLog.class);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                adapterLog);
        when(AlexaAdapterLog.getLogInstance())
                .thenReturn(adapterLog);
        mAlexaAppNotification = new AlexaAppNotification();
        Whitebox.setInternalState(mAlexaAppNotification, "mAlexaAppListeners",
                mAlexaAppListeners);
        Whitebox.setInternalState(mAlexaAppNotification, "mHandler",
                mHandler);
        when(mAlexaAppListeners.beginBroadcast()).thenReturn(1);
        when(mAlexaAppListeners.getBroadcastItem(0)).thenReturn(mAlexaAppListener);
    }

    /**
     * Method to test register alexa app listener.
     */
    @Test
    public void test_registerAlexaAppListener() {
        IAlexaAppListener listener = mock(IAlexaAppListener.class);
        mAlexaAppNotification.registerAlexaAppListener(listener);
        verify(mAlexaAppListeners).register(listener);
    }

    /**
     * Method to test un_register alexa app listener.
     */
    @Test
    public void test_unRegisterAlexaAppListener() {
        IAlexaAppListener listener = mock(IAlexaAppListener.class);
        mAlexaAppNotification.unRegisterAlexaAppListener(listener);
        verify(mAlexaAppListeners).unregister(listener);
    }

    /**
     * Method to test on shared memory.
     */
    @Test
    public void test_onSharedMemory() {
        when(mHandler.obtainMessage(Constants.AidlAppNotifications.SHARED_MEMORY))
                .thenReturn(mock(Message.class));
        ImageType coverArt = ImageType.COVER_ART;
        SharedMemory sharedMemory = mock(SharedMemory.class);
        mAlexaAppNotification.onSharedMemory(coverArt, sharedMemory);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        verify(mHandler).obtainMessage(type.capture());
        assertEquals(Constants.AidlAppNotifications.SHARED_MEMORY, ((int) type.getValue()));
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_open alexa session.
     */
    @Test
    public void test_onOpenAlexaSession() {
        mAlexaAppNotification.onOpenAlexaSession();
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        verify(mHandler).obtainMessage(type.capture());
        assertEquals(Constants.AidlAppNotifications.OPEN_ALEXA_SESSION, ((int) type.getValue()));
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_close alexa session.
     */
    @Test
    public void test_onCloseAlexaSession() {
        mAlexaAppNotification.onCloseAlexaSession();
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        verify(mHandler).obtainMessage(type.capture());
        assertEquals(Constants.AidlAppNotifications.CLOSE_ALEXA_SESSION, ((int) type.getValue()));
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on interrupt alexa session.
     */
    @Test
    public void test_onInterruptAlexaSession() {
        mAlexaAppNotification.onInterruptAlexaSession();
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        verify(mHandler).obtainMessage(type.capture());
        assertEquals(Constants.AidlAppNotifications.INTERRUPT_ALEXA_SESSION, ((int) type.getValue()));
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_audio source action change.
     */
    @Test
    public void test_onAudioSourceActionChange() {
        int sourceId = AlexaAdapterManager.MEDIA;
        int action = AlexaAdapterManager.ACTION_START;
        mAlexaAppNotification.onAudioSourceActionChange(sourceId, action);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> sourceIdCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> actionCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(mHandler).obtainMessage(type.capture(), sourceIdCaptor.capture(), actionCaptor.capture());
        assertEquals(Constants.AidlAppNotifications.AUDIO_SOURCE_ACTION_CHANGE, ((int) type.getValue()));
        assertEquals(sourceId, ((int) sourceIdCaptor.getValue()));
        assertEquals(action, ((int) actionCaptor.getValue()));
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_car_play connection state changed.
     */
    @Test
    public void test_onCarPlayConnectionStateChanged() {
        when(mHandler.obtainMessage(Constants.AidlAppNotifications.CAR_PLAY_CONNECTION_STATE_CHANGED))
                .thenReturn(mock(Message.class));
        String deviceId = "deviceId";
        CarPlayConnectionState connectionState = CarPlayConnectionState.CONNECTED;
        mAlexaAppNotification.onCarPlayConnectionStateChanged(deviceId, connectionState);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        verify(mHandler).obtainMessage(type.capture());
        assertEquals(Constants.AidlAppNotifications.CAR_PLAY_CONNECTION_STATE_CHANGED, ((int) type.getValue()));
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_primary phone changed.
     */
    @Test
    public void test_onPrimaryPhoneChanged() {
        String deviceId = "deviceId";
        mAlexaAppNotification.onPrimaryPhoneChanged(deviceId);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<String> deviceIdCaptor = ArgumentCaptor.forClass(String.class);
        verify(mHandler).obtainMessage(type.capture(), deviceIdCaptor.capture());
        assertEquals(Constants.AidlAppNotifications.PRIMARY_PHONE_CHANGED, ((int) type.getValue()));
        assertEquals(deviceId, ((String) deviceIdCaptor.getValue()));
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_audio buffer ready.
     */
    @Test
    public void test_onAudioBufferReady() {
        SharedMemory sharedMemory = mock(SharedMemory.class);
        mAlexaAppNotification.onAudioBufferReady(sharedMemory);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<SharedMemory> argumentCaptor = ArgumentCaptor.forClass(SharedMemory.class);
        verify(mHandler).obtainMessage(type.capture(), argumentCaptor.capture());
        assertEquals(Constants.AidlAppNotifications.AUDIO_BUFFER_READY, ((int) type.getValue()));
        assertEquals(sharedMemory, ((SharedMemory) argumentCaptor.getValue()));
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test begin broadcast.
     */
    @Test
    public void test_beginBroadcast() {
        mAlexaAppNotification.beginBroadcast();
        verify(mAlexaAppListeners).beginBroadcast();
    }

    /**
     * Method to test finish broadcast.
     */
    @Test
    public void test_finishBroadcast() {
        mAlexaAppNotification.finishBroadcast();
        verify(mAlexaAppListeners).finishBroadcast();
    }

    /**
     * Method to test get broadcast item.
     */
    @Test
    public void test_getBroadcastItem() {
        mAlexaAppNotification.getBroadcastItem(1);
        verify(mAlexaAppListeners).getBroadcastItem(anyInt());
    }

    /**
     * Method test isAlexaAppRegistered true.
     */
    @Test
    public void test_isAlexaAppRegistered() {
        when(mAlexaAppListeners.beginBroadcast()).thenReturn(1);
        assertTrue(mAlexaAppNotification.isAlexaAppRegistered());
    }

    /**
     * Method test isAlexaAppRegistered true.
     */
    @Test
    public void test_isAlexaAppRegistered_false() {
        when(mAlexaAppListeners.beginBroadcast()).thenReturn(0);
        assertFalse(mAlexaAppNotification.isAlexaAppRegistered());
    }
}