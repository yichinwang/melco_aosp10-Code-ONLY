/**
 * @file       RadioMetadataPresenterImplTest.java
 * @brief      This file contains test implementation of RadioMetadataPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioMetadataModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioMetadataModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioMetadataView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for RadioMetadataPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioMetadataPresenterImpl.class,
        RadioHmiServiceInterface.class
})

public class RadioMetadataPresenterImplTest {

    /**
     * Variable to store mock object of RadioMetadataPresenterImpl.
     */
    @InjectMocks
    RadioMetadataPresenterImpl mRadioMetadataPresenterImpl;

    /**
     * Variable to store mock object of RadioMetadataModelImpl.
     */
    @Mock
    RadioMetadataModelImpl mRadioMetadataModelImpl;

    /**
     * Variable to store mock object of MediaBasePresenterImpl.
     */
    @Mock
    MediaBasePresenterImpl mMediaBasePresenter;

    /**
     * Variable to store mock object of IRadioMetadataView.
     */
    @Mock
    IRadioMetadataView mRadioMetadataView;

    /**
     * Variable to store mock object of List<String>.
     */
    @Mock
    List<String> mRadioLinkingData;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    StationInfo mStationInfo;

    /**
     * Variable store object of mRadioMetadataModel.
     */
    @Mock
    private IRadioMetadataModel mRadioMetadataModel;

    /**
     * Variable to store mock object of MetaInfo.
     */
    @Mock
    MetaInfo mMetaInfo;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ServiceInterfaceManager.class));
        suppress(methodsDeclaredIn(ServiceInterfaceManager.class));
        suppress(constructor(RadioMetadataModelImpl.class));
        suppress(methodsDeclaredIn(RadioMetadataModelImpl.class));
        suppress(constructor(MediaBaseModelImpl.class));
        suppress(methodsDeclaredIn(MediaBaseModelImpl.class));
        try {
            Field stepExprField = mRadioMetadataPresenterImpl.getClass().getDeclaredField("mRadioMetadataModel");
            FieldSetter.setField(mRadioMetadataPresenterImpl, stepExprField, mRadioMetadataModel);
            Field FieldRadioMetadataView = mRadioMetadataPresenterImpl.getClass().getDeclaredField("mRadioMetadataView");
            FieldSetter.setField(mRadioMetadataPresenterImpl, FieldRadioMetadataView, mRadioMetadataView);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test RadioMetadataPresenterImpl initialisation.
     */
    @Test
    public void test_initialisation() {
        RadioMetadataPresenterImpl mRadioMetadataPresenter = new RadioMetadataPresenterImpl(mRadioMetadataView);
    }

    /**
     * @brief Method to test getCurrentMetadata().
     */
    @Test
    public void test_getCurrentMetadata() {
        when(mRadioMetadataPresenterImpl.getCurrentMetadata()).thenReturn(mMetaInfo);
        assertEquals(mMetaInfo, mRadioMetadataPresenterImpl.getCurrentMetadata());
    }

    /**
     * @brief Method to test getCurrentMetadata() with null.
     */
    @Test
    public void test_getCurrentMetadataNull() {
        when(mRadioMetadataModelImpl.getCurrentMetadata()).thenReturn(null);
        assertEquals(null, mRadioMetadataPresenterImpl.getCurrentMetadata());
    }

    /**
     * @brief Method to test getCurrentStationInfo().
     */
    @Test
    public void test_getCurrentStationInfo() {
        when(mRadioMetadataPresenterImpl.getCurrentStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, mRadioMetadataPresenterImpl.getCurrentStationInfo());
    }

    /**
     * @brief Method to test getCurrentStationInfo() with null.
     */
    @Test
    public void test_getCurrentStationInfoNull() {
        when(mRadioMetadataModelImpl.getCurrentStationInfo()).thenReturn(null);
        assertEquals(null, mRadioMetadataPresenterImpl.getCurrentStationInfo());
    }

    /**
     * @brief Method to test onNotifyRadioMetadata().
     */
    @Test
    public void test_onNotifyRadioMetadata() {
        mRadioMetadataPresenterImpl.onMetaDataChanged(mMetaInfo);
        verify(mRadioMetadataView, times(1)).onMetaDataChanged(mMetaInfo);
    }

    /**
     * @brief Method to test onNotifyRadioMetadata() with null values.
     */
    @Test
    public void test_onNotifyRadioMetadataNull() {
        mRadioMetadataPresenterImpl.onMetaDataChanged(mMetaInfo);
        verify(mRadioMetadataView, times(1)).onMetaDataChanged(mMetaInfo);
    }

    /**
     * @brief Method to test onNotifyCurrentStationChange()..
     */
    @Test
    public void test_onNotifyCurrentStationChange() {
        mRadioMetadataPresenterImpl.onCurrentStationChanged(mStationInfo);
        verify(mRadioMetadataView, times(1))
                .onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test onNotifyCurrentStationChange() with null values.
     */
    @Test
    public void test_onNotifyStationChangeNull() {
        mRadioMetadataPresenterImpl.onCurrentStationChanged(mStationInfo);
        verify(mRadioMetadataView, times(1))
                .onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test onTuneScanComplete().
     */
    @Test
    public void test_onTuneScanComplete() {
        mRadioMetadataPresenterImpl.onTuneScanComplete(mStationInfo);
        verify(mRadioMetadataView, times(1))
                .onTuneScanComplete(mStationInfo);
    }

    /**
     * @brief Method to test onTuneScanComplete() with null values.
     */
    @Test
    public void test_onTuneScanCompleteNull() {
        mRadioMetadataPresenterImpl.onTuneScanComplete(mStationInfo);
        verify(mRadioMetadataView, times(1))
                .onTuneScanComplete(mStationInfo);
    }

    /**
     * @brief Method to test onTuneComplete().
     */
    @Test
    public void test_onTuneComplete() {
        mRadioMetadataPresenterImpl.onTuneComplete(mStationInfo);
        verify(mRadioMetadataView, times(1))
                .onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test onTuneComplete() with null values.
     */
    @Test
    public void test_onTuneCompleteNull() {
        mRadioMetadataPresenterImpl.onTuneComplete(mStationInfo);
        verify(mRadioMetadataView, times(1))
                .onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test onTuneScanContinue().
     */
    @Test
    public void test_onTuneScanContinue() {
        mRadioMetadataPresenterImpl.onTuneScanContinue(mStationInfo);
        verify(mRadioMetadataView, times(1))
                .onTuneScanContinue(mStationInfo);
    }

    /**
     * @brief Method to test onTuneScanContinue() with null values.
     */
    @Test
    public void test_onTuneScanContinueNull() {
        mRadioMetadataPresenterImpl.onTuneScanContinue(mStationInfo);
        verify(mRadioMetadataView, times(1))
                .onTuneScanContinue(mStationInfo);
    }

    /**
     * @brief Method to test getFastSeekProgress().
     */
    @Test
    public void test_getFastSeekProgress() {
        mRadioMetadataPresenterImpl.getFastSeekProgress();
        assertFalse(mRadioMetadataPresenterImpl
                .getFastSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress().
     */
    @Test
    public void test_getSeekProgress() {
        mRadioMetadataPresenterImpl.getSeekProgress();
        assertFalse(mRadioMetadataPresenterImpl
                .getSeekProgress());
    }

    /**
     * @brief Method to test getMarketArea().
     */
    @Test
    public void test_getMarketArea() {
        mRadioMetadataPresenterImpl.getMarketArea();
    }

    /**
     * @brief Method to test getPresetList().
     */
    @Test
    public void test_getPresetList() {
        mRadioMetadataPresenterImpl.getPresetList();
    }

    /**
     * @brief Method to test setStationTunedStatus().
     */
    @Test
    public void test_setStationTunedStatus() {
        mRadioMetadataPresenterImpl.setStationTunedStatus(false);
    }

    /**
     * @brief Method to test requestAlbumArt().
     */
    @Test
    public void test_requestAlbumArt() {
        mRadioMetadataPresenterImpl.requestAlbumArt(2);
    }

    /**
     * @brief Method to test getAnnouncementType().
     */
    @Test
    public void test_getAnnouncementType() {
        mRadioMetadataPresenterImpl.getAnnouncementType();
    }

    /**
     * @brief Method to test getReceptionStatus().
     */
    @Test
    public void test_getReceptionStatus() {
        mRadioMetadataPresenterImpl.getReceptionStatus();
        assertEquals(0, mRadioMetadataPresenterImpl.getReceptionStatus());

    }

    /**
     * @brief Method to test getRadioLinkingData().
     */
    @Test
    public void test_getRadioLinkingData() {
        mRadioMetadataPresenterImpl.getReceptionStatus();

    }

    /**
     * @brief Method to test setRadioLinkingData().
     */
    @Test
    public void test_setRadioLinkingData() {
        mRadioMetadataPresenterImpl.setRadioLinkingData(mRadioLinkingData);

    }

    /**
     * @brief Method to test onUpdateTaIcon().
     */
    @Test
    public void test_onUpdateTaIcon() {
        mRadioMetadataPresenterImpl.onUpdateTaIcon(false);

    }

    /**
     * @brief Method to test getStationTunedStatus().
     */
    @Test
    public void test_getStationTunedStatus() {
        mRadioMetadataPresenterImpl.getStationTunedStatus();

    }

    /**
     * @brief Method to test getTunedPresetStationName().
     */
    @Test
    public void test_getTunedPresetStationName() {
        mRadioMetadataPresenterImpl.getTunedPresetStationName();

    }

    /**
     * @brief Method to test onTimeFormatChanged().
     */
    @Test
    public void test_onTimeFormatChanged() {
        mRadioMetadataPresenterImpl.onTimeFormatChanged(2);

    }
    /**
     * @brief Method to test getCurrentTimeFormat().
     */
    @Test
    public void test_getCurrentTimeFormat() {
        mRadioMetadataPresenterImpl.getCurrentTimeFormat();

    }

    /**
     * @brief Method to test getAfStatus().
     */
    @Test
    public void test_getAfStatus() {
        mRadioMetadataPresenterImpl.getAfStatus();

    }

    /**
     * @brief Method to test notifyAfStatusChange().
     */
    @Test
    public void test_notifyAfStatusChange() {
        mRadioMetadataPresenterImpl.notifyAfStatusChange(2);

    }

    /**
     * @brief Method to test getTunedPresetStationShortName() with null value.
     */
    @Test
    public void test_getTunedPresetStationShortNameNull() {
        mRadioMetadataPresenterImpl.getTunedPresetStationShortName();
        assertEquals(null, mRadioMetadataPresenterImpl.getTunedPresetStationShortName());
    }

    /**
     * @brief Method to test onSeekComplete.
     */
    @Test
    public void test_onSeekComplete() {
        mRadioMetadataPresenterImpl.onSeekComplete(Constants.DEFAULT_INT_VALUE_ONE,mStationInfo);
        verify(mRadioMetadataView, times(1))
                .onSeekComplete(Constants.DEFAULT_INT_VALUE_ONE,mStationInfo);
    }

    /**
     * @brief Method to test onFailedServiceFollowing.
     */
    @Test
    public void onFailedServiceFollowingTest() {
        StationInfo statinInfoObj = new StationInfo();
        mRadioMetadataPresenterImpl.onFailedServiceFollowing(statinInfoObj);
        verify(mRadioMetadataView, times(1))
                .onFailedServiceFollowing(statinInfoObj);
        verifyNoMoreInteractions(mRadioMetadataView);
    }

    /**
     * @brief Method to test onStationLogoChanged.
     */
    @Test
    public void onStationLogoChangedTest() {
        StationInfo statinInfoObj = new StationInfo();
        mRadioMetadataPresenterImpl.onStationLogoChanged(statinInfoObj);
        verify(mRadioMetadataView, times(1))
                .onStationLogoChanged(statinInfoObj);
        verifyNoMoreInteractions(mRadioMetadataView);
    }

    /**
     * @brief Method to test onAlbumArtChangedTest.
     */
    @Test
    public void onAlbumArtChangedTest() {
        MetaInfo metaInfo = new MetaInfo();
        mRadioMetadataPresenterImpl.onAlbumArtChanged(metaInfo);
        verify(mRadioMetadataView, times(1))
                .onAlbumArtChanged(metaInfo);
        verifyNoMoreInteractions(mRadioMetadataView);
    }

    /**
     * @brief Method to test onRequestAlbumArt.
     */
    @Test
    public void onRequestAlbumArtTest() {
        MetaInfo metaInfo = new MetaInfo();
        mRadioMetadataPresenterImpl.onRequestAlbumArt(0,metaInfo);
        verify(mRadioMetadataView, times(1))
                .onRequestAlbumArt(0,metaInfo);
        verifyNoMoreInteractions(mRadioMetadataView);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mRadioMetadataPresenterImpl.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test getLinkMetadataInfo.
     */
    @Test
    public void test_getLinkMetadataInfo() {
        when(mRadioMetadataPresenterImpl.getLinkMetadataInfo()).thenReturn(mMetaInfo);
        assertEquals(mMetaInfo, mRadioMetadataPresenterImpl.getLinkMetadataInfo());
    }

    /**
     * @brief Method to test getCurrentStationEpgList.
     */
    @Test
    public void test_getCurrentStationEpgList() {
        List<EpgInfo> epgs = new ArrayList<>();
        EpgInfo epgInfo = PowerMockito.mock(EpgInfo.class);
        epgs.add(epgInfo);
        when(mRadioMetadataPresenterImpl.getCurrentStationEpgList()).thenReturn(epgs);
        assertEquals(epgs, mRadioMetadataPresenterImpl.getCurrentStationEpgList());
    }

    /**
     * @brief Method to test onCurrentEpgChanged.
     */
    @Test
    public void test_onCurrentEpgChanged() {
        List<EpgInfo> epgs = new ArrayList<>();
        EpgInfo epgInfo = PowerMockito.mock(EpgInfo.class);
        epgs.add(epgInfo);
        StationIdInfo serviceId = PowerMockito.mock(StationIdInfo.class);
        mRadioMetadataPresenterImpl.onCurrentEpgChanged(RadioConstants.EpgReason
                .EPG_UPDATE_REASON_CURRENT_STATION, serviceId, epgs);
        verify(mRadioMetadataView, times(RadioConstants.ONE_VALUE))
                .onCurrentEpgChanged(RadioConstants.EpgReason.EPG_UPDATE_REASON_CURRENT_STATION
                        , serviceId, epgs);
    }

    /**
     * @brief Method to test getDisplayImageType.
     */
    @Test
    public void test_getDisplayImageType() {
        when(mRadioMetadataPresenterImpl.getDisplayImageType()).thenReturn(RadioConstants.ONE_VALUE);
        assertEquals(RadioConstants.ONE_VALUE, mRadioMetadataPresenterImpl.getDisplayImageType());
    }

    /**
     * @brief Method to test onDisplayImageTypeChanged.
     */
    @Test
    public void test_onDisplayImageTypeChanged() {
        mRadioMetadataPresenterImpl.onDisplayImageTypeChanged(RadioConstants.ZERO_VALUE);
        verify(mRadioMetadataView, times(RadioConstants.ONE_VALUE))
                .onDisplayImageTypeChanged(RadioConstants.ZERO_VALUE);
        verifyNoMoreInteractions(mRadioMetadataView);
    }

    /**
     * @brief Method to test onDisplayImageTypeChanged on
     */
    @Test
    public void test_onDisplayImageTypeChangedOn() {
        mRadioMetadataPresenterImpl.onDisplayImageTypeChanged(RadioConstants.ONE_VALUE);
        verify(mRadioMetadataView, times(RadioConstants.ONE_VALUE))
                .onDisplayImageTypeChanged(RadioConstants.ONE_VALUE);
        verifyNoMoreInteractions(mRadioMetadataView);
    }

    /**
     * @brief Method to test onDisplayImageTypeChanged invalid
     */
    @Test
    public void test_onDisplayImageTypeChangedInvalid() {
        mRadioMetadataPresenterImpl.onDisplayImageTypeChanged(RadioConstants.DEFAULT_INT);
        verify(mRadioMetadataView, times(RadioConstants.ONE_VALUE))
                .onDisplayImageTypeChanged(RadioConstants.DEFAULT_INT);
        verifyNoMoreInteractions(mRadioMetadataView);
    }
}