package com.mitsubishielectric.ahu.appservice.vehicleservice.data.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicSettingReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;

/**
 * @brief Test for TelematicProfileData class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({Util.class,ScreenResolution.class, VsmServiceManager.class})
public class UtilTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of Util.
     */
    private Util mUtil;

    /**
     * Variable to store object of Util.
     */
    @Mock
    private Context mContext;

    /**
     * Mock Variable to store object of Util
     */
    @Mock
    private HashMap<Integer, Integer> mPropertyValueMap;

    @Mock
    SharedPreferences sharedPreferences;

    @Mock
    SharedPreferences.Editor editor;

    @Mock
    Resources mResourceValue;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mUtil.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mUtil, value);

    }

    /**
     * @brief Private Method to set Vehicle Model to DT25.
     */
    private void setVehicleModelToDT25() {
        when(mUtil.isDT25()).thenReturn(true);
        when(mUtil.getPropertyValueMap().containsKey(VsmServiceInterfaceConstants
                .Kind.PROXI_VEHICLE_MODEL)).thenReturn(true);
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL))
                .thenReturn(13);
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR))
                .thenReturn(25);
        when(mUtil.getPropertyValueMap().containsKey(VsmServiceInterfaceConstants
                .Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)).thenReturn(true);
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE))
                .thenReturn(1);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mUtil.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        when(mContext.getSharedPreferences(
                VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(editor);

        when(mContext.getResources()).thenReturn(mResourceValue);
          when(mResourceValue.getIdentifier("Key", CommonControlConstants.RESOURSE_TYPE_STRING, "hmi.common.resources")).thenReturn(1);
        mUtil = new Util();


        setPrivateField("mPropertyValueMap", mPropertyValueMap);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START)).thenReturn(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)).thenReturn(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION)).thenReturn(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE)).thenReturn(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE)).thenReturn(1);

    }

    /**
     * Method to test getVehicleServicePropertyConstant
     */
    @Test
    public void testgetVehicleServicePropertyConstant() throws Exception {

            for (int j = 0; j < 3008; j++) {
                try {
                    mUtil.getVehicleServicePropertyConstant(j, 1, (byte) 0);
                }catch (Exception ex){

                }
            }

    }

    /**
     * Method to test getVehicleServicePropertyConstant with two parameters
     */
    @Test
    public void test_getVehicleServicePropertyConstant_twoParameter() throws Exception {
        for (int i = 10; i < 1545; i++) {
            setPrivateField("mContext",mContext);
            PowerMockito.mockStatic(ScreenResolution.class);
            ScreenResolution screenResolution = PowerMockito
                    .mock(ScreenResolution.class);
            PowerMockito.when(ScreenResolution.getInstance(mContext))
                    .thenReturn(screenResolution);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .COUNTRY_CODE_PNET_VEHICLE, 2);
            when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .COUNTRY_CODE_PNET_VEHICLE))
                    .thenReturn(1);
            when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .PROXI_AUTO_ON_DRIVER_COMFORT_MENU))
                    .thenReturn(1);
            when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .FCW_STATE))
                    .thenReturn(0);
            mUtil.getVehicleServicePropertyConstant(i, (byte) 0);
            mUtil.getVehicleServicePropertyConstant(i, (byte) 1);
            mUtil.getVehicleServicePropertyConstant(i, (byte) 2);        }
    }

    /**
     * @brief Method to test getVehicleServicePropertyConstant with two parameters
     * and vehicle model DT25.
     */
    @Test
    public void test_getVehicleServicePropertyConstant_twoParameterDT25()
            throws Exception {
        for (int i = 10; i < 1464; i++) {
            setPrivateField("mContext",mContext);
            PowerMockito.mockStatic(ScreenResolution.class);
            when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .COUNTRY_CODE_PNET_VEHICLE))
                    .thenReturn(1);
            when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .PROXI_AUTO_ON_DRIVER_COMFORT_MENU))
                    .thenReturn(1);
            when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .FCW_STATE))
                    .thenReturn(0);
            ScreenResolution screenResolution = PowerMockito
                    .mock(ScreenResolution.class);
            PowerMockito.when(ScreenResolution.getInstance(mContext))
                    .thenReturn(screenResolution);
            when(mUtil.isDT25()).thenReturn(true);
            when(mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL))
                    .thenReturn(13);
            when(mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR))
                    .thenReturn(25);
            mUtil.getVehicleServicePropertyConstant(i, (byte) 0);
            mUtil.getVehicleServicePropertyConstant(i, (byte) 1);
            mUtil.getVehicleServicePropertyConstant(i, (byte) 2);
        }
    }


    /**
     * Method to test getCurrentTrailerString with two parameters
     */
    @Test
    public void testgetCurrentTrailerString() throws Exception {
        for (int i = 0; i < 15; i++) {

            try {
                mUtil.getCurrentTrailerString(mContext,i,i);
            }
            catch (Exception ex){

            }

        }
    }

    /**
     * Method to test getTrailerValue with two parameters
     */
    @Test
    public void testGetTrailerValue() throws Exception {
        for (int i = 0; i < 4; i++) {

            try {
                mUtil.getTrailerValue(i);
            }
            catch (Exception ex){

            }

        }
    }

    /**
     * Method to test getRadioOffDelayValue with two parameters
     */
    @Test
    public void testGetRadioOffDelayValue() throws Exception {
        when(mPropertyValueMap.get(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)).thenReturn(0,5,45,10,15);
        for (int i = 0; i < 5; i++) {

            try {
                mUtil.getRadioOffDelayValue();
            }
            catch (Exception ex){

            }

        }
    }

    /**
     * Method to test getCameraPackageName with two parameters
     */
    @Test
    public void testGetCameraPackageName() throws Exception {

           for (int i = 1391; i < 1405; i++) {
            try {
                mUtil.getCameraPackageName(i);
            }
            catch (Exception ex){

            }

        }
        mUtil.getCameraPackageName(1428);
        mUtil.getCameraPackageName(3054);
        mUtil.getCameraPackageName(3053);
    }

    /**
     * Method to test getCpuComSafetyConstantValue with two parameters
     */
    @Test
    public void testgetCpuComSafetyConstantValueTwoParameter() throws Exception {
        Method method = mUtil.getClass().getDeclaredMethod("getCpuComSafetyConstantValue",int.class,int.class);
                method.setAccessible(true);

        for (int i = 0; i < 3150; i++) {

            for (int j = 0; j < 4; j++) {
                try {
                    if (j == 1400){
                        j = 1462;
                    }
                    method.invoke(mUtil, i, j);
                } catch (Exception ex) {
                }
            }
        }
    }

    /**
     * Method to test getCpuComSafetyConstantValue with two parameters
     */
    @Test
    public void testgetCpuComAudioConstantValueTwoParameter() throws Exception {
        Method method =mUtil.getClass().getDeclaredMethod("getCpuComAudioConstantValue",int.class,int.class);
        method.setAccessible(true);

        for (int i = 193; i < 195; i++) {

            for (int j = 0; j < 4; j++) {
                try {
                    method.invoke(mUtil, i, j);
                } catch (Exception ex) {
                }
            }
        }
    }

    /**
     * Method to test getVehicleKeySenseConstantValue with two parameters
     */
    @Test
    public void testGetVehicleKeySenseConstantValue() throws Exception {
        Method method =mUtil.getClass().getDeclaredMethod("getVehicleKeySenseConstantValue",int.class,byte.class);
        method.setAccessible(true);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(2);
        for (int i = 93; i < 97; i++) {

            for (int j = 0; j < 4; j++) {
                try {
                    method.invoke(mUtil, i, (byte)j);
                } catch (Exception ex) {
                }
            }
        }
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(1);
        for (int j = 0; j < 4; j++) {
            try {
                method.invoke(mUtil, 3282, (byte) j);
                method.invoke(mUtil, 3083, (byte) j);
                method.invoke(mUtil, 94, (byte) j);
                method.invoke(mUtil, 0, (byte) j);
                method.invoke(mUtil, 1, (byte) j);
                method.invoke(mUtil, 4, (byte) j);
            } catch (Exception ex) {
            }

        }
    }

    /**
     * Method to test getTrailerConstantValues with two parameters
     */
    @Test
    public void testGetTrailerConstantValues() throws Exception {
        Method method =mUtil.getClass().getDeclaredMethod("getTrailerConstantValues",int.class,byte.class);
        method.setAccessible(true);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(2);
        for (int i = 3008; i < 3014; i++) {

            for (int j = 0; j < 17; j++) {
                try {
                    method.invoke(mUtil, i, (byte)j);
                } catch (Exception ex) {
                }
            }
        }
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(1);
        for (int j = 0; j < 5; j++) {
            try {
                method.invoke(mUtil, 3062, (byte) j);

            } catch (Exception ex) {
            }

        }
    }


    /**
     * @brief Method to test getTrailerConstantValues with two parameters and vehicle model DT25;
     */
    @Test
    public void test_getTrailerConstantValues_dT25() throws Exception {
        setVehicleModelToDT25();
        Method method = mUtil.getClass().getDeclaredMethod("getTrailerConstantValues", int.class, byte.class);
        method.setAccessible(true);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(2);
        for (int i = 3008; i < 3014; i++) {
            for (int j = -1; j < 17; j++) {
                try {
                    method.invoke(mUtil, i, (byte) j);
                } catch (Exception ex) {
                }
            }
        }
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(1);
        for (int j = 0; j < 5; j++) {
            try {
                method.invoke(mUtil, 3062, (byte) j);

            } catch (Exception ex) {
            }
        }
    }


    /**
     * Method to test getVehicleLightConstantValue with two parameters
     */
    @Test
    public void testGetVehicleLightConstantValue() throws Exception {
        Method method =mUtil.getClass().getDeclaredMethod("getVehicleLightConstantValue",int.class,byte.class);
        method.setAccessible(true);
        setPrivateField("mPropertyValueMap",mPropertyValueMap);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(2);
        for (int i = 10; i < 5000; i++) {

            for (int j = 0; j < 17; j++) {
                try {
                    method.invoke(mUtil, i, (byte)j);
                } catch (Exception ex) {
                }
            }
        }

        when(mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)).thenReturn(true);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)).thenReturn(2);

        for (int i = 10; i < 50; i++) {

            for (int j = 0; j < 17; j++) {
                try {
                    method.invoke(mUtil, i, (byte)j);
                } catch (Exception ex) {
                }
            }
        }
//        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(1);
//        for (int j = 0; j < 4; j++) {
//            try {
//                method.invoke(mUtil, 3282, (byte) j);
//                method.invoke(mUtil, 3083, (byte) j);
//                method.invoke(mUtil, 94, (byte) j);
//            } catch (Exception ex) {
//            }
//
//        }
    }

    /**
     * Method to test getVehicleBrakesConstantValue with two parameters
     */
    @Test
    public void testGetVehicleBrakesConstantValue() throws Exception {
        Method method = mUtil.getClass().getDeclaredMethod("getVehicleBrakesConstantValue", int.class, byte.class);
        method.setAccessible(true);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(2);


            for (int j = 0; j < 3; j++) {
                try {
                    method.invoke(mUtil, 143, (byte) j);
                    method.invoke(mUtil, 144, (byte) j);
                    method.invoke(mUtil, 1204, (byte) j);
                } catch (Exception ex) {
                }
            }

    }

    /**
     * Method to test getCpuComTrailerNameConstantValue with two parameters
     */
    @Test
    public void testGgetCpuComTrailerNameConstantValue() throws Exception {
        Method method = mUtil.getClass().getDeclaredMethod("getCpuComTrailerNameConstantValue", int.class, int.class);
        method.setAccessible(true);

               for (int j = 0; j < 5; j++) {
                try {
                    method.invoke(mUtil, 3008,  j);
                    method.invoke(mUtil, 3009,  j);
                    method.invoke(mUtil, 3062,  j);
                    method.invoke(mUtil, 3000,  j);
                } catch (Exception ex) {
                }
            }
    }

    /**
     * @brief Method to test getCpuComTrailerNameConstantValue with two parameters
     * with vehicle model DT25.
     */
    @Test
    public void test_getCpuComTrailerNameConstantValue_dT25() throws Exception {
        when(mUtil.isDT25()).thenReturn(true);
        when(mUtil.getPropertyValueMap().containsKey(VsmServiceInterfaceConstants
                .Kind.PROXI_VEHICLE_MODEL)).thenReturn(true);
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL))
                .thenReturn(13);
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR))
                .thenReturn(25);
        Method method = mUtil.getClass().getDeclaredMethod("getCpuComTrailerNameConstantValue", int.class, int.class);
        method.setAccessible(true);
        for (int j = 0; j < 5; j++) {
            try {
                method.invoke(mUtil, 3008,  j);
                method.invoke(mUtil, 3009,  j);
                method.invoke(mUtil, 3062,  j);
                method.invoke(mUtil, 3000,  j);
            } catch (Exception ex) {
            }
        }

    }


    /**
     * Method to test getCpuComLanguageConstantValue with two parameters
     */
    @Test
    public void testgetCpuComLanguageConstantValue() throws Exception {
        Method method =mUtil.getClass().getDeclaredMethod("getCpuComLanguageConstantValue",int.class);
        method.setAccessible(true);
        when(mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)).thenReturn(true);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)).thenReturn(2);

            for (int j = 1500; j <=1521; j++) {
                try {
                    method.invoke(mUtil,  j);

                } catch (Exception ex) {
                }

        }
    }

    /**
     * Method to test getCpuComKeyOffConstantValue with two parameters
     */
    @Test
    public void testgetCpuComKeyOffConstantValue() throws Exception {
        Method method =mUtil.getClass().getDeclaredMethod("getCpuComKeyOffConstantValue",int.class,int.class);
        method.setAccessible(true);



        for (int i = 57; i < 63; i++) {

            for (int j = 0; j < 4; j++) {
                try {
                    method.invoke(mUtil, i, j);
                } catch (Exception ex) {
                }
            }
        }
    }

    /**
     * Method to test getVehicleUnitConstantValue with two parameters
     */
    @Test
    public void testgetVehicleUnitConstantValue() throws Exception {
        Method method =mUtil.getClass().getDeclaredMethod("getVehicleUnitConstantValue",int.class,byte.class);
        method.setAccessible(true);


        for (int i = 0; i < 100; i++) {

            for (int j = 0; j < 4; j++) {
                try {
                    method.invoke(mUtil, i,(byte) j);
                } catch (Exception ex) {
                }
            }
        }
    }

    /**
     * @brief: Method to test getVehicleUnitConstantValue with two parameters with vehicle
     * model DT25.
     */
    @Test
    public void test_getVehicleUnitConstantValue_dT25() throws Exception {
        setVehicleModelToDT25();
        Method method = mUtil.getClass().getDeclaredMethod("getVehicleUnitConstantValue", int.class, byte.class);
        method.setAccessible(true);
        for (int i = 0; i < 100; i++) {
            for (int j = 0; j < 4; j++) {
                try {
                    method.invoke(mUtil, i, (byte) j);
                } catch (Exception ex) {
                }
            }
        }
    }

    /**
     * @brief: Method to test getCpuComSuspensionConstantValue with vehicle
     * model DT25.
     */
    @Test
    public void test_getCpuComSuspensionConstantValue_dT25() throws Exception {
       setVehicleModelToDT25();
        Method method = mUtil.getClass().getDeclaredMethod("getCpuComSuspensionConstantValue",
                int.class, int.class);
        method.setAccessible(true);
        for (int i = 0; i < 100; i++) {
            for (int j = 0; j < 4; j++) {
                try {
                    method.invoke(mUtil, i, (byte) j);
                } catch (Exception ex) {
                }
            }
        }
    }


    /**
     * Method to test getCpuComSeatsComfortConstantValue with two parameters
     */
    @Test
    public void testgetCpuComSeatsComfortConstantValue() throws Exception {
        Method method =mUtil.getClass().getDeclaredMethod("getCpuComSeatsComfortConstantValue",int.class,int.class);
        method.setAccessible(true);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_AUTO_ON_DRIVER_COMFORT_MENU)).thenReturn(1,0);
            for (int j = 0; j < 4; j++) {
                try {
                    method.invoke(mUtil, 290, j);
                    method.invoke(mUtil, 1325, j);
                    method.invoke(mUtil, 1353, j);
                } catch (Exception ex) {
                }

        }


    }

    /**
     * Method to test getSeatsComfortConstantValue with two parameters
     */
    @Test
    public void testGetSeatsComfortConstantValue() throws Exception {
        Method method =mUtil.getClass().getDeclaredMethod("getSeatsComfortConstantValue",int.class,int.class);
        method.setAccessible(true);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_AUTO_ON_DRIVER_COMFORT_MENU)).thenReturn(1,0);
        for (int j = 0; j < 4; j++) {
            try {
                method.invoke(mUtil, 290, j);
                method.invoke(mUtil, 1325, j);
                method.invoke(mUtil, 1353, j);
            } catch (Exception ex) {
            }

        }


    }
    /**
     * Method to test getLanguageConstantValue with two parameters
     */
    @Test
    public void testgetLanguageConstantValue() throws Exception {

        for (int j = 0; j <=50; j++) {
            try {

                mUtil.getLanguageConstantValue(j);
            } catch (Exception ex) {
            }

        }
    }

    /**
     * @brief Method to test getCpuComServicePropertyConstant
     */
    @Test
    public void test_getCpuComServicePropertyConstant() throws Exception {
        ScreenResolution screenResolution = mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(any())).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(4);
            mUtil.getCpuComServicePropertyConstant(0, 0, 211);
            mUtil.getCpuComServicePropertyConstant(0, 0, 212);
            mUtil.getCpuComServicePropertyConstant(0, 0, 123);
            mUtil.getCpuComServicePropertyConstant(0, 0, 185);
            mUtil.getCpuComServicePropertyConstant(0, 0, 3007);
            mUtil.getCpuComServicePropertyConstant(0, 0, 3096);

    }

    /**
     * Method to test getControlsServicePropertyConstant
     */
    @Test
    public void testgetgetControlsServicePropertyConstant() throws Exception {
        for (int i = 1385; i < 1410; i++) {

            try {
                mUtil.getControlsServicePropertyConstant(i);
            }
            catch (Exception ex){

            }

        }
    }

    /**
     * Method to test setMarketAreaProxiBasedOnCountryCode
     */
    @Test
    public void testgetsetMarketAreaProxiBasedOnCountryCode() throws Exception {
        for (int i = 0; i < 215; i++)
            mUtil.setMarketAreaProxiBasedOnCountryCode(i);
    }

    /**
     * Method to test setDefaultUnitValue
     */
    @Test
    public void testsetDefaultUnitValue() throws Exception {
        mUtil.setDefaultUnitValue();
    }

    /**
     * Method to test setDefaultTimeFormatValue
     */
    @Test
    public void testsetDefaultTimeFormatValue() throws Exception {

            mUtil.setDefaultTimeFormatValue();
    }

    /**
     * Method to test convertToString
     */
    @Test
    public void testconvertToString() throws Exception {
        int testInteger = 10;
        String testString = mUtil.convertToString(testInteger);
        Assert.assertNotNull(String.valueOf(testInteger), testString);
    }

    /**
     * Method to test getConvertedByteValue
     */
    @Test
    public void testgetConvertedByteValue() throws Exception {
        int result = mUtil.getConvertedByteValue((byte) 0, (byte) 0);
        Assert.assertEquals(0, result);

    }

    /**
     * Method to test getCpuComClockAndDateConstantValue
     */
    @Test
    public void testgetCpuComClockAndDateConstantValue() throws Exception {
        int HOUR_12 = mUtil.getCpuComClockAndDateConstantValue(0);
        Assert.assertEquals(1, HOUR_12);
        int HOUR_24 = mUtil.getCpuComClockAndDateConstantValue(1);
        Assert.assertEquals(0, HOUR_24);

    }

    /**
     * Method to test getConvertedByteValue
     */
    @Test
    public void testisTelematicRequest() throws Exception {
        for(int i =0;i<1500;i++)
            mUtil.isTelematicRequest(i);
    }

    /**
     * @brief Method to test getConvertedByteValue with vehicle Model dt25
     */
    @Test
    public void test_isTelematicRequest_dT25() throws Exception {
        for(int i =0; i<1500;i++) {
            when(mUtil.isDT25()).thenReturn(true);
            when(mUtil.getPropertyValueMap().containsKey(VsmServiceInterfaceConstants
                    .Kind.PROXI_VEHICLE_MODEL)).thenReturn(true);
            when(mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL))
                    .thenReturn(13);
            when(mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR))
                    .thenReturn(25);
            mUtil.isTelematicRequest(i);
        }
    }


    /**
     * Method to test isTelematicResponse
     */
    @Test
    public void testisTelematicResponse() throws Exception {
        for(int i =0;i<1500;i++)
            mUtil.isTelematicResponse(i);
    }

    /**
     * @brief Method to test isTelematicResponse with vehicle model DT25.
     */
    @Test
    public void test_isTelematicResponse_dT25() throws Exception {
        setVehicleModelToDT25();
        for(int i =0;i<1500;i++)
            mUtil.isTelematicResponse(i);
    }

    /**
     * @brief Method to test isTelematicResponse with vehicle model WL23.
     */
    @Test
    public void test_isTelematicResponse_wL23() throws Exception {
        mUtil = new Util();
        mUtil.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE);
        mUtil.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR,
                VsmServiceInterfaceConstants.ModelYear.TWENTYTHREE);
        for(int i =0;i<1500;i++)
            mUtil.isTelematicResponse(i);
    }

    /**
     * @brief Method to test getActualValue with vehicle model DT25.
     */
    @Test
    public void test_getActualValue_dT25() throws Exception {
        setVehicleModelToDT25();
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE))
                .thenReturn(0);
        for (int j = 0; j < 3500; j++) {
            mUtil.getActualValue(j, 0);
            mUtil.getActualValue(j, 1);

        }
    }

    /**
     * @brief Method to test getVehicleSafetyConstantValue with vehicle model DT25.
     */
    @Test
    public void test_getVehicleSafetyConstantValue_dT25() throws Exception {
        setPrivateField("mContext",mContext);
        ScreenResolution screenResolution= PowerMockito.mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(4);
        setVehicleModelToDT25();
        for(int i =0; i<1500; i++) {
            Method method = setPrivateMethod(
                    "getVehicleSafetyConstantValue",
                            int.class, byte.class);
            method.invoke(mUtil, i, (byte)0);
            method.invoke(mUtil, i, (byte)1);
            method.invoke(mUtil, i, (byte)2);
        }
    }

    /**
     * Method to test isTelematicResponse2
     */
    @Test
    public void testisTelematicResponse2() throws Exception {
        for(int i =0;i<1500;i++)
            mUtil.isTelematicResponse2(i);
    }

    /**
     * Method to test isTelematicResponse2
     */
    @Test
    public void testcheckCountryCode() throws Exception {
        for(int i =0;i<150;i++)
            mUtil.checkCountryCode(i);
    }

    /**
     * Method to test isCountryCodeAvaliable
     */
    @Test
    public void testisCountryCodeAvaliable() throws Exception {

        mPropertyValueMap.put(914,13);

        setPrivateField("mPropertyValueMap",mPropertyValueMap);

            mUtil.isCountryCodeAvaliable(13);
    }

    /**
     * Method to test isCountryCodeAvaliable
     */
    @Test
    public void testisCountryCodeAvaliable_Parameter() throws Exception {

        mPropertyValueMap.put(914,13);

        setPrivateField("mPropertyValueMap",mPropertyValueMap);

        mUtil.isCountryCodeAvaliable();
    }


    /**
     * @brief Method to test getActualValue
     */
    @Test
    public void test_getActualValue() throws Exception {
        for (int j = 0; j < 3500; j++) {
            try {
                mUtil.getActualValue(j, j);
            } catch (Exception ex) {
            }
        }
    }

    /**
     * @brief Method to test getCpuComSafetyConstantValue with Vehicle model DT25.
     */
    @Test
    public void test_getCpuComSafetyConstantValue_dT25() throws Exception {
        setVehicleModelToDT25();
        for (int j = 0; j < 3500; j++) {
            Method method = setPrivateMethod("getCpuComSafetyConstantValue", int.class,
                    int.class);
            method.invoke(mUtil, j, 0);
            method.invoke(mUtil, j, 1);
            method.invoke(mUtil, j, 2);
        }
    }

    /**
     * Method to test getActualValue
     */
    @Test
    public void testfeaturesMapWithVehicleModels() throws Exception {
        HashMap<Integer, ArrayList<Integer>> featuresMap = new HashMap<>();
        featuresMap = mUtil.featuresMapWithVehicleModels();
        Assert.assertNotNull(featuresMap);
    }

    /**
     * @brief Method to test getActualValue with model year twenty three.
     */
    @Test
    public void test_featuresMapWithVehicleModels_modelYearTwentyThree() throws Exception {
        when(mUtil.isDT25()).thenReturn(true);
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL))
                .thenReturn(13);
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR))
                .thenReturn(25);
        HashMap<Integer, ArrayList<Integer>> featuresMap = new HashMap<>();
        featuresMap = mUtil.featuresMapWithVehicleModels();
        Assert.assertNotNull(featuresMap);
    }


    /**
     * Method to test getActualValue
     */
    @Test
    public void testsetDefaultValue() throws Exception {

        when(mPropertyValueMap.get(
                VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING)).thenReturn(1);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants
                .Kind.PROXI_MARKET_AREA)).thenReturn(1);
        when(mPropertyValueMap.get(
                VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)).thenReturn(1,0,0);

        when(mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)).thenReturn(true);
        when(mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR)).thenReturn(true);

        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)).thenReturn(6);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR)).thenReturn(21);
        mUtil.setDefaultValue();
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR)).thenReturn(22);
       mUtil.setDefaultValue();


        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)).thenReturn(2);
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR)).thenReturn(21);
        mUtil.setDefaultValue();

        for(int i=3;i<16;i++) {
            when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)).thenReturn(i);
            try {
                mUtil.setDefaultValue();
            }catch (Exception ex){

            }

        }
    }

    /**
     * Method to test setMarketDefaultValues
     */
    @Test
    public void testsetMarketDefaultValues() throws Exception {

        for(int i=0;i<4;i++) {
            setPrivateField("mMarketValue", i);
            mUtil.setMarketDefaultValues();
        }
    }

    /**
     * @brief Method to test setMarketDefaultValues with Vehicle Model DT25.
     */
    @Test
    public void test_setMarketDefaultValues_dT25() throws Exception {
        setVehicleModelToDT25();
        for(int i=0; i<5; i++) {
            setPrivateField("mMarketValue", i);
            mUtil.setMarketDefaultValues();
        }
    }

    /**
     * Method to test setMarketDefaultValues
     */
    @Test
    public void testgetCpuComLightConstantValue() throws Exception {
        Method method = mUtil.getClass().getDeclaredMethod("getCpuComLightConstantValue", int.class, int.class);
        method.setAccessible(true);
        for (int j = 10; j < 3500; j++) {
            if (j == 25) {
                j = 1344;
            } else if (j == 1380) {
                j = 3040;

            }
            method.invoke(mUtil, j, 0);
            method.invoke(mUtil, j, 1);
            method.invoke(mUtil, j, 30);
            if (j == 1374) {
                method.invoke(mUtil, j, 60);
                method.invoke(mUtil, j, 90);

            }
        }
    }

    /**
     * Method to test getCpuComKeysenseConstantValue
     */
    @Test
    public void testGetCpuComKeysenseConstantValue() throws Exception {

        Method method =mUtil.getClass().getDeclaredMethod("getCpuComKeysenseConstantValue",int.class,int.class);
        method.setAccessible(true);

        for(int i=0;i<4;i++) {
            try {
                method.invoke(mUtil, 3282, i);
                method.invoke(mUtil, 3083, i);
            } catch (Exception ex) {
            }
        }
            for(int i=90;i<100;i++){
                try {
                    method.invoke(mUtil, i, 0);

                } catch (Exception ex) {
                }
            }
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(2);

        for(int i=0;i<95;i+=5){
            try {
                method.invoke(mUtil, 94, i);
                if(i==0){i=55;}

            } catch (Exception ex) {
            }
        }
         when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)).thenReturn(3);

        for(int i=0;i<=110;i+=5){
            try {
                method.invoke(mUtil, 94, i);

            } catch (Exception ex) {
            }
        }
    }

    /**
     * Method to test getCpuPamAlertRearConstantValue
     */
    @Test
    public void testGetCpuPamAlertRearConstantValue() throws Exception {

        Method method =mUtil.getClass().getDeclaredMethod("getCpuPamAlertRearConstantValue",int.class,int.class);
        method.setAccessible(true);
        setPrivateField("mContext",mContext);
        ScreenResolution screenResolution= PowerMockito.mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(4);
        for(int i=0;i<4;i++) {
            try {
                method.invoke(mUtil, 212, i);

            } catch (Exception ex) {
            }
        }
    }

    /**
     * Method to test getCpuPamAlertFrontConstantValue
     */
    @Test
    public void testGetCpuPamAlertFrontConstantValue() throws Exception {

        Method method =mUtil.getClass().getDeclaredMethod("getCpuPamAlertFrontConstantValue",int.class,int.class);
        method.setAccessible(true);
        setPrivateField("mContext",mContext);
        ScreenResolution screenResolution= PowerMockito.mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(4);
        for(int i=0;i<4;i++) {
            try {
                method.invoke(mUtil, 211, i);

            } catch (Exception ex) {
            }
        }
    }

    /**
     * Method to test getTrailerName
     */
    @Test
    public void testgetTrailerName() throws Exception {

        for(int j =0;j<6;j++){

            try {
                mUtil.getTrailerName(mContext,j);
            }
            catch (Exception ex){
            }
        }
    }

    /**
     * Method to test saveTrailerNameValueToSharedPref
     */
    @Test
    public void testsaveTrailerNameValueToSharedPref() throws Exception {
        mUtil.saveTrailerNameValueToSharedPref(mContext,"Key",1);

    }
    /**
     * Method to test setOdoUnitChanges
     */
    @Test
    public void testSetOdoUnitChanges() throws Exception {
        mUtil.setOdoUnitChanges(1);

    }
    /**
     * Method to test saveValueToSharedPreference
     */
    @Test
    public void testSaveValueToSharedPreference() throws Exception {
        mUtil.saveValueToSharedPreference(mContext,"Key",1);

    }
    /**
     * Method to test saveValueToSharedPreference_Long
     */
    @Test
    public void testSaveValueToSharedPreference_Long() throws Exception {
        mUtil.saveValueToSharedPreference(mContext,"Key",(long)1.5);

    }

    /**
     * Method to test saveBooleanValueToSharedPreference
     */
    @Test
    public void testSaveBooleanValueToSharedPreference() throws Exception {
        mUtil.saveBooleanValueToSharedPreference(mContext,"Key",true);

    }

    /**
     * Method to test saveTrailerOneValueToSharedPreference
     */
    @Test
    public void testSaveTrailerOneValueToSharedPreference() throws Exception {
        mUtil.saveTrailerOneValueToSharedPreference(mContext,"Key",1);

    }
    /**
     * Method to test saveTrailerTwoValueToSharedPreference
     */
    @Test
    public void testsaveTrailerTwoValueToSharedPreference() throws Exception {
        mUtil.saveTrailerTwoValueToSharedPreference(mContext,"Key",1);

    }
    /**
     * Method to test saveTrailerThreeValueToSharedPreference
     */
    @Test
    public void testSaveTrailerThreeValueToSharedPreference() throws Exception {
        mUtil.saveTrailerThreeValueToSharedPreference(mContext,"Key",1);

    }
    /**
     * Method to test saveTrailerFourValueToSharedPreference
     */
    @Test
    public void testSaveTrailerFourValueToSharedPreference() throws Exception {
        mUtil.saveTrailerFourValueToSharedPreference(mContext,"Key",1);

    }
    /**
     * Method to test saveTrailerCurrentValueToSharedPreference
     */
    @Test
    public void testSaveTrailerCurrentValueToSharedPreference() throws Exception {
        mUtil.saveTrailerCurrentValueToSharedPreference(mContext,"Key",1);

    }
    /**
     * Method to test saveTrailerNameValueToSharedPreference
     */
    @Test
    public void testSaveTrailerNameValueToSharedPreference() throws Exception {
        mUtil.saveTrailerNameValueToSharedPreference(mContext,"Key",1);

    }
    /**
     * Method to test saveLastModeValueToSharedPreference
     */
    @Test
    public void testsaveLastModeValueToSharedPreference() throws Exception {
        mUtil.saveLastModeValueToSharedPreference(mContext,"Key",1);

    }
    /**
     * Method to test getLastModeValueFromSharedPreference
     */
    @Test
    public void testGetLastModeValueFromSharedPreference() throws Exception {
        mUtil.getLastModeValueFromSharedPreference(mContext,"Key");

    }
    /**
     * Method to test getTrailerValueFromSharedPreference
     */
    @Test
    public void testGetTrailerValueFromSharedPreference() throws Exception {
        mUtil.getTrailerValueFromSharedPreference(mContext,"Key");

    }
    /**
     * Method to test getTrailerBrakingValueFromSharedPreference
     */
    @Test
    public void testGetTrailerBrakingValueFromSharedPreference() throws Exception {
        mUtil.getTrailerBrakingValueFromSharedPreference(mContext,"Key");

    }
    /**
     * Method to test saveTrailerBrakingCurrentValueToSharedPreference
     */
    @Test
    public void testSaveTrailerBrakingCurrentValueToSharedPreference() throws Exception {
        mUtil.saveTrailerBrakingCurrentValueToSharedPreference(mContext,"Key",1);

    }
    /**
     * Method to test getBooleanValueFromSharedPreference
     */
    @Test
    public void testgetBooleanValueFromSharedPreference() throws Exception {
        mUtil.getBooleanValueFromSharedPreference(mContext,"Key");

    }

    /**
     * Method to test getValueFromSharedPreference
     */
    @Test
    public void testgetValueFromSharedPreference() throws Exception {
        mUtil.getValueFromSharedPreference(mContext,"Key");

    }

    /**
     * Method to test getLongValueFromSharedPreference
     */
    @Test
    public void testgetLongValueFromSharedPreference() throws Exception {
        mUtil.getLongValueFromSharedPreference(mContext,"Key");

    }
    /**
     * Method to test getLongValueFromSharedPreference
     */
    @Test
    public void testgetLongValueFromSharedPreference_Default() throws Exception {
        mUtil.getLongValueFromSharedPreference(mContext,"Key",1);

    }


    /**
     * @brief Method to test getActualTrailerNameHmiValue
     */
    @Test
    public void test_getActualTrailerNameHmiValue() throws Exception {
        when(mUtil.isDT25()).thenReturn(true);
        when(mUtil.getPropertyValueMap().containsKey(VsmServiceInterfaceConstants
                .Kind.PROXI_VEHICLE_MODEL)).thenReturn(true);
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL))
                .thenReturn(13);
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR))
                .thenReturn(25);
        for (int i = 8; i < 15; i++) {
            mUtil.getActualTrailerNameHmiValue(i);
        }
    }

    /**
     * @brief Method to test getCpuComUnitConstantValue
     */
    @Test
    public void test_getCpuComUnitConstantValue() throws Exception {
        Method method = mUtil.getClass().getDeclaredMethod("getCpuComUnitConstantValue", int.class, int.class);
        method.setAccessible(true);
        for (int j = -1; j < 1500; j++) {
            method.invoke(mUtil, j, 0);
            method.invoke(mUtil, j, 1);
            method.invoke(mUtil, j, 2);
            method.invoke(mUtil, j, 3);
        }
    }

    /**
     * @brief Method to test getCpuComUnitConstantValue with vehicle model DT25.
     */
    @Test
    public void test_getCpuComUnitConstantValue_dT25() throws Exception {
        setVehicleModelToDT25();
        Method method = mUtil.getClass().getDeclaredMethod("getCpuComUnitConstantValue", int.class, int.class);
        method.setAccessible(true);
        HashMap<Integer, Integer> mPropertyValueMap = new HashMap<>();
        mPropertyValueMap.put(2,0);
        mPropertyValueMap.put(914,0);
        Whitebox.setInternalState(mUtil,"mPropertyValueMap",mPropertyValueMap);
        for (int j = -1; j < 1500; j++) {
            method.invoke(mUtil, j, 0);
            method.invoke(mUtil, j, 1);
            method.invoke(mUtil, j, 2);
            method.invoke(mUtil, j, 3);
        }
    }

    /**
     * @brief Method to test isIpcVehicleSetup2Kind
     */
    @Test
    public void test_isIPCVehicleSetup2Kind() throws Exception {
        for (int i = 1489;i < 1540;i++) {
            mUtil.isIpcVehicleSetup2Kind(i);
        }
    }

    /**
     * @brief Method to test getTrailerValueFromSharedPreferenceDT25
     */
    @Test
    public void test_getTrailerValueFromSharedPreferenceDT25() throws Exception {
        mUtil.getTrailerValueFromSharedPreferenceDT25(mContext, "key", 1);

    }
    /**
     * @brief Method to test getOdoUnitChanges
     */
    @Test
    public void test_getOdoUnitChanges() throws Exception {
        when(mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE)).thenReturn(906);

        mUtil.getOdoUnitChanges();
       // when(mUtil.getPropertyValueMap()
              //  .get(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE)).thenReturn(906);

    }
    /**
     * @brief Method to test  getCountry
     */
    @Test
    public void test_getCountry() throws Exception {
        mUtil. getCountry();
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE)).thenReturn(914);


    }
    /**
     * @brief Method to test  getVehicleMarketArea
     */
    @Test
    public void test_getVehicleMarketArea() throws Exception {
        mUtil. getVehicleMarketArea();

    }
    /**
     * @brief Method to test  setPamAlertVolume
     */
    @Test
    public void test_setPamAlertVolume() throws Exception {
        HashMap<Integer, Integer> hashMap= new HashMap<>();
        hashMap.put(942,3);
        Whitebox.setInternalState(mUtil,"mPropertyValueMap",hashMap);
        mUtil.setPamAlertVolume(1,1);

    }
    /**
     * @brief Method to test  setPamAlertVolume_else if
     */
    @Test
    public void test_setPamAlertVolume_else_if() throws Exception {
        HashMap<Integer, Integer> hashMap= new HashMap<>();
        hashMap.put(942,3);
        Whitebox.setInternalState(mUtil,"mPropertyValueMap",hashMap);
        mUtil.setPamAlertVolume(1,0);

    }
    /**
     * @brief Method to test  default
     */
    @Test
    public void test_setPamAlertVolume_default() throws Exception {
        HashMap<Integer, Integer> hashMap= new HashMap<>();
        hashMap.put(942,3);
        Whitebox.setInternalState(mUtil,"mPropertyValueMap",hashMap);
       mUtil.setPamAlertVolume(1,110);

    }
    /**
     * @brief Method to test  elseelse
     */
    @Test
    public void test_setPamAlertVolume_elseelse() throws Exception {
        HashMap<Integer, Integer> hashMap= new HashMap<>();
        hashMap.put(942,4);
        Whitebox.setInternalState(mUtil,"mPropertyValueMap",hashMap);
        mUtil.setPamAlertVolume(1,1);

    }
    /**
     * @brief Method to test  setPamAlertVolume_else if
     */
    @Test
    public void test_setPamAlertVolume_else_else_if() throws Exception {
        HashMap<Integer, Integer> hashMap= new HashMap<>();
        hashMap.put(942,4);
        Whitebox.setInternalState(mUtil,"mPropertyValueMap",hashMap);
        mUtil.setPamAlertVolume(1,0);

    }
    /**
     * @brief Method to test  default
     */
    @Test
    public void test_setPamAlertVolume_else_default() throws Exception {
        HashMap<Integer, Integer> hashMap= new HashMap<>();
        hashMap.put(942,4);
        Whitebox.setInternalState(mUtil,"mPropertyValueMap",hashMap);
        mUtil.setPamAlertVolume(1,110);

    }
    /**
     * @brief Method to test  setPropertyValueMap
     */
    @Test
    public void test_setPropertyValueMap() throws Exception {
        HashMap<Integer, Integer> settingData = new HashMap<>();
        mUtil.setPropertyValueMap(settingData);

    }
    /**
     * @brief Method to test  getCpuComDisplayConstantValue
     */
    @Test
    public void test_getCpuComDisplayConstantValue() throws Exception {
        HashMap<Integer, Integer> mPropertyValueMap = new HashMap<>();
        mPropertyValueMap.put(2,0);
        mPropertyValueMap.put(942,14);
        Whitebox.setInternalState(mUtil,"mPropertyValueMap",mPropertyValueMap);


        Method method = mUtil.getClass().getDeclaredMethod("getCpuComDisplayConstantValue", int.class, int.class);
        method.setAccessible(true);


        method.invoke(mUtil,3175,0);
        method.invoke(mUtil,3175,1);
        method.invoke(mUtil,0,1);


    }
    /**
     * @brief Method to test  getVehicleKeySenseConstantValue
     */
    @Test
    public void test_getVehicleKeySenseConstantValue() throws Exception {
        HashMap<Integer, Integer> mPropertyValueMap = new HashMap<>();
        mPropertyValueMap.put(2,0);
        mPropertyValueMap.put(942,14);
        mPropertyValueMap.put(3058,14);
        mPropertyValueMap.put(3143,2);
        Whitebox.setInternalState(mUtil,"mPropertyValueMap",mPropertyValueMap);


        Method method = mUtil.getClass().getDeclaredMethod("getVehicleKeySenseConstantValue", int.class, byte.class);
        method.setAccessible(true);

        method.invoke(mUtil,94,(byte)1);
        method.invoke(mUtil,94,(byte)2);
        method.invoke(mUtil,94,(byte)3);
        method.invoke(mUtil,94,(byte)4);
        method.invoke(mUtil,94,(byte)5);
        method.invoke(mUtil,94,(byte)6);
        mPropertyValueMap.put(3143,1);

        method.invoke(mUtil,94,(byte)1);
        method.invoke(mUtil,94,(byte)2);
        method.invoke(mUtil,94,(byte)3);
        method.invoke(mUtil,94,(byte)4);
        method.invoke(mUtil,94,(byte)5);
        method.invoke(mUtil,94,(byte)6);




    }


}