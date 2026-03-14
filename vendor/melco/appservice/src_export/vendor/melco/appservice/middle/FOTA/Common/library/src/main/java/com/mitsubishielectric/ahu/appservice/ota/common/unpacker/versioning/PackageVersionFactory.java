/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;

public class PackageVersionFactory {
    private PackageVersionFactory() {}

    /**
     * @param version string representation of version
     * @return {@link PackageVersion} according Model Generation
     */
    public static PackageVersion getInstance(String version) {
        if (MelcoPL.isGen5()) {
            return new PackageVersionGen5(version);
        } else {
            return new PackageVersion(version);
        }
    }

    /**
     * @param version binary representation of version
     * @return {@link PackageVersion} according Model Generation
     */
    public static PackageVersion getInstance(byte[] version) {
        if (MelcoPL.isGen5()) {
            return new PackageVersionGen5(version);
        } else {
            return new PackageVersion(version);
        }
    }
}
