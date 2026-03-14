/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import android.content.Context;
import android.content.Intent;
import android.os.FileUtils;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.io.IOException;

import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.SW_PN_EXTENTION;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class MelcoPLModelCodeTestHelper extends MelcoPLTestHelper {

    @Mock
    protected Intent mockIntent;
    @Mock
    protected Context mockContext;
    @Mock
    protected ExtSrvManager mockExtSrvManager;
    @Mock
    protected VehicleConfigManager mockVehicleConfigManager;

    //private String diagPNTableFile = null;

    @Rule
    protected TemporaryFolder tempFolder = new TemporaryFolder();

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
    }

    protected String getDiagPNTableEntry(String ModelCodeValue, String CanArchi) {
        return ModelCodeValue + ",,,,," + CanArchi;
    }

    protected String getSWPackageFileName(String pkgPrefix, String name) {
        return pkgPrefix + "_R1L_" + name + "." + SW_PN_EXTENTION;
    }

    protected String getSWPackageFileNameFromCanArchi(String pkgPrefix, String CanArchi) {
        return getSWPackageFileName(pkgPrefix, CanArchi + "_Test");
    }

    protected final static String DIAG_PN_TABLE = "DIAG_PN_TABLE.CSV";

    protected void setInternalStateDIAG_PNL_TBL_PATH(Object cls, String diagPNTableFile) {
        final String DIAG_PNL_TBL_PATH = "DIAG_PNL_TBL_PATH";
        Whitebox.setInternalState(cls, DIAG_PNL_TBL_PATH, diagPNTableFile);
    }

    protected boolean initModelCode(byte[] ModelCodeValueBin) {
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mockExtSrvManager);
        when(mockExtSrvManager.getService(anyString())).thenReturn(mock(IBinder.class));
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(mockVehicleConfigManager);
        MelcoPL.initVCManager(mockIntent, mockContext);

        when(mockVehicleConfigManager.getValueSizeInBytes(anyString(), any()))
                .thenAnswer(getVCIntAnswer(ModelCodeValueBin.length)).
                thenReturn(Error.ERR_SUCCESS);
        when(mockVehicleConfigManager.getByteArray(anyString(), any()))
                .thenAnswer(getVCByteArrayAnswer(ModelCodeValueBin))
                .thenReturn(Error.ERR_SUCCESS);
        return true;
    }

    protected String createDiagPNTable(String fileName, String DiagPNTableContent) {
        if (fileName != null) {
            try {
                File DiagPNTableFile = tempFolder.newFile(fileName);
                if (DiagPNTableContent != null) {
                    FileUtils.stringToFile(DiagPNTableFile, DiagPNTableContent);
                }
                return DiagPNTableFile.getAbsolutePath();
            } catch (IOException e) {
                return null;
            }
        }
        return null;
    }

    protected boolean createSWPackageFromCanArchi(String pkgPrefix, String CanArchi) {
        return createSWPackages(new String[] { getSWPackageFileNameFromCanArchi(pkgPrefix, CanArchi) });
    }

    protected boolean createSWPackage(String fileName) {
        return createSWPackages(new String[] { fileName });
    }

    protected boolean createSWPackages(String[] swPackageFileNames) {
        try {
            if (swPackageFileNames != null) {
                for (String swPackageFileName : swPackageFileNames) {
                    tempFolder.newFile(swPackageFileName);
                }
                return true;
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }
}
