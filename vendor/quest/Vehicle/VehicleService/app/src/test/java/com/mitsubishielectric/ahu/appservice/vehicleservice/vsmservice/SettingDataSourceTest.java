/**
 * @file       SettingDataSourceTest.java
 * @brief      This file contains the Junit test cases for SettingDataSource class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */
package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

/**
 * Test for SettingDataSource class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({Context.class,PopupControlManager.class,VehicleCpuComManager.class,
        VehiclePwrManager.class,AbstractCommand.class,
        SettingDataSource.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class SettingDataSourceTest {

    /**
     * Variable to store object of SettingDataSource
     */
    SettingDataSource settingDataSource;

    /**
     * Variable to store object of Util
     */
    @Mock
    Util mUtil;

    /**
     * @brief Method to be called before a test case
     * @throws Exception : Exception
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        settingDataSource = SettingDataSource.getInstance();
    }

    /**
     * Method to test updateWorkingCondition
     */
    @Test
    public void testUpdateWorkingCondition() throws Exception {
        settingDataSource.updateWorkingCondition(0);
    }

    /**
     * Method to test contains
     */
    @Test
    public void testContains() throws Exception {
        int result = settingDataSource.contains(new int[]{0}, 0);
        Assert.assertEquals(0, result);
    }

//    /**
//     * Method to test getLightSettings
//     */
//    @Test
//    public void testGetLightSettings() throws Exception {
//
//
//        List<SettingsListItem> settingsListItems = Arrays.asList(
//                new SettingsListItem(12, VsmServiceInterfaceConstants.Kind.LIGHTS, 0,
//                        null, false),
//                new SettingsListItem(17, VsmServiceInterfaceConstants.Kind.LIGHTS, 0,
//                        null, false),
//                new SettingsListItem(18, VsmServiceInterfaceConstants.Kind.LIGHTS, 0,
//                        null, false),
//                new SettingsListItem(19, VsmServiceInterfaceConstants.Kind.LIGHTS, 0,
//                        null, false),
//                new SettingsListItem(20, VsmServiceInterfaceConstants.Kind.LIGHTS, 0,
//                        null, false),
//                new SettingsListItem(21, VsmServiceInterfaceConstants.Kind.LIGHTS, 0,
//                        null, false),
//                new SettingsListItem(22, VsmServiceInterfaceConstants.Kind.LIGHTS, 0,
//                        null, false),
//                new SettingsListItem(23, VsmServiceInterfaceConstants.Kind.LIGHTS, 0,
//                        null, false)
//        );
//
//        ArrayList<SettingsListItem> result = settingDataSource.getLightSettings();
//
//    }

    /**
     * Method to test GetAvailableSettingsMain
     */
    @Test
    public void testGetAvailableSettingsMain() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getAvailableSettings(VsmServiceInterfaceConstants.Kind.MAIN_SETTINGS);
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetAvailableSettingsKeySense
     */
    @Test
    public void testGetAvailableSettingsKeySense() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getAvailableSettings(VsmServiceInterfaceConstants.Kind.KEY_SENSE);
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetAvailableSettingsUnits
     */
    @Test
    public void testGetAvailableSettingsUnits() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getAvailableSettings(VsmServiceInterfaceConstants.Kind.UNITS);
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetAvailableSettingsSafety
     */
    @Test
    public void testGetAvailableSettingsSafety() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getAvailableSettings(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE);
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetAvailableSettingsAccessibilitySettings
     */
    @Test
    public void testGetAvailableSettingsAccessibilitySettings() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getAvailableSettings(VsmServiceInterfaceConstants.Kind.ACCESSIBILITY_SETTINGS);
        Assert.assertNotNull( result);
    }

//    /**
//     * Method to test GetAvailableSettingsAccessibilityMirrors
//     */
//    @Test
//    public void testGetAvailableSettingsAccessibilityMirrors() throws Exception {
//        ArrayList<SettingsListItem> result =
//                settingDataSource.getAvailableSettings(VsmServiceInterfaceConstants.Kind.MIRRORS);
//        Assert.assertNotNull( result);
//    }

    /**
     * Method to test GetAvailableSettingsAccessibilityLights
     */
    @Test
    public void testGetAvailableSettingsAccessibilityLights() throws Exception {
        ArrayList<SettingsListItem> result =
                settingDataSource.getAvailableSettings(VsmServiceInterfaceConstants.Kind.LIGHTS);
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetAvailableSettingsAccessibilityDoors
     */
    @Test
    public void testGetAvailableSettingsAccessibilityDoors() throws Exception {
        ArrayList<SettingsListItem> result =
                settingDataSource.getAvailableSettings(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK);
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetKeyOffOptionsSettings
     */
    @Test
    public void testGetKeyOffOptionsSettings() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getKeyOffOptionsSettings();
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetSuspensionSettings
     */

    public void testGetSuspensionSettings() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getSuspensionSettings();
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetDnaMessageSettings
     */
    @Test
    public void testGetDnaMessageSettings() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getDnaMessageSettings();
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetAccessibilitySettings
     */
    @Test
    public void testGetAccessibilitySettings() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getAccessibilitySettings();
        Assert.assertNotNull( result);
    }

    /**
     * Method to test GetLanguageId
     */
    @Test
    public void testGetLanguageId() throws Exception {
        HashMap<String, Integer> list = new HashMap<>();
        list.put(VsmServiceInterfaceConstants.LocaleId.ITALIAN, VsmServiceInterfaceConstants.LanguageId.ITALIAN);
        list.put(VsmServiceInterfaceConstants.LocaleId.DEUTSCH, VsmServiceInterfaceConstants.LanguageId.DEUTSCH);
        list.put(VsmServiceInterfaceConstants.LocaleId.ENGLISH, VsmServiceInterfaceConstants.LanguageId.ENGLISH);
        list.put(VsmServiceInterfaceConstants.LocaleId.ESPANOL, VsmServiceInterfaceConstants.LanguageId.ESPANOL);
        list.put(VsmServiceInterfaceConstants.LocaleId.FRANCAIS, VsmServiceInterfaceConstants.LanguageId.FRANCAIS);
        list.put(VsmServiceInterfaceConstants.LocaleId.PORTUGUES, VsmServiceInterfaceConstants.LanguageId.PORTUGUES);
        list.put(VsmServiceInterfaceConstants.LocaleId.POLISH, VsmServiceInterfaceConstants.LanguageId.POLISH);
        list.put(VsmServiceInterfaceConstants.LocaleId.DUTCH, VsmServiceInterfaceConstants.LanguageId.DUTCH);
        list.put(VsmServiceInterfaceConstants.LocaleId.BRAZILIAN, VsmServiceInterfaceConstants.LanguageId.BRAZILIAN);
        list.put(VsmServiceInterfaceConstants.LocaleId.TURKISH, VsmServiceInterfaceConstants.LanguageId.TURKISH);
        list.put(VsmServiceInterfaceConstants.LocaleId.MEXICAN, VsmServiceInterfaceConstants.LanguageId.MEXICAN);
        list.put(VsmServiceInterfaceConstants.LocaleId.ENGLISH_US, VsmServiceInterfaceConstants.LanguageId.ENGLISH_US);
        list.put(VsmServiceInterfaceConstants.LocaleId.CANADIAN, VsmServiceInterfaceConstants.LanguageId.CANADIAN);
        list.put(VsmServiceInterfaceConstants.LocaleId.RUSSIAN, VsmServiceInterfaceConstants.LanguageId.RUSSIAN);
        list.put(VsmServiceInterfaceConstants.LocaleId.CHINESE, VsmServiceInterfaceConstants.LanguageId.CHINESE);
        list.put(VsmServiceInterfaceConstants.LocaleId.JAPANESE, VsmServiceInterfaceConstants.LanguageId.JAPANESE);
        list.put(VsmServiceInterfaceConstants.LocaleId.KOREAN, VsmServiceInterfaceConstants.LanguageId.KOREAN);
        list.put(VsmServiceInterfaceConstants.LocaleId.ARABIC, VsmServiceInterfaceConstants.LanguageId.ARABIC);
        for (Map.Entry<String, Integer> entrySet : list.entrySet()) {
            int result = settingDataSource.getLanguageId(entrySet.getKey());

        }
    }



//    /**
//     * Method to test GetSettingListItemWithUnit
//     */
//    @Test
//    public void testGetSettingListItemWithUnit() throws Exception {
//        SettingsListItem result = settingDataSource.getSettingListItemWithUnit(0, 0);
//        Assert.assertEquals(new SettingsListItem(0, 0, 0, new int[]{0}, true, 0), result);
//    }

    /**
     * Method to test GetUnit
     */
    @Test
    public void testGetUnit() throws Exception {
        int[] result = settingDataSource.getUnit(new int[]{0});
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * Method to test GetMyProfileItems
     */
    @Test
    public void testGetMyProfileItems() throws Exception {
        ArrayList<SettingsListItem> result = settingDataSource.getMyProfileItems();
        Assert.assertNotNull( result);    }
}
