/**
 * @file      RadioDeviceInfoDiagEngModeHandlerTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioMediaCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;

/**
 * @brief Junit Test class for RadioDeviceInfoDiagEngModeHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        LogUtility.class,
RadioMediaDiagHandler.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioMediaDiagHandlerTest {

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of  WeakReference<RadioServiceManager>.
     */
    @Mock
    WeakReference<RadioServiceManager> mWeakRadioServiceManager;

    /**
     * Member variable for keeping the instance of RadioMediaDiagHandler.
     */
    private RadioMediaDiagHandler mRadioMediaDiagHandler;

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    @Mock
    private WeakReference<RadioDeviceInfoDiagEngModeHandler> mRadioServiceInstance;

    /**
     * Member variable for keeping the instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<IRadioMediaCallback> mRadioMediaCallbackList;

    /**
     * Member variable for keeping the instance of IRadioMediaCallback.
     */
    @Mock
    private IRadioMediaCallback mRadioMediaCallback;

    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * @brief Method to set up the handler
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = mock(RadioServiceManager.class);
        mRadioMediaDiagHandler = new RadioMediaDiagHandler(mRadioServiceManager);
        Mockito.when(mWeakRadioServiceManager.get()).thenReturn(mRadioServiceManager);
        Mockito.when(mRadioServiceManager.beginRadioMediaDiagBroadcast()).thenReturn(1);
        Mockito.when(mRadioServiceManager.getRadioMediaDiagCallbackList()).thenReturn(mRadioMediaCallbackList);
        Mockito.when(mRadioMediaCallbackList.getBroadcastItem(0)).thenReturn(mRadioMediaCallback);
    }

    /**
     * @brief Method to test switchCases
     */
    @Test
    public void test_switchCases() throws RemoteException {
        Message mMessage =  new Message();
        mMessage.what = RadioConstants.RadioMediaDiagAidlNotification.NOTIFY_BAND_CHANGE;
        mMessage.obj= 1;
        mRadioMediaDiagHandler.handleMessage(mMessage);
        verify(mRadioMediaCallback, atLeastOnce()).onRequestBandChange(1);
        doThrow(RemoteException.class).when(mRadioMediaCallback).onRequestBandChange(1);
        mRadioMediaDiagHandler.handleMessage(mMessage);
        doThrow(IllegalStateException.class).when(mRadioMediaCallback).onRequestBandChange(1);
        mRadioMediaDiagHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test switchCases
     */
    @Test
    public void test_switchCases_else(){
        Message mMessage =  new Message();
        mMessage.what = 11;
        mMessage.obj= 1;
        mRadioMediaDiagHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishRadioMediaDiagBroadcast();
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_radioServiceManagerNull() {
        Message mMessage =  new Message();
        mMessage.what = RadioConstants.RadioMediaDiagAidlNotification.NOTIFY_BAND_CHANGE;
        mMessage.obj = 1;
        Mockito.when(mWeakRadioServiceManager.get()).thenReturn(null);
        mRadioMediaDiagHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishRadioMediaDiagBroadcast();
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_beginBroadcastZero() {
        Message mMessage =  new Message();
        mMessage.what = RadioConstants.RadioMediaDiagAidlNotification.NOTIFY_BAND_CHANGE;
        Mockito.when(mRadioServiceManager.beginRadioMediaDiagBroadcast()).thenReturn(0);
        mRadioMediaDiagHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishRadioMediaDiagBroadcast();
    }
}

