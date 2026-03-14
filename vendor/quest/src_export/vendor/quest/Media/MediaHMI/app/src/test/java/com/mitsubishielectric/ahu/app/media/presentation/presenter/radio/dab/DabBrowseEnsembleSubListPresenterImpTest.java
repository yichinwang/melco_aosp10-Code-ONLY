/**
 * @file        DabBrowseEnsembleSubListPresenterImpTest.java
 * @brief       This file contains the test implementation
 *              of the Dab Ensemble List presenter class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import android.widget.LinearLayout;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.IDabBrowseEnsembleSubListModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabEnsambleSubListFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.IDabBrowseEnsembleSubListView;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabEnsambleSubListAdapter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * @brief Implementation for DabBrowseGenreListPresenterImpTest class.
 *        It contains the test implementation of the Dab Ensemble List presenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class,StationInfo.class, DabEnsambleSubListAdapter.class,
        IDabBrowseEnsembleSubListModel.class})
public class DabBrowseEnsembleSubListPresenterImpTest {


    /**
     * ArrayList<StationInfo> instance
     */
    @Mock
    private ArrayList<StationInfo> mStationInfoArrayList;

    /**
     * List<StationInfo> instance
     */
    @Mock
    private List<StationInfo> mStationInfoList;

    /**
     * DabGenreChildManagerListAdapter instance.
     */
    @Mock
    private  DabEnsambleSubListAdapter mAdapter;

    /**
     * LinearLayout instance.
     */
    @Mock
    private LinearLayout mLinearLayoutDabContainer;

    /**
     * StationInfo instance
     */
    @Mock
    private StationInfo mStation;


    /**
     * Constant value for Ten.
     */
    public static final int CONST_TEN = 10;

    /**
     * Variable to Store the DabBrowseEnsembleSubListPresenterImp object
     */
    private DabBrowseEnsembleSubListPresenterImp mInstance;

    /**
     * Variable to store object of IDabBrowseEnsembleSubListView.
     */
    @Mock
    private IDabBrowseEnsembleSubListView mDabBrowseEnsembleSubListView;

    /**
     * Variable to store object of DabEnsambleSubListFragment.
     */
    @Mock
    private DabEnsambleSubListFragment mDabEnsambleSubListFragment;

    /**
     * Variable to store object of IDabBrowseEnsembleSubListModel.
     */
    @Mock
    private IDabBrowseEnsembleSubListModel mDabBrowseGenreSubListModel;

    /**
     * Variable to store EnsembleInfo List object.
     **/
    @Mock
    private List<EnsembleInfo> mEnsembleInfoList;

    /**
     * LogUtility Instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * @brief Method to invoke constructor of DabBrowseEnsembleSubListPresenterImpTest
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mInstance = new DabBrowseEnsembleSubListPresenterImp(mDabEnsambleSubListFragment);

        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStation);

        PowerMockito.mockStatic(DabEnsambleSubListAdapter.class);
        PowerMockito.whenNew(DabEnsambleSubListAdapter.class).withAnyArguments().thenReturn(mAdapter);

    }

    /**
     * @brief Method to check DabBrowseEnsembleSubListPresenterImpTest object null or not
     */
    @Test
    public void shouldNotBeNull() {
        Assert.assertNotNull(mInstance);
    }

    /**
     * @brief Method to check #onUpdateStationList()
     */
    @Test
    public void onUpdateStationListTest() throws Exception{
        doNothing().when(mDabBrowseGenreSubListModel).requestGetStationList(anyInt(),anyInt(),anyInt(),anyInt());
        setReflectPrivateField("mDabBrowseEnsembleSubListModel").set(mInstance,mDabBrowseGenreSubListModel);
        mInstance.onUpdateStationList(10);
        verify(mDabBrowseGenreSubListModel,times(1)).requestGetStationList(
                RadioConstants.Band.BAND_DAB, 0, 10, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verifyNoMoreInteractions(mDabBrowseGenreSubListModel);
    }


    /**
     * @brief Method to check #onNotifyRequestStationList()
     */
    @Test
    public void onNotifyRequestStationListTest() {
        try {
            setReflectPrivateField("mDabBrowseEnsembleSubListView").set(mInstance, mDabBrowseEnsembleSubListView);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        List<StationInfo> stationInfos = new ArrayList<>();
        for (int i = RadioConstants.ZERO_VALUE; i < RadioConstants.CONST_FIVE; i++) {
            StationInfo stationInfo = new StationInfo();
            stationInfos.add(stationInfo);
        }
        mInstance.onNotifyRequestStationList(stationInfos);
        verify(mDabBrowseEnsembleSubListView,times(RadioConstants.ONE_VALUE)).onNotifyRequestStationList(stationInfos);
        verifyNoMoreInteractions(mDabBrowseEnsembleSubListView);
    }

    /**
     * @brief Method to check #onNotifyRequestStationListComplete()
     */
    @Test
    public void onNotifyRequestStationListCompleteTest() {
        try {
            setReflectPrivateField("mDabBrowseEnsembleSubListView").set(mInstance, mDabBrowseEnsembleSubListView);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        mInstance.onNotifyRequestStationListComplete(CONST_TEN);
        verify(mDabBrowseEnsembleSubListView,times(RadioConstants.ONE_VALUE)).onNotifyRequestStationListComplete(10);
        verifyNoMoreInteractions(mDabBrowseEnsembleSubListView);
    }

    /**
     * @brief Method to check #updateStationList()
     */
    @Test
    public void updateStationListTest() {
        try {
            setReflectPrivateField("mLogUtility").set(mInstance, mLogUtility);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        ArrayList<StationInfo> stationInfos = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            StationInfo stationInfo = new StationInfo();
            stationInfos.add(stationInfo);
        }
        List<StationInfo> stationInfoss = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            StationInfo stationInfoo = new StationInfo();
            stationInfoss.add(stationInfoo);
        }
    }

    /**
     * @brief Method to check #updateStationList()
     */
    @Test
    public void updateStationListTestLessStationSize() {
        try {
            setReflectPrivateField("mLogUtility").set(mInstance, mLogUtility);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        ArrayList<StationInfo> stationInfos = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            StationInfo stationInfo = new StationInfo();
            stationInfos.add(stationInfo);
        }
        List<StationInfo> stationInfoss = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            StationInfo stationInfoo = new StationInfo();
            stationInfoss.add(stationInfoo);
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
        Field field = mInstance.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to check #updateStationList()
     */
    @Test
    public void updateStationList() {
        try {
            mInstance.updateStationList(mStationInfoArrayList,
                    mStationInfoList,mAdapter,mLinearLayoutDabContainer,
                    mDabEnsambleSubListFragment,mStation );
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to check #updateStationList() null
     */
    @Test
    public void updateStationList_null() {
        try {
            mInstance.updateStationList(mStationInfoArrayList,
                    null,mAdapter,mLinearLayoutDabContainer,
                    mDabEnsambleSubListFragment,mStation );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to check #setPlayingStationIndex
     */
    @Test
    public void setPlayingStationIndex() {
        try {
            mInstance.setPlayingStationIndex(mStation,
                    mAdapter,mStationInfoArrayList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * @brief Method to check #setPlayingStationIndex null
     */
    @Test
    public void setPlayingStationIndex_null() {
        try {
            mInstance.setPlayingStationIndex(mStation,
                    null,mStationInfoArrayList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to check #onCurrentStationChanged
     */
    @Test
    public void onCurrentStationChanged() {
        try {
            mInstance.onCurrentStationChanged(mStation);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    /**
     * @brief Test method for setFilteredStationListByEnsemble()
     */
    @Test
    public void test_setFilteredStationListByEnsemble() {
        try {
            mInstance.setFilteredStationListByEnsemble(1003, mEnsembleInfoList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Test method for getEnsembleSubList()
     */
    @Test
    public void test_getEnsembleSubList() {
        try {
            mInstance.getEnsembleSubList();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
