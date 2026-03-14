/**
 * @file        DabBrowseEnsembleSubListModeImplTest.java
 * @brief       This file contains the test implementation
 *              of the Dab Ensemble List model class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.DabBrowseEnsembleSubListPresenterImp;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.IDabBrowseEnsembleSubListPresenter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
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
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * @brief Implementation for DabBrowseEnsembleSubListModeImplTest class.
 *        It contains the test implementation of the Dab Ensemble List model class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})

public class DabBrowseEnsembleSubListModeImplTest {

    /**
     * Variable to Store the DabBrowseEnsembleListModelImpl object
     */
    private DabBrowseEnsembleSubListModeImpl mInstance;

    /**
     * LogUtility Instance.
     */
   @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to Store the DabBrowseEnsembleSubListPresenterImp object
     */
    @Mock
    private DabBrowseEnsembleSubListPresenterImp mDabBrowseEnsembleSubListPresenterImp;

    /**
     * Variable used to store object of IDabBrowseEnsembleSubListPresenter.
     */
    @Mock
    private IDabBrowseEnsembleSubListPresenter mDabBrowseEnsembleSubListPresenter;

    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store EnsembleInfo List object.
     **/
    @Mock
    private List<EnsembleInfo> mEnsembleInfoList;

    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * @brief Method to invoke constructor of DabBrowseEnsembleListModelImpl
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mInstance = new DabBrowseEnsembleSubListModeImpl(mDabBrowseEnsembleSubListPresenterImp);

        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(serviceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
    }

    /**
     * @brief Method to check DabBrowseEnsembleListModelImpl object null or not
     */
    @Test
    public void shouldNotBeNull() {
        Assert.assertNotNull(mInstance);
    }

    /**
     * @brief Method to check #requestGetStationList()
     */
    @Test
    public void requestGetStationListTest() {
        mInstance.requestGetStationList(1003, 4, 20, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioHmiServiceInterface, times(1)).requestGetStationList(1003, 4, 20, RadioConstants
                .SORT_MODE.SORT_MODE_FREQUENCY);
        verifyNoMoreInteractions(mRadioHmiServiceInterface);
    }

    /**
     * @brief Method to check #notifyEvent()
     */

    @Test
    public void notifyEventTest() {
       try {
            setReflectPrivateField("mLogUtility").set(mInstance, mLogUtility);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        mInstance.notifyEvent(10, 20);
        Mockito.verify(
                mLogUtility,Mockito.times(1))
                .info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_HMI_EVENT, 10);
    }

    /**
     * @brief Method to check #notifyEventUpdateStationList()
     */
    @Test
    public void notifyEventUpdateStationListTest() {
        try {
            setReflectPrivateField("mLogUtility").set(mInstance, mLogUtility);
            setReflectPrivateField("mDabBrowseEnsembleSubListPresenter").set(mInstance, mDabBrowseEnsembleSubListPresenter);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        mInstance.notifyEvent(37, 20);
        Mockito.verify(
                mLogUtility,Mockito.times(1))
                .info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_HMI_EVENT, 37);
        Mockito.verify(
                mDabBrowseEnsembleSubListPresenter,Mockito.times(1))
                .onUpdateStationList(20);
        Mockito.verifyNoMoreInteractions(mLogUtility);
        Mockito.verifyNoMoreInteractions(mDabBrowseEnsembleSubListPresenter);
    }

    /**
     * @brief Method to check #notifyEventScanStationList()
     */
    @Test
    public void notifyEventScanStationListTest() {
        List<StationInfo> stationInfos = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            StationInfo stationInfo = new StationInfo();
            stationInfos.add(stationInfo);
        }
        try {
            setReflectPrivateField("mLogUtility").set(mInstance, mLogUtility);
            setReflectPrivateField("mDabBrowseEnsembleSubListPresenter").set(mInstance, mDabBrowseEnsembleSubListPresenter);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        mInstance.notifyEvent(20, stationInfos);
        Mockito.verify(
                mLogUtility,Mockito.times(1))
                .info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_HMI_EVENT, 20);
        Mockito.verify(
                mDabBrowseEnsembleSubListPresenter,Mockito.times(1))
                .onNotifyRequestStationList(stationInfos);
        Mockito.verifyNoMoreInteractions(mLogUtility);
        Mockito.verifyNoMoreInteractions(mDabBrowseEnsembleSubListPresenter);
    }

    /**
     * @brief Method to check #notifyEventCompleteStationList()
     */
    @Test
    public void notifyEventCompleteStationListTest() {
        try {
            setReflectPrivateField("mLogUtility").set(mInstance, mLogUtility);
            setReflectPrivateField("mDabBrowseEnsembleSubListPresenter").set(mInstance, mDabBrowseEnsembleSubListPresenter);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        mInstance.notifyEvent(21, 20);
        Mockito.verify(
                mLogUtility,Mockito.times(1))
                .info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_HMI_EVENT, 21);
        Mockito.verify(
                mDabBrowseEnsembleSubListPresenter,Mockito.times(1))
                .onNotifyRequestStationListComplete(20);
        Mockito.verifyNoMoreInteractions(mLogUtility);
        Mockito.verifyNoMoreInteractions(mDabBrowseEnsembleSubListPresenter);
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
     * @brief Test method for setFilteredStationListByEnsemble()
     */
    @Test
    public void test_setFilteredStationListByEnsemble() {
        mInstance.setFilteredStationListByEnsemble(1003, mEnsembleInfoList);
        verify(mRadioHmiServiceInterface, times(1)).setFilteredStationListByEnsemble(1003, mEnsembleInfoList);
        verifyNoMoreInteractions(mRadioHmiServiceInterface);
    }

    /**
     * @brief Test method for getEnsembleSubList()
     */
    @Test
    public void test_getEnsembleSubList() {
        mInstance.getEnsembleSubList();
        when(mRadioHmiData.getEnsembleSubList()).thenReturn(mEnsembleInfoList);
        verifyNoMoreInteractions(mRadioHmiServiceInterface);
    }

}
