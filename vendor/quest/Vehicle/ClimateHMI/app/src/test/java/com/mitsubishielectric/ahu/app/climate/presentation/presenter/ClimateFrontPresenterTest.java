package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimateFrontModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateFrontModelNotify;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateFrontView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateFrontPresenter.class, ClimateFrontModel.class,
        Bundle.class, Message.class, Util.class, ScreenConfig.class})
public class ClimateFrontPresenterTest {

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of IClimateFrontModelInterface
     */
    @Mock
    IClimateFrontView mClimateFrontView;

    /**
     * Variable to store mock object of ClimateFrontModel
     */
    @Mock
    ClimateFrontModel mClimateFrontModel;

    /**
     * Variable to store instance of IClimateFrontModelNotify.
     */
    @Mock
    IClimateFrontModelNotify mIClimateFrontModelNotify;

    /**
     * Variable to store mock object of ClimateFrontPresenter
     */
    ClimateFrontPresenter mClimateFrontPresenter;

    /**
     * Instance of HvacPageTouchHandler.
     */
    @Mock
    HvacPageTouchHandler mHvacPageTouchHandler;

    /**
     * Variable to store instance of ITouchUpdater.
     */
    @Mock
    ITouchUpdater updater;

    /**
     * Instance of Handler.
     */
    @Mock
    Handler mHandler;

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
     * Instance of Resources.
     */
    @Mock
    Resources mResources;

    /**
     * Instance of IUtil.
     */
    @Mock
    IUtil mIUtil;

    /**
     * Instance of ScreenConfig.
     */
    @Mock
    ScreenConfig mScreenConfig;

    /**
     * Array of status.
     */
    int[] status = {-99, 0, 1, 2, 3};

    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);
        PowerMockito.whenNew(ClimateFrontModel.class).withNoArguments()
                .thenReturn(mClimateFrontModel);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(mIUtil);
        PowerMockito.mockStatic(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(mScreenConfig);
        
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);

        mClimateFrontPresenter = new ClimateFrontPresenter(mContext, mClimateFrontView, updater );
        mClimateFrontModel.addPresenterListener(mIClimateFrontModelNotify);
        when(mContext.getResources()).thenReturn(mResources);
        setPrivateField("mHandler", mHandler);
    }

    /**
     * @brief Private Method used to initialize the data members in ClimateSeatServiceInterface class.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) {
        Whitebox.setInternalState(mClimateFrontPresenter, fieldName, value);
    }

    @Test
    public void test_start()  {
        mClimateFrontPresenter.start();
    }

    /**
     * @brief Method to test onViewTouchEvent() method.
     */
    @Test
    public void test_onViewTouchEvent() throws Exception {
        setPrivateField("mHandler", mHandler);
        mClimateFrontPresenter.onViewTouchEvent(0, true);
    }

    /**
     * @brief Method to test onViewTouchEvent() method.
     */
    @Test
    public void test_onViewTouchEvent_handlerNull() throws Exception {
        setPrivateField("mHandler", null);
        mClimateFrontPresenter.onViewTouchEvent(0, true);
    }

    /**
     * @brief Method to test onSyncViewChanged() method.
     */

    @Test
    public void test_onSyncViewChanged(){
        mClimateFrontPresenter.onSyncViewChanged(0);
    }

    /**
     * @brief Method to test onAcViewChanged() method.
     */
    @Test
    public void test_onAcViewChanged(){
        mClimateFrontPresenter.onAcViewChanged(0);
    }

    /**
     * @brief Method to test onClimateStatusViewChanged() method.
     */
    @Test
    public void test_onClimateStatusViewChanged(){
        mClimateFrontPresenter.onClimateStatusViewChanged(anyInt());
    }

    @Test
    public void test_onAirflowWindshieldChanged_pressed() {
        mClimateFrontPresenter.onAirflowWindshieldChanged(0);
    }


    @Test
    public void test_onAirFlowPanelViewChanged(){
       mClimateFrontPresenter.onAirFlowPanelViewChanged(0);
    }

    @Test
    public void test_onAirFlowFloorViewChanged(){
        mClimateFrontPresenter.onAirFlowFloortViewChanged(0);
    }

    @Test
    public void test_onAirFlowPanelFloorViewChanged(){
        mClimateFrontPresenter.onAirFlowPanelFloorViewChanged(0);
    }

    @Test
    public void test_onAirFlowWindshieldFloorViewChanged(){
        mClimateFrontPresenter.onAirFlowWindshieldFloorViewChanged(0);
    }

    @Test
    public void test_onMaxAcViewChanged(){
        mClimateFrontPresenter.onMaxAcViewChanged(0);
    }

    @Test
    public void test_onMaxDefrostViewChanged(){
        mClimateFrontPresenter.onMaxDefrostViewChanged(0);
    }

    @Test
    public void test_onRearDefrostViewChanged(){
        mClimateFrontPresenter.onRearDefrostViewChanged(0);
    }

    @Test
    public void test_onFrontDefrostViewChanged(){
        mClimateFrontPresenter.onFrontDefrostViewChanged(0);
    }

    @Test
    public void test_onRecirculationViewChanged(){
        mClimateFrontPresenter.onRecirculationViewChanged(0);
    }

    @Test
    public void test_onAutoStatusViewChanged(){
        mClimateFrontPresenter.onAutoStatusViewChanged(0);
    }

    @Test
    public void test_onBlowerSpeedSelected(){
        mClimateFrontPresenter.onBlowerSpeedSelected(0, 0);
    }

    @Test
    public void test_onLeftTemperatureDown(){
        mClimateFrontPresenter.onLeftTemperatureDown(0);
    }

    @Test
    public void test_onLeftTemperatureUp(){
        mClimateFrontPresenter.onLeftTemperatureUp(0);
    }

    @Test
    public void test_onRightTemperatureDown(){
        mClimateFrontPresenter.onRightTemperatureDown(0);
    }

    @Test
    public void test_onLeftTemperatureSelect(){
        mClimateFrontPresenter.onLeftTemperatureSelect(0);
    }

    @Test
    public void test_onRightTemperatureSelect(){
        mClimateFrontPresenter.onRightTemperatureSelect(0);
    }

    @Test
    public void test_onRightTemperatureUp(){
        mClimateFrontPresenter.onRightTemperatureUp(0);
    }

    @Test
    public void test_onFeatureUpdatedCompleted_0(){
        int[] fetureStatus = {-99, -1, 0, 1, 2, 3, 4, 7};
        for (int i: fetureStatus) {
            when(mClimateFrontModel.getFrontBlowerSpeed()).thenReturn(i);
            when(mClimateFrontModel.getFrontHvacPowerStatus()).thenReturn(i);
            mClimateFrontPresenter.onFeatureUpdatedCompleted(i);
        }
    }
    
    @Test
    public void test_onSyncChanged(){
        for (int i: status) {
            mClimateFrontPresenter.onSyncChanged(i);
        }
    }

    @Test
    public void test_onAcStatusChanged(){
        for (int i: status) {
            mClimateFrontPresenter.onAcStatusChanged(i);
        }
    }

    @Test
    public void test_onAutoChanged_off() {
        int[] autoStatus = {-99, 0, 1, 2, 3, 4};
        for (int i: autoStatus) {
            when(mClimateFrontModel.getFrontBlowerSpeed()).thenReturn(i);
            mClimateFrontPresenter.onAutoChanged(i);
        }
    }

    @Test
    public  void test_updateBlowerSpeed_off() throws Exception{
        Method method = mClimateFrontPresenter.getClass().getDeclaredMethod("updateBlowerSpeed");
        method.setAccessible(true);
        when( mClimateFrontModel.getFrontBlowerSpeed()).thenReturn(-99);
        method.invoke(mClimateFrontPresenter);
    }

    @Test
    public  void test_updateBlowerSpeed() throws Exception{
        int[]  blowerSpeeds =  {1, 2, 3, 4, 5, 6, 7, 21, 255};
        Method method = mClimateFrontPresenter.getClass().getDeclaredMethod("updateBlowerSpeed");
        method.setAccessible(true);
        for (int j :blowerSpeeds) {
            when(mClimateFrontPresenter.getPowerStatus()).thenReturn(1);
            when( mClimateFrontModel.getFrontBlowerSpeed()).thenReturn(j);
            method.invoke(mClimateFrontPresenter);
        }
    }
    
    @Test
    public void test_onRearDefrostChanged(){
        for (int i: status) {
            mClimateFrontPresenter.onRearDefrostChanged(i);
        }
    }

    @Test
    public void test_onMaxAcChanged(){
        for (int i: status) {
            mClimateFrontPresenter.onMaxAcChanged(i);
        }
    }

    @Test
    public void test_onMaxDefrostChanged(){
        for (int i: status) {
            mClimateFrontPresenter.onMaxDefrostChanged(i);
        }
    }

    @Test
    public void test_onFrontDefrostChanged() throws Exception {
        for (int i: status) {
            mClimateFrontPresenter.onFrontDefrostChanged(i);
        }
    }

    @Test
    public void test_onRecirculationChanged() throws ImageNotFoundError {
        for (int i: status) {
            mClimateFrontPresenter.onRecirculationChanged(i);
        }
    }

    @Test
    public void test_onLeftTemperatureChanged(){
        mClimateFrontPresenter.onLeftTemperatureChanged(0);
    }

    @Test
    public void test_onLeftTemperatureChanged2(){
        mClimateFrontPresenter.onLeftTemperatureChanged(ResourceConstants.TEMP_LOW, 0);
    }

    @Test
    public void test_onRightTemperatureChanged(){
        mClimateFrontPresenter.onRightTemperatureChanged(0);
    }

    @Test
    public void test_onRightTemperatureChanged2(){
        mClimateFrontPresenter.onRightTemperatureChanged(ResourceConstants.TEMP_LOW,0);
    }

    @Test
    public void test_hideLeftTemperatureView(){
       mClimateFrontPresenter.hideLeftTemperatureView();
    }

    @Test
    public void test_hideRightTemperatureView(){
        mClimateFrontPresenter.hideRightTemperatureView();
    }

    @Test
    public void test_onFanSpeedChanged(){
        int[] blowerStatus = {-99, 255, 127, 21, 0, 1, 2, 3, 4, 5, 6, 7};
        for (int i: blowerStatus) {
            mClimateFrontPresenter.onFanSpeedChanged(i);
        }
    }

    @Test
    public void test_onFanSpeedChanged_auto(){
        int[] blowerStatus = {-99, 255, 127, 21, 0, 1, 2, 3, 4, 5, 6, 7};
        for (int i: blowerStatus) {
            when(mClimateFrontPresenter.getPowerStatus()).thenReturn(1);
            mClimateFrontPresenter.onFanSpeedChanged(i);
        }
    }

    @Test
    public void test_onAirFlowWindShieldChanged(){
        mClimateFrontPresenter.onAirFlowWindShieldChanged(0);
    }



    @Test
    public void test_onAirflowWindshieldChanged() throws Exception {
        when(mScreenConfig.isTriModeAvailable()).thenReturn(true);
        when(mScreenConfig.isAirflowModeAvailable()).thenReturn(false);
        when(mIUtil.getFrontTriModeResource(0)).thenReturn("");
        when(mIUtil.isPnetArchitecture()).thenReturn(false);
        mClimateFrontPresenter.onAirFlowWindShieldChanged(4);
    }

    @Test
    public void test_onAirflowWindshieldChanged_isPnet() throws Exception {
        when(mScreenConfig.isTriModeAvailable()).thenReturn(true);
        when(mScreenConfig.isAirflowModeAvailable()).thenReturn(false);
        when(mIUtil.getFrontTriModeResource(0)).thenReturn("");
        when(mIUtil.isPnetArchitecture()).thenReturn(true);
        mClimateFrontPresenter.onAirFlowWindShieldChanged(4);
    }

    @Test
    public void test_onAirflowWindshieldChanged_isAirflowModeAvailable() {
        when(mScreenConfig.isTriModeAvailable()).thenReturn(false);
        when(mScreenConfig.isAirflowModeAvailable()).thenReturn(true);
        when(mIUtil.isPnetArchitecture()).thenReturn(false);
        mClimateFrontPresenter.onAirFlowWindShieldChanged(0);
    }

    @Test
    public void test_onAirflowWindshieldChanged_isAirflowModeAvailablePnet() {
        when(mScreenConfig.isTriModeAvailable()).thenReturn(false);
        when(mScreenConfig.isAirflowModeAvailable()).thenReturn(true);
        when(mIUtil.isPnetArchitecture()).thenReturn(true);
        mClimateFrontPresenter.onAirFlowWindShieldChanged(4);
    }

    @Test
    public void test_onAirFlowPanelChanged(){
        when(mScreenConfig.isTriModeAvailable()).thenReturn(true);
        when(mScreenConfig.isAlternateTriModeAvailable()).thenReturn(false);
        mClimateFrontPresenter.onAirFlowPanelChanged(0);
    }

    @Test
    public void test_onAirFlowPanelChanged_isAlternateMode(){
        when(mScreenConfig.isTriModeAvailable()).thenReturn(true);
        when(mScreenConfig.isAlternateTriModeAvailable()).thenReturn(true);
        mClimateFrontPresenter.onAirFlowPanelChanged(0);
    }

    @Test
    public void test_onAirFlowFloorChanged(){
        when(mScreenConfig.isTriModeAvailable()).thenReturn(true);
        when(mScreenConfig.isAlternateTriModeAvailable()).thenReturn(false);
        mClimateFrontPresenter.onAirFlowFloorChanged(0);
    }

    @Test
    public void test_onAirFlowFloorChanged_isAlternateMode(){
        when(mScreenConfig.isTriModeAvailable()).thenReturn(true);
        when(mScreenConfig.isAlternateTriModeAvailable()).thenReturn(true);
        mClimateFrontPresenter.onAirFlowFloorChanged(0);
    }

    @Test
    public void test_onAirFlowPanelFloorChanged(){
        mClimateFrontPresenter.onAirFlowPanelFloorChanged(0);
        }

    @Test
    public void test_onAirFlowWindshieldFloorChanged(){
        mClimateFrontPresenter.onAirFlowWindshieldFloorChanged(0);
    }

    @Test
    public void test_triModeViewController(){
        when(mIUtil.isPnetArchitecture()).thenReturn(true);
        mClimateFrontPresenter.triModeViewController(0);
    }

    @Test
    public void test_airflowModeViewController(){
        when(mIUtil.isPnetArchitecture()).thenReturn(true);
        mClimateFrontPresenter.airflowModeViewController(0);
    }

    @Test
    public void test_onAvailabilityReceived(){
        mClimateFrontPresenter.onAvailabilityReceived(true, true);
    }

    @Test
    public void test_stop(){
        mClimateFrontPresenter.stop();
    }

    /**
     * @brief test case to run updateCurrentStatus method.
     */
    @Test
    public void test_updateCurrentStatus(){
        mClimateFrontPresenter.updateCurrentStatus();
    }

    /**
     * @brief test case to run onStatusTemperatureSelect method.
     */
    @Test
    public void test_onStatusTemperatureSelect(){
        mClimateFrontPresenter.onStatusTemperatureSelect(0, 0);
    }
    /**
     * @brief test case to run onStatusTemperatureSelect method.
     */
    @Test
    public void test_onStatusTemperatureSelect_viewId(){
        mClimateFrontPresenter.onStatusTemperatureSelect(R.id.li_automatic_left, 0);
    }

    /**
     * @brief test case to run onHvacControlAutoStatusChanged method.
     */
    @Test
    public void test_onHvacControlAutoStatusChanged1() throws Exception {
        int[] fetureStatus = {-99, -1, 0, 1, 2, 3, 4, 7};
        for (int i: fetureStatus) {
            when(mClimateFrontModel.getFrontBlowerSpeed()).thenReturn(i);
            mClimateFrontPresenter.onHvacControlAutoStatusChanged(i);
        }
    }

    /**
     * @brief test case to run resetPowerStatus method.
     */
    @Test
    public void test_resetPowerStatus() throws Exception{
        setPrivateField("mPowerResetRequired", true);
        mClimateFrontPresenter.resetPowerStatus();
    }

    /**
     * @brief test case to run enableListenerTrue method.
     */
    @Test
    public void test_enableListenerTrue(){
        mClimateFrontPresenter.enableListener(true);
    }

    /**
     * @brief test case to run enableListenerFalse method.
     */
    @Test
    public void test_enableListenerFalse(){
        mClimateFrontPresenter.enableListener(false);
    }

   /**
     * @brief test case to run disableAirflow method.
     */
    @Test
    public void test_disableAirflow(){
        mClimateFrontPresenter.disableAirflow();
    }

   /**
     * @brief test case to run getPowerStatus method.
     */
    @Test
    public void test_getPowerStatus(){
        int[] lastPowerStatus = {-1, 0, 1, 2, 3, 4, 7};
        for (int j: lastPowerStatus) {
            when(mClimateFrontModel.getLastSavedPowerStatus()).thenReturn(j);
            mClimateFrontPresenter.getPowerStatus();

        }
    }

}

