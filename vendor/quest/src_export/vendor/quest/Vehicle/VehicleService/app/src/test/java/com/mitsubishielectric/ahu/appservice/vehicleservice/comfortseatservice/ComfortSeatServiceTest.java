/**
 * @file       ComfortSeatServiceTest.java
 * @brief      This file contains the Junit test cases for ComfortSeatService class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import android.app.Service;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.vehicleservice.ComfortShortCutUpdateReceiver;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for ComfortSeatService class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({ComfortSeatServiceManager.class,  IComfortSeatServiceInterface.Stub.class})
public class ComfortSeatServiceTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of Context
     */
    @Mock
    IComfortSeatServiceInterface.Stub mComfortSeatServiceInterface;

    /**
     * Variable to store object of ComfortSeatServiceManager
     */
    @Mock
    ComfortSeatServiceManager mComfortSeatServiceManager;

    /**
     * Variable to store object of ComfortSeatService
     */
    @Mock
    ComfortSeatService comfortSeatService;

    /**
     * Variable to store object of ComfortShortCutUpdateReceiver
     */
    @Mock
    ComfortShortCutUpdateReceiver mComfortShortCutUpdateReceiver;

    /**
     * @throws Exception : Exception
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IComfortSeatServiceInterface.Stub.class));
        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        PowerMockito.when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortSeatServiceManager);
        comfortSeatService = new ComfortSeatService();
    }

    /**
     * @brief Method to set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = comfortSeatService.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(comfortSeatService, value);

    }

    @Test(expected = Exception.class)
    public void testOnCreate() throws Exception {
        comfortSeatService.onCreate();
    }

    @Test
    public void testOnStartCommand() throws Exception {
        int result = comfortSeatService.onStartCommand(null, 0, 0);
        Assert.assertEquals(1, result);
    }

    @Test
    public void testOnBind() throws Exception {
        IBinder result = comfortSeatService.onBind(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test onDestroy.
     */
    @Test
    public void test_onDestroy() throws Exception {
        setPrivateField("mComfortShortCutUpdateReceiver", mComfortShortCutUpdateReceiver);
        comfortSeatService.onDestroy();
    }


    /**
     * @brief Method to test bind service.
     */
    @Test(expected = Exception.class)
    public void testIComfortSeatServiceInterface() throws Exception {
        IComfortSeatServiceListener listener = mock(IComfortSeatServiceListener.class);
        comfortSeatService.onCreate();
        Field field = comfortSeatService.getClass()
                .getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatService);

        Method method = privateField.getClass()
                .getDeclaredMethod("subscribe", IComfortSeatServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField, listener);

        method = privateField.getClass()
                .getDeclaredMethod("unsubscribe", IComfortSeatServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField, listener);

        method = privateField.getClass()
                .getDeclaredMethod("subscribeComfortSeatServiceListener",
                        int.class, IComfortSeatServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField, 0, listener);

        method = privateField.getClass()
                .getDeclaredMethod("unsubscribeComfortSeatServiceListener",
                        int.class, IComfortSeatServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField, 0, listener);

        method = privateField.getClass()
                .getDeclaredMethod("getHeatedSeatStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

        method = privateField.getClass()
                .getDeclaredMethod("setHeatedSeatStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0, 0);

        method = privateField.getClass()
                .getDeclaredMethod("getHeatedSeatErrorStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

        method = privateField.getClass()
                .getDeclaredMethod("getHeatedSeatWorkingCondition");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getVentedSeatStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

        method = privateField.getClass()
                .getDeclaredMethod("setVentedSeatStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0, 0);

        method = privateField.getClass()
                .getDeclaredMethod("getVentedSeatErrorStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

        method = privateField.getClass()
                .getDeclaredMethod("getVentedSeatWorkingCondition");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getHeatedSteeringStatus");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("setHeatedSteeringStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

        method = privateField.getClass()
                .getDeclaredMethod("getHeatedSteeringErrorStatus");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getHeatedSteeringWorkingCondition");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getDriverSide");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getHeatedSeatLevels");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getVentedSeatLevels");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getHeatedSteeringWheelLevels");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getVehicleModel");
        method.setAccessible(true);
        method.invoke(privateField);

    }


    /**
     * @brief Method to test setHeatedSteeringStatus.
     */
    @Test
    public void test_setHeatedSteeringStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);

        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("setHeatedSteeringStatus", int.class);
        method.setAccessible(true);
        method.invoke(object, 1);

    }

    /**
     * @brief Method to test getHeatedSteeringErrorStatus.
     */

    @Test
    public void test_getHeatedSteeringErrorStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);

        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getHeatedSteeringErrorStatus");
        method.setAccessible(true);
        int result = (int) method.invoke(object);
        Assert.assertEquals(0, result);

    }

    /**
     * @brief Method to test getHeatedSteeringWorkingCondition.
     */
    @Test
    public void test_getHeatedSteeringWorkingCondition() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);

        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getHeatedSteeringWorkingCondition");
        method.setAccessible(true);
        //int result = (int)
        method.invoke(object);
        //  Assert.assertEquals(1,result);
    }

    /**
     * @brief Method to test  getDriverSide.
     */
    @Test
    public void test_getDriverSide() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);

        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getDriverSide");
        method.setAccessible(true);
        int result = (int) method.invoke(object);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test  getTempDriverSide.
     */
    @Test
    public void test_getTempDriverSide() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);

        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getTempDriverSide");
        method.setAccessible(true);
        int result = (int) method.invoke(object);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test  getHeatedSeatLevels.
     */
    @Test
    public void test_getHeatedSeatLevels() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);

        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getHeatedSeatLevels", int.class);
        method.setAccessible(true);
        method.invoke(object, 1);
    }

    /**
     * @brief Method to test  getVentedSeatLevels.
     */
    @Test
    public void test_getVentedSeatLevels() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getVentedSeatLevels", int.class);
        method.setAccessible(true);
        method.invoke(object, 1);
    }

    /**
     * @brief Method to test  getHeatedSteeringWheelLevels.
     */
    @Test
    public void test_getHeatedSteeringWheelLevels() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getHeatedSteeringWheelLevels");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method to test  getVehicleModel.
     */
    @Test
    public void test_getVehicleModel() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getVehicleModel");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method to test  getCanArchitecture.
     */
    @Test
    public void test_getCanArchitecture() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getCanArchitecture");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method to test  saveComfortShortCut.
     */
    @Test
    public void test_saveComfortShortCut() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("saveComfortShortCut", int.class, int.class);
        method.setAccessible(true);
        method.invoke(object, 1, 1);
    }

    /**
     * @brief Method to test  getDriverDistractionStatus.
     */
    @Test
    public void test_getDriverDistractionStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getDriverDistractionStatus");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method to test  getHeatedSeatStatus.
     */
    @Test
    public void test_getHeatedSeatStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getHeatedSeatStatus", int.class);
        method.setAccessible(true);
        method.invoke(object, 1);
    }

    /**
     * @brief Method to test  setHeatedSeatStatus.
     */
    @Test
    public void test_setHeatedSeatStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("setHeatedSeatStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(object, 1, 1);
    }

    /**
     * @brief Method to test  getHeatedSeatErrorStatus.
     */
    @Test
    public void test_getHeatedSeatErrorStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getHeatedSeatErrorStatus", int.class);
        method.setAccessible(true);
        method.invoke(object, 1);
    }

    /**
     * @brief Method to test  getHeatedSeatWorkingCondition.
     */
    @Test
    public void test_getHeatedSeatWorkingCondition() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getHeatedSeatWorkingCondition");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method to test  getVentedSeatStatus.
     */
    @Test
    public void test_getVentedSeatStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getVentedSeatStatus", int.class);
        method.setAccessible(true);
        method.invoke(object, 1);
    }

    /**
     * @brief Method to test  setVentedSeatStatus.
     */
    @Test
    public void test_setVentedSeatStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("setVentedSeatStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(object, 1, 1);
    }

    /**
     * @brief Method to test  getVentedSeatErrorStatus.
     */
    @Test
    public void test_getVentedSeatErrorStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getVentedSeatErrorStatus", int.class);
        method.setAccessible(true);
        method.invoke(object, 1);
    }

    /**
     * @brief Method to test  getVentedSeatWorkingCondition.
     */
    @Test
    public void test_getVentedSeatWorkingCondition() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getVentedSeatWorkingCondition");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method to test  getHeatedSteeringStatus.
     */
    @Test
    public void test_getHeatedSteeringStatus() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getHeatedSteeringStatus");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method to test  subscribe.
     */
    @Test
    public void test_subscribe() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("subscribe", IComfortSeatServiceListener.class);
        method.setAccessible(true);
        method.invoke(object, mock(IComfortSeatServiceListener.class));
    }

    /**
     * @brief Method to test  unsubscribe.
     */
    @Test
    public void test_unsubscribe() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("unsubscribe", IComfortSeatServiceListener.class);
        method.setAccessible(true);
        method.invoke(object, mock(IComfortSeatServiceListener.class));
    }

    /**
     * @brief Method to test  unsubscribeComfortSeatServiceListener.
     */
    @Test
    public void test_subscribeComfortSeatServiceListener() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("unsubscribeComfortSeatServiceListener", int.class, IComfortSeatServiceListener.class);
        method.setAccessible(true);
        method.invoke(object, 1, mock(IComfortSeatServiceListener.class));
    }

    /**
     * @brief Method to test  subscribeComfortSeatServiceListener.
     */
    @Test
    public void test_subscribeComfortSeatServiceListener1() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("subscribeComfortSeatServiceListener", int.class, IComfortSeatServiceListener.class);
        method.setAccessible(true);
        method.invoke(object, 1, mock(IComfortSeatServiceListener.class));
    }

    /**
     * @brief Method to test  getComfortShortcutList.
     */
    @Test
    public void test_getComfortShortcutList() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getComfortShortcutList");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method to test  getComfortFeaturesAvailability.
     */
    @Test
    public void test_getComfortFeaturesAvailability() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getComfortFeaturesAvailability");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method to test  setWidgetVisibility.
     */
    @Test
    public void test_setWidgetVisibility() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("setWidgetVisibility", boolean.class);
        method.setAccessible(true);
        method.invoke(object, true);
    }
    /**
     * @brief Method to test  setShortcutScreenVisible.
     */
    @Test
    public void test_setShortcutScreenVisible() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("setShortcutScreenVisible", boolean.class);
        method.setAccessible(true);
        method.invoke(object, true);
    }
    /**
     * @brief Method to test  getComfortSeatFeatureValues.
     */
    @Test
    public void test_getComfortSeatFeatureValues() throws Exception {
        Whitebox.setInternalState(comfortSeatService, "mComfortSeatServiceManager", mComfortSeatServiceManager);
        Field field = comfortSeatService.getClass().getDeclaredField("mComfortSeatServiceInterface");
        field.setAccessible(true);
        Object object = field.get(comfortSeatService);
        Method method = object.getClass().getDeclaredMethod("getComfortSeatFeatureValues");
        method.setAccessible(true);
        method.invoke(object);
    }
}

