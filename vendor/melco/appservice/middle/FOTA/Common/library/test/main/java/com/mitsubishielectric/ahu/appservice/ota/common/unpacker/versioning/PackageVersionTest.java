package com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning;

import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.*;

public class PackageVersionTest {

    @Test
    public void PackageVersionTest_constructor_with_invalid_parameter_null_bytes() {
        try {
            byte[] version = null;
            PackageVersion instance = new PackageVersion(version);
            String strValue = instance.getDisplayableString();
        } catch (Exception e) {
            String actualError = e.toString();
            String expectedError = "java.lang.IllegalArgumentException: Null cant be set as version";
            assertEquals(actualError, expectedError);
        }
    }

    @Test
    public void PackageVersionTest_constructor_with_invalid_parameter_empty_string() {
        try {
            PackageVersion instance = new PackageVersion("");
            String strValue = instance.getDisplayableString();
        } catch (Exception e) {
            String actualError = e.toString();
            String expectedError = "java.lang.NumberFormatException: For input string: \"\"";
            assertEquals(actualError, expectedError);
        }
    }

    @Test
    public void PackageVersionTest_constructor_with_invalid_parameter_a() {
        String strParameter = "a";
        try {
            PackageVersion instance = new PackageVersion(strParameter);
            String strValue = instance.getDisplayableString();
        } catch (Exception e) {
            String actualError = e.toString();
            String expectedError = "java.lang.NumberFormatException: For input string: \"" + strParameter + "\"";
            assertEquals(actualError, expectedError);
        }
    }

    @Test
    public void PackageVersionTest_constructor_with_invalid_parameter_X() {
        String strParameter = "X";
        try {
            PackageVersion instance = new PackageVersion("1.2.3.4.5." + strParameter);
            String strValue = instance.getDisplayableString();
        } catch (Exception e) {
            String actualError = e.toString();
            String expectedError = "java.lang.NumberFormatException: For input string: \"" + strParameter + "\"";
            assertEquals(actualError, expectedError);
        }
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_string_1() {
        PackageVersion instance = new PackageVersion("1");
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.00.00.00.00");
        assertEquals(instance.getDisplayableString(), "00.00.00.00");
        assertEquals(instance.getDisplayableStringForInventory(), "00.00.00");

    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_string_12() {
        PackageVersion instance = new PackageVersion("1.2");
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.00.00.00");
        assertEquals(instance.getDisplayableString(), "02.00.00.00");
        assertEquals(instance.getDisplayableStringForInventory(), "02.00.00");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_string_123() {
        PackageVersion instance = new PackageVersion("1.2.3");
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.03.00.00");
        assertEquals(instance.getDisplayableString(), "02.03.00.00");
        assertEquals(instance.getDisplayableStringForInventory(), "02.03.00");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_string_1234() {
        PackageVersion instance = new PackageVersion("1.2.3.4");
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.03.04.00");
        assertEquals(instance.getDisplayableString(), "02.03.04.00");
        assertEquals(instance.getDisplayableStringForInventory(), "02.03.04");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_string_12345() {
        PackageVersion instance = new PackageVersion("1.2.3.4.5");
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.03.04.05");
        assertEquals(instance.getDisplayableString(), "02.03.04.05");
        assertEquals(instance.getDisplayableStringForInventory(), "02.03.04");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_string_123456() {
        PackageVersion instance = new PackageVersion("1.2.3.4.5.6");
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.03.04.05");
        assertEquals(instance.getDisplayableString(), "02.03.04.05");
        assertEquals(instance.getDisplayableStringForInventory(), "02.03.04");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_string_FFFFFFFFFFFF() {
        PackageVersion instance = new PackageVersion("FF.FF.FF.FF.FF.FF");
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "255.255.255.255.255");
        assertEquals(instance.getDisplayableString(), "255.255.255.255");
        assertEquals(instance.getDisplayableStringForInventory(), "255.255.255");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_bytes_1() {
        byte[] version = {0x01};
        PackageVersion instance = new PackageVersion(version);
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.00.00.00.00");
        assertEquals(instance.getDisplayableString(), "00.00.00.00");
        assertEquals(instance.getDisplayableStringForInventory(), "00.00.00");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_bytes_12() {
        byte[] version = {0x01, 0x02};
        PackageVersion instance = new PackageVersion(version);
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.00.00.00");
        assertEquals(instance.getDisplayableString(), "02.00.00.00");
        assertEquals(instance.getDisplayableStringForInventory(), "02.00.00");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_bytes_123() {
        byte[] version = {0x01, 0x02, 0x03};
        PackageVersion instance = new PackageVersion(version);
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.03.00.00");
        assertEquals(instance.getDisplayableString(), "02.03.00.00");
        assertEquals(instance.getDisplayableStringForInventory(), "02.03.00");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_bytes_1234() {
        byte[] version = {0x01, 0x02, 0x03, 0x04};
        PackageVersion instance = new PackageVersion(version);
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.03.04.00");
        assertEquals(instance.getDisplayableString(), "02.03.04.00");
        assertEquals(instance.getDisplayableStringForInventory(), "02.03.04");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_bytes_12345() {
        byte[] version = {0x01, 0x02, 0x03, 0x04, 0x05};
        PackageVersion instance = new PackageVersion(version);
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.03.04.05");
        assertEquals(instance.getDisplayableString(), "02.03.04.05");
        assertEquals(instance.getDisplayableStringForInventory(), "02.03.04");
    }

    @Test
    public void PackageVersionTest_constructor_with_valid_parameter_bytes_123456() {
        byte[] version = {0x01, 0x02, 0x03, 0x04, 0x05, 0x06};
        PackageVersion instance = new PackageVersion(version);
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.03.04.05");
        assertEquals(instance.getDisplayableString(), "02.03.04.05");
        assertEquals(instance.getDisplayableStringForInventory(), "02.03.04");
    }

    @Test
    public void PackageVersionTest_compare_123456_123456() {
        PackageVersion instance1 = new PackageVersion("1.2.3.4.5.6");
        PackageVersion instance2 = new PackageVersion("1.2.3.4.5.6");
        assertEquals(instance1.compareTo(instance2), 0);
    }

    @Test
    public void PackageVersionTest_compare_123456_654321() {
        PackageVersion instance1 = new PackageVersion("1.2.3.4.5.6");
        PackageVersion instance2 = new PackageVersion("6.5.4.3.2.1");
        assertEquals(instance1.compareTo(instance2), -3);
    }

    @Test
    public void PackageVersionTest_check_is_default() {
        PackageVersion instance = new PackageVersion("-1.-1.-1.-1.-1.-1.-1.-1");
        assert(instance.isDefault());
    }

    @Test
    public void PackageVersionTest_check_is_not_default() {
        PackageVersion instance = new PackageVersion("1.-1.-1.-1.-1.-1.-1.-1");
        assertFalse(instance.isDefault());
    }

    @Test
    public void PackageVersionTest_compare_default_1() {
        PackageVersion defaultInstance1 = new PackageVersion("-1.-1.-1.-1.-1.-1.-1.-1");
        PackageVersion defaultInstance2 = new PackageVersion("-1.-1.-1.-1.-1.-1.-1.-1");
        assertEquals(defaultInstance1.compareTo(defaultInstance2), -1);
    }

    @Test
    public void PackageVersionTest_compare_default_2() {
        PackageVersion defaultInstance1 = new PackageVersion("1.-1.-1.-1.-1.-1.-1.-1");
        PackageVersion defaultInstance2 = new PackageVersion("-1.-1.-1.-1.-1.-1.-1.-1");
        assertEquals(defaultInstance1.compareTo(defaultInstance2), 1);
    }

    @Test
    public void PackageVersionTest_arabic_locale_is_set() {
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

        // Make sure that PackageVersion
        // is NOT sensitive when Arabic locale is applied
        PackageVersion instance = new PackageVersion("1.2.3.4.5");
        assert(instance.verifyVersion());
        assertEquals(instance.toString(), "01.02.03.04.05");
        assertEquals(instance.getDisplayableString(), "02.03.04.05");
        assertEquals(instance.getDisplayableStringForInventory(), "02.03.04");
    }

}