/**
 * @file      RadioDiagEngModeHandlerTest.java
 * @brief     This class contains the Junit test case for RadioDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Junit Test class for RadioDiagEngModeHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        IRadioServiceDiagCallback.class,
        RadioServiceManager.class,
RadioDiagEngModeHandler.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioDiagEngModeHandlerTest {

    /**
     * Member variable for keeping the instance of RadioDiagEngModeHandler.
     */
    private RadioDiagEngModeHandler mRadioDiagEngModeHandler;

    /**
     * Member variable for keeping the instance of RadioServiceManager
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of WeakReference for RadioServiceManager
     */
    @Mock
    private WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Member variable for keeping the instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<IRadioServiceDiagCallback> mRadioServiceDiagCallbackList;

    /**
     * Member variable for keeping the instance of IRadioServiceDiagCallback.
     */
    @Mock
    private IRadioServiceDiagCallback mRadioServiceDiagCallback;

    /**
     * Variable to store LogUtility instance.
     */

    private LogUtility mLogUtility;

    /**
     * @brief Method to set up the handler
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = mock(RadioServiceManager.class);
        mRadioDiagEngModeHandler = new RadioDiagEngModeHandler(mRadioServiceManager);
        try {
            Field fieldLogUtility = mRadioDiagEngModeHandler.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioDiagEngModeHandler, fieldLogUtility, mLogUtility);

            Field fieldRadioAudioManager = mRadioDiagEngModeHandler.getClass().getDeclaredField("mRadioServiceInstance");
            FieldSetter.setField(mRadioDiagEngModeHandler, fieldRadioAudioManager, mRadioServiceInstance);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        PowerMockito.mockStatic(RadioServiceManager.class);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);
        when(mRadioServiceInstance.get()).thenReturn(mRadioServiceManager);
        when(mRadioServiceManager.beginDiagEngBroadcast()).thenReturn(1);
        when(mRadioServiceManager.getDiagCallbackList()).thenReturn(mRadioServiceDiagCallbackList);
        when(mRadioServiceDiagCallbackList.getBroadcastItem(0)).thenReturn(mRadioServiceDiagCallback);
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_radioServiceManagerNull() {
        mRadioServiceManager = null;
        Message mMessage =  new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_START;
        mMessage.obj = 1;
        mRadioDiagEngModeHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_beginBroadcastZero() {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_START;
        mMessage.obj = 1;
        when(mRadioServiceManager.beginDiagEngBroadcast()).thenReturn(0);
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishDiagEngBroadcast();
    }

    /**
     * @brief Method to test handlemessage on onModeStart.
     */
    @Test
    public void test_handleMessageOnModeStart() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_START;
        mMessage.obj = 1;
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceDiagCallback, atLeastOnce()).onModeStart(anyInt());
        doThrow(RemoteException.class).when(mRadioServiceDiagCallback).onModeStart((int) mMessage.obj);
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        doThrow(IllegalStateException.class).when(mRadioServiceDiagCallback).onModeStart((int) mMessage.obj);
        mRadioDiagEngModeHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handlemessage on onModeEnd.
     */
    @Test
    public void test_handleMessageOnModeEnd() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_END;
        mMessage.obj = 1;
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceDiagCallback, atLeastOnce()).onModeEnd(anyInt());
    }

    /**
     * @brief Method to test handlemessage on onDiagRequestResult.
     */
    @Test
    public void test_handleMessageOnDiagRequestResult() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_REQUEST_RESULT;
        mMessage.obj = 1;
        mMessage.arg1 = 1;
        mMessage.arg2 = 1;
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceDiagCallback, atLeastOnce()).onDiagRequestResult(anyInt(), anyInt());
    }

    /**
     * @brief Method to test handlemessage on onTuneComplete.
     */
    @Test
    public void test_handleMessageOnTuneComplete() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_TUNE_COMPLETE;
        mMessage.obj = new StationInfoForDiag();
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceDiagCallback, atLeastOnce()).onTuneComplete(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test handlemessage on onStepComplete.
     */
    @Test
    public void test_handleMessageOnStepComplete() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_STEP_COMPLETE;
        mMessage.obj = new StationInfoForDiag();
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceDiagCallback, atLeastOnce()).onStepComplete(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test handlemessage on onSeekComplete.
     */
    @Test
    public void test_handleMessageOnSeekComplete() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_SEEK_COMPLETE;
        mMessage.arg1 = 1;
        mMessage.obj = new StationInfoForDiag();
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceDiagCallback, atLeastOnce()).onSeekComplete(anyInt(), any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test handlemessage on onChangeBandComplete.
     */
    @Test
    public void test_handleMessageOnChangeBandComplete() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_CHANGE_BAND;
        mMessage.obj = new StationInfoForDiag();
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceDiagCallback, atLeastOnce()).onChangeBandComplete(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test handlemessage on onChangeBandComplete.
     */
    @Test
    public void test_handleMessageonReadDevice() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_READ_DEVICE;
        mMessage.obj = "Hi";
        mMessage.arg1 = 1;
        mMessage.arg2 = 1;
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceDiagCallback, atLeastOnce()).onReadDevice(anyInt(), anyInt(), anyString());
    }

    /**
     * @brief Method to test handlemessage on default.
     */
    @Test
    public void test_handleMessageDefault() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = 101;
        mMessage.obj = "Hi";
        mMessage.arg1 = 1;
        mMessage.arg2 = 1;
        mRadioDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishDiagEngBroadcast();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mRadioDiagEngModeHandler = null;
    }
}
