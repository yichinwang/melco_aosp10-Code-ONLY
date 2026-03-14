/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.fca.uconnect.managers.IVariantInfo;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.VehLineConstants;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu.EcuList;

import org.junit.runner.RunWith;
import org.junit.Before;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class EcusTableTest {

    private final int EMPTY_LIST_SIZE = 0;
    private final int UNKNOWN_VALUE = -1;

    private void verifyEmpty() {
        assertEquals(EcusTable.getCount(), EMPTY_LIST_SIZE);
        assertNull(EcusTable.getItem(0));
    }

    private void verifyInitialized(EcuList list) {
        int length = list.getCount();
        assertEquals(EcusTable.getCount(), length);
        assertNotNull(EcusTable.getItem(length - 1));
    }

    @Test
    public void REF_8406_UT_001_EcusTable_setVehLine_AtlHi_DT() {
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_HIGH,
                VehLineConstants.VEH_LINE_ATL_DT);

        verifyInitialized(new Ecus_ATL_DT());
    }

    @Test
    public void REF_8406_UT_002_EcusTable_setVehLine_AtlHi_unknownVehLine() {
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_HIGH,
                VehLineConstants.VEH_LINE_PNET_RU);

        verifyEmpty();
    }

    @Test
    public void REF_8406_UT_003_EcusTable_setVehLine_PNet_DT() {
        // despite the fact that generated Ecus list for DT are marked as PNET, DT should be
        // considered as PNET2
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_PNET,
                VehLineConstants.VEH_LINE_PNET_DT);

        verifyEmpty();
    }

    @Test
    public void REF_8406_UT_004_EcusTable_setVehLine_PNet2_DT() {
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_PNET2,
                VehLineConstants.VEH_LINE_PNET_DT);

        verifyInitialized(new Ecus_PNET_DT());
    }

    @Test
    public void REF_8406_UT_005_EcusTable_setVehLine_PNet2_unknownVehLine() {
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_PNET2,
                VehLineConstants.VEH_LINE_PNET_DJ);

        verifyEmpty();
    }

    @Test
    public void REF_8406_UT_006_EcusTable_setVehLine_PNet_RU() {
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_PNET,
                VehLineConstants.VEH_LINE_PNET_RU);

        verifyInitialized(new Ecus_PNET_RU());
    }

    @Test
    public void REF_8406_UT_007_EcusTable_setVehLine_PNet_D2() {
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_PNET,
                VehLineConstants.VEH_LINE_PNET_D2);

        verifyInitialized(new Ecus_PNET_DJ_D2());
    }

    @Test
    public void REF_8406_UT_008_EcusTable_setVehLine_PNet_DJ() {
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_PNET,
                VehLineConstants.VEH_LINE_PNET_DJ);

        verifyInitialized(new Ecus_PNET_DJ_D2());
    }

    @Test
    public void REF_8406_UT_009_EcusTable_setVehLine_PNet_unknownVehLine() {
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_PNET,
                VehLineConstants.VEH_LINE_ATL_DT);

        verifyEmpty();
    }

    @Test
    public void REF_8406_UT_010_EcusTable_setVehLine_unknownArch() {
        EcusTable.setVehLine(IVariantInfo.VALUE_CAN_TYPE_CORE_CUSW,
                VehLineConstants.VEH_LINE_ATL_DT);

        verifyEmpty();
    }

    @Test
    public void REF_8406_UT_011_EcusTable_setVehLine_unknownArchAndVehLine() {
        EcusTable.setVehLine(UNKNOWN_VALUE, UNKNOWN_VALUE);

        verifyEmpty();
    }

    @Test
    public void REF_8406_UT_012_EcusTable_setVehLine_duplicate() {
        EcusTable.setVehLine(UNKNOWN_VALUE, UNKNOWN_VALUE);
        EcusTable.setVehLine(UNKNOWN_VALUE, UNKNOWN_VALUE);

        verifyEmpty();
    }

    @Test
    public void REF_8406_UT_013_EcusTable_EcusTableConstructor() {
        assertNotNull(new EcusTable());
    }
}
