package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.HashMap;

/**
 * @brief Junit test class for the UnitsCpuComConstants.java.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({PropertyValueConstant.class})
public class PropertyValueConstantTest {

    /**
     * Object for the class PropertyValueConstant.java
     **/
    PropertyValueConstant propertyValueConstant;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        propertyValueConstant = PropertyValueConstant.getInstance();
    }

    /**
     * test method for setCanDbcValues()
     */
    @Test
    public void test_setCanDbcValues(){
        propertyValueConstant.setCanDbcValues();
    }

    /**
     * test method for setDefaultLanguage()
     */
    @Test
    public void test_setDefaultLanguage(){
        int language = 11;
        propertyValueConstant.setDefaultLanguage(language);
    }

    /**
     * test method for setDefaultDisplayUnits()
     */
    @Test
    public void test_setDefaultDisplayUnits(){
        int displayUnits = 100;
        propertyValueConstant.setDefaultDisplayUnits(displayUnits);
        Assert.assertEquals(displayUnits,propertyValueConstant.getDefaultDisplayUnitValue());

    }

    @Test
    public void test_getPropertyValue(){
        Assert.assertNotNull(propertyValueConstant.getPropertyValue());

    }

    @Test
    public void test_propertyValueMapConstant(){
        Whitebox.setInternalState(propertyValueConstant,"mDefaultLanguage",2);
        Whitebox.setInternalState(propertyValueConstant,"mDefaultDisplayUnits",2);
        Whitebox.setInternalState(propertyValueConstant,"mDefaultDistanceUnit",2);
        Whitebox.setInternalState(propertyValueConstant,"mDefaultConsumptionUnit",2);
        Whitebox.setInternalState(propertyValueConstant,"mDefaultTemperatureUnit",2);
        Whitebox.setInternalState(propertyValueConstant,"mDefaultPressureUnit",2);
        Assert.assertNotNull(propertyValueConstant.propertyValueMapConstant());

    }

    /**
     * test method for setDefaultDisplayUnits()
     */
    @Test
    public void test_setDefaultUnitValue() throws Exception {
        HashMap<Integer, Integer> mProprtyValue = new HashMap<>();

        int[] arrayUnits ={
                IpcManagerConstants.DisplayUntisUnit.METRIC,
                IpcManagerConstants.DisplayUntisUnit.METRIC_B,
                IpcManagerConstants.DisplayUntisUnit.IMPERIAL,
                IpcManagerConstants.DisplayUntisUnit.US,
                IpcManagerConstants.DisplayUntisUnit.STANDARD,
        };
        for ( int i : arrayUnits){
            mProprtyValue.put(IpcManagerConstants.Kind.DISPLAY_UNITS,i);
            Whitebox.setInternalState(propertyValueConstant,"mProprtyValue",mProprtyValue);
            Whitebox.invokeMethod(propertyValueConstant,"setDefaultUnitValue");
        }
    }



}
