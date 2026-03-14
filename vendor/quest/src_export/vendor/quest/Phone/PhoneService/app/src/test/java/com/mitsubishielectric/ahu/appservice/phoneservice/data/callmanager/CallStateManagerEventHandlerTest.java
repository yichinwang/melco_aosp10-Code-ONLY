package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.mockito.Mockito.*;
@RunWith(MockitoJUnitRunner.class)

/**
 * @brief Class used to test CallStateManagerEventHandler
 */
public class CallStateManagerEventHandlerTest {
    /**
     * LogUtility instance
     */
    @Mock
    LogUtility sLogerInstance;
    /**
     * CallStateManagerEventHandler instance
     */
    @InjectMocks
    CallStateManagerEventHandler callStateManagerEventHandler;
    /**
     * RemoteCallbackList instance
     */
    @Mock
    private RemoteCallbackList<INotifyHMI> mRemoteCallbackList;

    /**
     * WeakReference instance
     */
    @Mock
    private WeakReference<CallStateManager> mCallStateManagerWeakReference;

    /**
     * CallStateManager instance
     */
    @Mock
    private CallStateManager mCallStateManager;

    /**
     * Message instance
     */
    @Mock
    Message mMessage = new Message();

    /**
     * Bundle instance
     */
    @Mock
    private Bundle mBundle;

    /**
     * instance of handler
     */
    @Mock
    private Handler mHandler;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test handleMessage.
     */
    @Test
    public void test_handleMessage() {
        mMessage.what = 2;
        callStateManagerEventHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handleMessage with default type value.
     */
    @Test
    public void test_handleMessage_defaultType() {
        callStateManagerEventHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handleMessage with callStateManager null.
     */
    @Test
    public void test_handleMessage_callStateManagerNull() throws NoSuchFieldException, IllegalAccessException {
        Field field = callStateManagerEventHandler.getClass()
                .getDeclaredField("mCallStateManager");
        field.setAccessible(true);
        field.set(callStateManagerEventHandler,mCallStateManagerWeakReference);
        when(mCallStateManagerWeakReference.get()).thenReturn(null);
        callStateManagerEventHandler.handleMessage(mMessage);
    }
}
