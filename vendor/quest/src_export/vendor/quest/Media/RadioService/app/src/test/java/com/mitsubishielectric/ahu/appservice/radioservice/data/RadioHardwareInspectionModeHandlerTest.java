/**
 * @file      RadioAnnouncementHandlerTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sanal Varghese
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data;

import static com.mitsubishielectric.ahu.appservice.radioservice.data.RadioDeviceInfoDiagEngModeHandlerTest.CONST_ARG_1;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioHardwareInspectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        RadioServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioHardwareInspectionModeHandlerTest {

    /**
     * Constant value to denote Broadcast count
     */
    public static final int BROADCAST_COUNT = 1;

    /**
     * Constant value to denote invokation count.
     */
    public static final int NUMBER_OF_INVOCATIONS = 1;
    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store RadioConnectionHandler instance.
     */
    private RadioConnectionHandler mRadioConnectionHandler;

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of WeakReference for RadioServiceManager
     */
    @Mock
    private WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private RemoteCallbackList<IRadioHardwareInspectionCallback> mIRadioHardwareInspectionCallbackRemoteCallbackList;

    /**
     * Variable to store IRadioHardwareInspectionCallback instance.
     */
    @Mock
    private IRadioHardwareInspectionCallback mIRadioHardwareInspectionCallback;

    /**
     * Variable to store Message instance.
     */
    private Message message;

    /**
     * Variable to store RadioHardwareInspectionModeHandler instance.
     */
    @Mock
    private RadioHardwareInspectionModeHandler mRadioHardwareInspectionModeHandler;

    /**
     * Variable to store TunerUseStatus instance.
     */
    @Mock
    private TunerUseStatus mTunerUseStatus;


    /**
     * Method to setupTest.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = mock(RadioServiceManager.class);
        mRadioHardwareInspectionModeHandler = new RadioHardwareInspectionModeHandler(mRadioServiceManager);
        message =  new Message();
        when(mRadioServiceInstance.get()).thenReturn(mRadioServiceManager);
        when(mRadioServiceManager.beginHardwareInspectionBroadcast()).thenReturn(BROADCAST_COUNT);
        when(mRadioServiceManager.getRadioHardwareInspectionCallback()).thenReturn(mIRadioHardwareInspectionCallbackRemoteCallbackList);
        when(mIRadioHardwareInspectionCallbackRemoteCallbackList.getBroadcastItem(ArgumentMatchers.anyInt())).thenReturn(mIRadioHardwareInspectionCallback);
    }

    /**
     * @brief Method to test broadcast tuner status changed
     */
    @Test
    public void test_AnnouncementBroadcastTunerStatusChanged() throws RemoteException {
        List<TunerUseStatus> tunerUseStatuses = new ArrayList<>();
        message.what = RadioConstants.EngModeAidlNotification.TUNER_USE_STATE_CHANGED;
        message.obj = tunerUseStatuses;
        mRadioHardwareInspectionModeHandler.handleMessage(message);
        verify(mIRadioHardwareInspectionCallback, times(NUMBER_OF_INVOCATIONS)).onTunerUseStateChanged(tunerUseStatuses);
        doThrow(RemoteException.class).when(mIRadioHardwareInspectionCallback).onTunerUseStateChanged((List<TunerUseStatus>) message.obj);
        mRadioHardwareInspectionModeHandler.handleMessage(message);
        doThrow(IllegalStateException.class).when(mIRadioHardwareInspectionCallback).onTunerUseStateChanged((List<TunerUseStatus>) message.obj);
        mRadioHardwareInspectionModeHandler.handleMessage(message);
    }

    /**
     * @brief Method to test radio connected
     */
    @Test
    public void test_beginBroadcastRadioConnected() throws RemoteException {
        List<String> list = new ArrayList<>();
        message.what = RadioConstants.EngModeAidlNotification.VENDOR_STATUS_CHANGED;
        message.obj = list;
        message.arg1 = CONST_ARG_1;
        mRadioHardwareInspectionModeHandler.handleMessage(message);
        verify(mIRadioHardwareInspectionCallback, times(NUMBER_OF_INVOCATIONS)).onVendorStatusChanged(CONST_ARG_1,list);
    }

    /**
     * @brief Method to test handle message on onRadioHistoricalData.
     */
    @Test
    public void test_handleDefault() {
        Message mMessage = new Message();
        mMessage.what = 0;
        mRadioHardwareInspectionModeHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishHardwareInspectionBroadcast();
    }

}
