package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.MxPhoneTelematicRequestData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the UnitsCpuComConstants.java.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({UnitsCpuComConstants.class})
public class UnitsCpuComConstantsTest {

    /**
     * Object of the class UnitsCpuComConstants.java
     */
    UnitsCpuComConstants unitsCpuComConstants;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        unitsCpuComConstants = new UnitsCpuComConstants();
    }

    /**
     * test method for the method getConsumptionValue().
     */
    @Test
    public void test_getConsumptionValue(){

        int[] arrayFuel = {
                IpcManagerConstants.Units.FUEL_KM_PER_LITRE,
                IpcManagerConstants.Units.FUEL_LITRE_PER_HUNDRED_KM,
                IpcManagerConstants.Units.FUEL_MPG_UK,
                IpcManagerConstants.Units.FUEL_MPG_US
        };
        for (int i : arrayFuel){
            unitsCpuComConstants.getConsumptionValue(i);
        }
    }

    /**
     * test method for the method getConsumptionValue().
     */
    @Test
    public void test_getTemperatureValue(){
        int temperature = IpcManagerConstants.Units.TEMPERATURE_CELSIUS;
        unitsCpuComConstants.getTemperatureValue(temperature);
    }

    /**
     * test method for the method getConsumptionValue().
     */
    @Test
    public void test_getTemperatureValueElse(){
        int temperature = IpcManagerConstants.Units.TEMPERATURE_FAHRENHEIT;
        unitsCpuComConstants.getTemperatureValue(temperature);
    }

    /**
     * test method for the method getPressureValue().
     */
    @Test
    public void test_getPressureValue(){

        int[] arrayPressure = {
                IpcManagerConstants.Units.PRESSURE_KPA,
                IpcManagerConstants.Units.PRESSURE_PSI,
                IpcManagerConstants.Units.PRESSURE_BAR,
        };
        for (int i : arrayPressure){
            unitsCpuComConstants.getPressureValue(i);
        }
    }

    /**
     * test method for the method getDistanceValue().
     */
    @Test
    public void test_getDistanceValue(){
        int distance = IpcManagerConstants.Units.DISTANCE_KM;
        unitsCpuComConstants.getDistanceValue(distance);
    }

    /**
     * test method for the method getDistanceValue().
     */
    @Test
    public void test_getDistanceValueElse(){
        int distance = IpcManagerConstants.Units.DISTANCE_MI;
        unitsCpuComConstants.getDistanceValue(distance);
    }

}
