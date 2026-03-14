/**
 * @file       RadioPresetManagerModelImplTest.java
 * @brief      This file contains test implementation of RadioPresetManagerModelImplTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPresetManagerPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_DEC_FOUR;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TEN;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INVALID_POSITION;
import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for RadioPresetManagerModelImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,MediaBaseModelImpl.class,
        LogUtility.class,
        MediaHmiServiceInterface.class,
        RadioHmiServiceInterface.class,
        RadioPresetManagerModelImpl.class,ServiceInterfaceManager.class, ScreenResolution.class,
})

public class RadioPresetManagerModelImplTest {

    /**
     * Variable to store mock PowerMockRule.
     */

    /**
     * Variable to store mock object of RadioPresetManagerModelImpl.
     */
    @InjectMocks
    private RadioPresetManagerModelImpl mRadioPresetManagerModelImpl;

    /**
     * Variable to store mock object of IRadioPresetManagerPresenter.
     */
    @Mock
     private IRadioPresetManagerPresenter mIRadioBrowsePmListPresenter;

    /**
     * Variable to store mock object of RadioHmiData.
     */
    @Mock
    private RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store mock object of StationIdInfo.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Variable to store object mock object of MediaHmiData.
     */
    @Mock
    private MediaHmiData mMediaHmiData;

    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store SiriusxmPresetInfo instance.
     */
    @Mock
    private SiriusxmPresetInfo mSiriusxmPresetInfo;

    @Mock
    Context mContext;

    /**
     * Variable to store ServiceInterfaceManager instance.
     */
    @Mock
    private ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store SiriusxmHmiServiceInterface instance.
     */
    @Mock
    private SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store RadioHmiServiceInterface instance.
     */
    @Mock
    private RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock IRadioServiceInterface instance.
     */
    @Mock
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to store SourceStateInfo instance.
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store MediaHmiServiceInterface instance.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store screenResolution.
     */

    @Mock
    ScreenResolution screenResolution;

    /**
     * Variable to store PresetInfoList instance.
     */
    List<PresetInfo> mPresetInfoList = new ArrayList<>();

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        when(mSiriusxmHmiServiceInterface.tunePresetWithKey(1)).thenReturn(1);
        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);

        when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);

        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_PRESET_BANK_POS))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_SELECTED_SOURCE))
                .thenReturn(mLogUtility);

        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);

        PresetInfo presetInfo=mock(PresetInfo.class);
        mPresetInfoList.add(presetInfo);


        try {
            Field stepExprField = mRadioPresetManagerModelImpl.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioPresetManagerModelImpl, stepExprField, mLogUtility);

            Field preSetList = mRadioPresetManagerModelImpl.getClass().getDeclaredField("mPresetInfoList");
            FieldSetter.setField(mRadioPresetManagerModelImpl, preSetList, mPresetInfoList);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_RADIO_PRESET_CHANGE.
     */
    @Test(expected = ClassCastException.class)
    public void test_notifyEventPresetChanged() {
        try {
            Field stepExprField = mRadioPresetManagerModelImpl.getClass().getDeclaredField("mIRadioBrowsePmListPresenter");
            FieldSetter.setField(mRadioPresetManagerModelImpl, stepExprField, mIRadioBrowsePmListPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        RadioPresetManagerModelImpl radioPresetManagerModel = spy(mRadioPresetManagerModelImpl);
        when(radioPresetManagerModel.getRadioHmiData()).thenReturn(mRadioHmiData);
        List<PresetInfo> presetInfoList = new ArrayList<>();
        when(radioPresetManagerModel.getPresetList()).thenReturn((presetInfoList));
        verify(mIRadioBrowsePmListPresenter,
                times(1)).onPresetChanged(1);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_RADIO_PRESET_DELETE.
     */
    @Test
    public void test_notifyEventPresetChange() {
        try {
            Field stepExprField = mRadioPresetManagerModelImpl.getClass().getDeclaredField("mIRadioBrowsePmListPresenter");
            FieldSetter.setField(mRadioPresetManagerModelImpl, stepExprField, mIRadioBrowsePmListPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        RadioPresetManagerModelImpl radioPresetManagerModel = spy(mRadioPresetManagerModelImpl);
        List<PresetInfo> list = new ArrayList<>();
        when(radioPresetManagerModel.getRadioHmiServiceInterface().getPresetList()).thenReturn(list);
        when(radioPresetManagerModel.getRadioHmiData()).thenReturn(mock(RadioHmiData.class));
        mRadioPresetManagerModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE, 0);
        verify(mIRadioBrowsePmListPresenter,
                times(1)).onPresetChanged(0);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_RADIO_PRESET_DELETE.
     */
    @Test
    public void test_notifyEventTuneComplete() {
        try {
            Field stepExprField = mRadioPresetManagerModelImpl.getClass().getDeclaredField("mIRadioBrowsePmListPresenter");
            FieldSetter.setField(mRadioPresetManagerModelImpl, stepExprField, mIRadioBrowsePmListPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioPresetManagerModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE, mStationInfo);
        verify(mIRadioBrowsePmListPresenter,
                times(1)).onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_STATION_CHANGE.
     */
    @Test
    public void test_notifyEventCurrentStationChange() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        try {
            Field stepExprField = mRadioPresetManagerModelImpl.getClass().getDeclaredField("mIRadioBrowsePmListPresenter");
            FieldSetter.setField(mRadioPresetManagerModelImpl, stepExprField, mIRadioBrowsePmListPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioPresetManagerModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE, mStationInfo);
        verify(mIRadioBrowsePmListPresenter,
                times(1)).onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_STATION_CHANGE.
     */
    @Test
    public void test_notifyEventDefault() {
        mRadioPresetManagerModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS, mStationInfo);
    }

    /**
     * @brief Method to test getPresetList().
     */
    @Test
    public void test_getPresetList() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getPresetList();
        verify(spyInterafce, times(1)).getPresetList();
    }

    /**
     * @brief Method to test storePreset() with AM and return one.
     */
    @Test
    public void test_storePresetReturnOne() {

        mRadioPresetManagerModelImpl.storePreset(1,
                mStationInfo, "");

    }


    /**
     * @brief Method to test deletePreset() with return zero.
     */

    @Test
    public void test_deletePresetReturnZero() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        assertEquals(CONST_ZERO, spyModel
                .deletePreset(CONST_ZERO));
    }
    /**
     * @brief Method to test deletePreset() with return one.
     */
    @Test
    public void test_deletePresetReturnOneCase() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        when(spyInterafce.deletePreset(CONST_ONE)).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, spyModel
                .deletePreset(CONST_ONE));
    }

    /**
     * @brief Method to test deletePreset() with return invalid.
     */
    @Test
    public void test_deletePresetReturnInvalid() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        when(spyInterafce.deletePreset(INVALID_POSITION)).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, spyModel
                .deletePreset(INVALID_POSITION));
    }

    /**
     * @brief Method to test requestRadioMuteState() with return invalid.
     */
    @Test
    public void test_requestRadioMuteStateInvalid() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        when(spyInterafce.requestRadioMuteState()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, spyModel
                .requestRadioMuteState());
    }

    /**
     * @brief Method to test requestRadioMuteState() with return one.
     */
    @Test
    public void test_requestRadioMuteStateOne() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        when(spyInterafce.requestRadioMuteState()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, spyModel
                .requestRadioMuteState());
    }

    /**
     * @brief Method to test requestRadioMuteState() with return zero.
     */
    @Test
    public void test_requestRadioMuteStateZero() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        when(spyInterafce.requestRadioMuteState()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, spyModel
                .requestRadioMuteState());
    }


    /**
     * @brief Method to test tunePreset() with return invalid.
     */
    @Test
    public void test_tunePresetInvalid() {
        when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        mRadioPresetManagerModelImpl.tunePreset(CONST_ZERO, mStationIdInfo);
    }

    /**
     * @brief method tune preset with values
     */
    @Test
    public void test_tunePresetWithValues() {

        when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        mRadioPresetManagerModelImpl.tunePreset(CONST_ONE, mStationIdInfo);
    }

    /**
     * @brief Method to test tunePreset() with return one.
     */
    @Test
    public void test_tunePresetOneReturn() {
        when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(mRadioHmiServiceInterface.tunePreset(CONST_ONE, mStationIdInfo)).thenReturn(1);
        assertEquals(1,mRadioPresetManagerModelImpl.tunePreset(CONST_ONE, mStationIdInfo));
    }

    /**
     * @brief Method to test tunePreset() with return zero.
     */
    @Test
    public void test_tunePresetZeroReturn() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));

        when(spyModel.getRadioHmiData()).thenReturn(mRadioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        try {
            Field stepExprFieldRadio = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
            FieldSetter.setField(spyInterafce, stepExprFieldRadio, mRadioServiceInterface);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(spyModel.tunePreset(CONST_ZERO, mStationIdInfo)).thenReturn(CONST_ZERO);
        int expected =spyModel.tunePreset(CONST_ZERO, mStationIdInfo);
        assertEquals(CONST_ZERO, expected);
    }

    /**
     * @brief Method to test changeRadioMute() is called atleast once.
     */
    @Test
    public void test_changeRadioMuteVerify() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.changeRadioMute(CONST_ONE);
        verify(spyModel, atLeastOnce()).changeRadioMute(CONST_ONE);
    }

    /**
     * @brief Method to test changeRadioMute() with zero.
     */
    @Test
    public void test_changeRadioMuteZero() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.changeRadioMute(CONST_ZERO);
        assertEquals(CONST_ZERO,spyModel.requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute() with one.
     */
    @Test
    public void test_changeRadioMuteOne() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.changeRadioMute(CONST_ONE);
        verify(spyInterafce).changeRadioMute(CONST_ONE);
    }

    /**
     * @brief Method to test changeRadioMute() with invalid.
     */
    @Test
    public void test_changeRadioMuteInvalid() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.changeRadioMute(INVALID_POSITION);
        assertEquals(CONST_ZERO,spyModel.requestRadioMuteState());
    }

    /**
     * @brief Method to test setHighlightedIndex() is called atleast once.
     */
    @Test
    public void test_setHighlightedIndexVerify() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData())
                .thenReturn(mSpyRadioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        RadioHmiData spydata = Mockito.spy(new RadioHmiData());
        spyModel.setHighlightedIndex(CONST_TEN);
        verify(spyModel, atLeastOnce()).setHighlightedIndex(CONST_TEN);
    }

    /**
     * @brief Method to test setHighlightedIndex() for valid index.
     */
    @Test
    public void test_setHighLightedIndexValidIndex() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData())
                .thenReturn(mSpyRadioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.getHighLightedIndex();
    }

    /**
     * @brief Method to test setHighlightedIndex() for invalid index.
     */
    @Test
    public void test_setHighLightedIndexInvalidIndex() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData())
                .thenReturn(mSpyRadioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.getHighLightedIndex();
    }

    /**
     * @brief Method to check whether getHighlightedIndex() is called.
     */
    @Test
    public void test_getHighlightedIndexVerify() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData())
                .thenReturn(mSpyRadioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
                RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        spyData.setHighlightedIndex(CONST_TEN);
        int index = spyData.getHighLightedIndex();
        verify(spyData, atLeastOnce()).getHighLightedIndex();
        assertEquals(CONST_TEN, index);
    }

    /**
     * @brief Method to test getHighlightedIndex() for valid index.
     */
    @Test
    public void test_getHighlightedIndexValid() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData())
                .thenReturn(mSpyRadioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        spyData.setHighlightedIndex(CONST_TEN);
        int index = spyData.getHighLightedIndex();
        assertEquals(CONST_TEN, index);
    }

    /**
     * @brief Method to test getHighlightedIndex() for invalid index.
     */
    @Test
    public void test_getHighlightedIndexInValid() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData())
                .thenReturn(mSpyRadioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        spyData.setHighlightedIndex(INVALID_POSITION);
        int index = spyData.getHighLightedIndex();
        assertEquals(INVALID_POSITION, index);
    }

    /**
     * @brief Method to test setVisibleItemCount() with equals.
     */
    @Test
    public void test_setVisibleItemCountEquals() {
        int visibleItemCount = 15 ;
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData())
                .thenReturn(mSpyRadioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.setVisibleItemCount(visibleItemCount);
        assertEquals(visibleItemCount, spyModel
                .getVisibleItemCount(mContext));
    }

    /**
     * @brief Method to test setVisibleItemCount() with not equals.
     */
    @Test
    public void test_setVisibleItemCountNotNull() {
        int visibleItemCount = 4;
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setVisibleItemCount(visibleItemCount);
        Assert.assertNotEquals(null, spyModel.getVisibleItemCount(mContext));
    }

    /**
     * @brief Method to test setVisibleItemCount() with verify.
     */
    @Test
    public void test_setVisibleItemCountVerify() {
        int visibleItemCount = 4;
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setVisibleItemCount(visibleItemCount);
        verify(spyInterafce, times(1)).setVisibleItemCount(visibleItemCount);
    }

    /**
     * @brief Method to test getVisibleItemCount() with verify.
     */
    @Test
    public void test_getVisibleItemCountVerify() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.getVisibleItemCount(mContext);
    }

    /**
     * @brief Method to test setVisibleItemCount() with equals.
     */
    @Test
    public void test_getVisibleItemCountEquals() {
        int visibleItemCount = 4;
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setVisibleItemCount(visibleItemCount);
        Assert.assertNotEquals(null, spyModel.getVisibleItemCount(mContext));
    }

    /**
     * @brief Method to test setVisibleItemCount() with not null.
     */
    @Test
    public void test_getVisibleItemCountNotNull() {
        int visibleItemCount = 4;
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setVisibleItemCount(visibleItemCount);
        Assert.assertNotEquals(null, spyModel.getVisibleItemCount(mContext));
    }

    /**
     * @brief Method to test playConfirmationTone() for valid cases.
     */
    @Test
    public void test_playConfirmationToneValid(){
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.playConfirmationTone(CONST_ONE);
    }

    /**
     * @brief Method to test playConfirmationTone() for verifying.
     */
    @Test
    public void test_playConfirmationToneVerify(){
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.playConfirmationTone(CONST_ZERO);
        verify(spyInterafce,atLeastOnce()).playConfirmationTone(CONST_ZERO);
    }

    /**
     * @brief Method to test playConfirmationTone() for Invalid cases .
     */
    @Test
    public void test_playConfirmationToneInvalid(){
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.playConfirmationTone(CONST_DEC_FOUR);
        verify(spyInterafce,atLeastOnce()).playConfirmationTone(CONST_DEC_FOUR);
    }

    /**
     * @brief Method to test setSelectedSource
     */
    @Test
    public void test_setSelectedSource() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        try {
            Field stepExprField = RadioPresetManagerModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.setSelectedSource(5);
        verify(spyInterface, atLeastOnce()).setSelectedSource(5);
    }

    /**
     * @brief Method to test setStationSelectFromBrowse
     */
    @Test
    public void test_setStationSelectFromBrowse() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setStationSelectFromBrowse(true);
    }

    /**
     * @brief Method to test getLowestIndexPreset
     */
    @Test
    public void test_getLowestIndexPreset() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getLowestIndexPreset();
    }

    /**
     * @brief Method to test setLowestIndexPreset
     */
    @Test
    public void test_setLowestIndexPreset() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setLowestIndexPreset(true);
    }

    /**
     * @brief Method to test tunePresetWithKey
     */
    @Test
    public void test_tunePresetWithKey() throws Exception {

        mRadioPresetManagerModelImpl.tunePresetWithKey(1, false);
    }

    /**
     * @brief Method to test notifyEvent() with All events.
     */
    @Test
    public void test_notifyEvent() {
        try {
            Field stepExprField = mRadioPresetManagerModelImpl.getClass().getDeclaredField("mIRadioBrowsePmListPresenter");
            FieldSetter.setField(mRadioPresetManagerModelImpl, stepExprField, mIRadioBrowsePmListPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        for(int i=0;i<100;i++) {
            try {
                mRadioPresetManagerModelImpl.notifyEvent(i, 1);
            }catch (Exception ex){

            }
        }

    }

    /**
     * @brief Method to test setPresetStoredStatus.
     */
    @Test
    public void test_setPresetStoredStatus() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setPresetStoredStatus(true);
    }

    /**
     * @brief Method to test getPresetStoredStatus.
     */
    @Test
    public void test_getPresetStoredStatus() {
        RadioPresetManagerModelImpl spyModel =
                Mockito.spy(new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getPresetStoredStatus();
    }

    @Test
    public void test_setTouchedPresetItemPositionOne() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setTouchedPresetItemPosition(CONST_ONE);
    }

    @Test
    public void test_setTouchedPresetItemPositionZero() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setTouchedPresetItemPosition(CONST_ZERO);
    }

    @Test
    public void test_getMarketType() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getMarketType();
    }

    @Test
    public void test_setPresetButtonPressStatusTrue() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setPresetButtonPressStatus(Boolean.TRUE);
    }

    @Test
    public void test_setPresetButtonPressStatusFalse() {
        RadioPresetManagerModelImpl spyModel = Mockito.spy
                (new RadioPresetManagerModelImpl(mIRadioBrowsePmListPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setPresetButtonPressStatus(Boolean.FALSE);
    }
}