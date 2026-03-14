/**
 * @file ClimatePassengerPresenterTest.java
 * @brief This file contains test implementation of ClimateFrontOffPresenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Rosmy Mohan
 */
package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimateFrontOffModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.presentation.view.ClimateFrontFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateFrontOffView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;

/**
 * @brief Test for ClimateFrontOffPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateFrontOffPresenter.class, ClimateFrontOffModel.class, ClimateFrontFragment.class,
        Bundle.class, Message.class})
public class ClimateFrontOffPresenterTest {

    /**
     * Variable to store mock object of IClimateFrontOffView
     */
    @Mock
    IClimateFrontOffView mClimateFrontOffView;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store list of ClimateProperties
     */
    ArrayList<ClimateProperty> mFeatures;

    /**
     * Variable to store instance of ITouchUpdater.
     */
    @Mock
    ITouchUpdater mITouchUpdater;

    /**
     * Variable to store mock object of ClimateFrontOffPresenter
     */
    ClimateFrontOffPresenter mClimateFrontOffPresenter;

    /**
     * Variable to store instance of ClimateFrontOffModel.
     */
    @Mock
    ClimateFrontOffModel mClimateFrontOffModel;

    /**
     * Variable to store instance of HvacPageTouchHandler.
     */
    @Mock
    HvacPageTouchHandler mHvacPageTouchHandler;

    @Mock
    Message msg;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Resources.
     */
    @Mock
    Resources mResources;

    Object mClimateFrontOffModelNotifyOject;

    int[] mProperties = {-99, -1, 0, 1, 2, 3};

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(ClimateFrontOffModel.class).withNoArguments()
                .thenReturn(mClimateFrontOffModel);
        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);
        mFeatures = new ArrayList<>();

        mClimateFrontOffPresenter = new ClimateFrontOffPresenter(mContext, mClimateFrontOffView,
                mITouchUpdater);
        mClimateFrontOffModelNotifyOject = setField();
        when(mContext.getResources()).thenReturn(mResources);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField() throws Exception {
        Field privateField = mClimateFrontOffPresenter.getClass().getDeclaredField("mClimateFrontOffModelNotify");
        privateField.setAccessible(true);
        return privateField.get(mClimateFrontOffPresenter);
    }

    /**
     * @brief Method to test getAllProperty() method.
     */
    @Test
    public void test_getAllProperty() {
        mClimateFrontOffPresenter.getAllProperty();
    }

    /**
     * @brief Method to test start() method.
     */
    @Test
    public void test_start() {
        mClimateFrontOffPresenter.start();
    }

    /**
     * @brief Method to test onViewTouchEvent() method.
     */
    @Test
    public void test_onViewTouchEvent() throws Exception {
        mClimateFrontOffPresenter.onViewTouchEvent(0, true);
    }

    /**
     * @brief Method to test onViewTouchEvent() method.
     */
    @Test
    public void test_onViewTouchEvent_handler() throws Exception {
        Whitebox.setInternalState(mClimateFrontOffPresenter, "mHandler", mHvacPageTouchHandler);
        mClimateFrontOffPresenter.onViewTouchEvent(0, true);
    }

    /**
     * @brief Method to test collectWlDetails() method.
     */
    @Test
    public void test_collectWlDetails() {
        int[] features = {0, 3, 5, 10, 25,};
        for (int j: features) {
            ClimateProperty climateProperty = new ClimateProperty(j);
            mFeatures.add(climateProperty);
            PowerMockito.when(mClimateFrontOffModel.getWlPropertyDetails()).thenReturn(mFeatures);
            mClimateFrontOffPresenter.collectWlDetails();
            mClimateFrontOffView.updateWlSyncFeature(true, 0);
        }
    }

    /**
     * @brief Method to test onMaxDefrostChanged() method.
     */
    @Test
    public void test_onMaxDefrostChanged() throws Exception {
        for (int j : mProperties) {
            Whitebox.invokeMethod(mClimateFrontOffModelNotifyOject,"onMaxDefrostChanged", j);
        }
    }

    /**
     * @brief Method to test onFrontDefrostChanged() method.
     */
    @Test
    public void testO_onFrontDefrostChanged() throws Exception {
        for (int j : mProperties) {
            Whitebox.invokeMethod(mClimateFrontOffModelNotifyOject, "onFrontDefrostChanged", j);
        }
    }

    /**
     * @brief Method to test onRearDefrostChanged() method with status not feature not available.
     */
    @Test
    public void test_onRearDefrostChanged() throws Exception {
        for (int j : mProperties) {
            Whitebox.invokeMethod(mClimateFrontOffModelNotifyOject, "onRearDefrostChanged", j);
        }
    }

    /**
     * @brief Method to test stop() method.
     */
    @Test
    public void test_stop() {
        mClimateFrontOffPresenter.stop();
    }

    /**
     * @brief Method to test onClimateStatusViewChanged() method.
     */
    @Test
    public void test_onClimateStatusViewChanged() {
        mClimateFrontOffPresenter.onClimateStatusViewChanged(1);
    }


    /**
     * @brief Method to test onRearDefrostViewChanged() method.
     */
    @Test
    public void test_onRearDefrostViewChanged() {
        mClimateFrontOffPresenter.onRearDefrostViewChanged(1);
    }

    /**
     * @brief Method to test onFrontDefrostViewChanged() method.
     */
    @Test
    public void test_onFrontDefrostViewChanged() {
        mClimateFrontOffPresenter.onFrontDefrostViewChanged(1);
    }

    /**
     * @brief Method to test onMaxDefrostViewChanged() method.
     */
    @Test
    public void test_onMaxDefrostViewChanged() {
        mClimateFrontOffPresenter.onMaxDefrostViewChanged(1);
    }

    /**
     * @brief Method to test getRightTempAvailability() method.
     */
    @Test
    public void testO_getRightTempAvailability() {
        mClimateFrontOffPresenter.getRightTempAvailability();
    }

    /**
     * @brief Method to test getLeftTempAvailability() method.
     */
    @Test
    public void testO_getLeftTempAvailability() {
        mClimateFrontOffPresenter.getLeftTempAvailability();
    }

}
