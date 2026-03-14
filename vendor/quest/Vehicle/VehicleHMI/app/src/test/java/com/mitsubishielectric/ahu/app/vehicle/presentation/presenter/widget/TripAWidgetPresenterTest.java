/**
 * @file       TripAWidgetPresenterTest.java
 * @brief      This file contains test implementation of TripAWidgetPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripAWidgetModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripWidgetBaseView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

/**
 * @brief Test for TripAWidgetPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TripAWidgetPresenter.class, LogUtility.class})
public class TripAWidgetPresenterTest {

    /**
     * Variable to store mock object of ITripWidgetBaseView.
     */
    @Mock
    private ITripWidgetBaseView mTripWidgetBaseView;

    /**
     * Variable to store mock object of TripAWidgetModel.
     */
    @Mock
    private TripAWidgetModel mTripAWidgetModel;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store mock object of TripAWidgetPresenter.
     */
    private TripAWidgetPresenter mTripAWidgetPresenter;

    /**
     * Variable to store mock object of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(TripAWidgetModel.class).withNoArguments().thenReturn(mTripAWidgetModel);
        PowerMockito.mockStatic(LogUtility.class);
        mTripAWidgetPresenter = new TripAWidgetPresenter(mTripWidgetBaseView);
    }

    /**
     * Method to test addTrip() method.
     */
    @Test
    public void test_addTrip(){
        mTripAWidgetPresenter.addTrip();
        verify(mTripWidgetBaseView, times(1)).addBaseFragment();
    }

    /**
     * Method to test initialize() method.
     */
    @Test
    public void test_initialize() {
        mTripAWidgetPresenter.initialize(mContext);
        verify(mTripAWidgetModel, times(1)).initializeService(mContext);
    }

    /**
     * Method to test unInitializeService() method.
     */
    @Test
    public void test_unInitializeService() {
        mTripAWidgetPresenter.unInitializeService(mContext);
        verify(mTripAWidgetModel, times(1)).unInitializeService(mContext);
    }

}