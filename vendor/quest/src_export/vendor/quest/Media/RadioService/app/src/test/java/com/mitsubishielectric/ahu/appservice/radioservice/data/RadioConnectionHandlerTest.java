/**
 * @file      RadioAnnouncementHandlerTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sanal Varghese
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioConnectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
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

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        RadioServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioConnectionHandlerTest {

    /**
     * Constant value to denote Broadcast count
     */
    public static final int BROADCAST_COUNT = 1;

    /**
     * Constant value to denote invocation count.
     */
    public static final int NUMBER_OF_INVOCATIONS = 1;
    /**
     * Variable to store LogUtility instance.
     */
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
    private RemoteCallbackList<IRadioConnectionCallback> mConnectionCallbackRemoteCallbackList;

    /**
     * Variable to store IRadioConnectionCallback instance.
     */
    @Mock
    private IRadioConnectionCallback mRadioConnectionCallback;

    /**
     * Variable to store Message instance.
     */
    private Message message;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        message =  new Message();
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = mock(RadioServiceManager.class);
        mRadioConnectionHandler = new RadioConnectionHandler(mRadioServiceManager);

        when(mRadioServiceInstance.get()).thenReturn(mRadioServiceManager);
        when(mRadioServiceManager.beginConnectionInfoBroadcast()).thenReturn(BROADCAST_COUNT);
        when(mRadioServiceManager.getRadioConnectionInfoList()).thenReturn(mConnectionCallbackRemoteCallbackList);
        when(mConnectionCallbackRemoteCallbackList.getBroadcastItem(ArgumentMatchers.anyInt())).thenReturn(mRadioConnectionCallback);
    }

    /**
     * @brief Method to test radio connected
     */
    @Test
    public void test_beginAnnouncementBroadcastRadioConnected() throws RemoteException {

        message.what = RadioConstants.AIDL_NOTIFY_RADIO_CONNECTED;
        mRadioConnectionHandler.handleMessage(message);
        verify(mRadioConnectionCallback, times(NUMBER_OF_INVOCATIONS)).onRadioConnected();
        doThrow(RemoteException.class).when(mRadioConnectionCallback).onRadioConnected();
        mRadioConnectionHandler.handleMessage(message);
        doThrow(IllegalStateException.class).when(mRadioConnectionCallback).onRadioConnected();
        mRadioConnectionHandler.handleMessage(message);
    }

    /**
     * @brief Method to test radio Disconnected
     */
    @Test
    public void test_beginAnnouncementBroadcastRadioDisconnected() throws RemoteException {

        message.what = RadioConstants.AIDL_NOTIFY_RADIO_DISCONNECTED;
        mRadioConnectionHandler.handleMessage(message);
        verify(mRadioConnectionCallback, times(NUMBER_OF_INVOCATIONS)).onRadioDisconnected();
    }

    /**
     * @brief Method to test radio Disconnected
     */
    @Test
    public void test_beginAnnouncementBroadcastInvalid() throws RemoteException {

        message.what = RadioConstants.AIDL_NOTIFY_RADIO_FW_DISCONNECTED;
        mRadioConnectionHandler.handleMessage(message);
    }

}
