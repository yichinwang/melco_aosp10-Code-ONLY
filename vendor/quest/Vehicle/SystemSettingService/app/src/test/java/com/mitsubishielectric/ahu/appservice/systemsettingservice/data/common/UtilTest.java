package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.vsm.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Util.class,})
@PowerMockIgnore("org.mockito.*")
public class UtilTest {

    /**
     * Variable to store  object of Util.
     */
    Util mUtil;

    HashMap<Integer, Integer> mPropertyValueMap = new HashMap<>();

    @Mock
    LogUtility mLogUtility;

    /**
     * @param name           : Name of method to be used reflection
     * @param parameterTypes : Types of parameter in the method
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     * @brief Method for reflection of private method with parameter
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mUtil.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mUtil.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mUtil, value);

    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(LogUtility.class));
        suppress(methodsDeclaredIn(LogUtility.class));
        mUtil = new Util();
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        Util result = new Util();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getVehicleServicePropertyConstant method.
     */
    @Test
    public void test_getVehicleServicePropertyConstant() {
        for(int i = 1;i<=150;i++) {
          for (int j = 1 ;j<150;j++) {
              for (byte k = 1 ;k<8;k++) {
                  mUtil.getVehicleServicePropertyConstant(i, j, k);
              }
          }
        }
    }

    /**
     * @brief Method to test getPropertyValueMap method.
     */
    @Test
    public void test_getPropertyValueMap() {
        HashMap<Integer, Integer> result = mUtil.getPropertyValueMap();
        Assert.assertNotNull(result);
    }


    /**
     * @brief Method to test getVehicleModel method.
     */
    @Test
    public void test_getVehicleModel() {
        mUtil.getVehicleModel();
    }

    /**
     * @brief Method to test setDefaultValue method.
     */
    @Test
    public void test_setDefaultValue() throws Exception {
        int[] vehicle = new int[]{5, 4, 11, 9, 3, 0};
        for (int i : vehicle) {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL, i);
            setPrivateField("mPropertyValueMap", mPropertyValueMap);
            mUtil.setDefaultValue();
        }
    }

    /**
     * @brief Method to test getCanArchitecture method.
     */
        @Test
        public void test_getCanArchitecture() throws Exception {
            int result = mUtil.getCanArchitecture();
            Assert.assertNotNull(result);
        }

    /**
     * @brief Method to test isPNetArchitecture method.
     */
    @Test
    public void test_isPNetArchitecture() throws Exception{
         boolean result = mUtil.isPNetArchitecture();
         Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test featuresMapWithVehicleModels method.
     */
    @Test
    public void test_featuresMapWithVehicleModels() {
        HashMap<Integer, ArrayList<Integer>> result = new HashMap<>();
        result = mUtil.featuresMapWithVehicleModels();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test setDateFormatForPNet method.
     */
    @Test
    public void test_setDateFormatForPNet() {
        for (int i = 0; i < 200; i++) {
            mUtil.setDateFormatForPNet(i);
        }

    }

    /**
     * @brief Method to test setDateFormat method.
     */
    @Test
    public void test_setDateFormat() {
        for (int i = 0; i < 200; i++) {
            mUtil.setDateFormat(i);
        }

    }

    /**
     * @brief Method to test setMarketAreaProxiBasedOnCountryCode method.
     */
    @Test
    public void test_setMarketAreaProxiBasedOnCountryCode() {
        for (int i = 0; i < 200; i++) {
            mUtil.setMarketAreaProxiBasedOnCountryCode(i);
        }

    }

    /**
     * @brief Method to test getVehicleLanguageConstantValue method.
     */
    @Test
    public void test_getVehicleLanguageConstantValue() {
        for (int i = 0; i < 30; i++) {
            for (byte j = 0; j < 30; j++) {
                mUtil.getVehicleLanguageConstantValue(i, j);
            }
        }

    }

    /**
     * @brief Method to test getVehicleLanguageConstantValueFromProfile method.
     */
    @Test
    public void test_getVehicleLanguageConstantValueFromProfile() throws Exception {
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE, 2);
        setPrivateField("mPropertyValueMap", mPropertyValueMap);

        for (byte j = 0; j < 13; j++) {
                mUtil.getVehicleLanguageConstantValueFromProfile(0, j);
            }


    }

    /**
     * @brief Method to test getVehicleServicePropertyConstantForLanguage method.
     */
    @Test
    public void test_getVehicleServicePropertyConstantForLanguage() {
        for (int i = 0; i < 30; i++) {
            for (byte j = 0; j < 10; j++) {
                mUtil.getVehicleServicePropertyConstantForLanguage(i, j);
            }
        }

    }

    /**
     * @brief Method to test getVehicleServicePropertyConstantForLanguageFromProfile method.
     */
    @Test
    public void test_getVehicleServicePropertyConstantForLanguageFromProfile() {
        for (int i = 0; i < 30; i++) {
            for (byte j = 0; j < 10; j++) {
                mUtil.getVehicleServicePropertyConstantForLanguageFromProfile(i, j);
            }
        }

    }

    /**
     * @brief Method to test getCpuComServicePropertyConstant method.
     */
    @Test
    public void test_getCpuComServicePropertyConstant() {

        for (int i = 1; i <= 150; i++) {
            for (int j = 1; j < 150; j++) {
                for (int k = 1; k < 8; k++) {
                    mUtil.getCpuComServicePropertyConstant(i, j, k);
                }
            }
        }
    }


    /**
     * @brief Method to test isTelematicResponse method.
     */
    @Test
    public void test_isTelematicResponse() {

        for (int i = 10; i <= 3550; i++) {
            mUtil.isTelematicResponse(i);
        }
    }

    /**
     * @brief Method to test isCfgRequest method.
     */
    @Test
    public void test_isCfgRequest() {

        for (int i = 10; i <= 3550; i++) {
            mUtil.isCfgRequest(i);
        }
    }

    /**
     * @brief Method to test getPnetToWLLanguageMApping method.
     */
    @Test
    public void test_getPnetToWLLanguageMApping() {

        for (byte i = 0; i <= 20; i++) {
            mUtil.getPnetToWlLanguageMapping(i);
        }
    }


    /**
     * @brief Method to test getDefaultLanguageToPnet method.
     */
    @Test
    public void test_getDefaultLanguageToPnet() {

        for (byte i = 0; i <= 20; i++) {
            mUtil.getDefaultLanguageToPnet(i);
        }
    }

    /**
     * @brief Method to test isCfgSetRequired method.
     */
    @Test
    public void test_isCfgSetRequired() {

        for (byte i = 0; i <= 20; i++) {
            mUtil.isCfgSetRequired(i);
        }
    }

    /**
     * @brief Method to test setPamAlertFrontVolume method.
     */
    @Test
    public void test_setPamAlertFrontVolume() throws Exception {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                setPrivateMethod("setPamAlertFrontVolume", int.class, int.class).invoke(mUtil,
                        i, j);
            }
        }
    }

    /**
     * @brief Method to test setPamAlertRearVolume method.
     */
    @Test
    public void test_setPamAlertRearVolume() throws Exception {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                setPrivateMethod("setPamAlertRearVolume", int.class, int.class).invoke(mUtil,
                        i, j);
            }
        }
    }

    /**
     * @brief Method to test getActualValue method.
     */
    @Test
    public void test_getActualValue() {
        int[] settingId={SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                VsmServiceInterfaceConstants.Kind.TIME_CONVERSION,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME};
        for (int i : settingId) {
            mUtil.getActualValue(i,1);
        }
    }

    /**
     * @brief Method to test getGeoLocationConstantValue method.
     */
    @Test
    public void test_getGeoLocationConstantValue() throws Exception {
        setPrivateMethod("getGeoLocationConstantValue", int.class, int.class).invoke(mUtil,
                150, 0);
        setPrivateMethod("getGeoLocationConstantValue", int.class, int.class).invoke(mUtil,
                150, 1);

    }

    /**
     * @brief Method to test getKeySenseConstantValue method.
     */
    @Test
    public void test_getKeySenseConstantValue() throws Exception {
        for (int i = 3059; i <= 3090; i++) {
            for (byte j = 0; j < 4; j++) {
                setPrivateMethod("getKeySenseConstantValue", int.class, byte.class).invoke(mUtil,
                        i, j);
            }
        }

    }

    /**
     * @brief Method to test getVehicleLightConstantValue method.
     */
    @Test
    public void test_getVehicleLightConstantValue() throws Exception {
        for (int i = 10; i <= 17; i++) {
            for (byte j = 0; j < 16; j++) {
                setPrivateMethod("getVehicleLightConstantValue", int.class, byte.class).invoke(mUtil,
                        i, j);
            }
        }

    }

    /**
     * @brief Method to test getVehicleUnitConstantValue method.
     */
    @Test
    public void test_getVehicleUnitConstantValue() throws Exception {
        for (int i = 2; i <= 8; i++) {
            for (byte j = 0; j < 4; j++) {
                setPrivateMethod("getVehicleUnitConstantValue", int.class, byte.class).invoke(mUtil,
                        i, j);
            }
        }
    }

    /**
     * @brief Method to test setDefaultTimeFormatValue method.
     */
    @Test
    public void test_setDefaultTimeFormatValue() throws Exception {
        mPropertyValueMap.put(914, 1);
        setPrivateField("mPropertyValueMap", mPropertyValueMap);
        mUtil.setDefaultTimeFormatValue();
    }

    /**
     * @brief Method to test getVehicleMirrorsConstantValue method.
     */
    @Test
    public void test_getVehicleMirrorsConstantValue() throws Exception {
        for (byte j = 0; j < 4; j++) {
            setPrivateMethod("getVehicleMirrorsConstantValue", int.class, byte.class).invoke(mUtil,
                    25, j);
        }

    }

    /**
     * @brief Method to test getVehicleDoorConstantValue method.
     */
    @Test
    public void test_getVehicleDoorConstantValue() throws Exception {

        for (int i = 30; i <= 36; i++) {
            for (byte j = 0; j < 4; j++) {
                setPrivateMethod("getVehicleDoorConstantValue", int.class, byte.class).invoke(mUtil,
                        i, j);
            }
        }


    }

    /**
     * @brief Method to test getVehicleSafetyConstantValue method.
     */
    @Test
    public void test_getVehicleSafetyConstantValue() throws Exception {
        int[] settingId = new int[]{68, 161, 69, 71, 210, 3095, 211, 212, 70, 72, 162};
        for (int va : settingId) {
            for (byte j = 0; j < 4; j++) {
                setPrivateMethod("getVehicleSafetyConstantValue", int.class, byte.class).invoke(mUtil, va,
                        j);
            }
        }


    }

    /**
     * @brief Method to test getClockAndDateConstantValue method.
     */
    @Test
    public void test_getClockAndDateConstantValue() throws Exception {
        for (byte j = 0; j < 2; j++) {
            setPrivateMethod("getClockAndDateConstantValue", int.class, byte.class).invoke(mUtil,
                    160, j);
        }

    }

    /**
     * @brief Method to test getFuelSaverConstantValue method.
     */
    @Test
    public void test_getFuelSaverConstantValue() throws Exception {
        for (byte j = 0; j < 2; j++) {
            setPrivateMethod("getFuelSaverConstantValue", int.class, byte.class).invoke(mUtil,
                    160, j);
        }

    }

    /**
     * @brief Method to test getDisplayConstantValue method.
     */
    @Test
    public void test_getDisplayConstantValue() throws Exception {
        for (byte j = 0; j < 4; j++) {
            setPrivateMethod("getDisplayConstantValue", int.class, byte.class).invoke(mUtil,
                    1206, j);
        }

    }

    /**
     * @brief Method to test getCpuComLightConstantValue method.
     */
    @Test
    public void test_getCpuComLightConstantValue() throws Exception {
        int[] settingIds = new int[]{SysInterfaceConstant.Kind.LIGHT_CORNERING_LIGHTS,
                SysInterfaceConstant.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                SysInterfaceConstant.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                SysInterfaceConstant.Kind.LIGHT_GREETING_LIGHTS,
                SysInterfaceConstant.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                SysInterfaceConstant.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                SysInterfaceConstant.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING, -1
        };
        for (int i : settingIds) {
            for (int j = 0; j < 17; j++) {
                setPrivateMethod("getCpuComLightConstantValue", int.class, int.class).invoke(mUtil,
                        i, j);
            }
        }
    }

    /**
     * @brief Method to test getCpuComKeySenseConstantValue method.
     */
    @Test
    public void test_getCpuComKeySenseConstantValue() throws Exception {
       int[] settingIds = new int[]{SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE,
               SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
               SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
               SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,-1
       };
        for (int i : settingIds) {
            for (int j = 0; j < 4; j++) {
                setPrivateMethod("getCpuComKeySenseConstantValue", int.class, int.class).invoke(mUtil,
                        i, j);
            }
        }

    }

    /**
     * @brief Method to test getCpuComUnitConstantValue method.
     */
    @Test
    public void test_getCpuComUnitConstantValue() throws Exception {
        for (int i = 2; i <= 7; i++) {
            for (int j = 0; j < 4; j++) {
                setPrivateMethod("getCpuComUnitConstantValue", int.class, int.class).invoke(mUtil,
                        i, j);
            }
        }

    }

    /**
     * @brief Method to test getCpuComMirrorConstantValue method.
     */
    @Test
    public void test_getCpuComMirrorConstantValue() throws Exception {

        for (int j = 0; j < 2; j++) {
            setPrivateMethod("getCpuComMirrorConstantValue", int.class, int.class).invoke(mUtil,
                    25, j);

        }
        setPrivateMethod("getCpuComMirrorConstantValue", int.class, int.class).invoke(mUtil,
                0, 1);

    }

    /**
     * @brief Method to test getCpuComDoorConstantValue method.
     */
    @Test
    public void test_getCpuComDoorConstantValue() throws Exception {
        for (int i = 30; i <= 37; i++) {
            for (int j = 0; j < 4; j++) {
                setPrivateMethod("getCpuComDoorConstantValue", int.class, int.class).invoke(mUtil,
                        i, j);
            }
        }
    }

    /**
     * @brief Method to test getCpuComSafetyConstantValue method.
     */
    @Test
    public void test_getCpuComSafetyConstantValue() throws Exception {

        int[] settingIds = new int[]{SysInterfaceConstant.Kind.SAFETY_SIDE_DISTANCE_WARNING,
                SysInterfaceConstant.Kind.SDW_SETTING,
                SysInterfaceConstant.Kind.SAFETY_BLIND_SPOT_ALERT,
                SysInterfaceConstant.Kind.SAFETY_LANE_SENSE_WARNING,
                SysInterfaceConstant.Kind.SAFETY_LANE_SENSE_STRENGTH,
                SysInterfaceConstant.Kind.PAM_ALERT_MODE,
                SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                SysInterfaceConstant.Kind.PAM_ALERT_FRONT_VOLUME,
                SysInterfaceConstant.Kind.PAM_ALERT_REAR_VOLUME,
                SysInterfaceConstant.Kind.SAFETY_CHIME_VOLUME,
                SysInterfaceConstant.Kind.SDW_CHIME_VOLUME, -1
        };
        for (int i : settingIds) {
            for (int j = 0; j < 4; j++) {
                setPrivateMethod("getCpuComSafetyConstantValue", int.class, int.class).invoke(mUtil,
                        i, j);
            }
        }

    }


    /**
     * @brief Method to test getCpuComTimeAndDateValue method.
     */
    @Test
    public void test_getCpuComTimeAndDateValue() throws Exception {
        for (int i = 160; i < 162; i++) {
            for (int j = 0; j < 3; j++) {
                setPrivateMethod("getCpuComTimeAndDateValue", int.class, int.class).invoke(mUtil,
                        i, j);
            }
        }

    }

    /**
     * @brief Method to test getCpuComDisplayValue method.
     */
    @Test
    public void test_getCpuComDisplayValue() throws Exception {
        for (int i = 1206; i < 1208; i++) {
            for (int j = 0; j < 3; j++) {
                setPrivateMethod("getCpuComDisplayValue", int.class, int.class).invoke(mUtil,
                        i, j);
            }
        }

    }

    /**
     * @brief Method to test getCpuComGeolocationValue method.
     */
    @Test
    public void test_getCpuComGeolocationValue() throws Exception {
        for (int j = 0; j < 3; j++) {
            setPrivateMethod("getCpuComGeolocationValue", int.class, int.class).invoke(mUtil,
                    150, j);
            setPrivateMethod("getCpuComGeolocationValue", int.class, int.class).invoke(mUtil,
                    0, j);
        }

    }

    /**
     * @brief Method to test getCpuComPhoneRepetitionValue method.
     */
    @Test
    public void test_getCpuComPhoneRepetitionValue() throws Exception {
        for (int j = 0; j < 3; j++) {
            setPrivateMethod("getCpuComPhoneRepetitionValue", int.class, int.class).invoke(mUtil,
                    171, j);
            setPrivateMethod("getCpuComPhoneRepetitionValue", int.class, int.class).invoke(mUtil,
                    0, j);
        }

    }

    /**
     * @brief Method to test getCpuComFuelSaverValue method.
     */
    @Test
    public void test_getCpuComFuelSaverValue() throws Exception {
        for (int j = 0; j < 2; j++) {
            setPrivateMethod("getCpuComFuelSaverValue", int.class, int.class).invoke(mUtil,
                    160, j);
            setPrivateMethod("getCpuComFuelSaverValue", int.class, int.class).invoke(mUtil,
                    0, j);
        }
    }


    /**
     * @brief Method to test getCpuComNavRepetitionValue method.
     */
    @Test
    public void test_getCpuComNavRepetitionValue() throws Exception {
        for (int j = 0; j < 3; j++) {
            setPrivateMethod("getCpuComNavRepetitionValue", int.class, int.class).invoke(mUtil,
                    1339, j);
            setPrivateMethod("getCpuComNavRepetitionValue", int.class, int.class).invoke(mUtil,
                    0, j);
        }

    }

    /**
     * @brief Method to test updateCountryCode method.
     */
    @Test
    public void test_updateCountryCode() throws Exception {
        mUtil.updateCountryCode(0);

    }

    /**
     * @brief Method to test isProfileSettingsFromCloud method.
     */
    @Test
    public void test_isProfileSettingsFromCloud() throws Exception {
        mUtil.isProfileSettingsFromCloud(100);

    }

    /**
     * @brief Method to test setPamAlertVolume method.
     */
    @Test
    public void test_setPamAlertVolume() throws Exception {
        int[] isPnet = new int[]{3, 1};
        for (int i : isPnet) {
            mPropertyValueMap.put(3074, i);
            setPrivateField("mPropertyValueMap", mPropertyValueMap);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL, 3);
            setPrivateField("mPropertyValueMap", mPropertyValueMap);
            for (int k = 0; k < 3; k++) {
                setPrivateMethod("setPamAlertVolume", int.class, int.class).invoke(mUtil,
                        1, k);
            }

        }
    }




    @Test
    public void testGetCpuComServicePropertyConstant_Display() throws Exception {

        byte returnValue = mUtil.getCpuComServicePropertyConstant(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                , VsmServiceConstants.INITIAL_VALUE_ONE, VsmServiceInterfaceConstants.Kind.DISPLAY);
        Assert.assertEquals(CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL, returnValue);
    }

    @Test
    public void testGetCpuComServicePropertyConstant_KeySense() throws Exception {

        byte returnValue = mUtil.getCpuComServicePropertyConstant(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                , VsmServiceConstants.INITIAL_VALUE_ONE, VsmServiceInterfaceConstants.Kind.KEY_SENSE);
        Assert.assertEquals(CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL, returnValue);
    }


    @Test
    public void testGetCpuComServicePropertyConstant_Mirrors() throws Exception {

        byte returnValue = mUtil.getCpuComServicePropertyConstant(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                , VsmServiceConstants.INITIAL_VALUE_ONE, VsmServiceInterfaceConstants.Kind.MIRRORS);
        Assert.assertEquals(CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL, returnValue);
    }


    @Test
    public void testGetCpuComServicePropertyConstant_Doors_Locks() throws Exception {

        byte returnValue = mUtil.getCpuComServicePropertyConstant(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                , VsmServiceConstants.INITIAL_VALUE_ONE, VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK);
        Assert.assertEquals(CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL, returnValue);
    }


    @Test
    public void testGetCpuComServicePropertyConstant_Safety_Assistance() throws Exception {

        byte returnValue = mUtil.getCpuComServicePropertyConstant(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                , VsmServiceConstants.INITIAL_VALUE_ONE, VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE);
        Assert.assertEquals(CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL, returnValue);
    }


    @Test
    public void testGetCpuComServicePropertyConstant_Language() throws Exception {

        byte returnValue = mUtil.getCpuComServicePropertyConstant(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                , VsmServiceConstants.INITIAL_VALUE_ONE, VsmServiceInterfaceConstants.Kind.LANGUAGE);
        Assert.assertEquals(CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL, returnValue);
    }


    @Test
    public void testGetCpuComServicePropertyConstant_Clock_Date() throws Exception {

        byte returnValue = mUtil.getCpuComServicePropertyConstant(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                , VsmServiceConstants.INITIAL_VALUE_ONE, VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE);
        Assert.assertEquals(CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL, returnValue);
    }


    @Test
    public void testGetCpuComServicePropertyConstant_Geo_Location() throws Exception {

        byte returnValue = mUtil.getCpuComServicePropertyConstant(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                , VsmServiceConstants.INITIAL_VALUE_ONE, VsmServiceInterfaceConstants.Kind.GEOLOCATION);
        Assert.assertEquals(CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL, returnValue);
    }

    /**
     * @brief Method to test getVehicleSafetyConstantValue method.
     */
    @Test
    public void test_getVehicleLanguageConstantValueForConnectedProfile() throws Exception {
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE, 2);
        setPrivateField("mPropertyValueMap", mPropertyValueMap);
        for (byte i = -1; i < 21; i++) {
            mUtil.getVehicleLanguageConstantValueForConnectedProfile(2, i);
        }
    }


    /**
     * @brief Method to test getVehicleSafetyConstantValue method.
     */
    @Test
    public void test_getCpuComLanguageConstantValue() throws Exception {

        for (int i = 1500; i < 1530; i++) {
            setPrivateMethod("getCpuComLanguageConstantValue", int.class).invoke(mUtil,
                    i);
        }
    }

    /**
     * @brief Method to test ByteArrayToHex method.
     */
    @Test
    public void test_byteArrayToHex(){
        byte[] raw = new byte[0];
         mUtil.byteArrayToHex(raw);
    }

    /**
     * @brief Method to test getModelYear method.
     */
    @Test
    public void test_getModelyear(){
        mUtil.getModelYear();
    }

    /**
     * @brief Method to test ByteArrayToHex method.
     */
    @Test
    public void test_isIsDefualtYearSet(){
        Util.isIsDefualtYearSet();
    }


}
