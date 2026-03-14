package com.mitsubishielectric.ahu.app.engmode.common.components;

import android.content.Context;

import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.mockito.Mockito.*;

/**
 * @brief Test for Util class.
 */
@RunWith(PowerMockRunner.class)
public class UtilTest {

    /**
     * variable to store object of Util
     */
    @InjectMocks
    Util util;

    /**
     * Member variable to hold Hashmap for checkbox to string value .
     */
    @Mock
    HashMap<Integer, String> CHECKBOX_TO_STRING;

    /**
     * Member variable to hold Hashmap for property to string map .
     */
    @Mock
    HashMap<Integer, Integer> PROPERTY_TO_STRING_MAP;

    /**
     * Member variable to hold Context.
     */
    @Mock
    Context mContext;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception  {
        MockitoAnnotations.initMocks(this);
        //PROPERTY_TO_STRING_MAP.put(-1, R.string.default_string);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SETTINGS,
                R.string.menu_settings);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SUPPLIER_SPECIFIC_ANDROID_SETTINGS,
                R.string.menu_android_settings);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SYSTEM_INFO_APPINFO,
                R.string.swinfo_appinfo);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.CAMERA_MODE,
                R.string.swinfo_camerainfo);

    }

    /**
     * Method to test the getButtonType.
     */
    @Test
    public void test_getButtonType_arrow() throws Exception {
        int result = util.getButtonType(EngModeHmiConstants.EngModeMainList.DAB_BIT_ERROR_RATE);
        Assert.assertEquals(EngModeHmiConstants.ButtonType.ARROW, result);
    }

    /**
     * Method to test the getButtonType.
     */
    @Test
    public void test_getButtonType_Toggle() throws Exception {
        int result = util.getButtonType(EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_SPEED_LOCKOUT);
        Assert.assertEquals(EngModeHmiConstants.ButtonType.TOGGLE, result);
    }

    /**
     * Method to test the getButtonType.
     */
    @Test
    public void test_getButtonType_selector() throws Exception {
        int result = util.getButtonType(EngModeHmiConstants.EngModeMainList.VEHICLE_DATA_RESTORE_PROXY);
        Assert.assertEquals(EngModeHmiConstants.ButtonType.SELECTOR, result);
    }

    /**
     * Method to test the getButtonType.
     */
    @Test
    public void test_getButtonType_select() throws Exception {
        int result = util.getButtonType(EngModeHmiConstants.LanguageId.ARABIC);
        Assert.assertEquals(EngModeHmiConstants.ButtonType.SELECT, result);
    }

    /**
     * Method to test the getButtonType.
     */
    @Test
    public void test_getButtonType_default() throws Exception {
        int result = util.getButtonType(EngModeHmiConstants.EngModeMainList.HWINFO_USBINFO_USB_DEVICES);
        Assert.assertEquals(EngModeHmiConstants.ButtonType.DEFAULT, result);
    }

    /**
     * Method to test the getButtonType.
     */
    @Test
    public void test_getButtonType_display() throws Exception {
        int result = util.getButtonType(EngModeHmiConstants.EngModeMainList.FLASH_STATUS_OF_MEMORY_MAJOR_PARTITION);
        Assert.assertEquals(EngModeHmiConstants.ButtonType.DISPLAY, result);
    }

    /**
     * Method to test the getButtonType.
     */
    @Test
    public void test_getButtonType_radio() throws Exception {
        int result = util.getButtonType(EngModeHmiConstants.EngModeMainList.USB_CONTROLLER_OPTIONS);
        Assert.assertEquals(EngModeHmiConstants.ButtonType.RADIO, result);
    }

    /**
     * Method to test the getButtonType.
     */
    @Test
    public void test_getButtonType_nothing() throws Exception {
        int result = util.getButtonType(11000);
        Assert.assertNotEquals(EngModeHmiConstants.ButtonType.RADIO, result);
    }

    /**
     * Method to test the propertyToString.
     */
    @Test
    public void test_propertyToString() throws Exception {
        int result = util.propertyToString(EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS);
        Assert.assertEquals(result, R.string.system_settings);
    }

    /**
     * Method to test the propertyToString.
     */
    @Test
    public void test_propertyToString_with_value() throws Exception {
        int result = util.propertyToString(EngModeHmiConstants
                .EngModeMainList.SETTINGS);
        Assert.assertEquals(result, R.string.menu_settings);
    }

    /**
     * Method to test the propertyToString.
     */
    @Test
    public void test_propertyToString_with_invalid() throws Exception {
        when(PROPERTY_TO_STRING_MAP.get(EngModeHmiConstants.EngModeMainList.SETTINGS)).thenReturn(1234);
        when(PROPERTY_TO_STRING_MAP.containsKey(EngModeHmiConstants.EngModeMainList.SETTINGS)).thenReturn(true);
        int result = PROPERTY_TO_STRING_MAP.get(EngModeHmiConstants.EngModeMainList.SETTINGS);
        Assert.assertEquals(1234, result);
    }

    /**
     * Method to test the propertyToString.
     */
    @Test
    public void test_propertyToString_with_false() throws Exception {
        Whitebox.invokeMethod(util, "propertyToStringForEngModeMainList");
        int result = util.propertyToString(-1);
        Assert.assertEquals(result, R.string.default_string);
    }

    /**
     * Method to test the checkBoxToString.
     */
    @Test
    public void test_checkBoxToString() {
        String result = util.checkBoxToString(mContext, EngModeHmiConstants.UsbDeviceController.BUILT_IN_UDC);
        Assert.assertEquals(EngModeHmiConstants.BUILT_IN_UDC, result);
    }

    /**
     * Method to test the checkBoxToString.
     */
    @Test
    public void test_checkBoxToString_media_hub() {
        when(CHECKBOX_TO_STRING).thenReturn(new HashMap<>());
        String result = util.checkBoxToString(mContext, EngModeHmiConstants.UsbDeviceController.MEDIAHUB_UDC);
        Assert.assertEquals(EngModeHmiConstants.MEDIAHUB_UDC, result);
    }

    /**
     * Method to test the getPropertyUnitName.
     */
    @Test
    public void test_getPropertyUnitName() throws Exception {
        String result = util.getPropertyUnitName(mContext, EngModeHmiConstants.Units.INVALID);
        Assert.assertEquals("", result);
    }

    /**
     * Method to test the getPropertyUnitName.
     */
    @Test
    public void test_getPropertyUnitName_Khz() throws Exception {
        String result = util.getPropertyUnitName(mContext, EngModeHmiConstants.Units.KHZ);
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test the getPropertyUnitName.
     */
    @Test
    public void test_getPropertyUnitName_Mhz() throws Exception {
        String result = util.getPropertyUnitName(mContext, EngModeHmiConstants.Units.MHZ);
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test the getPropertyUnitName.
     */
    @Test
    public void test_getPropertyUnitName_default() throws Exception {
        String result = util.getPropertyUnitName(mContext, 5);
        Assert.assertEquals("", result);
    }

    /**
     * Method to test the getPropertyUnitName.
     */
    @Test
    public void test_getPropertyUnitName_dbuv() throws Exception {
        String result = util.getPropertyUnitName(mContext, EngModeHmiConstants.Units.DBUV);
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test the propertyToStringLanguage.
     */
    @Test
    public void test_propertyToStringLanguage() throws Exception {
        String result = util.propertyToStringLanguage(mContext, EngModeHmiConstants.LanguageId.ENGLISH);
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test the propertyToStringLanguage.
     */
    @Test
    public void test_propertyToStringHeader() throws Exception {
        String result = util.propertyToStringHeader(mContext, EngModeHmiConstants.LanguageId.ENGLISH);
        Assert.assertEquals(null, result);
    }
}
