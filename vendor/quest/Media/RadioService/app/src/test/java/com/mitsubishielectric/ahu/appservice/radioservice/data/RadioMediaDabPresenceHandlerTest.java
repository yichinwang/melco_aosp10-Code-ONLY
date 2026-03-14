/**
 * @file      RadioMediaDabPresenceHandlerTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author   Althaf Ahammed
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioMediaCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Null;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioMediaDabPresenceHandlerTest{

    /**
     * Constant for keeping Value 11
     */
    public static final int CONST_ELEVEN = 11;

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
    private RadioMediaDabPresenceHandler mRadioMediaDabPresenceHandler;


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
        mRadioMediaDabPresenceHandler = new RadioMediaDabPresenceHandler(mRadioServiceManager);
        Mockito.when(mWeakRadioServiceManager.get()).thenReturn(mRadioServiceManager);
        Mockito.when(mRadioServiceManager.beginRadioMediaDabPresenceBroadcast()).thenReturn(RadioConstants.ONE_VALUE);
        Mockito.when(mRadioServiceManager.getRadioMediaDiagCallbackList()).thenReturn(mRadioMediaCallbackList);
        Mockito.when(mRadioMediaCallbackList.getBroadcastItem(RadioConstants.ZERO_VALUE)).thenReturn(mRadioMediaCallback);
    }

    /**
     * @brief Method to test switchCases
     */
    @Test
    public void test_switchCases() throws RemoteException {
        Message mMessage =  new Message();
        mMessage.what = RadioConstants.RadioMediaDiagAidlNotification.NOTIFY_DAB_PRESENCE;
        mMessage.obj= Constants.CONST_TRUE;
        mRadioMediaDabPresenceHandler.handleMessage(mMessage);
        verify(mRadioMediaCallback, atLeastOnce()).onDabPresenceChange(Constants.CONST_TRUE);
        doThrow(RemoteException.class).when(mRadioMediaCallback).onDabPresenceChange(Constants.CONST_TRUE);
        mRadioMediaDabPresenceHandler.handleMessage(mMessage);
        doThrow(IllegalStateException.class).when(mRadioMediaCallback).onDabPresenceChange(Constants.CONST_TRUE);
        mRadioMediaDabPresenceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test switchCases
     */
    @Test
    public void test_switchCases_else(){
        Message mMessage =  new Message();
        mMessage.what = CONST_ELEVEN;
        mMessage.obj= Constants.CONST_TRUE;
        mRadioMediaDabPresenceHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishRadioMediaDabPresenceBroadcast();
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_radioServiceManagerNull() {
        Message mMessage =  new Message();
        mMessage.what = RadioConstants.RadioMediaDiagAidlNotification.NOTIFY_DAB_PRESENCE;
        mMessage.obj = Constants.CONST_TRUE;
        Mockito.when(mWeakRadioServiceManager.get()).thenReturn(null);
        mRadioMediaDabPresenceHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishRadioMediaDabPresenceBroadcast();
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_beginBroadcastZero() {
        Message mMessage =  new Message();
        mMessage.what = RadioConstants.RadioMediaDiagAidlNotification.NOTIFY_DAB_PRESENCE;
        Mockito.when(mRadioServiceManager.beginRadioMediaDabPresenceBroadcast()).thenReturn(RadioConstants.ZERO_VALUE);
        mRadioMediaDabPresenceHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishRadioMediaDabPresenceBroadcast();
    }


}