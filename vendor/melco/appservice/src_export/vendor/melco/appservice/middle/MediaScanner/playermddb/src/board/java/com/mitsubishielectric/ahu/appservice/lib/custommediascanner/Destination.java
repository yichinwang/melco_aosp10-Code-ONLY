/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

public class Destination {
    private static final String COUNTRY_CODE = "PROXI_COUNTRY_CODE";
    private static final int COUNTRY_CODE_CHINA = 16;
    private static final int COUNTRY_CODE_SOUTH_KOREA = 176;

    private static final VehicleConfigManager VEHICLE_CONFIG_MANAGER = VehicleConfigManager.getInstance();
    private static int sCountryCode = 0;

    /**
     * 仕向地取得.
     */
    public static void setUp() {
        VCByte vc = new VCByte();
        VEHICLE_CONFIG_MANAGER.getByte(COUNTRY_CODE, vc);
        sCountryCode = vc.value & 0xFF;
    }

    /**
     * 仕向地(中国) 判定.
     *
     * @return 仕向地が中国であるか
     */
    public static boolean forChina() {
        return (sCountryCode == COUNTRY_CODE_CHINA);
    }

    /**
     * 仕向地(韓国) 判定.
     *
     * @return 仕向地が韓国であるか
     */
    public static boolean forKorea() {
        return (sCountryCode == COUNTRY_CODE_SOUTH_KOREA);
    }
}
