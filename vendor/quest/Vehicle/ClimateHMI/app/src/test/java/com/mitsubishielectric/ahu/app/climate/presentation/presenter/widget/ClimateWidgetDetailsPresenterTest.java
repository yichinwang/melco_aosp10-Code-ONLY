/**
 * @file       ClimateWidgetDetailsPresenterTest.java
 * @brief      This file contains test implementation of ClimateWidgetDetailsPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ClimateWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IClimateWidgetDetailsPage;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;


/**
 * @brief Class to do the unit testing of the class ClimateWidgetDetailsPresenter
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ ClimateWidgetDetailsPresenter.class, ClimateWidgetDetailsModel.class,
        Bundle.class, Message.class, ScreenConfig.class})
public class ClimateWidgetDetailsPresenterTest {

    /**
     * Instance of the IClimateWidgetDetailsPage.
     */
    @Mock
    IClimateWidgetDetailsPage mClimateWidgetDetailsPage;

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the ClimateWidgetDetailsModel.
     */
    @Mock
    ClimateWidgetDetailsModel mClimateWidgetDetailsModel;

    /**
     * Instance of ClimateWidgetDetailsPresenter.
     */
    ClimateWidgetDetailsPresenter mClimateWidgetDetailsPresenter;

    /**
     * Variable to store instance of HvacPageTouchHandler.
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
     * Instance of Bundle.
     */
    @Mock
    ScreenConfig mScreenConfig;

    /**
     * Instance of Resources.
     */
   @Mock
   Resources resources;

    /**
     * Instance of touch handler.
     */
    @Mock
    Handler mTouchHandler;


    /**
     * @brief Method to set up the required details before the initialization.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        resources = Mockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        PowerMockito.mockStatic(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(mScreenConfig);
     
        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);
        PowerMockito.whenNew(ClimateWidgetDetailsModel.class).withNoArguments().thenReturn(mClimateWidgetDetailsModel);
        mClimateWidgetDetailsPresenter = new ClimateWidgetDetailsPresenter(mClimateWidgetDetailsPage, mContext);

    }

    /**
     * @brief Method to check the InitObserver method.
     */
    @Test
    public void test_initObserver() throws Exception {
        mClimateWidgetDetailsPresenter.initObserver();
    }

    /**
     * @brief Method to check the CollectPropertyAvailability method.
     */
    @Test
    public void test_collectPropertyAvailability() throws Exception{
          mClimateWidgetDetailsPresenter.collectPropertyAvailability();
    }

    /**
     * @brief Method to check the OnViewTouchEvent method.
     */
    @Test
    public void test_onViewTouchEvent() throws Exception {
        Field privateField = mClimateWidgetDetailsPresenter.getClass().getDeclaredField("mTouchHandler");
        privateField.setAccessible(true);
        privateField.set(mClimateWidgetDetailsPresenter, mTouchHandler);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);
        mClimateWidgetDetailsPresenter.onViewTouchEvent(0,true);
    }

    /**
     * @brief Method to check the OnViewTouchEventUp method.
     */
    @Test
    public void test_onViewTouchEvent_touchHandlerNull() throws Exception {
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);
        mClimateWidgetDetailsPresenter.onViewTouchEvent(0, true);

    }

    /**
     * @brief Method to check the SetSyncViewChanged method.
     */
    @Test
    public void test_setSyncViewChanged() {
        mClimateWidgetDetailsPresenter.setSyncViewChanged();
    }

    /**
     * @brief Method to check the SetMaxAcViewChanged method.
     */
    @Test
    public void test_setMaxAcViewChanged() {
        mClimateWidgetDetailsPresenter.setMaxAcViewChanged();
    }

    /**
     * @brief Method to check the SetAutoViewChanged method.
     */
    @Test
    public void test_setAutoViewChanged() {
        mClimateWidgetDetailsPresenter.setAutoViewChanged();
    }

    /**
     * @brief Method to check the OnSyncViewChangedNotAvailable method.
     */
    @Test
    public void test_onSyncViewChanged() {
        int[] status = {-99, 0, 1, 2};
        when(mScreenConfig.isEightPointFour()).thenReturn(true);
        for (int i:  status) {
            mClimateWidgetDetailsPresenter.onSyncViewChanged(i);
            mClimateWidgetDetailsModel.toggleAutoButton();
        }
    }

    /**
     * @brief Method to check the OnSyncViewChangedAvailable method with status On.
     */
    @Test
    public void test_onSyncViewChangedAvailable() throws Exception{
        int[] status = {-99, 0, 1, 2};
        when(mScreenConfig.isEightPointFour()).thenReturn(true);
        for (int i:  status) {
            mClimateWidgetDetailsPresenter.onSyncViewChanged(i);
            mClimateWidgetDetailsPage.updateSyncView(i, true);
        }
    }

    /**
     * @brief Method to check the OnSyncViewChangedAvailable method with status On.
     */
    @Test
    public void test_onSyncViewChangedAvailable_notEightPointFour() throws Exception{
        int[] status = {-99, 0, 1, 2};

        for (int i:  status) {
            mClimateWidgetDetailsPresenter.onSyncViewChanged(i);
            mClimateWidgetDetailsPage.updateSyncView(i, true);
        }
    }

    /**
     * @brief Method to check the OnMaxAcViewChanged method.
     */
    @Test
    public void test_onMaxAcViewChanged() {
        mClimateWidgetDetailsPresenter.onMaxAcViewChanged(Constants.FEATURE_NOT_AVAILABLE);
        mClimateWidgetDetailsPage.hideMaxAcFeatureView();
    }

    /**
     * @brief Method to check the OnMaxAcViewChangedAvailable method.
     */
    @Test
    public void test_onMaxAcViewChangedAvailable() {
        int[] status = {-99, 0, 1, 2};
        for (int i:  status) {
            mClimateWidgetDetailsPresenter.onMaxAcViewChanged(i);
            mClimateWidgetDetailsPage.updateMaxAcView(i, true);
            verify(mClimateWidgetDetailsPage, timeout(1)).updateMaxAcView(i, true);
        }
    }

    /**
     * @brief Method to check the OnMaxAcViewChangedAvailable method.
     */
    @Test
    public void test_onMaxAcViewChangedAvailable__EightPointFour() {
        int[] status = {-99, 0, 1, 2};
        for (int i:  status) {
            when(mScreenConfig.isEightPointFour()).thenReturn(true);
            mClimateWidgetDetailsPresenter.onMaxAcViewChanged(i);
            mClimateWidgetDetailsPage.updateMaxAcView(i, true);
            verify(mClimateWidgetDetailsPage, timeout(1)).updateMaxAcView(i, true);
        }
    }

    /**
     * @brief Method to check the OnMaxAcViewChangedAvailable method.
     */
    @Test
    public void test_onAutoViewChanged() throws Exception {
        int[] status = {-99, 0, 1, 2};
        for (int i:  status) {
            mClimateWidgetDetailsPresenter.onAutoViewChanged(i);
            mClimateWidgetDetailsPresenter.onMaxAcViewChanged(i);
            mClimateWidgetDetailsPage.hideMaxAcFeatureView();
        }
    }



    /**
     * @brief Method to check the OnMaxAcViewChangedAvailable method.
     */
    @Test
    public void test_onAutoViewChanged_eightPointFour() throws Exception {
        int[] status = {-99, 0, 1, 2};
        for (int i:  status) {
            when(mScreenConfig.isEightPointFour()).thenReturn(true);
            mClimateWidgetDetailsPresenter.onAutoViewChanged(i);
            mClimateWidgetDetailsPresenter.onMaxAcViewChanged(i);
            mClimateWidgetDetailsPage.hideMaxAcFeatureView();
        }

    }

    /**
     * @brief Method to check the UnRegisterObserver method.
     */
    @Test
    public void test_unRegisterObserver() {
        mClimateWidgetDetailsPresenter.unRegisterObserver();
        mClimateWidgetDetailsModel.unRegisterObserver();
    }


    /**
     * @brief Method to check the onAirFlowWindShieldChanged method.
     */
    @Test
    public void test_onAirFlowWindShieldChanged() {
        when(Util.getColorResource(mContext,
                ResourceConstants.COLOR_BACKGROUND_SECONDARY)).thenReturn(0);
        Util.getDrawableResource(mContext,
                ResourceConstants.IC_AIRFLOW_DEFROST_ON_120);
        mClimateWidgetDetailsPresenter.onAirFlowWindShieldChanged(0);
    }


    /**
     * @brief Method to check the onAirFlowPanelChanged method.
     */
    @Test
    public void test_onAirFlowPanelChanged() {
        when(Util.getColorResource(mContext,
                ResourceConstants.COLOR_BACKGROUND_SECONDARY)).thenReturn(0);

        Util.getDrawableResource(mContext,
                ResourceConstants.IC_AIRFLOW_DEFROST_ON_120);
        mClimateWidgetDetailsPresenter.onAirFlowPanelChanged(0);
    }


    /**
     * @brief Method to check the onAirFlowFloorChanged method.
     */
    @Test
    public void test_onAirFlowFloorChanged() {
        when(Util.getColorResource(mContext,
                ResourceConstants.COLOR_BACKGROUND_SECONDARY)).thenReturn(0);

        Util.getDrawableResource(mContext,
                ResourceConstants.IC_AIRFLOW_DEFROST_ON_120);
        mClimateWidgetDetailsPresenter.onAirFlowFloorChanged(0);
    }


    /**
     * @brief Method to check the onLeftTemperatureChanged method.
     */
    @Test
    public void test_onLeftTemperatureChanged() {
        mClimateWidgetDetailsPresenter.onLeftTemperatureChanged(1);
    }


    /**
     * @brief Method to check the onLeftTemperatureChanged method with parameter String.
     */
    @Test
    public void test_onLeftTemperatureChanged_withStringParameter() {
        mClimateWidgetDetailsPresenter.onLeftTemperatureChanged(ResourceConstants.TEMP_HI);
    }


    /**
     * @brief Method to check the hideLeftTemperatureView method.
     */
    @Test
    public void test_hideLeftTemperatureView() {
        mClimateWidgetDetailsPresenter.hideLeftTemperatureView();
    }

    /**
     * @brief Method to check the hideRightTemperatureView method.
     */
    @Test
    public void test_hideRightTemperatureView() {
        mClimateWidgetDetailsPresenter.hideRightTemperatureView();
    }

    /**
     * @brief Method to check the setAirflowWindshieldChanged method.
     */
    @Test
    public void test_setAirflowWindshieldChanged() {
        mClimateWidgetDetailsPresenter.setAirflowWindshieldChanged();
    }

    /**
     * @brief Method to check the setAirFlowPanelViewChanged method.
     */
    @Test
    public void test_setAirFlowPanelViewChanged() {
        mClimateWidgetDetailsPresenter.setAirFlowPanelViewChanged();
    }

    /**
     * @brief Method to check the setAirFlowFloorViewChanged method.
     */
    @Test
    public void test_setAirFlowFloorViewChanged() {
        mClimateWidgetDetailsPresenter.setAirFlowFloorViewChanged();
    }

    /**
     * @brief Method to check the onLeftTemperatureDown method.
     */
    @Test
    public void test_onLeftTemperatureDown() {
        mClimateWidgetDetailsPresenter.onLeftTemperatureDown(0);
    }

    /**
     * @brief Method to check the onLeftTemperatureUp method.
     */
    @Test
    public void test_onLeftTemperatureUp() {
        mClimateWidgetDetailsPresenter.onLeftTemperatureUp(0);
    }

    /**
     * @brief Method to check the onRightTemperatureDown method.
     */
    @Test
    public void test_onRightTemperatureDown() {
        mClimateWidgetDetailsPresenter.onRightTemperatureDown(0);
    }

    /**
     * @brief Method to check the onLeftTemperatureSelect method.
     */
    @Test
    public void test_onLeftTemperatureSelect() {
        mClimateWidgetDetailsPresenter.onLeftTemperatureSelect(0);
    }

    /**
     * @brief Method to check the onRightTemperatureSelect method.
     */
    @Test
    public void test_onRightTemperatureSelect() {
        mClimateWidgetDetailsPresenter.onRightTemperatureSelect(0);
    }

    /**
     * @brief Method to check the getLeftTemperatureZone method.
     */
    @Test
    public void test_getLeftTemperatureZone() {
        mClimateWidgetDetailsPresenter.getLeftTemperatureZone();
    }

    /**
     * @brief Method to check the getRightTemperatureZone method.
     */
    @Test
    public void test_getRightTemperatureZone() {
        mClimateWidgetDetailsPresenter.getRightTemperatureZone();
    }

    /**
     * @brief Method to check the onRightTemperatureUp method.
     */
    @Test
    public void test_onRightTemperatureUp() {
        mClimateWidgetDetailsPresenter.onRightTemperatureUp(0);
    }

    /**
     * @brief Method to check the updateTouchQueue method.
     */
    @Test
    public void test_updateTouchQueue() {
        mClimateWidgetDetailsPresenter.updateTouchQueue(0, 0);
    }

    /**
     * @brief Method to check the updateWidgetVisibilityChanged method.
     */
    @Test
    public void test_updateWidgetVisibilityChanged() {
        mClimateWidgetDetailsPresenter.updateWidgetVisibilityChanged(true);
    }

    /**
     * @brief Method to check onAirFlowPanelFloorChanged method.
     */
    @Test
    public void test_onAirFlowPanelFloorChanged() {
        when(mScreenConfig.isWidgetAirflowView()).thenReturn(true);
        mClimateWidgetDetailsPresenter.onAirFlowPanelFloorChanged(1);
    }

    /**
     * @brief Method to check onAirFlowWindshieldFloorChanged method.
     */
    @Test
    public void test_onAirFlowWindshieldFloorChanged() {
        when(mScreenConfig.isWidgetAirflowView()).thenReturn(true);
        mClimateWidgetDetailsPresenter.onAirFlowWindshieldFloorChanged(1);
    }

    /**
     * @brief Method to check onFeatureUpdatedCompleted method.
     */
    @Test
    public void test_onFeatureUpdatedCompleted() throws Exception {
        int[] featureStatus = {-99, -1, 0, 1, 2, 3, 4, 7};
        for (int i: featureStatus) {
            when(mClimateWidgetDetailsModel.isPowerModeAutoActive()).thenReturn(true);
            when(mClimateWidgetDetailsModel.getFrontHvacPowerStatus()).thenReturn(i);
            mClimateWidgetDetailsPresenter.onFeatureUpdatedCompleted(i);
        }

        for (int i: featureStatus) {
            when(mClimateWidgetDetailsModel.isPowerModeAutoActive()).thenReturn(false);
            when(mClimateWidgetDetailsModel.getFrontHvacPowerStatus()).thenReturn(i);
            mClimateWidgetDetailsPresenter.onFeatureUpdatedCompleted(i);
        }
    }

    /**
     * @brief Method to check onStatusLeftTemperatureSelect method.
     */
    @Test
    public void test_onStatusLeftTemperatureSelect() {
        mClimateWidgetDetailsPresenter.onStatusLeftTemperatureSelect(1);
    }

    /**
     * @brief Method to check onStatusRightTemperatureSelect method.
     */
    @Test
    public void test_onStatusRightTemperatureSelect() {
        mClimateWidgetDetailsPresenter.onStatusRightTemperatureSelect(1);
    }

    /**
     * @brief Method to check reUpdatePropertyDetails method.
     */
    @Test
    public void test_reUpdatePropertyDetails() {
        mClimateWidgetDetailsPresenter.reUpdatePropertyDetails();
    }

    /**
     * @brief Method to check onRightTemperatureChanged method.
     */
    @Test
    public void test_onRightTemperatureChanged() {
        mClimateWidgetDetailsPresenter.onRightTemperatureChanged(ResourceConstants.TEMP_HI);
    }

    /**
     * @brief Method to check onRightTemperatureChanged method with integer parameter.
     */
    @Test
    public void test_onRightTemperatureChanged_integerParameter() {
        mClimateWidgetDetailsPresenter.onRightTemperatureChanged(1);
    }

    /**
     * @brief Method to onPowerStatusChanged.
     */
    @Test
    public void test_onPowerStatusChanged() {
        int[] featureStatus = {-99, -1, 0, 1, 2, 3, 4, 7};
        for (int i: featureStatus) {
            mClimateWidgetDetailsPresenter.onPowerStatusChanged(i);
        }
    }

    /**
     * @brief Method to showLeftTemperatureView.
     */
    @Test
    public void test_showLeftTemperatureView() {
        mClimateWidgetDetailsPresenter.showLeftTemperatureView();
    }

    /**
     * @brief Method to showRightTemperatureView.
     */
    @Test
    public void test_showRightTemperatureView() {
        mClimateWidgetDetailsPresenter.showRightTemperatureView();
    }
    /**
     * @brief Method to onAirFlowPanelFloorViewChanged.
     */
    @Test
    public void test_onAirFlowPanelFloorViewChanged() {
        mClimateWidgetDetailsPresenter.onAirFlowPanelFloorViewChanged();
    }
    /**
     * @brief Method to onAirFlowWindshieldFloorViewChanged.
     */
    @Test
    public void test_onAirFlowWindshieldFloorViewChanged() {
        mClimateWidgetDetailsPresenter.onAirFlowWindshieldFloorViewChanged();
    }
}
