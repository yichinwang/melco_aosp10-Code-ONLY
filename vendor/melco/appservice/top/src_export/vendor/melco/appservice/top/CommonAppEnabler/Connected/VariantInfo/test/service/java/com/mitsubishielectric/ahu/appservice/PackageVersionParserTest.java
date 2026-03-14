/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.PackageVersionParser;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class PackageVersionParserTest {

    private static final int MAJOR_POSITION = 1;
    private static final int MINOR_POSITION = 2;

    private static final int MAX_8BIT_MASK = 0xFF;
    private static final int HIGH_8BIT_MASK_OF_12BIT_VALUE = 0xFF0;
    private static final int HIGH_4BIT_MASK = 0xF0;
    private static final int LOW_4BIT_MASK = 0xF;

    @Test
    public void REF_8406_UT_001_getSWVersionFor255Lower() {
        byte[] val = {0x00, (byte)0xE0, 0xF, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};

        assertEquals(PackageVersionParser.getSWVersion(val), "R22415");
    }

    @Test
    public void REF_8406_UT_002_getSWVersionFor255Upper() {

        byte[] val = {0x00, (byte)0x11, (byte)0x6C, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};

        assertEquals(PackageVersionParser.getSWVersion(val), "R27812");
    }

    @Test
    public void REF_8406_UT_003_getSWVersionFor255Upper_test2() {
        byte[] val = {0x00, (byte)0x15, (byte)0xF6, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};

        assertEquals(PackageVersionParser.getSWVersion(val), "R35106");
    }

    @Test
    public void REF_8406_UT_004_getSWVersionFor255Upper_test3() {
        byte[] val = {0x00, (byte)0xBE, (byte)0xBD, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};

        assertEquals(PackageVersionParser.getSWVersion(val), "R305113");
    }

    @Test
    public void REF_8406_UT_005_constructorTest() {
        assertNotNull(new PackageVersionParser());
    }

    // 200~255: Major sample number
    @Test
    public void REF_8406_UT_006_getSWVersionFor255LowerMajorTest() {
        byte[] inputArray = {0x00, (byte)0xC8, (byte)0xD, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};
        for (int i = 200; i <= 255; i++) {
            assertEquals(PackageVersionParser.getSWVersion(inputArray),
                    String.format("R%03d13", i));
            inputArray[MAJOR_POSITION] = ++(inputArray[MAJOR_POSITION]);
        }
    }

    // 00~99: Minor sample number
    @Test
    public void REF_8406_UT_007_getSWVersionFor255LowerMinorTest() {
        byte[] inputArray = {0x00, (byte)0xC8, (byte)0x00, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};
        for (int i = 0; i <= 99; i++) {
            assertEquals(PackageVersionParser.getSWVersion(inputArray),
                    String.format("R200%02d", i));
            inputArray[MINOR_POSITION] = ++(inputArray[MINOR_POSITION]);
        }
    }

    // 256~399: Major sample number
    @Test
    public void REF_8406_UT_008_getSWVersionFor255UpperMajorTest() {
        byte[] inputArray = {0x00, (byte)0x10, (byte)0x5, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};
        for (int i = 256; i <= 399; i++) {
            assertEquals(PackageVersionParser.getSWVersion(inputArray),
                    String.format("R%03d05", i));

            inputArray[MAJOR_POSITION] = (byte)((int)(((i + 1) & HIGH_8BIT_MASK_OF_12BIT_VALUE)
                    >> 4) & MAX_8BIT_MASK);
            inputArray[MINOR_POSITION] = (byte)(((((int)(i + 1) & LOW_4BIT_MASK) << 4) |
                    (inputArray[MINOR_POSITION] & LOW_4BIT_MASK)) & MAX_8BIT_MASK);
        }
    }

    // 00~15: Minor sample number
    @Test
    public void REF_8406_UT_009_getSWVersionFor255UpperMinorTest() {
        byte[] inputArray = {0x00, (byte)0x14, (byte)0x10, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};
        for (int i = 0; i <= 15; i++) {
            assertEquals(PackageVersionParser.getSWVersion(inputArray),
                    String.format("R321%02d", i));

            inputArray[MINOR_POSITION] = (byte)(((int)inputArray[MINOR_POSITION] & HIGH_4BIT_MASK)
                    | ((i + 1) & LOW_4BIT_MASK));
        }
    }
}
