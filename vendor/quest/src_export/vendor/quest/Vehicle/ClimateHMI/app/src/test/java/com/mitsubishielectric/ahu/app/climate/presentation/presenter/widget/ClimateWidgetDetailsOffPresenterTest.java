/**
 * @file       ClimateWidgetDetailsOffPresenterTest.java
 * @brief      This file contains test implementation of ClimateWidgetDetailsOffPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ClimateWidgetDetailsOffModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IClimateWidgetDetailsOffInterface;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import java.lang.reflect.Field;


/**
 * @brief Class to do the unit testing of the class ClimateWidgetDetailsOffPresenter */



@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateWidgetDetailsOffPresenter.class, ClimateWidgetDetailsOffModel.class,
        Message.class, Bundle.class})
public class ClimateWidgetDetailsOffPresenterTest {

    /**
     * Instance of the IClimateWidgetDetailsOffInterface.
     */
    @Mock
    IClimateWidgetDetailsOffInterface mViewOffPageListener;

    /**
     * Instance of the IClimateWidgetDetailsOffModel.
     */
    @Mock
    ClimateWidgetDetailsOffModel mClimateWidgetDetailsOffModel;

    /**
     * Instance of the ClimateWidgetDetailsOffPresenter.
     */
    ClimateWidgetDetailsOffPresenter climateWidgetDetailsOffPresenter;

    /**
     * Instance of HvacPageTouchHandler.
     */
    @Mock
    HvacPageTouchHandler mHvacPageTouchHandler;

    /**
     * Instance of Message.
     */
    @Mock
    Message msg;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;


    /**
     * @brief Method to set up the required details before the initialization.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(ClimateWidgetDetailsOffModel.class).withNoArguments()
                .thenReturn(mClimateWidgetDetailsOffModel);
        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);
        climateWidgetDetailsOffPresenter  = new ClimateWidgetDetailsOffPresenter(mViewOffPageListener);
        mClimateWidgetDetailsOffModel = new ClimateWidgetDetailsOffModel();
    }

    /**
     * @brief Method to check the SetClimatePowerStatus method.
     */
    @Test
    public void test_setClimatePowerStatus() {
        climateWidgetDetailsOffPresenter.setClimatePowerStatus(0);
        mClimateWidgetDetailsOffModel.setPowerButtonStatus(0);
        verify(mClimateWidgetDetailsOffModel, times(2))
                .setPowerButtonStatus(0);
    }

    /**
     * @brief Method to check the OnViewTouchEvent on Touch in.
     */
    @Test
    public void test_onViewTouchEvent() throws Exception{
        Field privateField = climateWidgetDetailsOffPresenter.getClass().getDeclaredField("mHandler");
        privateField.setAccessible(true);
        privateField.set(climateWidgetDetailsOffPresenter, mHvacPageTouchHandler);

        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);
        climateWidgetDetailsOffPresenter.onViewTouchEvent(0,true);

    }

    /**
     * @brief Method to check the OnViewTouchEvent on Touch in.
     */
    @Test
    public void test_onViewTouchEvent_handlerNull() throws Exception{
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);
        climateWidgetDetailsOffPresenter.onViewTouchEvent(0,true);

    }

    /**
     * @brief Method to check the updateTouchQueue.
     */
    @Test
    public void test_updateTouchQueue() {
        climateWidgetDetailsOffPresenter.updateTouchQueue(0, 0);
    }
}