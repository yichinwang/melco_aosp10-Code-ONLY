/**
 * @file       RadioHmiDataTest.java
 * @brief      This file contains test implementation of RadioHmiDataTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jasla MP
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import android.content.Context;
import android.os.Parcelable;

import com.google.common.base.Verify;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_FALSE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TEN;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TRUE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INVALID_POSITION;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.booleanThat;

/**
 * @brief Test class for RadioHmiData class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        LogUtility.class,
        RadioHmiServiceInterface.class
})

public class RadioHmiDataTest {

    /**
     * Variable to store object of RadioHmiData.
     */
    private RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store mock object of  List<String>.
     */
    @Mock
    private ArrayList<String> mRadioLinkingData;


    /**
     * Variable to store mock object of List<PresetInfo>.
     */
    @Mock
    private List<PresetInfo> mPresetListWithSiriusxm;

    /**
     * Variable to store EnsembleInfo List object.
     **/
    @Mock
    private List<EnsembleInfo> mEnsembleInfoList;

    /**
     * Variable to store ptyInfos List object.
     **/
    @Mock
    private List<PtyInfo> mPtyInfoList;


    /**
     * Variable to store mock object of Parcelable for recycler view state.
     */
    @Mock
    private Parcelable mRecyclerViewState;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        mRadioHmiData = new RadioHmiData();
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test setRadioStationInfo().
     */
    @Test
    public void test_setRadioStationInfo() {
        mRadioHmiData.setRadioStationInfo(mStationInfo);
        assertEquals(mStationInfo,mRadioHmiData.getRadioStationInfo());
    }

    /**
     * @brief Method to test setRadioStationInfo() with null.
     */
    @Test
    public void test_setRadioStationInfoNull() {
        mRadioHmiData.setRadioStationInfo(null);
        assertEquals(null,mRadioHmiData.getRadioStationInfo());
    }

    /**
     * @brief Method to test setPresetButtonPressStatus() with true.
     */
    @Test
    public void test_setPresetButtonPressStatusTrue() {
        boolean presetButtonPressStatus=true;
        mRadioHmiData.setPresetButtonPressStatus(presetButtonPressStatus);
        assertEquals(presetButtonPressStatus,mRadioHmiData.getPresetButtonPressStatus());
    }

    /**
     * @brief Method to test setPresetButtonPressStatus() with false.
     */
    @Test
    public void test_setPresetButtonPressStatusFalse() {
        boolean presetButtonPressStatus=false;
        mRadioHmiData.setPresetButtonPressStatus(presetButtonPressStatus);
        assertEquals(presetButtonPressStatus,mRadioHmiData.getPresetButtonPressStatus());
    }

    /**
     * @brief Method to test setRecyclerViewState().
     */
    @Test
    public void test_setRecyclerViewState() {
        mRadioHmiData.setRecyclerViewState(mRecyclerViewState);
        assertEquals(mRecyclerViewState,mRadioHmiData.getRecyclerViewState());
    }

    /**
     * @brief Method to test setRecyclerViewState() with null.
     */
    @Test
    public void test_setRecyclerViewStateNull() {
        mRadioHmiData.setRecyclerViewState(null);
        assertEquals(null,mRadioHmiData.getRecyclerViewState());
    }

    /**
     * @brief Method to test setScrollPosition() when left scroll is true.
     */
    @Test
    public void test_setScrollPositionLeftScrollTrue() {
        mRadioHmiData.setScrollPosition(CONST_TEN, CONST_TRUE, CONST_FALSE);
        assertEquals(CONST_TEN, mRadioHmiData.getScrollPosition());
        assertEquals(CONST_TRUE, mRadioHmiData.getScrollLeftStatus());
        assertEquals(CONST_FALSE, mRadioHmiData.getScrollRightStatus());
    }

    /**
     * @brief Method to test setScrollPosition() when right scroll is true.
     */
    @Test
    public void test_setScrollPositionRightScrollTrue() {
        mRadioHmiData.setScrollPosition(CONST_TEN, CONST_FALSE, CONST_TRUE);
        assertEquals(CONST_TEN, mRadioHmiData.getScrollPosition());
        assertEquals(CONST_FALSE, mRadioHmiData.getScrollLeftStatus());
        assertEquals(CONST_TRUE, mRadioHmiData.getScrollRightStatus());
    }

    /**
     * @brief Method to test setHighLightedIndex() with Invalid values.
     */
    @Test
    public void test_setHighLightedIndexForInvalid() {
        mRadioHmiData.setHighlightedIndex(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mRadioHmiData.getHighLightedIndex());
    }

    /**
     * @brief Method to test setHighlightedIndex() for Valid values.
     */
    @Test
    public void test_setHighLightedIndexForValid() {
        mRadioHmiData.setHighlightedIndex(CONST_TEN);
        assertEquals(CONST_TEN, mRadioHmiData.getHighLightedIndex());
    }

    /**
     * @brief Method to test setHighlightedIndex() for Boundary values.
     */
    @Test
    public void test_setHighLightedIndexForBoundaryValues() {
        int index = 23;
        mRadioHmiData.setHighlightedIndex(index);
        assertEquals(index, mRadioHmiData.getHighLightedIndex());
    }

    /**
     * @brief Method to test setFastSeekScrollStatus() for true.
     */
    @Test
    public void test_setFastSeekScrollStatusTrue() {
        mRadioHmiData.setFastSeekScrollStatus(true);
        assertTrue(mRadioHmiData.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() for true.
     */
    @Test
    public void test_getFastSeekScrollStatusTrue() {
        mRadioHmiData.setFastSeekScrollStatus(true);
        assertTrue(mRadioHmiData.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test setFastSeekScrollStatus() for false.
     */
    @Test
    public void test_setFastSeekScrollStatusFalse() {
        mRadioHmiData.setFastSeekScrollStatus(false);
        assertFalse(mRadioHmiData.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() for false.
     */
    @Test
    public void test_getFastSeekScrollStatusFalse() {
        mRadioHmiData.setFastSeekScrollStatus(false);
        assertFalse(mRadioHmiData.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test getHighlightedIndex() for Boundary values.
     */
    @Test
    public void test_getHighLightedIndexForBoundaryValues() {
        int index = 23;
        mRadioHmiData.setHighlightedIndex(index);
        assertEquals(index, mRadioHmiData.getHighLightedIndex());
    }

    /**
     * @brief Method to test setVisibleItemCount() with equals.
     */
    @Test
    public void test_setVisibleItemCountEquals() {
        int visibleItemCount = 4;
        mRadioHmiData.setVisibleItemCount(visibleItemCount);
        assertEquals(visibleItemCount, mRadioHmiData.getVisibleItemCount());
    }

    /**
     * @brief Method to test getVisibleItemCount() with equals.
     */
    @Test
    public void test_getVisibleItemCountEquals() {
        int visibleItemCount = 4;
        mRadioHmiData.setVisibleItemCount(visibleItemCount);
        assertEquals(visibleItemCount, mRadioHmiData.getVisibleItemCount());
    }

    /**
     * @brief Method to test setVisibleItemCount() with not null.
     */
    @Test
    public void test_setVisibleItemCountNotNull() {
        int visibleItemCount = 4;
        mRadioHmiData.setVisibleItemCount(visibleItemCount);
        assertNotNull(mRadioHmiData.getVisibleItemCount());
    }

    /**
     * @brief Method to test getVisibleItemCount() with not null.
     */
    @Test
    public void test_getVisibleItemCountNotNull() {
        int visibleItemCount = 4;
        mRadioHmiData.setVisibleItemCount(visibleItemCount);
        assertNotNull( mRadioHmiData.getVisibleItemCount());
    }

    /**
     * @brief Method to test setPresetBankPosition() with source Sxm.
     */
    @Test
    public void test_setPresetBankPositionSxm() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, Constants.SourceType.SIRIUS_XM);
        assertEquals(CONST_TEN, mRadioHmiData.getPresetBankPosition(Constants.SourceType.SIRIUS_XM));
    }

    /**
     * @brief Method to test setPresetBankPosition() with source BAND_DAB.
     */
    @Test
    public void test_setPresetBankPositionBAND_DAB() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, RadioConstants.Band.BAND_DAB);
        assertEquals(CONST_TEN, mRadioHmiData.getPresetBankPosition(RadioConstants.Band.BAND_DAB));
    }

    /**
     * @brief Method to test setPresetBankPosition() with source Fm.
     */
    @Test
    public void test_setPresetBankPositionFm() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_FM);
        assertEquals(CONST_TEN, mRadioHmiData.getPresetBankPosition(Constants.SourceType.RADIO_FM));
    }

    /**
     * @brief Method to test setPresetBankPosition() with source SIRIUS_XM.
     */
    @Test
    public void test_setPresetBankPosition_SIRIUS_XM() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, Constants.SourceType.SIRIUS_XM);
        assertEquals(0, mRadioHmiData.getPresetBankPosition(Constants.SourceType.RADIO_FM));
    }

    /**
     * @brief Method to test setPresetBankPosition() with source BAND_DAB.
     */
    @Test
    public void test_setPresetBankPosition_BAND_DAB() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, RadioConstants.Band.BAND_DAB);
        assertEquals(0, mRadioHmiData.getPresetBankPosition(Constants.SourceType.RADIO_FM));
    }

    /**
     * @brief Method to test setInitialVisibleCount
     */
    @Test
    public void test_setInitialVisibleCount() throws NoSuchFieldException, IllegalAccessException {

        mPresetListWithSiriusxm = new ArrayList<>();
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setGenreName("");
        presetInfo.setSourceType(2);
        mPresetListWithSiriusxm.add(presetInfo);

        Field field = mRadioHmiData.getClass()
                .getDeclaredField("sPresetListWithSiriusxm");
        field.setAccessible(true);
        field.set(mRadioHmiData, mPresetListWithSiriusxm);

        mRadioHmiData.setPresetListWithSiriusxm(mPresetListWithSiriusxm);

    }

    /**
     * @brief Method to test getPresetListWithSiriusxm
     */
    @Test
    public void test_getPresetListWithSiriusxm() throws NoSuchFieldException, IllegalAccessException {

        mPresetListWithSiriusxm = new ArrayList<>();
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setGenreName("");
        presetInfo.setSourceType(2);
        mPresetListWithSiriusxm.add(presetInfo);

        Field field = mRadioHmiData.getClass()
                .getDeclaredField("sPresetListWithSiriusxm");
        field.setAccessible(true);
        field.set(mRadioHmiData, mPresetListWithSiriusxm);

        mRadioHmiData.getPresetListWithSiriusxm();

    }

   /**
     * @brief Method to test getPresetListWithSiriusxm else case
     */
    @Test
    public void test_getPresetListWithSiriusxm_null() throws NoSuchFieldException, IllegalAccessException {

        mPresetListWithSiriusxm = new ArrayList<>();
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setGenreName("");
        presetInfo.setSourceType(2);
        mPresetListWithSiriusxm.add(presetInfo);

        Field field = mRadioHmiData.getClass()
                .getDeclaredField("sPresetListWithSiriusxm");
        field.setAccessible(true);
        field.set(mRadioHmiData, null);

        mRadioHmiData.getPresetListWithSiriusxm();

    }


    /**
     * @brief Method to test setPresetBankPosition() with source Am.
     */
    @Test
    public void test_setPresetBankPositionAm() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_AM);
        assertEquals(CONST_TEN, mRadioHmiData.getPresetBankPosition(Constants.SourceType.RADIO_AM));
    }

    /**
     * @brief Method to test setMarketType
     */
    @Test
    public void test_setMarketType() {
        mRadioHmiData.setMarketType(CONST_TEN);
    }

    /**
     * @brief Method to test getMarketType
     */
    @Test
    public void test_getMarketType() {
        int result = mRadioHmiData.getMarketType();
        assertEquals(-1, result);

    }

    /**
     * @brief Method to test setRadioLinkingData
     */
    @Test
    public void test_setRadioLinkingData() {
        mRadioHmiData.setRadioLinkingData(mRadioLinkingData);

    }

    /**
     * @brief Method to test getStationTunedStatus
     */
    @Test
    public void test_getStationTunedStatus() {
        boolean result = mRadioHmiData.getStationTunedStatus();
        assertFalse(result);

    }
    /**
     * @brief Method to test setStationTunedStatus
     */
    @Test
    public void test_setStationTunedStatus() {
         mRadioHmiData.setStationTunedStatus(false);

    }

    /**
     * @brief Method to test getTaStatus
     */
    @Test
    public void test_getTaStatus() {
        boolean result = mRadioHmiData.getTaStatus();
        assertFalse(result);

    }

    /**
     * @brief Method to test setTaStatus
     */
    @Test
    public void test_setTaStatus() {
        mRadioHmiData.setTaStatus(false);

    }

    /**
     * @brief Method to test getReceptionStatus
     */
    @Test
    public void test_getReceptionStatus() {
        int result = mRadioHmiData.getReceptionStatus();
        assertEquals(0, result);

    }

    /**
     * @brief Method to test setReceptionStatus
     */
    @Test
    public void test_setReceptionStatus() {
         mRadioHmiData.setReceptionStatus(2);

    }

    /**
     * @brief Method to test getPresetList
     */
    @Test
    public void test_getPresetList() {
         mRadioHmiData.getPresetList();

    }

    /**
     * @brief Method to test setMarketArea
     */
    @Test
    public void test_setMarketArea() {
       mRadioHmiData.setMarketArea(1);

    }

    /**
     * @brief Method to test getMarketArea
     */
    @Test
    public void test_getMarketArea() {
     int result = mRadioHmiData.getMarketArea();
        assertEquals(-1,result);

    }
    /**
     * @brief Method to test setCountryCode
     */
    @Test
    public void test_setCountryCode() {
      mRadioHmiData.setCountryCode(1);

    }
    /**
     * @brief Method to test getCountryCode
     */
    @Test
    public void test_getCountryCode() {
     int result = mRadioHmiData.getCountryCode();
        assertEquals(-1,result);

    }
    /**
     * @brief Method to test setPresetStoredStatus
     */
    @Test
    public void test_setPresetStoredStatus() {
      mRadioHmiData.setPresetStoredStatus(false);

    }
    /**
     * @brief Method to test getPresetStoredStatus
     */
    @Test
    public void test_getPresetStoredStatus() {
     boolean result = mRadioHmiData.getPresetStoredStatus();
        assertFalse(result);

    }

    /**
     * @brief Method to test setPresetBankPosition() with invalid values.
     */
    @Test
    public void test_setPresetBankPositionInvalid() {
        mRadioHmiData.setPresetBankPosition(INVALID_POSITION, ITEM_INVALID);
        assertEquals(CONST_ZERO, mRadioHmiData.getPresetBankPosition(ITEM_INVALID));
    }

    /**
     * @brief Method to test setPresetBankPosition() with not null.
     */
    @Test
    public void test_setPresetBankPositionNotNull() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_AM);
        assertNotNull(mRadioHmiData.getPresetBankPosition(Constants.SourceType.RADIO_AM));
    }

    /**
     * @brief Method to test setEnsembleSubList() .
     */
    @Test
    public void test_setEnsembleSubList() {
        mEnsembleInfoList = new ArrayList<>();
        mRadioHmiData.setEnsembleSubList(mEnsembleInfoList);
        assertEquals(mEnsembleInfoList, mRadioHmiData.getEnsembleSubList());
    }

    /**
     * @brief Method to test setPtyListForGenre() .
     */
    @Test
    public void test_setPtyListForGenre() {
        mPtyInfoList = new ArrayList<>();
        mRadioHmiData.setPtyListForGenre(mPtyInfoList);
        assertEquals(mPtyInfoList, mRadioHmiData.getPtyListForGenre());
    }

    /**
     * @brief Method to test getPresetBankPosition() with source Fm.
     */
    @Test
    public void test_getPresetBankPositionFm() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_FM);
        assertEquals(CONST_TEN, mRadioHmiData.getPresetBankPosition(Constants.SourceType.RADIO_FM));
    }

    /**
     * @brief Method to test getPresetBankPosition() with source Am.
     */
    @Test
    public void test_getPresetBankPositionAm() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_AM);
        assertEquals(CONST_TEN, mRadioHmiData.getPresetBankPosition(Constants.SourceType.RADIO_AM));
    }

    /**
     * @brief Method to test getPresetBankPosition() with invalid values.
     */
    @Test
    public void test_getPresetBankPositionInvalid() {
        mRadioHmiData.setPresetBankPosition(INVALID_POSITION, ITEM_INVALID);
        assertEquals(CONST_ZERO, mRadioHmiData.getPresetBankPosition(ITEM_INVALID));
    }

    /**
     * @brief Method to test getPresetBankPosition() with not null.
     */
    @Test
    public void test_getPresetBankPositionNotNull() {
        mRadioHmiData.setPresetBankPosition(CONST_TEN, Constants.SourceType.RADIO_AM);
        assertNotNull(mRadioHmiData.getPresetBankPosition(Constants.SourceType.RADIO_AM));
    }

    /**
     * @brief Method to test setSeekProgress() with true.
     */
    @Test
    public void test_setSeekProgressTrue() {
       boolean seekStatus = true;
        mRadioHmiData.setSeekProgress(seekStatus);
        assertTrue(mRadioHmiData.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with true.
     */
    @Test
    public void test_getSeekProgressTrue() {
        boolean seekStatus = true;
        mRadioHmiData.setSeekProgress(seekStatus);
        assertTrue(mRadioHmiData.getSeekProgress());
    }

    /**
     * @brief Method to test setSeekProgress() with false.
     */
    @Test
    public void test_setSeekProgressFalse() {
       boolean seekStatus = false;
        mRadioHmiData.setSeekProgress(seekStatus);
        assertFalse(mRadioHmiData.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with false.
     */
    @Test
    public void test_getSeekProgressFalse() {
       boolean seekStatus = false;
        mRadioHmiData.setSeekProgress(seekStatus);
        assertFalse(mRadioHmiData.getSeekProgress());
    }

    /**
     * @brief Method to test setLowestIndexPreset() with true.
     */
    @Test
    public void test_setLowestIndexPresetTrue() {
        boolean presetStatus = true;
        mRadioHmiData.setLowestIndexPreset(presetStatus);
        assertTrue(mRadioHmiData.getLowestIndexPreset());
    }

    /**
     * @brief Method to test setLowestIndexPreset() with false.
     */
    @Test
    public void test_setLowestIndexPresetFalse() {
        boolean presetStatus = false;
        mRadioHmiData.setLowestIndexPreset(presetStatus);
        assertFalse(mRadioHmiData.getLowestIndexPreset());
    }

    /**
     * @brief Method to test getLowestIndexPreset() with true.
     */
    @Test
    public void test_getLowestIndexPresetTrue() {
        boolean presetStatus = true;
        mRadioHmiData.setLowestIndexPreset(presetStatus);
        assertTrue(mRadioHmiData.getLowestIndexPreset());
    }

    /**
     * @brief Method to test getLowestIndexPreset() with false.
     */
    @Test
    public void test_getLowestIndexPresetFalse() {
        boolean presetStatus = false;
        mRadioHmiData.setLowestIndexPreset(presetStatus);
        assertFalse(mRadioHmiData.getLowestIndexPreset());
    }

    /**
     * @brief Method to test getTouchedPresetItemPosition
     */
    @Test
    public void test_getTouchedPresetItemPosition() {
        boolean presetStatus = false;
        int position = mRadioHmiData.getTouchedPresetItemPosition();
        Assert.assertEquals(-1, position);

    }

    /**
     * @brief Method to test setTouchedPresetItemPosition
     */
    @Test
    public void test_setTouchedPresetItemPosition() {
        boolean presetStatus = false;
        mRadioHmiData.setTouchedPresetItemPosition(2);
    }

     /**
     * @brief Method to test setEnablePresetBank() with true.
     */
    @Test
    public void test_setEnablePresetBankTrue() {
        boolean presetStatus = true;
        mRadioHmiData.setEnablePresetBank(presetStatus);
        assertTrue(mRadioHmiData.getEnablePresetBank());
    }

    /**
     * @brief Method to test setEnablePresetBank() with false.
     */
    @Test
    public void test_setEnablePresetBankFalse() {
        boolean presetStatus = false;
        mRadioHmiData.setEnablePresetBank(presetStatus);
        assertFalse(mRadioHmiData.getEnablePresetBank());
    }

    /**
     * @brief Method to test getEnablePresetBank() with true.
     */
    @Test
    public void test_getEnablePresetBankTrue() {
        boolean presetStatus = true;
        mRadioHmiData.setEnablePresetBank(presetStatus);
        assertTrue(mRadioHmiData.getEnablePresetBank());
    }

    /**
     * @brief Method to test getEnablePresetBank() with false.
     */
    @Test
    public void test_getEnablePresetBankFalse() {
        boolean presetStatus = false;
        mRadioHmiData.setEnablePresetBank(presetStatus);
        assertFalse(mRadioHmiData.getEnablePresetBank());
    }

    /**
     * @brief Method to test getCancelSeek() with false.
     */
    @Test
    public void test_getCancelSeek() {
        mRadioHmiData.getCancelSeek();
        assertFalse(mRadioHmiData.getCancelSeek());
    }

    /**
     * @brief Method to test setCancelSeek() with false.
     */
    @Test
    public void test_setCancelSeek() {
        mRadioHmiData.setCancelSeek(false);
        assertFalse(mRadioHmiData.getCancelSeek());
    }

    /**
     * @brief Method to test getStationSelectFromBrowse() with false.
     */
    @Test
    public void test_getStationSelectFromBrowse() {
        mRadioHmiData.getStationSelectFromBrowse();
        assertNotNull(mRadioHmiData.getStationSelectFromBrowse());
    }

    /**
     * @brief Method to test setStationSelectFromBrowse() with false.
     */
    @Test
    public void test_setStationSelectFromBrowse() {
        mRadioHmiData.setStationSelectFromBrowse(false);
        assertFalse(mRadioHmiData.getStationSelectFromBrowse());
    }

    /**
     * @brief Method to test getFastseekProgress() with false.
     */
    @Test
    public void test_getFastSeekProgress() {
        mRadioHmiData.getFastseekProgress();
        assertNotNull(mRadioHmiData.getFastseekProgress());
    }

    /**
     * @brief Method to test setFastSeekProgress() with false.
     */
    @Test
    public void test_setFastSeekProgress() {
        mRadioHmiData.setFastSeekProgress(false);
        assertFalse(mRadioHmiData.getFastseekProgress());
    }

    /**
     * @brief Method to test setSelectedSource() with false.
     */
    @Test
    public void test_setSelectedSource() {
        mRadioHmiData.setSelectedSource(1);
        assertNotNull(mRadioHmiData.getSelectedSource());
    }

    /**
     * @brief Method to test getSelectedSource().
     */
    @Test
    public void test_getSelectedSource() {
        mRadioHmiData.getSelectedSource();
        assertNotNull(mRadioHmiData.getSelectedSource());
    }

}
