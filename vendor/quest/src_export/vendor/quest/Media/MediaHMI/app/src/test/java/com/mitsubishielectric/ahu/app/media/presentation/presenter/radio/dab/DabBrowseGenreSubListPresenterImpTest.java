/**
 * @file        DabBrowseGenreSubListPresenterImpTest.java
 * @brief       This file contains the test implementation
 *              of the Dab Genre List presenter class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.LinearLayout;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.IDabBrowseGenreSubListModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabGenreChildManagerFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.IDabBrowseGenreSubListView;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabGenreChildManagerListAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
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
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * @brief Implementation for DabBrowseGenreSubListPresenterImpTest class.
 *        It contains the test implementation of the Dab Genre List presenter class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class,StationInfo.class,DabGenreChildManagerListAdapter.class})
public class DabBrowseGenreSubListPresenterImpTest {

    /**
     * Variable to Store the DabBrowseGenreSubListPresenterImp object
     */
    private DabBrowseGenreSubListPresenterImp mInstance;

    /**
     * Variable to store object of IDabBrowseGenreSubListModel.
     */
    @Mock
    private IDabBrowseGenreSubListView mDabBrowseGenreSubListView;

    /**
     * Variable to store object of IDabBrowseGenreSubListModel.
     */
    @Mock
    private IDabBrowseGenreSubListModel mDabBrowseGenreSubListModel;

    /**
     * LogUtility Instance.
     */
    @Mock
    private LogUtility mLogUtility;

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
    private  DabGenreChildManagerListAdapter mAdapter;

     /**
      * LinearLayout instance.
     */
    @Mock
    private LinearLayout mLinearLayoutDabContainer;

    /**
     * DabGenreChildManagerFragment instance
     */
    @Mock
    private DabGenreChildManagerFragment mDabGenreSubListFragment;

    /**
     * StationInfo instance
     */
    @Mock
    private StationInfo mStation;

    /**
     * Variable to store ptyInfos List object.
     **/
    @Mock
    private List<PtyInfo> mPtyInfoList;


    /**
     * variable to store the DabGenreChildManagerFragment object.
     */
    @Mock
    private DabGenreChildManagerFragment dabGenreChildManagerFragment;

    /**
     * @brief Method to invoke constructor of DabBrowseGenreSubListPresenterImp
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mInstance = new DabBrowseGenreSubListPresenterImp(dabGenreChildManagerFragment);
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStation);

        PowerMockito.mockStatic(DabGenreChildManagerListAdapter.class);
        PowerMockito.whenNew(DabGenreChildManagerListAdapter.class).withAnyArguments().thenReturn(mAdapter);
    }

    /**
     * @brief Method to check DabBrowseGenreSubListPresenterImp object null or not
     */
    @Test
    public void shouldNotBeNull() {
        Assert.assertNotNull(mInstance);
    }

    /**
     * @brief Method to check #onUpdateStationList()
     */
    @Test
    public void onUpdateStationListTest() {
        try {
            //setReflectPrivateField("mAdapter").set(mInstance, mAdapter);
            setReflectPrivateField("mDabBrowseGenreSubListModel").set(mInstance, mDabBrowseGenreSubListModel);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        mInstance.onUpdateStationList(10);
        verify(mDabBrowseGenreSubListModel,times(1)).requestGetStationList(
                RadioConstants.Band.BAND_DAB, 0, 10, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verifyNoMoreInteractions(mDabBrowseGenreSubListModel);
    }

    /**
     * @brief Method to check #updateStationList()
     */
    @Test
    public void updateStationList() {
        try {
            mInstance.updateStationList(mStationInfoArrayList,
                    mStationInfoList,mAdapter,mLinearLayoutDabContainer,
                    mDabGenreSubListFragment,mStation );
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to check #updateStationList station info list null
     */
    @Test
    public void updateStationList_null() {
        try {
            mInstance.updateStationList(mStationInfoArrayList,
                    null,mAdapter,mLinearLayoutDabContainer,
                    mDabGenreSubListFragment,mStation );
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
            mInstance.setPlayingStationIndex(mStation, mAdapter,mStationInfoArrayList);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to check #setPlayingStationIndex else case
     */
    @Test
    public void setPlayingStationIndex_else() {
        try {
            mInstance.setPlayingStationIndex(mStation, null, mStationInfoArrayList);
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
     * @brief Method to check #onNotifyRequestStationList()
     */
    @Test
    public void onNotifyRequestStationListTest() {
        try {
            //setReflectPrivateField("mAdapter").set(mInstance, mAdapter);
            setReflectPrivateField("mDabBrowseGenreSubListView").set(mInstance, mDabBrowseGenreSubListView);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        List<StationInfo> stationInfos = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            StationInfo stationInfo = new StationInfo();
            stationInfos.add(stationInfo);
        }
        mInstance.onNotifyRequestStationList(stationInfos);
        verify(mDabBrowseGenreSubListView,times(1)).onNotifyRequestStationLst(stationInfos);
        verifyNoMoreInteractions(mDabBrowseGenreSubListView);
    }

    /**
     * @brief Method to check #onNotifyRequestStationListComplete()
     */
    @Test
    public void onNotifyRequestStationListCompleteTest() {
        try {
            //setReflectPrivateField("mAdapter").set(mInstance, mAdapter);
            setReflectPrivateField("mDabBrowseGenreSubListView").set(mInstance, mDabBrowseGenreSubListView);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        mInstance.onNotifyRequestStationListComplete(10);
        verify(mDabBrowseGenreSubListView,times(1)).onNotifyRequestStationLstComplete(10);
        verifyNoMoreInteractions(mDabBrowseGenreSubListView);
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
     * @brief Test method for setFilteredStationListByPty()
     */
    @Test
    public void test_setFilteredStationListByPty() {
        try {
            mInstance.setFilteredStationListByPty(1003,mPtyInfoList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Test method for getPtyListForStationList()
     */
    @Test
    public void test_getPtyListForStationList() {
        try {
            mInstance.getPtyListForGenre();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
