/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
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
 * | 0x00 | 0x06 | 0x06 | 0x01 | 0x00 | 0x00 | 0x00 | 0xFF |
 *    0      1      2      3      4      5      6      7
 *
 * Byte 0 - Release type. Not part of the version
 * Byte 1 - Major version byte
 * Byte 2 - Minor version byte
 * Byte 3 - Version revision major byte
 * Byte 4 - Version revision minor byte
 * Byte 5 - Not used
 * Byte 6 - Not used
 * Byte 7 - Reserved. Always contains 0xFF
 *
 * Bytes 1, 2, 3, 4 must be used for version comparison
 */
public class PackageVersion extends AbstractVersion {

    protected static final int ZERO_IDX      = 0;
    protected static final int MAJOR_IDX     = 1;
    protected static final int MINOR_IDX     = 2;
    protected static final int REVISION_IDX  = 3;
    protected static final int REVISION2_IDX = 4;

    protected static final byte[] ZERO_VERSION = {0,0,0,0, 0,0,0,0};

    /**
     * Instantiate version using value from the package header.
     * Format of the package header version is XX.XX.XX...,
     * where XX is a hexadecimal value
     */
    PackageVersion(String version) {
         // Initialize super class with zero bytes array to protect overriding not used bytes
        super(ZERO_VERSION, 8, (byte) 0x0);
        /**
         * Copy string bytes to <code>this</code> version bytes array.
         * Use '.' symbol as a delimiter
         */
        String[] pairs = version.split("\\.");
        for (int i = 0; i < (Math.min(pairs.length, LENGTH)); i++) {
            if (pairs[i].equalsIgnoreCase("FF")) {
                mVersion[i] = (byte) 0xFF;
            } else {
                mVersion[i] = (byte) Integer.parseInt(pairs[i]);
            }
        }
        mVersion[LAST] = (byte) 0xFF;
    }

    PackageVersion(byte[] v) {
        super(v, 8, (byte) 0x0);
        mVersion[LAST] = (byte) 0xFF;
    }

    @Override
    public String getDisplayableString() {
        Function<byte[], String> convert = (byte[] version) ->
                MelcoPL.format("%02d.%02d.%02d.%02d",
                        0xFF & version[MAJOR_IDX],
                        0xFF & version[MINOR_IDX],
                        0xFF & version[REVISION_IDX],
                        0xFF & version[REVISION2_IDX]);

        if (isDefault()) {
            return convert.apply(ZERO_VERSION);
        } else {
            return convert.apply(mVersion);
        }
    }

    public String getDisplayableStringForInventory() {
        Function<byte[], String> convert = (byte[] version) ->
                MelcoPL.format("%02d.%02d.%02d",
                0xFF & version[MAJOR_IDX],
                0xFF & version[MINOR_IDX],
                0xFF & version[REVISION_IDX]);

        if (isDefault()) {
            return convert.apply(ZERO_VERSION);
        } else {
            return convert.apply(mVersion);
        }
    }

    /**
     * String representation of the version with all usable bytes
     *
     * It contains:
     *
     * Byte 0 - Release type. Not part of version
     * Byte 1 - Major version byte
     * Byte 2 - Minor version byte
     * Byte 3 - Version revision major byte
     * Byte 4 - Version revision minor byte
     *
     * @return PackageVersion string with all usable bytes
     */
    @Override
    public String toString() {
        Function<byte[], String> convert = (byte[] version) ->
                MelcoPL.format("%02d.%02d.%02d.%02d.%02d",
                        0xFF & version[ZERO_IDX],
                        0xFF & version[MAJOR_IDX],
                        0xFF & version[MINOR_IDX],
                        0xFF & version[REVISION_IDX],
                        0xFF & version[REVISION2_IDX]);

        if (isDefault()) {
            return convert.apply(ZERO_VERSION);
        } else {
            return convert.apply(mVersion);
        }
    }

    /**
     * Check package version validity
     * TODO To improve algorithm
     * @return <code>true</code> if version is valid
     */
    @Override
    public boolean verifyVersion() {
        return mVersion[LAST] == (byte) 0xFF;
    }

    @Override
    public int compareTo(AbstractVersion other) {

        if (this.isDefault()) {
            return -1;
        } else if (other.isDefault()) {
            return +1;
        } else {
            // There is no lexicographical byte comparison
            // routine is available under Java 8 SDK
            for (int i = MAJOR_IDX; i <= REVISION2_IDX; i++) {
                int a = (this.getBytes()[i] & 0xFF);
                int b = (other.getBytes()[i] & 0xFF);
                if (a != b) {
                    return a - b;
                }
            }
            return 0;
        }
    }
}
