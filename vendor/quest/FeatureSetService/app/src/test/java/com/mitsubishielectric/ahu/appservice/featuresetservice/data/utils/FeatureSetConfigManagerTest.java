/**
 * @file FeatureSetConfigManagerTest.java
 * @brief Test class interacts with VehicleConfigManager Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.DataType;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureProvider;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.FeatureData;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSetServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


/**
 * @brief Test class to mock and test FeatureSetConfigManager Service.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        FeatureSetConfigManager.class,
        VehicleConfigManager.class,
        FeatureSetUtils.class,
        FeatureData.class,
        FeatureSet.class,
        ExtSrvManager.class,
        VCByte.class,
        FeatureProvider.class})
public class FeatureSetConfigManagerTest {

    /**
     * Instance of Feature set config manager
     */
    @Mock
    FeatureSetConfigManager featureSetConfigManager;

    /**
     * Instance of Feature set Utils
     */
    @Mock
    FeatureSetUtils mFeatureSetUtils;

    /**
     * Instance of vehicle config manager
     */
    @Mock
    VehicleConfigManager vehicleConfigManager;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of VCString
     */
    VCString vcString;

    /**
     * Instance of ConfigInitializeCallback
     */
    @Mock
    IConfigInitializeCallback iConfigInitializeCallback;

    /**
     * Instance of FeatureData model class
     */
    @Mock
    FeatureData mFeatureData;

    /**
     * Instance of VCBYTE
     */
    @Mock
    VCByte vcByte;

    /**
     * Instance of IBinder
     */
    @Mock
    IBinder iBinder;

    /**
     * Instance of External Serveice Manager
     */
    ExtSrvManager extSrvManager;

    @Mock
    private Map<String, Integer> mLofcMap = new HashMap<>();

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID)).thenReturn(mLogUtility);

        PowerMockito.mockStatic(VehicleConfigManager.class);
        Mockito.when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);

        mFeatureSetUtils = mock(FeatureSetUtils.class);
        PowerMockito.mockStatic(FeatureSetUtils.class);
        when(FeatureSetUtils.getInstance(vehicleConfigManager)).thenReturn(mFeatureSetUtils);

        PowerMockito.mock(FeatureData.class);

        extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);

        vcByte = mock(VCByte.class);
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        featureSetConfigManager = FeatureSetConfigManager.getInstance();
    }

    /**
     * @brief Method to test the config manager instance.
     */
    @Test
    public void testGetInstance() throws Exception {
        FeatureSetConfigManager result = FeatureSetConfigManager.getInstance();
        Assert.assertEquals(featureSetConfigManager, result);
    }

    /**
     * @brief Method to test initialization.
     */
    @Test
    public void testInit() throws Exception {
        when(extSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(iBinder);
        // featureSetConfigManager.init(iConfigInitializeCallback);
    }

    /**
     * @brief Method to test the vehicle configuration.
     */
    @Test
    public void testGetVehicleConfiguration() throws Exception {

        String vehicleModel = "Toro";

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getVehicleModel()).thenReturn(vehicleModel);

        setPrivateField("mVehicleConfigManager", vehicleConfigManager);
        when(mFeatureData.getProxi()).thenReturn("PROXI_BRAND_CONFIGURATION_2");
        when(vehicleConfigManager.getByte(mFeatureData.getProxi(), vcByte)).thenReturn(0);
        // featureSetConfigManager.getVehicleConfiguration();

    }

    /**
     * @brief Method to test the vehicle configuration.
     */
    @Test
    public void testGetVehicleConfigurationWithFeatureId() throws Exception {

        String vehicleModel = "Toro";

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getVehicleModel()).thenReturn(vehicleModel);

        setPrivateField("mVehicleConfigManager", vehicleConfigManager);
        when(mFeatureData.getProxi()).thenReturn("PROXI_BRAND_CONFIGURATION_2");
        when(vehicleConfigManager.getByte(mFeatureData.getProxi(), vcByte)).thenReturn(0);
        ArrayList<FeatureData> data = new ArrayList<FeatureData>();


        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_APPMANAGER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PROJECTION_APPLE_CARPLAY.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.INT.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AUDIO_SETTINGS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.INT.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId(),
                Constants.VehicleProxy.REAR_CAMERA, 0, false, DataType.INT.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_FOTA.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT.getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_PHONE_SETTINGS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_FM_RADIO.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_CONTEXTUAL_THEME.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_3RD_ROW_HEADREST_FOLD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_OFF_ROAD_PAGES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));


        //   when(FeatureProvider.getConfiguredFeatureList()).thenReturn(data);

        //featureSetConfigManager.getVehicleConfiguration(0x00010001);

    }

    /**
     * Method to test getStatus Functionality for brand Configuration Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus() throws Exception {
        when(mFeatureData.getProxi()).thenReturn("PROXI_BRAND_CONFIGURATION_2");
        when(mFeatureData.getId()).thenReturn(0x00060001);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.BrandConfiguration.LANCIA,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }


    /**
     * Method to test getStatus Functionality for FEATURE_VEHICLE_OFF_ROAD_PAGES
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_FEATURE_VEHICLE_OFF_ROAD_PAGES() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_OFF_ROAD_PAGES.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for FEATURE_PHONE_SETTINGS
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_FEATURE_PHONE_SETTINGS() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_PHONE_SETTINGS.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.RENEGADE);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for FEATURE_MEDIA_FM_RADIO
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_FEATURE_MEDIA_FM_RADIO() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_MEDIA_FM_RADIO.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DUCATO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for LOFC status
     *
     * @throws Exception
     */
    @Test
    public void test_getLofcStatus() throws Exception {
        setPrivateField("mLofcMap", mLofcMap);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mLofcMap.containsKey(Constants.REGION_CHINA)).thenReturn(true);
        when(mLofcMap.get(Constants.REGION_CHINA)).thenReturn(1);
        when(mLofcMap.containsKey(Constants.EOL_RESET)).thenReturn(true);
        when(mLofcMap.get(Constants.EOL_RESET)).thenReturn(1);
        when(mFeatureSetUtils.getVehicleModel()).thenReturn(Constants.VehicleModel.ARGOX);
        boolean getStatus = featureSetConfigManager.getLofcStatus();
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for FEATURE_SYSTEM_CONTEXTUAL_THEME
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_FEATURE_SYSTEM_CONTEXTUAL_THEME() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_SYSTEM_CONTEXTUAL_THEME.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DUCATO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for FEATURE_VEHICLE_3RD_ROW_HEADREST_FOLD
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_FEATURE_VEHICLE_3RD_ROW_HEADREST_FOLD() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_3RD_ROW_HEADREST_FOLD.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for Aux Presence Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_AuxPresence() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUX_PRESENCE);
        when(mFeatureData.getId()).thenReturn(0x00060001);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_EASY_ENTRY_MENU() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.EASY_ENTRY_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for HILL_START_MENU_PRESENCE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_HILL_START_MENU_PRESENCE() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HILL_START_MENU_PRESENCE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for CAN_NODE_90 Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_CAN_NODE_90() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_90);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for GEAR_BOX_PADDLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_GEAR_BOX_PADDLE() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.GEAR_BOX_PADDLE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for CAN_NODE_69 Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_CAN_NODE_69() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_69);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for STEERING_CUSTOMER_SETTINGS Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_STEERING_CUSTOMER_SETTINGS() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.STEERING_CUSTOMER_SETTINGS);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for CAN_NODE_27 Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_CAN_NODE_27() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_27);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for SELECTABLE_TIRE_FILL_ALERT Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_SELECTABLE_TIRE_FILL_ALERT() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SELECTABLE_TIRE_FILL_ALERT);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for READY_TO_DRIVE_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_READY_TO_DRIVE_MENU() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.READY_TO_DRIVE_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for CAN_NODE_79 Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_CAN_NODE_79() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_79);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for GLOBAL_WINDOW_DOWN Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_GLOBAL_WINDOW_DOWN() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.GLOBAL_WINDOW_DOWN);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for USB Presence Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_USBPresence() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.USB_PRESENCE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Rear Camera Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_RearCamera() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.REAR_CAMERA);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for MAX_AC Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_MAX_AC() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_VALUE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.F500BEV);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for FEATURE_VEHICLE_RACE_OPTIONS Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_FEATURE_VEHICLE_RACE_OPTIONS() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.F500BEV);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for BLUETOOTH Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_BLUETOOTH() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TOROMCA);
        Assert.assertEquals(true, getStatus);
    }


    /**
     * Method to test getStatus Functionality for SDARS Presence Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_SDARSPresence() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SDARS_PRESENCE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for DAB Presence Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_DABPresence() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DAB_PRESENCE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for SD_PRESENCE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_SD_PRESENCE() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SD_PRESENCE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for FM2 Presence Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_FM2Presence() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FM2_PRESENCE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Heated Seat Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_HeatedSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Cooled Seat Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_CooledSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Heated Steering wheel Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_Heated_Steering() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Nav Presence Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_NavPresence() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.NAV_PRESENCE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Default true Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_DefaultTrue() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Default true Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_DefaultFalse() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Fuel Type Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_FuelType() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FUEL_TYPE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Climate Type Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_ClimateType() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CLIMATE_TYPE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Clima Zone Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_ClimaZone() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CLIMA_ZONE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Default value Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_DefaultValue() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_VALUE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_FRONT_DEFROST.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.UNKNOWN);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Autonomy Level Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_AutonomyLevel() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTONOMY_LEVEL);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.AutonomyLevel.LEVEL_2,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EPB Maintanance Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_EPB() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.EPB_MAINTENANCE_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.AutonomyLevel.LEVEL_2,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Cornering Light Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_CorneringLight() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CORNERING_LIGHT);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DUCATO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Cornering Light Vehicle Proxy FOR DT25
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_CorneringLight_dt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CORNERING_LIGHT);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Greeting Light Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_GreetingLight() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.GREETING_LIGHTS_MENU);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Side Distance Warning Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_SideDistance() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SIDE_DISTANCE_WARNING);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.UNKNOWN);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Rain Sensor Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_RainSensor() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.RAIN_SENSOR);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Auto Close Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_AutoClose() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTO_CLOSE_MENU);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Auto Close Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_ODOUnit() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.ODO_UNITS_CHANGE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(false, getStatus
        );
    }

    /**
     * Method to test getStatus Functionality for ExternalTemperature Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_ExternalTemperature() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for TyrePressure Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_TyrePressure() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.TYRE_PRESSURE_UNIT_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.F500BEV);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for SRT Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_SRT() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SRT);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for DRL Menu enable Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_DRL() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DRL_MENU_ENABLE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.UNKNOWN);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Twilight Sensor Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_TwilightSensor() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.TWILIGHT_SENSOR);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.UNKNOWN);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for HeadLampDelay Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_HeadLampDelay() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEADLAMP_DELAY_FEATURE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Blind Spot Monitoring Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_BlindSpotMonitoring() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BLIND_SPOT_MONITORING);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Passive Entry Menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_PassiveEntryMenu() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.PASSIVE_ENTRY_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Remote Door Unlock menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_RemoteDoorUnlock() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.REMOTE_DOOR_UNLOCK_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Sound horn Remote Start menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_SoundHorn() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SOUND_HORN_REMOTE_START_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Horn Chrip menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_HornChripMenu() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HORN_CHIRP_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.UNKNOWN);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Auto Door Unlock menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_AutoDoorUnlock() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTO_DOOR_UNLOCK_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Flash light with lock menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_FlashLight() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FLASH_LIGHT_WITH_LOCK_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for AhBM Feature menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_AHBM() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AHBM_FEATURE_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for AMBIENT_LIGHTING_FUNCTION Feature menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_AmbientLightingFunction() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AMBIENT_LIGHTING_FUNCTION);
        when(mFeatureSetUtils.readConfig(anyString())).thenReturn(0);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for FORWARD_COLLISION_MITIGATION Feature menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_ForwardCollisionMitigation() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FORWARD_COLLISION_MITIGATION);
        when(mFeatureData.getId()).thenReturn(0x0060051);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.RENEGADE);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for AUTO_PARK_BRAKE_MENU Feature menu  Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetStatus_AutoParkBrakeMenu() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTO_PARK_BRAKE_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.RENEGADE);
        Assert.assertEquals(true, getStatus);
    }


    /**
     * Method to test getIntegervalue functionaity
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());
        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.ABSENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(0, getIntegerValue);
    }


    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat with Front Seat
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REMOTE_START)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_AND_REAR_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.HeatedSeatLevel.LEVEL_2, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat with Front Seat - Level2 Case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat_Present() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REMOTE_START)).thenReturn(1);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.HeatedSeatLevel.LEVEL_3, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat with Front Seat - Default Case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat_FrontSeatDefault() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REMOTE_START)).thenReturn(2);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat with Front Seat - Default Case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat_NotFrontSeatDefault() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REMOTE_START)).thenReturn(2);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, 4,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat with Front Seat - Case level1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat_L1() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REMOTE_START)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_1, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat with Front Seat - Case level2
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat_FrontSeat_L2() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_SEAT_LEVELS)).thenReturn(1);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_2, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat with Front Seat - Case level3
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat_FrontSeat_L3() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_SEAT_LEVELS)).thenReturn(2);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_3, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat with Front Seat - Case level4
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat_FrontSeat_L1() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_SEAT_LEVELS)).thenReturn(3);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_AND_REAR_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_1, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat with Front Seat - Case No Front Seat
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat_Absent() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_SEAT_LEVELS)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.ABSENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.ABSENT, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Seat - Other Feature Id case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSeat_DifferentFeature() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.ABSENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Heated Seat with No Front Seat case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HeatedSeats() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        int getIntegerValue_500BEV_NotFrontSeat = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.NOT_USED,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(0, getIntegerValue_500BEV_NotFrontSeat);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Heated Seat with No Front Seat case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HeatedSeats_NotFrontSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        int getIntegerValue_500BEV_NotFrontSeat = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.NOT_USED,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(0, getIntegerValue_500BEV_NotFrontSeat);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Heated Seat with Front Seat case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HeatedSeats_FrontSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        int getIntegerValue_500BEV_FrontSeat = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.FRONT_AND_REAR_SEATS,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(1, getIntegerValue_500BEV_FrontSeat);
    }


    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Heated Seat - Other Feature Id case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HeatedSeat_DifferentFeature() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.ABSENT,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Heated Seat with No Front Seat case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_HeatedSeats() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        int getIntegerValue_Compass_Driver_Comfort = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.ABSENT,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(0, getIntegerValue_Compass_Driver_Comfort);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Heated Seat with Front Seat case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_HeatedSeats_FrontSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(Constants.HeatedSeatLevel.LEVEL_2, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Heated Seat with No Front Seat case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_HeatedSeats_NotUsed() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.NOT_USED,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Heated Seat with No Front Seat case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_HeatedSeats_Absent() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.ABSENT,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Heated Seat with  Front Seat Level2 case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_HeatedSeats_FrontSeat_L2() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_2, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Renegade & Heated Seat with Front Seat case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_RENEGADE_HeatedSeats_FrontSeats() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.RENEGADE);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Renegade & Heated Seat with Front Seat case Default
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_RENEGADE_HeatedSeats() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.RENEGADE);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - DUCATO & Heated Seat with Front Seat case Default
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_DUCATO_HeatedSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.DUCATO);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Cooled Seat with Front Seat case Level1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_CooledSeat_FrontSeat_L1() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_SEAT_LEVELS)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_1, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Cooled Seat with  No Front Seat
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_CooledSeat_NotFrontSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_SEAT_LEVELS)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.ABSENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.ABSENT, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Cooled Seat with Front Seat case Level2
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_CooledSeat_FrontSeat_L2() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_SEAT_LEVELS)).thenReturn(1);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_2, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Cooled Seat with Front Seat case Level3
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_CooledSeat_FrontSeat_L3() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_SEAT_LEVELS)).thenReturn(2);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_3, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Cooled Seat with Front Seat case Level1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_CooledSeat_FrontSeat_L1() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_SEAT_LEVELS)).thenReturn(3);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.HeatedSeats.FRONT_SEATS,
                Constants.VehicleModel.WL);

        Assert.assertEquals(0, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Cooled Seat with  No Front Seat case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_CooledSeat_NotFrontSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CooledSeats.NOT_USED,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.ABSENT, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Cooled Seat with Front Seat case Level2
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_CooledSeat_Compass_Front_Seat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CooledSeats.FRONT_SEATS,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_2, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - TIPO & Cooled Seat with Front Seat case Absent
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TOROMCA_CooledSeat() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CooledSeats.FRONT_SEATS,
                Constants.VehicleModel.TIPO);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSeatLevel.ABSENT, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Sterring Wheel  with Feature Availability - Present case Level2
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSterring_Present_L1() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_STEERING_WHEEL_LEVELS)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Sterring Wheel Seat with Feature Availability - Absent
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSterring_Absent() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_STEERING_WHEEL_LEVELS)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.FeatureAvailability.ABSENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSteeringWheelLevel.ABSENT, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Sterring Wheel with Feature Availability - Present case Level1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HeatedSterring_Present_L2() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_STEERING_WHEEL_LEVELS)).thenReturn(1);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Heated Sterring Wheel with Feature Availability - Present Case Level3
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_HeatedSterring_Present_L3() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_STEERING_WHEEL_LEVELS)).thenReturn(2);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_3, getIntegerValue);
    }

    @Test
    public void test_getIntegerValue_HeatedSterring_Present_Default() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HEATED_STEERING_WHEEL_LEVELS)).thenReturn(-1);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Heated Sterring Wheel Seat with Feature Availability - Absent
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_HeatedSterring_Absent() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.FeatureAvailability.ABSENT,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSteeringWheelLevel.ABSENT, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Heated Sterring Wheel Seat with Feature Availability - Present Level1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_HeatedSterring_Present() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - TIPO & Not used Heated Sterring Wheel Seat with Feature Availability - Present
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TIPO_HeatedSterring() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);

        Assert.assertEquals(Constants.HeatedSteeringWheelLevel.NOT_USED, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Forward Facing Camera - Feature Availability - Absent
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_ForwardFacingCamera_Absent() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FORWARD_FACING_CAMERA);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTOSHOW_OFF_ROAD_FEATURES.getFeatureId());


        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.FeatureAvailability.ABSENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.ForwardFacingCamera.NOT_USED, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Forward Facing Camera - Feature Availability - Present - Level1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_ForwardFacingCamera_Present_L1() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FORWARD_FACING_CAMERA);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTOSHOW_OFF_ROAD_FEATURES.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.OFF_ROAD_PAGES)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.ForwardFacingCamera.LEVEL_1, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - TIPO & Forward Facing Camera - Feature Availability - Not Used
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TIPO_ForwardFacingCamera() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FORWARD_FACING_CAMERA);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.TIPO);

        Assert.assertEquals(Constants.ForwardFacingCamera.NOT_USED, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Forward Facing Camera - Feature Availability - Present Level2
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_ForwardFacingCamera_Present() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FORWARD_FACING_CAMERA);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_AUTOSHOW_OFF_ROAD_FEATURES.getFeatureId());

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.OFF_ROAD_PAGES)).thenReturn(1);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.ForwardFacingCamera.LEVEL_2, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - ToroMCA & Brand Configuration2 - Trip Availability - Invalid
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TOROMCA_BrandConfiguration() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BRAND_CONFIGURATION_2);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(3);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(1);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.JEEP,
                Constants.VehicleModel.TOROMCA);

        Assert.assertEquals(Constants.TripAvailability.INVALID, getIntegerValue);
    }


    /**
     * Method to test getIntegerValue functionality with Vehicle Model - ToroMCA & Brand Configuration2 - Fuel Type - CNG
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TOROMCA_BrandConfiguration_CNG() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BRAND_CONFIGURATION_2);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(3);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(1);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.LANCIA,
                Constants.VehicleModel.TOROMCA);

        Assert.assertEquals(Constants.TripAvailability.PARTICULAR_LAYOUT, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - ToroMCA & Brand Configuration2 - Fuel Type - Not CNG
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TOROMCA_BrandConfiguration_NotBaseDisplay() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BRAND_CONFIGURATION_2);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(5);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(2);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.LANCIA,
                Constants.VehicleModel.TOROMCA);

        Assert.assertEquals(Constants.TripAvailability.OTHER_BASE_DISPLAY, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - ToroMCA & Brand Configuration2 - Trip Availability - Base Display
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TOROMCA_BrandConfiguration_BaseDisplay() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BRAND_CONFIGURATION_2);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(5);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(1);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.LANCIA,
                Constants.VehicleModel.TOROMCA);

        Assert.assertEquals(Constants.TripAvailability.BASE_DISPLAY, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Renegade & Brand Configuration2 - Trip Availability - Invalid
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_RENEGADE_BrandConfiguration() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BRAND_CONFIGURATION_2);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(3);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(1);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.JEEP,
                Constants.VehicleModel.RENEGADE);

        Assert.assertEquals(Constants.TripAvailability.INVALID, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Renegade & Brand Configuration2 - Trip Availability - Particular Layout
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_RENEGADE_BrandConfiguration_CNG() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BRAND_CONFIGURATION_2);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(3);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(1);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.LANCIA,
                Constants.VehicleModel.RENEGADE);

        Assert.assertEquals(Constants.TripAvailability.PARTICULAR_LAYOUT, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Renegade & Brand Configuration2 - Trip Availability - Other Base Diplay Renegade
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_RENEGADE_BrandConfiguration_NotBaseDisplay() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BRAND_CONFIGURATION_2);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(5);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(2);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.LANCIA,
                Constants.VehicleModel.RENEGADE);

        Assert.assertEquals(Constants.TripAvailability.OTHER_BASE_DISPLAY_RENEGADE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Renegade & Brand Configuration2 - Trip Availability -  Base Diplay Renegade
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_RENEGADE_BrandConfiguration_BaseDisplay() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BRAND_CONFIGURATION_2);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(5);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(1);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.LANCIA,
                Constants.VehicleModel.RENEGADE);

        Assert.assertEquals(Constants.TripAvailability.BASE_DISPLAY_RENEGADE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Brand Configuration2 - Trip Availability -  Invalid
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_BrandConfiguration() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BRAND_CONFIGURATION_2);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(Constants.TripAvailability.INVALID, getIntegerValue);
    }


    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Half Torque Sensibility - HalfTorqueSensibilityLevel -  Level2
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HalfTorque_L2() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_TORQUE_SENSIBILITY);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HalfTorqueSensibilityLevel.LEVEL_2,
                Constants.VehicleModel.DUCATO);

        Assert.assertEquals(Constants.DEFAULT_VALUE_TWO, getIntegerValue);
    }


    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Half Torque Sensibility - HalfTorqueSensibilityLevel -  Level3
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HalfTorque_L3() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_TORQUE_SENSIBILITY);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HalfTorqueSensibilityLevel.LEVEL_3,
                Constants.VehicleModel.DUCATO);

        Assert.assertEquals(Constants.DEFAULT_VALUE_ONE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Half Torque Sensibility - HalfTorqueSensibilityLevel -  Level1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HalfTorque() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_TORQUE_SENSIBILITY);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HalfTorqueSensibilityLevel.LEVEL_1,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Half Torque Sensibility
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HalfTorque() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_TORQUE_SENSIBILITY);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.LANE_ASSIST)).thenReturn(2);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.JEEP,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE_TWO, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Half Torque Sensibility
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HalfTorque_Default() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_TORQUE_SENSIBILITY);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.LANE_ASSIST)).thenReturn(4);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.JEEP,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - TIPO & Half Torque Sensibility
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TIPO_HalfTorque() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_TORQUE_SENSIBILITY);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HalfTorqueSensibilityLevel.LEVEL_1,
                Constants.VehicleModel.TIPO);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Half HMI Settings - Default Value - 2
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HalfHmiSettings_L2() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_HMI_SETTING);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HalfTorqueSensibilityLevel.LEVEL_2,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE_TWO, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Half HMI Settings - Default Value - 1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HalfHmiSettings_L3() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_HMI_SETTING);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HalfTorqueSensibilityLevel.LEVEL_3,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE_ONE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Half HMI Settings - Default Value - 0
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_HalfHmiSettings() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_HMI_SETTING);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HalfTorqueSensibilityLevel.LEVEL_1,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Half HMI Settings - Default Value - 2
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HalfHmiSettings() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_HMI_SETTING);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.LANE_ASSIST)).thenReturn(2);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.JEEP,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE_TWO, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Half HMI Settings - Default Value - 0
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_HalfHmiSettings_Default() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_HMI_SETTING);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.LANE_ASSIST)).thenReturn(4);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.JEEP,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - TIPO & Half HMI Settings - Default Value - 0
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TIPO_HalfHmiSettings() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HALF_HMI_SETTING);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HalfTorqueSensibilityLevel.LEVEL_1,
                Constants.VehicleModel.TIPO);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }


    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Country Code - NAFTA Case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_F500BEV_CountryCode_NAFTA() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureSetUtils.getMarketAreaValue(1)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.BrandConfiguration.JEEP,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Country Code - EMEA
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_CountryCode_EMEA() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());
        when(mFeatureSetUtils.getMarketAreaValue(219)).thenReturn(1);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.ZIMBABWE,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE_ONE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Country Code - LATAM
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_CountryCode_LATAM() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        when(mFeatureSetUtils.getMarketAreaValue(13)).thenReturn(2);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.VENEZUELA,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE_TWO, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Country Code - APAC
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_CountryCode_APAC() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());
        when(mFeatureSetUtils.getMarketAreaValue(214)).thenReturn(3);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.WESTERN_SAMOA,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE_THREE, getIntegerValue);
    }


    /**
     * Method to test getIntegerValue functionality with Vehicle Model - 500BEV & Country Code - Default - 1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_500BEV_CountryCode() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureSetUtils.getMarketAreaValue(211)).thenReturn(4);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.ARGENTINA,
                Constants.VehicleModel.F500BEV);

        Assert.assertEquals(Constants.DEFAULT_VALUE_ONE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Compass & Country Code - Default - 0
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_COMPASS_CountryCode() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureSetUtils.getMarketAreaValue(25)).thenReturn(4);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.BOLIVIA,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - TOROMCA & Country Code - Default - 2
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_TOROMCA_CountryCode() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureSetUtils.getMarketAreaValue(45)).thenReturn(4);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());


        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.CHILE,
                Constants.VehicleModel.TOROMCA);

        Assert.assertEquals(Constants.DEFAULT_VALUE_TWO, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Country Code - Default - 0
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_CountryCode() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MARKET_AREA)).thenReturn(0);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.CHILE,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Country Code - EMEA case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_CountryCode_EMEA() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MARKET_AREA)).thenReturn(1);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.CHILE,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE_ONE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Country Code - LATAM case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_CountryCode_LATAM() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MARKET_AREA)).thenReturn(2);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.CHILE,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE_TWO, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Country Code - APAC case
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_CountryCode_APAC() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MARKET_AREA)).thenReturn(3);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.CHILE,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE_THREE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - WL & Country Code - Default Value
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_WL_CountryCode_Default() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MARKET_AREA)).thenReturn(4);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.CHILE,
                Constants.VehicleModel.WL);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - Strada & Country Code - Default Value
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_STRADA_CountryCode_Default() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.CountryCode.CHILE,
                Constants.VehicleModel.STRADA);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - DUCATO & CAN_NODE_63- Default - 0
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_DUCATO_CAN_NODE_63_Absent() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_63);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.FeatureAvailability.ABSENT,
                Constants.VehicleModel.DUCATO);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - other than Ducato & CAN_NODE_63- Default - 0
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_Not_DUCATO_CAN_NODE_63_Absent() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_63);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.FeatureAvailability.ABSENT,
                Constants.VehicleModel.TOROMCA);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }


    /**
     * Method to test getIntegerValue functionality with Vehicle Model - DUCATO & CAN_NODE_63- Default - 1
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_DUCATO_CAN_NODE_63_Present() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_63);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DUCATO);

        Assert.assertEquals(Constants.DEFAULT_VALUE_ONE, getIntegerValue);
    }

    /**
     * Method to test getIntegerValue functionality with Vehicle Model - TIPO & Default Value
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerValue_Default() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_VALUE);

        int getIntegerValue = featureSetConfigManager.getIntegerValue(mFeatureData,
                Constants.HalfTorqueSensibilityLevel.LEVEL_1,
                Constants.VehicleModel.TIPO);

        Assert.assertEquals(Constants.DEFAULT_VALUE, getIntegerValue);
    }

    /**
     * Method to test the getFloatValue functionality
     */
    @Test
    public void test_GetFloatValue() {
        FeatureData featureData = new FeatureData(FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId(), Constants.VehicleProxy.BRAND_CONFIGURATION_2,
                0, false, DataType.BOOLEAN.getDataTypeId());
        float test = featureSetConfigManager.getFloatValue(featureData, Constants.BrandConfiguration.LANCIA,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(0, test, 0f);
    }

    /**
     * Method to test the getDefaultValue functionality for 500BEV - Front Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_500BEV() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.F500BEV,
                FeatureSet.FEATURE_VEHICLE_FRONT_DEFROST.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Driver Temperature Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_Renegade() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.RENEGADE,
                FeatureSet.FEATURE_VEHICLE_DRIVER_TEMPERATURE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_Renegade_MaxDefrost() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.RENEGADE,
                FeatureSet.FEATURE_VEHICLE_MAX_DEFROST.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for WL for Rear Lock Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_WL_RearLock() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.WL,
                FeatureSet.FEATURE_VEHICLE_REAR_LOCK.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for WL for Rear Lock Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_FASTBACK_AirConditioning() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.FASTBACK,
                FeatureSet.FEATURE_VEHICLE_AIRCONDITIONING.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Air Flow Mode Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_Renegade_AirFlow() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.RENEGADE,
                FeatureSet.FEATURE_VEHICLE_AIRFLOW_MODE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for WL for Mirror Dimmer Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_WL_MirrorDimmer() throws Exception {

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.EC_MIRROR)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.EC_MIRROR_HARD_BUTTON_PRESENT)).thenReturn(Constants.FeatureAvailability.ABSENT);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.WL,
                FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for TIPO for Screen OFF Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_Tipo_ScreenOff() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TIPO,
                FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for Default case
     */
    @Test
    public void test_GetDefaultValue_Default() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TIPO,
                FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for FEATURE_CAMERA_RVC_SWING_DOORS_CHECK present value
     */
    @Test
    public void test_GetDefaultValue_RVC_Swing() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUCATO,
                FeatureSet.FEATURE_CAMERA_RVC_SWING_DOORS_CHECK.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for FEATURE_CAMERA_RVC_SWING_DOORS_CHECK absent value
     */
    @Test
    public void test_GetDefaultValue_RVC_Swing_Absent() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TIPO,
                FeatureSet.FEATURE_CAMERA_RVC_SWING_DOORS_CHECK.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for DUCATO - HOrn Chirp Menu Feature - Feature Availability Present
     */
    @Test
    public void test_GetHornChirpMenu_DUCATO_HornChrip_Present() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for FASTBACK - HOrn Chirp Menu Feature - Feature Availability Present
     */
    @Test
    public void test_GetHornChirpMenu_FASTBACK_HornChrip_Present() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.FASTBACK,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for DUV - HOrn Chirp Menu Feature - Feature Availability Present
     */
    @Test
    public void test_GetHornChirpMenu_DUV_HornChrip_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(20);

        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.DUV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for RENEGADE - HOrn Chirp Menu Feature - Feature Availability Present
     */
    @Test
    public void test_GetHornChirpMenu_RENEGAD_HornChrip_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(20);

        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.DUV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for Ducato - Horn Chirp Menu Feature - Feature Availability Absent
     */
    @Test
    public void test_GetHornChirpMenu_DUCATO_HornChrip_Absent() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for Ducato - Sound Horn Menu Feature
     */
    @Test
    public void test_GetHornChirpMenu_DUCATO_SoundHorn() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for Ducato - Default Case
     */
    @Test
    public void test_GetHornChirpMenu_DUCATO_Default() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for TOROMCA - Sound horn Lock & Unlock Feature - Feature Availability Present
     */
    @Test
    public void test_GetHornChirpMenu_TOROMCA_SoundHorn_Present() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.TOROMCA,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for TOROMCA - Sound horn Lock & Unlock Feature - Feature Availability Absent
     */
    @Test
    public void test_GetHornChirpMenu_TOROMCA_SoundHorn_Absent() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.TOROMCA,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for TOROMCA -  Horn Chrip Menu Feature
     */
    @Test
    public void test_GetHornChirpMenu_TOROMCA_HornChrip() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.TOROMCA,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for TOROMCA - Default Case
     */
    @Test
    public void test_GetHornChirpMenu_TOROMCA_Default() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.TOROMCA,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for RENEGADE -  Horn Chrip Menu Feature - Feature Availability Present
     */
    @Test
    public void test_GetHornChirpMenu_RENEGADE_HornChrip_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(10);
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for TOROMCA - horn Chrip Feature - Feature Availability Absent
     */
    @Test
    public void test_GetHornChirpMenu_RENEGADE_HornChrip_Absent() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for renegade - horn chip menu - Feature Availability present and valid model year
     */
    @Test
    public void test_GetHornChirpMenu_RENEGADE_HornChrip_modelYear() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(20);

        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for renegade - sound horn with lock unlock -model year invalid
     */
    @Test
    public void test_GetHornChirpMenu_RENEGADE_HornChrip_modelYear_invalid() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(30);

        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for TIPO - Default case
     */
    @Test
    public void test_GetHornChirpMenu_TIPO_Default() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for TIPO - Default case
     */
    @Test
    public void test_GetHornChirpMenu_Renegade() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(25);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_35)).thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getHornChirpMenu functionality for  Default Case
     */
    @Test
    public void test_GetHornChirpMenu_Default() throws Exception {
        boolean getDefaultValue = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for DUCATO - Forward Collision Feature - Full speed Forward Collision
     */
    @Test
    public void test_GetForwardCollisionMitigation_DUCATO_ForwardCollision_FullSpeed() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.DUCATO,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for DUCATO - Forward Collision Feature - Full speed Forward Collision
     */
    @Test
    public void test_GetForwardCollisionMitigation_DUCATO_ForwardCollision_NotFullSpeed() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.DUCATO,
                Constants.ForwardCollisionMitigation.ABSENT,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for DUCATO - Forward Collision Feature - Emergency Braking
     */
    @Test
    public void test_GetForwardCollisionMitigation_DUCATO_EmergencyBraking() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for DUCATO - Default Case
     */
    @Test
    public void test_GetForwardCollisionMitigation_DUCATO_Default() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for WL - Forward Collision Feature - Full speed Forward Collision
     */
    @Test
    public void test_GetForwardCollisionMitigation_WL_ForwardCollision_FullSpeed() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.WL,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for WL - Forward Collision Feature - Full speed Forward Collision
     */
    @Test
    public void test_GetForwardCollisionMitigation_WL_ForwardCollision_NotFullSpeed() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.WL,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for WL - Full Speed FCW with Pedestrian Emergency Braking
     */
    @Test
    public void test_GetForwardCollisionMitigation_WL_ForwardCollision_Pedestrian_braking() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.WL,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_EMERGENCY_BRAKING,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for WL - Absent
     */
    @Test
    public void test_GetForwardCollisionMitigation_WL_ForwardCollision_ABSENT() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.WL,
                Constants.ForwardCollisionMitigation.ABSENT,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for WL - Forward Collision Feature - Emergency Braking
     */
    @Test
    public void test_GetForwardCollisionMitigation_WL_EmergencyBraking() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.WL,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_EMERGENCY_BRAKING,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for WL - FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING
     */
    @Test
    public void test_GetForwardCollisionMitigation_WL_Cyclist_Emergency_braking() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.WL,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for WL - FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION
     */
    @Test
    public void test_GetForwardCollisionMitigation_WL_FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.WL,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for WL - Forward Collision Feature -No  Emergency Braking
     */
    @Test
    public void test_GetForwardCollisionMitigation_WL_NoEmergencyBraking() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for COMPASS - Default Case
     */
    @Test
    public void test_GetForwardCollisionMitigation_WL_Default() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for COMPASS - Forward Collision Feature - Full speed Forward Collision
     */
    @Test
    public void test_GetForwardCollisionMitigation_COMPASS_ForwardCollision_FullSpeed() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.COMPASS,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for COMPASS - Forward Collision Feature - Full speed Forward Collision
     */
    @Test
    public void test_GetForwardCollisionMitigation_COMPASS_ForwardCollision_NotFullSpeed() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.COMPASS,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for COMPASS - Forward Collision Feature - Emergency Braking
     */
    @Test
    public void test_GetForwardCollisionMitigation_COMPASS_EmergencyBraking() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.COMPASS,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for COMPASS - Forward Collision Feature -No  Emergency Braking
     */
    @Test
    public void test_GetForwardCollisionMitigation_COMPASS_NoEmergencyBraking() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for COMPASS - Default Case
     */
    @Test
    public void test_GetForwardCollisionMitigation_COMPASS_Default() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for RENEGADE - Forward Collision Feature - Full speed Forward Collision
     */
    @Test
    public void test_GetForwardCollisionMitigation_RENEGADE_ForwardCollision_FullSpeed() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.RENEGADE,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for RENEGADE - Forward Collision Feature - Full speed Forward Collision
     */
    @Test
    public void test_GetForwardCollisionMitigation_RENEGADE_ForwardCollision_NotFullSpeed() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.RENEGADE,
                Constants.ForwardCollisionMitigation.ABSENT,
                FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for RENEGADE - Forward Collision Feature - Emergency Braking
     */
    @Test
    public void test_GetForwardCollisionMitigation_RENEGADE_EmergencyBraking() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for RENEGADE - Default Case
     */
    @Test
    public void test_GetForwardCollisionMitigation_RENEGADE_Default() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for TIPO
     */
    @Test
    public void test_GetForwardCollisionMitigation_TIPO() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for Default Case
     */
    @Test
    public void test_GetForwardCollisionMitigation_Default() throws Exception {
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for DT_25
     */
    @Test
    public void test_GetForwardCollisionMitigation_DT25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.DT,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_EMERGENCY_BRAKING,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getForwardCollisionMitigation functionality for DT_25 2nd Case
     */
    @Test
    public void test_GetForwardCollisionMitigation_DT25_Second() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getForwardCollisionMitigation = featureSetConfigManager.getForwardCollisionMitigation(Constants.VehicleModel.DT,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }


    /**
     * Method to test the TrafficSignRecognitionMenu functionality for WL - Traffic sign information Feature with Feature Availability
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_WL_Present() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_INFORMATION.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for WL - Traffic sign information Feature without Feature Availability
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_WL_Absent() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_INFORMATION.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for WL - Traffic sign recognition Feature
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_WL_Recognition() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for WL - Default case
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_WL_Default() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_NAVI_TRAIL_MAPPING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for 500BEV - Traffic sign Assist warning Feature with Feature Availability
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_500BEV_FeaturePresent() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getTrafficSignRecognitionMenu functionality for 500BEV - Traffic sign Assist warning Feature without Feature Availability
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_500BEV_FeatureAbsent() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getTrafficSignRecognitionMenu functionality for 500BEV - New Speed Zone Feature
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_500BEV_Recognition() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getTrafficSignRecognitionMenu functionality for 500BEV - Default case
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_500BEV_Default() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_NAVI_TRAIL_MAPPING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for Compass - New Speed Zone Feature with Feature Availability.
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_COMPASS_FeaturePresent() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for Compass - New Speed Zone without Feature Availability.
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_COMPASS_FeatureAbsent() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for COMPASS - Traffic Sign Recognition Feature
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_COMPASS_Recognition() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for COMPASS - Default case
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_COMPASS_Default() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_NAVI_TRAIL_MAPPING.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the getTrafficSignRecognitionMenu functionality for DUCATO - Traffic Sign Recognition with Feature Availability.
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_DUCATO_FeatureAPresent() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId());

        Assert.assertEquals(true, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for DUCATO - Traffic Sign Recognition without Feature Availability.
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_DUCATO_FeatureAbsent() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for TIPO.
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_TIPO() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for Default case.
     */
    @Test
    public void test_GetTrafficSignRecognitionMenu_Default() throws Exception {

        boolean getForwardCollisionMitigation = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId());

        Assert.assertEquals(false, getForwardCollisionMitigation);
    }

    /**
     * Method to test the TrafficSignRecognitionMenu functionality for Default case.
     */
    @Test
    public void test_TrafficSignRecognitionMenu() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(25);
        boolean trafficSignRecognitionMenu = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId());

        Assert.assertEquals(true, trafficSignRecognitionMenu);
    }

    /**
     * Method to test the getStatus functionality for 500BEV - Cornering light  Vehicle Feature
     */
    @Test
    public void test_GetStatusValueCorneringLight() {
        boolean getDefaultValue = featureSetConfigManager.getStatusValue(Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.PRESENT, Constants.AvailableFeatures.GEN2ONLY);

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for DUCATO - RAIN_SENSOR  Vehicle Feature
     */
    @Test
    public void test_GetStatusValueRainSensor() {
        boolean getDefaultValue = featureSetConfigManager.getStatusValue(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT, Constants.AvailableFeatures.GEN2ONLY);

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for DUCATO - RAIN_SENSOR  Vehicle Feature
     */
    @Test
    public void test_GetStatusValueRainSensor_dt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getDefaultValue = featureSetConfigManager.getStatusValue(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT, Constants.AvailableFeatures.GEN2ONLY);

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Strada - Auto Close Menu  Vehicle Feature
     */
    @Test
    public void test_GetStatusValueAutoCloseMenu() {
        boolean getDefaultValue = featureSetConfigManager.getStatusValue(Constants.VehicleModel.STRADA,
                Constants.FeatureAvailability.ABSENT, Constants.AvailableFeatures.GEN2ONLY);

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for TIPO - SRT  Vehicle Feature
     */
    @Test
    public void test_GetStatusValueSrt() {
        boolean getDefaultValue = featureSetConfigManager.getStatusValue(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT, Constants.AvailableFeatures.GEN2WLONLY);

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Wl - Global window down  Vehicle Feature
     */
    @Test
    public void test_GetStatusGlobalWindowDown() {
        boolean getDefaultValue = featureSetConfigManager.getStatusValue(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT, Constants.AvailableFeatures.GEN2WLONLY);

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Wl - Gear box paddle  Vehicle Feature
     */
    @Test
    public void test_GetStatusGearBoxPaddle() {
        boolean getDefaultValue = featureSetConfigManager.getStatusValue(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT, Constants.AvailableFeatures.GEN2WLONLY);

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Compass - FM2  Vehicle Feature
     */
    @Test
    public void test_GetStatusFm2() {
        boolean getDefaultValue = featureSetConfigManager.getStatusValue(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT, Constants.AvailableFeatures.ALL);

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for 500Bev - Usb1  Vehicle Feature
     */
    @Test
    public void test_GetUsb1() {
        boolean getDefaultValue = featureSetConfigManager.getUsbPresence(Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.PRESENT, FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Compass - Usb2  Vehicle Feature
     */
    @Test
    public void test_GetUsb2() {
        boolean getDefaultValue = featureSetConfigManager.getUsbPresence(Constants.VehicleModel.COMPASS,
                Constants.UsbAvailability.USB_4, FeatureSet.FEATURE_MEDIA_USB_2.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Renegade - Usb3  Vehicle Feature
     */
    @Test
    public void test_GetUsb3() {
        boolean getDefaultValue = featureSetConfigManager.getUsbPresence(Constants.VehicleModel.RENEGADE,
                Constants.UsbAvailability.USB_4, FeatureSet.FEATURE_MEDIA_USB_3.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Default case
     */
    @Test
    public void test_GetUsbPresence_Default() {
        boolean getDefaultValue = featureSetConfigManager.getUsbPresence(Constants.VehicleModel.UNKNOWN,
                Constants.UsbAvailability.USB_4, FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Renegade - pass heated seats  Vehicle Feature
     */
    @Test
    public void test_GetRenegadePassHeatedSeats() {
        boolean getDefaultValue = featureSetConfigManager.getHeatedSeats(Constants.VehicleModel.COMPASS,
                Constants.HeatedSeats.FRONT_AND_REAR_SEATS, FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for RENEGADE - other heated seats  Vehicle Feature
     */
    @Test
    public void test_GetRenegadeOtherHeatedSeats() {
        boolean getDefaultValue = featureSetConfigManager.getHeatedSeats(Constants.VehicleModel.RENEGADE,
                Constants.HeatedSeats.NOT_USED, FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for TIPO
     */
    @Test
    public void test_GetTipoHeatedSeats() {
        boolean getDefaultValue = featureSetConfigManager.getHeatedSeats(Constants.VehicleModel.TIPO,
                Constants.HeatedSeats.NOT_USED, FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Default
     */
    @Test
    public void test_GetHeatedSeats_Default() {
        boolean getDefaultValue = featureSetConfigManager.getHeatedSeats(Constants.VehicleModel.UNKNOWN,
                Constants.HeatedSeats.NOT_USED, FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for DUCATO - vehicle greeting light  Vehicle Feature
     */
    @Test
    public void test_GetDucatoGreetingLightMenu() {
        boolean getDefaultValue = featureSetConfigManager.getGreetingLightsMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT, FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getGreetingLightsMenu functionality for Ducato - OTHER Vehicle Feature
     */
    @Test
    public void test_GetGreetingLightsMenu_DUCATO_Default() {
        boolean getGreetingLightsMenu = featureSetConfigManager.getGreetingLightsMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT, FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getGreetingLightsMenu);
    }

    /**
     * Method to test the getStatus functionality for 500BEV - FEATURE_VEHICLE_ILLUMINATED_APPROCAH  Vehicle Feature
     */
    @Test
    public void test_Get500BEVIlluminatedApproach() {
        boolean getDefaultValue = featureSetConfigManager.getGreetingLightsMenu(Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.PRESENT, FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for WL - FEATURE_VEHICLE_ILLUMINATED_APPROCAH  Vehicle Feature
     */
    @Test
    public void test_GetWlBEVIlluminatedApproach() {
        boolean getDefaultValue = featureSetConfigManager.getGreetingLightsMenu(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT, FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Renegade - FEATURE_VEHICLE_GREETING_LIGHTS  Vehicle Feature
     */
    @Test
    public void test_GetWlRenegadeGreetingLights() {
        boolean getDefaultValue = featureSetConfigManager.getGreetingLightsMenu(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT, FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Compass - FEATURE_VEHICLE_ILLUMINATED_APPROCAH  Vehicle Feature
     */
    @Test
    public void test_GetCompassIlluminatedApproach() {
        boolean getDefaultValue = featureSetConfigManager.getGreetingLightsMenu(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT, FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for TIPO - FEATURE_VEHICLE_ILLUMINATED_APPROCAH  Vehicle Feature
     */
    @Test
    public void test_GetTipoIlluminatedApproach() {
        boolean getDefaultValue = featureSetConfigManager.getGreetingLightsMenu(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT, FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for DT25 - FEATURE_VEHICLE_ILLUMINATED_APPROCAH  Vehicle Feature
     */
    @Test
    public void test_GetDT25IlluminatedApproach() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getDefaultValue = featureSetConfigManager.getGreetingLightsMenu(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }


    /**
     * Method to test the getStatus functionality for 500BEV - FEATURE_HYBRID_TYPE  Vehicle Feature
     */
    @Test
    public void test_GetHybridType() {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HYBRID_TYPE);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.F500BEV);
        Assert.assertEquals(true, getStatus);
    }


    /**
     * Method to test the getStatus functionality for 500BEV - FEATURE_HYBRID_TYPE  Vehicle Feature
     */
    @Test
    public void test_GetCanNode98() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.ESAVE_MENU)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_98);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test the getStatus functionality for Compass - LANE_ASSIST  Vehicle Feature
     */
    @Test
    public void test_GetLaneAssist() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.LANE_ASSIST);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.LaneAssistLevel.ACTIVE_LANE_MANAGEMENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test the getStatus functionality for 500BEV - TRAFFIC_SIGN_RECOGNITION_MENU  Vehicle Feature
     */
    @Test
    public void test_getTrafficSignRecognitionMenu() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING
                .getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.F500BEV);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test the getStatus functionality for 500BEV - AUTO_ON_COMFORT_MENU  Vehicle Feature
     */
    @Test
    public void test_getAutoMenu() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTO_ON_COMFORT_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.F500BEV);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test the getStatus functionality for DUV - DRIVER_DROWSY_ALERT  Vehicle Feature
     */
    @Test
    public void test_getDriverDrowsyAlert() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DRIVER_DROWSY_ALERT);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.DriverDrowsyAlert.IPCVP,
                Constants.VehicleModel.DUV);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test the getStatus functionality for F500BEV - AUTO_VEH_HOLD_MENU  Vehicle Feature
     */
    @Test
    public void test_getAutoHoldMenu() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTO_VEH_HOLD_MENU);
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.F500BEV);
        Assert.assertEquals(true, getStatus);
    }


    /**
     * Method to test the getStatus functionality for COMPASS - INTELLIGENT_SPEED_FUNCTION_MENU  Vehicle Feature
     */
    @Test
    public void test_getIntelligentSpeedFunctionMenu() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU)).thenReturn(Constants.FeatureAvailability.PRESENT);

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.INTELLIGENT_SPEED_FUNCTION_MENU);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE
                .getFeatureId());
        boolean getStatus = featureSetConfigManager.getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);
        Assert.assertEquals(true, getStatus);
    }


    /**
     * Method to test the getForwardFacingCamera functionality for WL - Forward Camera facing Feature with Feature Availability
     */
    @Test
    public void test_GetForwardFacingCamera_WL_Present() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CVPAM_PRESENCE)).thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getForwardFacingCamera = featureSetConfigManager.getForwardFacingCamera(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId());

        Assert.assertEquals(true, getForwardFacingCamera);
    }

    /**
     * Method to test the getForwardFacingCamera functionality for TIPO
     */
    @Test
    public void test_GetForwardFacingCamera_TIPO() throws Exception {

        boolean getForwardFacingCamera = featureSetConfigManager.getForwardFacingCamera(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId());

        Assert.assertEquals(false, getForwardFacingCamera);
    }

    /**
     * Method to test the getForwardFacingCamera functionality for Default case
     */
    @Test
    public void test_GetForwardFacingCamera_Default() throws Exception {

        boolean getForwardFacingCamera = featureSetConfigManager.getForwardFacingCamera(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId());

        Assert.assertEquals(false, getForwardFacingCamera);
    }

    /**
     * Method to test the getSurroundViewCamera functionality for WL - Camera  Surround View Feature with Feature Availability
     */
    @Test
    public void test_GetSurroundViewCamera_WL() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CVPAM_PRESENCE)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getSurroundViewCamera = featureSetConfigManager.getSurroundViewCamera(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getSurroundViewCamera);
    }

    /**
     * Method to test the getSurroundViewCamera functionality for COMPASS - Camera  Surround View Feature with Feature Availability
     */
    @Test
    public void test_GetSurroundViewCamera_COMPASS() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getSurroundViewCamera = featureSetConfigManager.getSurroundViewCamera(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getSurroundViewCamera);
    }

    /**
     * Method to test the getSurroundViewCamera functionality for TIPO
     */
    @Test
    public void test_GetSurroundViewCamera_TIPO() throws Exception {

        boolean getForwardFacingCamera = featureSetConfigManager.getSurroundViewCamera(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getForwardFacingCamera);
    }

    /**
     * Method to test the getSurroundViewCamera functionality for Default case
     */
    @Test
    public void test_GetSurroundViewCamera_Default() throws Exception {

        boolean getForwardFacingCamera = featureSetConfigManager.getSurroundViewCamera(Constants.VehicleModel.PROMASTER,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getForwardFacingCamera);
    }

    /**
     * Method to test the BrandConfiguration functionality for Default case
     */
    @Test
    public void test_GetBrandConfiguration() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(Constants.CountryCode.CHINA);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(Constants.CountryCode.CHINA);
        int getBrandCnfiguration = featureSetConfigManager.getIntegerBrandConfiguration2(Constants.VehicleModel.ARGOX,
                15,
                FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId());

        Assert.assertEquals(7, getBrandCnfiguration);
    }

    /**
     * Method to test the BrandConfiguration functionality for Default case
     */
    @Test
    public void test_GetBrandConfiguration_DUCATO() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FUEL_TYPE)).thenReturn(Constants.CountryCode.CHINA);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(Constants.CountryCode.CHINA);
        int getBrandCnfiguration = featureSetConfigManager.getIntegerBrandConfiguration2(Constants.VehicleModel.DUCATO,
                15,
                FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId());

        Assert.assertEquals(3, getBrandCnfiguration);
    }

    /**
     * Method to test the BrandConfiguration functionality for Default case
     */
    @Test
    public void test_GetKeySenseSpeedStatus() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.COUNTRY_CODE)).thenReturn(Constants.CountryCode.UNITED_STATES_OF_AMERICA);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CLUSTER_DISPLAY_TYPE)).thenReturn(Constants.CountryCode.CHINA);
        int getkeySeenseSpeed = featureSetConfigManager.getPnetIntegerKeySenseSpeedStatus(Constants.VehicleModel.RU,
                1,
                FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId());

        Assert.assertEquals(1, getkeySeenseSpeed);
    }

    /**
     * Method to test the getProjectionModeSelection functionality for Compass and for the country CHINA
     */
    @Test
    public void test_GetProjectionModeSelection_COMPASS() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.COUNTRY_CODE)).thenReturn(Constants.CountryCode.CHINA);

        boolean getProjectionModeSelection = featureSetConfigManager.getProjectionModeSelection(Constants.VehicleModel.COMPASS,
                Constants.ProjectionModeSelection.CARLIFE_ONLY,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getProjectionModeSelection);
    }

    /**
     * Method to test the getProjectionModeSelection functionality for Compass and for the other countries
     */
    @Test
    public void test_GetProjectionModeSelection_COMPASS_OtherCountry() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.COUNTRY_CODE)).thenReturn(Constants.CountryCode.AFGAHANISTAN);

        boolean getProjectionModeSelection = featureSetConfigManager.getProjectionModeSelection(Constants.VehicleModel.COMPASS,
                Constants.ProjectionModeSelection.CARLIFE_ONLY,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getProjectionModeSelection);
    }

    /**
     * Method to test the getProjectionModeSelection functionality for TIPO
     */
    @Test
    public void test_GetProjectionModeSelection_TIPO() throws Exception {

        boolean getProjectionModeSelection = featureSetConfigManager.getProjectionModeSelection(Constants.VehicleModel.TIPO,
                Constants.ProjectionModeSelection.CARLIFE_ONLY,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getProjectionModeSelection);
    }

    /**
     * Method to test the getProjectionModeSelection functionality for TIPO
     */
    @Test
    public void test_GetProjectionModeSelection_Default() throws Exception {

        boolean getProjectionModeSelection = featureSetConfigManager.getProjectionModeSelection(Constants.VehicleModel.UNKNOWN,
                Constants.ProjectionModeSelection.CARLIFE_ONLY,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getProjectionModeSelection);
    }

    /**
     * Method to test the getCanNode98 functionality for Compass with Feature Availability
     */
    @Test
    public void test_GetCanNode98_COMPASS_WithFeature() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.ESAVE_MENU)).thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getCanNode98 = featureSetConfigManager.getCanNode98(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getCanNode98);
    }

    /**
     * Method to test the getCanNode98 functionality for Compass with Feature Availability
     */
    @Test
    public void test_GetCanNode98_COMPASS_WithoutFeature() throws Exception {

        boolean getCanNode98 = featureSetConfigManager.getCanNode98(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getCanNode98);
    }

    /**
     * Method to test the getCanNode98 functionality for RENEGADE
     */
    @Test
    public void test_GetCanNode98_RENEGADE() throws Exception {
        boolean getCanNode98 = featureSetConfigManager.getCanNode98(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getCanNode98);
    }

    /**
     * Method to test the getCanNode98 functionality for Default case
     */
    @Test
    public void test_GetCanNode98_Default() throws Exception {
        boolean getCanNode98 = featureSetConfigManager.getCanNode98(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getCanNode98);
    }

    /**
     * Method to test the getHybridType functionality for 500BEV with Feature Availability
     */
    @Test
    public void test_GetHybridType_F500BEV_WithFeature() throws Exception {

        boolean getHybridType = featureSetConfigManager.getHybridType(Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getHybridType);
    }

    /**
     * Method to test the getHybridType functionality for 500BEV without Feature Availability
     */
    @Test
    public void test_GetHybridType_F500BEV_WithoutFeature() throws Exception {

        boolean getHybridType = featureSetConfigManager.getHybridType(Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getHybridType);
    }

    /**
     * Method to test the getHybridType functionality for COMPASS with Feature Availability
     */
    @Test
    public void test_GetHybridType_COMPASS_WithFeature() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_98)).thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getHybridType = featureSetConfigManager.getHybridType(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getHybridType);
    }

    /**
     * Method to test the getHybridType functionality for COMPASS without Feature Availability
     */
    @Test
    public void test_GetHybridType_COMPASS_WithoutFeature() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_98)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getHybridType = featureSetConfigManager.getHybridType(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getHybridType);
    }

    /**
     * Method to test the getHybridType functionality for RENEGADE
     */
    @Test
    public void test_GetHybridType_RENEGADE() throws Exception {

        boolean getHybridType = featureSetConfigManager.getHybridType(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getHybridType);
    }

    /**
     * Method to test the getHybridType functionality for other vehicle model
     */
    @Test
    public void test_GetHybridType_Default() throws Exception {

        boolean getHybridType = featureSetConfigManager.getHybridType(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getHybridType);
    }

    /**
     * Method to test the getBlindSpotMonitoring functionality for WL with Feature Availability
     */
    @Test
    public void test_GetBlindSpotMonitoring_WL_WithFeature() throws Exception {

        boolean getBlindSpotMonitoring = featureSetConfigManager.getBlindSpotMonitoring(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getBlindSpotMonitoring);
    }

    /**
     * Method to test the getBlindSpotMonitoring functionality for WL without Feature Availability
     */
    @Test
    public void test_GetBlindSpotMonitoring_WL_WithoutFeature() throws Exception {

        boolean getBlindSpotMonitoring = featureSetConfigManager.getBlindSpotMonitoring(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getBlindSpotMonitoring);
    }

    /**
     * Method to test the getBlindSpotMonitoring functionality for DUCATO with Feature Availability
     */
    @Test
    public void test_GetBlindSpotMonitoring_DUCATO_WithFeature() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_51_LBSS)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_52_RBSS)).thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getBlindSpotMonitoring = featureSetConfigManager.getBlindSpotMonitoring(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getBlindSpotMonitoring);
    }

    /**
     * Method to test the getBlindSpotMonitoring functionality for DUCATO with Feature Availability
     */
    @Test
    public void test_GetBlindSpotMonitoring_DUCATO_WithoutFeature() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_51_LBSS)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_52_RBSS)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getBlindSpotMonitoring = featureSetConfigManager.getBlindSpotMonitoring(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getBlindSpotMonitoring);
    }

    /**
     * Method to test the getBlindSpotMonitoring functionality for TIPO
     */
    @Test
    public void test_GetBlindSpotMonitoring_TPO() throws Exception {

        boolean getBlindSpotMonitoring = featureSetConfigManager.getBlindSpotMonitoring(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getBlindSpotMonitoring);
    }

    /**
     * Method to test the getBlindSpotMonitoring functionality for Other Vehicle Model
     */
    @Test
    public void test_GetBlindSpotMonitoring_Default() throws Exception {

        boolean getBlindSpotMonitoring = featureSetConfigManager.getBlindSpotMonitoring(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getBlindSpotMonitoring);
    }

    /**
     * Method to test the getHeadLampDelayFeature functionality for WL - With Feature Availability
     */
    @Test
    public void test_GetHeadLampDelayFeature_WL_Present() throws Exception {

        boolean getHeadLampDelayFeature = featureSetConfigManager.getHeadLampDelayFeature(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getHeadLampDelayFeature);
    }

    /**
     * Method to test the getHeadLampDelayFeature functionality for WL - Without Feature Availability
     */
    @Test
    public void test_GetHeadLampDelayFeature_WL_Absent() throws Exception {

        boolean getHeadLampDelayFeature = featureSetConfigManager.getHeadLampDelayFeature(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getHeadLampDelayFeature);
    }


    /**
     * Method to test the getHeadLampDelayFeature functionality for RENEGADE
     */
    @Test
    public void test_GetHeadLampDelayFeature_RENEGADE() throws Exception {

        boolean getHeadLampDelayFeature = featureSetConfigManager.getHeadLampDelayFeature(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getHeadLampDelayFeature);
    }

    /**
     * Method to test the getHeadLampDelayFeature functionality for TIPO
     */
    @Test
    public void test_GetHeadLampDelayFeature_TIPO() throws Exception {

        boolean getHeadLampDelayFeature = featureSetConfigManager.getHeadLampDelayFeature(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getHeadLampDelayFeature);
    }

    /**
     * Method to test the getHeadLampDelayFeature functionality for Default case
     */
    @Test
    public void test_GetHeadLampDelayFeature_Default() throws Exception {

        boolean getHeadLampDelayFeature = featureSetConfigManager.getHeadLampDelayFeature(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getHeadLampDelayFeature);
    }

    /**
     * Method to test the getHeadLampDelayFeature functionality for Default case
     */
    @Test
    public void test_GetHeadLampDelayFeature_fastback() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.BRAND_CONFIGURATION_2)).thenReturn(10);
        boolean getHeadLampDelayFeature = featureSetConfigManager.getHeadLampDelayFeature(Constants.VehicleModel.FASTBACK,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getHeadLampDelayFeature);
    }


    /**
     * Method to test the getEpbMaintenanceMenu functionality for DUCATO with Feature Availability
     */
    @Test
    public void test_GetEpbMaintenanceMenu_DUCATO_Present() throws Exception {

        boolean getEpbMaintenanceMenu = featureSetConfigManager.getEpbMaintenanceMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getEpbMaintenanceMenu);
    }

    /**
     * Method to test the getEpbMaintenanceMenu functionality for DUCATO without Feature Availability
     */
    @Test
    public void test_GetEpbMaintenanceMenu_DUCATO_Absent() throws Exception {

        boolean getEpbMaintenanceMenu = featureSetConfigManager.getEpbMaintenanceMenu(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getEpbMaintenanceMenu);
    }

    /**
     * Method to test the getEpbMaintenanceMenu functionality for TIPO
     */
    @Test
    public void test_GetEpbMaintenanceMenu_TIPO() throws Exception {

        boolean getEpbMaintenanceMenu = featureSetConfigManager.getEpbMaintenanceMenu(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getEpbMaintenanceMenu);
    }

    /**
     * Method to test the getEpbMaintenanceMenu functionality for WL
     */
    @Test
    public void test_GetEpbMaintenanceMenu_WL() throws Exception {

        boolean getEpbMaintenanceMenu = featureSetConfigManager.getEpbMaintenanceMenu(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getEpbMaintenanceMenu);
    }

    /**
     * Method to test the getEpbMaintenanceMenu functionality for Default case
     */
    @Test
    public void test_GetEpbMaintenanceMenu_Default() throws Exception {

        boolean getEpbMaintenanceMenu = featureSetConfigManager.getEpbMaintenanceMenu(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(false, getEpbMaintenanceMenu);
    }

    /**
     * Method to test the getClimaType functionality for WL for rear right temp feature Zone 4
     */
    @Test
    public void test_GetClimaType_WL_Zone4() throws Exception {

        boolean getClimaType = featureSetConfigManager.getClimaType(Constants.VehicleModel.WL,
                Constants.ClimaZone.ZONE_4,
                FeatureSet.FEATURE_VEHICLE_REAR_RIGHT_TEMP.getFeatureId());

        Assert.assertEquals(true, getClimaType);
    }

    /**
     * Method to test the getClimaType functionality for WL
     */
    @Test
    public void test_GetClimaType_WL_OtherZone() throws Exception {

        boolean getHeadLampDelayFeature = featureSetConfigManager.getClimaType(Constants.VehicleModel.WL,
                Constants.ClimaZone.MONO_ZONE,
                FeatureSet.FEATURE_VEHICLE_REAR_RIGHT_TEMP.getFeatureId());

        Assert.assertEquals(false, getHeadLampDelayFeature);
    }

    /**
     * Method to test the getClimaType functionality for WL for Vehicle Sync - Zone 2
     */
    @Test
    public void test_GetClimaType_WL_Zone_2() throws Exception {

        boolean getClimaType = featureSetConfigManager.getClimaType(Constants.VehicleModel.WL,
                Constants.ClimaZone.ZONE_2,
                FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId());

        Assert.assertEquals(true, getClimaType);
    }

    /**
     * Method to test the getClimaType functionality for WL for Vehicle Sync - other Zone
     */
    @Test
    public void test_GetClimaType_WL_Sync_OtherZone() throws Exception {

        boolean getHeadLampDelayFeature = featureSetConfigManager.getClimaType(Constants.VehicleModel.WL,
                Constants.ClimaZone.MONO_ZONE,
                FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId());

        Assert.assertEquals(false, getHeadLampDelayFeature);
    }

    /**
     * Method to test the getClimaType functionality for WL for Vehicle Sync - other Zone
     */
    @Test
    public void test_GetClimaType_WL_Default() throws Exception {

        boolean getClimaType = featureSetConfigManager.getClimaType(Constants.VehicleModel.WL,
                Constants.ClimaZone.MONO_ZONE,
                FeatureSet.FEATURE_NAVI_TRAIL_MAPPING.getFeatureId());

        Assert.assertEquals(false, getClimaType);
    }

    /**
     * Method to test the getClimaType functionality for COMPASS for Vehicle Sync - Zone 2
     */
    @Test
    public void test_GetClimaType_COMPASS_Zone_2() throws Exception {

        boolean getClimaType = featureSetConfigManager.getClimaType(Constants.VehicleModel.COMPASS,
                Constants.ClimaZone.ZONE_2,
                FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId());

        Assert.assertEquals(true, getClimaType);
    }

    /**
     * Method to test the getClimaType functionality for COMPASS for Other feature
     */
    @Test
    public void test_GetClimaType_COMPASS_OtherFeature() throws Exception {

        boolean getClimaType = featureSetConfigManager.getClimaType(Constants.VehicleModel.COMPASS,
                Constants.ClimaZone.MONO_ZONE,
                FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId());

        Assert.assertEquals(false, getClimaType);
    }

    /**
     * Method to test the getClimaType functionality for TIPO
     */
    @Test
    public void test_GetClimaType_TIPO() throws Exception {

        boolean getClimaType = featureSetConfigManager.getClimaType(Constants.VehicleModel.TIPO,
                Constants.ClimaZone.ZONE_2,
                FeatureSet.FEATURE_NAVI_TRAIL_MAPPING.getFeatureId());

        Assert.assertEquals(false, getClimaType);
    }

    /**
     * Method to test the getClimaType functionality for Default case
     */
    @Test
    public void test_GetClimaType_Default() throws Exception {

        boolean getClimaType = featureSetConfigManager.getClimaType(Constants.VehicleModel.UNKNOWN,
                Constants.ClimaZone.ZONE_2,
                FeatureSet.FEATURE_NAVI_TRAIL_MAPPING.getFeatureId());

        Assert.assertEquals(false, getClimaType);
    }

    /**
     * Method to test the getNavPresence functionality for Renegade with Navi Nav Feature
     */
    @Test
    public void test_GetNavPresence_RENEGADE_Present() throws Exception {

        boolean getNavPresence = featureSetConfigManager.getNavPresence(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_NAVI_NAV.getFeatureId());

        Assert.assertEquals(true, getNavPresence);
    }

    /**
     * Method to test the getNavPresence functionality for Renegade without Feature Availability
     */
    @Test
    public void test_GetNavPresence_RENEGADE_Absent() throws Exception {

        boolean getNavPresence = featureSetConfigManager.getNavPresence(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_NAVI_NAV.getFeatureId());

        Assert.assertEquals(false, getNavPresence);
    }

    /**
     * Method to test the getNavPresence functionality for Renegade with Navi Nav Feature
     */
    @Test
    public void test_GetNavPresence_RENEGADE_OtherFetaure() throws Exception {

        boolean getNavPresence = featureSetConfigManager.getNavPresence(Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getNavPresence);
    }

    /**
     * Method to test the getNavPresence functionality for TIPO
     */
    @Test
    public void test_GetNavPresence_TIPO() throws Exception {

        boolean getNavPresence = featureSetConfigManager.getNavPresence(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getNavPresence);
    }

    /**
     * Method to test the getNavPresence functionality for Default case
     */
    @Test
    public void test_GetNavPresence_Default() throws Exception {

        boolean getNavPresence = featureSetConfigManager.getNavPresence(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getNavPresence);
    }

    /**
     * Method to test the getCanNode35 functionality for Ducato feature availability
     */
    @Test
    public void test_GetCanNode35_DUCATO() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.GEOLOCATION_MENU)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.COUNTRY_CODE)).thenReturn(Constants.GdprCountries.UNITED_KINGDOM);
        int getCanNode35 = featureSetConfigManager.getCanNode35(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(0, getCanNode35);
    }


    /**
     * Method to test the getCanNode35 functionality for Ducato with Feature  Availability
     */
    @Test
    public void test_GetCanNode35_DUCATO_Present() throws Exception {

        List<Integer> gdprCountries = new ArrayList<>();
        gdprCountries.add(Constants.GdprCountries.UNITED_KINGDOM);
        gdprCountries.add(Constants.GdprCountries.BRAZIL);

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.GEOLOCATION_MENU)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.COUNTRY_CODE)).thenReturn(Constants.GdprCountries.BRAZIL);
        when(mFeatureSetUtils.populateGdprCountries()).thenReturn(gdprCountries);

        int getCanNode35 = featureSetConfigManager.getCanNode35(Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(2, getCanNode35);
    }

    /**
     * Method to test the getHfrmModule functionality for COMPASS with Feature  Availability
     */
    @Test
    public void test_GetHfrmModule_COMPASS_Present() throws Exception {

        boolean getHfrmModule = featureSetConfigManager.getHfrmModule(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(true, getHfrmModule);
    }

    /**
     * Method to test the getHfrmModule functionality for COMPASS without Feature  Availability
     */
    @Test
    public void test_GetHfrmModule_COMPASS_Absent() throws Exception {

        boolean getHfrmModule = featureSetConfigManager.getHfrmModule(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getHfrmModule);
    }

    /**
     * Method to test the getHfrmModule functionality for DUV with Feature  Availability
     */
    @Test
    public void test_GetHfrmModule_DUV_Present() throws Exception {

        boolean getHfrmModule = featureSetConfigManager.getHfrmModule(Constants.VehicleModel.DUV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HANDSFREE_LIFTGATE.getFeatureId());

        Assert.assertEquals(true, getHfrmModule);
    }

    /**
     * Method to test the getHfrmModule functionality for DUV without Feature  Availability
     */
    @Test
    public void test_GetHfrmModule_DUV_Absent() throws Exception {

        boolean getHfrmModule = featureSetConfigManager.getHfrmModule(Constants.VehicleModel.DUV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_HANDSFREE_LIFTGATE.getFeatureId());

        Assert.assertEquals(false, getHfrmModule);
    }

    /**
     * Method to test the getHfrmModule functionality for TIPO
     */
    @Test
    public void test_GetHfrmModule_TIPO() throws Exception {

        boolean getHfrmModule = featureSetConfigManager.getHfrmModule(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getHfrmModule);
    }

    /**
     * Method to test the getHfrmModule functionality for Default case
     */
    @Test
    public void test_GetHfrmModule_Default() throws Exception {

        boolean getHfrmModule = featureSetConfigManager.getHfrmModule(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getHfrmModule);
    }

    /**
     * Method to test the getCountryCode functionality for WL with Feature  Availability
     */
    @Test
    public void test_GetCountryCode_WL_Present() throws Exception {

        boolean getCountryCode = featureSetConfigManager.getCountryCode(Constants.VehicleModel.WL,
                Constants.CountryCode.AFGAHANISTAN,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(true, getCountryCode);
    }

    /**
     * Method to test the getCountryCode functionality for WL without Feature  Availability
     */
    @Test
    public void test_GetCountryCode_WL_Absent() throws Exception {

        boolean getHfrmModule = featureSetConfigManager.getCountryCode(Constants.VehicleModel.WL,
                Constants.CountryCode.AUSTRALIA,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getHfrmModule);
    }

    /**
     * Method to test the getCountryCode functionality for TIPO
     */
    @Test
    public void test_GetCountryCode_TIPO() throws Exception {

        boolean getCountryCode = featureSetConfigManager.getCountryCode(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getCountryCode);
    }

    /**
     * Method to test the getCountryCode functionality for Default case
     */
    @Test
    public void test_GetCountryCode_Default() throws Exception {

        boolean getCountryCode = featureSetConfigManager.getCountryCode(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getCountryCode);
    }

    /**
     * Method to test the getAutoPowerFoldingMirrors functionality for COMPASS with Feature  Availability
     */
    @Test
    public void test_GetAutoPowerFoldingMirrors_COMPASS_Present() throws Exception {

        boolean getAutoPowerFoldingMirrors = featureSetConfigManager.getAutoPowerFoldingMirrors(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(true, getAutoPowerFoldingMirrors);
    }

    /**
     * Method to test the getAutoPowerFoldingMirrors functionality for WL without Feature  Availability
     */
    @Test
    public void test_GetAutoPowerFoldingMirrors_COMPASS_Absent() throws Exception {

        boolean getAutoPowerFoldingMirrors = featureSetConfigManager.getAutoPowerFoldingMirrors(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getAutoPowerFoldingMirrors);
    }

    /**
     * Method to test the getAutoPowerFoldingMirrors functionality for TIPO
     */
    @Test
    public void test_GetAutoPowerFoldingMirrors_TIPO() throws Exception {

        boolean getAutoPowerFoldingMirrors = featureSetConfigManager.getAutoPowerFoldingMirrors(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getAutoPowerFoldingMirrors);
    }

    /**
     * Method to test the getAutoPowerFoldingMirrors functionality for Default case
     */
    @Test
    public void test_GetAutoPowerFoldingMirrors_Default() throws Exception {

        boolean getAutoPowerFoldingMirrors = featureSetConfigManager.getAutoPowerFoldingMirrors(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getAutoPowerFoldingMirrors);
    }

    /**
     * Method to test the getMemorySystem functionality for WL with feature Availability
     */
    @Test
    public void test_GetMemorySystem_WL_WithFeature() throws Exception {

        boolean getMemorySystem = featureSetConfigManager.getMemorySystem(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(true, getMemorySystem);
    }

    /**
     * Method to test the getMemorySystem functionality for DT25 with feature Availability
     */
    @Test
    public void test_GetMemorySystem_DT25_WithFeature() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getMemorySystem = featureSetConfigManager.getMemorySystem(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId());

        Assert.assertEquals(true, getMemorySystem);
    }

    /**
     * Method to test the getMemorySystem functionality for MEMORY_SYSTEM
     */
    @Test
    public void test_GetMemorySystem() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.MEMORY_SYSTEM);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(true, getMemorySystem);
    }


    /**
     * Method to test the getAutoPowerFoldingMirrors functionality for AUTO_POWER_FOLDING_MIRRORS
     */
    @Test
    public void test_getAutoPowerFoldingMirrors() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTO_POWER_FOLDING_MIRRORS);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(true, getMemorySystem);
    }

    /**
     * Method to test the getCountryCode functionality for COUNTRY_CODE
     */
    @Test
    public void test_getCountryCode() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COUNTRY_CODE);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.CountryCode.AUSTRALIA,
                Constants.VehicleModel.WL);

        Assert.assertEquals(false, getMemorySystem);
    }

    /**
     * Method to test the getHfrmModule functionality for HFRM_MODULE
     */
    @Test
    public void test_getHfrmModule() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HFRM_MODULE);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DUV);

        Assert.assertEquals(true, getMemorySystem);
    }

    /**
     * Method to test the getProjectionModeSelection functionality for PROJECTION_MODE_SELECTION
     */
    @Test
    public void test_getProjectionModeSelection() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.PROJECTION_MODE_SELECTION);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.COUNTRY_CODE))
                .thenReturn(Constants.CountryCode.CHINA);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.COMPASS);

        Assert.assertEquals(true, getMemorySystem);
    }


    /**
     * Method to test the getForwardFacingCamera functionality for FORWARD_FACING_CAMERA
     */
    @Test
    public void test_getForwardFacingCamera() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FORWARD_FACING_CAMERA);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId());
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CVPAM_PRESENCE))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(true, getMemorySystem);
    }

    /**
     * Method to test the getSurroundViewCamera functionality for SURROUND_VIEW_CAMERA
     */
    @Test
    public void test_getSurroundViewCamera() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SURROUND_VIEW_CAMERA);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CVPAM_PRESENCE))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(true, getMemorySystem);
    }


    /**
     * Method to test the getCanNode50AndSdw functionality for CAN_NODE_50
     */
    @Test
    public void test_getCanNode50AndSdw() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_50);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.INTEGRATED_CLIMATE_TOUCHSCREEN))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.RENEGADE);

        Assert.assertEquals(true, getMemorySystem);
    }


    /**
     * Method to test the getCameraStatus functionality for CVPAM_PRESENCE
     */
    @Test
    public void test_getCameraStatus() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CVPAM_PRESENCE);
        when(mFeatureData.getId()).thenReturn(FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId());
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA))
                .thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.WL);

        Assert.assertEquals(true, getMemorySystem);
    }

    /**
     * Method to test the getVirtualWallStatus functionality for MARKET_AREA
     */
    @Test
    public void test_getVirtualWallStatus() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.MARKET_AREA);
        boolean getMemorySystem = featureSetConfigManager.getStatus(mFeatureData,
                Constants.MarketAreaProxy.LATAM,
                Constants.VehicleModel.WL);

        Assert.assertEquals(true, getMemorySystem);
    }

    /**
     * Method to test the getMemorySystem functionality for WL with feature Availability
     */
    @Test
    public void test_GetMemorySystem_WL_WithoutFeature() throws Exception {

        boolean getMemorySystem = featureSetConfigManager.getMemorySystem(Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getMemorySystem);
    }

    /**
     * Method to test the getMemorySystem functionality for COMPASS with vehicle RKE linked to memeory feature Availability
     */
    @Test
    public void test_GetMemorySystem_COMPASS_WithFeature() throws Exception {

        boolean getMemorySystem = featureSetConfigManager.getMemorySystem(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId());

        Assert.assertEquals(true, getMemorySystem);
    }

    /**
     * Method to test the getMemorySystem functionality for COMPASS with vehicle RKE linked to memeory  with no feature Availability
     */
    @Test
    public void test_GetMemorySystem_COMPASS_WithoutFeature() throws Exception {

        boolean getMemorySystem = featureSetConfigManager.getMemorySystem(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId());

        Assert.assertEquals(false, getMemorySystem);
    }

    /**
     * Method to test the getMemorySystem functionality for COMPASS with vehicle RKE linked to memeory  with no feature Availability
     */
    @Test
    public void test_GetMemorySystem_COMPASS_MirrorReverseFeature() throws Exception {

        boolean getMemorySystem = featureSetConfigManager.getMemorySystem(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TILT_MIRROR_IN_REVERSE.getFeatureId());

        Assert.assertEquals(false, getMemorySystem);
    }

    /**
     * Method to test the getMemorySystem functionality for COMPASS Default
     */
    @Test
    public void test_GetMemorySystem_COMPASS_Default() throws Exception {

        boolean getMemorySystem = featureSetConfigManager.getMemorySystem(Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getMemorySystem);
    }

    /**
     * Method to test the getMemorySystem functionality for COMPASS Default
     */
    @Test
    public void test_GetMemorySystem_TIPO_Default() throws Exception {

        boolean getMemorySystem = featureSetConfigManager.getMemorySystem(Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getMemorySystem);
    }

    /**
     * Method to test the getMemorySystem functionality for COMPASS Default
     */
    @Test
    public void test_GetMemorySystem_Default() throws Exception {

        boolean getMemorySystem = featureSetConfigManager.getMemorySystem(Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getMemorySystem);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for COMPASS With Feature New speed Zone  Present
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_Ducato_Present() throws Exception {

        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for DUCATO With Feature New speed Zone Absent
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_Ducato_Absent() throws Exception {

        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for COMPASS With Feature  traffic Sign recognition
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_COMPASS_Present() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU))
                .thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for COMPASS With Feature  traffic Sign recognition
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_COMPASS_Absent() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU))
                .thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for COMPASS With Feature Intelligent Speed Function menu
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_WL_Present() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.INTELLIGENT_SPEED_FUNCTION))
                .thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for WL Without Feature Intelligent Speed Function menu
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_WL_Absent() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.INTELLIGENT_SPEED_FUNCTION))
                .thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for TIPO With Feature Intelligent Speed Function menu
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_TIPO_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.INTELLIGENT_SPEED_FUNCTION_MENU))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());
        Assert.assertEquals(true, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for TIPO Without Feature Intelligent Speed Function menu
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_TIPO_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.INTELLIGENT_SPEED_FUNCTION_MENU))
                .thenReturn(Constants.FeatureAvailability.ABSENT);
        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());
        Assert.assertEquals(false, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for TIPO
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_TIPO() throws Exception {

        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getIntelligentSpeedFunctionMenu functionality for Default
     */
    @Test
    public void test_GetIntelligentSpeedFunctionMenu_Default() throws Exception {

        boolean getIntelligentSpeedFunctionMenu = featureSetConfigManager.getIntelligentSpeedFunctionMenu(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getIntelligentSpeedFunctionMenu);
    }

    /**
     * Method to test the getAutoVehHoldMenu functionality for 500BEV with Feature Availability
     */
    @Test
    public void test_GetAutoVehHoldMenu_500BEV_Present() throws Exception {

        boolean getAutoVehHoldMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getAutoVehHoldMenu);
    }

    /**
     * Method to test the getAutoVehHoldMenu functionality for 500BEV without Feature Availability
     */
    @Test
    public void test_GetAutoVehHoldMenu_500BEV_Absent() throws Exception {

        boolean getAutoVehHoldMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getAutoVehHoldMenu);
    }

    /**
     * Method to test the getAutoVehHoldMenu functionality for TIPO
     */
    @Test
    public void test_GetAutoVehHoldMenu_TIPO_Absent() throws Exception {

        boolean getAutoVehHoldMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getAutoVehHoldMenu);
    }

    /**
     * Method to test the getAutoVehHoldMenu functionality for Deafult case
     */
    @Test
    public void test_GetAutoVehHoldMenu_Default() throws Exception {

        boolean getAutoVehHoldMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getAutoVehHoldMenu);
    }

    /**
     * Method to test the getDriverDrowsyAlert functionality for DUCATO with Feature Present
     */
    @Test
    public void test_GetDriverDrowsyAlert_DUCATO_Present() throws Exception {

        boolean getDriverDrowsyAlert = featureSetConfigManager.getDriverDrowsyAlert(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getDriverDrowsyAlert);
    }

    /**
     * Method to test the getDriverDrowsyAlert functionality for DUCATO with Feature Present Absent
     */
    @Test
    public void test_GetDriverDrowsyAlert_DUCATO_Absent() throws Exception {

        boolean getDriverDrowsyAlert = featureSetConfigManager.getDriverDrowsyAlert(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getDriverDrowsyAlert);
    }

    /**
     * Method to test the getDriverDrowsyAlert functionality for COMPASS with IPCVP Feature
     */
    @Test
    public void test_GetDriverDrowsyAlert_COMPASS_IPCVP() throws Exception {

        boolean getDriverDrowsyAlert = featureSetConfigManager.getDriverDrowsyAlert(
                Constants.VehicleModel.COMPASS,
                Constants.DriverDrowsyAlert.IPCVP,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getDriverDrowsyAlert);
    }

    /**
     * Method to test the getDriverDrowsyAlert functionality for COMPASS with not IPCVP Feature
     */
    @Test
    public void test_GetDriverDrowsyAlert_COMPASS_NotIPCVP() throws Exception {

        boolean getDriverDrowsyAlert = featureSetConfigManager.getDriverDrowsyAlert(
                Constants.VehicleModel.COMPASS,
                Constants.DriverDrowsyAlert.VP,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getDriverDrowsyAlert);
    }

    /**
     * Method to test the getDriverDrowsyAlert functionality for WL with IPCVP Feature
     */
    @Test
    public void test_GetDriverDrowsyAlert_WL_IPCVP() throws Exception {

        boolean getDriverDrowsyAlert = featureSetConfigManager.getDriverDrowsyAlert(
                Constants.VehicleModel.WL,
                Constants.DriverDrowsyAlert.IPCVP,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getDriverDrowsyAlert);
    }

    /**
     * Method to test the getDriverDrowsyAlert functionality for COMPASS for other case
     */
    @Test
    public void test_GetDriverDrowsyAlert_WL_OtherCase() throws Exception {

        boolean getDriverDrowsyAlert = featureSetConfigManager.getDriverDrowsyAlert(
                Constants.VehicleModel.WL,
                2,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getDriverDrowsyAlert);
    }

    /**
     * Method to test the getDriverDrowsyAlert functionality for TIPO
     */
    @Test
    public void test_GetDriverDrowsyAlert_TIPO() throws Exception {

        boolean getDriverDrowsyAlert = featureSetConfigManager.getDriverDrowsyAlert(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getDriverDrowsyAlert);
    }

    /**
     * Method to test the getDriverDrowsyAlert functionality for Default case
     */
    @Test
    public void test_GetDriverDrowsyAlert_Default() throws Exception {

        boolean getDriverDrowsyAlert = featureSetConfigManager.getDriverDrowsyAlert(
                Constants.VehicleModel.UNKNOWN,
                Constants.DriverDrowsyAlert.IPCVP,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getDriverDrowsyAlert);
    }

    /**
     * Method to test the getAutoMenu functionality for 500BEV with Feature availability present
     */
    @Test
    public void test_GetAutoOnComfortMenu_500BEV_Present() throws Exception {

        boolean getAutoOnComfortMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getAutoOnComfortMenu);
    }

    /**
     * Method to test the getAutoMenu functionality for 500BEV with Feature availability Absent
     */
    @Test
    public void test_GetAutoOnComfortMenu_500BEV_Absent() throws Exception {

        boolean getAutoOnComfortMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getAutoOnComfortMenu);
    }

    /**
     * Method to test the getAutoMenu functionality for TIPO
     */
    @Test
    public void test_GetAutoOnComfortMenu_TIPO() throws Exception {

        boolean getAutoOnComfortMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getAutoOnComfortMenu);
    }

    /**
     * Method to test the getAutoMenu functionality for Default case
     */
    @Test
    public void test_GetAutoOnComfortMenu_Default() throws Exception {

        boolean getAutoOnComfortMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getAutoOnComfortMenu);
    }

    /**
     * Method to test the getLaneAssist functionality for Wl and with active lane Management
     */
    @Test
    public void test_GetLaneAssist_WL_ActiveLane() throws Exception {

        boolean getLaneAssist = featureSetConfigManager.getLaneAssist(
                Constants.VehicleModel.WL,
                Constants.LaneAssistLevel.ACTIVE_LANE_MANAGEMENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getLaneAssist);
    }

    /**
     * Method to test the getLaneAssist functionality for Wl and with  no active lane Management
     */
    @Test
    public void test_GetLaneAssist_WL_NOActiveLane() throws Exception {

        boolean getLaneAssist = featureSetConfigManager.getLaneAssist(
                Constants.VehicleModel.WL,
                Constants.LaneAssistLevel.LANE_DEPARTURE_WARING,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getLaneAssist);
    }

    /**
     * Method to test the getLaneAssist functionality for COMPASS and with active lane Management
     */
    @Test
    public void test_GetLaneAssist_COMPASS_ActiveLane() throws Exception {

        boolean getLaneAssist = featureSetConfigManager.getLaneAssist(
                Constants.VehicleModel.COMPASS,
                Constants.LaneAssistLevel.ACTIVE_LANE_MANAGEMENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getLaneAssist);
    }

    /**
     * Method to test the getLaneAssist functionality for COMPASS and with  no active lane Management
     */
    @Test
    public void test_GetLaneAssist_COMPASS_NOActiveLane() throws Exception {

        boolean getLaneAssist = featureSetConfigManager.getLaneAssist(
                Constants.VehicleModel.COMPASS,
                Constants.LaneAssistLevel.LANE_DEPARTURE_WARING,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getLaneAssist);
    }

    /**
     * Method to test the getLaneAssist functionality for TIPO
     */
    @Test
    public void test_GetLaneAssist_TIPO() throws Exception {

        boolean getLaneAssist = featureSetConfigManager.getLaneAssist(
                Constants.VehicleModel.TIPO,
                Constants.LaneAssistLevel.LANE_DEPARTURE_WARING,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getLaneAssist);
    }

    /**
     * Method to test the getLaneAssist functionality for Default case
     */
    @Test
    public void test_GetLaneAssist_Default() throws Exception {

        boolean getLaneAssist = featureSetConfigManager.getLaneAssist(
                Constants.VehicleModel.UNKNOWN,
                Constants.LaneAssistLevel.LANE_DEPARTURE_WARING,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getLaneAssist);
    }

    /**
     * Method to test the getSoundhornRemoteStartMenu functionality for RENEGADE with Feature Availability Present
     */
    @Test
    public void test_GetSoundhornRemoteStartMenu_RENEGADE_Present() throws Exception {

        boolean getSoundhornRemoteStartMenu = featureSetConfigManager.getSoundhornRemoteStartMenu(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(true, getSoundhornRemoteStartMenu);
    }

    /**
     * Method to test the getSoundhornRemoteStartMenu functionality for RENEGADE with no Feature Availability Present
     */
    @Test
    public void test_GetSoundhornRemoteStartMenu_RENEGADE_Absent() throws Exception {

        boolean getSoundhornRemoteStartMenu = featureSetConfigManager.getSoundhornRemoteStartMenu(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getSoundhornRemoteStartMenu);
    }


    /**
     * Method to test the getSoundhornRemoteStartMenu functionality for TIPO
     */
    @Test
    public void test_GetSoundhornRemoteStartMenu_TIPO() throws Exception {

        boolean getSoundhornRemoteStartMenu = featureSetConfigManager.getSoundhornRemoteStartMenu(
                Constants.VehicleModel.TIPO,
                Constants.LaneAssistLevel.LANE_DEPARTURE_WARING,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getSoundhornRemoteStartMenu);
    }

    /**
     * Method to test the getSoundhornRemoteStartMenu functionality for Default case
     */
    @Test
    public void test_GetSoundhornRemoteStartMenu_Default() throws Exception {

        boolean getSoundhornRemoteStartMenu = featureSetConfigManager.getSoundhornRemoteStartMenu(
                Constants.VehicleModel.UNKNOWN,
                Constants.LaneAssistLevel.LANE_DEPARTURE_WARING,
                FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId());

        Assert.assertEquals(false, getSoundhornRemoteStartMenu);
    }

    /**
     * Method to test the getTwilightSensor functionality for DUCATO with Headlight sensitivity feature
     */
    @Test
    public void test_GetTwilightSensor_DUCATO_Present() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHT_SENSITIVITY.getFeatureId());

        Assert.assertEquals(true, getTwilightSensor);
    }

    /**
     * Method to test the getTwilightSensor functionality for DUCATO with no Headlight sensitivity feature
     */
    @Test
    public void test_GetTwilightSensor_DUCATO_Absent() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHT_SENSITIVITY.getFeatureId());

        Assert.assertEquals(false, getTwilightSensor);
    }

    /**
     * Method to test the getTwilightSensor functionality for DUCATO with Headlight Wiper feature
     */
    @Test
    public void test_GetTwilightSensor_DUCATO_HeadlightWiper() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId());

        Assert.assertEquals(false, getTwilightSensor);
    }

    /**
     * Method to test the getTwilightSensor functionality for DUCATO Default case
     */
    @Test
    public void test_GetTwilightSensor_DUCATO_Default() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getTwilightSensor);
    }

    /**
     * Method to test the getTwilightSensor functionality for WL with Headlight Wiper feature
     */
    @Test
    public void test_GetTwilightSensor_WL_Present() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId());

        Assert.assertEquals(false, getTwilightSensor);
    }

    /**
     * Method to test the getTwilightSensor functionality for WL without Headlight Wiper feature
     */
    @Test
    public void test_GetTwilightSensor_WL_Absent() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId());

        Assert.assertEquals(false, getTwilightSensor);
    }

    /**
     * Method to test the getTwilightSensor functionality for WL with Headlight sensitivity feature
     */
    @Test
    public void test_GetTwilightSensor_WL_HeadlightSensitivity() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHT_SENSITIVITY.getFeatureId());

        Assert.assertEquals(false, getTwilightSensor);
    }


    /**
     * Method to test the getTwilightSensor functionality for WL Default case
     */
    @Test
    public void test_GetTwilightSensor_WL_Default() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getTwilightSensor);
    }

    /**
     * Method to test the getTwilightSensor functionality for TIPO
     */
    @Test
    public void test_GetTwilightSensor_TIPO() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getTwilightSensor);
    }

    /**
     * Method to test the getTwilightSensor functionality for Default case
     */
    @Test
    public void test_GetTwilightSensor_Default() throws Exception {

        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getTwilightSensor);
    }

    /**
     * Method to test the getExternalTemperatureSensor functionality for TIPO Fetaure Availability present
     */
    @Test
    public void test_GetExternalTemperatureSensor_TIPO_Present() throws Exception {

        boolean getExternalTemperatureSensor = featureSetConfigManager.getExternalTemperatureSensor(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(true, getExternalTemperatureSensor);
    }

    /**
     * Method to test the getExternalTemperatureSensor functionality for TIPO Fetaure Availability absent
     */
    @Test
    public void test_GetExternalTemperatureSensor_TIPO_Absent() throws Exception {

        boolean getExternalTemperatureSensor = featureSetConfigManager.getExternalTemperatureSensor(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getExternalTemperatureSensor);
    }

    /**
     * Method to test the getExternalTemperatureSensor functionality for STRADA
     */
    @Test
    public void test_GetExternalTemperatureSensor_STRADA() throws Exception {

        boolean getExternalTemperatureSensor = featureSetConfigManager.getExternalTemperatureSensor(
                Constants.VehicleModel.STRADA,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getExternalTemperatureSensor);
    }

    /**
     * Method to test the getExternalTemperatureSensor functionality for Default case
     */
    @Test
    public void test_GetExternalTemperatureSensor_Default() throws Exception {

        boolean getExternalTemperatureSensor = featureSetConfigManager.getExternalTemperatureSensor(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getExternalTemperatureSensor);
    }

    /**
     * Method to test the getExternalTemperatureSensor functionality for DT25
     */
    @Test
    public void test_GetExternalTemperatureSensor_DT25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getExternalTemperatureSensor = featureSetConfigManager.getExternalTemperatureSensor(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_EXTERNAL_TEMPERATURE_SENSOR.getFeatureId());

        Assert.assertEquals(true, getExternalTemperatureSensor);
    }

    /**
     * Method to test the getAutonomyLevel functionality for COMPASS with autonomy level 2
     */
    @Test
    public void test_GetAutonomyLevel_COMPASS_l2() throws Exception {

        boolean getAutonomyLevel = featureSetConfigManager.getAutonomyLevel(
                Constants.VehicleModel.COMPASS,
                Constants.AutonomyLevel.LEVEL_2,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(true, getAutonomyLevel);
    }

    /**
     * Method to test the getAutonomyLevel functionality for COMPASS with autonomy level 2
     */
    @Test
    public void test_GetAutonomyLevel_COMPASS_l1() throws Exception {

        boolean getAutonomyLevel = featureSetConfigManager.getAutonomyLevel(
                Constants.VehicleModel.COMPASS,
                Constants.AutonomyLevel.LEVEL_1,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getAutonomyLevel);
    }


    /**
     * Method to test the getAutonomyLevel functionality for TIPO
     */
    @Test
    public void test_GetAutonomyLevel_TIPO() throws Exception {

        boolean getAutonomyLevel = featureSetConfigManager.getAutonomyLevel(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getAutonomyLevel);
    }

    /**
     * Method to test the getAutonomyLevel functionality for Default case
     */
    @Test
    public void test_GetAutonomyLevel_Default() throws Exception {

        boolean getAutonomyLevel = featureSetConfigManager.getAutonomyLevel(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getAutonomyLevel);
    }

    /**
     * Method to test the getClimateType functionality for RENEGADE with auto temperature feature & Automatic type
     */
    @Test
    public void test_GetClimateType_RENEGADE_Automatic() throws Exception {

        boolean getClimateType = featureSetConfigManager.getClimateType(
                Constants.VehicleModel.RENEGADE,
                Constants.ClimateType.AUTOMATIC,
                FeatureSet.FEATURE_VEHICLE_AUTO_TEMPERATURE.getFeatureId());

        Assert.assertEquals(true, getClimateType);
    }

    /**
     * Method to test the getClimateType functionality for RENEGADE with auto temperature feature & unAutomatic type
     */
    @Test
    public void test_GetClimateType_RENEGADE_UnAutomatic() throws Exception {

        boolean getClimateType = featureSetConfigManager.getClimateType(
                Constants.VehicleModel.RENEGADE,
                Constants.ClimateType.ABSENT,
                FeatureSet.FEATURE_VEHICLE_AUTO_TEMPERATURE.getFeatureId());

        Assert.assertEquals(false, getClimateType);
    }

    /**
     * Method to test the getClimateType functionality for TIPO
     */
    @Test
    public void test_GetClimateType_TIPO() throws Exception {

        boolean getClimateType = featureSetConfigManager.getClimateType(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getClimateType);
    }

    /**
     * Method to test the getClimateType functionality for Default case
     */
    @Test
    public void test_GetClimateType_Default() throws Exception {

        boolean getClimateType = featureSetConfigManager.getClimateType(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getClimateType);
    }

    /**
     * Method to test the getFuelType functionality for WL
     */
    @Test
    public void test_GetFuelType_WL() throws Exception {

        boolean getFuelType = featureSetConfigManager.getFuelType(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(true, getFuelType);
    }

    /**
     * Method to test the getFuelType functionality for TIPO
     */
    @Test
    public void test_GetFuelType_TIPO() throws Exception {

        boolean getFuelType = featureSetConfigManager.getFuelType(
                Constants.VehicleModel.TIPO,
                Constants.FuelType.GPL,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getFuelType);
    }

    /**
     * Method to test the getFuelType functionality for DUCATO with not fuel type GPL/CNG
     */
    @Test
    public void test_GetFuelType_DUCATO_NotCNG() throws Exception {

        boolean getFuelType = featureSetConfigManager.getFuelType(
                Constants.VehicleModel.DUCATO,
                Constants.FuelType.DIESEL,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(true, getFuelType);
    }

    /**
     * Method to test the getFuelType functionality for DUCATO with fuel type GPL/CNG
     */
    @Test
    public void test_GetFuelType_DUCATO_GPL() throws Exception {

        boolean getFuelType = featureSetConfigManager.getFuelType(
                Constants.VehicleModel.DUCATO,
                Constants.FuelType.GPL,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getFuelType);
    }

    /**
     * Method to test the getFuelType functionality for Default case
     */
    @Test
    public void test_GetFuelType_Default() throws Exception {

        boolean getFuelType = featureSetConfigManager.getFuelType(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getFuelType);
    }

    /**
     * Method to test the getFuelType functionality for DT25
     */
    @Test
    public void test_GetFuelType_DT25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getFuelType = featureSetConfigManager.getFuelType(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_FUEL_TYPE.getFeatureId());

        Assert.assertEquals(true, getFuelType);
    }

    /**
     * Method to test the getHeatedSteeringWheel functionality for RENEGADE or Heated Steering Wheel - Feature Availability Present
     */
    @Test
    public void test_GetHeatedSteeringWheel_RENEGADE() throws Exception {

        boolean getHeatedSteeringWheel = featureSetConfigManager.getHeatedSteeringWheel(
                Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId());

        Assert.assertEquals(true, getHeatedSteeringWheel);
    }

    /**
     * Method to test the getHeatedSteeringWheel functionality for TIPO
     */
    @Test
    public void test_GetHeatedSteeringWheel_TIPO() throws Exception {

        boolean getHeatedSteeringWheel = featureSetConfigManager.getHeatedSteeringWheel(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId());

        Assert.assertEquals(false, getHeatedSteeringWheel);
    }

    /**
     * Method to test the getHeatedSteeringWheel functionality for Default case
     */
    @Test
    public void test_GetHeatedSteeringWheel_Default() throws Exception {

        boolean getHeatedSteeringWheel = featureSetConfigManager.getHeatedSteeringWheel(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId());

        Assert.assertEquals(false, getHeatedSteeringWheel);
    }

    /**
     * Method to test the getCooledSeats functionality for RENEGADE with Pass Vented Seat feature
     */
    @Test
    public void test_GetCooledSeats_RENEGADE() throws Exception {

        boolean getCooledSeats = featureSetConfigManager.getCooledSeats(
                Constants.VehicleModel.COMPASS,
                Constants.CooledSeats.FRONT_AND_REAR_SEATS,
                FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId());

        Assert.assertEquals(true, getCooledSeats);
    }

    /**
     * Method to test the getCooledSeats functionality for TIPO
     */
    @Test
    public void test_GetCooledSeats_TIPO() throws Exception {

        boolean getCooledSeats = featureSetConfigManager.getCooledSeats(
                Constants.VehicleModel.TIPO,
                Constants.CooledSeats.FRONT_AND_REAR_SEATS,
                FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId());

        Assert.assertEquals(false, getCooledSeats);
    }

    /**
     * Method to test the getCooledSeats functionality for Default case
     */
    @Test
    public void test_GetCooledSeats_Default() throws Exception {

        boolean getCooledSeats = featureSetConfigManager.getCooledSeats(
                Constants.VehicleModel.UNKNOWN,
                Constants.CooledSeats.FRONT_AND_REAR_SEATS,
                FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId());

        Assert.assertEquals(false, getCooledSeats);
    }

    /**
     * Method to test the getRearCamera functionality for WL for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_WL_BackupCam_FrontRear() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CVPAM_PRESENCE)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.WL,
                Constants.CooledSeats.FRONT_AND_REAR_SEATS,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for COMPASS for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_COMPASS_BackupCam_FrontRear() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.COMPASS,
                Constants.CooledSeats.FRONT_AND_REAR_SEATS,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for DUCATO for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_DUCATO_BackupCam_PRESENT() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.PRESENT);


        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for DUCATO for Camera RVS Swing Door feature
     */
    @Test
    public void test_GetRearCamera_DUCATO_RVCSwingDoor_PRESENT() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_RVC_SWING_DOORS_CHECK.getFeatureId());
        Assert.assertEquals(false, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for DUCATO for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_DUCATO_BackupCam_ABSENT() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.ABSENT);


        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for ARGOX for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_ARGOX_BackupCam_PRESENT() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.PRESENT);


        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.ARGOX,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for ARGOX for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_ARGOX_BackupCam_ABSENT() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.ABSENT);


        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.ARGOX,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for FASTBACK for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_FASTBACK_BackupCam_PRESENT() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.PRESENT);


        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.FASTBACK,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for FASTBACK for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_FASTBACK_BackupCam_ABSENT() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.ABSENT);


        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.FASTBACK,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for DUV for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_DUV_BackupCam_PRESENT() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.PRESENT);


        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.DUV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for DUV for Camera Backup feature
     */
    @Test
    public void test_GetRearCamera_DUV_BackupCam_ABSENT() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON)).thenReturn(Constants.FeatureAvailability.ABSENT);


        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.DUV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getRearCamera);
    }

    /**
     * Method to test the getRearCamera functionality for TIPO
     */
    @Test
    public void test_GetRearCamera_TIPO() throws Exception {

        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.TIPO,
                Constants.CooledSeats.FRONT_AND_REAR_SEATS,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getRearCamera);
    }

    /**
     * Method to test the get backup cam
     */
    @Test
    public void test_GetRearCamera_Renegade() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(22);
        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.RENEGADE,
                1,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getRearCamera);
    }

    /**
     * Method to test the get Promaster
     */
    @Test
    public void test_GetRearCamera_Promaster() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(1);
        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.PROMASTER,
                1,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getRearCamera);
    }



    /**
     * Method to test the getRearCamera functionality for Default
     */
    @Test
    public void test_GetRearCamera_Default() throws Exception {

        boolean getRearCamera = featureSetConfigManager.getRearCamera(
                Constants.VehicleModel.UNKNOWN,
                Constants.CooledSeats.FRONT_AND_REAR_SEATS,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getRearCamera);
    }

    /**
     * Method to test the getAutoParkBrakeMenu functionality for DUCATO - Feature Availability present
     */
    @Test
    public void test_GetAutoParkBrakeMenu_DUCATO_Present() throws Exception {

        boolean getAutoParkBrakeMenu = featureSetConfigManager.getAutoParkBrakeMenu(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getAutoParkBrakeMenu);
    }

    /**
     * Method to test the getAutoParkBrakeMenu functionality for DUCATO - Feature Availability absent
     */
    @Test
    public void test_GetAutoParkBrakeMenu_DUCATO_Absent() throws Exception {

        boolean getAutoParkBrakeMenu = featureSetConfigManager.getAutoParkBrakeMenu(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getAutoParkBrakeMenu);
    }

    /**
     * Method to test the getAutoParkBrakeMenu functionality for TIPO
     */
    @Test
    public void test_GetAutoParkBrakeMenu_TIPO() throws Exception {

        boolean getAutoParkBrakeMenu = featureSetConfigManager.getAutoParkBrakeMenu(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getAutoParkBrakeMenu);
    }

    /**
     * Method to test the getAutoParkBrakeMenu functionality for Default
     */
    @Test
    public void test_GetAutoParkBrakeMenu_Default() throws Exception {

        boolean getAutoParkBrakeMenu = featureSetConfigManager.getAutoParkBrakeMenu(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getAutoParkBrakeMenu);
    }

    /**
     * Method to test the getAmbientLightingFunction functionality for RENEGADE - Ambient Dimmer Switch
     */
    @Test
    public void test_GetAmbientLightingFunction_RENEGADE_AmbientDimmer() throws Exception {

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.AMBIENT_DIMMER_SWITCH)).thenReturn(Constants.FeatureAvailability.ABSENT);
        boolean getAmbientLightingFunction = featureSetConfigManager.getAmbientLightingFunction(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getAmbientLightingFunction);
    }

    /**
     * Method to test the getAmbientLightingFunction functionality for RENEGADE - without Ambient Dimmer Switch
     */
    @Test
    public void test_GetAmbientLightingFunction_RENEGADE() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.AMBIENT_DIMMER_SWITCH)).thenReturn(Constants.FeatureAvailability.ABSENT);
        boolean getAmbientLightingFunction = featureSetConfigManager.getAmbientLightingFunction(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getAmbientLightingFunction);
    }

    /**
     * Method to test the getAmbientLightingFunction functionality for TIPO
     */
    @Test
    public void test_GetAmbientLightingFunction_TIPO() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        boolean getAmbientLightingFunction = featureSetConfigManager.getAmbientLightingFunction(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getAmbientLightingFunction);
    }

    /**
     * Method to test the getAmbientLightingFunction functionality for Default
     */
    @Test
    public void test_GetAmbientLightingFunction_Default() throws Exception {

        boolean getAmbientLightingFunction = featureSetConfigManager.getAmbientLightingFunction(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getAmbientLightingFunction);
    }

    /**
     * Method to test the getRemoteDoorUnlockMenu functionality for RENEGADE - Feature Availability Present
     */
    @Test
    public void test_GetRemoteDoorUnlockMenu_RENEGADE_Present() throws Exception {

        boolean getRemoteDoorUnlockMenu = featureSetConfigManager.getRemoteDoorUnlockMenu(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getRemoteDoorUnlockMenu);
    }

    /**
     * Method to test the getRemoteDoorUnlockMenu functionality for RENEGADE - Feature Availability Absent
     */
    @Test
    public void test_GetRemoteDoorUnlockMenu_RENEGADE_Absent() throws Exception {

        boolean getRemoteDoorUnlockMenu = featureSetConfigManager.getRemoteDoorUnlockMenu(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getRemoteDoorUnlockMenu);
    }

    /**
     * Method to test the getRemoteDoorUnlockMenu functionality for TIPO
     */
    @Test
    public void test_GetRemoteDoorUnlockMenu_TIPO() throws Exception {

        boolean getRemoteDoorUnlockMenu = featureSetConfigManager.getRemoteDoorUnlockMenu(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getRemoteDoorUnlockMenu);
    }

    /**
     * Method to test the getRemoteDoorUnlockMenu functionality for Default case
     */
    @Test
    public void test_GetRemoteDoorUnlockMenu_Default() throws Exception {

        boolean getRemoteDoorUnlockMenu = featureSetConfigManager.getRemoteDoorUnlockMenu(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getRemoteDoorUnlockMenu);
    }

    /**
     * Method to test the getDrlMenuEnable functionality for RENEGADE with Feature enabled
     */
    @Test
    public void test_GetDrlMenuEnable_RENEGADE_Enabled() throws Exception {

        boolean getDrlMenuEnable = featureSetConfigManager.getDrlMenuEnable(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureEnableState.ENABLED,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getDrlMenuEnable);
    }

    /**
     * Method to test the getDrlMenuEnable functionality for RENEGADE with Feature disenabled
     */
    @Test
    public void test_GetDrlMenuEnable_RENEGADE_Disenabled() throws Exception {

        boolean getDrlMenuEnable = featureSetConfigManager.getDrlMenuEnable(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureEnableState.DISABLED,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getDrlMenuEnable);
    }

    /**
     * Method to test the getDrlMenuEnable functionality for TIPO
     */
    @Test
    public void test_GetDrlMenuEnable_TIPO() throws Exception {

        boolean getDrlMenuEnable = featureSetConfigManager.getDrlMenuEnable(
                Constants.VehicleModel.TIPO,
                Constants.FeatureEnableState.DISABLED,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getDrlMenuEnable);
    }

    /**
     * Method to test the getDrlMenuEnable functionality for Default
     */
    @Test
    public void test_GetDrlMenuEnable_Default() throws Exception {

        boolean getDrlMenuEnable = featureSetConfigManager.getDrlMenuEnable(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureEnableState.DISABLED,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(false, getDrlMenuEnable);
    }

    /**
     * Method to test the getDrlMenuEnable functionality for DT25
     */
    @Test
    public void test_GetDrlMenuEnable_DT25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getDrlMenuEnable = featureSetConfigManager.getDrlMenuEnable(
                Constants.VehicleModel.DT,
                Constants.FeatureEnableState.ENABLED,
                FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());
        Assert.assertEquals(true, getDrlMenuEnable);
    }

    /**
     * Method to test the getOdounitsChange functionality for 500BEV for Speed odo units change
     */
    @Test
    public void test_GetOdounitsChange_500BEV_Present() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(true, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for 500BEV for Speed odo units change - Feature Availability Absent
     */
    @Test
    public void test_GetOdounitsChange_500BEV_Absent() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for 500BEV for EV Consumption unit - Feature Availability Present
     */
    @Test
    public void test_GetOdounitsChange_500BEV_Consump_Present() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HYBRID_TYPE)).thenReturn(Constants.HybridType.BATTERY_ELECTRIC_VEHICLE);

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId());

        Assert.assertEquals(true, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for 500BEV for EV Consumption unit - Feature Availability Absent
     */
    @Test
    public void test_GetOdounitsChange_500BEV_Consump_Absent() throws Exception {

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HYBRID_TYPE)).thenReturn(Constants.HybridType.BATTERY_ELECTRIC_VEHICLE);

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for 500BEV for Default case
     */
    @Test
    public void test_GetOdounitsChange_500BEV_Default() throws Exception {

        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.HYBRID_TYPE)).thenReturn(Constants.HybridType.BATTERY_ELECTRIC_VEHICLE);

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.F500BEV,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for WL for Speed odo units change
     */
    @Test
    public void test_GetOdounitsChange_WL_ODSUnit() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(true, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for 500BEV for Consumption Unit
     */
    @Test
    public void test_GetOdounitsChange_WL_ConsumUnit() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for WL Default case
     */
    @Test
    public void test_GetOdounitsChange_WL_Default() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for RENEGADE for Distance Ods Unit Change Present
     */
    @Test
    public void test_GetOdounitsChange_RENEGADE_ODSUnit_Present() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(true, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for RENEGADE for Distance Ods Unit Change Absent
     */
    @Test
    public void test_GetOdounitsChange_RENEGADE_ODSUnit_Absent() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for RENEGADE for EV Consumption Unit
     */
    @Test
    public void test_GetOdounitsChange_RENEGADE_ConsumUnit() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for RENEGADE for Default case
     */
    @Test
    public void test_GetOdounitsChange_RENEGADE_Default() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for TIPO
     */
    @Test
    public void test_GetOdounitsChange_TIPO() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for DUCATO for Speed ODS Unit change
     */
    @Test
    public void test_GetOdounitsChange_DUCATO_ODSUnit_Present() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(true, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for DUCATO for Speed ODS Unit change
     */
    @Test
    public void test_GetOdounitsChange_DUCATO_ODSUnit_Absent() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for DUCATO for EV Consunption Unit
     */
    @Test
    public void test_GetOdounitsChange_DUCATO_ConsumUnit() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for DUCATO for Default case
     */
    @Test
    public void test_GetOdounitsChange_DUCATO_Default() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for Default case
     */
    @Test
    public void test_GetOdounitsChange_Default() throws Exception {

        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.UNKNOWN,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId());

        Assert.assertEquals(false, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for DT25
     */
    @Test
    public void test_GetOdounitsChange_DT25_Distance() throws Exception {

        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(true, getOdounitsChange);
    }

    /**
     * Method to test the getOdounitsChange functionality for DT25
     */
    @Test
    public void test_GetOdounitsChange_DT25() throws Exception {

        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getOdounitsChange = featureSetConfigManager.getOdounitsChange(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(true, getOdounitsChange);
    }

    /**
     * Method to test the getbrandConfiguration2 functionality for TIPO
     */
    @Test
    public void test_GetbrandConfiguration2_Default() throws Exception {

        boolean getbrandConfiguration2 = featureSetConfigManager.getbrandConfiguration2(
                Constants.VehicleModel.TIPO,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId());

        Assert.assertEquals(true, getbrandConfiguration2);
    }

    /**
     * Method to test the getbrandConfiguration2 functionality for TIPO
     */
    @Test
    public void test_GetbrandConfiguration2_Rengade() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(5);
        boolean getbrandConfiguration2 = featureSetConfigManager.getbrandConfiguration2(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId());

        Assert.assertEquals(true, getbrandConfiguration2);
    }


    /**
     * Method to test the getbrandConfiguration2 functionality for TIPO
     */
    @Test
    public void test_getAlternateRearBlower() throws Exception {
        int alternateRearBlower = featureSetConfigManager.getAlternateRearBlower(
                Constants.VehicleModel.DUV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId());

        Assert.assertEquals(1, alternateRearBlower);
    }

    /**
     * Method to test the getRearSeatReminderAlert functionality for DT25
     */
    @Test
    public void test_getRearSeatReminderAlert_wl() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        int rearSeatReminderAlert_wl = featureSetConfigManager.getRearSeatReminderAlert_wl(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_REAR_SEAT_REMIND_ALERT.getFeatureId());

        Assert.assertEquals(1, rearSeatReminderAlert_wl);
    }

    /**
     * Method to test the getUtilityLighting functionality for DT25
     */
    @Test
    public void test_getUtilityLighting() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        int utilityLighting = featureSetConfigManager.getRearGuidanceLightsWithCargoLights(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_REAR_GUIDANCE_LIGHT_STATUS.getFeatureId());
        Assert.assertEquals(1, utilityLighting);
    }

    /**
     * Method to test the getStatus functionality for Compass - driver heated seats -front_and_rear_seats Vehicle Feature
     * CACAQ-11111 modified compass condtion
     */
    @Test
    public void test_GetCompassDriverHeatedSeats() {
        boolean getDefaultValue = featureSetConfigManager.getHeatedSeats(Constants.VehicleModel.COMPASS,
                Constants.HeatedSeats.FRONT_AND_REAR_SEATS, FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Compass - driver heated seats -front_and_rear_seats Vehicle Feature
     * CACAQ-11111 modified compass condtion
     */
    @Test
    public void test_GetCompassPassHeatedSeats() {
        boolean getDefaultValue = featureSetConfigManager.getHeatedSeats(Constants.VehicleModel.COMPASS,
                Constants.HeatedSeats.FRONT_SEATS, FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }


    /**
     * Method to test the GeographicalRegion functionality for SE_ASIA
     * CACAQ-11082
     */
    @Test
    public void test_GeographicalRegion_SE_ASIA() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.getGeographicalRegion(155)).thenReturn(Constants.GeographicalRegion.SE_ASIA);
        int geographicalRegion = featureSetConfigManager.getGeographicalRegion(
                Constants.VehicleModel.TIPO,
                155,
                FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());

        Assert.assertEquals(10, geographicalRegion);
    }

    /**
     * Method to test the GeographicalRegion functionality for OCEANIA
     * CACAQ-11082
     */
    @Test
    public void test_GeographicalRegion_OCEANIA() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.getGeographicalRegion(138)).thenReturn(Constants.GeographicalRegion.OCEANIA);
        int geographicalRegion = featureSetConfigManager.getGeographicalRegion(
                Constants.VehicleModel.F500BEV,
                138,
                FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());

        Assert.assertEquals(14, geographicalRegion);
    }


    /**
     * Method to test the GeographicalRegion functionality for CHINA
     * CACAQ-11082
     */
    @Test
    public void test_GeographicalRegion_CHINA() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.getGeographicalRegion(91)).thenReturn(Constants.GeographicalRegion.CHINA);
        int geographicalRegion = featureSetConfigManager.getGeographicalRegion(
                Constants.VehicleModel.TOROMCA,
                91,
                FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());

        Assert.assertEquals(11, geographicalRegion);
    }

    /**
     * Method to test the GeographicalRegion functionality for AFRICA
     * CACAQ-11082
     */
    @Test
    public void test_GeographicalRegion_AFRICA() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.getGeographicalRegion(44)).thenReturn(Constants.GeographicalRegion.AFRICA);
        int geographicalRegion = featureSetConfigManager.getGeographicalRegion(
                Constants.VehicleModel.DUCATO,
                44,
                FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());

        Assert.assertEquals(6, geographicalRegion);
    }

    /**
     * Method to test the GeographicalRegion functionality for CARIBBEAN
     * CACAQ-11082
     */
    @Test
    public void test_GeographicalRegion_CARIBBEAN() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.getGeographicalRegion(Constants.CountryCode.NETHERLANDS_ANTILLES_CURACOA)).thenReturn(Constants.GeographicalRegion.CARIBBEAN);
        int geographicalRegion = featureSetConfigManager.getGeographicalRegion(
                Constants.VehicleModel.RENEGADE,
                Constants.CountryCode.NETHERLANDS_ANTILLES_CURACOA,
                FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());

        Assert.assertEquals(4, geographicalRegion);
    }

    /**
     * Method to test the GeographicalRegion functionality for INDIA
     * CACAQ-11082
     */
    @Test
    public void test_GeographicalRegion_INDIA() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.getGeographicalRegion(Constants.CountryCode.MALDIVES)).thenReturn(Constants.GeographicalRegion.INDIA);
        int geographicalRegion = featureSetConfigManager.getGeographicalRegion(
                Constants.VehicleModel.WL,
                Constants.CountryCode.MALDIVES,
                FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());

        Assert.assertEquals(8, geographicalRegion);
    }

    /**
     * Method to test the GeographicalRegion functionality for C_AMERICA
     * CACAQ-11082
     */
    @Test
    public void test_GeographicalRegion_C_AMERICA() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.getGeographicalRegion(Constants.CountryCode.GUATEMALA)).thenReturn(Constants.GeographicalRegion.C_AMERICA);
        int geographicalRegion = featureSetConfigManager.getGeographicalRegion(
                Constants.VehicleModel.WL,
                Constants.CountryCode.GUATEMALA,
                FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());

        Assert.assertEquals(1, geographicalRegion);
    }


    /**
     * Method to test the CVPAM_PRESENCE functionality for WL for rear_camera absent
     * CACAQ-10692
     */
    @Test
    public void test_GetcameraBackupDelay_WL_REAR_CAMERA() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId());

        Assert.assertEquals(true, getCvpm);
    }

    /**
     * Method to test the CVPAM_PRESENCE functionality for WL for rear_camera absent
     * CACAQ-10692
     */
    @Test
    public void test_GetcameraBackupGuidlines_WL_FFC_CVPAM() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(true, getCvpm);
    }

    /**
     * Method to test the CVPAM_PRESENCE functionality for WL for false value
     * CACAQ-10692
     */
    @Test
    public void test_GetcameraBackupGuidlines_WL_FFC_CVPAM_ABSENT() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(false, getCvpm);
    }

    /**
     * Method to test the CVPAM_PRESENCE functionality for WL for surroundViewCameraGuidlines
     * CACAQ-10692
     */
    @Test
    public void test_GetsurroundViewCameraGuidlines_WL() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(true, getCvpm);
    }

    /**
     * Method to test the CVPAM_PRESENCE functionality for WL for surroundViewCameraGuidlines for positive status
     * CACAQ-10692
     */
    @Test
    public void test_GetForwardFacingGuidlines_WL() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(true, getCvpm);
    }

    /**
     * Method to test the CVPAM_PRESENCE functionality for WL for surroundViewCameraGuidlines for neagative status
     * CACAQ-10692
     */
    @Test
    public void test_GetForwardFacingGuidlines_WL_ABSENT() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(false, getCvpm);
    }

    /**
     * Method to test the CVPAM_PRESENCE functionality for Compass for backup camera delay for positive status
     * CACAQ-10692
     */
    @Test
    public void test_GetBackupCameraDelay_Compass() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId());

        Assert.assertEquals(true, getCvpm);
    }

    /**
     * Method to test the CVPAM_PRESENCE functionality for Compass for backup camera delay for negative status
     * CACAQ-10692
     */
    @Test
    public void test_GetBackupCameraDelay_Compass_ABSENT() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(false, getCvpm);
    }


    /**
     * Method to test the CVPAM_PRESENCE functionality for All vehivle models
     * CACAQ-10692
     */
    @Test
    public void test_GetBackupCameraDelay() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);


        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(false, getCvpm);
    }


    /**
     * Method to test the CVPAM_PRESENCE functionality for Compass for Surround view delay for positive status
     * CACAQ-10692
     */
    @Test
    public void test_GetSurroundViewCameraDelay_Compass() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.PRESENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId());

        Assert.assertEquals(true, getCvpm);
    }

    /**
     * Method to test the CVPAM_PRESENCE functionality for Compass for Forward facing camera guidline for negative status
     * CACAQ-10692
     */
    @Test
    public void test_GetForwardFacingCamreaDelay_Compass() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.COMPASS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId());

        Assert.assertEquals(false, getCvpm);
    }

    /**
     * Method to test the CVPAM_PRESENCE functionality for Compass for Forward facing camera guidline for negative status
     * CACAQ-10692
     */
    @Test
    public void test_GetForwardFacingCamreaDelay_DUV() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.FORWARD_FACING_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_81)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCvpm = featureSetConfigManager.getCameraStatus(
                Constants.VehicleModel.DUV,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(true, getCvpm);
    }

    /**
     * Method to test the getCanNode50AndSdw for present value
     * CACAQ-10692
     */
    @Test
    public void test_GetCanNode50AndSdw() throws Exception {

        boolean getCanNode50AndSdw = featureSetConfigManager.getSideDistanceWarningStatus(
                Constants.VehicleModel.DUCATO,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SIDE_DISTANCE_WARNING.getFeatureId());

        Assert.assertEquals(true, getCanNode50AndSdw);
    }

    /**
     * Method to test the getCanNode50AndSdw for present value
     * CACAQ-10692
     */
    @Test
    public void test_GetCanNode50AndSdw_Absent() throws Exception {

        boolean getCanNode50AndSdw = featureSetConfigManager.getSideDistanceWarningStatus(
                Constants.VehicleModel.FASTBACK,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SIDE_DISTANCE_WARNING.getFeatureId());

        Assert.assertEquals(false, getCanNode50AndSdw);
    }


    /**
     * Method to test the getCanNode50AndSdw for RENEGADE present value
     */
    @Test
    public void test_GetCanNode50AndSdw_Renegade() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.INTEGRATED_CLIMATE_TOUCHSCREEN)).thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean getCanNode50AndSdw = featureSetConfigManager.getSideDistanceWarningStatus(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());

        Assert.assertEquals(true, getCanNode50AndSdw);
    }

    /**
     * Method to test the getCanNode50AndSdw for RENEGADE absent value
     * CACAQ-10692
     */
    @Test
    public void test_GetCanNode50AndSdw_Renegade_Absent() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.INTEGRATED_CLIMATE_TOUCHSCREEN)).thenReturn(Constants.FeatureAvailability.ABSENT);

        boolean getCanNode50AndSdw = featureSetConfigManager.getSideDistanceWarningStatus(
                Constants.VehicleModel.RENEGADE,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());

        Assert.assertEquals(false, getCanNode50AndSdw);
    }


    /**
     * Method to test the getCanNode50AndSdw for ToroMca present value
     */
    @Test
    public void test_GetCanNode50AndSdw_ToroMca() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils
                .readConfig(Constants.VehicleProxy.INTEGRATED_CLIMATE_TOUCHSCREEN))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean getCanNode50AndSdw = featureSetConfigManager.getSideDistanceWarningStatus(
                Constants.VehicleModel.TOROMCA,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());
        Assert.assertEquals( true, getCanNode50AndSdw);
    }

    /**
     * Method to test the getCanNode50AndSdw for ToroMca absent value
     * CACAQ-13559
     */
    @Test
    public void test_GetCanNode50AndSdw_ToroMca_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils
                .readConfig(Constants.VehicleProxy.INTEGRATED_CLIMATE_TOUCHSCREEN))
                .thenReturn(Constants.FeatureAvailability.ABSENT);
        boolean getCanNode50AndSdw = featureSetConfigManager.getSideDistanceWarningStatus(
                Constants.VehicleModel.TOROMCA,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());
        Assert.assertEquals( false,getCanNode50AndSdw);
    }

    /**
     * Method to test the Virtual wall functionality for WL for positive status
     * CACAQ-10692
     */
    @Test
    public void test_GetVirtualWall_WL() throws Exception {

        boolean getVirtualWall = featureSetConfigManager.getVirtualWallStatus(
                Constants.VehicleModel.WL,
                Constants.MarketAreaProxy.APAC,
                FeatureSet.FEATURE_CAMERA_VIRTUAL_WALL.getFeatureId());

        Assert.assertEquals(true, getVirtualWall);
    }

    /**
     * Method to test the MARKET AREA functionality for F500BEV for Virtual wall for negative status
     * CACAQ-10692
     */
    @Test
    public void test_GetVirtualWall_500BEV() throws Exception {

        boolean getVirtualWall = featureSetConfigManager.getVirtualWallStatus(
                Constants.VehicleModel.F500BEV,
                Constants.MarketAreaProxy.APAC,
                FeatureSet.FEATURE_CAMERA_VIRTUAL_WALL.getFeatureId());

        Assert.assertEquals(false, getVirtualWall);
    }

    /**
     * Method to test the Virtual wall functionality for F500BEV
     * CACAQ-10692
     */
    @Test
    public void test_GetMarketArea_500BEV() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getMarketAreaValue(Constants.CountryCode.PUERTO_RICO)).thenReturn(Constants.MarketAreaProxy.NAFTA);
        int getmarketArea = featureSetConfigManager.getIntegerCountryCode(
                Constants.VehicleModel.F500BEV,
                Constants.CountryCode.PUERTO_RICO,
                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        Assert.assertEquals(0, getmarketArea);
    }

    /**
     * Method to test the Virtual wall functionality for ROW
     * CACAQ-10692
     */
    @Test
    public void test_GetRdioTuner() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.NEW_ZEALAND)).thenReturn(Constants.RadioTunerConfiguration.ROW);
        int getmarketArea = featureSetConfigManager.getIntegerRadioTuner(
                Constants.CountryCode.NEW_ZEALAND
        );

        Assert.assertEquals(4, getmarketArea);
    }

    /**
     * Method to test the Virtual wall functionality for N_AMERICA
     * CACAQ-10692
     */
    @Test
    public void test_GetRdioTuner_N_AMERICA() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils
                .getRadioTunerConfiguration(Constants.CountryCode.ST_PIERRE_MIQUELON))
                .thenReturn(Constants.RadioTunerConfiguration.N_AMERICA);
        int getmarketArea = featureSetConfigManager.getIntegerRadioTuner(
                Constants.CountryCode.ST_PIERRE_MIQUELON
        );

        Assert.assertEquals(1, getmarketArea);
    }

    /**
     * Method to test the Virtual wall functionality for EUROPE
     * CACAQ-10692
     */
    @Test
    public void test_GetRdioTuner_EUROPE() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils
                .getRadioTunerConfiguration(Constants.CountryCode.SWITZERLAND))
                .thenReturn(Constants.RadioTunerConfiguration.EUROPE);
        int getmarketArea = featureSetConfigManager.getIntegerRadioTuner(
                Constants.CountryCode.SWITZERLAND
        );

        Assert.assertEquals(0, getmarketArea);
    }

    /**
     * Method to test the Virtual wall functionality for COMPASS
     * CACAQ-10692
     */
    @Test
    public void test_GetMarketArea_COMPASS() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getMarketAreaValue(Constants.CountryCode.PUERTO_RICO)).thenReturn(5);
        int getmarketArea = featureSetConfigManager.getIntegerCountryCode(
                Constants.VehicleModel.COMPASS,
                Constants.CountryCode.PUERTO_RICO,
                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        Assert.assertEquals(0, getmarketArea);
    }

    /**
     * Method to test the Virtual wall functionality for WL
     * CACAQ-10692
     */
    @Test
    public void test_GetMarketArea_WL() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getMarketAreaValue(Constants.CountryCode.BELIZE)).thenReturn(Constants.MarketAreaProxy.NAFTA);
        int getmarketArea = featureSetConfigManager.getIntegerCountryCode(
                Constants.VehicleModel.WL,
                Constants.CountryCode.BELIZE,
                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        Assert.assertEquals(0, getmarketArea);
    }

    /**
     * Method to test the Virtual wall functionality for WL
     * CACAQ-14488
     */
    @Test
    public void test_getIntegerHeadRestDump_WL() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        int getIntegerHeadRestDump = featureSetConfigManager.getIntegerHeadRestDump(
                Constants.VehicleModel.WL,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        Assert.assertEquals(1, getIntegerHeadRestDump);
    }


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in FeatureSetConfigManager class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = featureSetConfigManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(featureSetConfigManager, value);
    }


    //PNET Architecture UnitTests

    /**
     * Method to test the FEATURE_CAMERA_CHMSL_CAMERE functionality for D2_DJ
     */
    @Test
    public void test_ChsmlCamera_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DIGITAL_CHMSL_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.PROXI_TRSCM)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        boolean getChmslcamereStatus = featureSetConfigManager.getChmslcamereStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId());

        Assert.assertTrue(getChmslcamereStatus);
    }

    /**
     * Method to test the FEATURE_CAMERA_CHMSL_CAMERE_GUIDELINES functionality for D2_DJ
     */
    @Test
    public void test_ChmslCameraGuidelines_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);

        boolean getChmslcamereStatus = featureSetConfigManager.getChmslcamereStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE_GUIDELINES.getFeatureId());

        Assert.assertEquals(false, getChmslcamereStatus);
    }


    /**
     * Method to test the FEATURE_CAMERA_CHMSL_CAMERE_GUIDELINES functionality for D2_DJ
     */
    @Test
    public void test_ChmslCameraGuidelines_DT() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);

        boolean getChmslcamereStatus = featureSetConfigManager.getChmslcamereStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE_GUIDELINES.getFeatureId());

        Assert.assertEquals(false, getChmslcamereStatus);
    }


    /**
     * Method to test the FEATURE_CAMERA_TRG_CAMERA functionality for DT
     */
    @Test
    public void test_cameraTrg_DT() throws Exception {

        boolean getChmslcamereStatus = featureSetConfigManager.getTrgCameraStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId());

        Assert.assertEquals(true, getChmslcamereStatus);
    }


    /**
     * Method to test the FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY functionality for DT
     */
    @Test
    public void test_cameraSurroundViewcamera_DT() throws Exception {

        boolean getChmslcamereStatus = featureSetConfigManager.getTrgCameraStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId());

        Assert.assertEquals(true, getChmslcamereStatus);
    }

    /**
     * Method to test the FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY functionality for DT
     */
    @Test
    public void test_cameraForwardFacing_DT() throws Exception {

        boolean getTrgCameraStatus = featureSetConfigManager.getTrgCameraStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId());

        Assert.assertEquals(true, getTrgCameraStatus);
    }

    /**
     * Method to test the FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY functionality for DT
     */
    @Test
    public void test_cameraSurroundViewGuidelines_DT() throws Exception {

        boolean getTrgCameraStatus = featureSetConfigManager.getTrgCameraStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(true, getTrgCameraStatus);
    }

    /**
     * Method to test the FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES functionality for D2_DJ
     */
    @Test
    public void test_cameraSurroundViewcamera_D2_DJ() throws Exception {

        boolean getTrgCameraStatus = featureSetConfigManager.getTrgCameraStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(false, getTrgCameraStatus);
    }

    /**
     * Method to test the FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES functionality for D2_DJ
     */
    @Test
    public void test_cameraSurroundViewcamera_DT_present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        boolean getTrgCameraStatus = featureSetConfigManager.getTrgCameraStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());

        Assert.assertEquals(true, getTrgCameraStatus);
    }

    /**
     * Method to test the FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES functionality for DT
     */
    @Test
    public void test_cameraSurroundViewcameraGuidelines_DT() throws Exception {
          boolean getChmslcamereStatus = featureSetConfigManager.getTrgCameraStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(true, getChmslcamereStatus);
    }

    /**
     * Method to test PAM Configuration
     */
    @Test
    public void test_PamConfiguration() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.PAM_CONFIGURATION)).thenReturn(Constants.PamConfigurationFeatureAvailability.FRONT_AND_REAR);
        int returnValue = featureSetConfigManager.getPamConfiguration(
                Constants.VehicleModel.TIPO, Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_PAM_CONFIGURATION.getFeatureId());
        Assert.assertEquals(returnValue, Constants.PamConfiguration.FRONT_AND_REAR);
    }

    /**
     * Method to test the BackupCamAppStatus functionality for DT
     */
    @Test
    public void test_BackupCamStatus_DT() throws Exception {

        boolean getBackupCamStatus = featureSetConfigManager.getBackupCamStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId());

        Assert.assertEquals(false, getBackupCamStatus);
    }

    /**
     * Method to test the BackupCamAppStatus functionality for DT
     */
    @Test
    public void test_BackupCamStatus_DT_camera_guilines() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DGTL_RVC_PRSNT)).thenReturn(Constants.CameraConstants.SET);
        boolean getBackupCamStatus = featureSetConfigManager.getBackupCamStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(true, getBackupCamStatus);
    }

    /**
     * Method to test the BackupCamAppStatus functionality for DT
     */
    @Test
    public void test_BackupCamStatus_DS_camera_guilines_Analog() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DGTL_RVC_PRSNT)).thenReturn(Constants.CameraConstants.NOT_SET);
        boolean getBackupCamStatus = featureSetConfigManager.getBackupCamStatus(
                Constants.VehicleModel.DS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId());

        Assert.assertEquals(true, getBackupCamStatus);
    }

    /**
     * Method to test the FEATURE_CAMERA_BACKUPCAM functionality for DT
     */
    @Test
    public void test_BackupCamStatus_DS_Backup_Camera() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        boolean getBackupCamStatus = featureSetConfigManager.getBackupCamStatus(
                Constants.VehicleModel.DS,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());

        Assert.assertEquals(true, getBackupCamStatus);
    }


    /**
     * Method to test the FEATURE_CAMERA_AUX_CAMERA_2 functionality for D2_DJ
     */
    @Test
    public void test_AuxCam2Status_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.AUXILIARY_TRAILER_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DGTL_RVC_PRSNT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        boolean getAuxCam2Status = featureSetConfigManager.getAuxCam2Status(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.DIGITAL,
                FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId());
        Assert.assertTrue(getAuxCam2Status);
    }

    /**
     * Method to test the FEATURE_CAMERA_AUX_CAMERA_2 functionality for D2_DJ with wrong parameters
     * CACAQ-10692
     */
    @Test
    public void test_AuxCam2Status_D2_DJ_ABSET() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.AUXILIARY_TRAILER_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DGTL_RVC_PRSNT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.NETCFG_TGWM)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        boolean getAuxCam2Status = featureSetConfigManager.getAuxCam2Status(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId());

        Assert.assertEquals(false, getAuxCam2Status);
    }


    /**
     * Method to test the FEATURE_CAMERA_AUX_CAMERA_1 functionality for D2_DJ
     */
    @Test
    public void test_AuxCam1Status_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TGWM)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.AUXILIARY_TRAILER_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        boolean getAuxCam1Status = featureSetConfigManager.getAuxCam1Status(
                Constants.VehicleModel.D2_DJ,
                Constants.RvcConstants.DIGITAL,
                FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId());
        Assert.assertTrue(getAuxCam1Status);
    }

    /**
     * Method to test the FEATURE_CAMERA_AUX_CAMERA_1 functionality for D2_DJ with wrong parameters
     */
    @Test
    public void test_AuxCam1Status_D2_DJ_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.AUXILIARY_TRAILER_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        boolean getAuxCam1Status = featureSetConfigManager.getAuxCam1Status(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId());

        Assert.assertEquals(false, getAuxCam1Status);
    }

    /**
     * Method to test the DAB_DMB_PRESENT functionality for D2_DJ
     * CACAQ-10692
     */
    @Test
    public void test_DabStatus_D2_DJ() throws Exception {
        boolean getDabStatus = featureSetConfigManager.getDabStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId());

        Assert.assertEquals(true, getDabStatus);
    }

    /**
     * Method to test the DAB_DMB_PRESENT functionality for DT with absent value
     */
    @Test
    public void test_DabStatus_DT_Absent() throws Exception {
        boolean getDabStatus = featureSetConfigManager.getDabStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId());

        Assert.assertEquals(false, getDabStatus);
    }

    /**
     * Method to test the FEATURE_MEDIA_AUX_CABLE functionality for DT with present value
     */
    @Test
    public void test_AuxCAble_DT() throws Exception {
        boolean getAuxCableTypeStatus = featureSetConfigManager.getAuxCableStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_MEDIA_AUX_CABLE.getFeatureId());

        Assert.assertEquals(true, getAuxCableTypeStatus);
    }

    /**
     * Method to test the FEATURE_MEDIA_AUX_CABLE functionality for D2_DJ with absent value
     */
    @Test
    public void test_AuxCAble_D2_DJ() throws Exception {
        boolean getAuxCableTypeStatus = featureSetConfigManager.getAuxCableStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.ExternalPortType.SNA,
                FeatureSet.FEATURE_MEDIA_AUX_CABLE.getFeatureId());

        Assert.assertEquals(false, getAuxCableTypeStatus);
    }


    /**
     * Method to test the USB1 functionality for DT with absent value
     */
    @Test
    public void test_USB1_DT() throws Exception {
        boolean getAuxCableTypeStatus = featureSetConfigManager.getAuxCableStatus(
                Constants.VehicleModel.DT,
                Constants.ExternalPortType.AUX_ONLY,
                FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId());

        Assert.assertEquals(false, getAuxCableTypeStatus);
    }

    /**
     * Method to test the USB1 functionality for DT with SNA value
     */
    @Test
    public void test_USB1_DT_SNA() throws Exception {
        boolean getAuxCableTypeStatus = featureSetConfigManager.getUsbStatus(
                Constants.VehicleModel.DT,
                Constants.ExternalPortType.SNA,
                FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId());

        Assert.assertEquals(true, getAuxCableTypeStatus);
    }

    /**
     * Method to test the USB1 functionality for D2_DJ with not used value
     */
    @Test
    public void test_USB1_D2_DJ() throws Exception {
        boolean getAuxCableTypeStatus = featureSetConfigManager.getUsbStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.ExternalPortType.NOT_USED,
                FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId());

        Assert.assertEquals(true, getAuxCableTypeStatus);
    }

    /**
     * Method to test the USB2 functionality for DT with absent value
     */
    @Test
    public void test_USB2_DT() throws Exception {
        boolean getAuxCableTypeStatus = featureSetConfigManager.getAuxCableStatus(
                Constants.VehicleModel.DT,
                Constants.ExternalPortType.AUX_ONLY,
                FeatureSet.FEATURE_MEDIA_USB_2.getFeatureId());

        Assert.assertEquals(false, getAuxCableTypeStatus);
    }

    /**
     * Method to test the USB2 functionality for DT with AUX_USB__SD_EXTRA_USB value
     */
    @Test
    public void test_USB2_DT_Present() throws Exception {
        boolean getAuxCableTypeStatus = featureSetConfigManager.getUsbStatus(
                Constants.VehicleModel.DT,
                Constants.ExternalPortType.AUXUSB_SD_EXTRAUSB,
                FeatureSet.FEATURE_MEDIA_USB_2.getFeatureId());

        Assert.assertEquals(true, getAuxCableTypeStatus);
    }

    /**
     * Method to test the USB2 functionality for Dd_DJ with AUX_USB_EXTRA_USB value
     */
    @Test
    public void test_USB2_Dd_DJ_Present() throws Exception {
        boolean getAuxCableTypeStatus = featureSetConfigManager.getUsbStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.ExternalPortType.AUX_USB_EXTRA_USB,
                FeatureSet.FEATURE_MEDIA_USB_2.getFeatureId());

        Assert.assertEquals(true, getAuxCableTypeStatus);
    }

    /**
     * Method to test the FM2 functionality for Dd_DJ
     */
    @Test
    public void test_FM2_Dd_DJ_Present() throws Exception {
        boolean getFm2RadioStatus = featureSetConfigManager.getFm2RadioStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.AntennaType.ACTIVE_PRIMARY_AND_ACTIVE_SECONDARY_ANTENNA,
                FeatureSet.FEATURE_MEDIA_FM2_RADIO.getFeatureId());

        Assert.assertEquals(true, getFm2RadioStatus);
    }

    /**
     * Method to test the FM2 functionality for DT
     */
    @Test
    public void test_FM2_DT_Present() throws Exception {
        boolean getFm2RadioStatus = featureSetConfigManager.getFm2RadioStatus(
                Constants.VehicleModel.DT,
                Constants.AntennaType.ACTIVE_PRIMARY_AND_NO_SECONDARY_ANTENNA,
                FeatureSet.FEATURE_MEDIA_FM2_RADIO.getFeatureId());

        Assert.assertEquals(false, getFm2RadioStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_HEATED_SEATS functionality for DT
     */
    @Test
    public void test_getDriverHeatedSeatStatus_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);
        boolean getDriverPassSeatLevelStatus = featureSetConfigManager.getDriverHeatedSeatStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(true, getDriverPassSeatLevelStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_PASS_HEATED_SEATS functionality for DT
     */
    @Test
    public void test_getDriverPassSeatStatus_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);
        boolean getDriverPassSeatLevelStatus = featureSetConfigManager.getDriverHeatedSeatStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(true, getDriverPassSeatLevelStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_HEATED_SEATS functionality for D2_DJ
     */
    @Test
    public void test_getDriverHeatedSeatLevelStatus_D2_DJ_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TRI_STATE_COMFORT_CLIMATE_SOFTKEY_FUNCTION_PRESEN)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);
        int getDriverPassSeatLevelStatus = featureSetConfigManager.getHeatedSeatIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        Assert.assertEquals(2, getDriverPassSeatLevelStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_PASS_HEATED_SEATS functionality for D2_DJ
     */
    @Test
    public void test_getDriverPassSeatLevelStatus_D2_DJ_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        int getDriverPassSeatLevelStatus = featureSetConfigManager.getHeatedSeatIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        Assert.assertEquals(2, getDriverPassSeatLevelStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_HEATED_SEATS functionality for DT absent
     */
    @Test
    public void test_getDriverHeatedSeatStatus_DT_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.NOT_SET);
        boolean getDriverPassSeatLevelStatus = featureSetConfigManager.getDriverHeatedSeatStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(false, getDriverPassSeatLevelStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_PASS_HEATED_SEATS functionality for D2_DJ absent
     */
    @Test
    public void test_getDriverPassSeatStatus_D2_DJ_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.NOT_SET);
        boolean getDriverPassSeatLevelStatus = featureSetConfigManager.getDriverHeatedSeatStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(false, getDriverPassSeatLevelStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_VENTED_SEATS functionality for DT
     */
    @Test
    public void test_getDriverVentedSeatStatus_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.HvacConstants.DUAL_ZONE_ATC_REAR);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        boolean getDriverVentedSeatStatus = featureSetConfigManager.getDriverVentedSeatStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEATS.getFeatureId());

        Assert.assertEquals(true, getDriverVentedSeatStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_PASS_VENTED_SEATS functionality for DT
     */
    @Test
    public void test_getPassVentedSeatStatus_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        boolean getDriverVentedSeatStatus = featureSetConfigManager.getDriverVentedSeatStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId());

        Assert.assertEquals(true, getDriverVentedSeatStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_HEATED_SEATS functionality for D2_DJ
     */
    @Test
    public void test_getDriverVentedSeatLevelStatus_D2_DJ_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        int getDriverVentedSeatStatus = featureSetConfigManager.getVentedSeatIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        Assert.assertEquals(2, getDriverVentedSeatStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_PASS_HEATED_SEATS functionality for D2_DJ
     */
    @Test
    public void test_getPassVentedSeatLevelStatus_D2_DJ_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        int getDriverVentedSeatStatus = featureSetConfigManager.getVentedSeatIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        Assert.assertEquals(2, getDriverVentedSeatStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_HEATED_SEATS functionality for DT absent
     */
    @Test
    public void test_getDriverVentedSeatStatus_DT_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.NOT_SET);
        boolean getDriverVentedSeatStatus = featureSetConfigManager.getDriverVentedSeatStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(false, getDriverVentedSeatStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_PASS_HEATED_SEATS functionality for D2_DJ absent
     */
    @Test
    public void test_getPassVentedSeatStatus_D2_DJ_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.NOT_SET);
        boolean getDriverVentedSeatStatus = featureSetConfigManager.getDriverVentedSeatStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());

        Assert.assertEquals(false, getDriverVentedSeatStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_SELECTABLE_TIRE_FILL_ALERT functionality for D2_DJ absent
     */
    @Test
    public void test_getSelectableTireFillAlertStatus_D2_DJ_Present() throws Exception {

        boolean getSelectableTireFillAlertStatus = featureSetConfigManager.getSelectableTireFillAlertStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_SELECTABLE_TIRE_FILL_ALERT.getFeatureId());

        Assert.assertEquals(true, getSelectableTireFillAlertStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_SELECTABLE_TIRE_FILL_ALERT functionality for DT absent
     */
    @Test
    public void test_getSelectableTireFillAlertStatus_DT_Absent() throws Exception {

        boolean getSelectableTireFillAlertStatus = featureSetConfigManager.getSelectableTireFillAlertStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_SELECTABLE_TIRE_FILL_ALERT.getFeatureId());

        Assert.assertEquals(false, getSelectableTireFillAlertStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_EPB_MAINTENANCE_MENU functionality for DT present
     */
    @Test
    public void test_getEpbMaintenanceMenuStatus_DT_Present() throws Exception {

        boolean getEpbMaintenanceMenuStatus = featureSetConfigManager.getEpbMaintenanceMenuStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_EPB_MAINTENANCE_MENU.getFeatureId());

        Assert.assertEquals(true, getEpbMaintenanceMenuStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_EPB_MAINTENANCE_MENU functionality for D2_DJ absent
     */
    @Test
    public void test_getEpbMaintenanceMenuStatus_D2_DJ_Absent() throws Exception {

        boolean getEpbMaintenanceMenuStatus = featureSetConfigManager.getEpbMaintenanceMenuStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_EPB_MAINTENANCE_MENU.getFeatureId());

        Assert.assertEquals(false, getEpbMaintenanceMenuStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_EPB_MAINTENANCE_MENU functionality for DT25
     */
    @Test
    public void test_getEpbMaintenanceMenuStatus_DT25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getEpbMaintenanceMenuStatus = featureSetConfigManager.getEpbMaintenanceMenuStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_EPB_MAINTENANCE_MENU.getFeatureId());
        Assert.assertEquals(true, getEpbMaintenanceMenuStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_LANE_SENSE_WARNING functionality for DT present
     */
    @Test
    public void test_getLaneDepStatus_DT_Present() throws Exception {

        int getLaneDepStatus = featureSetConfigManager.getLaneDepStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_LANE_SENSE_WARNING.getFeatureId());

        Assert.assertEquals(2, getLaneDepStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_LANE_SENSE_WARNING functionality for D2_DJ absent
     */
    @Test
    public void getLaneDepStatus_D2_DJ_Absent() throws Exception {

        int getLaneDepStatus = featureSetConfigManager.getLaneDepStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_LANE_SENSE_WARNING.getFeatureId());

        Assert.assertEquals(0, getLaneDepStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_LANE_SENSE_STRENGTH functionality for DT present
     */
    @Test
    public void getLaneSenseStrengthStatus_DT_Present() throws Exception {

        int getLaneSenseStrengthStatus = featureSetConfigManager.getLaneSenseStrengthStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_LANE_SENSE_STRENGTH.getFeatureId());

        Assert.assertEquals(2, getLaneSenseStrengthStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_LANE_SENSE_STRENGTH functionality for D2_DJ absent
     */
    @Test
    public void getLaneSenseStrengthStatus_D2_DJ_Absent() throws Exception {

        int getLaneSenseStrengthStatus = featureSetConfigManager.getLaneSenseStrengthStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_LANE_SENSE_STRENGTH.getFeatureId());

        Assert.assertEquals(0, getLaneSenseStrengthStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_RAIN_SENSOR functionality for DT present
     */
    @Test
    public void getRainSensorStatus_DT_Present() throws Exception {

        boolean getRainSensorStatus = featureSetConfigManager.getRainSensorStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_RAIN_SENSOR.getFeatureId());

        Assert.assertEquals(true, getRainSensorStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_RAIN_SENSOR functionality for D2_DJ absent
     */
    @Test
    public void getRainSensorStatus_D2_DJ_Absent() throws Exception {

        boolean getRainSensorStatus = featureSetConfigManager.getRainSensorStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_RAIN_SENSOR.getFeatureId());

        Assert.assertEquals(false, getRainSensorStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_AUTO_CLOSE_MENU functionality for DT present
     */
    @Test
    public void getAutoDoorLockStatus_DT_Present() throws Exception {

        boolean getAutoDoorLockStatus = featureSetConfigManager.getAutoDoorLockStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_AUTO_CLOSE_MENU.getFeatureId());

        Assert.assertEquals(true, getAutoDoorLockStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_RAIN_SENSOR functionality for D2_DJ absent
     */
    @Test
    public void getAutoDoorLockStatus_D2_DJ_Absent() throws Exception {

        boolean getAutoDoorLockStatus = featureSetConfigManager.getAutoDoorLockStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_AUTO_CLOSE_MENU.getFeatureId());

        Assert.assertEquals(false, getAutoDoorLockStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_FUEL_TYPE functionality for DT present
     */
    @Test
    public void getConsumptionUnitStatus_DT_Present() throws Exception {

        boolean getConsumptionUnitStatus = featureSetConfigManager.getConsumptionUnitStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_FUEL_TYPE.getFeatureId());

        Assert.assertEquals(true, getConsumptionUnitStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_RAIN_SENSOR functionality for D2_DJ absent
     */
    @Test
    public void getConsumptionUnitStatus_D2_DJ_Absent() throws Exception {

        boolean getConsumptionUnitStatus = featureSetConfigManager.getConsumptionUnitStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_FUEL_TYPE.getFeatureId());

        Assert.assertEquals(false, getConsumptionUnitStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE functionality for DT present
     */
    @Test
    public void getDistanceUnitStatus_DT_Present() throws Exception {

        boolean getDistanceUnitStatus = featureSetConfigManager.getDistanceUnitStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(true, getDistanceUnitStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_RAIN_SENSOR functionality for D2_DJ absent
     */
    @Test
    public void getDistanceUnitStatus_D2_DJ_Absent() throws Exception {

        boolean getDistanceUnitStatus = featureSetConfigManager.getDistanceUnitStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(false, getDistanceUnitStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_EXTERNAL_TEMPERATURE_SENSOR functionality for DT present
     */
    @Test
    public void getTemperatureUnitStatus_DT_Present() throws Exception {

        boolean getTemperatureUnitStatus = featureSetConfigManager.getTemperatureUnitStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_EXTERNAL_TEMPERATURE_SENSOR.getFeatureId());

        Assert.assertEquals(true, getTemperatureUnitStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_EXTERNAL_TEMPERATURE_SENSOR functionality for D2_DJ absent
     */
    @Test
    public void getTemperatureUnitStatusD2_DJ_Absent() throws Exception {

        boolean getTemperatureUnitStatus = featureSetConfigManager.getTemperatureUnitStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_EXTERNAL_TEMPERATURE_SENSOR.getFeatureId());

        Assert.assertEquals(false, getTemperatureUnitStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE functionality for DT present
     */
    @Test
    public void getSpeedUnitStatus_DT_Present() throws Exception {

        boolean getSpeedUnitStatus = featureSetConfigManager.getSpeedUnitStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(true, getSpeedUnitStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE functionality for D2_DJ absent
     */
    @Test
    public void getSpeedUnitStatus_DJ_Absent() throws Exception {

        boolean getSpeedUnitStatus = featureSetConfigManager.getSpeedUnitStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId());

        Assert.assertEquals(false, getSpeedUnitStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS functionality for DT present
     */
    @Test
    public void getDayTimeRunningLightStatus_DT_Present() throws Exception {

        boolean getDayTimeRunningLightStatus = featureSetConfigManager.getDayTimeRunningLightStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());

        Assert.assertEquals(true, getDayTimeRunningLightStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS functionality for D2_DJ absent
     */
    @Test
    public void getDayTimeRunningLightStatus_DJ_Absent() throws Exception {

        boolean getDayTimeRunningLightStatus = featureSetConfigManager.getDayTimeRunningLightStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());

        Assert.assertEquals(false, getDayTimeRunningLightStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_HEADLIGHTS_OFF_DELAY functionality for DT present
     */
    @Test
    public void getHeadlampOffStatus_DT_Present() throws Exception {

        boolean getHeadlampOffStatus = featureSetConfigManager.getHeadlampOffStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_OFF_DELAY.getFeatureId());

        Assert.assertEquals(true, getHeadlampOffStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_HEADLIGHTS_OFF_DELAY functionality for D2_DJ absent
     */
    @Test
    public void getHeadlampOffStatus_DJ_Absent() throws Exception {

        boolean getHeadlampOffStatus = featureSetConfigManager.getHeadlampOffStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_OFF_DELAY.getFeatureId());

        Assert.assertEquals(false, getHeadlampOffStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_BLIND_SPOT_ALERT functionality for DT present
     */
    @Test
    public void getBlindSpotAlertStatus_DT_Present() throws Exception {

        boolean getBlindSpotAlertStatus = featureSetConfigManager.getBlindSpotAlertStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_BLIND_SPOT_ALERT.getFeatureId());

        Assert.assertEquals(true, getBlindSpotAlertStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_BLIND_SPOT_ALERT functionality for D2_DJ absent
     */
    @Test
    public void getBlindSpotAlertStatus_DJ_Absent() throws Exception {

        boolean getBlindSpotAlertStatus = featureSetConfigManager.getBlindSpotAlertStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_BLIND_SPOT_ALERT.getFeatureId());

        Assert.assertEquals(false, getBlindSpotAlertStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_PASSIVE_ENTRY_MENU functionality for DT present
     */
    @Test
    public void getPassiveEntryStatus_DT_Present() throws Exception {

        boolean getPassiveEntryStatus = featureSetConfigManager.getPassiveEntryStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_PASSIVE_ENTRY_MENU.getFeatureId());

        Assert.assertEquals(true, getPassiveEntryStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_PASSIVE_ENTRY_MENU functionality for D2_DJ absent
     */
    @Test
    public void getPassiveEntryStatus_DJ_Absent() throws Exception {

        boolean getPassiveEntryStatus = featureSetConfigManager.getPassiveEntryStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_PASSIVE_ENTRY_MENU.getFeatureId());

        Assert.assertEquals(false, getPassiveEntryStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_REMOTE_DOOR_UNLOCK_MENU functionality for DT present
     */
    @Test
    public void getRKEUnlockStatus_DT_Present() throws Exception {

        boolean getRKEUnlockStatus = featureSetConfigManager.getRkeUnlockStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_REMOTE_DOOR_UNLOCK_MENU.getFeatureId());

        Assert.assertEquals(true, getRKEUnlockStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_REMOTE_DOOR_UNLOCK_MENU functionality for D2_DJ absent
     */
    @Test
    public void getRKEUnlockStatus_DJ_Absent() throws Exception {

        boolean getRKEUnlockStatus = featureSetConfigManager.getRkeUnlockStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_REMOTE_DOOR_UNLOCK_MENU.getFeatureId());

        Assert.assertEquals(false, getRKEUnlockStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU functionality for DT present
     */
    @Test
    public void getHornWithRemoteStartStatus_DT_Present() throws Exception {

        boolean getHornWithRemoteStartStatus = featureSetConfigManager.getHornWithRemoteStartStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(true, getHornWithRemoteStartStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU functionality for D2_DJ absent
     */
    @Test
    public void getHornWithRemoteStartStatus_DJ_Absent() throws Exception {

        boolean getHornWithRemoteStartStatus = featureSetConfigManager.getHornWithRemoteStartStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());

        Assert.assertEquals(false, getHornWithRemoteStartStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_HORN_CHIRP_MENU functionality for DT present
     */
    @Test
    public void getSoundHornWithLockStatus_DT_Present() throws Exception {

        boolean getSoundHornWithLockStatus = featureSetConfigManager.getSoundHornWithLockStatus(
                Constants.VehicleModel.DT,
                Constants.ForwardCollisionWarningCustomer.FEATURE_2_3_OPTION,
                FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId());

        Assert.assertEquals(true, getSoundHornWithLockStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_HORN_CHIRP_MENU functionality for D2_DJ absent
     */
    @Test
    public void getSoundHornWithLockStatus_DJ_Absent() throws Exception {

        boolean getSoundHornWithLockStatus = featureSetConfigManager.getSoundHornWithLockStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.ForwardCollisionWarningCustomer.FEATURE_1_2_OPTION,
                FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId());

        Assert.assertEquals(false, getSoundHornWithLockStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_AUTO_UNLOCK_ON_EXIT functionality for DT present
     */
    @Test
    public void getAutoDoorUnlockStatus_DT_Present() throws Exception {

        boolean getAutoDoorUnlockStatus = featureSetConfigManager.getAutoDoorUnlockStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_AUTO_UNLOCK_ON_EXIT.getFeatureId());

        Assert.assertEquals(true, getAutoDoorUnlockStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_AUTO_UNLOCK_ON_EXIT functionality for D2_DJ absent
     */
    @Test
    public void getAutoDoorUnlockStatus_DJ_Absent() throws Exception {

        boolean getAutoDoorUnlockStatus = featureSetConfigManager.getAutoDoorUnlockStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_AUTO_UNLOCK_ON_EXIT.getFeatureId());

        Assert.assertEquals(false, getAutoDoorUnlockStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_FLASH_LIGHT_WITH_LOCK_MENU functionality for DT present
     */
    @Test
    public void getFlashLampWithLockStatus_DT_Present() throws Exception {

        boolean getFlashLampWithLockStatus = featureSetConfigManager.getFlashLampWithLockStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_FLASH_LIGHT_WITH_LOCK_MENU.getFeatureId());

        Assert.assertEquals(true, getFlashLampWithLockStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_FLASH_LIGHT_WITH_LOCK_MENU functionality for D2_DJ absent
     */
    @Test
    public void getFlashLampWithLockStatus_DJ_Absent() throws Exception {

        boolean getFlashLampWithLockStatus = featureSetConfigManager.getFlashLampWithLockStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_FLASH_LIGHT_WITH_LOCK_MENU.getFeatureId());

        Assert.assertEquals(false, getFlashLampWithLockStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_AUTO_HIGH_BEAM functionality for DT present
     */
    @Test
    public void getAutoHighBeamStatus_DT_Present() throws Exception {

        boolean getAutoHighBeamStatus = featureSetConfigManager.getAutoHighBeamStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_AUTO_HIGH_BEAM.getFeatureId());

        Assert.assertEquals(true, getAutoHighBeamStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_AUTO_HIGH_BEAM functionality for D2_DJ absent
     */
    @Test
    public void getAutoHighBeamStatus_DJ_Absent() throws Exception {

        boolean getAutoHighBeamStatus = featureSetConfigManager.getAutoHighBeamStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_AUTO_HIGH_BEAM.getFeatureId());

        Assert.assertEquals(false, getAutoHighBeamStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_AUTO_PARK_BRAKE_MENU functionality for DT present
     */
    @Test
    public void getAutoParkBreakStatus_DT_Present() throws Exception {

        boolean getAutoParkBreakStatus = featureSetConfigManager.getAutoParkBreakStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_AUTO_PARK_BRAKE_MENU.getFeatureId());

        Assert.assertEquals(true, getAutoParkBreakStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_AUTO_PARK_BRAKE_MENU functionality for D2_DJ absent
     */
    @Test
    public void getAutoParkBreakStatus_DJ_Absent() throws Exception {

        boolean getAutoParkBreakStatus = featureSetConfigManager.getAutoParkBreakStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_AUTO_PARK_BRAKE_MENU.getFeatureId());

        Assert.assertEquals(false, getAutoParkBreakStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_POWER_UNIT functionality for DT present
     */
    @Test
    public void getPowerUnitStatus_DT_Present() throws Exception {

        boolean getPowerUnitStatus = featureSetConfigManager.getPowerUnitStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_POWER_UNIT.getFeatureId());

        Assert.assertEquals(true, getPowerUnitStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_POWER_UNIT functionality for D2_DJ absent
     */
    @Test
    public void getPowerUnitStatus_DJ_Absent() throws Exception {

        boolean getPowerUnitStatus = featureSetConfigManager.getPowerUnitStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_POWER_UNIT.getFeatureId());

        Assert.assertEquals(false, getPowerUnitStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TORQUE_UNIT functionality for DT present
     */
    @Test
    public void getTorqueUnitStatus_DT_Present() throws Exception {

        boolean getTorqueUnitStatus = featureSetConfigManager.getTorqueUnitStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_TORQUE_UNIT.getFeatureId());

        Assert.assertEquals(true, getTorqueUnitStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_TORQUE_UNIT functionality for D2_DJ absent
     */
    @Test
    public void getTorqueUnitStatus_DJ_Absent() throws Exception {

        boolean getTorqueUnitStatus = featureSetConfigManager.getTorqueUnitStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_TORQUE_UNIT.getFeatureId());

        Assert.assertEquals(false, getTorqueUnitStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY functionality for DT present
     */
    @Test
    public void getRKELinkedStatus_DT_Present() throws Exception {

        boolean getRKELinkedStatus = featureSetConfigManager.getrkelinkedstatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId());

        Assert.assertEquals(true, getRKELinkedStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY functionality for D2_DJ absent
     */
    @Test
    public void getRKELinkedStatus_DJ_Absent() throws Exception {

        boolean getRKELinkedStatus = featureSetConfigManager.getrkelinkedstatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId());

        Assert.assertEquals(false, getRKELinkedStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_EASY_EXIT_SEAT functionality for DT present
     */
    @Test
    public void getHeadLampsOnStatus_DT_Present() throws Exception {

        boolean getHeadLampsOnStatus = featureSetConfigManager.getHeadLampsOnStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId());

        Assert.assertEquals(true, getHeadLampsOnStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY functionality for D2_DJ absent
     */
    @Test
    public void getHeadLampsOnStatus_DJ_Absent() throws Exception {

        boolean getHeadLampsOnStatus = featureSetConfigManager.getHeadLampsOnStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId());

        Assert.assertEquals(false, getHeadLampsOnStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS functionality for DT present
     */
    @Test
    public void getHeadLampsOnStatus_wipers_DT_Present() throws Exception {

        boolean getHeadLampsOnStatus = featureSetConfigManager.getHeadLampsOnStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId());

        Assert.assertEquals(true, getHeadLampsOnStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS functionality for D2_DJ absent
     */
    @Test
    public void getHeadLampsOnStatus_wipers_DJ_Absent() throws Exception {

        boolean getHeadLampsOnStatus = featureSetConfigManager.getHeadLampsOnStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId());

        Assert.assertEquals(false, getHeadLampsOnStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_ENGINE_OFF_POWER_DELAY functionality for DT present
     */
    @Test
    public void getEngineOffStatus_DT_Present() throws Exception {

        boolean getEngineOffStatus = featureSetConfigManager.getEngineOffStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_ENGINE_OFF_POWER_DELAY.getFeatureId());

        Assert.assertEquals(true, getEngineOffStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_ENGINE_OFF_POWER_DELAY functionality for D2_DJ absent
     */
    @Test
    public void getEngineOffStatus_DJ_Absent() throws Exception {

        boolean getEngineOffStatus = featureSetConfigManager.getEngineOffStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_ENGINE_OFF_POWER_DELAY.getFeatureId());

        Assert.assertEquals(false, getEngineOffStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_HILL_START_ASSIST functionality for DT present
     */
    @Test
    public void getHillStartAssistStatus_DT_Present() throws Exception {

        boolean getHillStartAssistStatus = featureSetConfigManager.getHillStartAssistStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_HILL_START_ASSIST.getFeatureId());

        Assert.assertEquals(true, getHillStartAssistStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_HILL_START_ASSIST functionality for D2_DJ absent
     */
    @Test
    public void getHillStartAssistStatus_DJ_Absent() throws Exception {

        boolean getHillStartAssistStatus = featureSetConfigManager.getHillStartAssistStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_HILL_START_ASSIST.getFeatureId());

        Assert.assertEquals(false, getHillStartAssistStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_ILLUMINATED_APPROCAH functionality for DT present
     */
    @Test
    public void getIlluminatedApproachStatus_DT_Present() throws Exception {

        boolean getIlluminatedApproachStatus = featureSetConfigManager.getIlluminatedApproachStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());

        Assert.assertEquals(true, getIlluminatedApproachStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_ILLUMINATED_APPROCAH functionality for D2_DJ absent
     */
    @Test
    public void getIlluminatedApproachStatus_DJ_Absent() throws Exception {

        boolean getIlluminatedApproachStatus = featureSetConfigManager.getIlluminatedApproachStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId());

        Assert.assertEquals(false, getIlluminatedApproachStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_SUSPENSION_TIRE_JACK_MODE functionality for DT present
     */
    @Test
    public void getTireJackModeStatus_DT_Present() throws Exception {

        boolean getTireJackModeStatus = featureSetConfigManager.getTireJackModeStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_SUSPENSION_TIRE_JACK_MODE.getFeatureId());

        Assert.assertEquals(true, getTireJackModeStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_SUSPENSION_TIRE_JACK_MODE functionality for D2_DJ absent
     */
    @Test
    public void getTireJackModeStatus_DJ_Absent() throws Exception {

        boolean getTireJackModeStatus = featureSetConfigManager.getTireJackModeStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_SUSPENSION_TIRE_JACK_MODE.getFeatureId());

        Assert.assertEquals(false, getTireJackModeStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_SUSPENSION_DISPLAY_MESSAGES functionality for DT present
     */
    @Test
    public void getAirSuspensionWarningStatus_DT_Present() throws Exception {

        boolean getAirSuspensionWarningStatus = featureSetConfigManager.getAirSuspensionWarningStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_SUSPENSION_DISPLAY_MESSAGES.getFeatureId());

        Assert.assertEquals(true, getAirSuspensionWarningStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_SUSPENSION_DISPLAY_MESSAGES functionality for D2_DJ absent
     */
    @Test
    public void getAirSuspensionWarningStatus_DJ_Absent() throws Exception {

        boolean getAirSuspensionWarningStatus = featureSetConfigManager.getAirSuspensionWarningStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_SUSPENSION_DISPLAY_MESSAGES.getFeatureId());

        Assert.assertEquals(false, getAirSuspensionWarningStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TILT_MIRROR_IN_REVERSE functionality for DT present
     */
    @Test
    public void getTiltMirrorInReverseStatus_DT_Present() throws Exception {

        boolean getTiltMirrorInReverseStatus = featureSetConfigManager.getTiltMirrorInReverseStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_TILT_MIRROR_IN_REVERSE.getFeatureId());

        Assert.assertEquals(true, getTiltMirrorInReverseStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_TILT_MIRROR_IN_REVERSE functionality for D2_DJ absent
     */
    @Test
    public void getTiltMirrorInReverseStatus_DJ_Absent() throws Exception {

        boolean getTiltMirrorInReverseStatus = featureSetConfigManager.getTiltMirrorInReverseStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_TILT_MIRROR_IN_REVERSE.getFeatureId());

        Assert.assertEquals(false, getTiltMirrorInReverseStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getTireFillAlertStatus_DT_Present() throws Exception {

        boolean getTireFillAlertStatus = featureSetConfigManager.getTireFillAlertStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_TIRE_FILL_ALERT.getFeatureId());

        Assert.assertEquals(true, getTireFillAlertStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for D2_DJ absent
     */
    @Test
    public void getTireFillAlertStatus_DJ_Absent() throws Exception {

        boolean getTireFillAlertStatus = featureSetConfigManager.getTireFillAlertStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_TIRE_FILL_ALERT.getFeatureId());

        Assert.assertEquals(false, getTireFillAlertStatus);
    }


    /**
     * Method to test the FEATURE_PHONE_MARKETAREA functionality for PANAMA Country
     */
    @Test
    public void getMarketAreaIntegerStatus_Panoma() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getDestinationRegion(Constants.CountryCode.PANAMA)).thenReturn(Constants.MarketAreaProxy.LATAM);
        int getMarketAreaIntegerStatus = featureSetConfigManager.getDestinationRegion(

                Constants.CountryCode.PANAMA
        );
        Assert.assertEquals(2, getMarketAreaIntegerStatus);
    }


    /**
     * Method to test the FEATURE_PHONE_MARKETAREA functionality for ESTONIA Country
     */
    @Test
    public void getMarketAreaIntegerStatus_Estonia() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getDestinationRegion(Constants.CountryCode.ESTONIA)).thenReturn(Constants.DEFAULT_VALUE_ONE);
        int getMarketAreaIntegerStatus = featureSetConfigManager.getDestinationRegion(
                Constants.CountryCode.ESTONIA
        );

        Assert.assertEquals(1, getMarketAreaIntegerStatus);
    }

    /**
     * Method to test the FEATURE_PHONE_MARKETAREA functionality for ESTONIA Country
     */
    @Test
    public void getMarketAreaIntegerStatus_DJ_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getDestinationRegion(Constants.CountryCode.ESTONIA)).thenReturn(Constants.DEFAULT_VALUE_ONE);
        int getMarketAreaIntegerStatus = featureSetConfigManager.getDestinationRegion(
                Constants.CountryCode.ESTONIA
        );

        Assert.assertEquals(1, getMarketAreaIntegerStatus);
    }

    /**
     * Method to test the FEATURE_PHONE_MARKETAREA functionality for DT present
     */
    @Test
    public void getGeographicalRegion_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getGeographicalRegion(Constants.CountryCode.UGANDA)).thenReturn(Constants.GeographicalRegion.AFRICA);
        int getGeographicalRegion = featureSetConfigManager.getGeographicalRegion(
                Constants.VehicleModel.DT,
                Constants.CountryCode.UGANDA,
                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        Assert.assertEquals(6, getGeographicalRegion);
    }


    /**
     * Method to test the FEATURE_PHONE_MARKETAREA functionality for D2_DJ absent
     */
    @Test
    public void getGeographicalRegion_DJ_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getGeographicalRegion(228)).thenReturn(Constants.DEFAULT_VALUE);
        int getGeographicalRegion = featureSetConfigManager.getGeographicalRegion(
                Constants.VehicleModel.D2_DJ,
                228,
                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());

        Assert.assertEquals(0, getGeographicalRegion);
    }

    /**
     * Method to test the FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION functionality for DT present
     */
    @Test
    public void getIntegerRadioTuner_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.TAIWAN)).thenReturn(Constants.RadioTunerConfiguration.SOUTH_KOREA);
        int getIntegerRadioTuner = featureSetConfigManager.getIntegerRadioTuner(
                Constants.CountryCode.TAIWAN
        );

        Assert.assertEquals(7, getIntegerRadioTuner);
    }


    /**
     * Method to test the FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION functionality for D2_DJ absent
     */
    @Test
    public void getIntegerRadioTuner_DJ_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);

        when(mFeatureSetUtils.getRadioTunerConfiguration(228)).thenReturn(Constants.DEFAULT_VALUE);
        int getIntegerRadioTuner = featureSetConfigManager.getIntegerRadioTuner(
                228
        );

        Assert.assertEquals(0, getIntegerRadioTuner);
    }

    /**
     * Method to test the FEATURE_FORWARD_COLLISION_WARNING_SINGLE_SETTING functionality for DT present
     */
    @Test
    public void getFcwBrakeCustomerSettingsIntStatus_DT_Present() throws Exception {

        int getFcwBrakeCustomerSettingsIntStatus = featureSetConfigManager.getFcwBrakeCustomerSettingsIntStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SINGLE_SETTING.getFeatureId());

        Assert.assertEquals(1, getFcwBrakeCustomerSettingsIntStatus);
    }


    /**
     * Method to test the FEATURE_FORWARD_COLLISION_WARNING_SINGLE_SETTING functionality for D2_DJ absent
     */
    @Test
    public void getFcwBrakeCustomerSettingsIntStatus_DJ_Absent() throws Exception {

        int getFcwBrakeCustomerSettingsIntStatus = featureSetConfigManager.getFcwBrakeCustomerSettingsIntStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SINGLE_SETTING.getFeatureId());

        Assert.assertEquals(0, getFcwBrakeCustomerSettingsIntStatus);
    }

    /**
     * Method to test the FEATURE_FORWARD_COLLISION_WARNING_SENSITIVITY functionality for DT present
     */
    @Test
    public void getFcwCustomerSettingsIntegerStatus_DT_Present() throws Exception {

        int getFcwCustomerSettingsIntegerStatus = featureSetConfigManager.getFcwCustomerSettingsIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.ForwardCollisionWarningCustomer.FEATURE_2_3_OPTION,
                FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SENSITIVITY.getFeatureId());

        Assert.assertEquals(1, getFcwCustomerSettingsIntegerStatus);
    }


    /**
     * Method to test the FEATURE_FORWARD_COLLISION_WARNING_SENSITIVITY functionality for D2_DJ absent
     */
    @Test
    public void getFcwCustomerSettingsIntegerStatus_DJ_Absent() throws Exception {

        int getFcwCustomerSettingsIntegerStatus = featureSetConfigManager.getFcwCustomerSettingsIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.ForwardCollisionWarningCustomer.FEATURE_1_2_OPTION,
                FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SENSITIVITY.getFeatureId());

        Assert.assertEquals(0, getFcwCustomerSettingsIntegerStatus);
    }

    /**
     * Method to test the FEATURE_TRAILER_BRAKE_TYPE functionality for DT present
     */
    @Test
    public void getTrailerTypeIntegerStatus_DT_Present() throws Exception {

        int getTrailerTypeIntegerStatus = featureSetConfigManager.getTrailerTypeIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRAILER_BRAKE_TYPE.getFeatureId());

        Assert.assertEquals(1, getTrailerTypeIntegerStatus);
    }


    /**
     * Method to test the FEATURE_TRAILER_BRAKE_TYPE functionality for D2_DJ absent
     */
    @Test
    public void getTrailerTypeIntegerStatus_DJ_Absent() throws Exception {

        int getTrailerTypeIntegerStatus = featureSetConfigManager.getTrailerTypeIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_TRAILER_BRAKE_TYPE.getFeatureId());

        Assert.assertEquals(0, getTrailerTypeIntegerStatus);
    }

    /**
     * Method to test the FEATURE_TRAILER_NAME functionality for DT present
     */
    @Test
    public void getTrailerNameIntegerStatus_DT_Present() throws Exception {

        int getTrailerNameIntegerStatus = featureSetConfigManager.getTrailerNameIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRAILER_NAME.getFeatureId());

        Assert.assertEquals(1, getTrailerNameIntegerStatus);
    }


    /**
     * Method to test the FEATURE_TRAILER_NAME functionality for D2_DJ absent
     */
    @Test
    public void getTrailerNameIntegerStatus_DJ_Absent() throws Exception {

        int getTrailerNameIntegerStatus = featureSetConfigManager.getTrailerNameIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_TRAILER_NAME.getFeatureId());

        Assert.assertEquals(0, getTrailerNameIntegerStatus);
    }

    /**
     * Method to test the FEATURE_TRAILER_SELECTED functionality for DT present
     */
    @Test
    public void getTrailerSelectedIntegerStatus_DT_Present() throws Exception {

        int getTrailerSelectedIntegerStatus = featureSetConfigManager.getTrailerSelectedIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRAILER_SELECTED.getFeatureId());

        Assert.assertEquals(1, getTrailerSelectedIntegerStatus);
    }


    /**
     * Method to test the FEATURE_TRAILER_SELECTED functionality for D2_DJ absent
     */
    @Test
    public void getTrailerSelectedIntegerStatus_DJ_Absent() throws Exception {

        int getTrailerSelectedIntegerStatus = featureSetConfigManager.getTrailerSelectedIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_TRAILER_SELECTED.getFeatureId());

        Assert.assertEquals(0, getTrailerSelectedIntegerStatus);
    }


    /**
     * Method to test the FEATURE_WHEEL_ALIGNMENT_MODE functionality for DT present
     */
    @Test
    public void getWheelAlignmentModeIntegerStatus_DT_Present() throws Exception {

        int getWheelAlignmentModeIntegerStatus = featureSetConfigManager.getWheelAlignmentModeIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_WHEEL_ALIGNMENT_MODE.getFeatureId());

        Assert.assertEquals(1, getWheelAlignmentModeIntegerStatus);
    }


    /**
     * Method to test the FEATURE_WHEEL_ALIGNMENT_MODE functionality for D2_DJ absent
     */
    @Test
    public void getWheelAlignmentModeIntegerStatus_DJ_Absent() throws Exception {

        int getWheelAlignmentModeIntegerStatus = featureSetConfigManager.getWheelAlignmentModeIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_WHEEL_ALIGNMENT_MODE.getFeatureId());

        Assert.assertEquals(0, getWheelAlignmentModeIntegerStatus);
    }


    /**
     * Method to test the FEATURE_TRANSPORT_MODE functionality for DT present
     */
    @Test
    public void getTransportModeIntegerStatus_DT_Present() throws Exception {

        int getTransportModeIntegerStatus = featureSetConfigManager.getTransportModeIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRANSPORT_MODE.getFeatureId());

        Assert.assertEquals(1, getTransportModeIntegerStatus);
    }


    /**
     * Method to test the FEATURE_TRANSPORT_MODE functionality for D2_DJ absent
     */
    @Test
    public void getTransportModeIntegerStatus_DJ_Absent() throws Exception {

        int getTransportModeIntegerStatus = featureSetConfigManager.getTransportModeIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_TRANSPORT_MODE.getFeatureId());

        Assert.assertEquals(0, getTransportModeIntegerStatus);
    }


    /**
     * Method to test the FEATURE_ADAPTIVE_FRONT_LIGHTING_SYSTEM functionality for DT present
     */
    @Test
    public void getFrontLightingIntegerStatus_DT_Present() throws Exception {

        int getFrontLightingIntegerStatus = featureSetConfigManager.getFrontLightingIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_ADAPTIVE_FRONT_LIGHTING_SYSTEM.getFeatureId());

        Assert.assertEquals(1, getFrontLightingIntegerStatus);
    }


    /**
     * Method to test the FEATURE_ADAPTIVE_FRONT_LIGHTING_SYSTEM functionality for D2_DJ absent
     */
    @Test
    public void getFrontLightingIntegerStatus_DJ_Absent() throws Exception {

        int getFrontLightingIntegerStatus = featureSetConfigManager.getFrontLightingIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_ADAPTIVE_FRONT_LIGHTING_SYSTEM.getFeatureId());

        Assert.assertEquals(0, getFrontLightingIntegerStatus);
    }

    /**
     * Method to test the FEATURE_POWER_SIDE_STEP functionality for DT present
     */
    @Test
    public void getPowerSideStepIntegerStatus_DT_Present() throws Exception {

        int getPowerSideStepIntegerStatus = featureSetConfigManager.getPowerSideStepIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_POWER_SIDE_STEP.getFeatureId());

        Assert.assertEquals(1, getPowerSideStepIntegerStatus);
    }


    /**
     * Method to test the FEATURE_POWER_SIDE_STEP functionality for D2_DJ absent
     */
    @Test
    public void getPowerSideStepIntegerStatus_DJ_Absent() throws Exception {

        int getPowerSideStepIntegerStatus = featureSetConfigManager.getPowerSideStepIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_POWER_SIDE_STEP.getFeatureId());

        Assert.assertEquals(0, getPowerSideStepIntegerStatus);
    }

    /**
     * Method to test the FEATURE_FUEL_SAVER_DISPLAY functionality for DT present
     */
    @Test
    public void getFuelSaverDisplayIntegerStatus_DT_Present() throws Exception {

        int getFuelSaverDisplayIntegerStatus = featureSetConfigManager.getFuelSaverDisplayIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_FUEL_SAVER_DISPLAY.getFeatureId());

        Assert.assertEquals(1, getFuelSaverDisplayIntegerStatus);
    }


    /**
     * Method to test the FEATURE_FUEL_SAVER_DISPLAY functionality for D2_DJ absent
     */
    @Test
    public void getFuelSaverDisplayIntegerStatus_DJ_Absent() throws Exception {

        int getFuelSaverDisplayIntegerStatus = featureSetConfigManager.getFuelSaverDisplayIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_FUEL_SAVER_DISPLAY.getFeatureId());

        Assert.assertEquals(0, getFuelSaverDisplayIntegerStatus);
    }

    /**
     * Method to test the FEATURE_AUTOMATIC_AERO_MODE functionality for DT present
     */
    @Test
    public void getAutomaticAeroModeIntegerStatus_DT_Present() throws Exception {

        int getAutomaticAeroModeIntegerStatus = featureSetConfigManager.getAutomaticAeroModeIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_AUTOMATIC_AERO_MODE.getFeatureId());

        Assert.assertEquals(1, getAutomaticAeroModeIntegerStatus);
    }


    /**
     * Method to test the FEATURE_AUTOMATIC_AERO_MODE functionality for D2_DJ absent
     */
    @Test
    public void getAutomaticAeroModeIntegerStatus_DJ_Absent() throws Exception {

        int getAutomaticAeroModeIntegerStatus = featureSetConfigManager.getAutomaticAeroModeIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_AUTOMATIC_AERO_MODE.getFeatureId());

        Assert.assertEquals(0, getAutomaticAeroModeIntegerStatus);
    }

    /**
     * Method to test the FEATURE_SOUND_HORN_WITH_REMOTE_LOWER functionality for DT present
     */
    @Test
    public void getSoundHornLowerLockIntegerStatus_DT_Present() throws Exception {

        int getSoundHornLowerLockIntegerStatus = featureSetConfigManager.getSoundHornLowerLockIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_SOUND_HORN_WITH_REMOTE_LOWER.getFeatureId());

        Assert.assertEquals(1, getSoundHornLowerLockIntegerStatus);
    }


    /**
     * Method to test the FEATURE_SOUND_HORN_WITH_REMOTE_LOWER functionality for D2_DJ absent
     */
    @Test
    public void getSoundHornLowerLockIntegerStatus_DJ_Absent() throws Exception {

        int getSoundHornLowerLockIntegerStatus = featureSetConfigManager.getSoundHornLowerLockIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_SOUND_HORN_WITH_REMOTE_LOWER.getFeatureId());

        Assert.assertEquals(0, getSoundHornLowerLockIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU functionality for DT present
     */
    @Test
    public void getFlashLightsCustomerSettingsIntegerStatus_DT_Present() throws Exception {

        int getFlashLightsCustomerSettingsIntegerStatus = featureSetConfigManager.getFlashLightsCustomerSettingsIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU.getFeatureId());

        Assert.assertEquals(1, getFlashLightsCustomerSettingsIntegerStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU functionality for D2_DJ absent
     */
    @Test
    public void getFlashLightsCustomerSettingsIntegerStatus_DJ_Absent() throws Exception {

        int getFlashLightsCustomerSettingsIntegerStatus = featureSetConfigManager.getFlashLightsCustomerSettingsIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU.getFeatureId());

        Assert.assertEquals(0, getFlashLightsCustomerSettingsIntegerStatus);
    }

    /**
     * Method to test the FEATURE_EC_MIRROR_AUTO_DIM functionality for DT present
     */
    @Test
    public void getEcMirrorAutoDimIntegerStatus_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.AUTO_DIMMING_MIRROR_HARD_BUTTON_PRESENT)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.INTERIOR_EC_MIRROR_PRESENT)).thenReturn(Constants.CameraConstants.SET);

        int getEcMirrorAutoDimIntegerStatus = featureSetConfigManager.getEcMirrorAutoDimIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_EC_MIRROR_AUTO_DIM.getFeatureId());

        Assert.assertEquals(1, getEcMirrorAutoDimIntegerStatus);
    }


    /**
     * Method to test the FEATURE_EC_MIRROR_AUTO_DIM functionality for D2_DJ absent
     */
    @Test
    public void getEcMirrorAutoDimIntegerStatus_DJ_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.AUTO_DIMMING_MIRROR_HARD_BUTTON_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.INTERIOR_EC_MIRROR_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        int getEcMirrorAutoDimIntegerStatus = featureSetConfigManager.getEcMirrorAutoDimIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_EC_MIRROR_AUTO_DIM.getFeatureId());

        Assert.assertEquals(0, getEcMirrorAutoDimIntegerStatus);
    }

    /**
     * Method to test the FEATURE_PHONE_INFORMATION_ON_CLUSTER functionality for DT present
     */
    @Test
    public void getShowPhoneInfoIntegerStatus_DT_Present() throws Exception {


        int getShowPhoneInfoIntegerStatus = featureSetConfigManager.getShowPhoneInfoIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId());

        Assert.assertEquals(0, getShowPhoneInfoIntegerStatus);
    }


    /**
     * Method to test the FEATURE_PHONE_INFORMATION_ON_CLUSTER functionality for D2_DJ
     */
    @Test
    public void getShowPhoneInfoIntegerStatus_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.PHONE_INFORMATION_IN_CLUSTER_ENABLED)).thenReturn(Constants.CameraConstants.SET);

        int getShowPhoneInfoIntegerStatus = featureSetConfigManager.getShowPhoneInfoIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId());

        Assert.assertEquals(1, getShowPhoneInfoIntegerStatus);
    }

    /**
     * Method to test the FEATURE_REAR_CARGO_GUIDANCE_LIGHTS functionality for DT present
     */
    @Test
    public void getRcGuidanceLightsIntegerStatus_DT_Present() throws Exception {


        int getRcGuidanceLightsIntegerStatus = featureSetConfigManager.getRcGuidanceLightsIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_REAR_CARGO_GUIDANCE_LIGHTS.getFeatureId());

        Assert.assertEquals(Constants.DEFAULT_VALUE_ONE, getRcGuidanceLightsIntegerStatus);
    }


    /**
     * Method to test the FEATURE_REAR_CARGO_GUIDANCE_LIGHTS functionality for D2_DJ
     */
    @Test
    public void getAutomaticSideStepIntegerStatus_D2_DJ() throws Exception {

        int getAutomaticSideStepIntegerStatus = featureSetConfigManager.getAutomaticSideStepIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId());

        Assert.assertEquals(1, getAutomaticSideStepIntegerStatus);
    }

    /**
     * Method to test the FEATURE_AUTOMATIC_SIDE_STEP functionality for DT present
     */
    @Test
    public void getAutomaticSideStepIntegerStatus_DT_Present() throws Exception {


        int getAutomaticSideStepIntegerStatus = featureSetConfigManager.getAutomaticSideStepIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId());

        Assert.assertEquals(0, getAutomaticSideStepIntegerStatus);
    }


    /**
     * Method to test the FEATURE_AUTOMATIC_SIDE_STEP functionality for D2_DJ
     */
    @Test
    public void getRcGuidanceLightsIntegerStatus_D2_DJ() throws Exception {

        int getRcGuidanceLightsIntegerStatus = featureSetConfigManager.getRcGuidanceLightsIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId());

        Assert.assertEquals(1, getRcGuidanceLightsIntegerStatus);
    }

    /**
     * Method to test the FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM functionality for DT present
     */
    @Test
    public void getTrailerTirePressureIntegerStatus_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TRAILER_TPM)).thenReturn(Constants.CameraConstants.SET);

        int getTrailerTirePressureIntegerStatus = featureSetConfigManager.getTrailerTirePressureIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM.getFeatureId());

        Assert.assertEquals(1, getTrailerTirePressureIntegerStatus);
    }

    /**
     * Method to test the FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM functionality for DT present
     */
    @Test
    public void get3RDRowPowerSeatIntegerStatus_RU_Present() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.THIRD_ROW_LOCK_CSO);

        int getDestination = featureSetConfigManager.getPNetIntegerValue(
                mFeatureData,
                Constants.CountryCode.UNITED_ARAB_EMIRATES,
                Constants.VehicleModel.RU
        );

        Assert.assertEquals(0, getDestination);

        int getTrailerTirePressureIntegerStatus = featureSetConfigManager.getIntegerPnetStatus_Ru(
                Constants.VehicleModel.RU,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_3RD_ROW_POWER_SEAT_LOCKOUT.getFeatureId());

        Assert.assertEquals(1, getTrailerTirePressureIntegerStatus);
    }

    /**
     * Method to test the FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM functionality for DT present
     */
    @Test
    public void get3RDRowPowerSeatIntegerStatus_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.THIRD_ROW_LOCK_CSO))
                .thenReturn(Constants.CameraConstants.SET);

        int getTrailerTirePressureIntegerStatus = featureSetConfigManager.getIntegerPnetStatus_Ru(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_3RD_ROW_POWER_SEAT_LOCKOUT.getFeatureId());

        Assert.assertEquals(0, getTrailerTirePressureIntegerStatus);
    }


    /**
     * Method to test the FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM functionality for D2_DJ absent
     */
    @Test
    public void getTrailerTirePressureIntegerStatus_D2_DJ_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TRAILER_TPM)).thenReturn(Constants.CameraConstants.NOT_SET);
        int getTrailerTirePressureIntegerStatus = featureSetConfigManager.getTrailerTirePressureIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM.getFeatureId());

        Assert.assertEquals(0, getTrailerTirePressureIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_HEATED_STEERING_WHEEL functionality for DT present
     */
    @Test
    public void getHeatedSteeringWheelIntegerStatus_DT_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);

        boolean getHeatedSteeringWheelIntegerStatus = featureSetConfigManager.getHeatedSteeringWheelStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId());

        Assert.assertEquals(true, getHeatedSteeringWheelIntegerStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_HEATED_STEERING_WHEEL functionality for D2_DJ absent
     */
    @Test
    public void getHeatedSteeringWheelIntegerStatus_D2_DJ_Absent() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.NOT_SET);
        int getHeatedSteeringWheelIntegerStatus = featureSetConfigManager.getHeatedSteeringWheelIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId());

        Assert.assertEquals(0, getHeatedSteeringWheelIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_HEATED_STEERING_WHEEL functionality for D2_DJ absent
     */
    @Test
    public void getHeatedSteeringWheelIntegerStatus_DS() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        int getHeatedSteeringWheelIntegerStatus = featureSetConfigManager.getHeatedSteeringWheelIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL_WITH_LEVEL.getFeatureId());

        Assert.assertEquals(1, getHeatedSteeringWheelIntegerStatus);
    }

    /**
     * Method to test the getForwardFacingCameraStatus functionality for D2_DJ absent
     */
    @Test
    public void getForwardFacingCameraStatus() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        boolean getHeatedSteeringWheelIntegerStatus = featureSetConfigManager.getForwardFacingCameraStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId());

        Assert.assertEquals(true, getHeatedSteeringWheelIntegerStatus);
    }

    /**
     * Method to test the getDigitalChmslCameraStatus functionality for D2_DJ absent
     */
    @Test
    public void getDigitalChmslCameraStatus() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        boolean getHeatedSteeringWheelIntegerStatus = featureSetConfigManager.getDigitalChmslCameraStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_CARGO_CAM.getFeatureId());

        Assert.assertEquals(true, getHeatedSteeringWheelIntegerStatus);
    }

    /**
     * Method to test the getCargoCamStatus functionality for D2_DJ absent
     */
    @Test
    public void getCargoCamStatus() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.PROXI_TRSCM)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        boolean status = featureSetConfigManager.getDigitalChmslCameraStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_CARGO_CAM.getFeatureId());

        Assert.assertTrue(status);
    }

    /**
     * Method to test the SignatureLighting functionality for RU present
     */
    @Test
    public void getSignatureLightingStatus() throws Exception {

        int getSignatureLightingStatus = featureSetConfigManager.getSignatureLighting(
                Constants.VehicleModel.RU,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_SIGNATURE_LIGHTING.getFeatureId());

        Assert.assertEquals(1, getSignatureLightingStatus);
    }

    /**
     * Method to test the SignatureLighting functionality for RU absent
     */
    @Test
    public void getSignatureLightingAbsentStatus() throws Exception {

        int getSignatureLightingStatus = featureSetConfigManager.getSignatureLighting(
                Constants.VehicleModel.RU,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_SIGNATURE_LIGHTING.getFeatureId());

        Assert.assertEquals(0, getSignatureLightingStatus);
    }

    /**
     * Method to test the getDigitalChmslCameraStatus functionality for D2_DJ absent
     */
    @Test
    public void getDigitalChmslCameraGuidelinesStatus() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA_DYNAMIC_CENTERLINE)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        boolean getHeatedSteeringWheelIntegerStatus = featureSetConfigManager.getDigitalChmslCameraStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE_GUIDELINES.getFeatureId());

        Assert.assertEquals(true, getHeatedSteeringWheelIntegerStatus);
    }

    /**
     * Method to test the getTRGCameraStatus functionality for D2_DJ absent
     */
    @Test
    public void getTRGCameraStatus() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        boolean status = featureSetConfigManager.getTrGCameraStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getTGWMStatus functionality for D2_DJ absent
     */
    @Test
    public void getTGWMStatus() throws Exception {
        boolean getHeatedSteeringWheelIntegerStatus = featureSetConfigManager.getTgwmStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_CARGO_CAM.getFeatureId());

        Assert.assertEquals(true, getHeatedSteeringWheelIntegerStatus);
    }


    /**
     * Method to test the getCameraAppStatus functionality for D2_DJ absent
     */
    @Test
    public void getCameraAppStatus() throws Exception {

        boolean getHeatedSteeringWheelIntegerStatus = featureSetConfigManager.getCameraAppStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_VEHICLE_CAMERAS.getFeatureId());

        Assert.assertEquals(true, getHeatedSteeringWheelIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT functionality for DT present
     */
    @Test
    public void getAutoOnDriverStatus_DT_Present() throws Exception {


        int getAutoOnDriverStatus = featureSetConfigManager.getAutoOnDriverStatus(
                Constants.VehicleModel.DT,
                Constants.AutoOnDriverComfort.FEATURE_12_OPTION,
                FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        Assert.assertEquals(1, getAutoOnDriverStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT functionality for D2_DJ present
     */
    @Test
    public void getAutoOnDriverStatus_D2_DJ_Present() throws Exception {


        int getAutoOnDriverStatus = featureSetConfigManager.getAutoOnDriverStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.AutoOnDriverComfort.FEATURE_23_OPTION,
                FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        Assert.assertEquals(2, getAutoOnDriverStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT functionality for D2_DJ absent
     */
    @Test
    public void getAutoOnDriverStatus_D2_DJ_Absent() throws Exception {

        int getAutoOnDriverStatus = featureSetConfigManager.getAutoOnDriverStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.DEFAULT_VALUE_THREE,
                FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());

        Assert.assertEquals(0, getAutoOnDriverStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TRAILER_LENGTH_BLIND_SPOT_ALERT functionality for DT present
     */
    @Test
    public void getTrailerLengthIntegerStatus_DT_Present() throws Exception {


        int getTrailerLengthIntegerStatus = featureSetConfigManager.getTrailerLengthIntegerStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_TRAILER_LENGTH_BLIND_SPOT_ALERT.getFeatureId());

        Assert.assertEquals(1, getTrailerLengthIntegerStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_TRAILER_LENGTH_BLIND_SPOT_ALERT functionality for D2_DJ absent
     */
    @Test
    public void getTrailerLengthIntegerStatus_D2_DJ_Absent() throws Exception {

        int getTrailerLengthIntegerStatus = featureSetConfigManager.getTrailerLengthIntegerStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_TRAILER_LENGTH_BLIND_SPOT_ALERT.getFeatureId());

        Assert.assertEquals(0, getTrailerLengthIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU functionality for DT present
     */
    @Test
    public void getTyrePressureUnitStatus_DT_Present() throws Exception {


        boolean getTyrePressureUnitStatus = featureSetConfigManager.getTyrePressureUnitStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU.getFeatureId());

        Assert.assertEquals(true, getTyrePressureUnitStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU functionality for D2_DJ absent
     */
    @Test
    public void getTyrePressureUnitStatus_D2_DJ_Absent() throws Exception {

        boolean getTyrePressureUnitStatus = featureSetConfigManager.getTyrePressureUnitStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU.getFeatureId());

        Assert.assertEquals(false, getTyrePressureUnitStatus);
    }

    /**
     * Method to test the FEATURE_SYSTEM_SCREEN_OFF functionality for DT present
     */
    @Test
    public void getScreenOffStatus_DT_Present() throws Exception {


        boolean getScreenOffStatus = featureSetConfigManager.getScreenOffStatus(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId());

        Assert.assertEquals(true, getScreenOffStatus);
    }


    /**
     * Method to test the FEATURE_SYSTEM_SCREEN_OFF functionality for D2_DJ present
     */
    @Test
    public void getScreenOffStatus_D2_DJ_Present() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.RADIO_DISPLAY_ON_OFF_SOFTKEY_PRESENT)).thenReturn(Constants.CameraConstants.SET);

        boolean getScreenOffStatus = featureSetConfigManager.getScreenOffStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId());

        Assert.assertEquals(true, getScreenOffStatus);
    }

    /**
     * Method to test the FEATURE_SYSTEM_SCREEN_OFF functionality for D2_DJ absent
     */
    @Test
    public void getScreenOffStatus_D2_DJ_Absent() throws Exception {

        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.RADIO_DISPLAY_ON_OFF_SOFTKEY_PRESENT)).thenReturn(Constants.CameraConstants.NOT_SET);

        boolean getScreenOffStatus = featureSetConfigManager.getScreenOffStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.NOT_SET,
                FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId());

        Assert.assertEquals(false, getScreenOffStatus);
    }


    /**
     * Method to test getStatus Functionality for RADIO_DISPLAY_ON_OFF_SOFTKEY_PRESENT Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getPNetVehicleModelStatus() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.RADIO_DISPLAY_ON_OFF_SOFTKEY_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.DSP_SK_PRESENT);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }


    /**
     * Method to test getStatus Functionality for RKE_LINKED_TO_MEMORY_CUSTOMER_SETTINGS_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getRkLinkedToMenuStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.RKE_LINKED_TO_MEMORY_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for DEFAULT_ALWAYS_FALSE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getRecirculationStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for DEFAULT_ALWAYS_TRUE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getFOTAStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getRearCargoGuidelinesStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.REAR_CARGO_GUIDANCE_LIGHTS_ENABLE);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(Constants.CameraConstants.SET, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetTeenKeyStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.TEEN_KEY_EARLY_FUEL_WARNING_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }


    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetTeenKeyFuelStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.TEEN_KEY_FUEL_POP_UP_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetTeenKeyBlindSpotStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.TEEN_KEY_BLIND_SPOT_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetTeenKeyForwardBrakingStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.TEEN_KEY_FCW_BRAKING_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetTeenKeyForwardSensitivityStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.TEEN_KEY_FCW_SENSITIVITY_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetTeenKeyFlashLampStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.FLASH_LAMPS_WITH_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetTeenKeySlidingDoorStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.SLIDING_DOOR_ALERT_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetTeenKeyHandsFreeDoorStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.HANDS_FREE_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetModelYearStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.MODEL_YEAR);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetLaneTorqueStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.LANE_DEPARTURE_TORQUE_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(2, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetCSWMStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.CSWM);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetTrailerLengthStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.TRAILER_LENGTH_BLIND_SPOT_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetAutoOnDriverStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.AUTO_ON_DRIVER_COMFORT_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetHeatedSteeringWheelStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.HEATED_STEERING_WHEEL_PRESENT);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetFrontVentedSeatStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetFrontHeatedSeatStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetHeadRestStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.HEADREST_PRESENT);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }


    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetLaneDepartureStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.LANE_DEPARTURE_TORQUE_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(2, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetLaneDepartureTorqueStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.LANE_DEPARTURE_WARNING_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(2, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetAutomaticSideStepStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.AUTOMATIC_SIDE_STEP_CSM);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }


    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetRearCargoGuidanceStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.REAR_CARGO_GUIDANCE_LIGHTS_ENABLE);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(Constants.CameraConstants.SET, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetShowPhoneInfoStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.SHOW_PHONE_INFORMATION_IN_CLUSTER_ENABLED);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetInteriorEcMirrorStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.INTERIOR_EC_MIRROR_PRESENT);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetFlashLightStatus() throws Exception {

        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.FLASH_LIGHTS_WITH_REMOTE_LOWER_LOCK_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetSoundHornStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.SOUND_HORN_WITH_REMOTE_LOWER_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }


    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetAutoAeroModeStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.AUTOMATIC_AERO_MODE_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetFuelSaverStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FUEL_SAVER_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPnetPowerSideStepStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.POWER_SIDE_STEP_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerAdaptiveFrontLightStepStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.ADAPTIVE_FRONT_LIGHTING_SYSTEM_CUSTOMER_SETTINGS_PRESENT);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }


    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPNetTransportModeStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TRANSPORT_MODE_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }


    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPNetWheelAlighnmentStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.WHEEL_ALIGNMENT_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPNetTrailerSelectedStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TRAILER_SELECTED_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPNetTrailerNameStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TRAILER_NAME_CUSTOMER_SETTINGS_PRESENT);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPNetTrailerTypeStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TRAILER_TYPE_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPNetForwardCollisionStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FORWARD_COLLISION_WARNING_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }


    /**
     * Method to test getStatus Functionality for REAR_CARGO_GUIDANCE_LIGHTS_ENABLE Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerPNetForwardCollisionBrakeStatus() throws Exception {

        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FORWARD_COLLISION_WARNING_AND_BRAKE_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_PedestrianEmergency() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.PEDESTRIAN_EMERGENCY_BRAKING);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_HVAC_R() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.HVAC_R);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_TBM_SEC_GENERATION() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.TBM_SECOND_GENERATION);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Comfort menu
     *
     * @throws Exception
     */
    @Test
    public void test_GetComfortStatus_DS() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(4);
        boolean getStatus = featureSetConfigManager.getComfortStatus(Constants.VehicleModel.DS, Constants.FeatureAvailability.PRESENT, mFeatureData.getId()
        );
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Comfort menu
     *
     * @throws Exception
     */
    @Test
    public void test_GetComfortStatus_RU() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(6);
        boolean getStatus = featureSetConfigManager.getComfortStatus(Constants.VehicleModel.RU, Constants.FeatureAvailability.PRESENT, mFeatureData.getId()
        );
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Passenger temperature
     *
     * @throws Exception
     */
    @Test
    public void test_GetHvacStatus_passengerTemperature() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(6);
        boolean getStatus = featureSetConfigManager.getHvacStatus(Constants.VehicleModel.DT, 4, FeatureSet.FEATURE_VEHICLE_PASSENGER_TEMPERATURE.getFeatureId()
        );
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Sync
     *
     * @throws Exception
     */
    @Test
    public void test_GetHvacStatus_Sync() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(6);
        boolean getStatus = featureSetConfigManager.getHvacStatus(Constants.VehicleModel.D2_DJ, 2, FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId()
        );
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for Auto Temperature
     *
     * @throws Exception
     */
    @Test
    public void test_GetHvacStatus_AutoTemperature() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(6);
        boolean getStatus = featureSetConfigManager.getHvacStatus(Constants.VehicleModel.RU, 2, FeatureSet.FEATURE_VEHICLE_AUTO_TEMPERATURE.getFeatureId()
        );
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for rear zone temperature
     *
     * @throws Exception
     */
    @Test
    public void test_GetHvacStatus_RearZoneTemperature() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_R)).thenReturn(1);
        boolean getStatus = featureSetConfigManager.getHvacStatus(Constants.VehicleModel.RU, 6, FeatureSet.FEATURE_REAR_ZONE_TEMPERATURE.getFeatureId()
        );
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for rear auto temperature
     *
     * @throws Exception
     */
    @Test
    public void test_GetHvacStatus_RearAutoTemperature() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_R)).thenReturn(1);
        boolean getStatus = featureSetConfigManager.getHvacStatus(Constants.VehicleModel.RU, 5, FeatureSet.FEATURE_VEHICLE_REAR_AUTO_TEMPERATURE.getFeatureId()
        );
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_DESTINATION() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.DESTINATION);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_HANDS_FREE_LIFTGATE_CUSTOMER_SETTINGS_MENU() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.HANDS_FREE_LIFTGATE_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_POWER_LIFTGATE_CHIME_CUSTOMER_SETTINGS_MENU() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.POWER_LIFTGATE_CHIME_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_DISPLAY_COMPASS_HEADING_PRESENT() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.DISPLAY_COMPASS_HEADING_PRESENT);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_HVAC_CONFIGURATION() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.HVAC_CONFIGURATION);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_DEFROST_MODE_AND_HEATED_MIRRORS_PRESENT() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.DEFROST_MODE_AND_HEATED_MIRRORS_PRESENT);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_BLM_PRSNT_BED_LOWERING_MODE_SOFTKEY_PRESENT() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.BLM_PRSNT_BED_LOWERING_MODE_SOFTKEY_PRESENT);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_ICS_I() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.ICS_I);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusHEATED_STEERING_WHEEL_PRESENT() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.HEATED_STEERING_WHEEL_PRESENT);
        boolean getStatus = featureSetConfigManager.getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusCHMSL_CAMERA_STATUS() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.CHMSL_CAMERA);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusTRG_CAMERA_STATUS() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusForward_Facing_Camera() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.OFF_ROAD_CAMERA);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusDigital_CHMSL_Camera() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.DIGITAL_CHMSL_CAMERA);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusCameraAppStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.PROXI_CAMERA_APP_PRESENT);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusTrGCameraStatusStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TRAILER_REVERSE_GUIDANCE);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusTGWMStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TGWM);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusBackupCamStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusAuxCam1Status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.DGTL_RVC_PRSNT);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusAuxCam2Status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.AUXILIARY_TRAILER_CAMERA);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_DAB_Status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.DAB_DMB_PRESENT);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_USB_Status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.USB_PRESENCE);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_AUX_cable_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.AUX_PRESENCE);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_FM2_Radio_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.ANTENNA_TYPE);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_Driver_Heated_Seat_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.CSWM);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_Driver_Vented_Seat_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_Selectable_tire_fill_alert() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.SELECTABLE_TIRE_FILL_ALERT);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_EPB_Maintenance_Status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.EPB_SERVICE_MODE_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_Rain_sensor_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.RAIN_SENSITIVE_WIPERS_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_Auto_Door_Lock_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.AUTO_DOOR_LOCK_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_CunsumptionUnitStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.CONSUMPTION_UNIT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_Distance_unit_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.DISTANCE_UNIT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_Temperature_Unit_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TEMPERATURE_UNIT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_Speed_unit_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.SPEED_UNIT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_SeriusXm_status() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.ME_SDARS_PRESENCE);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_getSurroundViewCameraDelay() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.SURROUND_VIEW_CAMERA_DELAY_CUSTOMER_SETTING_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_getBackupCameraDynamicGuidelines() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_getAnalogChmslGuidelines() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.REAR_CARGO_GUIDANCE_LIGHTS_ENABLE_DISABLE_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_getSurroundViewCameraGuidelines() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.SURROUND_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTING_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_getForwardFacingCameraGuidelines() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FORWARD_FACING_CAMERA_GRIDLINES);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_getMirrorDimStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.INTERIOR_EC_MIRROR_PRESENT);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_getAutoFoldmirrorFunction() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.POWER_FOLDING_MIRROR_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_getPaddleShifterMenu() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.PADDLE_SHIFTER_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusDsp_Sk_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.DSP_SK_PRESENT);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusPressure_Unit_Customer_Settings_Menu() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.PRESSURE_UNIT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusFlash_Lights_With_Remote_Lower_Lock_Customer_Settings_Menu() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FLASH_LIGHTS_WITH_REMOTE_LOWER_LOCK_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusTire_Fill_Alert_Customer_Settings_Menu() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TIRE_FILL_ALERT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusTilt_Mirror_In_Reverse_Customer_Settings_Menu() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TILT_MIRROR_IN_REVERSE_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusAir_supension() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.AIR_SUSPENSION_WARNING_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusTire_Jack_Mode() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TIRE_JACK_MODE_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusIlluminated_Approach() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.ILLUMINATED_APPROACH_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_Hill_Start_Assist() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.HILL_START_ASSIST_CUSTOMER_SETTINGS_PRESENT);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_Power_Accessory_Delay() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.POWER_ACCESSORY_DELAY_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusEasy_Exit_Seat() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.EASY_EXIT_SEAT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusHeadLamps_On_with_wiper() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.HEADLAMPS_ON_WITH_WIPER_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_Rke_Linked_To_Memory_Customer_Settings_Menu() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.RKE_LINKED_TO_MEMORY_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusTorque_Unit_Customer_Settings_Menu() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TORQUE_UNIT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusPower_Unit_Customer_Settings_Menu() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.POWER_UNIT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusAutoPark_Customer() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.AUTO_PARK_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusAuto_High_Beam() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.AUTO_HIGH_BEAM_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatus_Flash_lamps() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FLASH_LAMPS_WITH_LOCK_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusAuto_Door_Unlock() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.AUTO_DOOR_UNLOCK_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusSound_Horn_With_Remote_Lock() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.SOUND_HORN_WITH_REMOTE_LOCK_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusSound_Horn_with_Remote_start() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.SOUND_HORN_WITH_REMOTE_START_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusRke_Unlock_Customer_settings() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.RKE_UNLOCK_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusPassive_Entry_Customer_settings() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.PASSIVE_ENTRY_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusBlindSpot_Alert() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.BLIND_SPOT_ALERT_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusHeadlamp_off_Delay() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.HEADLAMP_OFF_DELAY_CUSTOMER_SETTINGS_MENU);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetIntegerKeySenseSpeedStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TEEN_KEY_MAX_SPEED_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getRearSeatReminderAlert() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FOA_PRESENCE);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerUnitSetStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.US_METRIC_CUSTOMER_SETTINGS_MENU);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getUniqueCoreSteeringWheel() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.UNIQUE_CORE_STEERING_WHEEL);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(1, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getSignatureLighting() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.SIGNATURE_CSO);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.DT);
        Assert.assertEquals(0, getStatus);
    }



    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnetStatusDayTime_RunningLights() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.DAYTIME_RUNNING_LIGHTS_CUSTOMER_SETTINGS_PRESENT);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test getStatus Functionality for ITBM Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getTpmStatus() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TRAILER_TPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureData.getProxi()).thenReturn(Constants.PNetVehicleProxy.ITBM);
        int getStatus = featureSetConfigManager.getPNetIntegerValue(mFeatureData, Constants.CameraConstants.SET,
                Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(1, getStatus);
    }


    /**
     * Method to test the getDefaultValue functionality for TORO - RPM FEATURE
     */
    @Test
    public void test_GetDefaultValue_Toro_Rpm() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TORO,
                FeatureSet.FEATURE_RPM.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE - ODO METER FEATURE
     */
    @Test
    public void test_GetDefaultValue_Renegade_Odo_Meter() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.RENEGADE,
                FeatureSet.FEATURE_ODO_METER.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE - FUEL LEVEL LOW FEATURE
     */
    @Test
    public void test_GetDefaultValue_Renegade_Fuel_level_low() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.RENEGADE,
                FeatureSet.FEATURE_FUEL_LEVEL_LOW.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for 500Bev - DOOR STATUS FEATURE
     */
    @Test
    public void test_GetDefaultValue_500Bev_Door_Status() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.F500BEV,
                FeatureSet.FEATURE_DOOR_STATUS.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for 500Bev - ENVIRONMENT DATA TEMPERATURE Feature
     */
    @Test
    public void test_GetDefaultValue_500Bev_Environment_Data_Temp(){
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.F500BEV,
                FeatureSet.FEATURE_ENVIRONMENT_DATA_TEMPERATURE.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for ProMaster - HOOD STATUS Feature
     */
    @Test
    public void test_GetDefaultValue_ProMaster_Hood_Status(){
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.PROMASTER,
                FeatureSet.FEATURE_HOOD_STATUS.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE - FEATURE TRUNK STATUS Feature
     */
    @Test
    public void test_GetDefaultValue_Renegade_Trunk_Status() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.RENEGADE,
                FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE - TIRE PRESSURE Feature
     */
    @Test
    public void test_GetDefaultValue_Renegade_Tire_pressure() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.RENEGADE,
                FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for COMPASS - IPC TYPE Feature
     */
    @Test
    public void test_GetDefaultValue_Compass_Ipc_Type() {
        int getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.COMPASS, Constants.DEFAULT_VALUE,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(Constants.DEFAULT_VALUE_THREE, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Unit Set
     */
    @Test
    public void test_GetDefaultValue_Dt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        int getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DT, Constants.DEFAULT_VALUE,
                FeatureSet.FEATURE_VEHICLE_UNIT_SET.getFeatureId());
        Assert.assertEquals(Constants.DEFAULT_VALUE, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for COMPASS - IPC TYPE Feature
     */
    @Test
    public void test_PNetGetDefaultValue_Dt_Ipc_Type() {
        int getDefaultValue = featureSetConfigManager.getPNetDefaultValue(Constants.VehicleModel.DT, Constants.DEFAULT_VALUE,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(Constants.DEFAULT_VALUE_NINE, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for DS - Current Gear Feature
     */
    @Test
    public void test_PNetGetDefaultValue_Ds_Current_Gear() {
        boolean status = featureSetConfigManager.getPNetDefaultBooleanValue(Constants.VehicleModel.DS,
                Constants.DEFAULT_VALUE,
                FeatureSet.FEATURE_CURRENT_GEAR.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Blind Spot Trailer Detection.
     */
    @Test
    public void test_BlindspotTrailerDetection() {
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.MODEL_YEAR)).thenReturn(Constants.MODEL_YEAR_VALUE_23);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BLINDSPOT_TRAILER_DETECTION);
        int status = featureSetConfigManager.getBlindspotTrailerDetectionDT25(Constants.VehicleModel.DT,
                Constants.DEFAULT_VALUE_ONE,
                FeatureSet.FEATURE_BLINDSPOT_TRAILER_DETECTION.getFeatureId());
        Assert.assertEquals(1, status);
    }

    @Test
    public void test_forward_camera_facing_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        boolean status = featureSetConfigManager.getForwardFacingCameraStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId());
        Assert.assertTrue(status);
    }

    @Test
    public void test_surround_view_camera_status_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DGTL_RVC_PRSNT)).thenReturn(Constants.RvcConstants.DIGITAL);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        boolean status = featureSetConfigManager.getTrgCameraStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());
        Assert.assertTrue(status);
    }

    @Test
    public void test_camera_mirror_view_status_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TRAILER_REVERSE_GUIDANCE)).thenReturn(Constants.CameraConstants.SET);
        boolean status = featureSetConfigManager.getCameraAppStatus(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId());
        Assert.assertTrue(status);
    }

    @Test
    public void test_surround_view_camera_delay_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        boolean status = featureSetConfigManager.getSurroundViewCameraDelay(
                Constants.VehicleModel.D2_DJ,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId());
        Assert.assertTrue(status);
    }

    @Test
    public void test_fwd_facing_camera_guideline_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        boolean status = featureSetConfigManager.getForwardFacingCameraGuidelines(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId());
        Assert.assertTrue(status);
    }

    @Test
    public void test_surround_view_camera_guidelines_D2_DJ() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING)).thenReturn(Constants.CameraConstants.SET);
        boolean status = featureSetConfigManager.getgetSurroundViewCameraGuidelines(
                Constants.VehicleModel.D2_DJ,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - EPB Service Mode.
     */
    @Test
    public void test_Epb_Service_Mode() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTO_PARK_BRAKE_MENU);
        int status = featureSetConfigManager.getEpbServiceModeDt25(Constants.VehicleModel.DT,
                Constants.DEFAULT_VALUE_ONE,
                FeatureSet.FEATURE_EPB_SERVICE_MODE.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Suspension Default Ride Heigh.
     */
    @Test
    public void test_Suspension_Default_Ride_Heigh() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_27);
        int status = featureSetConfigManager.getSuspensionFeatureDT25(Constants.VehicleModel.DT,
                Constants.DEFAULT_VALUE_ONE,
                FeatureSet.FEATURE_VEHICLE_SUSPENSION_DEFAULT_RIDE_HEIGH.getFeatureId());
        Assert.assertEquals(0, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Rain Sensor Status Value.
     */
    @Test
    public void test_Rain_Sensor_Status_Value() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.RAIN_SENSOR);
        boolean status = featureSetConfigManager.getRainSensorStatusValueDt25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_RAIN_SENSOR.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Auto Door Locks Value.
     */
    @Test
    public void test_Auto_Door_Locks_Value() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTO_CLOSE_MENU);
        boolean status = featureSetConfigManager.getAutoDoorLocksValueDt25(Constants.VehicleModel.DT,
                Constants.FeatureEnableState.ENABLED,
                FeatureSet.FEATURE_VEHICLE_RAIN_SENSOR.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Tire Pressure Unit Value.
     */
    @Test
    public void test_Tire_PressureUnit_Value() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.TYRE_PRESSURE_UNIT_MENU);
        boolean status = featureSetConfigManager.getTirePressureUnitValueDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - SRT Status Value Power.
     */
    @Test
    public void test_Srt_Status_Value_Power() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SRT);
        boolean status = featureSetConfigManager.getSrtStatusValueDt25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_POWER_UNIT.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - SRT_Status_Value Torque.
     */
    @Test
    public void test_Srt_Status_Value_Torque() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SRT);
        boolean status = featureSetConfigManager.getSrtStatusValueDt25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_TORQUE_UNIT.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -EASY ENTRY MENU.
     */
    @Test
    public void test_Easy_Entry_Menu_Status() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.EASY_ENTRY_MENU);
        boolean status = featureSetConfigManager.getEasyEntryMenuStatusDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_DRIVER_EASY_EXIT_SEAT.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Hill Start Assist.
     */
    @Test
    public void test_Hill_Start_Menu_Status() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HILL_START_MENU_PRESENCE);
        boolean status = featureSetConfigManager.getHillStartMenuStatusDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HILL_START_ASSIST.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Paddle Shifter Menu .
     */
    @Test
    public void test_Paddle_Shifter_Menu_Value() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.PADDLE_SHIFTER_MENU);
        boolean status = featureSetConfigManager.getPaddleShifterMenuValueDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_PADDLE_SHIFTER.getFeatureId());
        Assert.assertTrue(status);
    }


    /**
     * Method to test the getDefaultValue functionality for DT25 -Suspension Auto Entry Status.
     */
    @Test
    public void test_Suspension_Auto_Entry_Status() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_27);
        boolean status = featureSetConfigManager.getSuspensionAutoEntryStatusDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SUSPENSION_AUTO_ENTRY_EXIT.getFeatureId());
        Assert.assertFalse(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Suspension Tire Jack Mode.
     */
    @Test
    public void test_Suspension_Tire_Jack_Status() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_27);
        boolean status = featureSetConfigManager.getSuspensionAutoEntryStatusDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SUSPENSION_TIRE_JACK_MODE.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Suspension Display Messages.
     */
    @Test
    public void test_Suspension_Display_Message_Status() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_27);
        boolean status = featureSetConfigManager.getSuspensionAutoEntryStatusDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SUSPENSION_DISPLAY_MESSAGES.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Suspension Display Messages.
     */
    @Test
    public void test_Suspension_Auxillary_Mode_Status() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_27);
        boolean status = featureSetConfigManager.getSuspensionAutoEntryStatusDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SUSPENSION_AUXILLARY_MODES.getFeatureId());
        Assert.assertFalse(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Trailer Brake Type.
     */
    @Test
    public void test_Trailer_Brake_Type() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_95);
        int status = featureSetConfigManager.getTrailerFeaturesDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_TRAILER_BRAKE_TYPE.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Trailer Name.
     */
    @Test
    public void test_Trailer_Name() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_95);
        int status = featureSetConfigManager.getTrailerFeaturesDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_TRAILER_NAME.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Trailer Name.
     */
    @Test
    public void test_Trailer_selected() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_95);
        int status = featureSetConfigManager.getTrailerFeaturesDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_TRAILER_SELECTED.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Power Side Step.
     */
    @Test
    public void test_Power_Side_Step() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_97);
        int status = featureSetConfigManager.getPowerSideStepDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_POWER_SIDE_STEP.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -EC MIRROR AUTO DIM.
     */
    @Test
    public void test_Ec_Mirror_Auto_Dim() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.EC_MIRROR_HARD_BUTTON_PRESENT)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.EC_MIRROR);
        int status = featureSetConfigManager.getEcMirrorAutoDimDt25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_EC_MIRROR_AUTO_DIM.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Power Tailgate
     */
    @Test
    public void test_Power_Tailgate() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_82);
        int status = featureSetConfigManager.getPowerTailgate(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_POWER_TAILGATE.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Aux switch type
     */
    @Test
    public void test_Aux_Switch_Type() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUX_SWITCH_TYPE);
        int status = featureSetConfigManager.getAuxSwitchType(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_AUX_SWITCH_TYPE.getFeatureId());
        Assert.assertEquals(4, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Trailer Light check
     */
    @Test
    public void test_getTrailerLightCheck() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.TRAILER_LIGHT_CHECK);
        int status = featureSetConfigManager.getTrailerLightCheck(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_TRAILER_LIGHT_CHECK.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Suspension with lower
     */
    @Test
    public void test_getSuspensionWithLower() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_27);
        int status = featureSetConfigManager.getSuspensionFeatureDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_SUSPENSION_FLASHLIGHT_WITH_LOWER.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Rear Guidance With Cargo Lights
     */
    @Test
    public void test_getRearGuidanceLightsWithCargoLights() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_27);
        int status = featureSetConfigManager.getRearGuidanceLightsWithCargoLights(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_REAR_GUIDANCE_LIGHTS_WITH_CARGO_LIGHTS.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Cornering Lights
     */
    @Test
    public void test_getCorneringLIghtsDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CORNERING_LIGHT);
        boolean status = featureSetConfigManager.getCorneringLIghtsDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_CORNERING_LIGHTS.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Passive Entry Menu Status
     */
    @Test
    public void test_getPassiveEntryMenuStatusDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.PASSIVE_ENTRY_MENU);
        boolean status = featureSetConfigManager.getPassiveEntryMenuStatusDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_PASSIVE_ENTRY_MENU.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Auto Door Unlock Menu
     */
    @Test
    public void test_getAutoDoorUnlockMenuDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AUTO_DOOR_UNLOCK_MENU);
        boolean status = featureSetConfigManager.getAutoDoorUnlockMenuDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_REMOTE_DOOR_UNLOCK_MENU.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Flash Light with  Lock Menu
     */
    @Test
    public void test_getFlashLightWitchLockMenuDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FLASH_LIGHT_WITH_LOCK_MENU);
        boolean status = featureSetConfigManager.getFlashLightWitchLockMenuDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_FLASH_LIGHT_WITH_LOCK_MENU.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Flash Light with  Lock Menu
     */
    @Test
    public void test_getAHBMFeatureMenuDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.AHBM_FEATURE_MENU);
        boolean status = featureSetConfigManager.getAhbmFeatureMenuDt25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_AUTO_HIGH_BEAM.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Selectable tyre fill alert
     */
    @Test
    public void test_getSelectableTyreFillAlertDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SELECTABLE_TIRE_FILL_ALERT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.TIRE_FILL_ALERT)).thenReturn(Constants.FeatureEnableState.ENABLED);
        boolean status = featureSetConfigManager.getSelectableTireFillAlertDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SELECTABLE_TIRE_FILL_ALERT.getFeatureId());
        Assert.assertTrue(status);
    }

    @Test
    public void test_SelectableTyreFillAlertDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SELECTABLE_TIRE_FILL_ALERT);
        boolean status = featureSetConfigManager.getSelectableTireFillAlertDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SELECTABLE_TIRE_FILL_ALERT.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Selectable tyre fill alert
     */
    @Test
    public void test_getComfortStatusDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CAN_NODE_50);
        boolean status = featureSetConfigManager.getAhbmFeatureMenuDt25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Cornering Lights
     */
    @Test
    public void test_getCorneringLightsDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CORNERING_LIGHT);
        boolean status = featureSetConfigManager.getCorneringLIghtsDT25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_CORNERING_LIGHTS.getFeatureId());
        Assert.assertTrue(status);
    }


    /**
     * Method to test the getDefaultValue functionality for DT25 - Greeting Lights
     */
    @Test
    public void test_getGreetingLightsMenuDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.GREETING_LIGHTS_MENU);
        boolean status = featureSetConfigManager.getGreetingLightsMenu(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Lane Assist
     */
    @Test
    public void test_getLaneAssistDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.LANE_ASSIST);
        boolean status = featureSetConfigManager.getLaneAssist(Constants.VehicleModel.DT,
                Constants.LaneAssistLevel.ACTIVE_LANE_MANAGEMENT,
                FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT.getFeatureId());
        Assert.assertTrue(status);
    }


    /**
     * Method to test the getDefaultValue functionality for DT25 - HeadLamp Delay
     */
    @Test
    public void test_getHeadLampDelayFeatureDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEADLAMP_DELAY_FEATURE);
        boolean status = featureSetConfigManager.getHeadLampDelayFeature(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_OFF_DELAY.getFeatureId());
        Assert.assertTrue(status);
    }


    /**
     * Method to test the getDefaultValue functionality for DT25 - BlindSpot Alert
     */
    @Test
    public void test_getBlindSpotAlertDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.BLIND_SPOT_MONITORING);
        boolean status = featureSetConfigManager.getHeadLampDelayFeature(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_BLIND_SPOT_ALERT.getFeatureId());
        Assert.assertTrue(status);
    }


    /**
     * Method to test the getDefaultValue functionality for DT25 - BlindSpot Alert
     */
    @Test
    public void test_getRemoteDoorUnlockMenuDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.REMOTE_DOOR_UNLOCK_MENU);
        boolean status = featureSetConfigManager.getRemoteDoorUnlockMenu(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_REMOTE_DOOR_UNLOCK_MENU.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Soundhorn Remote Start Menu
     */
    @Test
    public void test_getSoundhornRemoteStartMenuDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SOUND_HORN_REMOTE_START_MENU);
        boolean status = featureSetConfigManager.getSoundhornRemoteStartMenu(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 - Soundhorn Remote Start Menu
     */
    @Test
    public void test_getgetHornChirpMenuDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HORN_CHIRP_MENU);
        boolean status = featureSetConfigManager.getHornChirpMenu(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId());
        Assert.assertTrue(status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -TRAILER TIRE PRESSURE MONITORING SYSTEM.
     */
    @Test
    public void test_Trailer_Tpms_Status() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.TRAILER_TPMS);
        int status = featureSetConfigManager.getTrailerTpmsStatusDt25(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the getDefaultValue functionality for DT25 -Fuel Saver Display.
     */
    @Test
    public void test_Fuel_Saver_Display() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.ENGINE_TYPE);
        int status = featureSetConfigManager.getFuelSaverDisplayDT25(Constants.VehicleModel.DT,
                Constants.EngineType.TYPE_6,
                FeatureSet.FEATURE_FUEL_SAVER_DISPLAY.getFeatureId());
        Assert.assertEquals(1, status);
    }

    /**
     * Method to test the FEATURE_SYSTEM_SCREEN_OFF functionality for DT25
     */
    @Test
    public void getScreenOffStatus_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean status = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.DT,
                FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId());
        Assert.assertEquals(true, status);
    }

    /**
     * Method to test the FEATURE_SYSTEM_SCREEN_OFF functionality for DT25
     */
    @Test
    public void getSystemFota_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean status = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.DT,
                FeatureSet.FEATURE_SYSTEM_FOTA.getFeatureId());
        Assert.assertEquals(true, status);
    }

    /**
     * Method to test the FEATURE_VEHICLE_CONTROLS functionality for DT25
     */
    @Test
    public void getVehicelControls_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean status = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.DT,
                FeatureSet.FEATURE_VEHICLE_CONTROLS.getFeatureId());
        Assert.assertEquals(true, status);
    }

    /**
     * Method to test the FEATURE_CURRENT_GEAR functionality for DT25
     */
    @Test
    public void getVehicle_Current_Gear_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean status = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.DT,
                FeatureSet.FEATURE_CURRENT_GEAR.getFeatureId());
        Assert.assertEquals(false, status);
    }

    /**
     * Method to test the FEATURE_PARKING_BRAKE functionality for DT25
     */
    @Test
    public void getVehicle_Parking_Break_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean status = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.DT,
                FeatureSet.FEATURE_PARKING_BRAKE.getFeatureId());
        Assert.assertEquals(false, status);
    }

    /**
     * Method to test the getStatus functionality for DT25 - TRAFFIC_SIGN_RECOGNITION_MENU  Vehicle Feature
     */
    @Test
    public void test_getTrafficSignAssist_Warning_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU);
        boolean getStatus = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId());
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test the getStatus functionality for DT25 - TRAFFIC_SIGN_RECOGNITION_MENU  Vehicle Feature
     */
    @Test
    public void test_getTrafficSign_Information_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU);
        boolean getStatus = featureSetConfigManager.getTrafficSignRecognitionMenu(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_INFORMATION.getFeatureId());
        Assert.assertEquals(true, getStatus);
    }

    /**
     * Method to test the getStatus functionality for Default
     */
    @Test
    public void test_GetHeatedSeats_Default_Dt_25() throws Exception{
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        boolean getDefaultValue = featureSetConfigManager.getHeatedSeats(Constants.VehicleModel.DT,
                Constants.HeatedSeats.NOT_USED, FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());
        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getStatus functionality for Default
     */
    @Test
    public void test_GetCooledSeats_Default_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.COOLED_SEATS);
        boolean getDefaultValue = featureSetConfigManager.getCooledSeats(Constants.VehicleModel.DT,
                Constants.CooledSeats.NOT_USED, FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEATS.getFeatureId());
        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getHeatedSteeringWheel functionality for DT25 or Heated Steering Wheel
     */
    @Test
    public void test_GetHeatedSteeringWheel_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_STEERING_WHEEL);
        boolean getHeatedSteeringWheel = featureSetConfigManager.getHeatedSteeringWheel(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId());
        Assert.assertEquals(false, getHeatedSteeringWheel);
    }

    /**
     * Method to test the getHeatedSteeringWheel functionality for DT25 or Heated Steering Wheel
     */
    @Test
    public void test_PassHeatedSeats_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.HEATED_SEATS);
        boolean getHeatedSteeringWheel = featureSetConfigManager.getHeatedSteeringWheel(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());
        Assert.assertEquals(false, getHeatedSteeringWheel);
    }

    /**
     * Method to test the getCanNode50AndSdw for RENEGADE absent value
     * CACAQ-10692
     */
    @Test
    public void test_getSideDistanceWarningStatus_DT_25_Absent() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.SIDE_DISTANCE_WARNING);
        boolean status = featureSetConfigManager.getSideDistanceWarningStatus(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_SIDE_DISTANCE_WARNING.getFeatureId());
        Assert.assertEquals(false, status);
    }

    /**
     * Method to test the getTwilightSensor functionality for DT25
     */
    @Test
    public void test_GetTwilightSensor_Dt_25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.TWILIGHT_SENSOR);
        boolean getTwilightSensor = featureSetConfigManager.getTwilightSensor(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_HEADLIGHT_SENSITIVITY.getFeatureId());
        Assert.assertEquals(false, getTwilightSensor);
    }


    /**
     * Method to test the getAutoMenu functionality for DT25 with Feature availability Absent
     **/
    @Test
    public void test_GetAutoOnComfortMenu_Dt25_Absent() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getAutoOnComfortMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_AUTO_ON_COMFORT_MENU.getFeatureId());
        Assert.assertEquals(false, getAutoOnComfortMenu);
    }

    /**
     * Method to test the getAutoVehHoldMenu functionality for 500BEV without Feature Availability
     */
    @Test
    public void test_GetAutoVehHoldMenu_Dt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getAutoVehHoldMenu = featureSetConfigManager.getAutoMenu(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.ABSENT,
                FeatureSet.FEATURE_VEHICLE_AUTO_VEH_HOLD_MENU.getFeatureId());

        Assert.assertEquals(false, getAutoVehHoldMenu);
    }

    /**
     * Method to test the getDefaultValue functionality for TORO - RPM FEATURE
     */
    @Test
    public void test_GetDefaultValue_Dt25_Rpm() throws Exception{
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.DT,
                FeatureSet.FEATURE_RPM.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getTwilightSensor functionality for DT25
     */
    @Test
    public void test_GetFotaFunction() throws Exception {
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.CONNECTED_SERVICES_PRESENCE);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }
    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetPnet_getDefaultBooleanValue() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.DEFAULT_VALUE);
        boolean getStatus = featureSetConfigManager
                .getPNetVehicleModelStatus(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.D2_DJ);
        Assert.assertEquals(false, getStatus);
    }


    /**
     * Method to test getStatus Functionality for LOFC status
     *
     * @throws Exception
     */
    @Test
    public void test_getLofcStatus_Dt() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        setPrivateField("mLofcMap", mLofcMap);
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mLofcMap.containsKey(Constants.REGION_CHINA)).thenReturn(true);
        when(mLofcMap.get(Constants.REGION_CHINA)).thenReturn(1);
        when(mLofcMap.containsKey(Constants.EOL_RESET)).thenReturn(true);
        when(mLofcMap.get(Constants.EOL_RESET)).thenReturn(1);
        when(mFeatureSetUtils.getVehicleModel()).thenReturn(Constants.VehicleModel.DT);
        boolean getStatus = featureSetConfigManager.getLofcStatus();
        Assert.assertEquals(false, getStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_GetTbmStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.CAN_NODE_35);
        boolean TBMStatus = featureSetConfigManager
                .getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.PROMASTER);
        Assert.assertEquals(true, TBMStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getTiltReverseMirrorStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.TILT_IN_REVERSE_MIRROR);
        boolean TBMStatus = featureSetConfigManager
                .getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, TBMStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getHeadlightWithWipresStatus() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.HEADLAMP_ON_WITH_WIPER);
        boolean TBMStatus = featureSetConfigManager
                .getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(false, TBMStatus);
    }



    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getParkSenseEventBasedCameraViewSetting() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.PARKSENSE_CAMERA_VIEW);
        boolean TBMStatus = featureSetConfigManager
                .getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(false, TBMStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getCompassIconStatusDt25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.COMPASS_DISPLAY);
        boolean TBMStatus = featureSetConfigManager
                .getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, TBMStatus);
    }



    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getMirrorAutoDimDt25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.EC_MIRROR);
        boolean TBMStatus = featureSetConfigManager
                .getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(false, TBMStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getFotaFunction() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.CONNECTED_SERVICES_PRESENCE);
        boolean TBMStatus = featureSetConfigManager
                .getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(false, TBMStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getHandsFreeLiftGate() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.HANDS_FREE_LIFTGATE_CUSTOMER_SETTINGS_MENU);
        boolean TBMStatus = featureSetConfigManager
                .getHandsFreeLiftGate(Constants.VehicleModel.RU,Constants
                        .FeatureAvailability.PRESENT,FeatureSet.FEATURE_VEHICLE_HANDSFREE_LIFTGATE.getFeatureId());
        Assert.assertEquals(true, TBMStatus);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getPowerLiftGateChime() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.POWER_LIFTGATE_CHIME_CUSTOMER_SETTINGS_MENU);
        boolean status = featureSetConfigManager
                .getHandsFreeLiftGate(Constants.VehicleModel.RU,Constants
                        .FeatureAvailability.PRESENT,FeatureSet.FEATURE_VEHICLE_POWER_LIFTGATE_ALERT.getFeatureId());
        Assert.assertEquals(true, status);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerIntialYear() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.MODEL_YEAR);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.PROMASTER);
        Assert.assertEquals(2010, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getCanNode35() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.CAN_NODE_35);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.F500BEV);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getIntegerHeadRestDump() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.HEADREST_DUMP_PRESENT);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(1, value);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getAlternateRear_Blower() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.INDEPENDENT_REAR_FAN);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DUV);
        Assert.assertEquals(1, value);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getRearSeat_ReminderAlert_wl() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.FOA_PRESENCE);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(1, value);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getTrafficSignAssistOffset() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(1, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getPamConfiguration() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.CAN_NODE_24);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

   /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getPowerTailgate() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.CAN_NODE_82);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getAuxSwitchType() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.AUX_SWITCH_TYPE);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getTrailer_LightCheck() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.TRAILER_LIGHT_CHECK);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getSuspensionFeatureDT25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.CAN_NODE_27);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getRearGuidance_LightsWithCargoLights() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.UTILITY_LIGHTING);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }


 /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getBlindspotTrailerDetectionDt25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.BLINDSPOT_TRAILER_DETECTION);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

 /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getEpbServiceModeDt25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.AUTO_PARK_BRAKE_MENU);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getTrailerFeaturesDt25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.CAN_NODE_95);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getTrailerTpmsStatusDt25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.TRAILER_TPMS);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getPowerSideStepDt25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.CAN_NODE_97);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getEcMirrorAutoDimDt25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.EC_MIRROR);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.ABSENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getFuelSaverDisplayDt25() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.ENGINE_TYPE);
        int value = featureSetConfigManager
                .getIntegerValue(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.WL);
        Assert.assertEquals(0, value);
    }

    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getRainSensorStatusValueDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.RAIN_SENSOR);
        boolean TBMStatus = featureSetConfigManager
                .getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, TBMStatus);
    }


    /**
     * Method to test getStatus Functionality for EASY_ENTRY_MENU Vehicle Proxy
     *
     * @throws Exception
     */
    @Test
    public void test_getAutoDoorLocksValueDt25() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.AUTO_CLOSE_MENU);
        boolean TBMStatus = featureSetConfigManager
                .getStatus(mFeatureData, Constants.FeatureAvailability.PRESENT,
                        Constants.VehicleModel.DT);
        Assert.assertEquals(true, TBMStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getTireFillAlertStatus_DS_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TIRE_FILL_ALERT_CUSTOMER_SETTINGS_MENU);
        boolean getTireFillAlertStatus = featureSetConfigManager.getTireFillAlertStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_TIRE_FILL_ALERT.getFeatureId());

        Assert.assertEquals(true, getTireFillAlertStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getWheelAlignmentModeIntegerStatus_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.WHEEL_ALIGNMENT_CUSTOMER_SETTINGS_MENU);
        int getWheelAlignmentModeIntegerStatus = featureSetConfigManager.getWheelAlignmentModeIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_WHEEL_ALIGNMENT_MODE.getFeatureId());
        Assert.assertEquals(1, getWheelAlignmentModeIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getTransportModeIntegerStatus_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.WHEEL_ALIGNMENT_CUSTOMER_SETTINGS_MENU);
        int getTransportModeIntegerStatus = featureSetConfigManager.getTransportModeIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRANSPORT_MODE.getFeatureId());
        Assert.assertEquals(1, getTransportModeIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getFrontLightingIntegerStatus_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.ADAPTIVE_FRONT_LIGHTING_SYSTEM_CUSTOMER_SETTINGS_PRESENT);
        int getFrontLightingIntegerStatus = featureSetConfigManager.getFrontLightingIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_ADAPTIVE_FRONT_LIGHTING_SYSTEM.getFeatureId());
        Assert.assertEquals(1, getFrontLightingIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getPowerSideStepIntegerStatus_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.POWER_SIDE_STEP_CUSTOMER_SETTINGS_MENU);
        int getPowerSideStepIntegerStatus = featureSetConfigManager.getPowerSideStepIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_POWER_SIDE_STEP.getFeatureId());
        Assert.assertEquals(1, getPowerSideStepIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getFuelSaverDisplayIntegerStatus_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.FUEL_SAVER_CUSTOMER_SETTINGS_MENU);
        int getFuelSaverDisplayIntegerStatus = featureSetConfigManager.getFuelSaverDisplayIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_FUEL_SAVER_DISPLAY.getFeatureId());
        Assert.assertEquals(1, getFuelSaverDisplayIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getTrailerSelectedIntegerStatus_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TRAILER_SELECTED_CUSTOMER_SETTINGS_MENU);
        int getTrailerSelectedIntegerStatus = featureSetConfigManager.getTrailerSelectedIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRAILER_SELECTED.getFeatureId());
        Assert.assertEquals(1, getTrailerSelectedIntegerStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getTrailerNameIntegerStatus_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TRAILER_NAME_CUSTOMER_SETTINGS_PRESENT);
        int getTrailerNameIntegerStatus = featureSetConfigManager.getTrailerNameIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRAILER_NAME.getFeatureId());
        Assert.assertEquals(1, getTrailerNameIntegerStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getTrailerTypeIntegerStatus_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TRAILER_TYPE_CUSTOMER_SETTINGS_MENU);
        int getTrailerTypeIntegerStatus = featureSetConfigManager.getTrailerTypeIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_TRAILER_BRAKE_TYPE.getFeatureId());
        Assert.assertEquals(1, getTrailerTypeIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_TIRE_FILL_ALERT functionality for DT present
     */
    @Test
    public void getTrailerLengthIntegerStatus_Present() throws Exception {
        when(mFeatureData.getProxi())
                .thenReturn(Constants.PNetVehicleProxy.TRAILER_LENGTH_BLIND_SPOT_CUSTOMER_SETTINGS_MENU);
        int getTrailerLengthIntegerStatus = featureSetConfigManager.getTrailerLengthIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_TRAILER_LENGTH_BLIND_SPOT_ALERT.getFeatureId());
        Assert.assertEquals(1, getTrailerLengthIntegerStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_HEATED_SEATS functionality for D2_DJ
     */
    @Test
    public void test_getDriverVentedSeatLevelStatus_DS_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        int getDriverVentedSeatStatus = featureSetConfigManager.getVentedSeatIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        Assert.assertEquals(2, getDriverVentedSeatStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_HEATED_SEATS functionality for D2_DJ
     */
    @Test
    public void test_getDriverVentedSeatLevelStatus_RU_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        int getDriverVentedSeatStatus = featureSetConfigManager.getVentedSeatIntegerStatus(
                Constants.VehicleModel.RU,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());

        Assert.assertEquals(2, getDriverVentedSeatStatus);
    }


    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_HEATED_SEATS functionality for D2_DJ
     */
    @Test
    public void test_getDriverHeatedSeatLevelStatus_DS_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TRI_STATE_COMFORT_CLIMATE_SOFTKEY_FUNCTION_PRESEN)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);
        int getDriverPassSeatLevelStatus = featureSetConfigManager.getHeatedSeatIntegerStatus(
                Constants.VehicleModel.DS,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        Assert.assertEquals(2, getDriverPassSeatLevelStatus);
    }

    /**
     * Method to test the FEATURE_VEHICLE_DRIVER_HEATED_SEATS functionality for D2_DJ
     */
    @Test
    public void test_getDriverHeatedSeatLevelStatus_RU_Present() throws Exception {
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TRI_STATE_COMFORT_CLIMATE_SOFTKEY_FUNCTION_PRESEN)).thenReturn(Constants.CameraConstants.NOT_SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM)).thenReturn(Constants.CameraConstants.SET);
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION)).thenReturn(Constants.CameraConstants.SET);
        int getDriverPassSeatLevelStatus = featureSetConfigManager.getHeatedSeatIntegerStatus(
                Constants.VehicleModel.RU,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());

        Assert.assertEquals(2, getDriverPassSeatLevelStatus);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_ARGOX_MaxDefrost() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.ARGOX,
                FeatureSet.FEATURE_VEHICLE_MAX_DEFROST.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUV_MaxDefrost() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUV,
                FeatureSet.FEATURE_VEHICLE_MAX_DEFROST.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_FASTBACK_MaxDefrost() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.FASTBACK,
                FeatureSet.FEATURE_VEHICLE_MAX_DEFROST.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_ARGOX_AirFlow_Mode() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.ARGOX,
                FeatureSet.FEATURE_VEHICLE_AIRFLOW_MODE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUV_AirFlow_Mode() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUV,
                FeatureSet.FEATURE_VEHICLE_AIRFLOW_MODE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_FASTBACK_AirFlow_Mode() {
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.FASTBACK,
                FeatureSet.FEATURE_VEHICLE_AIRFLOW_MODE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_Dt25_Mirror_Dimmer() throws Exception{
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureData.getProxi())
                .thenReturn(Constants.VehicleProxy.EC_MIRROR);
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DT,
                FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }


    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_ToroMca_odo_Meter() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TOROMCA,
                FeatureSet.FEATURE_ODO_METER.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUCATO_odo_Meter() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUCATO,
                FeatureSet.FEATURE_ODO_METER.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }


    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_TIPO_odo_Meter() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TIPO,
                FeatureSet.FEATURE_ODO_METER.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_ARGOX_odo_Meter() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.ARGOX,
                FeatureSet.FEATURE_ODO_METER.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_FASTBACK_odo_Meter() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.FASTBACK,
                FeatureSet.FEATURE_ODO_METER.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUV_odo_Meter() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUV,
                FeatureSet.FEATURE_ODO_METER.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_PROMASTER_odo_Meter() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.PROMASTER,
                FeatureSet.FEATURE_ODO_METER.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_TOROMCA_Fuel_level_low() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.PROMASTER,
                FeatureSet.FEATURE_FUEL_LEVEL_LOW.getFeatureId());

        Assert.assertEquals(false, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_RENEGADE_Door_Status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.RENEGADE,
                FeatureSet.FEATURE_DOOR_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_TOROMCA_Door_Status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TOROMCA,
                FeatureSet.FEATURE_DOOR_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUCATO_Door_Status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUCATO,
                FeatureSet.FEATURE_DOOR_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_TIPO_Door_Status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TIPO,
                FeatureSet.FEATURE_DOOR_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_ARGOX_Door_Status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.ARGOX,
                FeatureSet.FEATURE_DOOR_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_FASTBACK_Door_Status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.FASTBACK,
                FeatureSet.FEATURE_DOOR_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUV_Door_Status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUV,
                FeatureSet.FEATURE_DOOR_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_PROMASTER_Door_Status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.PROMASTER,
                FeatureSet.FEATURE_DOOR_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_TOROMCA_Feature_Trunk_status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TOROMCA,
                FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUCATO_Feature_Trunk_status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUCATO,
                FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_TIPO_Feature_Trunk_status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TIPO,
                FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_ARGOX_Feature_Trunk_status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.ARGOX,
                FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_FASTBACK_Feature_Trunk_status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.FASTBACK,
                FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUV_Feature_Trunk_status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUV,
                FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_PROMASTER_Feature_Trunk_status() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.PROMASTER,
                FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_TOROMCA_Feature_Tire_Pressure() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.TOROMCA,
                FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUCATO_Feature_Tire_Pressure() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUCATO,
                FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }
/**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_ARGOX_Feature_Tire_Pressure() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.ARGOX,
                FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_FASTBACK_Feature_Tire_Pressure() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.FASTBACK,
                FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

 /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUV_Feature_Tire_Pressure() throws Exception{
        boolean getDefaultValue = featureSetConfigManager.getDefaultValue(Constants.VehicleModel.DUV,
                FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId());

        Assert.assertEquals(true, getDefaultValue);
    }

 /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUV_Feature_Alternate_Tri_Mode() throws Exception{
        int getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.F500BEV,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_ALTERNATE_TRI_MODE.getFeatureId());
        Assert.assertEquals(1, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_Renegade_Ipc_type() throws Exception{
        int getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.RENEGADE,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(4, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_ToroMca_Ipc_Type() throws Exception{
        int getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.TOROMCA,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(4, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_Tipo_Ipc_Type() throws Exception{
        int getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.TIPO,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(5, getDefaultValue);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_WL_Ipc_Type() throws Exception{
        int getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.WL,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(2, getDefaultValue);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_ARGOX_Ipc_Type() throws Exception{
        int getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.ARGOX,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(6, getDefaultValue);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_FASTBACK_Ipc_Type() throws Exception{
        int getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.FASTBACK,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(6, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DUV_Ipc_Type() throws Exception{
        int getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.DUV,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(7, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_GetDefaultValue_DT_Ipc_Type() throws Exception{
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        int getDefaultValue = featureSetConfigManager.getDefaultValue(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(2, getDefaultValue);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_getForwardCollisionMitigation() throws Exception{
        when(mFeatureData.getProxi()).thenReturn(Constants.VehicleProxy.FORWARD_COLLISION_MITIGATION);
        boolean getDefaultValue = featureSetConfigManager.getForwardCollisionMitigation(
                Constants.VehicleModel.DUV,
                Constants.ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING,
                FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId());
        Assert.assertEquals(true, getDefaultValue);
    }


    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_getCanNode35_FASTBACK() throws Exception{
        int getCanNode35 = featureSetConfigManager.getCanNode35(
                Constants.VehicleModel.FASTBACK,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(0, getCanNode35);
    }


    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_getCanNode35_ARGOX() throws Exception{
        int getCanNode35 = featureSetConfigManager.getCanNode35(
                Constants.VehicleModel.ARGOX,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(0, getCanNode35);
    }


    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_getCanNode35_PROMASTER() throws Exception{
        int getCanNode35 = featureSetConfigManager.getCanNode35(
                Constants.VehicleModel.PROMASTER,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(0, getCanNode35);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_getCanNode35_DUV() throws Exception{
        int getCanNode35 = featureSetConfigManager.getCanNode35(
                Constants.VehicleModel.DUV,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(0, getCanNode35);
    }
    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_getCanNode35_Dt25() throws Exception{
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        int getCanNode35 = featureSetConfigManager.getCanNode35(
                Constants.VehicleModel.DT,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(0, getCanNode35);
    }

    /**
     * Method to test the getDefaultValue functionality for RENEGADE for Max Defrost Vehicle Feature
     */
    @Test
    public void test_gettbm() throws Exception{
        when(mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TBM)).thenReturn(Constants.CameraConstants.SET);
        boolean gettbm = featureSetConfigManager.gettbm(
                Constants.VehicleModel.RU,
                Constants.CameraConstants.SET,
                FeatureSet.FEATURE_IPC_TYPE.getFeatureId());
        Assert.assertEquals(false, gettbm);
    }

    @Test
    public void test_gettrailer_hitch_assist() throws Exception{
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.TRAILER_REVERSE_STEERING_PRESENCE)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.ABSENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_24)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean hitchassist = featureSetConfigManager.getTrailerHitchAssist(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_TRAILER_HITCH_ASSIST.getFeatureId());
        Assert.assertEquals(true, hitchassist);
    }

    @Test
    public void test_gettrailer_hitch_assist_() throws Exception{
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.TRAILER_REVERSE_STEERING_PRESENCE)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.SURROUND_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_24)).thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA)).thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean hitchassist = featureSetConfigManager.getTrailerHitchAssist(
                Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_TRAILER_HITCH_ASSIST.getFeatureId());
        Assert.assertEquals(false, hitchassist);
    }

    @Test
    public void test_BedLoweringMode() throws Exception{
        setPrivateField("mFeatureSetUtils", mFeatureSetUtils);
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.CAN_NODE_27)).thenReturn(Constants.FeatureAvailability.PRESENT);
        boolean bedLoweringStatus = featureSetConfigManager.getBedLoweringMode(
                Constants.VehicleModel.DT,
                Constants.BodyTypes.TYPE_4,
                FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE.getFeatureId());
        Assert.assertTrue(bedLoweringStatus);
    }

    @Test
    public void test_BackupCameraGuidLines() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.BODY_TYPES))
                .thenReturn(Constants.BodyTypes.TYPE_1);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_TYPE))
                .thenReturn(Constants.RearViewCameraType.ANALOGIC);
        boolean status = featureSetConfigManager.getCameraStatus(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId());
        Assert.assertFalse(status);
    }

    @Test
    public void test_BackupCameraGuidLines2() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.BODY_TYPES))
                .thenReturn(Constants.BodyTypes.TYPE_7);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_TYPE))
                .thenReturn(Constants.RearViewCameraType.ANALOGIC);
        boolean status = featureSetConfigManager.getCameraStatus(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId());
        Assert.assertTrue(status);
    }

    @Test
    public void test_BackupCameraGuidLines3() throws Exception {
        setPrivateField("mVehicleModelYear", Constants.MODEL_YEAR_VALUE_25);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_CAMERA))
                .thenReturn(Constants.FeatureAvailability.PRESENT);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.BODY_TYPES))
                .thenReturn(Constants.BodyTypes.TYPE_7);
        when(mFeatureSetUtils.readConfig(Constants.VehicleProxy.REAR_VIEW_CAMERA_TYPE))
                .thenReturn(Constants.RearViewCameraType.DIGITAL);
        boolean status = featureSetConfigManager.getCameraStatus(Constants.VehicleModel.DT,
                Constants.FeatureAvailability.PRESENT,
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId());
        Assert.assertTrue(status);
    }

}

