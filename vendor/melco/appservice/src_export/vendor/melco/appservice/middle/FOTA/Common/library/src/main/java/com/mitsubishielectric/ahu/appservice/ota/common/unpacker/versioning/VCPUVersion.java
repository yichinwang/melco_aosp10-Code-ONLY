/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning;

/**
 * VCPU version representation (SW_PN_VCPU)
 *
 * Current format
 *
 * | 0x31 | 0x39 | 0x32 | 0x38 | 0x30 | 0x31 | 0x30 | 0x30 | 0x30 | 0x30 |
 *    0      1      2      3      4      5      6      7      8      9
 *
 * Bytes 0, 1, 2, 3, 4, 5 must be used for version comparison
 *
 * Pad byte is 0x30
 */
public class VCPUVersion extends PartNumberVersion {

    public VCPUVersion(String s) {
        super(s, 10, (byte) 0x30);
    }

    public VCPUVersion(byte[] v) {
        super(v, 10, (byte) 0x30);
    }

    @Override
    public String getDisplayableString() {

        if (isDefault()) {
            return "00.00.00.00.00";
        } else {
            String s = "";
            String versionString;

            versionString = new String(mVersion);

            for (int i = 0; i < LENGTH / 2; i++) {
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

    /**
     * Compare V-CPU version with other version
     * To compare the VCPU version used 1-8 bytes. As 9-10 bytes depends on the vehicle,
     * and V-CPU changes it. In previous implementation used {@link String#compareTo(String)},
     * so in this case "XX.XX.XX.XX.XX" last three symbols will be ignored
     * @param v other V-CPU version
     * @return lexicographical comparison of versions
     */
    @Override
    public int compareTo(AbstractVersion v) {
        if (!(v instanceof VCPUVersion)) {
            return super.compareTo(v);
        }

        if (this.isDefault()) {
            return -1;
        } else if (v.isDefault()) {
            return +1;
        } else {
            String s1 = getComparableString().substring(0, getComparableString().length() - 3);
            String s2 = v.getComparableString().substring(0, v.getComparableString().length() - 3);
            return s1.compareTo(s2);
        }
    }
}
