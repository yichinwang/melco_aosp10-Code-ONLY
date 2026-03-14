/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EClusterDisplayType;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EEcuPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EGpsPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ENavPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ESwUpdateStatus;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ETbmPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class ProxiConstantsTest {

    // constants declaration only for usage in other tests

    public static final byte VEHLINE_DT25 = 0x7C;
    public static final byte VEHLINE_DT23 = 0x35;
    public static final byte VEHLINE_DJ = 0x22;
    public static final byte VEHLINE_D2 = 0x1F;
    public static final byte VEHLINE_RU = 0x2D;
    // appears only in tests
    public static final byte VEHLINE_INVALID = 0x33;

    public static final byte CANARCHI_PNET = 0x03;
    public static final byte CANARCHI_PNET2 = 0x03;
    public static final byte CANARCHI_ATLM = 0x01;
    public static final byte CANARCHI_ATLH = 0x02;
    public static final byte CANARCHI_ATLL = 0x00;
    public static final byte CANARCHI_CUSW = 0x04;
    // appears only in tests
    public static final byte CANARCHI_INVALID = 0x09;

    public static final byte WIFIPRESENCE_PRESENT = 0x01;
    public static final byte WIFIPRESENCE_NOTPRESENT = 0x00;
    // appears only in tests
    public static final byte WIFIPRESENCE_INVALID = 0x05;

    public static final byte CLUSTER_DISPLAY_TYPE_NO_AVAILABLE = 0x00;
    public static final byte CLUSTER_DISPLAY_TYPE_BASE = 0x01;
    public static final byte CLUSTER_DISPLAY_TYPE_MEDIUM = 0x02;
    public static final byte CLUSTER_DISPLAY_TYPE_HIGH = 0x03;
    public static final byte CLUSTER_DISPLAY_TYPE_TFT_B_W = 0x04;
    public static final byte CLUSTER_DISPLAY_TYPE_TFT_COLOR = 0x05;
    // appears only in tests
    public static final byte CLUSTER_DISPLAY_TYPE_INVALID = 0x06;

    public static final byte NAV_PRESENCE_NOT_PRESENT = 0x00;
    public static final byte NAV_PRESENCE_PRESENT = 0x01;
    // appears only in tests
    public static final byte NAV_PRESENCE_INVALID = 0x02;

    public static final byte GPS_PRESENCE_OFF = 0x00;
    public static final byte GPS_PRESENCE_ON = 0x01;
    // appears only in tests
    public static final byte GPS_PRESENCE_INVALID = 0x02;

    public static final byte ECU_PRESENCE_NOT_PRESENT = 0x00;
    public static final byte ECU_PRESENCE_PRESENT = 0x01;
    // appears only in tests
    public static final byte ECU_PRESENCE_INVALID = 0x02;

    public static final byte TBM_PRESENCE_OFF = 0x00;
    public static final byte TBM_PRESENCE_ON = 0x01;
    // appears only in tests
    public static final byte TBM_PRESENCE_INVALID = 0x02;

    public static final byte SW_UPDATE_STATUS_SUCCESSFUL = 0x00;
    public static final byte SW_UPDATE_STATUS_FAILED = 0x01;
    public static final byte SW_UPDATE_STATUS_RUNNING = 0x02;
    // appears only in tests
    public static final byte SW_UPDATE_STATUS_INVALID = 0x04;

    @Test
    public void REF_28855_UT_001_createClass() {
        assertNotNull(new ProxiConstants());
    }

    @Test
    public void REF_28855_UT_002_EVehicleLine() {
        assertEquals(EVehicleLine.DT25.PROXI_VAL, VEHLINE_DT25);
        assertEquals(EVehicleLine.DT23.PROXI_VAL, VEHLINE_DT23);
        assertEquals(EVehicleLine.DJ.PROXI_VAL, VEHLINE_DJ);
        assertEquals(EVehicleLine.D2.PROXI_VAL, VEHLINE_D2);
        assertEquals(EVehicleLine.RU.PROXI_VAL, VEHLINE_RU);
    }

    @Test
    public void REF_28855_UT_003_ECanArchi() {
        assertTrue(ECanArchi.PNET.PROXI_VALUES.contains(CANARCHI_PNET));
        assertTrue(ECanArchi.PNET2.PROXI_VALUES.contains(CANARCHI_PNET2));
        assertTrue(ECanArchi.ATL_M.PROXI_VALUES.contains(CANARCHI_ATLM));
        assertTrue(ECanArchi.ATL_H.PROXI_VALUES.contains(CANARCHI_ATLH));
        assertTrue(ECanArchi.UNSUPPORTED.PROXI_VALUES.contains(CANARCHI_ATLL));
        assertTrue(ECanArchi.UNSUPPORTED.PROXI_VALUES.contains(CANARCHI_CUSW));
    }

    @Test
    public void REF_28855_UT_004_EWifiPresence() {
        assertEquals(EWifiPresence.PRESENT.PROXI_VAL, WIFIPRESENCE_PRESENT);
        assertEquals(EWifiPresence.NOT_PRESENT.PROXI_VAL, WIFIPRESENCE_NOTPRESENT);
    }

    @Test
    public void REF_28855_UT_005_EClusterDisplayType() {
        assertEquals(EClusterDisplayType.NO_AVAILABLE.PROXI_VAL, CLUSTER_DISPLAY_TYPE_NO_AVAILABLE);
        assertEquals(EClusterDisplayType.BASE.PROXI_VAL, CLUSTER_DISPLAY_TYPE_BASE);
        assertEquals(EClusterDisplayType.MEDIUM.PROXI_VAL, CLUSTER_DISPLAY_TYPE_MEDIUM);
        assertEquals(EClusterDisplayType.HIGH.PROXI_VAL, CLUSTER_DISPLAY_TYPE_HIGH);
        assertEquals(EClusterDisplayType.TFT_B_W.PROXI_VAL, CLUSTER_DISPLAY_TYPE_TFT_B_W);
        assertEquals(EClusterDisplayType.TFT_COLOR.PROXI_VAL, CLUSTER_DISPLAY_TYPE_TFT_COLOR);
    }

    @Test
    public void REF_28855_UT_006_ENavPresence() {
        assertEquals(ENavPresence.NOT_PRESENT.PROXI_VAL, NAV_PRESENCE_NOT_PRESENT);
        assertEquals(ENavPresence.PRESENT.PROXI_VAL, NAV_PRESENCE_PRESENT);
    }

    @Test
    public void REF_28855_UT_007_EGpsPresence() {
        assertEquals(EGpsPresence.OFF.PROXI_VAL, GPS_PRESENCE_OFF);
        assertEquals(EGpsPresence.ON.PROXI_VAL, GPS_PRESENCE_ON);
    }

    @Test
    public void REF_28855_UT_008_EEcuPresence() {
        assertEquals(EEcuPresence.PRESENT.PROXI_VAL, ECU_PRESENCE_PRESENT);
        assertEquals(EEcuPresence.NOT_PRESENT.PROXI_VAL, ECU_PRESENCE_NOT_PRESENT);
    }

    @Test
    public void REF_28855_UT_009_EETbmPresence() {
        assertEquals(ETbmPresence.OFF.PROXI_VAL, TBM_PRESENCE_OFF);
        assertEquals(ETbmPresence.ON.PROXI_VAL, TBM_PRESENCE_ON);
    }

    @Test
    public void REF_28855_UT_010_EESwUpdateStatus() {
        assertEquals(ESwUpdateStatus.SUCCESSFUL.PROXI_VAL, SW_UPDATE_STATUS_SUCCESSFUL);
        assertEquals(ESwUpdateStatus.FAILED.PROXI_VAL, SW_UPDATE_STATUS_FAILED);
        assertEquals(ESwUpdateStatus.RUNNING.PROXI_VAL, SW_UPDATE_STATUS_RUNNING);
    }

    @Test
    public void REF_28855_UT_011_EVehicleLine_convertVehLineByteToEnum() {
        assertEquals(EVehicleLine.convertVehLineByteToEnum(VEHLINE_DT25), EVehicleLine.DT25);
        assertEquals(EVehicleLine.convertVehLineByteToEnum(VEHLINE_DT23), EVehicleLine.DT23);
        assertEquals(EVehicleLine.convertVehLineByteToEnum(VEHLINE_DJ), EVehicleLine.DJ);
        assertEquals(EVehicleLine.convertVehLineByteToEnum(VEHLINE_D2), EVehicleLine.D2);
        assertEquals(EVehicleLine.convertVehLineByteToEnum(VEHLINE_RU), EVehicleLine.RU);
        assertNull(EVehicleLine.convertVehLineByteToEnum(VEHLINE_INVALID));
    }

    @Test
    public void REF_28855_UT_012_ECanArchi_convertCanArchiByteToEnum() {
        assertEquals(ECanArchi.convertCanArchiByteToEnum(CANARCHI_PNET, EVehicleLine.D2),
                ECanArchi.PNET);
        assertEquals(ECanArchi.convertCanArchiByteToEnum(CANARCHI_PNET, EVehicleLine.DT23),
                ECanArchi.PNET2);
        assertEquals(ECanArchi.convertCanArchiByteToEnum(CANARCHI_ATLM, null), ECanArchi.ATL_M);
        assertEquals(ECanArchi.convertCanArchiByteToEnum(CANARCHI_ATLH, null), ECanArchi.ATL_H);
        assertEquals(ECanArchi.convertCanArchiByteToEnum(CANARCHI_CUSW, null),
                ECanArchi.UNSUPPORTED);
        assertEquals(ECanArchi.convertCanArchiByteToEnum(CANARCHI_ATLL, null),
                ECanArchi.UNSUPPORTED);
        assertNull(ECanArchi.convertCanArchiByteToEnum(CANARCHI_INVALID, null));
    }
}
