/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;

import java.util.function.Function;

/**
 * Package version representation (UPDATE_PKG_VERSION)
 *
 * Current version format
 *
 * | 0x00 | 0xAA | 0xAB | 0xCC | 0xDD | 0xEE | 0xYY | 0xFF |
 *    0      1      2      3      4      5      6      7
 *
 * Byte 0 - Release type. Not part of the version
 * Byte 1 - Major version byte + 4 bits from Minor version
 * Byte 2 - Minor version 4 bits
 * Byte 3 - Version revision major byte
 * Byte 4 - Version revision minor byte
 * Byte 5 - Not used
 * Byte 6 - Not used
 * Byte 7 - Reserved. Always contains 0xFF
 *
 * Bytes 1, 2, 3, 4 must be used for version comparison
 *
 * A package version format is changed at Gen5 to support the R3xx version which is over 1byte.
 * The data in vehicle config is different as follows.
 *
 * Format (RAAA.0B.CC.DD.FF)
 *
 * Gen4: 0x00,0xAA,0xBB,0xCC,0xDD,0xFF
 * Gen5: 0x00,0xAA,0xAB,0xCC,0xDD,0xFF (AA: 12bit, B: 4bit)
 * Example (R351.01.02.00)
 * in Dec: 351,01,02,00, in Hex: 0x15F,0x01,0x02,0x00
 */
public class PackageVersionGen5 extends PackageVersion {
    /** Constructor from decimal string
     * @param version is a dot separated version, maximum value: 255.4095.15.255.255
     *                or FF.FF.FF.FF.FF.FF (as exclusion for hex format)
     */
    PackageVersionGen5(String version) {
        super(version);
        String[] pairs = version.split("\\.");
        if (pairs.length <= MAJOR_IDX || pairs[MAJOR_IDX].equalsIgnoreCase("FF")) {
            return;
        }
        int val = Integer.parseInt(pairs[MAJOR_IDX]);
        if (val > (1 << 12) - 1) { // > 4095
            throw new IllegalArgumentException("Major Version is too big: " + pairs[MAJOR_IDX]);
        }
        int a = val >> 4;
        mVersion[MAJOR_IDX] = (byte) a;
        if (mVersion[MINOR_IDX] > (1 << 4) - 1) { // > 15
            throw new IllegalArgumentException("Minor Version is too big: " + pairs[MINOR_IDX]);
        }
        mVersion[MINOR_IDX] &= 0x0F;
        int b = ((0x0F & val) << 4);
        mVersion[MINOR_IDX] |= b;
    }

    PackageVersionGen5(byte[] v) {
        super(v);
    }

    @Override
    public String getDisplayableString() {
        Function<byte[], String> convert = (byte[] version) ->
                MelcoPL.format("%02d.%02d.%02d.%02d",
                        getMajorVersion(),
                        getMinorVersion(),
                        0xFF & version[REVISION_IDX],
                        0xFF & version[REVISION2_IDX]);

        if (isDefault()) {
            return convert.apply(ZERO_VERSION);
        } else {
            return convert.apply(mVersion);
        }
    }

    @Override
    public String getDisplayableStringForInventory() {
        Function<byte[], String> convert = (byte[] version) ->
                MelcoPL.format("%02d.%02d.%02d",
                        getMajorVersion(),
                        getMinorVersion(),
                        0xFF & version[REVISION_IDX]);

        if (isDefault()) {
            return convert.apply(ZERO_VERSION);
        } else {
            return convert.apply(mVersion);
        }
    }

    @Override
    public String toString() {
        Function<byte[], String> convert = (byte[] version) ->
                MelcoPL.format("%02d.%02d.%02d.%02d.%02d",
                        0xFF & version[ZERO_IDX],
                        getMajorVersion(),
                        getMinorVersion(),
                        0xFF & version[REVISION_IDX],
                        0xFF & version[REVISION2_IDX]);

        if (isDefault()) {
            return convert.apply(ZERO_VERSION);
        } else {
            return convert.apply(mVersion);
        }
    }

    private int getMajorVersion() {
        int a = ((0xFF & mVersion[MAJOR_IDX]) << 4);
        int b = ((0xFF & mVersion[MINOR_IDX]) >> 4);
        return  a | b;
    }

    private int getMinorVersion() {
        return 0x0F & mVersion[MINOR_IDX];
    }

    @Override
    public int compareTo(AbstractVersion other) {
        // TODO: implement me: Wednesday, September 14, 2022
        return super.compareTo(other);
    }
}