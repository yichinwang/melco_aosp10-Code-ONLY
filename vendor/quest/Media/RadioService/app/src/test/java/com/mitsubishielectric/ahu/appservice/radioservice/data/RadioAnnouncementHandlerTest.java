/**
 * @file      RadioAnnouncementHandlerTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioAnnouncementCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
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
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Junit Test class for RadioDeviceInfoDiagEngModeHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        LogUtility.class,
        RadioAnnouncementHandler.class
})
@PowerMockListener(AnnotationEnabler.class)

public class RadioAnnouncementHandlerTest {

    /**
     * Constant value to denote Broadcast count
     */
    public static final int BROADCAST_COUNT = 1;

    /**
     * Constant value to denote invokation count.
     */
    public static final int NUMBER_OF_INVOCATIONS = 1;

    /**
     * Constant value to denote index value.
     */
    public static final int INDEX_VALUE = 0;

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of WeakReference for RadioServiceManager
     */
    @Mock
    private WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Variable to store IRadioServiceCallback instance.
     */
    @Mock
    private IRadioAnnouncementCallback mRadioAnnouncementCallback;

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private RemoteCallbackList<IRadioServiceCallback> mCallbackList;

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private RemoteCallbackList<IRadioAnnouncementCallback> mAnnouncementCallbackList;
    /**
     * Member variable for keeping the instance of Message
     */
    @Mock
    private Message mMessage;

    /**
     * Member variable for keeping the instance of RadioMediaDiagHandler.
     */
    private RadioAnnouncementHandler mRadioAnnouncementHandler;

    /**
     * Member variable for keeping the instance of AnnouncementSettingInfo.
     */
    @Mock
    private AnnouncementSettingInfo mAnnouncementSettingInfo;

    /**
     * Variable to store Message instance.
     */
    private Message message;

    /**
     * Variable to store Message instance.
     */
    private AnnouncementInfo mAnnouncementInfo;

    /**
     * Method to setupTest.
     */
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
        mRadioAnnouncementHandler = new RadioAnnouncementHandler(mRadioServiceManager);
        try {
            Field fieldLogUtility = mRadioAnnouncementHandler.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioAnnouncementHandler, fieldLogUtility, mLogUtility);

            Field fieldRadioAudioManager = mRadioAnnouncementHandler.getClass().getDeclaredField("mRadioServiceInstance");
            FieldSetter.setField(mRadioAnnouncementHandler, fieldRadioAudioManager, mRadioServiceInstance);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        when(mRadioServiceInstance.get()).thenReturn(mRadioServiceManager);
        when(mRadioServiceManager.beginAnnouncementBroadcast()).thenReturn(BROADCAST_COUNT);
        when(mRadioServiceManager.getAnnouncementCallbackList()).thenReturn(mAnnouncementCallbackList);
        when(mAnnouncementCallbackList.getBroadcastItem(INDEX_VALUE)).thenReturn(mRadioAnnouncementCallback);

    }

    /**
     * @brief Method to test station change broadcast.
     */
    @Test
    public void test_broadcastStationChange() {

        mRadioServiceManager = null;
        mMessage.what = RadioConstants.AIDL_NOTIFY_STATION_CHANGE;
        mRadioAnnouncementHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test announcement change broadcast.
     */
    @Test
    public void test_broadcastAnnouncementChange() {
        message.what = RadioConstants.AIDL_NOTIFY_ANNOUNCEMENT_CHANGE;
        mRadioAnnouncementHandler.handleMessage(message);
        verify(mRadioServiceManager, times(NUMBER_OF_INVOCATIONS)).finishAnnouncementBroadcast();
    }

    /**
     * @brief Method to test broadcast count two
     */
    @Test
    public void test_announcementChange() throws RemoteException {
        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
        announcementSettingInfos.add(mAnnouncementSettingInfo);
        message.what = RadioConstants.AIDL_NOTIFY_ANNOUNCEMENT_CHANGE;
        message.obj = announcementSettingInfos;
        mRadioAnnouncementHandler.handleMessage(message);
        verify(mRadioAnnouncementCallback, atLeast(NUMBER_OF_INVOCATIONS)).onAnnouncementSettingChanged(announcementSettingInfos);
    }


    /**
     * @brief Method to test Radio announcement
     */
    @Test
    public void test_RadioAnnouncemnt() throws RemoteException {
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_ANNOUNCEMENT;
        message.obj = mAnnouncementInfo;
        mRadioAnnouncementHandler.handleMessage(message);
        verify(mRadioAnnouncementCallback, times(NUMBER_OF_INVOCATIONS)).onAnnouncement(mAnnouncementInfo);
        doThrow(RemoteException.class).when(mRadioAnnouncementCallback).onAnnouncement((AnnouncementInfo) message.obj);
        mRadioAnnouncementHandler.handleMessage(message);
        doThrow(IllegalStateException.class).when(mRadioAnnouncementCallback).onAnnouncement((AnnouncementInfo) message.obj);
        mRadioAnnouncementHandler.handleMessage(message);
    }

    /**
     * @brief Method to test broadcast of radio announcement status bar.
     */
    @Test
    public void test_RadioAnnouncemntStatusBar() throws RemoteException {
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_ANNOUNCEMENT_STATUS_BAR;
        message.obj = mAnnouncementInfo;
        mRadioAnnouncementHandler.handleMessage(message);
        verify(mRadioAnnouncementCallback, times(NUMBER_OF_INVOCATIONS)).showAnnouncementStatusBar(mAnnouncementInfo);
    }

    /**
     * @brief Method to test broadcast of radio multi announcement.
     */
    @Test
    public void test_RadioMultiAnnouncemnt() throws RemoteException {
        List<AnnouncementInfo> announcementSettingInfos = new ArrayList<>();
        announcementSettingInfos.add(mAnnouncementInfo);
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_MULTI_ANNOUNCEMENT;
        message.obj = announcementSettingInfos;
        mRadioAnnouncementHandler.handleMessage(message);
        verify(mRadioAnnouncementCallback, times(NUMBER_OF_INVOCATIONS)).onMultiAnnouncement(announcementSettingInfos);
    }

    /**
     * @brief Method to test broadcast of radio multi announcement.
     */
    @Test
    public void test_RadioAnnouncemntComplete() throws RemoteException {
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_ANNOUNCEMENT_COMPLETE;
        mRadioAnnouncementHandler.handleMessage(message);
        verify(mRadioAnnouncementCallback, times(NUMBER_OF_INVOCATIONS)).onAnnouncementComplete();
    }
}