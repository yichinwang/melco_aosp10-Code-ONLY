/**
 * @file       MediaSmartKeyboardManagerTest.java
 * @brief      This file contains implementation of MediaSmartKeyboardManager class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata.keyboard;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;


import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.libkeyboard.SmartKeyboard;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.configuration.IMockitoConfiguration;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.annotation.Config;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


/**
 * @brief This class contains impilmetation of for MediaSmartKeyboardManagerTest class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaSmartKeyboardManager.class, Message.class, Arrays.class, LogUtility.class})

public class MediaSmartKeyboardManagerTest {
    /**
     * Variable to store the object of MediaSmartKeyboardManager.
     */
    private MediaSmartKeyboardManager mediaSmartKeyboardManager;

    ServiceConnection mServiceConnection;

    /**
     * Variable to store the object of Context.
     */
    @Mock
    Context mContext;
    private LogUtility logUtility;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(Message.class);
        PowerMockito.mockStatic(Arrays.class);
        MockitoAnnotations.initMocks(this);
        mediaSmartKeyboardManager = MediaSmartKeyboardManager.getInstance();
        mServiceConnection = Whitebox.getInternalState(mediaSmartKeyboardManager, "mServiceConnection");
    }

    /**
     * Method to test onServiceConnected.
     **/
    @Test
    public void test_onServiceConnected() throws Exception {
        mServiceConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * Method to test onServiceDisconnected.
     **/
    @Test
    public void testonServiceDisconnected() throws Exception {
        mServiceConnection.onServiceDisconnected(mock(ComponentName.class));
    }

    /**
     * @breif Method to test connectToService.
     */
    @Test
    public void test_connectToService() {
       mediaSmartKeyboardManager.connectToService(mContext, MediaConstants.ApplicationType.MEDIA_HMI);
    }

    /**
     * @breif Method to test unBindService.
     */
    @Test
    public void test_unBindService() {
        Whitebox.setInternalState(mediaSmartKeyboardManager, "mContext", mock(Context.class));
        Whitebox.setInternalState(mediaSmartKeyboardManager, "mSmartKeyboardBindStatus", true);
        mediaSmartKeyboardManager.unBindService();
    }

    /**
     * Method to test setAbcKeyboard.
     **/
    @Test
    public void test_setAbcKeyboard() throws Exception {
        char availChar[] = new char[]{'a', 'b', 'c', 'd'};
        Message message = mock(Message.class);
        when(Message.obtain(null, SmartKeyboard.MessageId.MSG_SETTING_AVAILABLE_CHARS)).thenReturn(message);
        when(Arrays.toString(availChar)).thenReturn("abcd1");
        mediaSmartKeyboardManager.setAbcKeyboard(availChar, 1);
        when(Arrays.toString(availChar)).thenReturn("abcd");
        mediaSmartKeyboardManager.setAbcKeyboard(availChar, 1);
        Whitebox.setInternalState(mediaSmartKeyboardManager, "mMessenger", mock(Messenger.class));
        mediaSmartKeyboardManager.setAbcKeyboard(availChar, 1);
        Messenger messenger = mock(Messenger.class);
        Whitebox.setInternalState(mediaSmartKeyboardManager, "mMessenger", messenger);
        doThrow(RemoteException.class).when(messenger).send(any());
        mediaSmartKeyboardManager.setAbcKeyboard(availChar, 1);
    }

    /**
     * Method to test setSearchKeyboard.
     **/
    @Test
    public void test_setSearchKeyboard() throws Exception {
        char availChar[] = new char[]{'a', 'b', 'c', 'd'};
        Message message = mock(Message.class);
        when(Message.obtain(null, SmartKeyboard.MessageId.MSG_SETTING_AVAILABLE_CHARS)).thenReturn(message);
        mediaSmartKeyboardManager.setSearchKeyboard(availChar);

        Messenger messenger = mock(Messenger.class);
        Whitebox.setInternalState(mediaSmartKeyboardManager, "mMessenger", messenger);
        doThrow(RemoteException.class).when(messenger).send(any());
        mediaSmartKeyboardManager.setSearchKeyboard(availChar);

    }

}
