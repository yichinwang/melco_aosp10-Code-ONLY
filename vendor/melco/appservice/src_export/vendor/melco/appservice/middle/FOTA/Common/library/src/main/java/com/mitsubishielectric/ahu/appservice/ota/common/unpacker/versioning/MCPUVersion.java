/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning;

/**
 * MCPU version representation (SW_PN_MCPU_A/SW_PN_MCPU_B)
 *
 * Current format
 *
 * | 0x31 | 0x39 | 0x32 | 0x38 | 0x30 | 0x31 | 0x20 | 0x20 | 0x20 | 0x20 |
 *    0      1      2      3      4      5      6      7      8      9
 *
 * Bytes 0, 1, 2, 3, 4, 5 must be used for version comparison
 *
 * Pad byte is 0x20
 */
public class MCPUVersion extends PartNumberVersion {

    public MCPUVersion(String s) {
        super(s, 10, (byte) 0x20);
    }

    public MCPUVersion(byte[] v) {
        super(v, 10, (byte) 0x20);
    }

    @Override
    public String getDisplayableString() {

        if (isDefault()) {
            return "00.00.00";
        } else {
            String s = "";
            String versionString;

            versionString = new String(mVersion);

            for (int i = 0; i < 3 /*Three pairs Year.week.patch */; i++) {
                if (i != 0) {
                    s += ".";
                }
                s += versionString.substring(i*2, i*2+2);
            }
            return s;
        }
    }

    /**
     * Check package version validity
     * TODO To improve algorithm
     * @return <code>true</code> if version is valid
     */
    @Override
    public boolean verifyVersion() {
        return true;
    }
}
