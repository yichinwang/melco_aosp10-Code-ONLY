package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceListener;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.ClimateRearMessageHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.ClimateRearModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.IClimateRearModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.IClimateAlternativeRearBlowerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateAlternativeRearBlowerPresenter.class, HvacServiceInterfaceManager.class,
        HvacServiceListener.class, HvacServiceInitialState.class, IClimateRearModel.class, Util.class, Message.class, Bundle.class})
public class ClimateAlternativeRearBlowerPresenterTest {

    /**
     * Instance of the HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of the IClimateAlternativeRearBlowerFragment
     */
    @Mock
    private IClimateAlternativeRearBlowerFragment mIClimateAlternativeRearBlowerFragment;

    /**
     * Instance of ClimateAlternativeRearBlowerPresenter.
     */
    @Mock
    ClimateAlternativeRearBlowerPresenter mClimateAlternativeRearBlowerPresenter;

    /**
     * Instance of  IClimateRearModel.
     */
    @Mock
    ClimateRearModel mClimateRearModel;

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
     * Instance of  LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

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
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of IUtil.
     */
    @Mock
    IUtil mUtil;

    /**
     * Instance of the handler
     */
    @Mock
    Handler mHandler;


    /**
     * Instance of Object.
     */
    Object mClimateRearModelNotifierObject;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceInterfaceManager.class));
        suppress(constructor(HvacServiceListener.class));
        suppress(constructor(ClimateRearMessageHandler.class));

        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(mUtil);

        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);
        PowerMockito.whenNew(ClimateRearModel.class).withNoArguments()
                .thenReturn(mClimateRearModel);
        mClimateAlternativeRearBlowerPresenter = new ClimateAlternativeRearBlowerPresenter(mIClimateAlternativeRearBlowerFragment,
                mContext, mITouchUpdater);

        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);

        mClimateRearModelNotifierObject = setField();

        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        Whitebox.getFields(HvacServiceInterfaceManager.class, "mHvacServiceInitialState", "mHvacServiceListener", "mLogUtility");
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) {
        Whitebox.setInternalState(mClimateAlternativeRearBlowerPresenter, fieldName, value);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField() throws Exception {
        return Whitebox.getField(ClimateAlternativeRearBlowerPresenter.class,
                "mClimateRearModelNotifier").get(mClimateAlternativeRearBlowerPresenter);
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        ClimateAlternativeRearBlowerPresenter result = new ClimateAlternativeRearBlowerPresenter(mIClimateAlternativeRearBlowerFragment, mContext,  mITouchUpdater);
        Assert.assertNotNull(result);
    }

    /**
     * @breif Method to register the observer.
     */
    @Test
    public void test_start() {
        mClimateAlternativeRearBlowerPresenter.start();
    }

    /**
     * @breif Method to unRegister the observer.
     */
    @Test
    public void test_stop() {
        mClimateAlternativeRearBlowerPresenter.stop();
    }

    /**
     * @breif Method to test get the initial data details.
     */
    @Test
    public void test_updateInitialState() {
        mClimateAlternativeRearBlowerPresenter.updateInitialState();
    }

    /**
     * @breif Method to test setSyncState.
     */
    @Test
    public void test_setSyncState() {
        mClimateAlternativeRearBlowerPresenter.setSyncState(0);
    }

    /**
     * @breif Method to test setLockState.
     */
    @Test
    public void test_setLockState() {
        mClimateAlternativeRearBlowerPresenter.setLockState(0);
    }

    /**
     * @breif Method to test setOffState.
     */
    @Test
    public void test_setOffState() {
        mClimateAlternativeRearBlowerPresenter.setOffState(0);
    }

    /**
     * @breif Method to test setAutoState.
     */
    @Test
    public void test_setAutoState() {
        mClimateAlternativeRearBlowerPresenter.setAutoState(0);
    }

    /**
     * @breif Method to test onBlowerSpeedSelected.
     */
    @Test
    public void test_onBlowerSpeedSelected() {
        mClimateAlternativeRearBlowerPresenter.onBlowerSpeedSelected(0,0);
    }

    /**
     * @breif Method to test setPanelFloorState.
     */
    @Test
    public void test_setPanelFloorState() {
        mClimateAlternativeRearBlowerPresenter.setPanelFloorState(0);
    }

    /**
     * @breif Method to test setPanelState.
     */
    @Test
    public void test_setPanelState() {
        mClimateAlternativeRearBlowerPresenter.setPanelState(0);
    }

    /**
     * @breif Method to test setFloorState.
     */
    @Test
    public void test_setFloorState() {
        mClimateAlternativeRearBlowerPresenter.setFloorState(0);
    }

    /**
     * @breif Method to test onStatusTemperatureSelect.
     */
    @Test
    public void test_onStatusTemperatureSelect() {
        mClimateAlternativeRearBlowerPresenter.onStatusTemperatureSelect(0, 0);
    }

    /**
     * @breif Method to test onTouchEvent.
     */
    @Test
    public void test_onTouchEvent() throws Exception {
        setPrivateField("mHandler", mHandler);
        mClimateAlternativeRearBlowerPresenter.onTouchEvent(0, true);
    }

    /**
     * @breif Method to test onTouchEvent.
     */
    @Test
    public void test_onTouchEvent_handlerNull() throws Exception {
        setPrivateField("mHandler", null);
        mClimateAlternativeRearBlowerPresenter.onTouchEvent(0, true);
    }

    /**
     * @brief Method to test updateBlowerSpeed() method.
     */
    @Test
    public void test_updateBlowerSpeed() throws Exception {
        Whitebox.invokeMethod(mClimateAlternativeRearBlowerPresenter, "updateBlowerSpeed" );
    }

    /**
     * @brief Method to test initAnimation() method.
     */
    @Test
    public void test_initAnimation() throws Exception {
        Whitebox.invokeMethod(mClimateAlternativeRearBlowerPresenter, "initAnimation" );

    }

    /**
     * @brief Method to check onFeatureUpdatedCompleted method.
     */
    @Test
    public void test_onFeatureUpdatedCompleted() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onFeatureUpdatedCompleted", 0);
    }

    /**
     * @brief Method to check onRearHVACControlAutoStatusChanged method.
     */
    @Test
    public void test_onRearHVACControlAutoStatusChanged() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onRearHvacControlAutoStatusChanged", 0);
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
    public void test_updateRightTemperatureStatus() throws Exception{
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onUpdateRightTemperatureStatus", ResourceConstants.TEMP_HI, 0);
    }

    /**
     * @brief Method to check onUpdateRightTemperatureStatus method.
     */
    @Test
    public void test_updateRightTemperatureStatus_withIntegerParameter() throws Exception{
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onUpdateRightTemperatureStatus", 0);
    }

    /**
     * @brief Method to check onSyncStateUpdate method.
     */
    @Test
    public void test_onSyncStateUpdate() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onSyncStateUpdate", 0 );
    }

    /**
     * @brief Method to check onLockStateUpdate method.
     */
    @Test
    public void test_onLockStateUpdate() throws Exception {
        setPrivateField("mContext", mContext);
        int[] lockStatus = {-99, 0, 1, 2, 3};
        for (int j: lockStatus) {
            Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onLockStateUpdate", j );
        }
    }

    /**
     * @brief Method to check onAirflowStatus method.
     */
    @Test
    public void test_onAirflowStatus() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAirflowStatus", 0 );
    }

    /**
     * @brief Method to check onRearBlowerStatus method.
     */
    @Test
    public void test_onRearBlowerStatus() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onRearBlowerStatus", 0 );
    }

    /**
     * @brief Method to check onRearBlowerDecrementReceived method.
     */
    @Test
    public void test_onRearBlowerDecrementReceived() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onRearBlowerDecrementReceived", 0 );
    }

    /**
     * @brief Method to check onRearBlowerIncrementReceived method.
     */
    @Test
    public void test_onRearBlowerIncrementReceived() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onRearBlowerIncrementReceived", 0 );
    }

    /**
     * @brief Method to check onAvailabilityReceived method.
     */
    @Test
    public void test_onAvailabilityReceived() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject, "onAvailabilityReceived",true, true, true);
    }

    /**
     * @brief Method to check hideRightTemperatureView method.
     */
    @Test
    public void test_hideRightTemperatureView() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject,"hideRightTemperatureView");
    }

    /**
     * @brief Method to check hideLeftTemperatureView method.
     */
    @Test
    public void test_hideLeftTemperatureView() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject,"hideLeftTemperatureView");
    }

    /**
     * @brief Method to check onAutoStateUpdate method.
     */
    @Test
    public void test_onAutoStateUpdate() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject,"onAutoStateUpdate", 0);
    }

    /**
     * @brief Method to check onUpdateBlowerSpeed method.
     */
    @Test
    public void test_onUpdateBlowerSpeed() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject,"onUpdateBlowerSpeed", 0);
    }

    /**
     * @brief Method to check onUpdateRearModeViewStatus method.
     */
    @Test
    public void test_onUpdateRearModeViewStatus() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject,"onUpdateRearModeViewStatus", 0);
    }

    /**
     * @brief Method to check onAirFlowFloorChanged method.
     */
    @Test
    public void test_onAirFlowFloorChanged() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject,"onAirFlowFloorChanged", 0);
    }

    /**
     * @brief Method to check onAirFlowPanelChanged method.
     */
    @Test
    public void test_onAirFlowPanelChanged() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject,"onAirFlowPanelChanged", 0);
    }

    /**
     * @brief Method to check onAirFlowBilevelChanged method.
     */
    @Test
    public void test_onAirFlowBilevelChanged() throws Exception {
        Whitebox.invokeMethod(mClimateRearModelNotifierObject,"onAirFlowBilevelChanged", 0);
    }
}
