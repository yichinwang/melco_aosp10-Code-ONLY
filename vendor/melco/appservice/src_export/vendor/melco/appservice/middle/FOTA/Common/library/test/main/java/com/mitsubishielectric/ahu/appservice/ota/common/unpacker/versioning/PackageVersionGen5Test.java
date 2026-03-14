/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning;

import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.*;

public class PackageVersionGen5Test {

    @Test
    public void PackageVersionGen5Test_constructor_with_invalid_parameter_null_bytes() {
        try {
            byte[] version = null;
            PackageVersion instance = new PackageVersionGen5(version);
            String strValue = instance.getDisplayableString();
        } catch (Exception e) {
            String actualError = e.toString();
            String expectedError = "java.lang.IllegalArgumentException: Null cant be set as version";
            assertEquals(actualError, expectedError);
        }
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_invalid_parameter_empty_string() {
        try {
            PackageVersion instance = new PackageVersionGen5("");
            String strValue = instance.getDisplayableString();
        } catch (Exception e) {
            String actualError = e.toString();
            String expectedError = "java.lang.NumberFormatException: For input string: \"\"";
            assertEquals(actualError, expectedError);
        }
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_invalid_parameter_a() {
        String strParameter = "a";
        try {
            PackageVersion instance = new PackageVersionGen5(strParameter);
            String strValue = instance.getDisplayableString();
        } catch (Exception e) {
            String actualError = e.toString();
            String expectedError = "java.lang.NumberFormatException: For input string: \"" + strParameter + "\"";
            assertEquals(actualError, expectedError);
        }
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_invalid_parameter_X() {
        String strParameter = "X";
        try {
            PackageVersion instance = new PackageVersionGen5("1.2.3.4.5." + strParameter);
            String strValue = instance.getDisplayableString();
        } catch (Exception e) {
            String actualError = e.toString();
            String expectedError = "java.lang.NumberFormatException: For input string: \"" + strParameter + "\"";
            assertEquals(actualError, expectedError);
        }
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_string_1() {
        PackageVersion instance = new PackageVersionGen5("1");
        assertTrue(instance.verifyVersion());
        assertEquals( "01.00.00.00.00",instance.toString());
        assertEquals("00.00.00.00", instance.getDisplayableString());
        assertEquals("00.00.00", instance.getDisplayableStringForInventory());

    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_string_12() {
        PackageVersion instance = new PackageVersionGen5("1.2");
        assertTrue(instance.verifyVersion());
        assertEquals("01.02.00.00.00", instance.toString());
        assertEquals("02.00.00.00", instance.getDisplayableString());
        assertEquals("02.00.00", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_string_123() {
        PackageVersion instance = new PackageVersionGen5("1.2.3");
        assertTrue(instance.verifyVersion());
        assertEquals("01.02.03.00.00", instance.toString());
        assertEquals("02.03.00.00", instance.getDisplayableString());
        assertEquals("02.03.00", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_string_1234() {
        PackageVersion instance = new PackageVersionGen5("1.2.3.4");
        assertTrue(instance.verifyVersion());
        assertEquals( "01.02.03.04.00", instance.toString());
        assertEquals("02.03.04.00", instance.getDisplayableString());
        assertEquals("02.03.04", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_string_12345() {
        PackageVersion instance = new PackageVersionGen5("1.325.3.4.5");
        assertTrue(instance.verifyVersion());
        assertEquals("01.325.03.04.05", instance.toString());
        assertEquals("325.03.04.05", instance.getDisplayableString());
        assertEquals("325.03.04", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_string_123456() {
        PackageVersion instance = new PackageVersionGen5("1.2.3.4.5.6");
        assertTrue(instance.verifyVersion());
        assertEquals("01.02.03.04.05", instance.toString());
        assertEquals("02.03.04.05", instance.getDisplayableString());
        assertEquals("02.03.04", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_string_255_4095_15_255_255() {
        PackageVersion instance = new PackageVersionGen5("255.4095.15.255.255");
        assertTrue(instance.verifyVersion());
        assertEquals("255.4095.15.255.255", instance.toString());
        assertEquals("4095.15.255.255", instance.getDisplayableString());
        assertEquals("4095.15.255", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_string_FFFFFFFFFFFF() {
        PackageVersion instance = new PackageVersionGen5("FF.FF.FF.FF.FF.FF");
        assertTrue(instance.verifyVersion());
        assertEquals("255.4095.15.255.255", instance.toString());
        assertEquals("4095.15.255.255", instance.getDisplayableString());
        assertEquals("4095.15.255", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_bytes_1() {
        byte[] version = {0x01};
        PackageVersion instance = new PackageVersionGen5(version);
        assertTrue(instance.verifyVersion());
        assertEquals("01.00.00.00.00", instance.toString());
        assertEquals("00.00.00.00", instance.getDisplayableString());
        assertEquals("00.00.00", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_bytes_12() {
        byte[] version = {0x01, 0x0, 0x20};
        PackageVersion instance = new PackageVersionGen5(version);
        assertTrue(instance.verifyVersion());
        assertEquals("01.02.00.00.00", instance.toString());
        assertEquals("02.00.00.00", instance.getDisplayableString());
        assertEquals("02.00.00", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_bytes_123() {
        byte[] version = {0x01, 0x0, 0x23};
        PackageVersion instance = new PackageVersionGen5(version);
        assertTrue(instance.verifyVersion());
        assertEquals("01.02.03.00.00", instance.toString());
        assertEquals("02.03.00.00", instance.getDisplayableString());
        assertEquals("02.03.00", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_bytes_1234() {
        byte[] version = {0x01, 0x0, 0x23, 0x04};
        PackageVersion instance = new PackageVersionGen5(version);
        assertTrue(instance.verifyVersion());
        assertEquals("01.02.03.04.00", instance.toString());
        assertEquals("02.03.04.00", instance.getDisplayableString());
        assertEquals("02.03.04", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_bytes_12345() {
        byte[] version = {0x01, 0x00, 0x23, 0x04, 0x05};
        PackageVersion instance = new PackageVersionGen5(version);
        assertTrue(instance.verifyVersion());
        assertEquals("01.02.03.04.05", instance.toString());
        assertEquals("02.03.04.05", instance.getDisplayableString());
        assertEquals("02.03.04", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_constructor_with_valid_parameter_bytes_123456() {
        byte[] version = {0x01, 0x0, 0x23, 0x04, 0x05, 0x06};
        PackageVersion instance = new PackageVersionGen5(version);
        assertTrue(instance.verifyVersion());
        assertEquals("01.02.03.04.05", instance.toString());
        assertEquals("02.03.04.05", instance.getDisplayableString());
        assertEquals("02.03.04", instance.getDisplayableStringForInventory());
    }

    @Test
    public void PackageVersionGen5Test_compare_123456_123456() {
        PackageVersionGen5 instance1 = new PackageVersionGen5("1.2.3.4.5.6");
        PackageVersionGen5 instance2 = new PackageVersionGen5("1.2.3.4.5.6");
        assertEquals(0, instance1.compareTo(instance2));
    }

    @Test
    public void PackageVersionGen5Test_compare_123456_124456() {
        PackageVersionGen5 instance1 = new PackageVersionGen5("1.2.3.4.5.6");
        PackageVersionGen5 instance2 = new PackageVersionGen5("1.2.4.4.5.6");
        assertEquals(-1, instance1.compareTo(instance2));
    }

    @Test
    public void PackageVersionGen5Test_compare_124456_123456() {
        PackageVersionGen5 instance1 = new PackageVersionGen5("1.2.3.4.5.6");
        PackageVersionGen5 instance2 = new PackageVersionGen5("1.2.4.4.5.6");
        assertEquals(1, instance2.compareTo(instance1));
    }

    @Test
    public void PackageVersionGen5Test_compare_123456_654321() {
        PackageVersionGen5 instance1 = new PackageVersionGen5("1.2.3.4.5.6");
        PackageVersionGen5 instance2 = new PackageVersionGen5("6.5.4.3.2.1");
        assertEquals(instance1.compareTo(instance2), -49);
    }

    @Test
    public void PackageVersionGen5Test_check_is_default() {
        PackageVersion instance = new PackageVersionGen5("-1.-1.-1.-1.-1.-1.-1.-1");
        assertTrue(instance.isDefault());
    }

    @Test
    public void PackageVersionGen5Test_check_is_not_default() {
        PackageVersion instance = new PackageVersionGen5("1.-1.-1.-1.-1.-1.-1.-1");
        assertFalse(instance.isDefault());
    }

    @Test
    public void PackageVersionGen5Test_compare_default_1() {
        PackageVersionGen5 defaultInstance1 = new PackageVersionGen5("-1.-1.-1.-1.-1.-1.-1.-1");
        PackageVersionGen5 defaultInstance2 = new PackageVersionGen5("-1.-1.-1.-1.-1.-1.-1.-1");
        assertEquals(defaultInstance1.compareTo(defaultInstance2), -1);
    }

    @Test
    public void PackageVersionGen5Test_compare_default_2() {
        PackageVersionGen5 defaultInstance1 = new PackageVersionGen5("1.-1.-1.-1.-1.-1.-1.-1");
        PackageVersionGen5 defaultInstance2 = new PackageVersionGen5("-1.-1.-1.-1.-1.-1.-1.-1");
        assertEquals(defaultInstance1.compareTo(defaultInstance2), 1);
    }

    @Test
    public void PackageVersionGen5Test_arabic_locale_is_set() {
        // set Arabic locale
        Locale testLocale = Locale.forLanguageTag("ar-u-nu-arab");
        Locale.setDefault(testLocale);

        // Just make sure that String.format(String format, Object... args)
        // is sensitive when Arabic locale is applied
        String strExpectedArabicValue = "٠١.٠٢.٠٣.٠٤.٠٥";
        String strExpectedArabicDisplayable = "٠٢.٠٣.٠٤.٠٥";
        String strExpectedArabicDisplayableStringForInventory = "٠٢.٠٣.٠٤";

        String strArabicValue = String.format("%02d.%02d.%02d.%02d.%02d", 1, 2, 3, 4, 5);
        String strArabicDisplayable = String.format("%02d.%02d.%02d.%02d", 2, 3, 4, 5);
        String strArabicDisplayableStringForInventory = String.format("%02d.%02d.%02d", 2, 3, 4);

        assertEquals(strExpectedArabicValue, strArabicValue);
        assertEquals(strExpectedArabicDisplayable, strArabicDisplayable);
        assertEquals(strArabicDisplayableStringForInventory, strExpectedArabicDisplayableStringForInventory);

        // Make sure that PackageVersionGen5
        // is NOT sensitive when Arabic locale is applied
        PackageVersion instance = new PackageVersionGen5("1.2.3.4.5");
        assertTrue(instance.verifyVersion());
        assertEquals("01.02.03.04.05", instance.toString());
        assertEquals("02.03.04.05", instance.getDisplayableString());
        assertEquals("02.03.04", instance.getDisplayableStringForInventory());
    }

}