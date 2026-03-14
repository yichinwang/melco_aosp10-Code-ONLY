package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@RunWith(RobolectricTestRunner.class)
public class StatusTempProgressHandlerTest {

    StatusTempProgressHandler mStatusTempProgressHandler
            = new StatusTempProgressHandler();

    @Test
    public void testHandleMessage() throws Exception {
        mStatusTempProgressHandler.handleMessage(null);
    }

    @Test
    public void testOnTick() throws Exception {
        mStatusTempProgressHandler.onTick(0L);
    }

    @Test(expected = Exception.class)
    public void testOnFinish() throws Exception {
        mStatusTempProgressHandler.onFinish(0);
    }

    /**
     * @brief Method to test reset.
     */
    @Test
    public void test_reset() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mStatusTempProgressHandler.getClass().getDeclaredMethod("reset",
                int.class, int.class);
        method.setAccessible(true);
        method.invoke(mStatusTempProgressHandler, 12,1);
    }

    /**
     * @brief Method to test checkTempUpdate.
     */
    @Test
    public void test_checkTempUpdate() throws NoSuchMethodException, InvocationTargetException,
            IllegalAccessException {
        Method method = mStatusTempProgressHandler.getClass().getDeclaredMethod("checkTempUpdate",
                int.class, int.class);
        method.setAccessible(true);
        method.invoke(mStatusTempProgressHandler, 12,1);
    }

    /**
     * @brief Method to test updateProgressTemp.
     */
    @Test
    public void test_updateProgressTemp_if() throws NoSuchMethodException, InvocationTargetException,
            IllegalAccessException {
        Method method = mStatusTempProgressHandler.getClass().getDeclaredMethod("updateProgressTemp",
                int.class, int.class);
        method.setAccessible(true);
        method.invoke(mStatusTempProgressHandler, 12,2);
    }
}