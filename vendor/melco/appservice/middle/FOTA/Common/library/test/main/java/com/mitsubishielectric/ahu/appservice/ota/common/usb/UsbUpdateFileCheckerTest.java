/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.usb;

import android.content.Context;
import android.content.Intent;
import android.os.FileUtils;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.util.MelcoPLTestHelper;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.Invocation;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.io.IOException;

import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.SW_PN_EXTENTION;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.SW_PN_PREFIX_FCA;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.SW_PN_PREFIX_STLA;
import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.ota.common.util.MelcoPLModelCodeTestHelper;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        ExtSrvManager.class,
        VehicleConfigManager.class
})

public class UsbUpdateFileCheckerTest extends MelcoPLModelCodeTestHelper {
    final byte[] MODEL_CODE_VALUE_BIN = {0x33, 0x41, 0x46, 0x4D, 0x32, 0x32};
    final static String MODEL_CODE_VALUE_STR_EXPECTED = "3AFM22";

    final byte[] DEFAULT_MODEL_CODE_VALUE_BIN = {0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
    final static String DEFAULT_MODEL_CODE_VALUE_STR_EXPECTED = "";

    final static String HW_AtlLo = "AtlLo";
    final static String HW_AtlMi = "AtlMi";
    final static String HW_AtlHi = "AtlHi";
    final static String HW_PNET = "PNet";
    final static String HW_CUSW = "CUSW";

    public void checkUSBUpdateFile_singleMatches_notNull_DefaultModelCode(String pkgPrefix) {
        Assert.assertTrue(initModelCode(DEFAULT_MODEL_CODE_VALUE_BIN));
        Assert.assertTrue(createSWPackage(getSWPackageFileName(pkgPrefix,"Test1")));

        String updateFile = UsbUpdateFileChecker.checkUSBUpdateFile(tempFolder.getRoot().getPath(),
                UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX);

        assertNotNull(updateFile);
    }

    @Test
    public void checkUSBUpdateFile_singleMatches_notNull_DefaultModelCode_FCA() {
        checkUSBUpdateFile_singleMatches_notNull_DefaultModelCode(SW_PN_PREFIX_FCA);
    }

    @Test
    public void checkUSBUpdateFile_singleMatches_notNull_DefaultModelCode_STLA() {
        checkUSBUpdateFile_singleMatches_notNull_DefaultModelCode(SW_PN_PREFIX_STLA);
    }

    public void checkUSBUpdateFile_singleMatches_notNull(String pkgPrefix) {
        final String CAN_ARCHI_BY_MODEL_CODE = HW_AtlLo;

        Assert.assertTrue(initModelCode(MODEL_CODE_VALUE_BIN));
        String DiagPNTableFileName = createDiagPNTable(DIAG_PN_TABLE,
                getDiagPNTableEntry(MODEL_CODE_VALUE_STR_EXPECTED, CAN_ARCHI_BY_MODEL_CODE));
        assertNotNull(DiagPNTableFileName);

        Assert.assertTrue(createSWPackageFromCanArchi(SW_PN_PREFIX_FCA, CAN_ARCHI_BY_MODEL_CODE));
        setInternalStateDIAG_PNL_TBL_PATH(MelcoPL.class, DiagPNTableFileName);

        String updateFile = UsbUpdateFileChecker.checkUSBUpdateFile(tempFolder.getRoot().getPath(),
                UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX);

        assertNotNull(updateFile);
    }

    @Test
    public void checkUSBUpdateFile_singleMatches_notNull_FCA() {
        checkUSBUpdateFile_singleMatches_notNull(SW_PN_PREFIX_FCA);
    }

    @Test
    public void checkUSBUpdateFile_singleMatches_notNull_STLA() {
        checkUSBUpdateFile_singleMatches_notNull(SW_PN_PREFIX_STLA);
    }

    public void checkUSBUpdateFile_moreThanOneMatches_null(String pkgPrefix) {
        Assert.assertTrue(createSWPackage(getSWPackageFileName(pkgPrefix,"Test1")));
        Assert.assertTrue(createSWPackage(getSWPackageFileName(pkgPrefix,"Test2")));
        String updateFile = UsbUpdateFileChecker.checkUSBUpdateFile(tempFolder.getRoot().getPath(),
                UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX);
        assertNull(updateFile);
    }

    @Test
    public void checkUSBUpdateFile_moreThanOneMatches_null_FCA() {
        checkUSBUpdateFile_moreThanOneMatches_null(SW_PN_PREFIX_FCA);
    }

    @Test
    public void checkUSBUpdateFile_moreThanOneMatches_null_STLA() {
        checkUSBUpdateFile_moreThanOneMatches_null(SW_PN_PREFIX_STLA);
    }

    public void checkUSBUpdateFile_moreThanOneMatches_null_DefaultModelCode(String pkgPrefix) {
        Assert.assertTrue(initModelCode(DEFAULT_MODEL_CODE_VALUE_BIN));
        Assert.assertTrue(createSWPackage(getSWPackageFileName(pkgPrefix,"Test1")));
        Assert.assertTrue(createSWPackage(getSWPackageFileName(pkgPrefix,"Test2")));
        String updateFile = UsbUpdateFileChecker.checkUSBUpdateFile(tempFolder.getRoot().getPath(),
                UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX);
        assertNull(updateFile);
    }

    @Test
    public void checkUSBUpdateFile_moreThanOneMatches_null_DefaultModelCode_FCA() {
        checkUSBUpdateFile_moreThanOneMatches_null_DefaultModelCode(SW_PN_PREFIX_FCA);
    }

    @Test
    public void checkUSBUpdateFile_moreThanOneMatches_null_DefaultModelCode_STLA() {
        checkUSBUpdateFile_moreThanOneMatches_null_DefaultModelCode(SW_PN_PREFIX_STLA);
    }

    @Test
    public void checkUSBUpdateFile_IOException_null() {
        String updateFile = UsbUpdateFileChecker.checkUSBUpdateFile("test path",
                UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX);
        assertNull(updateFile);
    }

    // Tests related from test plan
    // Ticket:CACAQ-11699
    // File: GEN2_Poka-Yoke_test_plan_RevE.xlsx
    // Sheet: "GEN2 test plan"

    private void _checkUSBUpdateFile_TestPlanImpl(String fnameDiagPNTable, String contentDiagPNTable,
                                                  String[] SWPackages, byte[] modelCodeValueBin,
                                                  boolean expectedNotNull) {
        Assert.assertTrue(initModelCode(modelCodeValueBin));

        if (fnameDiagPNTable != null) {
            String DiagPNTableFileName = createDiagPNTable(DIAG_PN_TABLE, contentDiagPNTable);
            assertNotNull(DiagPNTableFileName);
            setInternalStateDIAG_PNL_TBL_PATH(MelcoPL.class, DiagPNTableFileName);
        }

        Assert.assertTrue(createSWPackages(SWPackages));

        String updateFile = UsbUpdateFileChecker.checkUSBUpdateFile(tempFolder.getRoot().getPath(),
                UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX);

        if (expectedNotNull) {
            assertNotNull(updateFile);
        } else {
            assertNull(updateFile);
        }
    }

    private void _checkUSBUpdateFile_TestPlan(String CanArchiByCode, String[] SWPackages,
                                              boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                getDiagPNTableEntry(MODEL_CODE_VALUE_STR_EXPECTED, CanArchiByCode),
                SWPackages, MODEL_CODE_VALUE_BIN, expectedNotNull);
    }

    private void _checkUSBUpdateFile_DefModelCodeTestPlan(String CanArchiByCode, String[] SWPackages,
                                              boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                getDiagPNTableEntry(DEFAULT_MODEL_CODE_VALUE_STR_EXPECTED, CanArchiByCode),
                SWPackages, DEFAULT_MODEL_CODE_VALUE_BIN, expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanExpectedNull(String CanArchiByCode, String[] SWPackages) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, SWPackages, false);
    }

    private void _checkUSBUpdateFile_TestPlanExpectedNotNull(String CanArchiByCode, String[] SWPackages) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, SWPackages, true);
    }

    // Test Plan, row 9
    private final static String[] _getSWPackages_TestPlanRow9() {
        return new String[] {"update." + SW_PN_EXTENTION};
    }

    private void _checkUSBUpdateFile_TestPlanRow9(String CanArchiByCode) {
        _checkUSBUpdateFile_TestPlanExpectedNull(CanArchiByCode, _getSWPackages_TestPlanRow9());
    }

    private void _checkUSBUpdateFile_TestPlanRow9() {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow9(),
                false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow9_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow9(HW_AtlMi);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow9_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow9(HW_AtlHi);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow9_PNet() {
        _checkUSBUpdateFile_TestPlanRow9(HW_PNET);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow9_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow9(HW_CUSW);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow9_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow9();
    }

    // Test Plan, row 10
    private final static String[] _getSWPackages_TestPlanRow10() {
        return new String[] {SW_PN_PREFIX_FCA + "_R1L." + SW_PN_EXTENTION};
    }

    private void _checkUSBUpdateFile_TestPlanRow10(String CanArchiByCode) {
        _checkUSBUpdateFile_TestPlanExpectedNull(CanArchiByCode, _getSWPackages_TestPlanRow10());
    }

    private void _checkUSBUpdateFile_TestPlanRow10() {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow10(),
                true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow10_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow10(HW_AtlMi);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow10_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow10(HW_AtlHi);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow10_PNet() {
        _checkUSBUpdateFile_TestPlanRow10(HW_PNET);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow10_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow10(HW_CUSW);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow10_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow10();
    }

    // Test Plan, row 11
    private final static String[] _getSWPackages_TestPlanRow11() {
        return new String[] {SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION};
    }

    private void _checkUSBUpdateFile_TestPlanRow11(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode,
                _getSWPackages_TestPlanRow11(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow11(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow11(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow11_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow11(HW_AtlMi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow11_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow11(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow11_PNet() {
        _checkUSBUpdateFile_TestPlanRow11(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow11_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow11(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow11_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow11(true);
    }

    // Test Plan, row 12
    private final static String[] _getSWPackages_TestPlanRow12() {
        return new String[] {SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION};
    }

    public void _checkUSBUpdateFile_TestPlanRow12(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow12(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanCodeRow12(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow12(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow12_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow12(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow12_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow12(HW_AtlHi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow12_PNet() {
        _checkUSBUpdateFile_TestPlanRow12(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow12_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow12(HW_CUSW, false);
    }

    @Test
    public void _checkUSBUpdateFile_TestPlanRow12_DefModelCode() {
        _checkUSBUpdateFile_TestPlanCodeRow12(true);
    }

    // Test Plan, row 13
    private final static String[] _getSWPackages_TestPlanRow13() {
        return new String[] {SW_PN_PREFIX_FCA + "_R1L_PNet_00.26.00.00." + SW_PN_EXTENTION};
    }

    private void _checkUSBUpdateFile_TestPlanRow13(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow13(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow13(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow13(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow13_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow13(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow13_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow13(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow13_PNet() {
        _checkUSBUpdateFile_TestPlanRow13(HW_PNET, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow13_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow13(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow13_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow13(true);
    }

    // Test Plan, row 14
    private final static String[] _getSWPackages_TestPlanRow14() {
        return new String[] {SW_PN_PREFIX_FCA + "_R1L_CUSW_00.26.00.00." + SW_PN_EXTENTION};
    }

    private void _checkUSBUpdateFile_TestPlanRow14(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow14(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow14(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow14(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow14_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow14(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow14_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow14(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow14_PNet() {
        _checkUSBUpdateFile_TestPlanRow14(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow14_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow14(HW_CUSW, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow14_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow14(true);
    }

    // Test Plan, row 15
    private final static String[] _getSWPackages_TestPlanRow15() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow15(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow15(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow15(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow15(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow15_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow15(HW_AtlMi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow15_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow15(HW_AtlHi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow15_PNet() {
        _checkUSBUpdateFile_TestPlanRow15(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow15_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow15(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow15_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow15(false );
    }

    // Test Plan, row 16
    private final static String[] _getSWPackages_TestPlanRow16() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_PNet_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_CUSW_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow16(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode,_getSWPackages_TestPlanRow16(),expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow16(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow16(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow16_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow16(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow16_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow16(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow16_PNet() {
        _checkUSBUpdateFile_TestPlanRow16(HW_PNET, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow16_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow16(HW_CUSW, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow16_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow16(false );
    }

    // Test Plan, row 17
    private final static String[] _getSWPackages_TestPlanRow17() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_PNet_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow17(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow17(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow17(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow17(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow17_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow17(HW_AtlMi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow17_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow17(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow17_PNet() {
        _checkUSBUpdateFile_TestPlanRow17(HW_PNET, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow17_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow17(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow17_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow17(false );
    }

    // Test Plan, row 18
    private final static String[] _getSWPackages_TestPlanRow18() {
        return new String[] {
                "update." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow18(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow18(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow18(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow18(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow18_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow18(HW_AtlMi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow18_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow18(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow18_PNet() {
        _checkUSBUpdateFile_TestPlanRow18(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow18_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow18(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow18_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow18(true );
    }

    // Test Plan, row 19
    private final static String[] _getSWPackages_TestPlanRow19() {
        return new String[] {
                "update." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow19(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow19(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow19(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow19(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow19_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow19(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow19_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow19(HW_AtlHi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow19_PNet() {
        _checkUSBUpdateFile_TestPlanRow19(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow19_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow19(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow19_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow19(true );
    }

    // Test Plan, row 20
    private final static String[] _getSWPackages_TestPlanRow20() {
        return new String[] {
                "update." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.27.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow20(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow20(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow20(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow20(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow20_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow20(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow20_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow20(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow20_PNet() {
        _checkUSBUpdateFile_TestPlanRow20(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow20_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow20(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow20_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow20(false );
    }

    // Test Plan, row 21
    private final static String[] _getSWPackages_TestPlanRow21() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.27.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow21(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode,_getSWPackages_TestPlanRow21(),expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow21(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow21(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow21_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow21(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow21_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow21(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow21_PNet() {
        _checkUSBUpdateFile_TestPlanRow21(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow21_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow21(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow21_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow21(false );
    }


    // Test Plan, row 22
    private final static String[] _getSWPackages_TestPlanRow22() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_PNet_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_Pnet_00.27.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow22(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow22(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow22(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow22(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow22_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow22(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow22_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow22(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow22_PNet() {
        _checkUSBUpdateFile_TestPlanRow22(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow22_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow22(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow22_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow22(false );
    }

    // Test Plan, row 23
    private final static String[] _getSWPackages_TestPlanRow23() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_CUSW_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_CUSW_00.27.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow23(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow23(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow23(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow23(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow23_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow23(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow23_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow23(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow23_PNet() {
        _checkUSBUpdateFile_TestPlanRow23(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow23_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow23(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow23_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow23(false );
    }

    // Test Plan, row 24
    private final static String[] _getSWPackages_TestPlanRow24() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.27.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow24(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode,_getSWPackages_TestPlanRow24(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow24(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow24(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow24_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow24(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow24_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow24(HW_AtlHi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow24_PNet() {
        _checkUSBUpdateFile_TestPlanRow24(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow24_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow24(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow24_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow24(false );
    }

    // Test Plan, row 25
    private final static String[] _getSWPackages_TestPlanRow25() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.27.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.27.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow25(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow25(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow25(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow25(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow25_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow25(HW_AtlMi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow25_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow25(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow25_PNet() {
        _checkUSBUpdateFile_TestPlanRow25(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow25_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow25(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow25_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow25(false );
    }

    // Test Plan, row 26
    private final static String[] _getSWPackages_TestPlanRow26() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_CUSW_00.27.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_PNet_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_Pnet_00.27.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow26(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow26(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow26(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow26(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow26_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow26(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow26_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow26(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow26_PNet() {
        _checkUSBUpdateFile_TestPlanRow26(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow26_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow26(HW_CUSW, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow26_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow26(false );
    }

    // Test Plan, row 27
    private final static String[] _getSWPackages_TestPlanRow27() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_CUSW_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_CUSW_00.27.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow27(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow27(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow27(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow27(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow27_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow27(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow27_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow27(HW_AtlHi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow27_PNet() {
        _checkUSBUpdateFile_TestPlanRow27(HW_PNET, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow27_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow27(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow27_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow27(false );
    }

    // Test Plan, row 28
    private final static String[] _getSWPackages_TestPlanRow28() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_PNet_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.27.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow28(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow28(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow28(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow28(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow28_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow28(HW_AtlMi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow28_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow28(HW_AtlHi, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow28_PNet() {
        _checkUSBUpdateFile_TestPlanRow28(HW_PNET, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow28_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow28(HW_CUSW, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow28_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow28(false );
    }

    // Test Plan, row 29
    private final static String[] _getSWPackages_TestPlanRow29() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_PNet_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_CUSW_00.27.00.00." + SW_PN_EXTENTION
        };
    }

    private void _checkUSBUpdateFile_TestPlanRow29(String CanArchiByCode, boolean expectedNotNull) {
        _checkUSBUpdateFile_TestPlan(CanArchiByCode, _getSWPackages_TestPlanRow29(), expectedNotNull);
    }

    private void _checkUSBUpdateFile_TestPlanRow29(boolean expectedNotNull) {
        _checkUSBUpdateFile_DefModelCodeTestPlan("", _getSWPackages_TestPlanRow29(),
                expectedNotNull);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow29_AtlMi() {
        _checkUSBUpdateFile_TestPlanRow29(HW_AtlMi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow29_AtlHi() {
        _checkUSBUpdateFile_TestPlanRow29(HW_AtlHi, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow29_PNet() {
        _checkUSBUpdateFile_TestPlanRow29(HW_PNET, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow29_AtlCUSW() {
        _checkUSBUpdateFile_TestPlanRow29(HW_CUSW, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow29_DefModelCode() {
        _checkUSBUpdateFile_TestPlanRow29(false );
    }

    // Test Plan, row 30
    private final static String[] _getSWPackages_TestPlanRow30() {
        return new String[] {
        };
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow30_DIAG_PN_TABLE_CSV_isMissing_NoUpdateFiles() {
        _checkUSBUpdateFile_TestPlanImpl(null,null,
                _getSWPackages_TestPlanRow30(), MODEL_CODE_VALUE_BIN, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow30_DIAG_PN_TABLE_CSV_isMissing_NoUpdateFiles_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(null,null,
                _getSWPackages_TestPlanRow30(), DEFAULT_MODEL_CODE_VALUE_BIN, false);
    }

    // Test Plan, row 31
    private final static String[] _getSWPackages_TestPlanRow31() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L." + SW_PN_EXTENTION,
        };
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow31_DIAG_PN_TABLE_CSV_isMissing_OneUpdateFile() {
        _checkUSBUpdateFile_TestPlanImpl(null,null,
                _getSWPackages_TestPlanRow31(), MODEL_CODE_VALUE_BIN, true);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow31_DIAG_PN_TABLE_CSV_isMissing_OneUpdateFile_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(null,null,
                _getSWPackages_TestPlanRow31(), DEFAULT_MODEL_CODE_VALUE_BIN, true);
    }

    // Test Plan, row 32
    private final static String[] _getSWPackages_TestPlanRow32() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow32_DIAG_PN_TABLE_CSV_isMissing_TwoUpdateFiles() {
        _checkUSBUpdateFile_TestPlanImpl(null,null,
                _getSWPackages_TestPlanRow32(), MODEL_CODE_VALUE_BIN, false);
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow32_DIAG_PN_TABLE_CSV_isMissing_TwoUpdateFiles_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(null,null,
                _getSWPackages_TestPlanRow32(), DEFAULT_MODEL_CODE_VALUE_BIN, false);
    }

    // Test Plan, row 33
    private final static String[] _getSWPackages_TestPlanRow33() {
        return new String[] {
        };
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow33_DIAG_PN_TABLE_CSV_isEmpty_NoUpdateFiles() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,null,
                _getSWPackages_TestPlanRow33(), MODEL_CODE_VALUE_BIN, false);
    }

    public void checkUSBUpdateFile_TestPlanRow33_DIAG_PN_TABLE_CSV_isEmpty_NoUpdateFiles_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,null,
                _getSWPackages_TestPlanRow33(), DEFAULT_MODEL_CODE_VALUE_BIN, false);
    }

    // Test Plan, row 34
    private final static String[] _getSWPackages_TestPlanRow34() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L." + SW_PN_EXTENTION
        };
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow34_DIAG_PN_TABLE_CSV_isEmpty_OneUpdateFile() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,null,
                _getSWPackages_TestPlanRow34(), MODEL_CODE_VALUE_BIN, true);
    }

    public void checkUSBUpdateFile_TestPlanRow34_DIAG_PN_TABLE_CSV_isEmpty_OneUpdateFile_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,null,
                _getSWPackages_TestPlanRow34(), DEFAULT_MODEL_CODE_VALUE_BIN, true);
    }

    // Test Plan, row 35
    private final static String[] _getSWPackages_TestPlanRow35() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow35_DIAG_PN_TABLE_CSV_isEmpty_TwoUpdateFiles() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,null,
                _getSWPackages_TestPlanRow35(), MODEL_CODE_VALUE_BIN, false);
    }

    public void checkUSBUpdateFile_TestPlanRow35_DIAG_PN_TABLE_CSV_isEmpty_TwoUpdateFiles_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,null,
                _getSWPackages_TestPlanRow35(), DEFAULT_MODEL_CODE_VALUE_BIN, false);
    }

    // Test Plan, row 36
    private final static String[] _getSWPackages_TestPlanRow36() {
        return new String[] {
        };
    }

    private final static String _getContentDiagPNTable_TestPlanRow36() {
        return "MODEL_CODE,Codep_ECU_PN,Codep_SW_PN,EBOM_ECU_PN,EBOM_SW_PN,CAN_ARCHI";
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow36_DIAG_PN_TABLE_CSV_containsHeaderOnly_NoUpdateFiles() {

        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow36(),
                _getSWPackages_TestPlanRow36(), MODEL_CODE_VALUE_BIN, false);
    }

    public void checkUSBUpdateFile_TestPlanRow36_DIAG_PN_TABLE_CSV_containsHeaderOnly_NoUpdateFiles_DefModelCode() {

        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow36(),
                _getSWPackages_TestPlanRow36(), DEFAULT_MODEL_CODE_VALUE_BIN, false);
    }

    // Test Plan, row 37
    private final static String[] _getSWPackages_TestPlanRow37() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L." + SW_PN_EXTENTION
        };
    }

    private final static String _getContentDiagPNTable_TestPlanRow37() {
        return "MODEL_CODE,Codep_ECU_PN,Codep_SW_PN,EBOM_ECU_PN,EBOM_SW_PN,CAN_ARCHI";
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow37_DIAG_PN_TABLE_CSV_containsHeaderOnly_OneUpdateFile() {

        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow37(),
                _getSWPackages_TestPlanRow37(), MODEL_CODE_VALUE_BIN, true);
    }

    public void checkUSBUpdateFile_TestPlanRow37_DIAG_PN_TABLE_CSV_containsHeaderOnly_OneUpdateFile_DefModelCode() {

        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow37(),
                _getSWPackages_TestPlanRow37(), DEFAULT_MODEL_CODE_VALUE_BIN, true);
    }

    // Test Plan, row 38
    private final static String[] _getSWPackages_TestPlanRow38() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    private final static String _getContentDiagPNTable_TestPlanRow38() {
        return "MODEL_CODE,Codep_ECU_PN,Codep_SW_PN,EBOM_ECU_PN,EBOM_SW_PN,CAN_ARCHI";
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow38_DIAG_PN_TABLE_CSV_containsHeaderOnly_OneUpdateFile() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow38(),
                _getSWPackages_TestPlanRow38(), MODEL_CODE_VALUE_BIN, false);
    }

    public void checkUSBUpdateFile_TestPlanRow38_DIAG_PN_TABLE_CSV_containsHeaderOnly_OneUpdateFile_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow38(),
                _getSWPackages_TestPlanRow38(), DEFAULT_MODEL_CODE_VALUE_BIN, false);
    }

    // Test Plan, row 39
    private final static String[] _getSWPackages_TestPlanRow39() {
        return new String[] {
        };
    }

    private final static String _getContentDiagPNTable_TestPlanRow39() {
        // DIAG_PN_TABLE.CSV contain header and DEFAULT entries only
        return "MODEL_CODE,Codep_ECU_PN,Codep_SW_PN,EBOM_ECU_PN,EBOM_SW_PN,CAN_ARCHI" +
                "\r\n" +
                "DEFAULT,,52184943,,,Unknown";
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow39_DIAG_PN_TABLE_CSV_containsDefaultOnly_NoUpdateFiles() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow39(),
                _getSWPackages_TestPlanRow39(), MODEL_CODE_VALUE_BIN, false);
    }

    public void checkUSBUpdateFile_TestPlanRow39_DIAG_PN_TABLE_CSV_containsDefaultOnly_NoUpdateFiles_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow39(),
                _getSWPackages_TestPlanRow39(), MODEL_CODE_VALUE_BIN, false);
    }

    // Test Plan, row 40
    private final static String[] _getSWPackages_TestPlanRow40() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L." + SW_PN_EXTENTION
        };
    }

    private final static String _getContentDiagPNTable_TestPlanRow40() {
        // DIAG_PN_TABLE.CSV contain header and DEFAULT entries only
        return "MODEL_CODE,Codep_ECU_PN,Codep_SW_PN,EBOM_ECU_PN,EBOM_SW_PN,CAN_ARCHI" +
                "\r\n" +
                "DEFAULT,,52184943,,,Unknown";
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow40_DIAG_PN_TABLE_CSV_containsDefaultOnly_OneUpdateFile() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow40(),
                _getSWPackages_TestPlanRow40(), MODEL_CODE_VALUE_BIN, true);
    }

    public void checkUSBUpdateFile_TestPlanRow40_DIAG_PN_TABLE_CSV_containsDefaultOnly_OneUpdateFile_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow40(),
                _getSWPackages_TestPlanRow40(), DEFAULT_MODEL_CODE_VALUE_BIN, true);
    }

    // Test Plan, row 41
    private final static String[] _getSWPackages_TestPlanRow41() {
        return new String[] {
                SW_PN_PREFIX_FCA + "_R1L_AtlMi_00.26.00.00." + SW_PN_EXTENTION,
                SW_PN_PREFIX_FCA + "_R1L_AtlHi_00.26.00.00." + SW_PN_EXTENTION
        };
    }

    private final static String _getContentDiagPNTable_TestPlanRow41() {
        // DIAG_PN_TABLE.CSV contain header and DEFAULT entries only
        return "MODEL_CODE,Codep_ECU_PN,Codep_SW_PN,EBOM_ECU_PN,EBOM_SW_PN,CAN_ARCHI" +
                "\r\n" +
                "DEFAULT,,52184943,,,Unknown";
    }

    @Test
    public void checkUSBUpdateFile_TestPlanRow41_DIAG_PN_TABLE_CSV_containsDefaultOnly_TwoUpdateFiles() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow41(),
                _getSWPackages_TestPlanRow41(), MODEL_CODE_VALUE_BIN, false);
    }

    public void checkUSBUpdateFile_TestPlanRow41_DIAG_PN_TABLE_CSV_containsDefaultOnly_TwoUpdateFiles_DefModelCode() {
        _checkUSBUpdateFile_TestPlanImpl(DIAG_PN_TABLE,
                _getContentDiagPNTable_TestPlanRow41(),
                _getSWPackages_TestPlanRow41(), DEFAULT_MODEL_CODE_VALUE_BIN, false);
    }
}