package com.mitsubishielectric.ahu.app.climate.domain.model;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test class for HvacServiceListener
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HvacServiceListener.class,IHvacServiceListener.Stub.class, ClimatePropertyPool.class})
public class HvacServiceListenerTest {

    /**
     * Instance of HvacServiceListener.
     */
    HvacServiceListener hvacServiceListener ;

    /**
     * Instance of ClimatePropertyPool.
     */
    @Mock
    ClimatePropertyPool mClimatePropertyPool;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IHvacServiceListener.Stub.class));
        hvacServiceListener = new HvacServiceListener();
    }

    /**
     * @brief test case to run notifyAirCondStatus method.
     */
    @Test
    public void test_notifyAirCondStatus() throws Exception {
        hvacServiceListener.notifyAirCondStatus(0, 0);
    }


    /**
     * @brief test case to run notifyAutoTempContStatus method.
     */
    @Test
    public void test_notifyAutoTempContStatus() throws Exception {
        hvacServiceListener.notifyAutoTempContStatus(0, 0);
    }

    /**
     * @brief test case to run notifyDefrostStatus method.
     */
    @Test
    public void test_notifyDefrostStatus() throws Exception {
        hvacServiceListener.notifyDefrostStatus(0, 0);
    }

    /**
     * @brief test case to run notifySyncStatus method.
     */
    @Test
    public void test_notifySyncStatus() throws Exception {
        hvacServiceListener.notifySyncStatus(0);
    }

    /**
     * @brief test case to run notifyHvacPowerStatus method.
     */
    @Test
    public void test_notifyHvacPowerStatuss() throws Exception {
        hvacServiceListener.notifyHvacPowerStatus(0, 0);
    }

    /**
     * @brief test case to run notifyRecirculationStatus method.
     */
    @Test
    public void tes_notifyRecirculationStatus() throws Exception {
        hvacServiceListener.notifyRecirculationStatus(0);
    }

    /**
     * @brief test case to run notifyTriModeStatus method.
     */
    @Test
    public void test_notifyTriModeStatus() throws Exception {
        hvacServiceListener.notifyTriModeStatus(0);
    }

    /**
     * @brief test case to run notifyAirflowModeStatus method.
     */
    @Test
    public void test_notifyAirflowModeStatus() throws Exception {
        hvacServiceListener.notifyAirflowModeStatus(0);
    }

    /**
     * @brief test case to run notifyBlowerFanSpeed method.
     */
    @Test
    public void test_notifyBlowerFanSpeed() throws Exception {
        hvacServiceListener.notifyBlowerFanSpeed(0, 0);
    }

    /**
     * @brief test case to run notifyRearModeStatus method.
     */
    @Test
    public void test_notifyRearModeStatus() throws Exception {
        hvacServiceListener.notifyRearModeStatus(0);
    }

    /**
     * @brief test case to run notifyTemperature method.
     */
    @Test
    public void test_notifyTemperature() throws Exception {
        TemperatureValue tempValue = null;
        hvacServiceListener.notifyTemperature(0, tempValue);
    }

    /**
     * @brief test case to run notifyTempWorkingCondition method.
     */
    @Test
    public void test_notifyTempWorkingCondition() throws Exception {
        hvacServiceListener.notifyTempWorkingCondition(0, 0);
    }

    /**
     * @brief test case to run notifyTempUnit method.
     */
    @Test
    public void test_notifyTempUnit() throws Exception {
        hvacServiceListener.notifyTempUnit(0);
    }

    /**
     * @brief test case to run notifyRearLockStatus method.
     */
    @Test
    public void test_notifyRearLockStatus() throws Exception {
        hvacServiceListener.notifyRearLockStatus(0);
    }

    /**
     * @brief test case to run notifyRearHvacAutoStat method.
     */
    @Test
    public void test_notifyRearHvacAutoStatt() throws Exception {
        hvacServiceListener.notifyRearHvacAutoStat(0);
    }

    /**
     * @brief test case to run notifyWorkingCondition method.
     */
    @Test
    public void test_notifyWorkingCondition() throws Exception {
        hvacServiceListener.notifyWorkingCondition(true);
    }

    /**
     * @brief test case to run notifyHvacAvailabilityComplete method.
     */
    @Test
    public void test_notifyHvacAvailabilityComplete() throws Exception {
        hvacServiceListener.notifyHvacAvailabilityComplete(0);
    }

    /**
     * @brief test case to run isIgnitionOn method.
     */
    @Test
    public void test_isIgnitionOne() throws Exception {
        boolean result = hvacServiceListener.isIgnitionOn();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief test case to run updateTempUnit method.
     */
    @Test
    public void test_updateTempUnit() throws Exception {
        PowerMockito.mockStatic(ClimatePropertyPool.class);
        ClimateProperty climateProperty = Mockito.mock(ClimateProperty.class);
        Mockito.when(ClimatePropertyPool.getInstance()).thenReturn(mClimatePropertyPool);
        Mockito.when(mClimatePropertyPool.getObservable(Mockito.anyInt()))
                .thenReturn(climateProperty);
        Mockito.when(climateProperty.getAvailability()).thenReturn(true);
        Method privateMethod = hvacServiceListener.getClass()
                .getDeclaredMethod("updateTempUnit", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(hvacServiceListener, 2);
    }

    /**
     * @brief test case to run updateTempUnit method.
     */
    @Test
    public void test_updateTemperature() throws Exception {
        TemperatureValue temperatureValue = Mockito.mock(TemperatureValue.class);
        Method privateMethod = hvacServiceListener.getClass()
                .getDeclaredMethod("updateTemperature", int.class, TemperatureValue.class);
        privateMethod.setAccessible(true);
        int[] status = {35, 36, 63, 48};
        for (int i:status) {
            privateMethod.invoke(hvacServiceListener, i, temperatureValue);
        }
    }

    /**
     * @brief test case to run updateAirflowModeStatus method.
     */
    @Test
    public void test_updateAirflowModeStatus() throws Exception {
        Method privateMethod = hvacServiceListener.getClass()
                .getDeclaredMethod("updateAirflowModeStatus", int.class);
        privateMethod.setAccessible(true);
        int[] status = {0, 1, 2, 4, 6, 8, 15};
            for (int i:status) {
                privateMethod.invoke(hvacServiceListener, i);
        }
    }

    /**
     * @brief test case to run updateRearModeStatus method.
     */
    @Test
    public void test_updateRearModeStatus() throws Exception {
        Method privateMethod = hvacServiceListener.getClass()
                .getDeclaredMethod("updateRearModeStatus", int.class);
        privateMethod.setAccessible(true);
        for (int i=0; i <=8; i++) {
            privateMethod.invoke(hvacServiceListener, i);
        }
    }

    /**
     * @brief test case to run updateTriMode method.
     */
    @Test
    public void test_updateTriMode() throws Exception {
        Method privateMethod = hvacServiceListener.getClass()
                .getDeclaredMethod("updateTriMode", int.class);
        privateMethod.setAccessible(true);
        for (int i=0; i <=14; i+=2) {
            privateMethod.invoke(hvacServiceListener, i);
        }
    }

    /**
     * @brief test case to run updateAlternateTriMode method.
     */
    @Test
    public void test_updateAlternateTriMode() throws Exception {
        Method privateMethod = hvacServiceListener.getClass()
                .getDeclaredMethod("updateAlternateTriMode", int.class);
        privateMethod.setAccessible(true);
        for (int i=0; i <=14; i+=2) {
            privateMethod.invoke(hvacServiceListener, i);
        }
    }
}