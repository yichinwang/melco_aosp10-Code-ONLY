/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

/**
 * Mock of IpcManagerConstants class
 */
public class IpcManagerConstants {
    public static class ServiceInfo {
        public static final String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.ipcmanagerservice";
        public static final String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.ipcmanagerservice.IpcManagerService";
    }

    public static class Kind {
        public static final int UNITS_FUEL_CONSUMPTION = 7;
        public static final int UNITS_EV_CONSUMPTION = 1313;
        public static final int POWER_LEVEL = 1314;
        public static final int FL_HS_TLM = 1328;
        public static final int FL_VS_TLM = 1329;
        public static final int FR_HS_TLM = 1330;
        public static final int FR_VS_TLM = 1331;
        public static final int HSW_TLM = 1334;
        public static final int E_SAVE = 1419;
        public static final int DISPLAY_AUTOSHOW_OFF_ROAD = 1378;
    }
}
