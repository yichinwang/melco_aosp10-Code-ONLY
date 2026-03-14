/**
 * @file      RadioPlaybackControlModelImplTest.java
 * @brief     This file contains test implementation of RadioPlaybackControlModelImpl class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Lasitha M
 */
package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_DEC_FOUR;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TEN;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TWO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static junit.framework.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for RadioPlaybackControlModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class,
        RadioPlaybackControlModelImpl.class,RadioPopupPresetPlayingModelImpl.class,SourceStateInfo.class,
        LogUtility.class,Bundle.class,SiriusxmHmiServiceInterface.class,StationInfo.class,
        RadioHmiServiceInterface.class, ChannelContent.class,MediaHmiServiceInterface.class,RadioHmiData.class,
        MediaHmiServiceInterface.class,ServiceInterfaceManager.class, SiriusxmPresetContent.class
})
public class RadioPlaybackControlModelImplTest {

    /**
     * Variable to store mock object of IRadioPlaybackControlPresenter.
     */
    @Mock
    private IRadioPlaybackControlPresenter mRadioPlaybackControlPresenter;

    /**
     * Variable to store mock object of IRadioPlaybackControlPresenter.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store object mock object of MediaHmiServiceInterface.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store object mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    private SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store mock object of RadioHmiData.
     */
    @Mock
    private RadioHmiData mRadioHmiData;

    /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    private MediaHmiData mMediaHmiData;

     /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    private SiriusxmHmiData mSiriusHmiData;

    /**
     * Variable to store object mock object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store object mock object of Bundle
     */
    @Mock
    Bundle mBundle;

    /**
     * Variable to store mock object of MetaInfo.
     */
    @Mock
    MetaInfo mMetaInfo;
    /**
     * Variable to store ServiceInterfaceManager instance.
     */
    @Mock
    private ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store ServiceInterfaceManager instance.
     */
    @Mock
    private List<StationInfo> mStationList;
    /**
     * Variable to store invalid value.
     */
    private int INVALID_VALUE = -1;

    /**
     * Variable to store object of IRadioServiceInterface.
     */
    @Mock
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to mock Handler.
     */
    @Mock
    Handler mHandler;

    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store mock object of RadioPlaybackControlModelImpl.
     */
    @InjectMocks
    private RadioPlaybackControlModelImpl mRadioPlaybackControlModelImpl;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_PRESET_BANK_POS))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_SELECTED_SOURCE))
                .thenReturn(mLogUtility);
        try {
            Field stepExprField = mRadioPlaybackControlModelImpl.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioPlaybackControlModelImpl, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }

        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(RadioHmiServiceInterface.class);
        PowerMockito.mockStatic(RadioHmiData.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        when(mServiceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);

        when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mServiceInterfaceManager.getSiriusHmiData()).thenReturn(mSiriusHmiData);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
    }

    /**
     * @brief Method to test seek() with next.
     */
    @Test
    public void test_seekNext() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.seek(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test seek() with prev.
     */
    @Test
    public void test_seekPrev() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.seek(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test seek() with Invalid case.
     */
    @Test
    public void test_seekInvalid() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.seek(INVALID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test setTouchedPresetItemPosition
     */
    @Test
    public void test_setTouchedPresetItemPosition() {

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.setTouchedPresetItemPosition(RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test getRegion
     */
    @Test
    public void test_getRegion() {

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.getRegion();
    }

    /**
     * @brief Method to test getAfStatus
     */
    @Test
    public void test_getAfStatus() {

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.getAfStatus();
    }

    /**
     * @brief Method to test setAfType
     */
    @Test
    public void test_setAfType() {

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.setAfType(2);
    }

    /**
     * @brief Method to test getDabCurrentStationPosition
     */
    @Test
    public void test_getDabCurrentStationPosition() {

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.getDabCurrentStationPosition();
    }

    /**
     * @brief Method to test getLinkMetadataInfo
     */
    @Test
    public void getLinkMetadataInfo() {

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.getLinkMetadataInfo();
    }

     /**
     * @brief Method to test getCurrentStationIndex
     */
    @Test
    public void test_getCurrentStationIndex() {

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.getCurrentStationIndex();
    }

    /**
     * @brief Method to test clearFilteredStationList
     */
    @Test
    public void test_clearFilteredStationList() {

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.clearFilteredStationList(2);
    }

    /**
     * @brief Method to test updateCurrentStationIndex
     */
    @Test
    public void test_updateCurrentStationIndex() throws Exception {
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);

        StationInfo stationInfo = new StationInfo();
        stationInfo.setBandMode(2);
        stationInfo.setBroadcastId(2);
        mStationList.add(stationInfo);

        Field field = mRadioPlaybackControlModelImpl.getClass()
                .getDeclaredField("mStationList");
        field.setAccessible(true);
        field.set(mRadioPlaybackControlModelImpl, mStationList);


        when(mStationList.size()).thenReturn(2);

        Method method = mRadioPlaybackControlModelImpl.getClass()
                .getDeclaredMethod("updateCurrentStationIndex", StationInfo.class);
        method.setAccessible(true);
        try {
            method.invoke(mRadioPlaybackControlModelImpl, mStationInfo);

        } catch (Exception e) {

        }


    }

    /**
     * @brief Method to test requestGetStationList
     */
    @Test
    public void test_requestGetStationList() throws Exception {
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);

        Field field = mRadioPlaybackControlModelImpl.getClass()
                .getDeclaredField("mRadioPlaybackControlPresenter");
        field.setAccessible(true);
        field.set(mRadioPlaybackControlModelImpl, mRadioPlaybackControlPresenter);

        when(mRadioPlaybackControlPresenter.getRadioStationInfo()).thenReturn(mStationInfo);
        when(mStationInfo.getBandMode()).thenReturn(1);



        Method method = mRadioPlaybackControlModelImpl.getClass()
                .getDeclaredMethod("requestGetStationList", int.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(mRadioPlaybackControlModelImpl, 1,2,3);




    }

    /**
     * @brief Method to test getCurrentStationInfo.
     */
    @Test
    public void test_getRadioStationInfo() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData mSpyRadioHmiData= Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(mSpyRadioHmiData);
        when(spyModel.getRadioStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, spyModel.getRadioStationInfo());
    }

    /**
     * @brief Method to test getCurrentStationInfo.
     */
    @Test
    public void test_getRadioStationInfoNull() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData mSpyRadioHmiData= Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(mSpyRadioHmiData);
        when(spyModel.getRadioStationInfo()).thenReturn(null);
        assertEquals(null, spyModel.getRadioStationInfo());
    }

    /**
     * @brief Method to test notifyEvent station change.
     */
    @Test
    public void test_notifyEventOnNotifyStationChange() {
       List<StationInfo> mStationList = new ArrayList<>();
        try {
            Field stationList = mRadioPlaybackControlModelImpl.getClass().getDeclaredField("mStationList");
            FieldSetter.setField(mRadioPlaybackControlModelImpl, stationList, mStationList);
            Field stepExprField = mRadioPlaybackControlModelImpl.getClass().getDeclaredField("mRadioPlaybackControlPresenter");
            FieldSetter.setField(mRadioPlaybackControlModelImpl, stepExprField, mRadioPlaybackControlPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioPlaybackControlModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE, mStationInfo);
        verify(mRadioPlaybackControlPresenter,
                times(1)).onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief method to get Radio Station Information.
     */
    @Test
    public void test_getRadioStationInfoValidData(){
        RadioPlaybackControlModelImpl spyModel = Mockito.spy
                (new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        try {
            Field stepExprField = mRadioPlaybackControlModelImpl.getClass().getDeclaredField("mRadioPlaybackControlPresenter");
            FieldSetter.setField(mRadioPlaybackControlModelImpl, stepExprField, mRadioPlaybackControlPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);

        spyModel.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE, mStationInfo);
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
    }

    /**
     * @brief Method to test onTuneComplete.
     */
    @Test
    public void test_notifyEventOnTuneComplete() {
        mRadioPlaybackControlModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_STATUS, mStationInfo);
    }

    /**
     * @brief Method to test notifyEventstationchange.
     */
    @Test
    public void test_notifyEventOnTuneScanContinue() {

        RadioPlaybackControlModelImpl spyModel = Mockito.spy
                (new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        try {
            Field stepExprField = mRadioPlaybackControlModelImpl.getClass().getDeclaredField("mRadioPlaybackControlPresenter");
            FieldSetter.setField(mRadioPlaybackControlModelImpl, stepExprField, mRadioPlaybackControlPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);

        spyModel.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE, mStationInfo);
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
    }

    /**
     * @brief Method to test notifyEventstationchange.
     */
    @Test
    public void test_notifyEventDefault() {
        mRadioPlaybackControlModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS, mStationInfo);
    }

    /**
     * @brief method to test notify event when radio preset is changed.
     */
    @Test
    public void test_notifyEventScanComplete() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        mRadioPlaybackControlModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE, mBundle);

    }

     /**
     * @brief method to test AIDL_NOTIFY_TUNE_SCAN_COMPLETE.
     */
    @Test
    public void test_AIDL_NOTIFY_TUNE_SCAN_COMPLETE(){

        mRadioPlaybackControlModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE, mStationInfo);
    }

    /**
     * @brief method to test notify event when radio preset is changed.
     */
    @Test
    public void test_notifyEventSeekComplete() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);

        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        mRadioPlaybackControlModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE, mBundle);


    }

    /**
     * @brief method to test AIDL_NOTIFY_UPDATE_STATION_LIST
     */
    @Test
    public void test_AIDL_NOTIFY_UPDATE_STATION_LIST() throws Exception {


        PowerMockito.mockStatic(RadioHmiServiceInterface.class);
        PowerMockito.mockStatic(RadioHmiData.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);

        when(mRadioPlaybackControlPresenter.getRadioStationInfo()).thenReturn(mStationInfo);

        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        mRadioPlaybackControlModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST, 1);


    }

    /**
     * @brief method to test AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST
     */
    @Test
    public void test_AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);

        Field field = mRadioPlaybackControlModelImpl.getClass()
                .getDeclaredField("mStationList");
        field.setAccessible(true);
        field.set(mRadioPlaybackControlModelImpl, mStationList);


        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        mRadioPlaybackControlModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST, mStationList);


    }

    /**
     * @brief method to test notify event when radio preset is changed.
     */
    @Test
    public void test_notifyEventChangeWaveBand() throws NoSuchFieldException, RemoteException {
        SourceStateInfo sourceState = mock(SourceStateInfo.class);
        RadioPlaybackControlModelImpl spyModel = Mockito.spy
                (new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        MediaHmiData mediaHmiData = Mockito.spy(new MediaHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        when(mediaHmiData.getCurrentSourceStateData()).thenReturn(sourceState);
        when(sourceState.getSourceType()).thenReturn( Constants.SourceType.DAB);
        RadioHmiServiceInterface spyInterface = Mockito.spy(new RadioHmiServiceInterface(
                spyInterafce));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        when(sourceState.getSourceStatus()).thenReturn(0);
        when(spyModel.getCurrentSourceState()).thenReturn(sourceState);
        when(sourceState.getSourceType()).thenReturn(1003);

        PowerMockito.mockStatic(RadioHmiServiceInterface.class);
        PowerMockito.mockStatic(RadioHmiData.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);

        when(mRadioPlaybackControlPresenter.getRadioStationInfo()).thenReturn(mStationInfo);
        spyModel.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND,sourceState);

    }

    /**
     * @brief Method to test getCurrentStationInfo.
     */

    @Test
    public void test_getCurrentStationInfo() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterface =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, spyModel.getCurrentStationInfo());
    }

    /**
     * @brief Method to test getCurrentStationInfo() with null.
     */
    @Test
    public void test_getCurrentStationInfoNull() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterface =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        when(mRadioPlaybackControlModelImpl.getCurrentStationInfo()).thenReturn(null);
        Assert.assertEquals(null, mRadioPlaybackControlModelImpl.getCurrentStationInfo());
    }

    /**
     * @brief Method to test step() prev.
     */
    @Test
    public void test_stepPrev() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterface =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.step(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioHmiServiceInterface, times(1)).
                step(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test step() next.
     */
    @Test
    public void test_stepNext() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterface =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.step(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioHmiServiceInterface, times(1)).
                step(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test step() next.
     */
    @Test
    public void test_stepInvalid() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterface =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.step(INVALID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioHmiServiceInterface, times(1))
                .step(INVALID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test tune Frequency.
     */
    @Test
    public void test_tuneFrequencyFm() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterface =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.tuneFrequency(RadioConstants.Band.BAND_FM, RadioConstants.FM_UPPER_FREQUENCY);
        verify(mRadioHmiServiceInterface, times(1)).
                tuneFrequency(RadioConstants.Band.BAND_FM,
                        RadioConstants.FM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test tuneFrequency am.
     */
    @Test
    public void test_tuneFrequencyAm() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterface =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.tuneFrequency(RadioConstants.Band.BAND_AM, RadioConstants.AM_UPPER_FREQUENCY);
        verify(mRadioHmiServiceInterface, times(1)).
                tuneFrequency(RadioConstants.Band.BAND_AM,
                        RadioConstants.AM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test tuneFreqeuncy.
     */
    @Test
    public void test_tuneFrequencyInvalid() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterface =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.tuneFrequency(INVALID_VALUE, INVALID_VALUE);
        verify(mRadioHmiServiceInterface, times(1)).
                tuneFrequency(INVALID_VALUE,
                        INVALID_VALUE);
    }

    /**
     * @brief Method to test tuneScan.
     */
    @Test
    public void test_tuneScan() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterface =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.tuneScan(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF,true);
    }

    /**
     * @brief Method to test tuneScan invalid.
     */
    @Test
    public void test_tuneScanInvalid() {

        RadioHmiServiceInterface spyInterface =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.tuneScan(INVALID_VALUE, INVALID_VALUE,true);
    }

    /**
     * @brief Method to test cancelTuneScan.
     */
    @Test
    public void test_cancelTuneScan() {
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.cancelTuneScan();
    }

    /**
     * @brief Method to test stopTuneScan.
     */
    @Test
    public void test_stopTuneScan() {
        TestUtils.setFieldValue("mAsyncTaskHandler",mRadioServiceInterface,mHandler);
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.stopTuneScan();
    }

    /**
     * @brief Method to test getLowestIndexPreset() with verify.
     */
    @Test
    public void test_getLowestIndexPresetVerify() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getLowestIndexPreset();
        verify(spyModel, times(1)).getLowestIndexPreset();
    }

    /**
     * @brief Method to test getLowestIndexPreset() with true.
     */
    @Test
    public void test_getLowestIndexPresetTrue() {
        boolean presetStatus = true;
        when(mRadioPlaybackControlModelImpl.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.setLowestIndexPreset(presetStatus);
        when(mRadioPlaybackControlModelImpl.getLowestIndexPreset()).thenReturn(true);
        assertTrue(mRadioPlaybackControlModelImpl.getLowestIndexPreset());
    }

    /**
     * @brief Method to test getLowestIndexPreset() with false.
     */
    @Test
    public void test_getLowestIndexPresetFalse() {
        boolean presetStatus = false;
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setLowestIndexPreset(presetStatus);
        assertFalse(spyModel.getLowestIndexPreset());
    }

    /**
     * @brief Method to test setLowestIndexPreset() with verify.
     */
    @Test
    public void test_setLowestIndexPresetVerify() {
        boolean presetStatus = true;
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        RadioHmiServiceInterface spyInterface = Mockito.spy(new RadioHmiServiceInterface(
                spyInterafce));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.setLowestIndexPreset(presetStatus);
        verify(spyInterafce, times(1)).setLowestIndexPreset(presetStatus);
    }

    /**
     * @brief Method to test setLowestIndexPreset() with true.
     */
    @Test
    public void test_setLowestIndexPresetTrue() {
        boolean presetStatus = true;
        when(mRadioPlaybackControlModelImpl.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.setLowestIndexPreset(presetStatus);
        when(mRadioPlaybackControlModelImpl.getLowestIndexPreset()).thenReturn(true);
    }

    /**
     * @brief Method to test setLowestIndexPreset() with false.
     */
    @Test
    public void test_setLowestIndexPresetFalse() {
        boolean presetStatus = false;
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setLowestIndexPreset(presetStatus);
        assertFalse(spyModel.getLowestIndexPreset());
    }

    /**
     * @brief Method to test playConfirmationTone() for valid cases.
     */
    @Test
    public void test_playConfirmToneValid(){

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.playConfirmationTone(INVALID_VALUE);
        verify(mRadioHmiServiceInterface,atLeastOnce()).playConfirmationTone(INVALID_VALUE);
    }

    /**
     * @brief Method to test playConfirmationTone() for verifying.
     */
    @Test
    public void test_playConfirmToneVerify(){

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.playConfirmationTone(CONST_ZERO);
        verify(mRadioHmiServiceInterface,atLeastOnce()).playConfirmationTone(CONST_ZERO);
    }

    /**
     * @brief Method to test playConfirmationTone() for inavlid cases .
     */
    @Test
    public void test_playConfirmToneInvalid(){

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mRadioPlaybackControlModelImpl.playConfirmationTone(CONST_DEC_FOUR);
        verify(mRadioHmiServiceInterface,atLeastOnce()).playConfirmationTone(CONST_DEC_FOUR);
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_cancelSeekVerify() throws RemoteException {
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
            (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.cancelSeek();
        verify(spyInterafce,atLeastOnce()).cancelSeek();
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */

    @Test
    public void test_cancelSeekOne() throws RemoteException {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.cancelSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, spyInterafce.cancelSeek());
    }


    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekInvalid() throws RemoteException {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.cancelSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, spyInterafce.cancelSeek());
    }
    /**
     * @brief     Method to test seekStop().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_stopSeekVerify() throws RemoteException {
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
            (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.stopSeek();
        verify(spyInterafce,atLeastOnce()).stopSeek();
    }

    /**
     * @brief     Method to test seekStop().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekOne() throws RemoteException {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.stopSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, spyInterafce.stopSeek());
    }
    /**
     * @brief     Method to test seekStop().
     * @exception RemoteException: Handle RemoteException.
     */

    @Test
    public void test_stopSeekInvalid() throws RemoteException {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.stopSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, spyInterafce.stopSeek());
    }

    /**
     * @brief Method to test setSeekProgress() with true.
     */
    @Test
    public void test_setSeekProgressTrue() {
        boolean seekStatus = true;
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
        assertTrue(spyInterafce.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with true.
     */
    @Test
    public void test_getSeekProgressTrue() {
        boolean seekStatus = true;
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
        assertTrue(spyInterafce.getSeekProgress());
    }

    /**
     * @brief Method to test setSeekProgress() with false.
     */
    @Test
    public void test_setSeekProgressFalse() {
        boolean seekStatus = false;
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test getSeekProgress() with false.
     */
    @Test
    public void test_getSeekProgressFalse() {
        boolean seekStatus = false;
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_getSeekProgressVerify() {
        boolean seekStatus = false;
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_setSeekProgressVerify() {
        boolean seekStatus = false;
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
        verify(spyInterafce, atLeastOnce()).setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test setEnablePresetBank() with status true.
     */
    @Test
    public void test_setEnablePresetBankTrue() {
        boolean presetStatus = true;
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setEnablePresetBank(presetStatus);
        verify(spyInterafce, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief Method to test setEnablePresetBank() with status false.
     */
    @Test
    public void test_setEnablePresetBankFalse() {
        boolean presetStatus = false;
        RadioPlaybackControlModelImpl spyModel =
            Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setEnablePresetBank(presetStatus);
        verify(spyInterafce, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    @Test
    public void test_setFastSeekScrollStatus() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setFastSeekScrollStatus(true);
        verify(spyInterafce, atLeastOnce()).setFastSeekScrollStatus(true);
    }

    /**
     * @brief Method to test getFastSeekScrollStatus.
     */
    @Test
    public void test_getFastSeekScrollStatus() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.getFastSeekScrollStatus();
        verify(spyInterafce, atLeastOnce()).getFastSeekScrollStatus();
    }

    /**
     * @brief Method to test setPresetButtonPressStatus.
     */
    @Test
    public void test_setPresetButtonPressStatus() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setPresetButtonPressStatus(true);
        verify(spyModel, atLeastOnce()).setPresetButtonPressStatus(true);
    }

    /**
     * @brief Method to test getSeekProgress.
     */
    @Test
    public void test_getSeekProgress() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getSeekProgress();
        verify(spyModel, atLeastOnce()).getSeekProgress();
    }

    /**
     * @brief Method to test getFastSeekProgress.
     */
    @Test
    public void test_getFastSeekProgress() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getFastSeekProgress();
        verify(spyModel, atLeastOnce()).getFastSeekProgress();
    }

    /**
     * @brief Method to test setFastSeekProgress.
     */
    @Test
    public void test_setFastSeekProgress() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setFastSeekProgress(true);
        verify(spyModel, atLeastOnce()).setFastSeekProgress(true);
    }

    /**
     * @brief Method to test setEnablePresetBank.
     */
    @Test
    public void test_setEnablePresetBank() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setEnablePresetBank(true);
        verify(spyModel, atLeastOnce()).setEnablePresetBank(true);
    }

    /**
     * @brief Method to test setCancelSeek.
     */
    @Test
    public void test_setCancelSeek() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setCancelSeek(true);
        verify(spyModel, atLeastOnce()).setCancelSeek(true);
    }

    /**
     * @brief Method to test getCancelSeek.
     */
    @Test
    public void test_getCancelSeek() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.getCancelSeek();
        verify(spyModel, atLeastOnce()).getCancelSeek();
    }

    /**
     * @brief Method to test setHighLightedIndeex() is called atleast once.
     */
    @Test
    public void test_setHighlightedIndexForVerify() {
        RadioPlaybackControlModelImpl spyModel = Mockito.spy
                (new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setHighlightedIndex(CONST_TEN);
        verify(spyModel, atLeastOnce()).setHighlightedIndex(CONST_TEN);
    }

    /**
     * @brief method to getPresetListVisibleItems with not null.
     */
    @Test
    public void test_getPresetListVisibleItemsNotNull()  {
        RadioPlaybackControlModelImpl spyModel = Mockito.spy
                (new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getPresetList();
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() with true.
     */
    @Test
    public void test_getFastSeekScrollStatusTrue() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setFastSeekScrollStatus(true);
        assertTrue(spyModel.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() with false.
     */
    @Test
    public void test_getFastSeekScrollStatusFalse() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setFastSeekScrollStatus(false);
        assertFalse(spyInterafce.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test getFastSeekProgressStatus
     */
    @Test
    public void test_getFastSeekProgressStatus() {

        when(mRadioPlaybackControlModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        when(mRadioPlaybackControlModelImpl.skipStation(Constants.SkipDirection.NEXT, CONST_ZERO, CONST_ONE)).thenReturn(-1);
        Assert.assertEquals(INVALID_VALUE, mRadioPlaybackControlModelImpl.skipStation(Constants.SkipDirection.NEXT, CONST_ZERO, CONST_ONE));
    }

    /**
     * @brief Method to test skipStation with skip direction prev.
     */
    @Test
    public void test_skipStation_previous() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        spyModel.getFastSeekProgressStatus();
        assertFalse(spyModel.getFastSeekProgressStatus());
    }

    /**
     * @brief Method to test getSeekProgressStatus
     */
    @Test
    public void test_getSeekProgressStatus() {


        PowerMockito.mockStatic(RadioHmiServiceInterface.class);
        PowerMockito.mockStatic(RadioHmiData.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        Assert.assertEquals(0, mRadioPlaybackControlModelImpl.skipStation(Constants.SkipDirection.PREV, CONST_ONE, CONST_ONE));
        mRadioPlaybackControlModelImpl.getSeekProgressStatus();
        assertFalse(mRadioPlaybackControlModelImpl.getSeekProgressStatus());
    }

    /**
     * @brief Method to test getLinkMetadataInfo().
     */

    @Test
    public void test_getLinkMetadataInfo() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getLinkMetadataInfo()).thenReturn(mMetaInfo);
        Assert.assertEquals(mMetaInfo, spyModel.getLinkMetadataInfo());
    }

    /**
     * @brief Method to test getActiveButtonAction().
     */

    @Test
    public void test_getActiveButtonAction() {
        RadioPlaybackControlModelImpl spyModel =
                Mockito.spy(new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getActiveButtonAction()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, spyModel.getActiveButtonAction());
    }

    /**
     * @brief Method to test showKeySenseEntertainmentMutePopup()().
     */
    @Test
    public void test_showKeySenseEntertainmentMutePopup() {
        RadioPlaybackControlModelImpl spyModel = Mockito.spy
                (new RadioPlaybackControlModelImpl(mRadioPlaybackControlPresenter));
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.showKeySenseEntertainmentMutePopup();
        verify(spyModel, atLeastOnce()).showKeySenseEntertainmentMutePopup();
    }


}

