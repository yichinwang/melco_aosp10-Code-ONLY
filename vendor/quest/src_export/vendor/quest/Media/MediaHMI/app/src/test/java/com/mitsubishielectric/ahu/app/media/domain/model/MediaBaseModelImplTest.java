/**
 * @file       MediaBaseModelImplTest.java
 * @brief      This file contains test implementation of MediaBaseModel class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_FALSE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TRUE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INVALID_POSITION;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for MediaBaseModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaBaseModelImpl.class, ServiceInterfaceManager.class,
        LogUtility.class, MediaKeySenseManager.class})

public class MediaBaseModelImplTest {

    /**
     * Variable to store mock object of MediaBaseModelImpl
     */
    MediaBaseModelImpl mMediaBaseModelImpl;

    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store mock object of ServiceEventManager
     */
    @Mock
    ServiceEventManager mMediaServiceEventManager;

    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mIMediaBasePresenter;

    /**
     * Variable to store spy object of ArrayList
     */
    ArrayList<Integer> mEventList = new ArrayList<>();

    /**
     * Variable to store mock object of Subject
     */
    @Mock
    Subject mEvent;

    /**
     * Variable to store mock object of Object
     */
    @Mock
    Object mData;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of RadioHmiData.
     */
    @Mock
    private RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of IRadioServiceInterface.
     */
    @Mock
    private ServiceEventManager mServiceEventManager = null;

    /**
     * Variable to store mock object of MediaHmiServiceInterface.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;


    /**
     * Variable to store mock object of IRadioServiceInterface.
     */
    @Mock
    IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store mock object of Handler.
     */
    @Mock
    Handler mHandler;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaKeySenseManager.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaBaseModelImpl = new MediaBaseModelImpl();
        Whitebox.setInternalState(mMediaBaseModelImpl, "mMediaBasePresenter", mIMediaBasePresenter);
        serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(serviceInterfaceManager.getServiceEventManager()).thenReturn(mServiceEventManager);
        when(serviceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        MediaBaseModelImpl model = mMediaBaseModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
        Whitebox.setInternalState(mMediaBaseModelImpl, "mEventList", new ArrayList<>());
    }

    /**
     * @brief Method to test initBaseModel
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_initBaseModel() throws Exception {
        mMediaBaseModelImpl.initBaseModel(mIMediaBasePresenter);
        Field mMediaBasePresenterField = mMediaBaseModelImpl.getClass()
                .getDeclaredField("mMediaBasePresenter");
        mMediaBasePresenterField.setAccessible(true);
        IMediaBasePresenter mIMediaBasePresenter = (IMediaBasePresenter) mMediaBasePresenterField
                .get(mMediaBaseModelImpl);
        assertEquals(mIMediaBasePresenter, mIMediaBasePresenter);
    }

    /**
     * @brief Method to test start without list
     */
    @Test
    public void test_start_withoutList() {
        Mockito.when(mServiceInterfaceManager.getServiceEventManager()).
                thenReturn(mMediaServiceEventManager);
        Mockito.when(mMediaServiceEventManager.getEventData(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE)).thenReturn(mEvent);
        mEventList.add(1);
        mMediaBaseModelImpl.start();
    }

    /**
     * @brief Method to test start with list
     */
    @Test
    public void test_start_withList() {
        mMediaBaseModelImpl.observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        mMediaBaseModelImpl.start();
    }

    /**
     * @brief Method to test stop without list
     */
    @Test
    public void test_stop_withoutList() {
        Mockito.when(mServiceInterfaceManager.getServiceEventManager())
                .thenReturn(mMediaServiceEventManager);
        Subject subject=mock(Subject.class);
        when(mMediaServiceEventManager.getObservable(anyInt())).thenReturn(subject);

        mEventList.add(1);

        mMediaBaseModelImpl.stop();
    }

    /**
     * @brief Method to test stop with list
     */
    @Test
    public void test_stop_withList() {
        mMediaBaseModelImpl.observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
    }

    /**
     * @brief Method to test observeEvent
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_observeEvent() throws Exception {
        mMediaBaseModelImpl.observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE);
        Field eventListField = mMediaBaseModelImpl.getClass().getDeclaredField("mEventList");
        eventListField.setAccessible(true);
        ArrayList<Subject> eventList = (ArrayList) eventListField.get(mMediaBaseModelImpl);
        assertEquals(1, eventList.size());
    }

    /**
     * @brief Method to test getEventData
     */
    @Test
    public void test_getEventData() {
        Mockito.when(mServiceEventManager.getEventData(1)).thenReturn(mData);
        mMediaBaseModelImpl.getEventData(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS);
    }

    /**
     * @brief Method to test setEventData
     */
    @Test
    public void test_setEventData() {
        Mockito.when(mServiceEventManager.getEventData(1)).thenReturn(mData);
        mMediaBaseModelImpl.setEventData(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS, mData);
    }

    /**
     * @brief Method to test getEventObservable
     */
    @Test
    public void test_getEventObservable() {
        Mockito.when(mServiceEventManager.getObservable(1)).thenReturn(mEvent);
        mMediaBaseModelImpl.getEventObservable(MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE
     */
    @Test
    public void test_notifyEvent() {
        Object data = new Object();
        mMediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE, data);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_UP
     */
    @Test
    public void test_notifyEvent_pressSeek() {
        Object data = new Object();
        mMediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_UP, data);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_DOWN
     */
    @Test
    public void test_notifyEvent_pressSeekDown() {
        Object data = new Object();
        mMediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_DOWN, data);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SEEK_RELEASE
     */
    @Test
    public void test_notifyEvent_pressSeekRelease() {
        Object data = new Object();
        mMediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SEEK_RELEASE, data);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SEEK_RELEASE
     */
    @Test
    public void test_notifyEvent_tuneComplete() {
        StationInfo data = new StationInfo();
        mMediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE, data);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SEEK_RELEASE
     */
    @Test
    public void test_notifyEvent_topActivityChange() {
        String data = "0";
        mMediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE, data);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SEEK_RELEASE
     */
    @Test
    public void test_notifyEvent_accReady() {
        Object data = new Object();
        mMediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY, data);
    }

    /**
     * @brief Method to test_notifyEvent_authStateChange with ServiceEvent.AIDL_NOTIFY_AUTH_STATE_CHANGED
     */
    @Test
    public void test_notifyEvent_authStateChange() {
        mMediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTH_STATE_CHANGED, true);
    }

    /**
     * @brief Method to test_notifyEvent_authPresenceChange with ServiceEvent.AIDL_NOTIFY_ALEXA_PRESENCE_CHANGED
     */
    @Test
    public void test_notifyEvent_authPresenceChange() {
        mMediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ALEXA_PRESENCE_CHANGED, 1);
    }

    /**
     * @brief Method to test setSettingsActiveCategoryId
     */
    @Test
    public void test_setSettingsActiveCategoryId() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getSettingsActiveCategoryId()).thenReturn(
                MediaConstants.SettingsCategoryId.BALANCE_FADE);;
        mMediaBaseModelImpl.setSettingsActiveCategoryId(
                MediaConstants.SettingsCategoryId.BALANCE_FADE);
        Assert.assertEquals(MediaConstants.SettingsCategoryId.BALANCE_FADE,
                mMediaBaseModelImpl.getSettingsActiveCategoryId());
    }

    /**
     * @brief Method to test getServiceInterfaceManager
     */
    @Test
    public void test_getServiceInterfaceManager() {
        Mockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        Assert.assertEquals(mMediaBaseModelImpl.getServiceInterfaceManager(),mServiceInterfaceManager);
    }

    /**
     * @brief Method to test getServiceEventManager
     */
    @Test
    public void test_getServiceEventManager() {
        assertTrue((mMediaBaseModelImpl.getServiceEventManager()) instanceof ServiceEventManager);
    }

    /**
     * @brief Method to test getMediaHmiServiceInterface
     */
    @Test
    public void test_getMediaHmiServiceInterface() {
        Mockito.when(ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        Assert.assertEquals(mMediaBaseModelImpl.getMediaHmiServiceInterface(),mMediaHmiServiceInterface);
    }

    /**
     * @brief Method to test getEmergencyCallStatus
     */
    @Test
    public void test_getEmergencyCallStatus() {
        Mockito.when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getEmergencyCallStatus()).thenReturn(Constants.EPhoneCallStatus.STARTED);
        Assert.assertEquals(mMediaBaseModelImpl.getEmergencyCallStatus(),Constants.EPhoneCallStatus.STARTED);
    }

    /**
     * @brief Method to test showEmergencyCallActivePopup
     */
    @Test
    public void test_showEmergencyCallActivePopup() {
        Mockito.when(ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        mMediaBaseModelImpl.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Mockito.verify(mMediaHmiServiceInterface, atLeastOnce()).showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }
    /**
     * @brief Method to test getMediaHmiServiceInterface
     */
    @Test
    public void test_getRadioHmiServiceInterface() {
        Mockito.when(ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        Assert.assertEquals(mMediaBaseModelImpl.getRadioHmiServiceInterface(),mRadioHmiServiceInterface);
    }

    /**
     * @brief Method to test getMediaHmiData
     */
    @Test
    public void test_getMediaHmiData() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Assert.assertEquals(mMediaBaseModelImpl.getMediaHmiData(),mMediaHmiData);
    }

    /**
     * @brief Method to test getCurrentSourceState
     */
    @Test
    public void test_getCurrentSourceState() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        Assert.assertEquals(mMediaBaseModelImpl.getCurrentSourceState(),mSourceStateInfo);
    }

    /**
     * @brief Method to test getConnectionStatus for usb
     */
    @Test
    public void test_getConnectionStatus_usb() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getConnectionStatusData(
                Constants.SourceType.USB1)).thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaBaseModelImpl.getConnectionStatus(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getConnectionStatus for aux
     */
    @Test
    public void test_getConnectionStatus_aux() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getConnectionStatusData(
                Constants.SourceType.AUX)).thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaBaseModelImpl.getConnectionStatus(Constants.SourceType.AUX));
    }

    /**
     * @brief Method to test getConnectionStatus for bt1
     */
    @Test
    public void test_getConnectionStatus_bt1() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getConnectionStatusData(
                Constants.SourceType.BTA)).thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaBaseModelImpl.getConnectionStatus(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getMediaHmiSettingsServiceInterface
     */
    @Test
    public void test_getMediaHmiSettingsServiceInterface() {
        mMediaBaseModelImpl.getMediaHmiSettingsServiceInterface();
    }

    /**
     * @brief Method to test setAppActiveStatus
     */
    @Test
    public void test_setAppActiveStatus() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaBaseModelImpl.getAppActiveStatus()).thenReturn(1);
        mMediaBaseModelImpl.setAppActiveStatus(1);
    }

    /**
     * @brief Method to test getAppActiveStatus for Active
     */
    @Test
    public void test_getAppActiveStatus_active() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getAppActiveStatus()).thenReturn(MediaConstants.ActiveTag.ACTIVE);
        mMediaBaseModelImpl.getMediaHmiData().setAppActiveStatus(MediaConstants.ActiveTag.ACTIVE);
        assertEquals(MediaConstants.ActiveTag.ACTIVE,
                mMediaBaseModelImpl.getAppActiveStatus());
    }

    /**
     * @brief Method to test getAppActiveStatus for Inactive
     */
    @Test
    public void test_getAppActiveStatus_inactive() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getAppActiveStatus())
                .thenReturn(MediaConstants.ActiveTag.INACTIVE);
        assertEquals(MediaConstants.ActiveTag.INACTIVE,
                mMediaBaseModelImpl.getAppActiveStatus());
    }

    /**
     * @brief Method to test requestRadioMuteState with return invalid.
     */
    @Test
    public void test_requestRadioMuteState_invalid() {
        when(mRadioHmiServiceInterface.requestRadioMuteState()).thenReturn(INVALID_POSITION);
        Assert.assertEquals(INVALID_POSITION, mMediaBaseModelImpl
                .requestRadioMuteState());
    }

    /**
     * @brief Method to test requestRadioMuteState with return one.
     */
    @Test
    public void test_requestRadioMuteState_one() {
        when(mRadioHmiServiceInterface.requestRadioMuteState()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, mMediaBaseModelImpl
                .requestRadioMuteState());
    }

    /**
     * @brief Method to test requestRadioMuteState with return zero.
     */
    @Test
    public void test_requestRadioMuteState_zero() {
        when(mRadioHmiServiceInterface.requestRadioMuteState()).thenReturn(CONST_ZERO);
        Assert.assertEquals(CONST_ZERO, mMediaBaseModelImpl
                .requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute is called atleast once..
     */
    @Test
    public void test_changeRadioMute_verify() throws  RemoteException{
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.RadioHmiRequest.CANCEL_TUNE_SCAN);
        doThrow(RemoteException.class).when(mRadioServiceInterface).changeRadioMute(CONST_ONE);
        mRadioHmiServiceInterface.changeRadioMute(CONST_ONE);
    }

    /**
     * @brief Method to test changeRadioMute with zero.
     */
    @Test
    public void test_changeRadioMute_zero() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.RadioHmiRequest.CANCEL_TUNE_SCAN);
        doThrow(RemoteException.class).when(mRadioServiceInterface).requestRadioMuteState();
        Assert.assertEquals(CONST_ZERO,mRadioHmiServiceInterface.requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute with one.
     */
    @Test
    public void test_changeRadioMute_one() throws RemoteException {
        when(ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()).
                thenReturn(mRadioHmiServiceInterface);
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        mRadioHmiServiceInterface.changeRadioMute(CONST_ONE);
    }

    /**
     * @brief Method to test changeRadioMute with invalid.
     */
    @Test
    public void test_changeRadioMute_invalid() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.RadioHmiRequest.CANCEL_TUNE_SCAN);
        doThrow(RemoteException.class).when(mRadioServiceInterface).requestRadioMuteState();
        Assert.assertEquals(CONST_ZERO,mRadioHmiServiceInterface.requestRadioMuteState());
    }

    /**
     * @brief Method to test get top activity.
     */
    @Test
    public void test_getTopActivity() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getTopActivity()).thenReturn(Constants.ScreenName.HOME);
        assertEquals(Constants.ScreenName.HOME,
                mMediaBaseModelImpl.getTopActivity());
    }

    /**
     * @brief Method to test getJudgementType.
     */
    @Test
    public void test_getJudgementType() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getJudgementType()).thenReturn(Constants.JudgmentType.TYPE_1);
        assertEquals(Constants.JudgmentType.TYPE_1,
                mMediaBaseModelImpl.getJudgementType());
    }

    /**
     * @brief Method to test getJudgementType.
     */
    @Test
    public void test_getVehicleConfiguration() {
        VehicleConfig vehicleConfig = new VehicleConfig();
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getVehicleConfig()).thenReturn(vehicleConfig);
        assertEquals(vehicleConfig,
                mMediaBaseModelImpl.getVehicleConfiguration());
    }

    /**
     * @brief Method to test getAmSettingInfo.
     */
    @Test
    public void test_getAmSettingInfo() {
        AmSettingInfo amSettingInfo = new AmSettingInfo();
        Mockito.when(ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mRadioHmiServiceInterface.getAmSettingInfo()).thenReturn(amSettingInfo);
        assertEquals(amSettingInfo,
                mMediaBaseModelImpl.getAmSettingInfo());
    }
    /**
     * @brief Method to test getJudgementType.
     */
    @Test
    public void test_getFmSettingInfo() {
        FmSettingInfo fmSettingInfo = new FmSettingInfo();
        Mockito.when(ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mRadioHmiServiceInterface.getFmSettingInfo()).thenReturn(fmSettingInfo);
        assertEquals(fmSettingInfo,
                mMediaBaseModelImpl.getFmSettingInfo());
    }

    /**
     * @brief Method to test getSxmNotificationScreen.
     */
    @Test
    public void test_getSxmNotificationScreen() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mMediaHmiData.getSxmNotificationScreen())
                .thenReturn(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
        assertEquals(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM,
                mMediaBaseModelImpl.getSxmNotificationScreen());
    }

    /**
     * @brief Method to test getSxmNotificationScreen.
     */
    @Test
    public void test_getFavoriteBarVisibility() {
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        mMediaHmiData.setFavoriteBarVisibility(CONST_FALSE);
        assertEquals(CONST_FALSE,
                mMediaBaseModelImpl.getFavoriteBarVisibility());
    }

    /**
     * @brief Method to test getJudgementType.
     */
    @Test
    public void test_getRadioPersonalAccountStatus() {
        FmSettingInfo fmSettingInfo = new FmSettingInfo();
        Mockito.when(ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        Mockito.when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Mockito.when(mRadioHmiServiceInterface.getRadioPersonalAccountStatus()).thenReturn(CONST_TRUE);
        assertEquals(CONST_TRUE,
                mMediaBaseModelImpl.getRadioPersonalAccountStatus());
    }

    /**
     * @brief Method to test getKeySenseMuteStatus
     */
    @Test
    public void test_getKeySenseMuteStatus() {
        MediaKeySenseManager keySenseManager = mock(MediaKeySenseManager.class);
        when(MediaKeySenseManager.getInstance()).thenReturn(keySenseManager);
        when(keySenseManager.getKeySenseEntertainmentMuteStatus()).thenReturn(RadioConstants.ONE_VALUE);
        mMediaBaseModelImpl.getKeySenseMuteStatus();
    }
}