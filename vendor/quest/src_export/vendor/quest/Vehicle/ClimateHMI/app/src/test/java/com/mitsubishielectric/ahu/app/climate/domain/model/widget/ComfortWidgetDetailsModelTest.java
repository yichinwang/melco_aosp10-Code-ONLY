package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceListener;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ComfortServiceInitialState;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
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

import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ComfortWidgetDetailsModel.class, ClimateSeatServiceInterfaceManager.class,
        ClimateSeatServiceListener.class, Bundle.class, Message.class})

public class ComfortWidgetDetailsModelTest {

    /**
     * Instance of ComfortWidgetMessageHandler.
     */
    @Mock
    ComfortWidgetMessageHandler comfortWidgetMessageHandler;

    /**
     * Instance of IComfortWidgetDetailsModelNotifier.
     */
    @Mock
    IComfortWidgetDetailsModelNotifier iComfortWidgetDetailsModelNotifier;

    /**
     * Instance of ComfortWidgetDetailsModel.
     */
    ComfortWidgetDetailsModel comfortWidgetDetailsModel;

    /**
     * Instance of ComfortServiceInitialState.
     */
    @Mock
    ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Instance of ClimateSeatServiceListener.
     */
    @Mock
    ClimateSeatServiceListener mClimateSeatServiceListener;

    /**
     * Instance of IComfortSeatServiceInterface.
     */
    @Mock
    IComfortSeatServiceInterface mIComfortSeatServiceInterface;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Message.
     */
    @Mock
    Message mMessage;

    /**
     * Instance of the feature list.
     */
    @Mock
    List<ClimateProperty> mFeatureListData;

    /**
     * Instance of ClimateSeatServiceInterfaceManager.
     */
    ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        setPrivateField("mComfortServiceInitialState",mComfortServiceInitialState);
        setPrivateField("mLogUtility",mLogUtility);
        comfortWidgetDetailsModel  =  new ComfortWidgetDetailsModel();
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        mClimateSeatServiceInterfaceManager = ClimateSeatServiceInterfaceManager.getInstance();
        Field privateField = mClimateSeatServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mClimateSeatServiceInterfaceManager, value);
    }

    /**
     * @brief Method to check the getDriverSeatZone method.
     */
    @Test
    public void test_getDriverSeatZone() {
        int result = comfortWidgetDetailsModel.getDriverSeatZone();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to check the getAllCurrentStatus method.
     */
    @Test
    public void test_getAllCurrentStatus() {
        comfortWidgetDetailsModel.getAllCurrentStatus();
    }

    /**
     * @brief Method to check the setNewDriverHeatedSeatStatus method.
     */
    @Test
    public void test_setNewDriverHeatedSeatStatus() {
        comfortWidgetDetailsModel.setNewDriverHeatedSeatStatus(0, 0);
    }

    /**
     * @brief Method to check the setNewDriverVentedSeatStatus method.
     */
    @Test
    public void test_setNewDriverVentedSeatStatus() {
        comfortWidgetDetailsModel.setNewDriverVentedSeatStatus(0, 0);
    }

    /**
     * @brief Method to check the setNewPassengerVentedSeatStatus method.
     */
    @Test
    public void test_setNewPassengerVentedSeatStatus() {
        comfortWidgetDetailsModel.setNewPassengerVentedSeatStatus(0, 0);
    }

    /**
     * @brief Method to check the setNewPassengerHeatedSeatStatus method.
     */
    @Test
    public void test_setNewPassengerHeatedSeatStatus() {
        comfortWidgetDetailsModel.setNewPassengerHeatedSeatStatus(0, 0);
    }

    /**
     * @brief Method to check the setNewHeatedStaringStatus method.
     */
    @Test
    public void test_setNewHeatedStaringStatus() {
        comfortWidgetDetailsModel.setNewHeatedStaringStatus(0, 0);
    }

    /**
     * @brief Method to check the requestCurrentDriverHeatedSeatStatus method.
     */
    @Test
    public void test_requestCurrentDriverHeatedSeatStatus() {
        comfortWidgetDetailsModel.requestCurrentDriverHeatedSeatStatus();
    }

    /**
     * @brief Method to check the requestCurrentDriverVentedSeatStatus method.
     */
    @Test
    public void test_requestCurrentDriverVentedSeatStatus() {
        comfortWidgetDetailsModel.requestCurrentDriverVentedSeatStatus();
    }

    /**
     * @brief Method to check the requestCurrentPassengerHeatedSeatStatus method.
     */
    @Test
    public void test_requestCurrentPassengerHeatedSeatStatus() {
        comfortWidgetDetailsModel.requestCurrentPassengerHeatedSeatStatus();
    }

    /**
     * @brief Method to check the requestCurrentPassengerVentedSeatStatus method.
     */
    @Test
    public void test_requestCurrentPassengerVentedSeatStatus() {

        comfortWidgetDetailsModel.requestCurrentPassengerVentedSeatStatus();
    }

    /**
     * @brief Method to check the requestCurrentHeatedSteeringSeatStatus method.
     */
    @Test
    public void test_requestCurrentHeatedSteeringSeatStatus() {
        comfortWidgetDetailsModel.requestCurrentHeatedSteeringSeatStatus();
    }

    /**
     * @brief Method to check the startObserving method.
     */
    @Test
    public void test_startObserving() {
        comfortWidgetDetailsModel.startObserving();
        when(mFeatureListData.isEmpty()).thenReturn(false);
    }

    /**
     * @brief Method to check the stopObserving method.
     */
    @Test
    public void test_stopObserving() {
        comfortWidgetDetailsModel.stopObserving();
        when(mFeatureListData.isEmpty()).thenReturn(false);
    }

    /**
     * @brief Method to check the isPropertySupported method.
     */
    @Test
    public void test_isPropertySupported() {
        int property = 0;
        for (int i = 0;i<1000;i++) {
            property = comfortWidgetDetailsModel.isPropertySupported(i);
            Assert.assertNotNull(property);
        }
    }

    /**
     * @brief Method to check the getSupportedProperties method.
     */
    @Test
    public void test_getSupportedProperties() {
        List<ClimateProperty> result = comfortWidgetDetailsModel.getSupportedProperties();
        Assert.assertNotNull(result);

    }

    /**
     * @brief Method to check the notifyPropertyChange method.
     */
    @Test
    public void test_addPresenterListener() {
        suppress(constructor(ComfortWidgetMessageHandler.class));
        comfortWidgetDetailsModel.addPresenterListener(iComfortWidgetDetailsModelNotifier);
    }

    /**
     * @brief Method to check the notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception{
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        comfortWidgetDetailsModel.notifyPropertyChange(0, 0);
    }
}
