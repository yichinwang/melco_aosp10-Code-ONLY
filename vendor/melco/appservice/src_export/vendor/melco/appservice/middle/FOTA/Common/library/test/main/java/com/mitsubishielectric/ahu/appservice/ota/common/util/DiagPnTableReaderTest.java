/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MelcoPL.class})
public class DiagPnTableReaderTest {
    private static String sSample = "MODEL_CODE,Codep_ECU_PN,Codep_SW_PN,EBOM_ECU_PN,EBOM_SW_PN,CAN_ARCHI,ME_SDARS_PRESENCE,Vehicle_name,raw_hwid\n" +
            "3AF04X,,,68575905AB,,Pnet,X28,50_DT_HDCC_w_SXM,-\n" +
            "960G33,,,68575905AB,,Pnet,X28,50_DT_HDCC_w_SXM,-\n" +
            "960H47,,,68575905AB,,Pnet,X28,50_DT_HDCC_w_SXM,-\n" +
            "3AF04Y,,,68575906AB,,Pnet,,52_DT_HDCC_wo_SXM,-\n" +
            "960G41,,,68575906AB,,Pnet,,52_DT_HDCC_wo_SXM,-\n" +
            "960H65,,,68575906AB,,Pnet,,52_DT_HDCC_wo_SXM,-\n" +
            "3AF04Z,,,68575964AB,,Pnet,X28,56_RU_w_SXM,-\n" +
            "960G32,,,68575964AB,,Pnet,X28,56_RU_w_SXM,-\n" +
            "960H60,,,68575964AB,,Pnet,X28,56_RU_w_SXM,-\n" +
            "3AF05A,,,68575965AA,,Pnet,,57_RU_wo_SXM,-\n" +
            "960G39,,,68575965AA,,Pnet,,57_RU_wo_SXM,-\n" +
            "960H63,,,68575965AA,,Pnet,,57_RU_wo_SXM,-\n" +
            "3AF05R,,,68532746AA,,AtlHi,X28,28_WL_w_SXM,-\n" +
            "960G52,,,68532746AA,,AtlHi,X28,28_WL_w_SXM,-\n" +
            "960H48,,,68532746AA,,AtlHi,X28,28_WL_w_SXM,-\n" +
            "3AF05T,,,68532747AA,,AtlHi,,43_WL_wo_SXM,-\n" +
            "960G55,,,68532747AA,,AtlHi,,43_WL_wo_SXM,-\n" +
            "3AF06V,,,68599397AA,,AtlHi,X28,79_GEN5_DT_HDCC_w_SXM,-\n" +
            "3AF06W,,,68599398AA,,AtlHi,,80_GEN5_DT_HDCC_wo_SXM,-\n" +
            "DEFAULT,,,,,Unknown,X28,,\n";
    @Rule
    public final TemporaryFolder mFolder = new TemporaryFolder();
    private File mTableFile;

    @Before
    public void setUp() throws Exception {
    }

    public void prepareDiagTable() {
        try {
            mTableFile = mFolder.newFile("table.csv");
            FileWriter writer = null;
            writer = new FileWriter(mTableFile);
            BufferedWriter out = new BufferedWriter(writer);
            out.write(sSample);
            out.close();
            writer.close();

        } catch (IOException e) {
            Assert.fail(e.toString());
            e.printStackTrace();
        }
    }

    public void prepareEmptyDiagTable() {
        try {
            mTableFile = mFolder.newFile("table.csv");
        } catch (IOException e) {
            Assert.fail(e.toString());
            e.printStackTrace();
        }
    }


    @Test
    public void getInstance() {
        prepareDiagTable();
        assertNotNull(DiagPnTableReader.getInstance(mTableFile.getPath()));
    }

    @Test
    public void getInstance_default() {
        prepareDiagTable();
        assertNotNull(DiagPnTableReader.getInstance());
    }

    @Test
    public void getInstance_default_getValueForGivenModelCode_VEHICLE_NAME() {
        prepareDiagTable();
        String inputModelCode = "960G41";
        DiagPnTableReader.Column inputKey = DiagPnTableReader.Column.VEHICLE_NAME;
        DiagPnTableReader.getInstance();
        assertEquals("52_DT_HDCC_wo_SXM", DiagPnTableReader.getInstance(mTableFile.getPath()).getValueForGivenModelCode(inputModelCode, inputKey));
    }

    @Test
    public void getValueForGivenModelCode_CAN_ARCHI() {
        prepareDiagTable();
        String inputModelCode = "960G41";
        DiagPnTableReader.Column inputKey = DiagPnTableReader.Column.CAN_ARCHI;
        assertEquals("Pnet", DiagPnTableReader.getInstance(mTableFile.getPath()).getValueForGivenModelCode(inputModelCode, inputKey));
    }

    @Test
    public void getValueForGivenModelCode_CAN_ARCHI_emptyTable() {
        String inputModelCode = "960G41";
        prepareEmptyDiagTable();
        DiagPnTableReader.Column inputKey = DiagPnTableReader.Column.CAN_ARCHI;
        assertNull(DiagPnTableReader.getInstance(mTableFile.getPath()).getValueForGivenModelCode(inputModelCode, inputKey));
    }


    @Test
    public void getValueForGivenModelCode_CAN_ARCHI_no_Table() {
        String inputModelCode = "960G41";
        DiagPnTableReader.Column inputKey = DiagPnTableReader.Column.CAN_ARCHI;
        assertNull(DiagPnTableReader.getInstance().getValueForGivenModelCode(inputModelCode, inputKey));

    }

    @Test
    public void getValueForGivenModelCode_VEHICLE_NAME() {
        prepareDiagTable();
        String inputModelCode = "3AF06V";
        DiagPnTableReader.Column inputKey = DiagPnTableReader.Column.VEHICLE_NAME;
        String outputValue = DiagPnTableReader.getInstance(mTableFile.getPath()).getValueForGivenModelCode(inputModelCode, inputKey);
        assertEquals("79_GEN5_DT_HDCC_w_SXM", outputValue);
        assertTrue(outputValue.contains("GEN5"));
    }
}
