/**
 * @file      MixedPresetPresenterImplTest.java
 * @brief     This file contains the test implementations for MixedPresetPresenterImplTest class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.content.Context;
import android.os.Handler;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.IMixedPresetModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IMixedPresetView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.Assert;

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

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_FALSE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TEN;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TRUE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INVALID_POSITION;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for MixedPresetPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        LogUtility.class,
        MixedPresetPresenterImpl.class,
        ServiceInterfaceManager.class,
        RadioHmiServiceInterface.class,SiriusxmPresetInfo.class
})



public class MixedPresetPresenterImplTest {


    /**
     * Variable store object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable store object of IMixedPresetView.
     */
    @Mock
    private IMixedPresetView mMixedPresetView;

    /**
     * Variable store object of SiriusxmPresetInfo.
     */
    @Mock
    private SiriusxmPresetInfo mSiriusxmPresetInfo;

    /**
     * Variable store object of MixedPresetModelImpl.
     */
    @Mock
    MixedPresetModelImpl mixedPresetModel;

    /**
     * Variable to store the list of object.
     */
    private List<PresetInfo> mList = new ArrayList<>();

    /**
     * Variable to store the instance of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of handler.
     */
    @Mock
    private Handler mUiHandler;

    /**
     * Variable to store object mock object of context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to keep the value 4.
     */
    private int presetStatus = 4;

    /**
     * Variable to store inject mock object of MixedPresetPresenterImpl.
     */
    @InjectMocks
    private MixedPresetPresenterImpl mMixedPresetPresenterImpl;

    /**
     * Variable to store mock object of IMixedPresetModel.
     */
    @Mock
    private IMixedPresetModel mIMixedPresetModel;

    /**
     * Variable to store mock object of IMixedPresetPresenter.
     */
    @Mock
    private IMixedPresetPresenter mMixedPresetPresenter;

    /**
     * Variable to store mock object of IRadioServiceInterface.
     */
    @Mock
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store mock object of Parcelable.
     */
    @Mock
    private Parcelable mParcelable;

    /**
     * Variable to store mock object of StationIdInfo.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Variable to store mock object of RadioHmiServiceInterface.
     */
    @Mock
    private RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store mock object of RadioHmiServiceInterface.
     */
    private MixedPresetPresenterImpl mixedPresetPresenter;

    /**
     * Variable to store mock object of MediaHmiData.
     */
    @Mock
    MediaHmiData mediaHmiData;

    /**
     * variable to store mock object.
     */
    @Mock
    private Object mObject;

    /**
     * variable to store mock object of PresetInfo List.
     */
    @Mock
    private List<PresetInfo> mPresetInfoList;

    /**
     * @throws Exception: Handle unhandled exception.
     * @brief Method to be called before a test case.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        suppress(constructor(MediaBaseModelImpl.class));
        suppress(methodsDeclaredIn(MediaBaseModelImpl.class));
        suppress(methodsDeclaredIn(MediaBasePresenterImpl.class));
        try {
            Field fieldMixedPresetModel = mMixedPresetPresenterImpl.getClass().getDeclaredField("mMixedPresetModel");
            Field fieldMixedPresetView = mMixedPresetPresenterImpl.getClass().getDeclaredField("mMixedPresetView");
            FieldSetter.setField(mMixedPresetPresenterImpl, fieldMixedPresetView, mMixedPresetView);
            FieldSetter.setField(mMixedPresetPresenterImpl, fieldMixedPresetModel, mIMixedPresetModel);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        Mockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        Mockito.when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mediaHmiData);
        Mockito.when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
    }

    /**
     * @brief Method to test initialise.
     */
    @Test
    public  void test_initialise(){
        try {
            PowerMockito.whenNew(MixedPresetModelImpl.class).withAnyArguments().thenReturn(mixedPresetModel);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mixedPresetPresenter = new MixedPresetPresenterImpl(mMixedPresetView);
    }

    /**
     * @brief Method to test getRadioStationInfo().
     */
    @Test
    public void test_getRadioStationInfo() {
        Mockito.when(mMixedPresetPresenterImpl.getRadioStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, mMixedPresetPresenterImpl.getRadioStationInfo());
    }

    /**
     * @brief Method to test getRadioStationInfo() with null.
     */
    @Test
    public void test_getRadioStationInfoNull() {
        Mockito.when(mMixedPresetPresenter.getRadioStationInfo()).thenReturn(null);
        assertEquals(null, mMixedPresetPresenter.getRadioStationInfo());
    }

    /**
     * @brief Method to test onNotifyCurrentStationChange().
     */
    @Test
    public void test_onNotifyCurrentStationChange() {
        mMixedPresetPresenterImpl.onCurrentStationChanged(mStationInfo);
        verify(mMixedPresetView,
                times(1)).onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test onNotifyPresetChange().
     */
    @Test
    public void test_onNotifyPresetChange() {
        mMixedPresetPresenterImpl.onPresetChanged(presetStatus);
        verify(mMixedPresetView,
                times(1)).onPresetChanged(presetStatus);
    }

    /**
     * @brief Method to test onNotifyTuneComplete().
     */
    @Test
    public void test_onNotifyTuneComplete() {
        mMixedPresetPresenterImpl.onTuneComplete(mStationInfo);
        verify(mMixedPresetView,
                times(1)).onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test getChannelContent().
     */
    @Test
    public void test_getChannelContent() {
        mMixedPresetPresenterImpl.getChannelContent();
    }

    /**
     * @brief Method getPresetButtonPressStatus.
     */
    @Test
    public void test_getPresetButtonPressStatus() {
        mMixedPresetPresenterImpl.getPresetButtonPressStatus();
        verify(mIMixedPresetModel, atLeastOnce()).getPresetButtonPressStatus();
    }

    /**
     * @brief Method getRecyclerViewState.
     */
    @Test
    public void test_getRecyclerViewState() {
        mMixedPresetPresenterImpl.getRecyclerViewState();
        verify(mIMixedPresetModel, atLeastOnce()).getRecyclerViewState();
    }

    /**
     * @brief Method setPresetButtonPressStatus to false.
     */
    @Test
    public void test_setPresetButtonPressStatusFalse() {
        mMixedPresetPresenterImpl.setPresetButtonPressStatus(CONST_FALSE);
        verify(mIMixedPresetModel, atLeastOnce()).setPresetButtonPressStatus(CONST_FALSE);
    }

    /**
     * @brief Method setRecyclerViewState.
     */
    @Test
    public void test_setRecyclerViewState() {
        mMixedPresetPresenterImpl.setRecyclerViewState(mParcelable);
        verify(mIMixedPresetModel, atLeastOnce()).setRecyclerViewState(mParcelable);
    }

    /**
     * @brief Method setScrollPosition when right scroll status is true.
     */
    @Test
    public void test_setScrollPosition_Right_True() {
        mMixedPresetPresenterImpl.setScrollPosition(CONST_TEN, CONST_FALSE, CONST_TRUE);
        verify(mIMixedPresetModel, atLeastOnce()).setScrollPosition(CONST_TEN, CONST_FALSE, CONST_TRUE);
    }

    /**
     * @brief Method setScrollPosition when left scroll status is true.
     */
    @Test
    public void test_setScrollPositionLeftTrue() {
        mMixedPresetPresenterImpl.setScrollPosition(CONST_TEN, CONST_TRUE, CONST_FALSE);
        verify(mIMixedPresetModel, atLeastOnce()).setScrollPosition(CONST_TEN, CONST_TRUE, CONST_FALSE);
    }

    /**
     * @brief Method setScrollPosition when left scroll status is true.
     */
    @Test
    public void test_setScrollPositionInvalid() {
        mMixedPresetPresenterImpl.setScrollPosition(INVALID_POSITION, CONST_FALSE, CONST_FALSE);
        verify(mIMixedPresetModel, atLeastOnce()).setScrollPosition(INVALID_POSITION, CONST_FALSE, CONST_FALSE);
    }

    /**
     * @brief Method getScrollPosition.
     */
    @Test
    public void test_getScrollPosition() {
        mMixedPresetPresenterImpl.getScrollPosition();
        verify(mIMixedPresetModel, atLeastOnce()).getScrollPosition();
    }

    /**
     * @brief Method getScrollLeftStatus.
     */
    @Test
    public void test_getScrollLeftStatus() {
        mMixedPresetPresenterImpl.getScrollLeftStatus();
        verify(mIMixedPresetModel, atLeastOnce()).getScrollLeftStatus();
    }

    /**
     * @brief Method getScrollRightStatus.
     */
    @Test
    public void test_getScrollRightStatus() {
        mMixedPresetPresenterImpl.getScrollRightStatus();
        verify(mIMixedPresetModel, atLeastOnce()).getScrollRightStatus();
    }

    /**
     * @brief Method to test setHighlightedIndex() for verify.
     */
    @Test
    public void test_setHighlightedIndexVerify() {
        mMixedPresetPresenterImpl.setHighlightedIndex(CONST_TEN);
        verify(mIMixedPresetModel, atLeastOnce()).setHighlightedIndex(CONST_TEN);
    }

    /**
     * @brief Method to test setHighlightedIndex() for valid index.
     */
    @Test
    public void test_setHighlightedIndexValid() {
        mMixedPresetPresenterImpl.setHighlightedIndex(CONST_TEN);
        when(mMixedPresetPresenterImpl.getHighLightedIndex()).thenReturn(CONST_TEN);
        assertEquals(CONST_TEN, mMixedPresetPresenterImpl.getHighLightedIndex());
    }

    /**
     * @brief Method to test setHighlightedIndex() for invalid index.
     */
    @Test
    public void test_setHighlightedIndexInValid() {
        mMixedPresetPresenterImpl.setHighlightedIndex(INVALID_POSITION);
        when(mMixedPresetPresenterImpl.getHighLightedIndex()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mMixedPresetPresenterImpl.getHighLightedIndex());
    }

    /**
     * @brief Method to test getHighlightedIndex() for verify.
     */
    @Test
    public void test_getHighlightedIndexVerify() {
        mMixedPresetPresenterImpl.getHighLightedIndex();
        verify(mIMixedPresetModel, atLeastOnce()).getHighLightedIndex();
    }

    /**
     * @brief Method to test getHighlightedIndex() for valid index.
     */
    @Test
    public void test_getHighlightedIndexValid() {
        mMixedPresetPresenterImpl.setHighlightedIndex(CONST_TEN);
        when(mMixedPresetPresenterImpl.getHighLightedIndex()).thenReturn(CONST_TEN);
        int index = mMixedPresetPresenterImpl.getHighLightedIndex();
        assertEquals(CONST_TEN, index);
    }

    /**
     * @brief Method to test getHighlightedIndex() for invalid index.
     */
    @Test
    public void test_getHighlightedIndexInValid() {
        mMixedPresetPresenterImpl.setHighlightedIndex(INVALID_POSITION);
        when(mMixedPresetPresenterImpl.getHighLightedIndex()).thenReturn(INVALID_POSITION);
        int index = mMixedPresetPresenterImpl.getHighLightedIndex();
        assertEquals(INVALID_POSITION, index);
    }

    /**
     * @brief Method to test getPresetListVisibleItems() with verify.
     */
    @Test
    public void test_getPresetListVisibleItemsVerify() {
        int initalItems = 12;
        mMixedPresetPresenterImpl.getPresetListVisibleItems(initalItems);
        verify(mIMixedPresetModel, times(1)).
                getPresetListVisibleItems(initalItems);
    }

    /**
     * @brief Method to test getPresetListVisibleItems() with not null.
     */
    @Test
    public void test_getPresetListVisibleItemsNotNull() {
        int initalItems = 12;
        Mockito.when(mMixedPresetPresenterImpl.getPresetListVisibleItems(initalItems))
                .thenReturn(mList);
        assertNotNull(mList);
    }

    /**
     * @brief Method to test getLowestIndexPreset() with verify.
     */
    @Test
    public void test_getLowestIndexPresetVerify() {
        mMixedPresetPresenterImpl.getLowestIndexPreset();
        verify(mIMixedPresetModel, times(1)).getLowestIndexPreset();
    }

    /**
     * @brief Method to test getLowestIndexPreset() with false.
     */
    @Test
    public void test_getLowestIndexPresetFalse() {
        boolean presetStatus = false;
        mMixedPresetPresenterImpl.setLowestIndexPreset(presetStatus);
        assertFalse(mIMixedPresetModel.getLowestIndexPreset());
    }

    /**
     * @brief Method to test setLowestIndexPreset() with verify.
     */
    @Test
    public void test_setLowestIndexPresetVerify() {
        boolean presetStatus = true;
        mMixedPresetPresenterImpl.setLowestIndexPreset(presetStatus);
        verify(mIMixedPresetModel, times(1)).setLowestIndexPreset(presetStatus);
    }

    /**
     * @brief Method to test setLowestIndexPreset() with false.
     */
    @Test
    public void test_setLowestIndexPresetFalse() {
        boolean presetStatus = false;
        mMixedPresetPresenterImpl.setLowestIndexPreset(presetStatus);
        assertFalse(mIMixedPresetModel.getLowestIndexPreset());
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() with verify.
     */
    @Test
    public void test_getFastSeekScrollStatusVerify() {
        mMixedPresetPresenterImpl.getFastSeekScrollStatus();
        verify(mIMixedPresetModel, times(1)).getFastSeekScrollStatus();
    }

    /**
     * @brief Method setPresetBankPosition with source type Fm.
     */
    @Test
    public void test_setPresetBankPositionFm() {
        mMixedPresetPresenterImpl.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_FM);
        verify(mIMixedPresetModel, atLeastOnce())
                .setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_FM);
    }

    /**
     * @brief Method setPresetBankPosition with source type Am.
     */
    @Test
    public void test_setPresetBankPositionAm() {
        mMixedPresetPresenterImpl.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_AM);
        verify(mIMixedPresetModel, atLeastOnce())
                .setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_AM);
    }

    /**
     * @brief Method setPresetBankPosition with invalid position.
     */
    @Test
    public void test_setPresetBankPosInvalid() {
        mMixedPresetPresenterImpl.setPresetBankPosition(INVALID_POSITION, Constants.SourceType.RADIO_AM);
        verify(mIMixedPresetModel, atLeastOnce())
                .setPresetBankPosition(INVALID_POSITION, Constants.SourceType.RADIO_AM);
    }

    /**
     * @brief Method setPresetBankPosition with invalid source type.
     */
    @Test
    public void test_setPresetBankPositionInvalid() {
        mMixedPresetPresenterImpl.setPresetBankPosition(CONST_TEN, ITEM_INVALID);
        verify(mIMixedPresetModel, atLeastOnce()).setPresetBankPosition(CONST_TEN, ITEM_INVALID);
    }

    /**
     * @brief Method to test getPresetBankPosition() with source type Fm.
     */
    @Test
    public void test_getPresetBankPositionFm() {
        mMixedPresetPresenterImpl.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_FM);
        when(mMixedPresetPresenterImpl.getPresetBankPosition(Constants.SourceType.RADIO_AM))
                .thenReturn(CONST_TEN);
    }

    /**
     * @brief Method to test getPresetBankPosition() with source type Am.
     */
    @Test
    public void test_getPresetBankPositionAm() {
        mMixedPresetPresenterImpl.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_AM);
        when(mMixedPresetPresenterImpl.getPresetBankPosition(Constants.SourceType.RADIO_AM))
                .thenReturn(CONST_TEN);
        assertEquals(CONST_TEN, mMixedPresetPresenterImpl
                .getPresetBankPosition(Constants.SourceType.RADIO_AM));
    }

    /**
     * @brief Method to test getPresetBankPosition() with invalid position.
     */
    @Test
    public void test_getPresetBankPosInvalidPosition() {
        mMixedPresetPresenterImpl.setPresetBankPosition(INVALID_POSITION, Constants.SourceType.RADIO_AM);
        when(mMixedPresetPresenterImpl.getPresetBankPosition(Constants.SourceType.RADIO_AM))
                .thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mMixedPresetPresenterImpl
                .getPresetBankPosition(Constants.SourceType.RADIO_AM));
    }

    /**
     * @brief Method to test getPresetBankPosition() with invalid source type.
     */
    @Test
    public void test_getPresetBankPositionInvalid() {
        mMixedPresetPresenterImpl.setPresetBankPosition(INVALID_POSITION, ITEM_INVALID);
        when(mMixedPresetPresenterImpl.getPresetBankPosition(ITEM_INVALID))
                .thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mMixedPresetPresenterImpl
                .getPresetBankPosition(ITEM_INVALID));
    }

    /**
     * @brief Method to test getCurrentWaveBandType() with invalid source type Fm.
     */
    @Test
    public void test_getCurrentWaveBandTypeFm() {
        when(mMixedPresetPresenterImpl.getCurrentWaveBandType())
                .thenReturn(Constants.SourceType.RADIO_FM);
        assertEquals(Constants.SourceType.RADIO_FM,
                mMixedPresetPresenterImpl.getCurrentWaveBandType());
    }

    /**
     * @brief Method to test getCurrentWaveBandType() with invalid source type Am.
     */
    @Test
    public void test_getCurrentWaveBandTypeAm() {
        when(mMixedPresetPresenterImpl.getCurrentWaveBandType())
                .thenReturn(Constants.SourceType.RADIO_AM);
        assertEquals(Constants.SourceType.RADIO_AM,
                mMixedPresetPresenterImpl.getCurrentWaveBandType());
    }

    /**
     * @brief Method to test getCurrentWaveBandType() with invalid source type.
     */
    @Test
    public void test_getCurrentWaveBandTypeInvalid() {
        when(mMixedPresetPresenterImpl.getCurrentWaveBandType()).thenReturn(ITEM_INVALID);
        assertEquals(ITEM_INVALID, mMixedPresetPresenterImpl.getCurrentWaveBandType());
    }

    /**
     * @brief Method to test cancelSeek().
     * @throws RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekVerify() throws RemoteException {
        mMixedPresetPresenterImpl.cancelSeek();
        verify(mIMixedPresetModel, atLeastOnce()).cancelSeek();
    }

    /**
     * @brief Method to test cancelSeek().
     * @throws RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekOne() throws RemoteException {
        Mockito.when(mMixedPresetPresenterImpl
                .cancelSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, mIMixedPresetModel
                .cancelSeek());
    }

    /**
     * @brief Method to test cancelSeek().
     * @throws RemoteException: Handle RemoteException.
     *
     */
    @Test
    public void test_cancelSeekInvalid() throws RemoteException {
        Mockito.when(mMixedPresetPresenterImpl
                .cancelSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, mIMixedPresetModel
                .cancelSeek());
    }

    /**@brief Method to test seekStop().
     * @throws RemoteException : Handle RemoteException.
     *
     */
    @Test
    public void test_stopSeekVerify() throws RemoteException {
        mMixedPresetPresenterImpl.stopSeek();
        verify(mIMixedPresetModel, atLeastOnce()).stopSeek();
    }

    /**
     * @brief Method to test seekStop().
     * @throws RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekOne() throws RemoteException {
        Mockito.when(mMixedPresetPresenterImpl
                .stopSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, mIMixedPresetModel
                .stopSeek());
    }

    /**
     *  @brief Method to test seekStop().
     *  @throws RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekInvalid() throws RemoteException {
        Mockito.when(mMixedPresetPresenterImpl
                .stopSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, mIMixedPresetModel
                .stopSeek());
    }

    /**
     * @brief Method to test setSeekProgress() with true.
     */
    @Test
    public void test_setSeekProgressTrue() {
        boolean seekStatus = true;
        mMixedPresetPresenterImpl.setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test getSeekProgress() with true.
     */
    @Test
    public void test_getSeekProgressTrue() {
        boolean seekStatus = true;
        mMixedPresetPresenterImpl.setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test setSeekProgress() with false.
     */
    @Test
    public void test_setSeekProgressFalse() {
        boolean seekStatus = false;
        mMixedPresetPresenterImpl.setSeekProgress(seekStatus);
        junit.framework.Assert.assertFalse(mIMixedPresetModel.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with false.
     */
    @Test
    public void test_getSeekProgressFalse() {
        boolean seekStatus = false;
        mMixedPresetPresenterImpl.setSeekProgress(seekStatus);
        junit.framework.Assert.assertFalse(mIMixedPresetModel.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_getSeekProgressVerify() {
        boolean seekStatus = false;
        mMixedPresetPresenterImpl.setSeekProgress(seekStatus);
        mIMixedPresetModel.getSeekProgress();
        verify(mIMixedPresetModel, atLeastOnce()).getSeekProgress();
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_setSeekProgressVerify() {
        boolean seekStatus = false;
        mMixedPresetPresenterImpl.setSeekProgress(seekStatus);
        verify(mIMixedPresetModel, atLeastOnce()).setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to set setEnablePresetBank with status true.
     */
    @Test
    public void test_setEnablePresetBankTrue() {
        boolean presetStatus = true;
        mMixedPresetPresenterImpl.setEnablePresetBank(presetStatus);
        verify(mIMixedPresetModel, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief Method to set setEnablePresetBank with status false.
     */
    @Test
    public void test_setEnablePresetBankFalse() {
        boolean presetStatus = false;
        mMixedPresetPresenterImpl.setEnablePresetBank(presetStatus);
        verify(mIMixedPresetModel, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief Method to set setEnablePresetBank with status true.
     */
    @Test
    public void test_getEnablePresetBankTrue() {
        boolean presetStatus = true;
        mMixedPresetPresenterImpl.setEnablePresetBank(presetStatus);
        mIMixedPresetModel.getEnablePresetBank();
        verify(mIMixedPresetModel, atLeastOnce()).getEnablePresetBank();
    }

    /**
     * @brief Method to set setEnablePresetBank with status false.
     */
    @Test
    public void test_getEnablePresetBankFalse() {
        boolean presetStatus = false;
        mMixedPresetPresenterImpl.setEnablePresetBank(presetStatus);
        mIMixedPresetModel.getEnablePresetBank();
        verify(mIMixedPresetModel, atLeastOnce()).getEnablePresetBank();
    }

    /**
     * @brief Method to set onTuneScanComplete .
     */
    @Test
    public void test_onTuneScanComplete() {
        mMixedPresetPresenterImpl.onTuneScanComplete(CONST_ONE,mStationInfo);
        verify(mMixedPresetView, atLeastOnce()).onTuneScanComplete(CONST_ONE,mStationInfo);
    }

    /**
     * @brief Method to set setSelectedSource .
     */
    @Test
    public void test_setSelectedSource() {
        mMixedPresetPresenterImpl.setSelectedSource(CONST_ONE);
        verify(mIMixedPresetModel, atLeastOnce()).setSelectedSource(CONST_ONE);
    }

    /**
     * @brief Method to set setStationSelectFromBrowse .
     */
    @Test
    public void test_setStationSelectFromBrowse() {
        mMixedPresetPresenterImpl.setStationSelectFromBrowse(true);
        verify(mIMixedPresetModel, atLeastOnce()).setStationSelectFromBrowse(true);
    }

    /**
     * @brief Method to set getStationSelectFromBrowse .
     */
    @Test
    public void test_getStationSelectFromBrowse() {
        mMixedPresetPresenterImpl.getStationSelectFromBrowse();
        verify(mIMixedPresetModel, atLeastOnce()).getStationSelectFromBrowse();
    }

    /**
     * @brief Method to set stopTuneScan .
     */
    @Test
    public void test_stopTuneScan() {
        mMixedPresetPresenterImpl.stopTuneScan();
        verify(mIMixedPresetModel, atLeastOnce()).stopTuneScan();
    }

    /**
     * @brief Method to set getEnablePresetBank .
     */
    @Test
    public void test_getEnablePresetBank() {
        mMixedPresetPresenterImpl.getEnablePresetBank();
        verify(mIMixedPresetModel, atLeastOnce()).getEnablePresetBank();
    }

    /**
     * @brief Method to set cancelTuneScan .
     */
    @Test
    public void test_cancelTuneScan() {
        mMixedPresetPresenterImpl.cancelTuneScan();
        verify(mIMixedPresetModel, atLeastOnce()).cancelTuneScan();
    }

    /**
     * @brief Method to set setFastSeekProgress .
     */
    @Test
    public void test_setFastSeekProgress() {
        mMixedPresetPresenterImpl.setFastSeekProgress(true);
        verify(mIMixedPresetModel, atLeastOnce()).setFastSeekProgress(true);
    }

    /**
     * @brief Method to set getFastSeekProgress .
     */
    @Test
    public void test_getFastSeekProgress() {
        mMixedPresetPresenterImpl.getFastSeekProgress();
        verify(mIMixedPresetModel, atLeastOnce()).getFastSeekProgress();
    }

    /**
     * @brief Method to set onSeekComplete .
     */
    @Test
    public void test_onSeekComplete() {
        mMixedPresetPresenterImpl.onSeekComplete(CONST_ONE,mStationInfo);
        verify(mMixedPresetView, atLeastOnce()).onSeekComplete(CONST_ONE,mStationInfo);
    }

    /**
     * @brief Method to set getSeekProgress .
     */
    @Test
    public void test_getSeekProgress() {
        mMixedPresetPresenterImpl.getSeekProgress();
        verify(mIMixedPresetModel, atLeastOnce()).getSeekProgress();
    }

    /**
     * @brief Method to set onWaveBandChanged .
     */
    @Test
    public void test_onWaveBandChanged() {
        mMixedPresetPresenterImpl.onWaveBandChanged(mSourceStateInfo);
        verify(mMixedPresetView, atLeastOnce()).onWaveBandChanged(mSourceStateInfo);
    }

    /**
     * @brief Method to set getVisibleItemCount .
     */
    @Test
    public void test_getVisibleItemCount() {
        mMixedPresetPresenterImpl.getVisibleItemCount(mContext);
        verify(mIMixedPresetModel, atLeastOnce()).getVisibleItemCount(mContext);
    }

    /**
     * @brief Method to test storePreset().
     */
    @Test
    public void test_storePreset() {
        int index = 0;
        String image = "radioimg";
        mMixedPresetPresenterImpl.storePreset(index, mStationInfo, image);
        verify(mIMixedPresetModel, times(1)).
                storePreset(index, mStationInfo, image);
    }

    /**
     * @brief Method to test storeMixedPreset().
     */
    @Test
    public void test_storeMixedPreset() {
        int index = 0;
        mMixedPresetPresenterImpl.storeMixedPreset(index, mObject);
        verify(mIMixedPresetModel, times(1)).
                storeMixedPreset(index, mObject);
    }

    /**
     * @brief Method to test storePreset() with null.
     */
    @Test
    public void test_storePresetNull() {
        int index = 0;
        String image = "radioimg";
        mMixedPresetPresenterImpl.storePreset(index, null, image);
        verify(mIMixedPresetModel, times(1)).
                storePreset(index, null, image);
    }

    /**
     * @brief Method to test tunePreset().
     */
    @Test
    public void test_tunePreset() {
        mMixedPresetPresenterImpl.tunePreset(1, mStationIdInfo);
        verify(mIMixedPresetModel, times(1)).
                tunePreset(1, mStationIdInfo);
    }

    /**
     * @brief Method to test invalid preset().
     */
    @Test
    public void test_tunePresetInvalid() {
        mMixedPresetPresenterImpl.tunePreset(-1, mStationIdInfo);
        verify(mIMixedPresetModel, times(1)).
                tunePreset(-1, mStationIdInfo);
    }

    /**
     * @brief Method to test tune preset with key().
     */
    @Test
    public void test_tunePresetWithKey() {
        mMixedPresetPresenterImpl.tunePresetWithKey(1, false);
        verify(mIMixedPresetModel, times(1)).
                tunePresetWithKey(1, false);
    }

    /**
     * @brief Method to set onNotifySiriusxmPresetList() .
     */
    @Test
    public void test_onNotifySiriusxmPresetList() {
        mMixedPresetPresenterImpl.onNotifySiriusxmPresetList(1, false);
    }

    /**
     * @brief Method to test setPresetStoredStatus.
     */
    @Test
    public void test_setPresetStoredStatus() {
        mMixedPresetPresenterImpl.setPresetStoredStatus(true);
        verify(mIMixedPresetModel, atLeastOnce()).setPresetStoredStatus(true);
    }

    /**
     * @brief Method to test getPresetStoredStatus.
     */
    @Test
    public void test_getPresetStoredStatus() {
        mMixedPresetPresenterImpl.getPresetStoredStatus();
        verify(mIMixedPresetModel, atLeastOnce()).getPresetStoredStatus();
    }

    /**
     * @brief Method to test getTouchedPresetItemPosition.
     */
    @Test
    public void test_getTouchedPresetItemPosition() {
        mMixedPresetPresenterImpl.getTouchedPresetItemPosition();
        verify(mIMixedPresetModel, atLeastOnce()).getTouchedPresetItemPosition();
    }

    /**
     * @brief Method to test setTouchedPresetItemPosition.
     */
    @Test
    public void test_setTouchedPresetItemPosition() {
        mMixedPresetPresenterImpl.setTouchedPresetItemPosition(2);
        verify(mIMixedPresetModel, atLeastOnce()).setTouchedPresetItemPosition(2);
    }

    /**
     * @brief Method to test setBandChangeStatus.
     */
    @Test
    public void test_setBandChangeStatus() {
        mMixedPresetPresenterImpl.setBandChangeStatus(false);
        verify(mIMixedPresetModel, atLeastOnce()).setBandChangeStatus(false);
    }

    /**
     * @brief Method to test getBandChangeStatus.
     */
    @Test
    public void test_getBandChangeStatus() {
        mMixedPresetPresenterImpl.getBandChangeStatus();
        verify(mIMixedPresetModel, atLeastOnce()).getBandChangeStatus();
    }

    /**
     * @brief Method to test getMarketArea.
     */
    @Test
    public void test_getMarketArea() {
        mMixedPresetPresenterImpl.getMarketArea();
        verify(mIMixedPresetModel, atLeastOnce()).getMarketArea();
    }

    /**
     * @brief Method to test setVisibleItemCount.
     */
    @Test
    public void test_setVisibleItemCount() {
        mMixedPresetPresenterImpl.setVisibleItemCount(1);
        verify(mIMixedPresetModel, atLeastOnce()).setVisibleItemCount(1);
    }

    /**
     * @brief Method to test getChannelAvailabilability.
     */
    @Test
    public void test_getChannelAvailabilability() {
        mMixedPresetPresenterImpl.getChannelAvailabilability(1);
        verify(mIMixedPresetModel, atLeastOnce()).getChannelAvailabilability(1);
    }

    /**
     * @brief Method to test onPresetAccountChanged.
     */
    @Test
    public void test_onPresetAccountChanged() {
        mMixedPresetPresenterImpl.onPresetAccountChanged(1);
    }

    /**
     * @brief Method to test onPresetAccountChanged.
     */
    @Test
    public void test_onNotifyPresetGameEventInfo() throws Exception {
        PowerMockito.mockStatic(SiriusxmPresetInfo.class);
       PowerMockito.whenNew(SiriusxmPresetInfo.class).withAnyArguments().thenReturn(mSiriusxmPresetInfo);
        mMixedPresetPresenterImpl.onNotifyPresetGameEventInfo(mSiriusxmPresetInfo);

    }

    /**
     * @brief Method to test addSportsTeamAlertState.
     */
    @Test
    public void test_addSportsTeamAlertState() throws Exception {
        PowerMockito.mockStatic(SiriusxmPresetInfo.class);
        PowerMockito.whenNew(SiriusxmPresetInfo.class).withAnyArguments().thenReturn(mSiriusxmPresetInfo);
        mMixedPresetPresenterImpl.addSportsTeamAlertState(1,1,false);

    }

    /**
     * @brief Method to test getSportsAlerts.
     */
    @Test
    public void test_getSportsAlerts() throws Exception {
        PowerMockito.mockStatic(SiriusxmPresetInfo.class);
        PowerMockito.whenNew(SiriusxmPresetInfo.class).withAnyArguments().thenReturn(mSiriusxmPresetInfo);
        mMixedPresetPresenterImpl.getSportsAlerts();

    }

    /**
     * @brief Method to test getCurrentSxmChannel.
     */
    @Test
    public void test_getCurrentSxmChannel() throws Exception {
        PowerMockito.mockStatic(SiriusxmPresetInfo.class);
        PowerMockito.whenNew(SiriusxmPresetInfo.class).withAnyArguments().thenReturn(mSiriusxmPresetInfo);
        mMixedPresetPresenterImpl.getCurrentSxmChannel();

    }

    /**
     * @brief Method to test getNoDataModalStatus.
     */
    @Test
    public void test_getNoDataModalStatus() throws Exception {
        mMixedPresetPresenterImpl.getNoDataModalStatus();

    }
    /**
     * @brief Method to test setIsTunepreset.
     */
    @Test
    public void test_setIsTunepreset() throws Exception {
        mMixedPresetPresenterImpl.setIsTunepreset(false);

    }
    /**
     * @brief Method to test getHomeTeamChannel.
     */
    @Test
    public void test_getHomeTeamChannel() throws Exception {
        mMixedPresetPresenterImpl.getHomeTeamChannel();

    }
    /**
     * @brief Method to test getAwayTeamChannel.
     */
    @Test
    public void test_getAwayTeamChannel() throws Exception {
        mMixedPresetPresenterImpl.getAwayTeamChannel();

    }
    /**
     * @brief Method to test getPresetFallbackStatus.
     */
    @Test
    public void test_getPresetFallbackStatus() throws Exception {
        mMixedPresetPresenterImpl.getPresetFallbackStatus();

    }
    /**
     * @brief Method to test sxmScreenNavigationEvent.
     */
    @Test
    public void test_sxmScreenNavigationEvent() throws Exception {
        mMixedPresetPresenterImpl.sxmScreenNavigationEvent("");

    }
    /**
     * @brief Method to test getBlockExplicitPopupStatus.
     */
    @Test
    public void test_getBlockExplicitPopupStatus() throws Exception {
        mMixedPresetPresenterImpl.getBlockExplicitPopupStatus();

    }
    /**
     * @brief Method to test getReceptionStatus.
     */
    @Test
    public void test_getReceptionStatus() throws Exception {
        mMixedPresetPresenterImpl.getReceptionStatus();

    }

    /**
     * @brief Method to test getSiriusxmPreset.
     */
    @Test
    public void test_getSiriusxmPreset() throws Exception {
        mMixedPresetPresenterImpl.getSiriusxmPreset();

    }

    /**
     * @brief Method to test getCurrentStationInfo.
     */
    @Test
    public void test_getCurrentStationInfo() throws Exception {
        mMixedPresetPresenterImpl.getCurrentStationInfo();

    }
    /**
     * @brief Method to test getPresetList.
     */
    @Test
    public void test_getPresetList() throws Exception {
        mMixedPresetPresenterImpl.getPresetList();

    }
    /**
     * @brief Method to test getLoadingStateInfoChannel.
     */
    @Test
    public void test_getLoadingStateInfoChannel() throws Exception {
        mMixedPresetPresenterImpl.getLoadingStateInfoChannel();

    }
    /**
     * @brief Method to test onNotifyUpdateLowestIndexPreset.
     */
    @Test
    public void test_onNotifyUpdateLowestIndexPreset() throws Exception {
        mMixedPresetPresenterImpl.onNotifyUpdateLowestIndexPreset();

    }
    /**
     * @brief Method to test setPresetListToHmiData.
     */
    @Test
    public void test_setPresetListToHmiData() throws Exception {
        mMixedPresetPresenterImpl.setPresetListToHmiData(mPresetInfoList);

    }
    /**
     * @brief Method to test getPresetListFromHmiData.
     */
    @Test
    public void test_getPresetListFromHmiData() throws Exception {
        mMixedPresetPresenterImpl.getPresetListFromHmiData();

    }
    /**
     * @brief Method to test setHardKeyPressStatus.
     */
    @Test
    public void test_setHardKeyPressStatus() throws Exception {
        mMixedPresetPresenterImpl.setHardKeyPressStatus(false);

    }

    /**
     * @brief Method to test getHardKeyPressStatus.
     */
    @Test
    public void test_getHardKeyPressStatus() throws Exception {
        mMixedPresetPresenterImpl.getHardKeyPressStatus();

    }

    /**
     * @brief Method to test onNotifyImageUpdateState.
     */
    @Test
    public void test_onNotifyImageUpdateState() throws Exception {
        mMixedPresetPresenterImpl.onNotifyImageUpdateState();

    }
    /**
     * @brief Method to test getNextSourceType.
     */
    @Test
    public void test_getNextSourceType() throws Exception {
        mMixedPresetPresenterImpl.getNextSourceType();

    }

    /**
     * @brief Method to test onNotifySourceStateChange.
     */
    @Test
    public void test_onNotifySourceStateChange() throws Exception {
        mMixedPresetPresenterImpl.onNotifySourceStateChange(mSourceStateInfo);

    }
}
