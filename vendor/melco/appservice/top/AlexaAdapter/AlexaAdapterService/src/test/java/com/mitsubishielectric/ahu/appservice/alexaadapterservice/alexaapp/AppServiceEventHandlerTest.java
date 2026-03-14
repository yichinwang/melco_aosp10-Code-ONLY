/**
 * @file        AppServiceEventHandlerTest.java
 * Class used to test app service events.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.alexaadapterservice.alexaapp;

import android.os.Bundle;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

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

import java.lang.ref.WeakReference;

import static org.mockito.Mockito.*;

/**
 * Class used to test app service events.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, Message.class, ImageType.class,
        CarPlayConnectionState.class, Bundle.class, AlexaAdapterLog.class, LogdogCyclicData.class})
public class AppServiceEventHandlerTest {
    /**
     * Variable to store the object of WeakReference.
     */
    @Mock
    private WeakReference<AlexaAppNotification> mAlexaAppNotificationWeakReference;
    /**
     * Variable to store the object of AlexaAppNotification.
     */
    @Mock
    private AlexaAppNotification mAlexaAppNotification;
    /**
     * Variable to store the object of AppServiceEventHandler.
     */
    private AppServiceEventHandler mAppServiceEventHandler;
    /**
     * Variable to store the object of Message.
     */
    @Mock
    public Message mMessage;
    /**
     * Variable to store the object of Bundle.
     */
    @Mock
    public Bundle mBundle;
    /**
     * Variable to store the object of AlexaAdapterLog.
     */
    @Mock
    public AlexaAdapterLog mLogUtility;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(ImageType.class);
        mLogUtility = PowerMockito.mock(AlexaAdapterLog.class);
        PowerMockito.when(AlexaAdapterLog.getLogInstance())
                        .thenReturn(mLogUtility);
        PowerMockito.mockStatic(Message.class);
        Looper looper = mock(Looper.class);
        mAppServiceEventHandler = new AppServiceEventHandler(mAlexaAppNotification, looper);
        Whitebox.setInternalState(mAppServiceEventHandler, "mAlexaAppNotificationWeakReference",
                mAlexaAppNotificationWeakReference);
        when(mMessage.getData())
                .thenReturn(mBundle);
    }

    /**
     * Method to test handleMessage_notificationNull.
     */
    @Test
    public void test_handleMessage_notificationNull() {
        Message message = mock(Message.class);
        when(mAlexaAppNotificationWeakReference.get())
                .thenReturn(null);
        mAppServiceEventHandler.handleMessage(message);
    }

    /**
     * Method to test handleMessage_broadcastCountEmpty.
     */
    @Test
    public void test_handleMessage_broadcastCountEmpty() {
        AlexaAppNotification alexaAppNotification = mock(AlexaAppNotification.class);
        when(mAlexaAppNotificationWeakReference.get())
                .thenReturn(alexaAppNotification);
        when(alexaAppNotification.beginBroadcast()).thenReturn(0);
        Message message = mock(Message.class);
        mAppServiceEventHandler.handleMessage(message);
    }

    /**
     * Method to test handleMessage_broadcastCountNotEmpty.
     */
    @Test
    public void test_handleMessage_broadcastCountNotEmpty() {
        AlexaAppNotification alexaAppNotification = mock(AlexaAppNotification.class);
        when(mAlexaAppNotificationWeakReference.get())
                .thenReturn(alexaAppNotification);
        when(alexaAppNotification.beginBroadcast()).thenReturn(1);
        Whitebox.setInternalState(mMessage, "what",
                -1);
        mAppServiceEventHandler.handleMessage(mMessage);
    }

    /**
     * Method to test handleMessage_throwsException.
     * @throws RemoteException : exception.
     */
    @Test
    public void test_handleMessage_throwsException() throws RemoteException {
        AlexaAppNotification alexaAppNotification = mock(AlexaAppNotification.class);
        when(mAlexaAppNotificationWeakReference.get())
                .thenReturn(alexaAppNotification);
        when(alexaAppNotification.beginBroadcast()).thenReturn(1);
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        when(alexaAppNotification.getBroadcastItem(0))
                .thenReturn(iAlexaAppListener);
        doThrow(RemoteException.class).when(iAlexaAppListener)
                .onOpenAlexaSession();
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlAppNotifications.OPEN_ALEXA_SESSION);
        mAppServiceEventHandler.handleMessage(mMessage);
    }

    /**
     * Method to test handleMessage_openAlexaSession.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_openAlexaSession() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlAppNotifications.OPEN_ALEXA_SESSION);
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        Whitebox.invokeMethod(mAppServiceEventHandler, "handleMessage", mMessage,
                iAlexaAppListener);
        verify(iAlexaAppListener).onOpenAlexaSession();
    }

    /**
     * Method to test handleMessage_onCloseAlexaSession.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onCloseAlexaSession() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlAppNotifications.CLOSE_ALEXA_SESSION);
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        Whitebox.invokeMethod(mAppServiceEventHandler, "handleMessage", mMessage,
                iAlexaAppListener);
        verify(iAlexaAppListener).onCloseAlexaSession();
    }

    /**
     * Method to test handleMessage_onInterruptAlexaSession.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onInterruptAlexaSession() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlAppNotifications.INTERRUPT_ALEXA_SESSION);
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        Whitebox.invokeMethod(mAppServiceEventHandler, "handleMessage", mMessage,
                iAlexaAppListener);
        verify(iAlexaAppListener).onInterruptAlexaSession();
    }

    /**
     * Method to test handleMessage_onPrimaryPhoneChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onPrimaryPhoneChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlAppNotifications.PRIMARY_PHONE_CHANGED);
        String deviceId = "deviceId";
        Whitebox.setInternalState(mMessage, "obj",
                deviceId);
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        Whitebox.invokeMethod(mAppServiceEventHandler, "handleMessage", mMessage,
                iAlexaAppListener);
        verify(iAlexaAppListener).onPrimaryPhoneChanged(deviceId);
    }

    /**
     * Method to test handleMessage_onAudioBufferReady.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onAudioBufferReady() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlAppNotifications.AUDIO_BUFFER_READY);
        SharedMemory sharedMemory = mock(SharedMemory.class);
        Whitebox.setInternalState(mMessage, "obj",
                sharedMemory);
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        Whitebox.invokeMethod(mAppServiceEventHandler, "handleMessage", mMessage,
                iAlexaAppListener);
        verify(iAlexaAppListener).onAudioBufferReady(sharedMemory);
    }

    /**
     * Method to test handleMessage_onSharedMemory.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onSharedMemory() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlAppNotifications.SHARED_MEMORY);
        SharedMemory sharedMemory = mock(SharedMemory.class);
        Whitebox.setInternalState(mMessage, "obj",
                sharedMemory);
        ImageType imageType = PowerMockito.mock(ImageType.class);
        when(mBundle.getParcelable(Constants.ARGUMENT1))
                .thenReturn(imageType);
        when(mBundle.getParcelable(Constants.ARGUMENT2))
                .thenReturn(sharedMemory);
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        Whitebox.invokeMethod(mAppServiceEventHandler, "handleMessage", mMessage,
                iAlexaAppListener);
        verify(iAlexaAppListener).onSharedMemory(imageType, sharedMemory);
    }

    /**
     * Method to test handleMessage_onAudioSourceActionChange.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onAudioSourceActionChange() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlAppNotifications.AUDIO_SOURCE_ACTION_CHANGE);
        int source = AlexaAdapterManager.VOICE;
        Whitebox.setInternalState(mMessage, "arg1",
                source);
        int action = AlexaAdapterManager.ACTION_RESUME;
        Whitebox.setInternalState(mMessage, "arg2",
                action);
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        Whitebox.invokeMethod(mAppServiceEventHandler, "handleMessage", mMessage,
                iAlexaAppListener);
        verify(iAlexaAppListener).onAudioSourceActionChange(source, action);
    }

    /**
     * Method to test handleMessage_onCarPlayConnectionStateChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onCarPlayConnectionStateChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlAppNotifications.CAR_PLAY_CONNECTION_STATE_CHANGED);
        CarPlayConnectionState connectionState = CarPlayConnectionState.CONNECTED;
        String deviceId = "devid";
        when(mBundle.getString(Constants.ARGUMENT1))
                .thenReturn(deviceId);
        when(mBundle.getParcelable(Constants.ARGUMENT2))
                .thenReturn(connectionState);
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        Whitebox.invokeMethod(mAppServiceEventHandler, "handleMessage", mMessage,
                iAlexaAppListener);
        verify(iAlexaAppListener).onCarPlayConnectionStateChanged(deviceId, connectionState);
    }
}