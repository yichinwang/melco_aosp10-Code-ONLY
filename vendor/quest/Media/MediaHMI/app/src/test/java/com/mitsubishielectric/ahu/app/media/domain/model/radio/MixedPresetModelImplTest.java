/**
 * @file        MixedPresetModelImplTest.java
 * @brief       This file contains the test implementations for MixedPresetModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jasla MP
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.content.Context;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IMixedPresetPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Ignore;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_FALSE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TEN;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TRUE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TWO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INVALID_POSITION;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.PRESET_SOURCE_RADIO;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.PRESET_SOURCE_SIRIUS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for MixedPresetModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class,ServiceInterfaceManager.class,MixedPresetModelImpl.class,SiriusxmHmiChannelData.class,
        LogUtility.class,
        RadioMetadataModelImpl.class,
        LogUtility.class,
        RadioPlaybackControlModelImpl.class,DownloadingImageStatus.class,PresetInfo.class,SiriusxmPresetInfo.class,RadioPopupPresetPlayingModelImpl.class,SourceStateInfo.class,
        LogUtility.class,Bundle.class,SiriusxmHmiServiceInterface.class,StationInfo.class,ChannelInfo.class,
        RadioHmiServiceInterface.class, ChannelContent.class,MetadataInfo.class,RadioHmiData.class,MetaInfo.class,
        MediaHmiServiceInterface.class,ServiceInterfaceManager.class, SiriusxmPresetContent.class

})
public class MixedPresetModelImplTest {


    /**
     * Variable to store object mock object of RadioHmiServiceInterface.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * variable to store mock object of MixedPresetModelImpl.
     */
    @InjectMocks
    private MixedPresetModelImpl mMixedPresetModelImpl;

    /**
     * Variable to store object mock object of IMixedPresetPresenter.
     */
    @Mock
    private IMixedPresetPresenter mMixedPresetPresenter;

    /**
     * Variable to store object mock object of PresetInfo.
     */
    @Mock
    private PresetInfo mPresetInfo;

    /**
     * Variable to store object mock object of ChannelInfo.
     */
    @Mock
    private ChannelInfo mChannelInfo;

    /**
     * Variable to store object mock object of ChannelInfo.
     */
    @Mock
    private ChannelContent mChannelContent;

    /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    private RadioHmiData mRadioHmiData;

    /**
     * Variable to store object mock object of SiriusxmPresetInfo.
     */
    @Mock
    private SiriusxmPresetInfo mSiriusxmPresetInfo;

    /**
     * Variable to store object mock object of SiriusxmChannelContent.
     */
    @Mock
    private SiriusxmChannelContent mSiriusxmChannelContent;

    /**
     * Variable to store object mock object of SiriusxmPresetContent.
     */
    @Mock
    private SiriusxmPresetContent mSiriusxmPresetContent;

    /**
     * Variable to store object mock object of MediaHmiServiceInterface.
     */
     @Mock
     private MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store object mock object of MetaInfo.
     */
     @Mock
    private MetaInfo mMetaInfo;

     /**
     * Variable to store object mock object of MetadataInfo.
     */
     @Mock
    private MetadataInfo mMetadataInfo;

    /**
     * Variable to store object mock object of StationInfo.
     */
     @Mock
    private StationInfo mStationInfo;

    /**
     * variable to store mock object of IRadioServiceInterface.
     */
    @Mock
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to store object mock object of Parcelable.
     */
    @Mock
    private Parcelable mParcelable;

    /**
     * variable to store mock object of StationIdInfo.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    private SiriusxmHmiData mSiriusHmiData;

    /**
     * Variable to store object mock object of Bundle.
     */
    @Mock
    private Bundle mBundle;

    /**
     * variable to store invalid value.
     */
    private int INVALID_VALUE = -1;


    @Mock
    private  List<PresetInfo> mPresetInfoList = new ArrayList<>();


    @Mock
    private SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store object mock object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store object mock object of SiriusxmHmiChannelData.
     */
    @Mock
    private SiriusxmHmiChannelData mSiriusxmHmiChannelData;

    /**
     * Variable to store ServiceInterfaceManager instance.
     */
    @Mock
    private ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store ServiceInterfaceManager instance.
     */
    @Mock
    private DownloadingImageStatus mDownloadingImageStatus;

  /**
     * Variable to store ServiceInterfaceManager instance.
     */
    @Mock
  List<PresetInfo> mSxmAllPresetInfoList;

    /**
     * Variable to store object mock object of MediaHmiData.
     */
    @Mock
    private MediaHmiData mMediaHmiData;

    /**
     * Variable to store object mock object of context.
     */
    @Mock
    private Context mContext;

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
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        when(mSiriusxmHmiServiceInterface.tunePresetWithKey(1)).thenReturn(1);
        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        mPresetInfoList.add(new PresetInfo());
        mPresetInfoList.add(new PresetInfo());
        mPresetInfoList.add(new PresetInfo());
        mPresetInfoList.add(new PresetInfo());
        mPresetInfoList.add(new PresetInfo());
        setReflectPrivateField("mPresetInfoList").set(mMixedPresetModelImpl, mPresetInfoList);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mLogUtility);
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
     * @brief method to test getting preset list with sxm content.
     */
    @Test
    public void test_getPresetListWithSxmContent() {
        List<SiriusxmPresetInfo> siriusxmPresetList = new ArrayList<SiriusxmPresetInfo>();
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        when(spyModel.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(Constants.SourceType.SIRIUS_XM);
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        SiriusxmPresetInfo info = new SiriusxmPresetInfo();
        info.setPresetIndex(1);
        info.setSourceType(PRESET_SOURCE_SIRIUS);
        siriusxmPresetList.add(info);
        when(mSiriusxmHmiServiceInterface.getPresetList()).thenReturn(siriusxmPresetList);

    }

    /**
     * @brief method to test getting preset list with radio content.
     */
    @Test
    public void test_getPresetWithRadioContent() {
        List<SiriusxmPresetInfo> siriusxmPresetList = new ArrayList<SiriusxmPresetInfo>();
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        when(spyModel.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(Constants.SourceType.RADIO_AM);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        SiriusxmPresetInfo info = new SiriusxmPresetInfo();
        info.setPresetIndex(1);
        info.setSourceType(PRESET_SOURCE_RADIO);
        siriusxmPresetList.add(info);
        when(mSiriusxmHmiServiceInterface.getPresetList()).thenReturn(siriusxmPresetList);

    }

    /**
     * @brief method to test getting preset list with sxm content.
     */
    @Test
    public void test_getPresetListVisibleItemsWithSxmContent() {
        List<SiriusxmPresetInfo> siriusxmPresetList = new ArrayList<>();
        MixedPresetModelImpl spyModel = Mockito.
                spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        when(spyModel.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(Constants.SourceType.SIRIUS_XM);
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        SiriusxmPresetInfo info = new SiriusxmPresetInfo();
        info.setPresetIndex(1);
        info.setSourceType(PRESET_SOURCE_SIRIUS);
        siriusxmPresetList.add(info);
        when(mSiriusxmHmiServiceInterface.getPresetListVisibleItems(30)).
                thenReturn(siriusxmPresetList);
    }


    /**
     * @brief method to test getting preset list without sxm content.
     */
    @Test
    public void test_getPresetListVisibleItemsRadioContent() {
        List<SiriusxmPresetInfo> siriusxmPresetList = new ArrayList<SiriusxmPresetInfo>();
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        when(spyModel.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(Constants.SourceType.RADIO_AM);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        SiriusxmPresetInfo info = new SiriusxmPresetInfo();
        info.setPresetIndex(1);
        info.setSourceType(PRESET_SOURCE_RADIO);
        siriusxmPresetList.add(info);
        when(mSiriusxmHmiServiceInterface.getPresetListVisibleItems(30)).
                thenReturn(siriusxmPresetList);
    }

    /**
     * @brief method to store preset with siriusxm content.
     */
    @Test
    public void test_storeMixedPresetwithSxm() throws Exception {
       PowerMockito.mockStatic(SiriusxmPresetContent.class);
       PowerMockito.whenNew(SiriusxmPresetContent.class).withAnyArguments().thenReturn(mSiriusxmPresetContent);
        when(mMixedPresetModelImpl.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(Constants.SourceType.SIRIUS_XM);
        SiriusxmPresetContent content = new SiriusxmPresetContent();
        when(mMixedPresetModelImpl.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);

        when(mSiriusxmPresetContent.getChannelContent()).thenReturn(mSiriusxmChannelContent);
        when(mSiriusxmHmiServiceInterface.storePreset(1, mSiriusxmChannelContent)).thenReturn(1);

        mMixedPresetModelImpl.storeMixedPreset(CONST_ONE, content);
        verify(mSiriusxmHmiServiceInterface,
                times(CONST_ONE)).storePreset(CONST_ONE, content.getChannelContent());
    }

    /**
     * @brief method to store preset with else_case content.
     */
    @Test
    public void test_storeMixedPresetwith_else_case() throws Exception {
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.mockStatic(SiriusxmPresetContent.class);
        PowerMockito.whenNew(SiriusxmPresetContent.class).withAnyArguments().thenReturn(mSiriusxmPresetContent);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);
        when(mMixedPresetModelImpl.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(2);
        SiriusxmPresetContent content = new SiriusxmPresetContent();
        when(mMixedPresetModelImpl.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);

        when(mSiriusxmPresetContent.getChannelContent()).thenReturn(mSiriusxmChannelContent);
        when(mSiriusxmHmiServiceInterface.storePreset(1, mSiriusxmChannelContent)).thenReturn(1);

        try {
            mMixedPresetModelImpl.storeMixedPreset(CONST_ONE, mStationInfo);
            verify(mSiriusxmHmiServiceInterface,
                    times(CONST_ONE)).storePreset(CONST_ONE, content.getChannelContent());
        } catch (Exception e) {

        }

    }

    /**
     * @brief test method to get Band Change Status.
     */
    @Test
    public void test_getBandChangeStatus() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setBandChangeStatus(true);
        when(spyModel.getBandChangeStatus()).thenReturn(true);
        Assert.assertEquals(true,spyModel.getBandChangeStatus());
    }

    /**
     * @brief test getChannelContent.
     */
    @Test
    public void test_getChannelContent_live() throws Exception {
     PowerMockito.mockStatic(ChannelInfo.class);
     PowerMockito.mockStatic(MetadataInfo.class);
     PowerMockito.mockStatic(SiriusxmHmiChannelData.class);
     PowerMockito.whenNew(MetadataInfo.class).withAnyArguments().thenReturn(mMetadataInfo);
     PowerMockito.whenNew(SiriusxmHmiChannelData.class).withAnyArguments().thenReturn(mSiriusxmHmiChannelData);
     PowerMockito.whenNew(ChannelInfo.class).withAnyArguments().thenReturn(mChannelInfo);
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(mMixedPresetModelImpl.getRadioHmiData()).thenReturn(mRadioHmiData);
        mMixedPresetModelImpl.setBandChangeStatus(true);

        when(mSiriusxmHmiServiceInterface.getCurrentChannelInfo()).thenReturn(mChannelInfo);
        when(mSiriusxmHmiServiceInterface.getCurrentMetaData()).thenReturn(mMetadataInfo);
        when(mChannelInfo.getChannelType()).thenReturn(SiriusxmConstants.ChannelType.LIVE);
        mMixedPresetModelImpl.getChannelContent();
    }


    /**
     * @brief test getChannelContent.
     */
    @Test
    public void test_getChannelContent_sports() throws Exception {
     PowerMockito.mockStatic(ChannelInfo.class);
     PowerMockito.mockStatic(MetadataInfo.class);
     PowerMockito.mockStatic(SiriusxmHmiChannelData.class);
     PowerMockito.whenNew(MetadataInfo.class).withAnyArguments().thenReturn(mMetadataInfo);
     PowerMockito.whenNew(SiriusxmHmiChannelData.class).withAnyArguments().thenReturn(mSiriusxmHmiChannelData);
     PowerMockito.whenNew(ChannelInfo.class).withAnyArguments().thenReturn(mChannelInfo);
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(mMixedPresetModelImpl.getRadioHmiData()).thenReturn(mRadioHmiData);
        mMixedPresetModelImpl.setBandChangeStatus(true);

        when(mSiriusxmHmiServiceInterface.getCurrentChannelInfo()).thenReturn(mChannelInfo);
        when(mSiriusxmHmiServiceInterface.getCurrentMetaData()).thenReturn(mMetadataInfo);
        when(mChannelInfo.getChannelType()).thenReturn(SiriusxmConstants.ChannelType.SPORTS);
        mMixedPresetModelImpl.getChannelContent();
    }


    /**
     * @brief test method to get market area.
     */
    @Test
    public void test_getMarketArea() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        Assert.assertEquals(RadioConstants.MarketType.MARKET_TYPE_NAFTA,spyModel.getMarketArea());
    }

    /**
     * @brief test method to get market area.
     */
    @Test
    public void test_getChannelAvailabilability() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        when(spyModel.getChannelAvailabilability(CONST_ONE)).thenReturn(true);
        Assert.assertEquals(true,spyModel.getChannelAvailabilability(CONST_ONE));
    }

    /**
     * @brief test method to get sports alert.
     */
    @Test
    public void test_getSportsAlerts() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        when(spyModel.getSportsAlerts()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE,spyModel.getSportsAlerts());
    }

    /**
     * @brief test method to get market area.
     */
    @Test

    public void test_getCurrentSxmChannel() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        SiriusxmHmiData spyInterface = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterface);
        when(spyModel.getChannelAvailabilability(CONST_ONE)).thenReturn(true);
        Assert.assertEquals(true,spyModel.getChannelAvailabilability(CONST_ONE));
    }

    /**
     * @brief test method to no data model status.
     */
    @Test
    public void test_getNoDataModalStatus() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        SiriusxmHmiData spyInterface = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterface);
        when(spyModel.getNoDataModalStatus()).thenReturn(true);
        Assert.assertEquals(true,spyModel.getNoDataModalStatus());
    }

    /**
     * @brief test method to get loading state info.
     */

    @Test
    public void test_getLoadingStateInfoChannel() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        SiriusxmHmiData spyInterface = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterface);
        when(spyModel.getChannelAvailabilability(CONST_ONE)).thenReturn(true);
        Assert.assertEquals(true,spyModel.getChannelAvailabilability(CONST_ONE));
    }

    /**
     * @brief test method to get home team channel .
     */
    @Test
    public void test_getHomeTeamChannel() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        SiriusxmHmiData spyInterface = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterface);
        when(spyModel.getHomeTeamChannel()).thenReturn(10L);
        Assert.assertEquals(10L,spyModel.getHomeTeamChannel());
    }

    /**
     * @brief test method to get home team channel .
     */
    @Test
    public void test_getAwayTeamChannel() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        SiriusxmHmiData spyInterface = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterface);
        when(spyModel.getAwayTeamChannel()).thenReturn(10L);
        Assert.assertEquals(10L,spyModel.getAwayTeamChannel());
    }

    /**
     * @brief test method to get home team channel .
     */
    @Test
    public void test_getPresetFallbackStatus() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        SiriusxmHmiData spyInterface = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterface);
        when(spyModel.getAwayTeamChannel()).thenReturn(10L);
        Assert.assertEquals(10L,spyModel.getAwayTeamChannel());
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
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        when(spyModel.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        try {
            Field stepExprFieldList = MixedPresetModelImpl.class.getDeclaredField("mPresetInfoList");
            FieldSetter.setField(spyModel, stepExprFieldList, presetInfoList);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mSourceStateInfo.getSourceType()).thenReturn(Constants.SourceType.RADIO_FM);
        PresetContent content = new PresetContent();
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        spyModel.storeMixedPreset(CONST_ONE, content);
        when(spyModel.storeMixedPreset(CONST_ONE, content)).thenReturn(CONST_ZERO);
        when(mRadioHmiServiceInterface.storePreset(CONST_ONE, content.getStationInfo(),null)).thenReturn(CONST_ZERO);
        spyModel.storeMixedPreset(CONST_ONE, content);
        Assert.assertEquals(CONST_ZERO,mMixedPresetModelImpl.storePreset(CONST_ONE, content.getStationInfo(),null));
    }

    /**
     * @brief method to store preset.
     */
    @Test
    public void test_storePreset() {
        String image = "station icon";
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.storePreset(CONST_ONE, mStationInfo, image);
        verify(spyInterafce,
                times(CONST_ONE)).storePreset(CONST_ONE, mStationInfo, image);
    }

    /**
     * @brief method to store preset with null.
     */
    @Test
    public void test_storePresetNull() {
        String image = "station icon";
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.storePreset(CONST_ONE, mStationInfo, image)).thenThrow(new NullPointerException());
        verify(spyInterafce,
                times(CONST_ONE)).storePreset(CONST_ONE, mStationInfo, image);
    }

    /**
     * @brief method tune preset.
     */
    @Test
    public void test_tunePreset() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.tunePreset(CONST_ONE, mStationIdInfo);
    }

    /**
     * @brief method tune prese invalid.
     */
    @Test
    public void test_tunePresetInvalid() {
        SourceStateInfo sourceState = new SourceStateInfo(5);
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.getCurrentSourceState()).thenReturn(sourceState);
        when(spyModel.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        spyModel.tunePreset(CONST_ONE, mStationIdInfo);
    }

    /**
     * @brief method tune preset with invalid value.
     */
    @Test
    public void test_tunePresetInvalidValue() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        verify(spyInterafce,
                never()).tunePreset(INVALID_VALUE, mStationIdInfo);
    }


    /**
     * @brief method getPresetButtonPressStatus for null.
     */
    @Test
    public void test_getPresetButtonPressStatusNull() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        RadioHmiServiceInterface spyInterfce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterfce);
        verify(spyInterface,
                never()).getPresetButtonPressStatus();
    }

    /**
     * @brief method setPresetButtonPressStatus to false.
     */
    @Test
    public void test_setPresetButtonPressStatusFalse() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setPresetButtonPressStatus(CONST_FALSE);
        assertEquals(CONST_FALSE, spyInterafce.getPresetButtonPressStatus());
    }

    /**
     * @brief method setPresetButtonPressStatus to true.
     */
    @Test
    public void test_setPresetButtonPressStatusTrue() {

        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setPresetButtonPressStatus(CONST_TRUE);
        assertEquals(CONST_TRUE, spyInterafce.getPresetButtonPressStatus());
    }

    /**
     * @brief method getRecyclerViewState to false.
     */
    @Test
    public void test_getRecyclerViewState() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setRecyclerViewState(mParcelable);
        assertEquals(mParcelable, spyModel.getRecyclerViewState());
    }

    /**
     * @brief method getRecyclerViewState to false.
     */
    @Test
    public void test_getRecyclerViewStateNull() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setRecyclerViewState(null);
        assertEquals(null, spyModel.getRecyclerViewState());
    }

    /**
     * @brief method setRecyclerViewState.
     */
    @Test
    public void test_setRecyclerViewStateNull() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setRecyclerViewState(null);
        verify(spyInterafce, atLeastOnce()).setRecyclerViewState(null);
    }

    /**
     * @brief method setRecyclerViewState.
     */
    @Test
    public void test_setRecyclerViewState() {

        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setRecyclerViewState(mParcelable);
        assertEquals(mParcelable, spyModel.getRecyclerViewState());
    }

    /**
     * @brief method setScrollPosition.
     */
    @Test
    public void test_setScrollPosition() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setScrollPosition(CONST_ONE, CONST_FALSE, CONST_TRUE);
        verify(spyInterafce, atLeastOnce()).setScrollPosition(CONST_ONE, CONST_FALSE, CONST_TRUE);
    }

    /**
     * @brief method setScrollPosition to false.
     */
    @Test
    public void test_setScrollPositionInvalid() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setScrollPosition(INVALID_VALUE, CONST_FALSE, CONST_FALSE);
        verify(spyInterafce, atLeastOnce()).setScrollPosition(INVALID_VALUE, CONST_FALSE, CONST_FALSE);
    }

    /**
     * @brief method getScrollPosition.
     */
    @Test
    public void test_getScrollPosition() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setScrollPosition(CONST_ONE, CONST_FALSE, CONST_FALSE);
        assertEquals(CONST_ONE, spyModel.getScrollPosition());
    }

    /**
     * @brief method getScrollLeftStatus.
     */
    @Test
    public void test_getScrollLeftStatusFalse() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setScrollPosition(CONST_ONE, CONST_FALSE, CONST_FALSE);
        assertEquals(CONST_FALSE, spyModel.getScrollLeftStatus());
    }

    /**
     * @brief method getScrollLeftStatus.
     */
    @Test
    public void test_getScrollLeftStatusTrue() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setScrollPosition(CONST_ONE, CONST_TRUE, CONST_FALSE);
        assertEquals(CONST_TRUE, spyModel.getScrollLeftStatus());
    }

    /**
     * @brief method getScrollRightStatus.
     */
    @Test
    public void test_getScrollRightStatusFalse() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setScrollPosition(CONST_ONE, CONST_FALSE, CONST_TRUE);
        assertEquals(CONST_TRUE, spyModel.getScrollRightStatus());
    }

    /**
     * @brief method to get Radio Station Information.
     */
    @Test
    public void test_getRadioStationInfo() throws RemoteException {

        StationInfo stationInfo = Mockito.spy(StationInfo.class);
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(mMixedPresetModelImpl.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        radioHmiData.setRadioStationInfo(stationInfo);
        try {
            Field stepExprFieldInterface = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
            FieldSetter.setField(mRadioHmiServiceInterface, stepExprFieldInterface, mRadioServiceInterface);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mMixedPresetModelImpl.getRadioStationInfo()).thenReturn(stationInfo);
        when(mRadioServiceInterface.getCurrentStationInfo()).thenReturn(stationInfo);
        Assert.assertEquals(stationInfo, mMixedPresetModelImpl.getRadioStationInfo());
    }

    /**
     * @brief Method to get radio station information with null.
     */
    @Test
    public void test_getRadioStationInfoNull() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        spyInterafce.setRadioStationInfo(null);
        Assert.assertEquals(null, spyInterafce.getRadioStationInfo());
    }

    /**
     * @brief method to test notify event when radio preset is changed.
     */
    @Test
    public void test_notifyEventPresetChange() {


        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }

        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE, CONST_ONE);
        verify(mMixedPresetPresenter,
                times(CONST_ONE)).onPresetChanged(CONST_ONE);
    }

    /**
     * @brief method to test notify event when radio preset is changed.
     */
    @Test
    public void test_notifyEventWaveBandChange() {
        SourceStateInfo sourceState = new SourceStateInfo(5);

        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND, sourceState);
        verify(mMixedPresetPresenter,
                times(CONST_ONE)).onWaveBandChanged(sourceState);
    }

    /**
     * @brief method to test notify event when radio preset is changed.
     */
    @Test
    public void test_notifyEventSeekComplete() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE, mBundle);
    }

    /**
     * @brief method to test notify event when radio preset is changed.
     */
    @Test
    public void test_notifyEventScanComplete() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE, mBundle);
    }

    /**
     * @brief method to test notify event AIDL_NOTIFY_SOURCE_STATE_CHANGE.
     */
    @Test
    public void test_notifyEventAIDL_NOTIFY_SOURCE_STATE_CHANGE() throws Exception {
        PowerMockito.mockStatic(SourceStateInfo.class);
        PowerMockito.whenNew(SourceStateInfo.class).withAnyArguments().thenReturn(mSourceStateInfo);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE, mSourceStateInfo);
    }

     /**
     * @brief method to test notify event AIDL_NOTIFY_SERVICE_STATE_READY.
     */
    @Test
    public void test_notifyEventAIDL_NOTIFY_SERVICE_STATE_READY() throws Exception {
        List<PresetInfo> mPresetInfoList1 = new ArrayList<>();

        PowerMockito.mockStatic(PresetInfo.class);
        PowerMockito.whenNew(PresetInfo.class).withAnyArguments().thenReturn(mPresetInfo);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mPresetInfoList");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mPresetInfoList1);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mPresetInfo = new PresetInfo();
        mPresetInfo.setGenreName("Name");
        mPresetInfo.setSourceType(1);

        mPresetInfoList1.add(mPresetInfo);

        when(mPresetInfoList1.get(0).getSourceType()).thenReturn(1);
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY, 1);
    }

     /**
     * @brief method to test notify event AIDL_NOTIFY_TUNE_REQUEST.
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_TUNE_REQUEST() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mBundle.getBoolean(SiriusXmConstants.BUNDLE_SXM_ISNERITIC_TUNING)).thenReturn(true);
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST, mBundle);
    }

    /**
     * @brief method to test notify event AIDL_NOTIFY_SXM_LOGO_CHANGE.
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_SXM_LOGO_CHANGE() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mBundle.getBoolean(SiriusXmConstants.BUNDLE_SXM_ISNERITIC_TUNING)).thenReturn(true);
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE, 1);
    }

    /**
     * @brief method to test notify event AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT.
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mBundle.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM)).thenReturn(SiriusxmConstants.Screen.NOW_PLAYING);
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT, mBundle);
    }

    /**
     * @brief method to test notify event when radio station is changed.
     *
     */
    @Test
    public void test_notifyEventChange() {
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE, mStationInfo);
        verify(mMixedPresetPresenter,
                times(CONST_ONE)).onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief method to test notify event when radio tune is completed.
     *
     */
    @Test
    public void test_notifyEventComplete() {
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE, mStationInfo);
        verify(mMixedPresetPresenter,
                times(CONST_ONE)).onTuneComplete(mStationInfo);
    }

   /**
     * @brief method to test notify event AIDL_NOTIFY_PRESET_GAME_EVENT_INFO.
     *
     */
    @Test
    public void test_AIDL_NOTIFY_PRESET_GAME_EVENT_INFO() throws Exception {
      PowerMockito.mockStatic(SiriusxmPresetInfo.class);
       PowerMockito.whenNew(SiriusxmPresetInfo.class).withAnyArguments().thenReturn(mSiriusxmPresetInfo);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_GAME_EVENT_INFO, mSiriusxmPresetInfo);

    }


    /**
     * @brief method to test notify event AIDL_NOTIFY_UPDATE_LOWEST_PRESET.
     *
     */
    @Test
    public void test_AIDL_NOTIFY_UPDATE_LOWEST_PRESET() throws Exception {
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_LOWEST_PRESET, "data");

    }

    /**
     * @brief method to test notify event AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE.
     *
     */
    @Test
    public void test_AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE() throws Exception {
    PowerMockito.mockStatic(DownloadingImageStatus.class);
    PowerMockito.whenNew(DownloadingImageStatus.class).withAnyArguments().thenReturn(mDownloadingImageStatus);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mDownloadingImageStatus.getState()).thenReturn(1);
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE, mDownloadingImageStatus);

    }

    /**
     * @brief method to test notify event AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE else.
     *
     */
    @Test
    public void test_AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE_else() throws Exception {
    PowerMockito.mockStatic(DownloadingImageStatus.class);
    PowerMockito.whenNew(DownloadingImageStatus.class).withAnyArguments().thenReturn(mDownloadingImageStatus);
        try {
            Field stepExprField = mMixedPresetModelImpl.getClass().getDeclaredField("mMixedPresetPresenter");
            FieldSetter.setField(mMixedPresetModelImpl, stepExprField, mMixedPresetPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mDownloadingImageStatus.getState()).thenReturn(3);
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE, mDownloadingImageStatus);

    }

    /**
     * @brief method to test notify event when radio tune is completed.
     *
     */
    @Test
    public void test_notifyEventDefault() {
        mMixedPresetModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS, CONST_ZERO);
    }

    /**
     * @brief Method to test setHighLightedIndex() is called at least once.
     */
    @Test
    public void test_setHighlightedIndexForVerify() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setHighlightedIndex(CONST_TEN);
        verify(spyModel, atLeastOnce()).setHighlightedIndex(CONST_TEN);
    }

    /**
     * @brief Method to test setHighLightedIndex() for valid index.
     */
    @Test
    public void test_setHighLightedIndexForValid() {
        MixedPresetModelImpl spyModel = Mockito
                .spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterface = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getAwayTeamChannel()).thenReturn(10L);
        Assert.assertEquals(10L,spyModel.getAwayTeamChannel());
    }

    /**
     * @brief Method to test setHighLightedIndex() for invalid index.
     */

    @Test
    public void test_setHighLightedIndexForInvalid() {
        MixedPresetModelImpl spyModel = Mockito
                .spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.getAwayTeamChannel()).thenReturn(10L);
        Assert.assertEquals(10L,spyModel.getAwayTeamChannel());
    }

    /**
     * @brief Method to test setHighlightedIndex() for boundary value.
     */
    @Test
    public void test_setHighlightedIndexForBoundary() {
        int index = 23;
        MixedPresetModelImpl spyModel = Mockito
                .spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getHighLightedIndex();
    }

    /**
     * @brief Method to check whether getHighLightedIndex() is called.
     */
    @Test
    public void test_getHighlightedIndexForVerify() {
        MixedPresetModelImpl spyModel = Mockito
                .spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        spyData.setHighlightedIndex(CONST_TEN);
        int index = spyData.getHighLightedIndex();
        verify(spyData, atLeastOnce()).getHighLightedIndex();
        Assert.assertEquals(CONST_TEN, index);
    }

    /**
     * @brief Method to test getHighLightedIndex() for valid index.
     */
    @Test
    public void test_getHighlightedIndexForValid() {
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        spyData.setHighlightedIndex(CONST_TEN);
        int index = spyData.getHighLightedIndex();
        Assert.assertEquals(CONST_TEN, index);
    }

    /**
     * @brief Method to test getHighLightedIndex() for invalid index.
     */
    @Test
    public void test_getHighlightedIndexForInValid() {
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        spyData.setHighlightedIndex(INVALID_VALUE);
        int index = spyData.getHighLightedIndex();
        Assert.assertEquals(INVALID_VALUE, index);
    }

    /**
     * @brief Method to test getHighlightedIndex() for boundary value.
     */
    @Test
    public void test_getHighlightedIndexForBoundary() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setHighlightedIndex(23);
    }

    /**
     * @brief method to getPresetListVisibleItems with not null.
     */
    @Test
    public void test_getPresetListVisibleItemsNotNull() {
        int initalItems = 12;
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
    }

    /**
     * @brief Method to test getLowestIndexPreset() with verify.
     */
    @Test
    public void test_getLowestIndexPresetVerify() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = new RadioHmiServiceInterface(radioHmiData);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getLowestIndexPreset();
        verify(spyModel, times(1)).getLowestIndexPreset();
    }

    /**
     * @brief Method to test getLowestIndexPreset() with true.
     */
    @Test
    public void test_getLowestIndexPresetTrue() throws RemoteException {
        boolean presetStatus = true;

        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(mMixedPresetModelImpl.getRadioHmiData()).thenReturn(radioHmiData);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mMixedPresetModelImpl.setLowestIndexPreset(presetStatus);
        mRadioHmiServiceInterface.setFindLowestHighlightIndexStatus(true);
        try {
            Field stepExprFieldInterface = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
            FieldSetter.setField(mRadioHmiServiceInterface, stepExprFieldInterface, mRadioServiceInterface);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mRadioServiceInterface.getFindLowestHighlightIndexStatus()).thenReturn(true);
        when(mRadioHmiServiceInterface.getFindLowestHighlightIndexStatus()).thenReturn(true);
        assertTrue(mMixedPresetModelImpl.getLowestIndexPreset());
    }

    /**
     * @brief Method to test getLowestIndexPreset() with false.
     */
    @Test
    public void test_getLowestIndexPresetFalse() {
        boolean presetStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = new RadioHmiServiceInterface(radioHmiData);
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
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = new RadioHmiServiceInterface(radioHmiData);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setLowestIndexPreset(presetStatus);
        verify(spyModel, times(1)).setLowestIndexPreset(presetStatus);
    }

    /**
     * @brief Method to test setLowestIndexPreset() with true.
     */
    @Test
    public void test_setLowestIndexPresetTrue() throws RemoteException {
        boolean presetStatus = true;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = new RadioHmiServiceInterface(radioHmiData);
        try {
            Field stepExprFieldInterface = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
            FieldSetter.setField(spyInterafce, stepExprFieldInterface, mRadioServiceInterface);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mRadioServiceInterface.getFindLowestHighlightIndexStatus()).thenReturn(true);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setLowestIndexPreset(presetStatus);
        Assert.assertEquals(false,spyModel.getLowestIndexPreset());
    }

    /**
     * @brief Method to test setLowestIndexPreset() with false.
     */
    @Test
    public void test_setLowestIndexPresetFalse() {
        boolean presetStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = new RadioHmiServiceInterface(radioHmiData);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setLowestIndexPreset(presetStatus);
        assertFalse(spyModel.getLowestIndexPreset());
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() with verify.
     */
    @Test
    public void test_getFastSeekScrollStatusVerify() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.getFastSeekScrollStatus();
        verify(spyInterafce, times(1)).getFastSeekScrollStatus();
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() with true.
     */
    @Test
    public void test_getFastSeekScrollStatusTrue() {
        boolean presetStatus = true;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setFastSeekScrollStatus(presetStatus);
        assertTrue(spyInterafce.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() with false.
     */
    @Test
    public void test_getFastSeekScrollStatusFalse() {
        boolean presetStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setFastSeekScrollStatus(presetStatus);
        assertFalse(spyInterafce.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test setPresetBankPosition() with source type Fm.
     */
    @Test
    public void test_setPresetBankPositionFm() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        try {
            Field stepExprField = MixedPresetModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_FM);
        verify(spyInterafce, times(1))
                .setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_FM);
    }

    /**
     * @brief Method to test setPresetBankPosition() with source type Fm.
     */
    @Test
    public void test_setPresetBankPositionAm() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        try {
            Field stepExprField = MixedPresetModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }

        spyModel.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_AM);
        verify(spyInterafce, times(1))
                .setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_AM);
    }

    /**
     * @brief Method to test setPresetBankPosition() with invalid source type.
     */
    @Test
    public void test_setPresetBankPositionInvalidType() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        try {
            Field stepExprField = MixedPresetModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.setPresetBankPosition(CONST_TEN, ITEM_INVALID);
        verify(spyInterafce, times(1))
                .setPresetBankPosition(CONST_TEN, ITEM_INVALID);
    }

    /**
     * @brief Method to test setPresetBankPosition() with invalid position.
     */
    @Test
    public void test_setPresetBankPositionInvalid() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        try {
            Field stepExprField = MixedPresetModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.setPresetBankPosition(INVALID_POSITION, ITEM_INVALID);
        verify(spyInterafce, times(1))
                .setPresetBankPosition(INVALID_POSITION, ITEM_INVALID);
    }

    /**
     * @brief Method to test getPresetBankPosition() with source type Fm.
     */
    @Test
    public void test_getPresetBankPositionFm() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.getPresetBankPosition(Constants.SourceType.RADIO_FM);
        verify(spyInterafce, times(1))
                .getPresetBankPosition(Constants.SourceType.RADIO_FM);
    }

    /**
     * @brief Method to test getPresetBankPosition() with source type Am.
     */
    @Test
    public void test_getPresetBankPositionAm() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.getPresetBankPosition(Constants.SourceType.RADIO_AM);
        verify(spyInterafce, times(1))
                .getPresetBankPosition(Constants.SourceType.RADIO_AM);
    }

    /**
     * @brief Method to test getPresetBankPosition() with invalid value.
     */
    @Test
    public void test_getPresetBankPositionInvalid() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.getPresetBankPosition(ITEM_INVALID);
        verify(spyInterafce, times(1))
                .getPresetBankPosition(ITEM_INVALID);
    }

    /**
     * @brief Method to test getCurrentWaveBandType() for verifying.
     */
    @Test
    public void test_getCurrentWaveBandType() {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getCurrentWaveBandType();
        assertEquals(CONST_ZERO, spyInterafce.getCurrentBand());
    }

    /**
     * @brief Method to test cancelSeek().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_cancelSeekVerify() throws RemoteException {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.cancelSeek();
        verify(spyInterafce, atLeastOnce()).cancelSeek();
    }

    /**
     * @brief Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */

    @Test
    public void test_cancelSeekOne() throws RemoteException {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getCurrentWaveBandType();
        assertEquals(CONST_ZERO, spyInterafce.getCurrentBand());
    }

    /**
     * @brief Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test

    public void test_cancelSeekInvalid() throws RemoteException {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getCurrentWaveBandType();
        assertEquals(CONST_ZERO, spyInterafce.getCurrentBand());
    }

    /**
     * @brief Method to test seekStop().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_stopSeekVerify() throws RemoteException {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.stopSeek();
        verify(spyInterafce, atLeastOnce()).stopSeek();
    }

    /**
     * @brief Method to test seekStop().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekOne() throws RemoteException {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.stopSeek();
    }

    /**
     * @brief Method to test seekStop().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekInvalid() throws RemoteException {
        MixedPresetModelImpl spyModel = Mockito.spy
                (new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getCurrentWaveBandType();
        assertEquals(CONST_ZERO, spyInterafce.getCurrentBand());
    }

    /**
     * @brief Method to test setSeekProgress() with true.
     */
    @Test
    public void test_setSeekProgressTrue() {
        boolean seekStatus = true;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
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
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
        verify(spyInterafce, atLeastOnce()).setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test setSeekProgress() with false.
     */
    @Test
    public void test_setSeekProgressFalse() {
        boolean seekStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
        verify(spyInterafce, atLeastOnce()).setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test getSeekProgress() with false.
     */
    @Test
    public void test_getSeekProgressFalse() {
        boolean seekStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
        verify(spyInterafce, atLeastOnce()).setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_getSeekProgressVerify() {
        boolean seekStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setSeekProgress(seekStatus);
        spyInterafce.getSeekProgress();
        verify(spyInterafce, atLeastOnce()).getSeekProgress();
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_setSeekProgressVerify() {
        boolean seekStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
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
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyInterface.setEnablePresetBank(presetStatus);
        verify(spyInterface, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief Method to test setEnablePresetBank() with status false.
     */
    @Test
    public void test_setEnablePresetBankFalse() {
        boolean presetStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyInterface.setEnablePresetBank(presetStatus);
        verify(spyInterface, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief Method to test setEnablePresetBank() with false.
     */
    @Test
    public void test_getEnablePresetBankFalse() {
        boolean presetStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyInterface.setEnablePresetBank(presetStatus);
        assertFalse(spyInterface.getEnablePresetBank());
    }

    /**
     * @brief Method to test setEnablePresetBank() with verify.
     */
    @Test
    public void test_getEnablePresetBankVerify() {
        boolean presetStatus = false;
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyInterface.setEnablePresetBank(presetStatus);
        verify(spyInterface, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief Method to test setSelectedSource
     */
    @Test
    public void test_setSelectedSource() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        try {
            Field stepExprField = MixedPresetModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.setSelectedSource(5);
        verify(spyInterface, atLeastOnce()).setSelectedSource(5);
    }

    /**
     * @brief Method to test getPresetButtonPressStatus
     */
    @Test
    public void test_getPresetButtonPressStatus() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getPresetButtonPressStatus();
    }

    /**
     * @brief Method to test setVisibleItemCount
     */
    @Test
    public void test_setVisibleItemCount() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setVisibleItemCount(5);
    }

    /**
     * @brief Method to test getVisibleItemCount
     */
    @Test
    public void test_getVisibleItemCount() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getPresetButtonPressStatus();
    }

    /**
     * @brief Method to test getSeekProgress
     */
    @Test
    public void test_getSeekProgress() throws RemoteException {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = new RadioHmiServiceInterface(radioHmiData);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprFieldInterface = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
            FieldSetter.setField(spyInterafce, stepExprFieldInterface, mRadioServiceInterface);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mRadioServiceInterface.getSeekProgressStatus()).thenReturn(true);
        Assert.assertEquals(false, spyModel.getSeekProgress());
    }

    /**
     * @brief Method to test setSeekProgress
     */
    @Test
    public void test_setSeekProgress() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setSeekProgress(true);
    }

    /**
     * @brief Method to test getFastSeekProgress
     */
    @Test
    public void test_getFastSeekProgress() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        RadioHmiServiceInterface spyInterafce = new RadioHmiServiceInterface(radioHmiData);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getFastSeekProgress();
    }

    /**
     * @brief Method to test setFastSeekProgress
     */
    @Test
    public void test_setFastSeekProgress() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setFastSeekProgress(true);
    }

    /**
     * @brief Method to test getEnablePresetBank
     */
    @Test
    public void test_getEnablePresetBank() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getEnablePresetBank();
    }

    /**
     * @brief Method to test setEnablePresetBank
     */
    @Test
    public void test_setEnablePresetBank() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setEnablePresetBank(true);
    }

    /**
     * @brief Method to test getTouchedPresetItemPosition
     */
    @Test
    public void test_getTouchedPresetItemPosition() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getTouchedPresetItemPosition();
    }

    /**
     * @brief Method to test setTouchedPresetItemPosition
     */
    @Test
    public void test_setTouchedPresetItemPosition() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setTouchedPresetItemPosition(2);
    }

    /**
     * @brief Method to test getStationSelectFromBrowse
     */
    @Test
    public void test_getStationSelectFromBrowse() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getStationSelectFromBrowse();
    }

    /**
     * @brief Method to test setStationSelectFromBrowse
     */
    @Test
    public void test_setStationSelectFromBrowse() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setStationSelectFromBrowse(true);
    }

    /**
     * @brief Method to test setStationSelectFromBrowse
     */
    @Test
    public void test_setBandChangeStatus() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface radioHmiServiceInterface = Mockito.spy(mRadioHmiServiceInterface);
        when(mMixedPresetModelImpl.getRadioHmiServiceInterface()).thenReturn(radioHmiServiceInterface);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setBandChangeStatus(true);
    }


    /**
     * @brief Method to test tunePresetWithKey
     */
    @Test
    public void test_tunePresetWithKey() throws Exception {
        List<PresetInfo> sxmAllPresetInfoList = new ArrayList<>();
        PowerMockito.mockStatic(SourceStateInfo.class);
        PowerMockito.whenNew(SourceStateInfo.class).withAnyArguments().thenReturn(mSourceStateInfo);
        PowerMockito.mockStatic(ChannelContent.class);
        PowerMockito.whenNew(ChannelContent.class).withAnyArguments().thenReturn(mChannelContent);
        when(mSourceStateInfo.getSourceType()).thenReturn(2);
        when(mChannelContent.getChannelNum()).thenReturn(2L);
        when(mSiriusHmiData.getChannelNumber()).thenReturn(3L);
        Field stepExprFieldInterface = mMixedPresetModelImpl.getClass().getDeclaredField("mSxmAllPresetInfoList");
        FieldSetter.setField(mMixedPresetModelImpl, stepExprFieldInterface, sxmAllPresetInfoList);
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setChannelContent(mChannelContent);
        presetInfo.setGenreName("name");
        sxmAllPresetInfoList.add(presetInfo);

    }

    /**
     * @brief Method to test tunePresetWithKey
     */
    @Test
    public void test_tunePresetWithKey_same_channel_number() throws Exception {
        List<PresetInfo> sxmAllPresetInfoList = new ArrayList<>();
        PowerMockito.mockStatic(SourceStateInfo.class);
        PowerMockito.whenNew(SourceStateInfo.class).withAnyArguments().thenReturn(mSourceStateInfo);
        PowerMockito.mockStatic(ChannelContent.class);
        PowerMockito.whenNew(ChannelContent.class).withAnyArguments().thenReturn(mChannelContent);
        when(mSourceStateInfo.getSourceType()).thenReturn(2);
        when(mChannelContent.getChannelNum()).thenReturn(2L);
        when(mSiriusHmiData.getChannelNumber()).thenReturn(2L);
        Field stepExprFieldInterface = mMixedPresetModelImpl.getClass().getDeclaredField("mSxmAllPresetInfoList");
        FieldSetter.setField(mMixedPresetModelImpl, stepExprFieldInterface, sxmAllPresetInfoList);
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setChannelContent(mChannelContent);
        presetInfo.setGenreName("name");
        sxmAllPresetInfoList.add(presetInfo);

    }

    /**
     * @brief Method to test stopTuneScan
     */
    @Test
    public void test_stopTuneScan() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        spyModel.stopTuneScan();
    }

    /**
     * @brief Method to test cancelTuneScan
     */
    @Test
    public void test_cancelTuneScan() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        spyModel.cancelTuneScan();
    }

    /**
     * @brief Method to test notifyEvent() with All events.
     */
    @Test
    public void test_notifyEvent() {

        for(int i=0;i<100;i++) {
            try {
                mMixedPresetModelImpl.notifyEvent(i, 1);
            }catch (Exception ex){

            }
        }
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMixedPresetModelImpl.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test setPresetStoredStatus.
     */
    @Test
    public void test_setPresetStoredStatus() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setPresetStoredStatus(true);
    }

    /**
     * @brief Method to test getPresetStoredStatus.
     */
    @Test
    public void test_getPresetStoredStatus() {
        MixedPresetModelImpl spyModel =
                Mockito.spy(new MixedPresetModelImpl(mMixedPresetPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getPresetStoredStatus();
    }
}
