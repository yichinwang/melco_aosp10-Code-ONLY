/**
 * @file       ClimateWidgetPresenterTest.java
 * @brief      This file contains test implementation of ClimateWidgetPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ClimateWidgetModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IClimateWidgetModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IClimateWidgetFragment;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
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
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;

/**
 * @brief Class to do the unit testing of the class ClimateWidgetPresenter
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateWidgetPresenter.class, HvacServiceInterfaceManager.class,
        LogUtility.class})

public class ClimateWidgetPresenterTest {

    /**
     * Instance of the IClimateWidgetFragment.
     */
    @Mock
    IClimateWidgetFragment mClimateWidgetFragment;

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the IClimateWidgetModel.
     */
    @Mock
    ClimateWidgetModel mClimateWidgetModel;

    /**
     * Instance of the ClimateWidgetPresenter.
     */
    @Mock
    ClimateWidgetPresenter climateWidgetPresenter;

    /**
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of the LogUtility.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of the HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of the IClimateWidgetDetailsPage.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceInterfaceManager.class));
        suppress(constructor(LogUtility.class));
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        climateWidgetPresenter = new ClimateWidgetPresenter(mClimateWidgetFragment, mContext);
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        setPrivateField(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);
    }

    /**
     * @brief Private Method used to initialize the data members in ClimateSeatServiceInterface class.
     * @param className : name of the data member
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */

    private void setPrivateField(Object className, String fieldName, Object value) throws Exception {
        Field privateField = className.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(className, value);
    }

    /**
     * @brief Method to check the BindClimateService method.
     */
    @Test
    public void test_bindClimateService() {
        climateWidgetPresenter.bindClimateService();
        mClimateWidgetModel.bindClimateService(mContext);
        mClimateWidgetFragment.showLoadingPage();
        verify(mClimateWidgetModel, times(1)).bindClimateService(mContext);
        verify(mClimateWidgetFragment, times(1)).showLoadingPage();
    }

    /**
     * @brief Method to check the BindClimateService method.
     */
    @Test
    public void test_unBindClimateService() {
        climateWidgetPresenter.unBindService();
    }

    /**
     * @brief Method to check the RegisterObserver method.
     */
    @Test
    public void test_registerObserver() {
        climateWidgetPresenter.registerObserver();
    }

    /**
     * @brief Method to check the UnRegisterObserver method.
     */
    @Test
    public void test_unRegisterObserver() {
        climateWidgetPresenter.unRegisterObserver();
    }

    /**
     * @brief Method to check the updateWidgetVisibilityChanged method.
     */
    @Test
    public void test_updateWidgetVisibilityChanged() {
        climateWidgetPresenter
                .updateWidgetVisibilityChanged(true);
    }

    /**
     * @brief Method to check the updateFeatureAvailabilityCompleted method.
     */
    @Test
    public void test_updateFeatureAvailabilityCompleted() {
        climateWidgetPresenter
                .updateFeatureAvailabilityCompleted();
    }

    /**
     * @brief Method to check the isClimateOn method.
     */
    @Test
    public void test_isClimateOn() {
        climateWidgetPresenter
                .isClimateOn();
    }

    /**
     * @brief Method to check the isClimatePowerChanged method.
     */
    @Test
    public void test_isClimatePowerChanged() {
        int[] climateStatus ={-1, 0, 1, 2, 3, 4, 7};
        for (int i: climateStatus) {
            when (mClimateWidgetModel.getHvacPowerStatus()).thenReturn(i);
            climateWidgetPresenter.isClimatePowerChanged();
        }
    }

    /**
     * @brief Method to check the OnClimatePowerStatusUpdate method.
     */
    @Test
    public void test_onClimatePowerStatusUpdateOn() {
        int[] climateStatus ={-1, 0, 1, 2, 3, 4, 7};
        for (int i: climateStatus) {
            climateWidgetPresenter.onClimatePowerStatusUpdate(i);
        }
        verify(mClimateWidgetFragment, times(1)).loadDetailsFragment();

    }
}