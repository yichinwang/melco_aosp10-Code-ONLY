/**
 * @file        AlexaAdapterManagerTest.java
 * Class used to test all test's for alexa adapter manager.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.IBinder;
import android.os.RemoteException;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;

/**
 * Class used to test all test's for alexa adapter manager.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({
        AlexaAdapterManager.class})
public class AlexaAdapterManagerTest {

    /**
     * Variable to store the instance of AlexaAdapterManager.
     */
    @Mock
    private AlexaAdapterManager mInstance;

    /**
     * Variable to store the instance of IAlexaAdapterServiceInterface.
     */
    @Mock
    private IAlexaAdapterServiceInterface mService;

    /**
     * Variable to store the instance of AlexaAppListener.
     */
    @Mock
    private AlexaAppListener mAlexaAppListenerCallback;

    /**
     * Variable to store the instance of AlexaMediaListener.
     */
    @Mock
    private AlexaMediaListener mAlexaMediaListenerCallback;

    /**
     * Variable to store the instance of AlexaPhoneListener.
     */
    @Mock
    private AlexaPhoneListener mAlexaPhoneListenerCallback;

    /**
     * Variable to store the instance of AlexaAdapterManager.
     */
    private AlexaAdapterManager mAlexaAdapterManager;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mAlexaAdapterManager = AlexaAdapterManager.getInstance();
        initFieldData();
    }

    /**
     * Method to test the get instance of current AlexaAdapterManager.
     */
    @Test
    public void test_getInstance() {
        Whitebox.setInternalState(AlexaAdapterManager.class, "sInstance",
                mInstance);
        AlexaAdapterManager result = AlexaAdapterManager.getInstance();
        assertEquals(mInstance, result);
    }

    /**
     * Method to test the get new instance of AlexaAdapterManager.
     */
    @Test
    public void test_getInstance_nullSInstance() {
        Whitebox.setInternalState(AlexaAdapterManager.class, "sInstance",
                (Object) null);
        AlexaAdapterManager result = AlexaAdapterManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test set binder.
     */
    @Test
    public void test_isSetBinder_true() {
        AlexaAdapterManager.setBinder(mock(IBinder.class));
        assertTrue(AlexaAdapterManager.isSetBinder());
    }

    /**
     * Method to test un set binder.
     */
    @Test
    public void test_unsetBinder() {
        AlexaAdapterManager.unsetBinder();
        assertFalse(AlexaAdapterManager.isSetBinder());
    }

    /**
     * Method to test is set binder.
     */
    @Test
    public void test_isSetBinder_serviceBinderState() {
        Whitebox.setInternalState(AlexaAdapterManager.class, "sService",
                mService);
        boolean result = AlexaAdapterManager.isSetBinder();
        assertTrue(result);
    }

    /**
     * Method to test subscribe alexa adapter test appListener.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterListener() throws Exception {
        IAlexaAdapterManagerListener listener = mock(IAlexaAdapterManagerListener.class);
        String packageName = AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME;
        String mediaBrowserServiceClassName = AlexaAdapterManager.ALEXA_APP_BROWSER_CLASS_NAME;
        when(mAlexaAppListenerCallback.isAppListEmpty())
                .thenReturn(true);
        mAlexaAdapterManager.subscribeAlexaAdapterListener(packageName,
                mediaBrowserServiceClassName, listener);
        //verification
        ArgumentCaptor<String> packageNameCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> mediaBrowserServiceCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<AlexaAppListener> alexaAppListener = ArgumentCaptor.forClass(AlexaAppListener.class);
        verify(mService, atMost(1))
                .registerAlexaAppListener(packageNameCaptor.capture(), mediaBrowserServiceCaptor.capture(),
                        alexaAppListener.capture());
        assertEquals(packageName, packageNameCaptor.getValue());
        assertEquals(mediaBrowserServiceClassName, mediaBrowserServiceCaptor.getValue());
        assertNotNull(alexaAppListener);
    }

    /**
     * Method to test subscribe alexa adapter test app Listener empty.
     * @throws Exception : exception.
     */
    @Test
    public void test_registerAlexaAppListener_appListenerNull() throws Exception {
        String packageName = AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME;
        String mediaBrowserServiceClassName = AlexaAdapterManager.ALEXA_APP_BROWSER_CLASS_NAME;
        when(mAlexaAppListenerCallback.isAppListEmpty())
                .thenReturn(true);
        mAlexaAdapterManager.subscribeAlexaAdapterListener(packageName,
                mediaBrowserServiceClassName, null);
        //verification
        verify(mService, never()).registerAlexaAppListener(anyString(), anyString(),
                any());
        verify(mAlexaAppListenerCallback, never()).addAdapterListener(any());
    }

    /**
     * Method to test subscribe alexa adapter test appListener after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterListener_appListenerOnUnbindState() throws Exception {
        unSetBinder();
        String packageName = AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME;
        String mediaBrowserServiceClassName = AlexaAdapterManager.ALEXA_APP_BROWSER_CLASS_NAME;
        when(mAlexaAppListenerCallback.isAppListEmpty())
                .thenReturn(true);
        mAlexaAdapterManager.subscribeAlexaAdapterListener(packageName,
                mediaBrowserServiceClassName, mock(IAlexaAdapterManagerListener.class));
        //verification
        verify(mService, never()).registerAlexaAppListener(anyString(), anyString(),
                any());
    }

    /**
     * Method to test subscribe alexa adapter app listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterListener_withEmptyAppListeners() throws Exception {
        when(mAlexaAppListenerCallback.isAppListEmpty()).thenReturn(true);
        ArgumentCaptor<String> packageNameCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> mediaBrowserServiceCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<AlexaAppListener> alexaAppListener = ArgumentCaptor.forClass(AlexaAppListener.class);
        IAlexaAdapterManagerListener listener = mock(IAlexaAdapterManagerListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterListener(listener);
        //verification
        verify(mService, atMost(1))
                .registerAlexaAppListener(packageNameCaptor.capture(), mediaBrowserServiceCaptor.capture(),
                        alexaAppListener.capture());
        assertEquals(AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME, packageNameCaptor.getValue());
        assertEquals(AlexaAdapterManager.ALEXA_APP_BROWSER_CLASS_NAME, mediaBrowserServiceCaptor.getValue());
        assertNotNull(alexaAppListener.getValue());
    }

    /**
     * Method to test subscribe alexa adapter app listener throws exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterListener_serviceInterfaceThrowsException() throws Exception {
        when(mAlexaAppListenerCallback.isAppListEmpty()).thenReturn(true);
        IAlexaAdapterManagerListener listener = mock(IAlexaAdapterManagerListener.class);
        doThrow(new RemoteException()).when(mService)
                .registerAlexaAppListener(anyString(), anyString(),
                        any(IAlexaAppListener.class));
        mAlexaAdapterManager.subscribeAlexaAdapterListener(listener);
        //verification
        verify(mService, atMost(1)).registerAlexaAppListener(anyString(), anyString(), any());
    }

    /**
     * Method to test subscribe alexa adapter app listener non empty list.
     */
    @Test
    public void test_subscribeAlexaAdapterListener_nonEmptyList() {
        when(mAlexaAppListenerCallback.isAppListEmpty()).thenReturn(false);
        IAlexaAdapterManagerListener listener = mock(IAlexaAdapterManagerListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterListener(listener);
        //verification
        verify(mAlexaAppListenerCallback).addAdapterListener(listener);
    }

    /**
     * Method to test un subscribe alexa adapter listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_unsubscribeAlexaAdapterListener() throws Exception {
        IAlexaAdapterManagerListener mock = mock(IAlexaAdapterManagerListener.class);
        when(mAlexaAppListenerCallback.isAppListEmpty()).thenReturn(true);
        mAlexaAdapterManager.unsubscribeAlexaAdapterListener(mock);
        //verification
        ArgumentCaptor<IAlexaAppListener> listener = ArgumentCaptor.forClass(IAlexaAppListener.class);
        verify(mService, atMost(1)).unRegisterAlexaAppListener(listener.capture());
        assertNotNull(listener.getValue());
    }

    /**
     * Method to test unSubscribe alexa adapter listener after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_unsubscribeAlexaAdapterListener_afterOnUnbindState() throws Exception {
        unSetBinder();
        IAlexaAdapterManagerListener mock = mock(IAlexaAdapterManagerListener.class);
        when(mAlexaAppListenerCallback.isAppListEmpty()).thenReturn(true);
        mAlexaAdapterManager.unsubscribeAlexaAdapterListener(mock);
        //verification
        verify(mService, never()).unRegisterAlexaAppListener(any());
    }

    /**
     * Method to test unSubscribe alexa adapter listener exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_unsubscribeAlexaAdapterListener_serviceInterfaceThrowsException() throws Exception {
        IAlexaAdapterManagerListener mock = mock(IAlexaAdapterManagerListener.class);
        when(mAlexaAppListenerCallback.isAppListEmpty()).thenReturn(true);
        doThrow(new RemoteException()).when(mService).unRegisterAlexaAppListener(any());
        mAlexaAdapterManager.unsubscribeAlexaAdapterListener(mock);
        //verification
        ArgumentCaptor<IAlexaAppListener> listener
                = ArgumentCaptor.forClass(IAlexaAppListener.class);
        verify(mService, atMost(1)).unRegisterAlexaAppListener(listener.capture());
        assertNotNull(listener.getValue());
    }

    /**
     * Method to test subscribe alexa adapter media listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterMediaListener() throws Exception {
        when(mAlexaMediaListenerCallback.isMediaListEmpty()).thenReturn(true);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterMediaListener(listener);
        //verification
        ArgumentCaptor<String> packageNameCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<IAlexaMediaListener> alexaMediaListener = ArgumentCaptor.forClass(IAlexaMediaListener.class);
        verify(mService, atMost(1)).registerAlexaMediaListener(packageNameCaptor.capture(),
                alexaMediaListener.capture());
        assertEquals(AlexaAdapterManager.MEDIA_APP_PACKAGE_NAME, packageNameCaptor.getValue());
        assertNotNull(alexaMediaListener.getValue());
    }

    /**
     * Method to test subscribe alexa adapter media listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterMediaListener_nullMediaListener() throws Exception {
        when(mAlexaMediaListenerCallback.isMediaListEmpty()).thenReturn(true);
        mAlexaAdapterManager.subscribeAlexaAdapterMediaListener(null);
        //verification
        verify(mService, never()).registerAlexaMediaListener(any(),
                any());
        verify(mAlexaAppListenerCallback, never()).addAdapterListener(any());
    }

    /**
     * Method to test subscribe alexa adapter media listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterMediaListener_afterOnUnbind() throws Exception {
        unSetBinder();
        when(mAlexaMediaListenerCallback.isMediaListEmpty()).thenReturn(true);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterMediaListener(listener);
        //verification
        verify(mService, never()).registerAlexaMediaListener(anyString(),
                any());
    }

    /**
     * Method to test subscribe alexa adapter test media app listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterMediaListener_emptyMediaListener() throws Exception {
        when(mAlexaMediaListenerCallback.isMediaListEmpty()).thenReturn(true);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        String packageName = "packageName";
        mAlexaAdapterManager.subscribeAlexaAdapterMediaListener(packageName, listener);
        //verification
        ArgumentCaptor<String> packageNameCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<IAlexaMediaListener> alexaMediaListener = ArgumentCaptor.forClass(IAlexaMediaListener.class);
        verify(mService, atMost(1)).registerAlexaMediaListener(packageNameCaptor.capture(),
                alexaMediaListener.capture());
        assertEquals(packageName, packageNameCaptor.getValue());
        assertNotNull(alexaMediaListener.getValue());
    }

    /**
     * Method to test subscribe alexa adapter test media app listener exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterMediaListener_serviceInterfaceThrowsException() throws Exception {
        when(mAlexaMediaListenerCallback.isMediaListEmpty()).thenReturn(true);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        String packageName = "packageName";
        doThrow(new RemoteException()).when(mService).registerAlexaMediaListener(anyString(), any());
        mAlexaAdapterManager.subscribeAlexaAdapterMediaListener(packageName, listener);
        //verification
        ArgumentCaptor<String> packageNameCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<IAlexaMediaListener> alexaMediaListener = ArgumentCaptor.forClass(IAlexaMediaListener.class);
        verify(mService, atMost(1)).registerAlexaMediaListener(packageNameCaptor.capture(),
                alexaMediaListener.capture());
        assertEquals(packageName, packageNameCaptor.getValue());
        assertNotNull(alexaMediaListener.getValue());
    }

    /**
     * Method to test un subscribe alexa adapter media listener exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_unsubscribeAlexaAdapterMediaListener_serviceInterfaceThrowsException() throws Exception {
        when(mAlexaMediaListenerCallback.isMediaListEmpty()).thenReturn(true);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        doThrow(new RemoteException()).when(mService).unRegisterAlexaMediaListener(any());
        mAlexaAdapterManager.unsubscribeAlexaAdapterMediaListener(listener);
        //verification
        ArgumentCaptor<IAlexaMediaListener> argumentCaptor
                = ArgumentCaptor.forClass(IAlexaMediaListener.class);
        verify(mService, atMost(1)).unRegisterAlexaMediaListener(argumentCaptor.capture());
        assertNotNull(argumentCaptor.getValue());
    }

    /**
     * Method to test un subscribe alexa adapter media listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_unsubscribeAlexaAdapterMediaListener_emptyMediaListener() throws Exception {
        when(mAlexaMediaListenerCallback.isMediaListEmpty()).thenReturn(true);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaAdapterManager.unsubscribeAlexaAdapterMediaListener(listener);
        //verification
        ArgumentCaptor<IAlexaMediaListener> argumentCaptor
                = ArgumentCaptor.forClass(IAlexaMediaListener.class);
        verify(mService, atMost(1)).unRegisterAlexaMediaListener(argumentCaptor.capture());
        assertNotNull(argumentCaptor.getValue());
    }

    /**
     * Method to test un subscribe alexa adapter media listener after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_unsubscribeAlexaAdapterMediaListener_afterUnsetBinder() throws Exception {
        unSetBinder();
        when(mAlexaMediaListenerCallback.isMediaListEmpty()).thenReturn(true);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaAdapterManager.unsubscribeAlexaAdapterMediaListener(listener);
        //verification
        verify(mService, never()).unRegisterAlexaMediaListener(any());
    }

    /**
     * Method to test subscribe alexa adapter test phone app listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterPhoneListener_emptyPhoneListener() throws Exception {
        when(mAlexaPhoneListenerCallback.isPhoneListEmpty()).thenReturn(true);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterPhoneListener(listener);
        //verification
        ArgumentCaptor<IAlexaPhoneListener> alexaMediaListener = ArgumentCaptor.forClass(IAlexaPhoneListener.class);
        verify(mService, atMost(1)).registerAlexaPhoneListener(alexaMediaListener.capture());
        assertNotNull(alexaMediaListener.getValue());
    }

    /**
     * Method to test subscribe alexa adapter test phone app listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterPhoneListener_nullPhoneListener() throws Exception {
        when(mAlexaPhoneListenerCallback.isPhoneListEmpty()).thenReturn(true);
        mAlexaAdapterManager.subscribeAlexaAdapterPhoneListener(null);
        //verification
        verify(mService, never()).registerAlexaPhoneListener(any());
    }

    /**
     * Method to test subscribe alexa adapter test phone app listener exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterPhoneListener_serviceInterfaceThrowsException() throws Exception {
        when(mAlexaPhoneListenerCallback.isPhoneListEmpty()).thenReturn(true);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        doThrow(new RemoteException()).when(mService).registerAlexaPhoneListener(any());
        mAlexaAdapterManager.subscribeAlexaAdapterPhoneListener(listener);
        //verification
        ArgumentCaptor<IAlexaPhoneListener> alexaMediaListener = ArgumentCaptor.forClass(IAlexaPhoneListener.class);
        verify(mService, atMost(1)).registerAlexaPhoneListener(alexaMediaListener.capture());
        assertNotNull(alexaMediaListener.getValue());
    }

    /**
     * Method to test un subscribe alexa adapter phone listener exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_unsubscribeAlexaAdapterPhoneListener_serviceInterfaceThrowsException() throws Exception {
        when(mAlexaPhoneListenerCallback.isPhoneListEmpty()).thenReturn(true);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        doThrow(new RemoteException()).when(mService).unRegisterAlexaPhoneListener(any());
        mAlexaAdapterManager.unsubscribeAlexaAdapterPhoneListener(listener);
        //verification
        ArgumentCaptor<IAlexaPhoneListener> argumentCaptor
                = ArgumentCaptor.forClass(IAlexaPhoneListener.class);
        verify(mService, atMost(1)).unRegisterAlexaPhoneListener(argumentCaptor.capture());
        assertNotNull(argumentCaptor.getValue());
    }

    /**
     * Method to test un subscribe alexa adapter phone listener.
     * @throws Exception : exception.
     */
    @Test
    public void test_unsubscribeAlexaAdapterPhoneListener() throws Exception {
        when(mAlexaPhoneListenerCallback.isPhoneListEmpty()).thenReturn(true);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        mAlexaAdapterManager.unsubscribeAlexaAdapterPhoneListener(listener);
        //verification
        ArgumentCaptor<IAlexaPhoneListener> argumentCaptor
                = ArgumentCaptor.forClass(IAlexaPhoneListener.class);
        verify(mService, atMost(1)).unRegisterAlexaPhoneListener(argumentCaptor.capture());
        assertNotNull(argumentCaptor);
    }

    /**
     * Method to test request auth state.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestAuthState() throws Exception {
        mAlexaAdapterManager.requestAuthState();
        verify(mService, atMost(1)).requestAuthState();
    }

    /**
     * Method to test request auth state after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestAuthState_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.requestAuthState();
        verify(mService, never()).requestAuthState();
    }

    /**
     * Method to test request auth state exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestAuthState_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).requestAuthState();
        mAlexaAdapterManager.requestAuthState();
        verify(mService, atMost(1)).requestAuthState();
    }

    /**
     * Method to test change audio source.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeAudioSource() throws Exception {
        mAlexaAdapterManager.changeAudioSource();
        verify(mService, atMost(1)).changeAudioSource();
    }

    /**
     * Method to test change audio source after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeAudioSource_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.changeAudioSource();
        verify(mService, never()).changeAudioSource();
    }

    /**
     * Method to test change audio source exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeAudioSource_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).changeAudioSource();
        mAlexaAdapterManager.changeAudioSource();
        verify(mService, atMost(1)).changeAudioSource();
    }

    /**
     * Method to test to force change audio source.
     * @throws Exception : exception.
     */
    @Test
    public void test_forceChangeAudioSource() throws Exception {
        mAlexaAdapterManager.forceChangeAudioSource();
        verify(mService, atMost(1)).forceChangeAudioSource();
    }

    /**
     * Method to test to force change audio source after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_forceChangeAudioSource_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.forceChangeAudioSource();
        verify(mService, never()).forceChangeAudioSource();
    }

    /**
     * Method to test to force change audio source exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_forceChangeAudioSource_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).forceChangeAudioSource();
        mAlexaAdapterManager.forceChangeAudioSource();
        verify(mService, atMost(1)).forceChangeAudioSource();
    }

    /**
     * Method to test change shuffle mode.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeShuffleMode() throws Exception {
        mAlexaAdapterManager.changeShuffleMode(true);
        verify(mService, atMost(1)).changeShuffleMode(true);
    }

    /**
     * Method to test change shuffle mode after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeShuffleMode_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.changeShuffleMode(true);
        verify(mService, never()).changeShuffleMode(true);
    }

    /**
     * Method to test change shuffle mode exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeShuffleMode_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).changeShuffleMode(true);
        mAlexaAdapterManager.changeShuffleMode(true);
        verify(mService, atMost(1)).changeShuffleMode(true);
    }

    /**
     * Method to test change loop mode.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeLoopMode() throws Exception {
        mAlexaAdapterManager.changeLoopMode(true);
        verify(mService, atMost(1)).changeLoopMode(true);
    }

    /**
     * Method to test change loop mode unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeLoopMode_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.changeLoopMode(true);
        verify(mService, never()).changeLoopMode(true);
    }

    /**
     * Method to test change loop mode exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeLoopMode_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).changeLoopMode(true);
        mAlexaAdapterManager.changeLoopMode(true);
        verify(mService, atMost(1)).changeLoopMode(true);
    }

    /**
     * Method to test change thumb up state.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeThumbUpState() throws Exception {
        mAlexaAdapterManager.changeThumbUpState(true);
        verify(mService, atMost(1)).changeThumbUpState(true);
    }

    /**
     * Method to test change thumb up state.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeThumbUpState_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.changeThumbUpState(true);
        verify(mService, never()).changeThumbUpState(true);
    }

    /**
     * Method to test change thumb up state exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeThumbUpState_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).changeThumbUpState(true);
        mAlexaAdapterManager.changeThumbUpState(true);
        verify(mService, atMost(1)).changeThumbUpState(true);
    }

    /**
     * Method to test change thumb down state.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeThumbDownState() throws Exception {
        mAlexaAdapterManager.changeThumbDownState(true);
        verify(mService, atMost(1)).changeThumbDownState(true);
    }

    /**
     * Method to test change thumb down state un bind.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeThumbDownState_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.changeThumbDownState(true);
        verify(mService, never()).changeThumbDownState(true);
    }

    /**
     * Method to test change thumb down state exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_changeThumbDownState_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).changeThumbDownState(true);
        mAlexaAdapterManager.changeThumbDownState(true);
        verify(mService, atMost(1)).changeThumbDownState(true);
    }

    /**
     * Method to test play next.
     * @throws Exception : exception.
     */
    @Test
    public void test_playNext() throws Exception {
        mAlexaAdapterManager.playNext();
        verify(mService, atMost(1)).playNext();
    }

    /**
     * Method to test play next after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_playNext_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.playNext();
        verify(mService, never()).playNext();
    }

    /**
     * Method to test play next exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_playNext_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).playNext();
        mAlexaAdapterManager.playNext();
        verify(mService, atMost(1)).playNext();
    }

    /**
     * Method to test play previous.
     * @throws Exception : exception.
     */
    @Test
    public void test_playPrevious() throws Exception {
        mAlexaAdapterManager.playPrevious();
        verify(mService, atMost(1)).playPrevious();
    }

    /**
     * Method to test play previous after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_playPrevious_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.playPrevious();
        verify(mService, never()).playPrevious();
    }

    /**
     * Method to test play previous exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_playPrevious_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).playPrevious();
        mAlexaAdapterManager.playPrevious();
        verify(mService, atMost(1)).playPrevious();
    }

    /**
     * Method to test play.
     * @throws Exception : exception.
     */
    @Test
    public void test_play() throws Exception {
        mAlexaAdapterManager.play();
        verify(mService, atMost(1)).play();
    }

    /**
     * Method to test play after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_play_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.play();
        verify(mService, never()).play();
    }

    /**
     * Method to test play exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_play_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).play();
        mAlexaAdapterManager.play();
        verify(mService, atMost(1)).play();
    }

    /**
     * Method to test pause.
     * @throws Exception : exception.
     */
    @Test
    public void test_pause() throws Exception {
        mAlexaAdapterManager.pause();
        verify(mService, atMost(1)).pause();
    }

    /**
     * Method to test pause after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_pause_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.pause();
        verify(mService, never()).pause();
    }

    /**
     * Method to test pause exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_pause_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).pause();
        mAlexaAdapterManager.pause();
        verify(mService, atMost(1)).pause();
    }

    /**
     * Method to test update playback controller exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_updatePlaybackController_serviceInterfaceThrowsException() throws Exception {
        ArrayList<Controller> controllers = new ArrayList<>();
        controllers.add(new Controller(ControlType.LOOP, true, true));
        mAlexaAdapterManager.updatePlaybackController(controllers);
        verify(mService, atMost(1)).updatePlaybackController(controllers);
    }

    /**
     * Method to test update playback controller.
     * @throws Exception : exception.
     */
    @Test
    public void test_updatePlaybackController() throws Exception {
        ArrayList<Controller> controllers = new ArrayList<>();
        controllers.add(new Controller(ControlType.LOOP, true, true));
        doThrow(new RemoteException()).when(mService).updatePlaybackController(controllers);
        mAlexaAdapterManager.updatePlaybackController(controllers);
        verify(mService, atMost(1)).updatePlaybackController(controllers);
    }

    /**
     * Method to test update playback controller after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_updatePlaybackController_afterUnsetBinder() throws Exception {
        unSetBinder();
        ArrayList<Controller> controllers = new ArrayList<>();
        controllers.add(new Controller(ControlType.LOOP, true, true));
        doThrow(new RemoteException()).when(mService).updatePlaybackController(controllers);
        mAlexaAdapterManager.updatePlaybackController(controllers);
        verify(mService, never()).updatePlaybackController(controllers);
    }

    /**
     * Method to test request audio source.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestAudioSource() throws Exception {
        mAlexaAdapterManager.requestAudioSource(0);
        verify(mService, atMost(1)).requestAudioSource(0);
    }

    /**
     * Method to test request audio source after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestAudioSource_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.requestAudioSource(0);
        verify(mService, never()).requestAudioSource(0);
    }

    /**
     * Method to test request audio source exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestAudioSource_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).requestAudioSource(0);
        mAlexaAdapterManager.requestAudioSource(0);
        verify(mService, atMost(1)).requestAudioSource(0);
    }

    /**
     * Method to test abandon alexa session.
     * @throws Exception : exception.
     */
    @Test
    public void test_abandonAlexaSession() throws Exception {
        mAlexaAdapterManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        verify(mService, atMost(1)).abandonAudioSource(AlexaAdapterManager.VOICE);
    }

    /**
     * Method to test abandon alexa session after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_abandonAlexaSession_session_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        verify(mService, never()).abandonAudioSource(AlexaAdapterManager.VOICE);
    }

    /**
     * Method to test abandon alexa session exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_abandonAlexaSession_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).abandonAudioSource(AlexaAdapterManager.VOICE);
        mAlexaAdapterManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        verify(mService, atMost(1)).abandonAudioSource(AlexaAdapterManager.VOICE);
    }

    /**
     * Method to test interrupt alexa session.
     * @throws Exception : exception.
     */
    @Test
    public void test_interruptAlexaSession() throws Exception {
        mAlexaAdapterManager.interruptAlexaSession();
        verify(mService, atMost(1)).interruptAlexaSession();
    }

    /**
     * Method to test interrupt alexa session after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_interruptAlexaSession_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.interruptAlexaSession();
        verify(mService, never()).interruptAlexaSession();
    }

    /**
     * Method to test interrupt alexa session exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_interruptAlexaSession_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).interruptAlexaSession();
        mAlexaAdapterManager.interruptAlexaSession();
        verify(mService, atMost(1)).interruptAlexaSession();
    }

    /**
     * Method to test close alexa session.
     * @throws Exception : exception.
     */
    @Test
    public void test_closeAlexaSession() throws Exception {
        mAlexaAdapterManager.closeAlexaSession();
        verify(mService, atMost(1)).closeAlexaSession();
    }

    /**
     * Method to test close alexa session after unbind.
     * @throws Exception : exception.
     */
    @Test
    public void test_closeAlexaSession_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.closeAlexaSession();
        verify(mService, never()).closeAlexaSession();
    }

    /**
     * Method to test close alexa session exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_closeAlexaSession_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).closeAlexaSession();
        mAlexaAdapterManager.closeAlexaSession();
        verify(mService, atMost(1)).closeAlexaSession();
    }

    /**
     * Method to test request metadata.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestMetadata() throws Exception {
        mAlexaAdapterManager.requestMetadata();
        verify(mService, atMost(1)).requestMetadata();
    }

    /**
     * Method to test request metadata.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestMetadata_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.requestMetadata();
        verify(mService, never()).requestMetadata();
    }

    /**
     * Method to test request metadata exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestMetadata_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).requestMetadata();
        mAlexaAdapterManager.requestMetadata();
        verify(mService, atMost(1)).requestMetadata();
    }

    /**
     * Method to test request playback state.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestPlaybackState() throws Exception {
        mAlexaAdapterManager.requestPlaybackState();
        verify(mService, atMost(1)).requestPlaybackState();
    }

    /**
     * Method to test request playback state.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestPlaybackState_afterUnsetBinder() throws Exception {
        unSetBinder();
        mAlexaAdapterManager.requestPlaybackState();
        verify(mService, never()).requestPlaybackState();
    }

    /**
     * Method to test request playback state exception.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestPlaybackState_serviceInterfaceThrowsException() throws Exception {
        doThrow(new RemoteException()).when(mService).requestPlaybackState();
        mAlexaAdapterManager.requestPlaybackState();
        verify(mService, atMost(1)).requestPlaybackState();
    }

    /**
     * Method to test subscribeAlexaAdapterPhoneListener serviceInterfaceNull.
     * @throws Exception : exception.
     */
    @Test
    public void test_subscribeAlexaAdapterPhoneListener_serviceInterfaceNull() throws Exception {
        Whitebox.setInternalState(AlexaAdapterManager.class, "sService", (Object) null);
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaPhoneListenerCallback",
                mAlexaPhoneListenerCallback);
        when(mAlexaPhoneListenerCallback.isPhoneListEmpty()).thenReturn(true);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterPhoneListener(listener);
        verify(mService, never()).registerAlexaPhoneListener(any());
    }

    /**
     * Method to test unsubscribeAlexaAdapterListener alexaAppListenerCallbackNull.
     */
    @Test
    public void test_unsubscribeAlexaAdapterListener_alexaAppListenerCallbackNull() throws RemoteException {
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaAppListenerCallback",
                (Object) null);
        IAlexaAdapterManagerListener listener = mock(IAlexaAdapterManagerListener.class);
        mAlexaAdapterManager.unsubscribeAlexaAdapterListener(listener);
        verify(mService, never()).unRegisterAlexaAppListener(any());
    }

    /**
     * Method to test subscribeAlexaAdapterMediaListener alexaAdapterMediaListenerEmpty.
     */
    @Test
    public void test_subscribeAlexaAdapterMediaListener_alexaAdapterMediaListenerEmpty() throws RemoteException {
        when(mAlexaMediaListenerCallback.isMediaListEmpty())
                .thenReturn(true);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterMediaListener(listener);
        verify(mService).registerAlexaMediaListener(anyString(), any());
    }

    /**
     * Method to test subscribeAlexaAdapterMediaListener alexaAdapterMediaListenerNull.
     */
    @Test
    public void test_subscribeAlexaAdapterMediaListener_alexaAdapterMediaListenerNull() throws RemoteException {
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaMediaListenerCallback",
                (Object) null);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterMediaListener(listener);
        verify(mService).registerAlexaMediaListener(anyString(), any());
    }

    /**
     * Method to test subscribeAlexaAdapterMediaListener alexaAdapterMediaListenerNotEmpty.
     */
    @Test
    public void test_subscribeAlexaAdapterMediaListener_alexaAdapterMediaListenerNotEmpty() throws RemoteException {
        when(mAlexaMediaListenerCallback.isMediaListEmpty())
                .thenReturn(false);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterMediaListener(listener);
        verify(mService, never()).registerAlexaMediaListener(anyString(), any());
    }

    /**
     * Method to test subscribeAlexaAdapterPhoneListener alexaAdapterPhoneListenerNotEmpty.
     */
    @Test
    public void test_subscribeAlexaAdapterPhoneListener_alexaAdapterPhoneListenerNotEmpty() throws RemoteException {
        when(mAlexaPhoneListenerCallback.isPhoneListEmpty())
                .thenReturn(false);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterPhoneListener(listener);
        verify(mService, never()).registerAlexaPhoneListener(any());
    }

    /**
     * Method to test unsubscribeAlexaAdapterMediaListener alexaMediaListenerCallbackNull.
     */
    @Test
    public void test_unsubscribeAlexaAdapterMediaListener_alexaMediaListenerCallbackNull() throws RemoteException {
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaMediaListenerCallback",
                (Object) null);
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaAdapterManager.unsubscribeAlexaAdapterMediaListener(listener);
        verify(mService, never()).unRegisterAlexaMediaListener(any());
    }

    /**
     * Method to test unsubscribeAlexaAdapterPhoneListener alexaPhoneListenerNull.
     */
    @Test
    public void test_unsubscribeAlexaAdapterPhoneListener_alexaPhoneListenerNull() throws RemoteException {
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaPhoneListenerCallback",
                (Object) null);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        mAlexaAdapterManager.unsubscribeAlexaAdapterPhoneListener(listener);
        verify(mService, never()).unRegisterAlexaPhoneListener(any());
    }

    /**
     * Method to test unsubscribeAlexaAdapterPhoneListener phoneListenerNotEmpty.
     */
    @Test
    public void test_unsubscribeAlexaAdapterPhoneListener_phoneListenerNotEmpty() throws RemoteException {
        when(mAlexaPhoneListenerCallback.isPhoneListEmpty())
                .thenReturn(false);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        mAlexaAdapterManager.unsubscribeAlexaAdapterPhoneListener(listener);
        verify(mService, never()).unRegisterAlexaPhoneListener(any());
    }

    /**
     * Method to test getStartedButtonActivated.
     */
    @Test
    public void test_getStartedButtonActivated() throws RemoteException {
        mAlexaAdapterManager.getStartedButtonActivated();
        verify(mService).getStartedButtonActivated();
    }

    /**
     * Method to test getStartedButtonActivated.
     */
    @Test
    public void test_getStartedButtonActivated_throwsException() throws RemoteException {
        doThrow(new RemoteException()).when(mService).getStartedButtonActivated();
        mAlexaAdapterManager.getStartedButtonActivated();
        verify(mService).getStartedButtonActivated();
    }

    /**
     * Method to test getStartedButtonActivated.
     */
    @Test
    public void test_getStartedButtonActivated_sServiceNull() throws RemoteException {
        Whitebox.setInternalState(AlexaAdapterManager.class, "sService", (Object) null);
        mAlexaAdapterManager.getStartedButtonActivated();
        verify(mService, never()).getStartedButtonActivated();
    }

    /**
     * Method to test alexaButtonActivated.
     */
    @Test
    public void test_alexaButtonActivated() throws RemoteException {
        mAlexaAdapterManager.alexaButtonActivated();
        verify(mService).alexaButtonActivated();
    }

    /**
     * Method to test alexaButtonActivated.
     */
    @Test
    public void test_alexaButtonActivated_throwsException() throws RemoteException {
        doThrow(new RemoteException()).when(mService).alexaButtonActivated();
        mAlexaAdapterManager.alexaButtonActivated();
        verify(mService).alexaButtonActivated();
    }

    /**
     * Method to test alexaButtonActivated.
     */
    @Test
    public void test_alexaButtonActivated_sServiceNull() throws RemoteException {
        Whitebox.setInternalState(AlexaAdapterManager.class, "sService", (Object) null);
        mAlexaAdapterManager.alexaButtonActivated();
        verify(mService, never()).alexaButtonActivated();
    }

    /**
     * Method to test setDisplayCardStatus.
     */
    @Test
    public void test_setDisplayCardStatus() throws RemoteException {
        mAlexaAdapterManager.setDisplayCardStatus(false);
        verify(mService).setDisplayCardStatus(false);
    }

    /**
     * Method to test setDisplayCardStatus throwsException.
     */
    @Test
    public void test_setDisplayCardStatus_throwsException() throws RemoteException {
        doThrow(new RemoteException()).when(mService).setDisplayCardStatus(false);
        mAlexaAdapterManager.setDisplayCardStatus(false);
        verify(mService).setDisplayCardStatus(false);
    }

    /**
     * Method to test setDisplayCardStatus sServiceNull.
     */
    @Test
    public void test_setDisplayCardStatus_sServiceNull() throws RemoteException {
        Whitebox.setInternalState(AlexaAdapterManager.class, "sService", (Object) null);
        IAlexaAdapterScreenListener listener = mock(IAlexaAdapterScreenListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterScreenListener(listener);
        verify(mService, never()).subscribeAlexaAdapterScreenListener(listener);
    }

    /**
     * Method to test subscribeAlexaAdapterScreenListener.
     */
    @Test
    public void test_subscribeAlexaAdapterScreenListener() throws RemoteException {
        IAlexaAdapterScreenListener listener = mock(IAlexaAdapterScreenListener.class);
        mAlexaAdapterManager.subscribeAlexaAdapterScreenListener(listener);
        verify(mService).subscribeAlexaAdapterScreenListener(listener);
    }

    /**
     * Method to test subscribeAlexaAdapterScreenListener throwsException.
     */
    @Test
    public void test_subscribeAlexaAdapterScreenListener_throwsException() throws RemoteException {
        IAlexaAdapterScreenListener listener = mock(IAlexaAdapterScreenListener.class);
        doThrow(new RemoteException()).when(mService).subscribeAlexaAdapterScreenListener(listener);
        mAlexaAdapterManager.subscribeAlexaAdapterScreenListener(listener);
        verify(mService).subscribeAlexaAdapterScreenListener(listener);
    }

    /**
     * Method to test subscribeAlexaAdapterScreenListener sServiceNull.
     */
    @Test
    public void test_subscribeAlexaAdapterScreenListener_sServiceNull() throws RemoteException {
        Whitebox.setInternalState(AlexaAdapterManager.class, "sService", (Object) null);
        mAlexaAdapterManager.setDisplayCardStatus(false);
        verify(mService, never()).setDisplayCardStatus(false);
    }

    /**
     * Method will called after executing all the alexa adapter manager tests.
     */
    @After
    public void after() {
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaAppListenerCallback",
                (Object) null);
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaMediaListenerCallback",
                (Object) null);
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaPhoneListenerCallback",
                (Object) null);
        Whitebox.setInternalState(AlexaAdapterManager.class, "sService",
                (Object) null);
        Whitebox.setInternalState(AlexaAdapterManager.class, "sInstance",
                (Object) null);
        mAlexaAdapterManager = null;
    }

    private void initFieldData() {
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaAppListenerCallback",
                mAlexaAppListenerCallback);
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaMediaListenerCallback",
                mAlexaMediaListenerCallback);
        Whitebox.setInternalState(mAlexaAdapterManager, "mAlexaPhoneListenerCallback",
                mAlexaPhoneListenerCallback);
        Whitebox.setInternalState(AlexaAdapterManager.class, "sService",
                mService);
    }

    /**
     * Method to set the service unbind.
     */
    private void unSetBinder() {
        AlexaAdapterManager.unsetBinder();
    }
}
