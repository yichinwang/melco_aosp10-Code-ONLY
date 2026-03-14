/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu;

import com.fca.uconnect.managers.IVariantInfo;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.VehLineConstants;

public final class EcusTable {

    private static final int CAN_ARCHITECTURE_UNKNOWN = -1;

    private static int sCanArchitecture = CAN_ARCHITECTURE_UNKNOWN;
    private static int sVehLine = VehLineConstants.VEH_LINE_UNKNOWN;
    private static EcuList sVehLineEcus;

    public static void setVehLine(int canArchitecture, int vehLine) {
        if ((sCanArchitecture == canArchitecture) && (sVehLine == vehLine)) {
            return;
        }

        sCanArchitecture = canArchitecture;
        sVehLine = vehLine;
        initEcusTable();
    }

    private static void initEcusTable() {
        if (sCanArchitecture == IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_HIGH) {
            switch (sVehLine) {
                case VehLineConstants.VEH_LINE_ATL_DT:
                    sVehLineEcus = new Ecus_ATL_DT();
                    break;
                default:
                    sVehLineEcus = null;
            }
        } else if (sCanArchitecture == IVariantInfo.VALUE_CAN_TYPE_CORE_PNET) {
            switch (sVehLine) {
                case VehLineConstants.VEH_LINE_PNET_DJ:
                case VehLineConstants.VEH_LINE_PNET_D2:
                    sVehLineEcus = new Ecus_PNET_DJ_D2();
                    break;
                case VehLineConstants.VEH_LINE_PNET_RU:
                    sVehLineEcus = new Ecus_PNET_RU();
                    break;
                default:
                    sVehLineEcus = null;
            }
        } else if (sCanArchitecture == IVariantInfo.VALUE_CAN_TYPE_CORE_PNET2) {
            switch (sVehLine) {
                case VehLineConstants.VEH_LINE_PNET_DT:
                    sVehLineEcus = new Ecus_PNET_DT();
                    break;
                default:
                    sVehLineEcus = null;
            }
        } else {
            sVehLineEcus = null;
        }
    }

    public static int getCount() {
        if (sVehLineEcus == null) {
            return 0;
        }

        return sVehLineEcus.getCount();
    }

    public static EcuList.EcuItem getItem(int index) {
        if (sVehLineEcus == null) {
            return null;
        }

        return sVehLineEcus.getItem(index);
    }
}
