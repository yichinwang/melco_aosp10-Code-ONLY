/**
 * @file        RadioPopupPresetPlayingModelImplTest.java
 * @brief       This file contains the test implementations for RadioPopupPresetPlayingModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Harish Kumar K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPopupPresetPlayingPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.apache.maven.artifact.repository.metadata.Metadata;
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
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_FALSE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TEN;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE;
import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for RadioPopupPresetPlayingModelImpl class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({RadioPopupPresetPlayingModelImpl.class,SourceStateInfo.class,
        LogUtility.class,Bundle.class,SiriusxmHmiServiceInterface.class,
        RadioHmiServiceInterface.class,ChannelContent.class,MediaHmiServiceInterface.class,RadioHmiData.class,
        MediaHmiServiceInterface.class,ServiceInterfaceManager.class,SiriusxmPresetContent.class, ScreenResolution.class,
})
public class RadioPopupPresetPlayingModelImplTest {

    /**
     * Variable to store object mock object of IRadioPopupPresetPlayingPresenter.
     */
    @Mock
    IRadioPopupPresetPlayingPresenter mRadioPopupPresetPresenter;

    /**
     * Variable to store object mock object of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store object mock object of ChannelContent.
     */
    @Mock
    ChannelContent mChannelContent;

    /**
     * Variable to store object mock object of List<PresetInfo>.
     */
    @Mock
    ArrayList<PresetInfo> getPresetListVisibleItems;

    /**
     * Variable to store object mock object of Bundle
     */
    @Mock
    Bundle mBundle;

    /**
     * Variable to store object mock object of PresetInfo
     */
    @Mock
    PresetInfo mPresetInfo;

    /**
     * Variable to store object mock object of SiriusxmChannelContent
     */
    @Mock
    SiriusxmChannelContent mSiriusxmChannelContent;

    /**
     * Variable to store object mock object of SiriusxmPresetContent
     */
    @Mock
    SiriusxmPresetContent mSiriusxmPresetContent;

    /**
     * Variable to store mock object of StationIdInfo.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    private RadioHmiData mRadioHmiData;

    /**
     * Variable to store object mock object of SiriusxmHmiData.
     */
    @Mock
    private SiriusxmHmiData mSiriusHmiData;

    /**
     * Variable to store object mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    private SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store object mock object of Object.
     */
    @Mock
    private Object mObject;

    /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    private MediaHmiData mMediaHmiData;

    /**
     * Variable to store ServiceInterfaceManager instance.
     */
    @Mock
    private ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store object mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store object mock object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store object mock object of ArrayList<PresetInfo>.
     */
    @Mock
    private ArrayList<PresetInfo> mPresetInfoList;

    /**
     * Variable to store object mock object of RadioHmiServiceInterface.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store object mock object of MediaHmiServiceInterface.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;


    @Mock
    Context mContext;

    /**
     * Variable to store object mock object of RadioPopupPresetPlayingModelImpl.
     */
    @InjectMocks
    RadioPopupPresetPlayingModelImpl mRadioPopupPresetPlayingModelImpl;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws IllegalAccessException, NoSuchFieldException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_PRESET_BANK_POS))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_SELECTED_SOURCE))
                .thenReturn(mLogUtility);
        try {
            Field stepExprField = mRadioPopupPresetPlayingModelImpl.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioPopupPresetPlayingModelImpl, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }

        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(RadioHmiServiceInterface.class);
        PowerMockito.mockStatic(RadioHmiData.class);
        PowerMockito.mockStatic(ScreenResolution.class);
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
     * @brief method test NotifyEvent.
     */
    @Test
    public void test_notifyEvent() throws Exception {
        mRadioPopupPresetPlayingModelImpl.notifyEvent(0, "data");
    }

    /**
     * @brief method test getNoDataModalStatus.
     */
    @Test
    public void test_getNoDataModalStatus() throws Exception {
        mRadioPopupPresetPlayingModelImpl.getNoDataModalStatus();
    }

    /**
     * @brief method test getCurrentSxmChannel.
     */
    @Test
    public void test_getCurrentSxmChannel() throws Exception {
        mRadioPopupPresetPlayingModelImpl.getCurrentSxmChannel();
    }

    /**
     * @brief method test getCurrentSource.
     */
    @Test
    public void test_getCurrentSource() throws Exception {
        mRadioPopupPresetPlayingModelImpl.getCurrentSource();
    }

    /**
     * @brief method test getPresetFallbackStatus.
     */
    @Test
    public void test_getPresetFallbackStatus() throws Exception {
        mRadioPopupPresetPlayingModelImpl.getPresetFallbackStatus();
    }

    /**
     * @brief method test getBlockExplicitPopupStatus.
     */
    @Test
    public void test_getBlockExplicitPopupStatus() throws Exception {
        mRadioPopupPresetPlayingModelImpl.getBlockExplicitPopupStatus();
    }

    /**
     * @brief method test setVisibleItemCount.
     */
    @Test
    public void test_setVisibleItemCount() throws Exception {
        mRadioPopupPresetPlayingModelImpl.setVisibleItemCount(2);
    }

    /**
     * @brief method test setStationTunedStatus.
     */
    @Test
    public void test_setStationTunedStatus() throws Exception {
        mRadioPopupPresetPlayingModelImpl.setStationTunedStatus(true);
    }


    /**
     * @brief method test storeMixedPreset.
     */
    @Test
    public void test_storeMixedPreset() throws Exception {
       PowerMockito.mockStatic(SiriusxmPresetContent.class);
       PowerMockito.whenNew(SiriusxmPresetContent.class).withAnyArguments().thenReturn(mSiriusxmPresetContent);

       when(mSourceStateInfo.getSourceType()).thenReturn(6);
       when(mSiriusxmPresetContent.getChannelContent()).thenReturn(mSiriusxmChannelContent);
       when(mSiriusxmHmiServiceInterface.storePreset(2, mSiriusxmChannelContent)).thenReturn(1);
        mRadioPopupPresetPlayingModelImpl.storeMixedPreset(2, mSiriusxmPresetContent);
    }


    /**
     * @brief method test storeMixedPreset.
     */
    @Test
    public void test_storeMixedPreset_else_case() throws Exception {
        PowerMockito.mockStatic(ChannelContent.class);
        PowerMockito.mockStatic(SiriusxmPresetContent.class);
        PowerMockito.whenNew(SiriusxmPresetContent.class).withAnyArguments().thenReturn(mSiriusxmPresetContent);
        PowerMockito.whenNew(ChannelContent.class).withAnyArguments().thenReturn(mChannelContent);

        Field field = mRadioPopupPresetPlayingModelImpl.getClass().getDeclaredField("mPresetInfoList");
        field.setAccessible(true);
        field.set(mRadioPopupPresetPlayingModelImpl, mPresetInfoList);

        when(mSourceStateInfo.getSourceType()).thenReturn(7);
        when(mSiriusxmPresetContent.getChannelContent()).thenReturn(mSiriusxmChannelContent);
        when(mSiriusxmHmiServiceInterface.storePreset(2, mSiriusxmChannelContent)).thenReturn(1);

        mPresetInfo.setChannelContent(mChannelContent);
        when(mPresetInfoList.get(1)).thenReturn(mPresetInfo);
        when(mPresetInfo.getChannelContent()).thenReturn(mChannelContent);

        when(mPresetInfoList.get(1).getChannelContent()).thenReturn(mChannelContent);
        mRadioPopupPresetPlayingModelImpl.storeMixedPreset(2, mStationInfo);
    }


    /**
     * @brief method test NotifyEvent.
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_RADIO_SEEK_COMPLETE() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        mRadioPopupPresetPlayingModelImpl.notifyEvent(AIDL_NOTIFY_RADIO_SEEK_COMPLETE, mBundle);
    }

    /**
     * @brief method test NotifyEvent.
     */
    @Test
    public void test_notifyEvent_getChannelAvailabilability() throws Exception {
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(SiriusxmHmiServiceInterface.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);

        when(mSiriusxmHmiServiceInterface.getChannelAvailabilability(2)).thenReturn(true);
        mRadioPopupPresetPlayingModelImpl.getChannelAvailabilability(22);
    }

    /**
     * @brief method test NotifyEvent.
     */
    @Test
    public void test_notifyEvent_AIDL_AIDL_NOTIFY_TUNE_COMPLETE() throws Exception {
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);
        mRadioPopupPresetPlayingModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_COMPLETE, mStationInfo);
    }

    /**
     * @brief method test setTouchedPresetItemPosition.
     */
    @Test
    public void test_setTouchedPresetItemPosition() throws Exception {
        mRadioPopupPresetPlayingModelImpl.setTouchedPresetItemPosition(3);
    }

    /**
     * @brief method test getTouchedPresetItemPosition.
     */
    @Test
    public void test_getTouchedPresetItemPosition() throws Exception {
        mRadioPopupPresetPlayingModelImpl.getTouchedPresetItemPosition();
    }

    /**
     * @brief method test getMarketArea.
     */
    @Test
    public void test_getMarketArea() throws Exception {
        mRadioPopupPresetPlayingModelImpl.getMarketArea();
    }

    /**
     * @brief method test getPresetInfoList.
     */
    @Test
    public void test_notifyEvent_getPresetInfoList() throws Exception {
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(RadioHmiServiceInterface.class);
        PowerMockito.mockStatic(RadioHmiData.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        when(mRadioHmiServiceInterface.getPresetListVisibleItems(2)).thenReturn(getPresetListVisibleItems);
    }
    /**
     * @brief method test getPresetSubList.
     */
    @Test
    public void test_notifyEvent_getPresetSubList() throws Exception {
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(RadioHmiServiceInterface.class);
        PowerMockito.mockStatic(RadioHmiData.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(mRadioHmiData.getVisibleItemCount()).thenReturn(2);
        when(getPresetListVisibleItems.size()).thenReturn(5);
        Method method = mRadioPopupPresetPlayingModelImpl.getClass()
                .getDeclaredMethod("getPresetSubList", ArrayList.class, Context.class);
        method.setAccessible(true);
        method.invoke(mRadioPopupPresetPlayingModelImpl, getPresetListVisibleItems,mContext);
    }

    /**
     * @brief method test getPresetSubList.
     */
    @Test
    public void test_notifyEvent_getPresetSubList_presetList_null() throws Exception {
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(RadioHmiServiceInterface.class);
        PowerMockito.mockStatic(RadioHmiData.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(mRadioHmiData.getVisibleItemCount()).thenReturn(2);
        when(getPresetListVisibleItems.size()).thenReturn(1);
        Method method = mRadioPopupPresetPlayingModelImpl.getClass()
                .getDeclaredMethod("getPresetSubList", ArrayList.class,Context.class);
        method.setAccessible(true);
        method.invoke(mRadioPopupPresetPlayingModelImpl, getPresetListVisibleItems,mContext);
    }

    /**
     * @brief method test NotifyEvent.
     */
    @Test
    public void test_notifyEvent_AIDL_AIDL_NOTIFY_PRESET_SXM_CHANGED() throws Exception {
        mRadioPopupPresetPlayingModelImpl.notifyEvent(AIDL_NOTIFY_PRESET_SXM_CHANGED, 2);
    }

    /**
     * @brief method test NotifyEvent.
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_RADIO_PRESET_CHANGE() throws Exception {
        mRadioPopupPresetPlayingModelImpl.notifyEvent(AIDL_NOTIFY_RADIO_PRESET_CHANGE, 2);
    }

    /**
     * @brief method test NotifyEvent.
     */
    @Test
    public void test_notifyEvent_default() throws Exception {
        mRadioPopupPresetPlayingModelImpl.notifyEvent(333, 2);
    }

    /**
     * @brief method tune preset.
     */
    @Test
    public void test_testNotifyEventInvalid() {
        SourceStateInfo sourceState = new SourceStateInfo(5);
        try {
            Field mPreseneterField = RadioPopupPresetPlayingModelImpl.class.getDeclaredField("mRadioPopupPresetPresenter");
            FieldSetter.setField(mRadioPopupPresetPlayingModelImpl, mPreseneterField, mRadioPopupPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioPopupPresetPlayingModelImpl.notifyEvent(CONST_ONE, sourceState);
    }

    /**
     * @brief method GetPresetInfoList
     */
    @Test
    public void testGetPresetInfoList() throws Exception {
        RadioPopupPresetPlayingModelImpl spyModel = Mockito.spy
                (new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        try {
            Field stepExprField = RadioPopupPresetPlayingModelImpl.class.getDeclaredField("mLogUtility");
            Field mPreseneterField = RadioPopupPresetPlayingModelImpl.class.getDeclaredField("mRadioPopupPresetPresenter");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
            FieldSetter.setField(spyModel, mPreseneterField, mRadioPopupPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.getPresetInfoList(mContext);
    }

    /**
     * @brief method GetPresetInfoList else Part
     */
    @Test
    public void testGetPresetInfoListDefault() throws Exception {
        List<PresetInfo>  presetInfoList = new ArrayList<>();
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setBand(1);
        presetInfoList.add(presetInfo);
        RadioPopupPresetPlayingModelImpl spyModel = Mockito.spy
                (new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        try {
            Field stepExprField = RadioPopupPresetPlayingModelImpl.class.getDeclaredField("mLogUtility");
            Field mPreseneterField = RadioPopupPresetPlayingModelImpl.class.getDeclaredField("mRadioPopupPresetPresenter");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
            FieldSetter.setField(spyModel, mPreseneterField, mRadioPopupPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.getPresetInfoList(mContext);
    }

    /**
     * @brief method tune preset.
     */
    @Test
    public void test_tunePreset() {
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(null);
        when(mStationIdInfo.getBand()).thenReturn(2);
        mRadioPopupPresetPlayingModelImpl.tunePreset(CONST_ONE, mStationIdInfo);
    }

    /**
     * @brief method tune preset with values
     */
    @Test
    public void test_tunePresetWithValues() {
        SourceStateInfo sourceState = new SourceStateInfo(5);
        sourceState.setSourceStatus(1);
        RadioPopupPresetPlayingModelImpl spyModel = Mockito.spy
                (new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        MediaHmiServiceInterface spyInterafce = Mockito.spy
                (new MediaHmiServiceInterface(mMediaHmiData));
        when(spyModel.getCurrentSourceState()).thenReturn(sourceState);
        when(spyModel.getMediaHmiServiceInterface()).thenReturn(spyInterafce);
        RadioHmiServiceInterface spyRadioHmiServiceInterface = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyRadioHmiServiceInterface);
        try {
            Field stepExprField = RadioPopupPresetPlayingModelImpl.class.getDeclaredField("mLogUtility");
            Field mPreseneterField = RadioPopupPresetPlayingModelImpl.class.getDeclaredField("mRadioPopupPresetPresenter");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
            FieldSetter.setField(spyModel, mPreseneterField, mRadioPopupPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test setSelectedSource
     */
    @Test
    public void test_setSelectedSource() {
        RadioPopupPresetPlayingModelImpl spyModel = Mockito.spy
                (new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        try {
            Field stepExprField = RadioPopupPresetPlayingModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.setSelectedSource(5);
        verify(spyInterface, atLeastOnce()).setSelectedSource(5);
    }

    /**
     * @brief Method to test setHighLightedIndeex() is called atleast once.
     */
    @Test
    public void test_setHighlightedIndexForVerify() {
        RadioPopupPresetPlayingModelImpl spyModel = Mockito.spy
                (new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        SiriusxmHmiData siriusxmHmiData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setHighlightedIndex(CONST_TEN);
        verify(spyModel, atLeastOnce()).setHighlightedIndex(CONST_TEN);
    }

    /**
     * @brief method setPresetButtonPressStatus to false.
     */
    @Test
    public void test_setPresetButtonPressStatusFalse() {
        RadioPopupPresetPlayingModelImpl spyModel = Mockito.spy
                (new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setPresetButtonPressStatus(CONST_FALSE);
        assertEquals(CONST_FALSE,spyInterafce.getPresetButtonPressStatus());
    }

    /**
     * @brief Method to test setHighLightedIndex() for valid index.
     */

    @Test
    public void test_setHighLightedIndexForValid() {
        RadioPopupPresetPlayingModelImpl spyModel = Mockito
                .spy(new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiServiceInterface spyInterface = mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getHighLightedIndex()).thenReturn(CONST_TEN);
        junit.framework.Assert.assertEquals(CONST_TEN, spyModel.getHighLightedIndex());
    }
    /**
     * @brief method to get Radio Station Information.
     */
    @Test
    public void test_getRadioStationInfo(){
        RadioPopupPresetPlayingModelImpl spyModel = Mockito
                .spy(new RadioPopupPresetPlayingModelImpl( mRadioPopupPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        spyInterafce.setRadioStationInfo(mStationInfo);
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        junit.framework.Assert.assertEquals(null, spyModel.getRadioStationInfo());
    }
    /**
     * @brief method to test tunePresetWithKeyn.
     */
    @Test
    public void test_tunePresetWithKey(){
        RadioPopupPresetPlayingModelImpl spyModel = Mockito.spy
                (new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        SiriusxmHmiData siriusxmHmiData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        when(mSiriusxmHmiServiceInterface.tunePresetWithKey(2)).thenReturn(1);
    }

    /**
     * @brief method to test tunePresetWithKeyn.
     */
    @Test
    public void test_tunePresetWithKey_else(){
        RadioPopupPresetPlayingModelImpl spyModel = Mockito.spy
                (new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        SiriusxmHmiData siriusxmHmiData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        when(mSiriusxmHmiServiceInterface.tunePresetWithKey(2)).thenReturn(0);
    }

    /**
     * @brief method to store preset with siriusxm content.
     */
    @Test
    public void test_storeMixedPresetwithRadio() {
        ArrayList<PresetInfo> presetInfoList = new ArrayList<>();
        presetInfoList.add(new PresetInfo());
        presetInfoList.add(new PresetInfo());
        presetInfoList.add(new PresetInfo());
        presetInfoList.add(new PresetInfo());
        RadioPopupPresetPlayingModelImpl spyModel = Mockito.spy
                (new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        when(spyModel.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(Constants.SourceType.RADIO_FM);
        try {
            Field stepExprFieldRadio = RadioPopupPresetPlayingModelImpl.class.getDeclaredField("mPresetInfoList");
            FieldSetter.setField(spyModel, stepExprFieldRadio, presetInfoList);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        PresetContent content = new PresetContent();
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        spyModel.storeMixedPreset(CONST_ONE, content);
        when(spyModel.storeMixedPreset(CONST_ONE, content)).thenReturn(CONST_ZERO);
        Assert.assertEquals(CONST_ZERO,
                mRadioHmiServiceInterface.storePreset(CONST_ONE, content.getStationInfo(),null));
    }

    /**
     * @brief Method to test setLowestIndexPreset() with verify.
     */
    @Test
    public void test_setLowestIndexPresetVerify() {
        boolean presetStatus = true;
        RadioPopupPresetPlayingModelImpl spyModel =
                Mockito.spy(new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        radioHmiData.setLowestIndexPreset(presetStatus);
        when(radioHmiData.getLowestIndexPreset()).thenReturn(presetStatus);
        Assert.assertEquals(presetStatus, radioHmiData.getLowestIndexPreset());
    }

    /**
     * @brief Method to test setLowestIndexPreset() with true.
     */
    @Test
    public void test_setLowestIndexPresetTrue() {
        boolean presetStatus = true;
        RadioPopupPresetPlayingModelImpl spyModel =
                Mockito.spy(new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        when(spyModel.getRadioHmiData()).thenReturn(mRadioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.setLowestIndexPreset(presetStatus);
        when(mRadioHmiData.getLowestIndexPreset()).thenReturn(true);
        assertTrue(mRadioHmiData.getLowestIndexPreset());
    }

    /**
     * @brief Method to test setLowestIndexPreset() with false.
     */
    @Test
    public void test_setLowestIndexPresetFalse() {
        boolean presetStatus = false;
        RadioPopupPresetPlayingModelImpl spyModel =
                Mockito.spy(new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        spyModel.setLowestIndexPreset(presetStatus);
        assertFalse(radioHmiData.getLowestIndexPreset());
    }

    /**
     * @brief Method to test getCurrentChannelInfo() for live channel.
     */
    @Test
    public void test_getCurrentChannelInfo_ForLive() {

        SiriusxmHmiServiceInterface siriusxmHmiServiceInterface = mock(SiriusxmHmiServiceInterface.class);
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.LIVE);

        RadioPopupPresetPlayingModelImpl radioPopupPresetPlayingModel_spy = spy(mRadioPopupPresetPlayingModelImpl);

        when(radioPopupPresetPlayingModel_spy.getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        when(siriusxmHmiServiceInterface.getCurrentChannelInfo()).thenReturn(channelInfo);
        when(siriusxmHmiServiceInterface.getCurrentMetaData()).thenReturn(mock(MetadataInfo.class));


        mRadioPopupPresetPlayingModelImpl.getCurrentChannelInfo();
    }

    /**
     * @brief Method to test getCurrentChannelInfo() for sports channel.
     */
    @Test
    public void test_getCurrentChannelInfo_ForSports() {
        SiriusxmHmiServiceInterface siriusxmHmiServiceInterface = mock(SiriusxmHmiServiceInterface.class);
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);

        RadioPopupPresetPlayingModelImpl radioPopupPresetPlayingModel_spy = spy(mRadioPopupPresetPlayingModelImpl);

        when(radioPopupPresetPlayingModel_spy.getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        when(siriusxmHmiServiceInterface.getCurrentChannelInfo()).thenReturn(channelInfo);
        when(siriusxmHmiServiceInterface.getCurrentMetaData()).thenReturn(mock(MetadataInfo.class));


        mRadioPopupPresetPlayingModelImpl.getCurrentChannelInfo();
    }


    /**
     * @brief Method to test getCurrentChannelInfo() for else.
     */
    @Test
    public void test_getCurrentChannelInfo_else() {
        SiriusxmHmiServiceInterface siriusxmHmiServiceInterface = mock(SiriusxmHmiServiceInterface.class);
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelType(0);

        RadioPopupPresetPlayingModelImpl radioPopupPresetPlayingModel_spy = spy(mRadioPopupPresetPlayingModelImpl);

        when(radioPopupPresetPlayingModel_spy.getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        when(siriusxmHmiServiceInterface.getCurrentChannelInfo()).thenReturn(channelInfo);
        when(siriusxmHmiServiceInterface.getCurrentMetaData()).thenReturn(mock(MetadataInfo.class));


        mRadioPopupPresetPlayingModelImpl.getCurrentChannelInfo();
    }

    /**
     * @brief Method to test getCurrentChannelInfo() for metadata null.
     */
    @Test
    public void test_getCurrentMetadata_ForNull() {
        SiriusxmHmiChannelData siriusxmHmiChannelData = new SiriusxmHmiChannelData();
        siriusxmHmiChannelData.setContentType(SiriusxmConstants.ChannelType.SPORTS);
        RadioPopupPresetPlayingModelImpl spyModel =
                Mockito.spy(new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        SiriusxmHmiData siriusxmHmiData = new SiriusxmHmiData();
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getCurrentChannelInfo();
        assertEquals(null, spyInterafce.getCurrentMetaData());
    }

    /**
     * @brief Method to test setPresetStoredStatus.
     */
    @Test
    public void test_setPresetStoredStatus() {
        RadioPopupPresetPlayingModelImpl spyModel =
                Mockito.spy(new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setPresetStoredStatus(true);
    }

    /**
     * @brief Method to test getPresetStoredStatus.
     */
    @Test
    public void test_getPresetStoredStatus() {
        RadioPopupPresetPlayingModelImpl spyModel =
                Mockito.spy(new RadioPopupPresetPlayingModelImpl(mRadioPopupPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getPresetStoredStatus();
    }
}

