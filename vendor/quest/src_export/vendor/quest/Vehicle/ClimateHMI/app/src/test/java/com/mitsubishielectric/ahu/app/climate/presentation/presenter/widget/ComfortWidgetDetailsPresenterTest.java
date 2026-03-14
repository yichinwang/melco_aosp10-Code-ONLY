/**
 * @file       ComfortWidgetDetailsPresenterTest.java
 * @brief      This file contains test implementation of ComfortWidgetDetailsPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import android.content.Context;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ComfortServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ComfortWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ComfortWidgetMessageHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IComfortWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IComfortWidgetRightDriverPage;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


/**
 * @brief Class to do the unit testing of the class ComfortWidgetDetailsPresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ComfortWidgetDetailsPresenter.class, ComfortWidgetDetailsModel.class,
        ClimateSeatServiceInterfaceManager.class, ComfortServiceInitialState.class,
        ComfortWidgetMessageHandler.class, Util.class})
public class ComfortWidgetDetailsPresenterTest {

    /**
     * Instance of the IComfortWidgetFragment.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the IComfortWidgetFragment.
     */
    @Mock
    IComfortWidgetRightDriverPage mViewListener;

    /**
     * Instance of the IComfortWidgetFragment.
     */
    @Mock
    IComfortWidgetDetailsModel mComfortDetailsModel;

    /**
     * Instance of the IComfortWidgetFragment.
     */
    @Mock
    ComfortWidgetDetailsPresenter comfortWidgetDetailsPresenter;

    /**
     * Instance of the ComfortServiceInitialState.
     */
    @Mock
    ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Instance of the ClimateSeatServiceInterfaceManager.
     */
    ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Array of the heat and wheel status.
     */
    int[] status = {-99, 0, 1, 2, 3, 255};

    /**
     * Array of the fail status.
     */
    int[] failStatus ={-1, 0, 1};

    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ComfortServiceInitialState.class));
        suppress(constructor(ComfortWidgetMessageHandler.class));
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        comfortWidgetDetailsPresenter=new ComfortWidgetDetailsPresenter(mViewListener, mContext);

        mClimateSeatServiceInterfaceManager = ClimateSeatServiceInterfaceManager.getInstance();
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager,"mComfortServiceInitialState",
                mComfortServiceInitialState);
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager,"mLogUtility", mLogUtility);
    }

    /**
     * @brief Method to check the RegisterObserver method.
     */
    @Test
    public void test_isRightHandedDriverSeatZone() {
        when(mComfortDetailsModel.getDriverSeatZone()).thenReturn(0);
        comfortWidgetDetailsPresenter.isRightHandedDriverSeatZone();
    }

    /**
     * @brief Method to check the RegisterObserver method.
     */
    @Test
    public void test_updateDriverDetails() {
        Resources resources = Mockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(mComfortDetailsModel.getDriverSeatZone()).thenReturn(0);
        comfortWidgetDetailsPresenter.updateDriverDetails();
    }

    /**
     * @brief Method to check the GetAllInitialProperty method.
     */
    @Test
    public void test_getAllInitialProperty() {
        comfortWidgetDetailsPresenter.getAllInitialProperty();
        mComfortDetailsModel.getAllCurrentStatus();
        verify(mComfortDetailsModel, times(1)).getAllCurrentStatus();
    }

    /**
     * @brief Method to check the SetDriverHeatedSeat method.
     */
    @Test
    public void test_setDriverHeatedSeat() {
        comfortWidgetDetailsPresenter.setDriverHeatedSeat(0, 0);
        mComfortDetailsModel.setNewDriverHeatedSeatStatus(0, 0);
        verify(mComfortDetailsModel, times(1))
                .setNewDriverHeatedSeatStatus(0, 0);
    }

    /**
     * @brief Method to check the SetDriverVentedSeat method.
     */
    @Test
    public void test_setDriverVentedSeat() {
        comfortWidgetDetailsPresenter.setDriverVentedSeat(0, 0);
        mComfortDetailsModel.setNewDriverVentedSeatStatus(0,0);
        verify(mComfortDetailsModel, times(1))
                .setNewDriverVentedSeatStatus(0,0);
    }

    /**
     * @brief Method to check the SetPassengerHeatedSeat method.
     */
    @Test
    public void test_setPassengerHeatedSeat() {
        comfortWidgetDetailsPresenter.setPassengerHeatedSeat(0, 0);
        mComfortDetailsModel.setNewPassengerHeatedSeatStatus(0,0);
        verify(mComfortDetailsModel, times(1))
                .setNewPassengerHeatedSeatStatus(0, 0);
    }

    /**
     * @brief Method to check the SetPassengerVentedSeat method.
     */
    @Test
    public void test_setPassengerVentedSeat() {

        comfortWidgetDetailsPresenter.setPassengerVentedSeat(0, 0);
        mComfortDetailsModel.setNewPassengerVentedSeatStatus(0, 0);
        verify(mComfortDetailsModel, times(1))
                .setNewPassengerVentedSeatStatus(0, 0);
    }

    /**
     * @brief Method to check the SetHeatedWheal method.
     */
    @Test
    public void test_setHeatedWheal() {
        comfortWidgetDetailsPresenter.setHeatedWheal(0, 0);
        mComfortDetailsModel.setNewHeatedStaringStatus(0, 0);
        verify(mComfortDetailsModel, times(1))
                .setNewHeatedStaringStatus(0, 0);
    }

    /**
     * @brief Method to check the OnUpdateDriverHeatedSeat method.
     */
    @Test
    public void test_onUpdateDriverHeatedSeat() {
        for (int i: status) {
            comfortWidgetDetailsPresenter.onUpdateDriverHeatedSeat(i);
            mViewListener.updatedDriverHeatedSeat(i);
        }
        verify(mViewListener, times(2)).updatedDriverHeatedSeat(0);
    }

    /**
     * @brief Method to check the OnUpdateDriverVentedSeat method.
     */
    @Test
    public void test_onUpdateDriverVentedSeat() {
        for (int i: status) {
            comfortWidgetDetailsPresenter.onUpdateDriverVentedSeat(i);
            mViewListener.updatedDriverVentedSeat(i);
        }
        verify(mViewListener, times(2)).updatedDriverVentedSeat(0);
    }

    /**
     * @brief Method to check the OnUpdatePassengerHeatedSeat method.
     */
    @Test
    public void tes_onUpdatePassengerHeatedSeat() {
        for (int i: status) {
            comfortWidgetDetailsPresenter.onUpdatePassengerHeatedSeat(i);
            mViewListener.updatedPassengerHeatedSeat(i);
        }
        verify(mViewListener, times(2)).updatedPassengerHeatedSeat(0);
    }

    /**
     * @brief Method to check the OnUpdatePassengerVentedSeat method.
     */
    @Test
    public void test_onUpdatePassengerVentedSeat() {
        for (int i: status) {
            comfortWidgetDetailsPresenter.onUpdatePassengerVentedSeat(i);
            mViewListener.updatedPassengerVentedSeat(i);
        }
        verify(mViewListener, times(2)).updatedPassengerVentedSeat(0);
    }

    /**
     * @brief Method to check the OnUpdateHeatedWheal method.
     */
    @Test
    public void test_onUpdateHeatedWheal() {
        for (int i: status) {
            comfortWidgetDetailsPresenter.onUpdateHeatedWheal(i);
            mViewListener.updatedHeatedWheal(i);
        }
        verify(mViewListener, times(2)).updatedHeatedWheal(0);
    }

    /**
     * @brief Method to check the OnHeatedSeatWorkingStatus method.
     */
    @Test
    public void test_onHeatedSeatWorkingStatus() {
        comfortWidgetDetailsPresenter.onHeatedSeatWorkingStatus(Constants.CLIMATE_SEAT_FEATURE_WORKING);
        mViewListener.enableDriverHeatedSeat();
        mViewListener.enablePassengerHeatedSeat();
        verify(mViewListener, times(2)).enableDriverHeatedSeat();
        verify(mViewListener, times(2)).enablePassengerHeatedSeat();
    }

    /**
     * @brief Method to check the OnHeatedSeatWorkingStatusNotWorking method.
     */
    @Test
    public void test_onHeatedSeatWorkingStatusNotWorking() {
        comfortWidgetDetailsPresenter.onHeatedSeatWorkingStatus(-1);
        mViewListener.disableDriverHeatedSeat();
        mViewListener.disablePassengerHeatedSeat();
        verify(mViewListener, times(2)).disableDriverHeatedSeat();
        verify(mViewListener, times(2)).disablePassengerHeatedSeat();
    }

    /**
     * @brief Method to check the OnVentedSeatWorkingStatus method.
     */
    @Test
    public void test_onVentedSeatWorkingStatus() {
        comfortWidgetDetailsPresenter.onVentedSeatWorkingStatus(Constants.CLIMATE_SEAT_FEATURE_WORKING);
        mViewListener.enableDriverVentedSeat();
        mViewListener.enablePassengerVentedSeat();
        verify(mViewListener, times(2)).enableDriverVentedSeat();
        verify(mViewListener, times(2)).enablePassengerVentedSeat();

    }

    /**
     * @brief Method to check the OnVentedSeatWorkingStatusNotAvailable method.
     */
    @Test
    public void test_onVentedSeatWorkingStatusNotAvailable() {
        comfortWidgetDetailsPresenter.onVentedSeatWorkingStatus(-1);
        mViewListener.disableDriverVentedSeat();
        mViewListener.disablePassengerVentedSeat();
        verify(mViewListener, times(2)).disableDriverVentedSeat();
        verify(mViewListener, times(2)).disablePassengerVentedSeat();

    }

    /**
     * @brief Method to check the OnSteeringWorkingStatus method.
     */
    @Test
    public void test_onSteeringWorkingStatus() {
        comfortWidgetDetailsPresenter.onSteeringWorkingStatus(Constants.CLIMATE_SEAT_FEATURE_WORKING);
        mViewListener.enableHeatedWheal();
        verify(mViewListener, times(2)).enableHeatedWheal();
    }

    /**
     * @brief Method to check the OnSteeringWorkingStatusNotAvailable method.
     */
    @Test
    public void test_onSteeringWorkingStatusNotAvailable() {
        comfortWidgetDetailsPresenter.onSteeringWorkingStatus(-1);
        mViewListener.disableHeatedWheal();
        verify(mViewListener, times(2)).disableHeatedWheal();
    }

    /**
     * @brief Method to check the OnDriverSeatZoneChange method.
     */
    @Test
    public void test_onDriverSeatZoneChange() {
        Resources resources = Mockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(mComfortDetailsModel.getDriverSeatZone()).thenReturn(0);
        when(Util.getColorResource(mContext,
                ResourceConstants.COLOR_BACKGROUND_SECONDARY)).thenReturn(0);

        Util.getDrawableResource(mContext,
                ResourceConstants.IC_AIRFLOW_DEFROST_ON_120);
        comfortWidgetDetailsPresenter.onDriverSeatZoneChange();
    }

    /**
     * @brief Method to check the heatedPsgSeatFailStatus method.
     */
    @Test
    public void test_heatedPsgSeatFailStatus() {
        for (int i: failStatus) {
            when(mComfortDetailsModel.getDriverSeatZone()).thenReturn(i);
            comfortWidgetDetailsPresenter.heatedPsgSeatFailStatus(i);
        }
    }


    /**
     * @brief Method to check the ventedDrvSeatFailStatus method.
     */
    @Test
    public void test_ventedDrvSeatFailStatus() {
        for (int i: failStatus) {
            when(mComfortDetailsModel.getDriverSeatZone()).thenReturn(i);
            comfortWidgetDetailsPresenter.ventedDrvSeatFailStatus(i);
        }
    }


    /**
     * @brief Method to check the ventedPsgSeatFailStatus method.
     */
    @Test
    public void test_ventedPsgSeatFailStatus() {
        for (int i: failStatus) {
            when(mComfortDetailsModel.getDriverSeatZone()).thenReturn(i);
            comfortWidgetDetailsPresenter.ventedPsgSeatFailStatus(i);
        }
    }


    /**
     * @brief Method to check the heatedSteeringWheelFailStatus method.
     */
    @Test
    public void test_heatedSteeringWheelFailStatus() {
        for (int i: failStatus) {
            when(mComfortDetailsModel.getDriverSeatZone()).thenReturn(i);
            comfortWidgetDetailsPresenter.heatedSteeringWheelFailStatus(i);
        }
    }

    /**
     * @brief Method to check the heatedDrvSeatFailStatus method.
     */
    @Test
    public void test_heatedDrvSeatFailStatus() {
        for (int i: failStatus) {
            when(mComfortDetailsModel.getDriverSeatZone()).thenReturn(i);
            comfortWidgetDetailsPresenter.heatedDrvSeatFailStatus(i);
        }
    }

    /**
     * @brief Method to check the showDriverHeatedSeat method.
     */
    @Test
    public void test_showDriverHeatedSeat() {
        comfortWidgetDetailsPresenter.showDriverHeatedSeat();
    }

    /**
     * @brief Method to check the showDriverVentedSeat method.
     */
    @Test
    public void test_showDriverVentedSeat() {
        comfortWidgetDetailsPresenter.showDriverVentedSeat();
    }

    /**
     * @brief Method to check the showHeatedWheal method.
     */
    @Test
    public void test_showHeatedWheal() {
        comfortWidgetDetailsPresenter.showHeatedWheal();
    }

    /**
     * @brief Method to check the showPassengerHeatedSeat method.
     */
    @Test
    public void test_showPassengerHeatedSeat() {
        comfortWidgetDetailsPresenter.showPassengerHeatedSeat();
    }

    /**
     * @brief Method to check the showPassengerHeatedSeat method.
     */
    @Test
    public void test_showPassengerVentedSeat() {
        comfortWidgetDetailsPresenter.showPassengerVentedSeat();
    }

    /**
     * @brief Method to check the isHeatedTabAvailable method.
     */
    @Test
    public void test_isHeatedTabAvailable() {
        comfortWidgetDetailsPresenter.isHeatedTabAvailable();
    }

    /**
     * @brief Method to check the isVentedTabAvailable method.
     */
    @Test
    public void test_isVentedTabAvailable() {
        comfortWidgetDetailsPresenter.isVentedTabAvailable();
    }

    /**
     * @brief Method to check the registerObserver method.
     */
    @Test
    public void test_registerObserver() {
        comfortWidgetDetailsPresenter.registerObserver();
    }

    /**
     * @brief Method to check the unRegisterObserver method.
     */
    @Test
    public void test_unRegisterObserver() {
        comfortWidgetDetailsPresenter.unRegisterObserver();
    }
}