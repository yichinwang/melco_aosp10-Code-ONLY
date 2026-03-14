/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice;

import android.annotation.NonNull;

public final class PackageVersionParser {

    private static final int MAJOR_POSITION = 1;
    private static final int MINOR_POSITION = 2;
    // to cast a value of type byte to type unsigned byte (by converting to int)
    private static final int MAX_8BIT_MASK = 0xFF;
    // to cast a value of type byte to 12-bit value (by converting to int)
    private static final int MAX_12BIT_MASK = 0xFFF;
    // to extract only the high four bits of an eight-bit value
    private static final int HIGH_4BIT_MASK = 0xF0;
    // to extract only the low four bits of an eight-bit value
    private static final int LOW_4BIT_MASK = 0xF;
    // the minimum acceptable SW is expected to be R200
    private static final int MIN_VALUE_MAJOR_NUMBER = 200;

    /**
     * PackageVersionParser parses the UPDATE_PKG_VERSION value, extracting the major and minor
     * software version values.
     * Expected that this class is supported for Gen4 and Gen5, i.e. from R200 to R399
     * @param pkgVersion - array of bytes with UPDATE_PKG_VERSION info
     * @return software version as follows: R25201, where 252 - major value, 01 - minor value
     */
    public static String getSWVersion(@NonNull byte[] pkgVersion) {
        int major = 0;
        int minor = 0;

        if ((pkgVersion[MAJOR_POSITION] & MAX_8BIT_MASK) >= MIN_VALUE_MAJOR_NUMBER) {
            major = getMajorSampleNumberFor255Lower(pkgVersion[MAJOR_POSITION]);
            minor = getMinorSampleNumberFor255Lower(pkgVersion[MINOR_POSITION]);
        } else {
            major = getMajorSampleNumberFor255Upper(pkgVersion);
            minor = getMinorSampleNumberFor255Upper(pkgVersion[MINOR_POSITION]);
        }

        return String.format("R%03d%02d", major, minor);
    }

    private static int getMajorSampleNumberFor255Lower(byte major) {
        return (major & MAX_8BIT_MASK);
    }

    // To get the major value of the version that exceeds 255, need to combinate
    // to the 8 bits of the major value to the high 4 bits of the minor value
    private static int getMajorSampleNumberFor255Upper(@NonNull byte[] pkgVersion) {
        return (((int)pkgVersion[MAJOR_POSITION] << 4) |
                ((pkgVersion[MINOR_POSITION] & HIGH_4BIT_MASK) >> 4)) & MAX_12BIT_MASK;
    }

    private static int getMinorSampleNumberFor255Lower(byte minor) {
        return minor & MAX_8BIT_MASK;
    }

    private static int getMinorSampleNumberFor255Upper(byte minor) {
        return (minor & LOW_4BIT_MASK);
    }
}
