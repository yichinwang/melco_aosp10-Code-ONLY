/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm;

import android.annotation.Nullable;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ProxiConstants {
    public enum EVehicleLine {
        DT25((byte) 0x7C),
        DT23((byte) 0x35),
        DJ((byte) 0x22),
        D2((byte) 0x1F),
        RU((byte) 0x2D);

        public final byte PROXI_VAL;

        public static EVehicleLine convertVehLineByteToEnum(byte vehLineByte) {
            EVehicleLine vehLine = null;

            if (vehLineByte == EVehicleLine.DT25.PROXI_VAL) {
                vehLine = EVehicleLine.DT25;
            } else if (vehLineByte == EVehicleLine.DT23.PROXI_VAL) {
                vehLine = EVehicleLine.DT23;
            } else if (vehLineByte == EVehicleLine.DJ.PROXI_VAL) {
                vehLine = EVehicleLine.DJ;
            } else if (vehLineByte == EVehicleLine.D2.PROXI_VAL) {
                vehLine = EVehicleLine.D2;
            } else if (vehLineByte == EVehicleLine.RU.PROXI_VAL) {
                vehLine = EVehicleLine.RU;
            } else {
                // not expected other values
            }

            return vehLine;
        }

        private EVehicleLine(byte val) {
            PROXI_VAL = val;
        }
    }

    public enum ECanArchi {
        PNET(new HashSet<>(Arrays.asList((byte) 0x03))),
        PNET2(new HashSet<>(Arrays.asList((byte) 0x03))),
        ATL_M(new HashSet<>(Arrays.asList((byte) 0x01))),
        ATL_H(new HashSet<>(Arrays.asList((byte) 0x02))),
        UNSUPPORTED(new HashSet<>(
            Arrays.asList(
                (byte) 0x00,    // AtlLow
                (byte) 0x04))   // CUSW
        );

        public final Set<Byte> PROXI_VALUES;

        public static ECanArchi convertCanArchiByteToEnum(byte canArchiByte,
                @Nullable EVehicleLine vehLine) {
            ECanArchi canArchi = null;

            if (ECanArchi.PNET.PROXI_VALUES.contains(canArchiByte)) {
                if (vehLine == EVehicleLine.DT23) {
                    canArchi = ECanArchi.PNET2;
                } else {
                    canArchi = ECanArchi.PNET;
                }
            } else if (ECanArchi.ATL_M.PROXI_VALUES.contains(canArchiByte)) {
                canArchi = ECanArchi.ATL_M;
            } else if (ECanArchi.ATL_H.PROXI_VALUES.contains(canArchiByte)) {
                canArchi = ECanArchi.ATL_H;
            } else if (ECanArchi.UNSUPPORTED.PROXI_VALUES.contains(canArchiByte)) {
                canArchi = ECanArchi.UNSUPPORTED;
            } else {
                // no expected other values
            }

            return canArchi;
        }

        private ECanArchi(Set<Byte> val) {
            PROXI_VALUES = val;
        }
    }
}