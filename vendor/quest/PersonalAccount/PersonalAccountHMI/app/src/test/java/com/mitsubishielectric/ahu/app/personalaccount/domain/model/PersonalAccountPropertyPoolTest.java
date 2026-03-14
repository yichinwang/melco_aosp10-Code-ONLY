/**
 * @file       PersonalAccountPropertyPoolTest.java
 * @brief      test case for PersonalAccountPropertyPool.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPropertyPool;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.mockito.Mockito.verify;

/**
 * @brief test case for ProfileAddNameModel.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountPropertyPool.class})
public class PersonalAccountPropertyPoolTest {

    /**
     * instance of PersonalAccountPropertyPool
     */
    @InjectMocks
    private PersonalAccountPropertyPool mPersonalAccountPropertyPool;

    /**
     * @brief method to run before the test starts.
     */
    @Before
    public void setup() throws NoSuchFieldException, IllegalAccessException {
        PersonalAccountPropertyPool sInstance = Mockito.mock(PersonalAccountPropertyPool.class);
        Field field = mPersonalAccountPropertyPool.getClass().getDeclaredField("sInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountPropertyPool, sInstance);
        PersonalAccountPropertyPool.getInstance();
    }

    /**
     * @brief method to test getProfileProperty().
     */
    @Test
    public void test_getObservable() {
        mPersonalAccountPropertyPool.getObservable(1);
    }

    /**
     * @brief method to test getProfileProperty() with property value as TUNE KNOB BROWSE ENTER.
     */
    @Test
    public void test_getProfileProperty_TUNE_KNOB_BROWSE_ENTER() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.TUNE_KNOB_BROWSE_ENTER));

    }

    /**
     * @brief method to test getProfileProperty() with property value as driver distraction.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.DRIVER_DISTRACTION));


    }

    /**
     * @brief method to test getProfileProperty() with property value service connection.
     */
    @Test
    public void test_getProfileProperty_ServiceConnection() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool, PersonalAccountConstants
                .Property.PROFILE_SERVICE_CONNECTION));
    }

    /**
     * @brief method to test getProfileProperty() with default value.
     */
    @Test
    public void test_getProfileProperty_DefaultValue() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        int defaultValue = 155;
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountPropertyPool, defaultValue);
    }

    /**
     * @brief method to test getProfileProperty() with property value as TUNE_KNOB_SCROLL_LEFT.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_TUNE_KNOB_SCROLL_LEFT() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_LEFT));

    }

    /**
     * @brief method to test getProfileProperty() with property value as TUNE_KNOB_SCROLL_RIGHT.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_TUNE_KNOB_SCROLL_RIGHT() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_RIGHT));

    }

    /**
     * @brief method to test getProfileProperty() with property value as DRIVER_DISTRACTION.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_TUNE_KNOB_SCROLL_DRIVERDISTRACTION() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.DRIVER_DISTRACTION));
    }

    /**
     * @brief method to test getProfileProperty() with property value as ACCOUNT_DELETING.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_ACCOUNT_DELETING() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.ACCOUNT_DELETING));

    }

    /**
     * @brief method to test getProfileProperty() with property value as SCREEN_OFF.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_TUNE_KNOB_SCREEN_OFF() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.SCREEN_OFF));

    }

    /**
     * @brief method to test getProfileProperty() with property value as ACCOUNT_SWITCHING.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_ACCOUNT_SWITCHING() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.ACCOUNT_SWITCHING));
    }

    /**
     * @brief method to test getProfileProperty() with property value as ACCOUNT_SWITCH_COMPLETED.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_ACCOUNT_SWITCH_COMPLETED() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.ACCOUNT_SWITCH_COMPLETED));
    }

    /**
     * @brief method to test getProfileProperty() with property value as VALET_MODE_STATUS_CHANGES.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_VALET_MODE_STATUS_CHANGES() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.VALET_MODE_STATUS_CHANGES));
    }

    /**
     * @brief method to test getProfileProperty() with property value as RVC_STATE_CHANGED.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_RVC_STATE_CHANGED() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.RVC_STATE_CHANGED));
    }

    /**
     * @brief method to test getProfileProperty() with property value as TAB_RESTRICTION_STATE_CHANGE.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_TAB_RESTRICTION_STATE_CHANGE() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE));
    }

    /**
     * @brief method to test getProfileProperty() with property value as CLEAR_PERSONAL_DATA.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_CLEAR_PERSONAL_DATA() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.CLEAR_PERSONAL_DATA));
    }

    /**
     * @brief method to test getProfileProperty() with property value as INITIATED_MEMORY_RECALL_UI_CHANGE.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_INITIATED_MEMORY_RECALL_UI_CHANGE() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.INITIATED_MEMORY_RECALL_UI_CHANGE));
    }

    /**
     * @brief method to test getProfileProperty() with property value as FINISH_PROFILE_HMI.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_FINISH_PROFILE_HMI() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.FINISH_PROFILE_HMI));
    }

    /**
     * @brief method to test getProfileProperty() with property value as CANCEL_PROFILE_SETUP.
     */
    @Test
    public void test_getProfileProperty_DriverDistraction_CANCEL_PROFILE_SETUP() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountPropertyPool.getClass()
                .getDeclaredMethod("getProfileProperty", int.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mPersonalAccountPropertyPool,
                PersonalAccountConstants.Property.CANCEL_PROFILE_SETUP));
    }
}