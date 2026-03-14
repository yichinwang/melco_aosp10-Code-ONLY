package com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat;

import android.content.Context;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateDriverSeatHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ComfortServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.IClimateDriverSeatModelInterface;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimateDriverView;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateDriverPresenter.class, ClimateSeatServiceInterfaceManager.class,
        ClimateDriverSeatHandler.class, ComfortServiceInitialState.class})
public class ClimateDriverPresenterTest {

    /**
     * Instance for the ClimateSeatServiceInterfaceManager.
     */
    ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * Instance for the ClimateDriverPresenter.
     */
    @Mock
    ClimateDriverPresenter mClimateDriverPresenter;

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the IClimateDriverView.
     */
    @Mock
    IClimateDriverView mIClimateDriverView;

    /**
     * Instance for the IClimateDriverSeatModelInterface.
     */
    @Mock
    IClimateDriverSeatModelInterface mClimateSeatModelInterface;

    /**
     * Instance for the ComfortServiceInitialState.
     */
    @Mock
    ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Instance of Resources.
     */
    @Mock
    Resources resources;

    /**
     * Instance of the LogUtil.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of the IClimateDriverSeatModelNotify.
     */
    Object mIClimateDriverSeatModelNotifyObject;

    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimateDriverSeatHandler.class));
        suppress(constructor(ComfortServiceInitialState.class));
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        mClimateSeatServiceInterfaceManager = ClimateSeatServiceInterfaceManager.getInstance();
        resources = Mockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        mClimateDriverPresenter = new ClimateDriverPresenter(mContext, mIClimateDriverView);
        mIClimateDriverSeatModelNotifyObject = setField();
    }

    /**
     * @brief Private Method used to initialize the data members in AutoModelHandler class.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mClimateSeatServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mClimateSeatServiceInterfaceManager, value);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField() throws Exception {
        Field privateField = mClimateDriverPresenter.getClass().getDeclaredField("mClimateDriverSeatModelNotify");
        privateField.setAccessible(true);
        return privateField.get(mClimateDriverPresenter);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param className : name of the data member
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(Object className, String name, Class<?>... parameterTypes) throws Exception {
        Method method = className.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        ClimateDriverPresenter result = new ClimateDriverPresenter(mContext, mIClimateDriverView);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_startObserving() {
        mClimateDriverPresenter.startObserving();

    }
    /**
     * @brief Method to test stopObserving() method.
     */
    @Test
    public void test_stopObserving() {
        mClimateDriverPresenter.stopObserving();

    }

    /**
     * @brief Method to test getCurrentStatus() method.
     */
    @Test
    public void test_getCurrentStatus() throws Exception {
        setPrivateField("mComfortServiceInitialState", mComfortServiceInitialState);
        setPrivateField("mLogUtility", mLogUtility);
        mClimateDriverPresenter.getCurrentStatus();
    }

    /**
     * @brief Method to test onUpdateHeatedSeat() method.
     */
    @Test
    public void test_onUpdateHeatedSeat() {
        mClimateDriverPresenter.onUpdateHeatedSeat(10,10);
    }

    /**
     * @brief Method to test onUpdateVentedSeat() method.
     */
    @Test
    public void test_onUpdateVentedSeat() {
        mClimateDriverPresenter.onUpdateVentedSeat(10,10);
    }

    /**
     * @brief Method to test onUpdateHeatedStaringWheal() method.
     */
    @Test
    public void test_onUpdateHeatedStaringWheal() {
        mClimateDriverPresenter.onUpdateHeatedStaringWheal(10,10);
    }

    /**
     * @brief Method to test updateDriverZone() method.
     */
    @Test
    public void test_updateDriverZone_left() {
        mClimateDriverPresenter.updateDriverZone();
    }

    /**
     * @brief Method to test updateDriverZone() method.
     */
    @Test
    public void test_updateDriverZone_right() {
        when(mClimateSeatModelInterface.getDriverSeatZone()).thenReturn(ComfortSeatInterfaceConstants.SeatZone.RIGHT);
        mClimateDriverPresenter.updateDriverZone();
    }

    /**
     * @brief Method to test updateHeatedSeatNotAvailable() method.
     */
    @Test
    public void test_updateHeatedSeat_NotAvailable() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"updateHeatedSeat", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject,  Constants.FEATURE_NOT_AVAILABLE);
    }

    /**
     * @brief Method to test updateHeatedSeatAvailable() method.
     */
    @Test
    public void test_updateHeatedSeat_Available() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"updateHeatedSeat", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, 3);
    }

    /**
     * @brief Method to test updateVentedSeatNotAvailable() method.
     */
    @Test
    public void test_updateVentedSeat_NotAvailable() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"updateVentedSeat", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, Constants.FEATURE_NOT_AVAILABLE);
    }

    /**
     * @brief Method to test updateHeatedSeatAvailable() method.
     */
    @Test
    public void test_updateVentedSeat_Available() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"updateVentedSeat", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject,3);
    }

    /**
     * @brief Method to test updateVentedSeatNotAvailable() method.
     */
    @Test
    public void test_updateHeatedStaringWheal_NotAvailable() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"updateHeatedStaringWheal", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, Constants.FEATURE_NOT_AVAILABLE);
    }

    /**
     * @brief Method to test updateHeatedSeatAvailable() method.
     */
    @Test
    public void test_updateHeatedStaringWheal_Available() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"updateHeatedStaringWheal", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, 3);
    }

    /**
     * @brief Method to test heatedSeatWorkingStatusAvailable() method.
     */
    @Test
    public void test_heatedSeatWorkingStatus_NotAvailable()  throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"heatedSeatWorkingStatus", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, Constants.FEATURE_NOT_AVAILABLE);
    }

    /**
     * @brief Method to test heatedSeatWorkingStatusAvailable() method.
     */
    @Test
    public void test_heatedSeatWorkingStatus_Available() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"heatedSeatWorkingStatus", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, Constants.CLIMATE_SEAT_FEATURE_WORKING);
    }

    /**
     * @brief Method to test ventedSeatWorkingStatusAvailable() method.
     */
    @Test
    public void test_ventedSeatWorkingStatus_NotAvailable() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"ventedSeatWorkingStatus", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, Constants.FEATURE_NOT_AVAILABLE);
    }

    /**
     * @brief Method to test ventedSeatWorkingStatusAvailable() method.
     */
    @Test
    public void test_ventedSeatWorkingStatus_Available() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"ventedSeatWorkingStatus", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, Constants.CLIMATE_SEAT_FEATURE_WORKING);
    }

    /**
     * @brief Method to test heatedSteeringWheelWorkingStatusAvailable() method.
     */
    @Test
    public void test_heatedSteeringWheelWorkingStatus_NotAvailable() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"heatedSteeringWheelWorkingStatus", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, Constants.FEATURE_NOT_AVAILABLE);
    }

    /**
     * @brief Method to test heatedSteeringWheelWorkingStatusAvailable() method.
     */
    @Test
    public void test_heatedSteeringWheelWorkingStatus_Available() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"heatedSteeringWheelWorkingStatus", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, Constants.CLIMATE_SEAT_FEATURE_WORKING);
    }

    /**
     * @brief Method to test heatedSeatFailStatusAbsent() method.
     */
    @Test
    public void heatedSeatFailStatus_Absent() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"heatedSeatFailStatus", int.class);
        int[] failStatus ={0, 1, 2};
        for (int j: failStatus) {
            method.invoke(mIClimateDriverSeatModelNotifyObject, j);
        }
    }

    /**
     * @brief Method to test ventedSeatFailStatusAbsent() method.
     */
    @Test
    public void ventedSeatFailStatus() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"ventedSeatFailStatus", int.class);
        int[] failStatus ={0, 1, 2};
        for (int j: failStatus) {
            method.invoke(mIClimateDriverSeatModelNotifyObject, j);
        }
    }

    /**
     * @brief Method to test heatedSteeringWheelFailStatusAbsent() method.
     */
    @Test
    public void test_heatedSteeringWheelFailStatus() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"heatedSteeringWheelFailStatus", int.class);
        int[] failStatus ={0, 1, 2};
        for (int j: failStatus) {
            method.invoke(mIClimateDriverSeatModelNotifyObject, j);
        }
    }

    /**
     * @brief Method to test updateHeatedSeat() method.
     */
    @Test
    public void test_updateHeatedSeat() throws Exception {
        Method method = setPrivateMethod(mIClimateDriverSeatModelNotifyObject,"updateHeatedSeat", int.class);
        method.invoke(mIClimateDriverSeatModelNotifyObject, Constants.ComfortSeatFailStatus.PRESENT);
    }

}