/**
 * @file      ExternalInputKeyServiceHandlerTest.java
 * @brief     This class contains the Junit test case for ExternalInputKeyServiceHandler.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for ExternalInputKeyService.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VehicleConfigManager.class, SiriusxmFactoryResetManager.class, SiriusxmServiceManager.class,
        VCByte.class,ExternalInputKeyServiceHandler.class,
        LogUtility.class,
        ExternalInputKeyServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class ExternalInputKeyServiceHandlerTest {

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceHandler.
     */
    @InjectMocks
    private ExternalInputKeyServiceHandler mExternalInputKeyServiceHandler;

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    @Mock
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the instance of WeakReference for ExternalInputKeyServiceManager.
     */
    @Mock
    private WeakReference<ExternalInputKeyServiceManager> mExternalInputKeyServiceInstance;

    /**
     * Member variable for keeping the instance of Message.
     */
    @Mock
    private Message mMessage;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping array of external input key callback listeners.
     */
    @Mock
    private RemoteCallbackList<ISiriusxmExternalInputKeyCallback> mExternalInputKeyCallbackList;

    /**
     * Member variable for keeping instance of IExternalInputKeyCallback.
     */
    @Mock
    private  ISiriusxmExternalInputKeyCallback  mExternalInputKeyCallback;

    /**
     * @brief Method to set up the handler.
     */
    @Before
    public void setup() {

        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        mExternalInputKeyServiceManager = Mockito.mock(ExternalInputKeyServiceManager.class);
        mExternalInputKeyServiceHandler =  new ExternalInputKeyServiceHandler(mExternalInputKeyServiceManager);
        try {
            Field fieldRadioAudioManager = mExternalInputKeyServiceHandler.getClass().getDeclaredField("mExternalInputKeyService");
            FieldSetter.setField(mExternalInputKeyServiceHandler, fieldRadioAudioManager, mExternalInputKeyServiceInstance);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
        when(mExternalInputKeyServiceInstance.get()).thenReturn(mExternalInputKeyServiceManager);
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(1);
        when(mExternalInputKeyServiceManager.getExternalInputKeyCallbackList()).thenReturn(mExternalInputKeyCallbackList);
        when(mExternalInputKeyCallbackList.getBroadcastItem(anyInt())).thenReturn(mExternalInputKeyCallback);
    }

    /**
     * @brief Method to test broadcast count zero.
     */
    @Test
    public void test_externalInputKeyServiceManagerNull() {
        //mExternalInputKeyServiceManager = null;
        //mExternalInputKeyServiceHandler.handleMessage(mMessage);
        Message mMessage = new Message();
        mMessage.what = SiriusxmConstants.ExtInputKeyAidlNotification.PRESET_ADVANCE_PRESS;
        when(mExternalInputKeyServiceInstance.get()).thenReturn(null);
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, never()).finishBroadcast();
    }


    /**
     * @brief Method to test handlemessage on default condition.
     */
    @Test
    public void test_handleMessageDefault() {
        Message mMessage = new Message();
        mMessage.what = 100;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, atLeastOnce()).finishBroadcast();

    }


    /**
     * @brief Method to test broadcast count zero.
     */
    @Test
    public void test_beginBroadcastZero() {
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(0);
        Message mMessage = new Message();
        mMessage.what = SiriusxmConstants.ExtInputKeyAidlNotification.PRESET_ADVANCE_PRESS;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, atLeastOnce()).finishBroadcast();
    }

    /**
     * @brief Method to test preset advance message.
     */
    @Test
    public void test_PresetAdvance() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = SiriusxmConstants.ExtInputKeyAidlNotification.PRESET_ADVANCE_PRESS;
        mMessage.arg1 = SiriusxmConstants.ONE_VALUE;
        mMessage.obj = SiriusxmConstants.ONE_VALUE;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyCallback,atLeastOnce()).onPresetHardKeyPress(anyInt());
        doThrow(RemoteException.class).when(mExternalInputKeyCallback).onPresetHardKeyPress((int) mMessage.obj);
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        doThrow(IllegalStateException.class).when(mExternalInputKeyCallback).onPresetHardKeyPress((int) mMessage.obj);
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test screen off message.
     */
    @Test
    public void test_ScreenOff() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = SiriusxmConstants.ExtInputKeyAidlNotification.SCREEN_ON_OFF;
        mMessage.obj = true;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyCallback,atLeastOnce()).onScreenOnOFF(anyBoolean());
    }

    /**
     * @brief Method to test screen off message.
     */
    @Test
    public void test_Else() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = SiriusxmConstants.ZERO_VALUE;
        mMessage.obj = true;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
    }



    /**
     * @brief Method called when releasing an object.
     */
    @After
    public void test_releaseObj() {
        mExternalInputKeyServiceHandler = null;
    }
}