package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceListener;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.ClimateRearMessageHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.ClimateRearModel;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.IClimateRearFragment;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateRearPresenter.class, HvacServiceListener.class,
        HvacServiceInterfaceManager.class, ClimateRearMessageHandler.class,
        ClimateRearModel.class, Util.class, ScreenConfig.class, Bundle.class, Message.class, OutOfRangeException.class})
public class ClimateRearPresenterTest {

    /**
     * Instance of  Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of  IClimateRearModel.
     */
    @Mock
    ClimateRearModel mClimateRearModel;

    /**
     * Instance of  LogUtility.
     */
    @Mock
    LogUtility mLogUtility;


    /**
     * Instance of  ClimateRearPresenter.
     */
    ClimateRearPresenter mClimateRearPresenter;

    /**
     * Instance of the HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of  IClimateRearFragment.
     */
    @Mock
    IClimateRearFragment mIClimateRearFragment;

    /**
     * Instance of the HvacServiceListener.
     */
    @Mock
    HvacServiceListener mHvacServiceListener;

    /**
     * Instance of the HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of  ITouchUpdater.
     */
    @Mock
    ITouchUpdater mITouchUpdater;

    /**
     * Instance of HvacPageTouchHandler.
     */
    @Mock
    HvacPageTouchHandler mHvacPageTouchHandler;

    /**
     * Instance of IClimateRearFragment.
     */
    @Mock
    IClimateRearFragment mViewNotifier;

    /**
     * Instance of  ScreenConfig.
     */
    @Mock
    ScreenConfig mScrConfig;

    /**
     * Instance of  Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Message.
     */
    @Mock
    Message mMessage;

    /**
     * Instance of IUtil.
     */
    @Mock
    IUtil mUtil;

    /**
     * Instance of Resources.
     */
    @Mock
    Resources mResources;

    /**
     * Instance of TemperatureValue.
     */
    TemperatureValue mTemperatureValue;

    /**
     * Instance of IClimateRearModelNotifi.
     */
    Object mClimateRearModelNotifierObject;

    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceListener.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        suppress(constructor(ClimateRearMessageHandler.class));
        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);

        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(mUtil);
        PowerMockito.mockStatic(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(mScrConfig);

        mClimateRearPresenter = new ClimateRearPresenter(mIClimateRearFragment, mContext, mITouchUpdater);
        mClimateRearModelNotifierObject = setField();

        mResources = Mockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);

        setPrivateField(mClimateRearPresenter, "mUtil", mUtil);
        setPrivateField(mClimateRearPresenter, "mContext", mContext);
        setPrivateField(mClimateRearPresenter, "mViewNotifier", mViewNotifier);
        setPrivateField(mClimateRearPresenter, "mLogUtility", mLogUtility);
        setPrivateField(mClimateRearPresenter, "mClimateRearModel", mClimateRearModel);

        TemperatureValue temperatureValue = Mockito.mock(TemperatureValue.class);
        PowerMockito.whenNew(TemperatureValue.class).withNoArguments().thenReturn(temperatureValue);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);

        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceInitialState", mHvacServiceInitialState);
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceListener", mHvacServiceListener);
        setPrivateField(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);
    }

    /**
     * @param className : name of the data member
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */
    private void setPrivateField(Object className, String fieldName, Object value) {
        Whitebox.setInternalState(className, fieldName, value);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField() throws Exception {
        Field privateField = Whitebox.getField(ClimateRearPresenter.class, "mClimateRearModelNotifier");
        return privateField.get(mClimateRearPresenter);
    }

    /**
     * @brief Method to check start method.
     */
    @Test
    public void test_start() {
        mClimateRearPresenter.start();
    }

    /**
     * @brief Method to check updateInitialState method.
     */
    @Test
    public void test_updateInitialState() {
        mClimateRearPresenter.updateInitialState();
    }

    /**
     * @brief Method to check onTouchEvent method.
     */
    @Test
    public void test_onTouchEvent_handlerNull() {
        setPrivateField(mClimateRearPresenter, "mHandler", null);
        mClimateRearPresenter.onTouchEvent(0, true);
    }

    /**
     * @brief Method to check onTouchEvent method.
     */
    @Test
    public void test_onTouchEvent() {
        Handler mHandler = mock(Handler.class);
        setPrivateField(mClimateRearPresenter, "mHandler", mHandler);
        mClimateRearPresenter.onTouchEvent(0, true);
    }

    /**
     * @brief Method to check stop method.
     */
    @Test
    public void test_stop() {
        mClimateRearPresenter.stop();
    }

    /**
     * @brief Method to check setPanelState method.
     */
    @Test
    public void test_setPanelState() {
        mClimateRearPresenter.setPanelState(0);
    }

    /**
     * @brief Method to check setFloorState method.
     */
    @Test
    public void test_setFloorState() {
        mClimateRearPresenter.setFloorState(0);
    }

    /**
     * @brief Method to check initAnimation method.
     */
    @Test
    public void test_initAnimation() throws Exception {
        Whitebox.invokeMethod(mClimateRearPresenter, "initAnimation");
    }

    /**
     * @brief Method to check updateBlowerSpeed method.
     */
    @Test
    public void test_updateBlowerSpeed() throws Exception {
        int[] rearBlowerSpeeds = {-99, 21, 1};
        for (int j : rearBlowerSpeeds) {
            when(mClimateRearModel.getRearBlowerSpeed()).thenReturn(j);
            Whitebox.invokeMethod(mClimateRearPresenter, "updateBlowerSpeed");
        }
    }

    /*
     * @brief Method to check onStatusTemperatureSelect method with view id rear_li_automatic_left.
     */
    @Test
    public void test_onStatusTemperatureSelect_viewIdRearLiAutomaticLeft() throws Exception {
        when(mUtil.getRelatedTemp(HvacServiceInterfaceConstants
                .FeatureKind.REAR_LEFT_TEMP_CTRL, 1)).thenReturn(ResourceConstants.CF_TEXT_TEMP_MIN);
        mClimateRearPresenter.onStatusTemperatureSelect(R.id.rear_li_automatic_left,
                1);
    }

    /**
     * @brief Method to check onStatusTemperatureSelect method with view id rear_li_automatic_left.
     */
    @Test
    public void test_onStatusTemperatureSelect_viewIdRearLiAutomaticLeft_pnet() throws Exception {
        when(mUtil.getRelatedTemp(HvacServiceInterfaceConstants
                .FeatureKind.REAR_ZONE_TEMPERATURE, 1)).thenReturn(ResourceConstants.CF_TEXT_TEMP_MIN);
        when(mUtil.isPnetArchitecture()).thenReturn(true);
        mClimateRearPresenter.onStatusTemperatureSelect(R.id.rear_li_automatic_left,
                1);
    }

    /**
     * @brief Method to check onStatusTemperatureSelect method.
     */
    @Test
    public void test_onStatusTemperatureSelect() throws Exception {
        when(mUtil.getRelatedTemp(HvacServiceInterfaceConstants
                .FeatureKind.REAR_RIGHT_TEMP_CTRL, 1)).thenReturn(ResourceConstants.CF_TEXT_TEMP_MIN);
        mClimateRearPresenter.onStatusTemperatureSelect(1, 1);
    }

    /**
     * @brief Method to check setPanelFloorState method.
     */
    @Test
    public void test_setPanelFloorState() {
        mClimateRearPresenter.setPanelFloorState(1);
    }

    /**
     * @brief Method to check onRightTemperatureSelect method.
     */
    @Test
    public void test_onRightTemperatureSelect() {
        mClimateRearPresenter.onRightTemperatureSelect(1);
    }

    /**
     * @brief Method to check onLeftTemperatureSelect method.
     */
    @Test
    public void test_onLeftTemperatureSelect() {
        mClimateRearPresenter.onLeftTemperatureSelect(1);
    }

    /**
     * @brief Method to check onBlowerSpeedSelected method.
     */
    @Test
    public void test_onBlowerSpeedSelected() {
        mClimateRearPresenter.onBlowerSpeedSelected(1, 2);
    }

    /**
     * @brief Method to check setOnRightTempIncrease method.
     */
    @Test
    public void test_setOnRightTempIncrease() {
        mClimateRearPresenter.setOnRightTempIncrease(1);
    }

    /**
     * @brief Method to check setOnRightTempDecrease method.
     */
    @Test
    public void test_setOnRightTempDecrease() throws Exception {
        when(mUtil.getSelectTemp(1)).thenReturn(mTemperatureValue);
        mClimateRearPresenter.setOnRightTempDecrease(1);
    }

    /**
     * @brief Method to check setOnLeftTempIncrease method.
     */
    @Test
    public void test_setOnLeftTempIncrease() {
        mClimateRearPresenter.setOnLeftTempIncrease(1);
    }

    /**
     * @brief Method to check setOnLeftTempDecrease method.
     */
    @Test
    public void test_setOnLeftTempDecrease() {
        mClimateRearPresenter.setOnLeftTempDecrease(1);
    }

    /**
     * @brief Method to check setAutoState method.
     */
    @Test
    public void test_setAutoState() {
        mClimateRearPresenter.setAutoState(1);
    }

    /**
     * @brief Method to check setOffState method.
     */
    @Test
    public void test_setOffState() {
        mClimateRearPresenter.setOffState(1);
    }

    /**
     * @brief Method to check setLockState method.
     */
    @Test
    public void test_setLockState() {
        mClimateRearPresenter.setLockState(1);
    }

    /**
     * @brief Method to check setSyncState method.
     */
    @Test
    public void test_setSyncState() {
        mClimateRearPresenter.setSyncState(1);
    }

    /**
     * @brief Method to check onFeatureUpdatedCompleted method.
     */
    @Test
    public void test_onFeatureUpdatedCompleted() throws Exception {
        int[] properties = {-99, -1, 0, 1, 2, 3, 4, 7};
        for (int j : properties) {
            when(mClimateRearModel.getRearHvacPowerStatus()).thenReturn(j);
            Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onFeatureUpdatedCompleted", j);
        }
    }

    /**
     * @brief Method to check onRearHVACControlAutoStatusChanged method.
     */
    @Test
    public void test_onRearHVACControlAutoStatusChanged() throws Exception {
        int[] properties = {-99, -1, 0, 1, 2, 3, 4, 7};
        for (int j : properties) {
            Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onRearHvacControlAutoStatusChanged", j);

        }
    }

    /**
     * @brief Method to check onUpdateLeftTemperatureStatus method.
     */
    @Test
    public void test_updateLeftTemperatureStatus() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onUpdateLeftTemperatureStatus", ResourceConstants.TEMP_HI, 0);
    }

    /**
     * @brief Method to check onUpdateLeftTemperatureStatus method.
     */
    @Test
    public void test_updateLeftTemperatureStatus_withIntegerParameter() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onUpdateLeftTemperatureStatus", 0);
    }

    /**
     * @brief Method to check onUpdateRightTemperatureStatus method.
     */
    @Test
    public void test_updateRightTemperatureStatus() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onUpdateRightTemperatureStatus", ResourceConstants.TEMP_HI, 0);
    }

    /**
     * @brief Method to check onUpdateRightTemperatureStatus method.
     */
    @Test
    public void test_updateRightTemperatureStatus_withIntegerParameter() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onUpdateRightTemperatureStatus", 0);
    }

    /**
     * @brief Method to check onSyncStateUpdate method.
     */
    @Test
    public void test_onSyncStateUpdate() throws Exception {
        int[] syncStatus = {-99, 0, 1, 2, 3};
        for (int j : syncStatus) {
            Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onSyncStateUpdate", j);
        }
    }

    /**
     * @brief Method to check onLockStateUpdate method.
     */
    @Test
    public void test_onLockStateUpdate() throws Exception {
        setPrivateField(mClimateRearPresenter, "mContext", mContext);
        int[] lockStatus = {-99, 0, 1, 2, 3};
        for (int j : lockStatus) {
            Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onLockStateUpdate", j);
        }
    }

    /**
     * @brief Method to check onAirflowStatus method.
     */
    @Test
    public void test_onAirflowStatus() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAirflowStatus", 0);
    }

    /**
     * @brief Method to check onRearBlowerStatus method.
     */
    @Test
    public void test_onRearBlowerStatus() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onRearBlowerStatus", 0);
    }

    /**
     * @brief Method to check onRearBlowerDecrementReceived method.
     */
    @Test
    public void test_onRearBlowerDecrementReceived() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onRearBlowerDecrementReceived", 0);
    }

    /**
     * @brief Method to check onRearBlowerIncrementReceived method.
     */
    @Test
    public void test_onRearBlowerIncrementReceived() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onRearBlowerIncrementReceived", 0);
    }

    /**
     * @brief Method to check onAvailabilityReceived method.
     */
    @Test
    public void test_onAvailabilityReceived() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAvailabilityReceived", true, true, true);
    }

    /**
     * @brief Method to check hideRightTemperatureView method.
     */
    @Test
    public void test_hideRightTemperatureView() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "hideRightTemperatureView");
    }

    /**
     * @brief Method to check hideLeftTemperatureView method.
     */
    @Test
    public void test_hideLeftTemperatureView() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "hideLeftTemperatureView");
    }

    /**
     * @brief Method to check onAutoStateUpdate method.
     */
    @Test
    public void test_onAutoStateUpdate() throws Exception {
        int[] autoStatus = {-99, 0, 1, 2, 3};
        for (int j : autoStatus) {
            Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAutoStateUpdate", j);
        }
    }

    /**
     * @brief Method to check onUpdateBlowerSpeed method.
     */
    @Test
    public void test_onUpdateBlowerSpeed() throws Exception {
        int[] blowerStatus = {-99, 0, 1, 2, 3, 21};
        for (int j : blowerStatus) {
            Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onUpdateBlowerSpeed", j);
        }
    }

    /**
     * @brief Method to check onUpdateRearModeViewStatus method.
     */
    @Test
    public void test_onUpdateRearModeViewStatus() throws Exception {
        int[] properties = {-99, -1, 0, 1, 2, 3, 4, 7};
        for (int j : properties) {
            Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onUpdateRearModeViewStatus", j);
        }
    }

    /**
     * @brief Method to check onAirFlowFloorChanged method.
     */
    @Test
    public void test_onAirFlowFloorChanged() throws Exception {
        when(mScrConfig.isEightPointFour()).thenReturn(true);
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAirFlowFloorChanged", 0);
    }

    /**
     * @brief Method to check onAirFlowFloorChanged method.
     */
    @Test
    public void test_onAirFlowFloorChanged_isSevenInc() throws Exception {
        when(mScrConfig.isSevenInch()).thenReturn(true);
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAirFlowFloorChanged", 0);
    }


    /**
     * @brief Method to check onAirFlowPanelChanged method.
     */
    @Test
    public void test_onAirFlowPanelChanged() throws Exception {
        when(mScrConfig.isEightPointFour()).thenReturn(true);
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAirFlowPanelChanged", 0);
    }

    /**
     * @brief Method to check onAirFlowPanelChanged method.
     */
    @Test
    public void test_onAirFlowPanelChanged_sevenInch() throws Exception {
        when(mScrConfig.isSevenInch()).thenReturn(true);
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAirFlowPanelChanged", 0);
    }

    /**
     * @brief Method to check onAirFlowBilevelChanged method.
     */
    @Test
    public void test_onAirFlowBilevelChanged() throws Exception {
        when(mScrConfig.isEightPointFour()).thenReturn(true);
        when(mScrConfig.isTenPointOne()).thenReturn(true);
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAirFlowBilevelChanged", 0);
    }

    /**
     * @brief Method to check onAirFlowBilevelChanged method.
     */
    @Test
    public void test_onAirFlowBilevelChanged_sevenInch() throws Exception {
        when(mUtil.isPnetArchitecture()).thenReturn(true);
        when(mScrConfig.isSevenInch()).thenReturn(true);
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAirFlowBilevelChanged", 0);
    }

}

