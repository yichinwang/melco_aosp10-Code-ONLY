/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    ExtSrvManager.class,
    VehicleConfigManager.class,
    VCString.class,
    SerialNumber.class
})
public class SerialNumberUnitTest {
    SerialNumber mSerialNumber;
    @Mock ExtSrvManager mExtSrvManager;
    @Mock VehicleConfigManager mVehicleConfigManager;
    @Mock VCString mVCString;
    @Mock IBinder mIBinder;

    @Before
    public void init() {}

    @Test
    public void getSerialNumber() throws Exception {
        mockStatic(ExtSrvManager.class);
        mockStatic(VehicleConfigManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(mIBinder);
        mSerialNumber = new SerialNumber();
        String test = "test";
        whenNew(VCString.class).withNoArguments().thenReturn(mVCString);
        mVCString.value = test;
        assertEquals(test, mSerialNumber.getSerialNumber());
    }

    @Test
    public void getSerialNumberErrFailed() throws Exception {
        mockStatic(ExtSrvManager.class);
        mockStatic(VehicleConfigManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(mIBinder);
        mSerialNumber = new SerialNumber();
        whenNew(VCString.class).withNoArguments().thenReturn(mVCString);
        when(mVehicleConfigManager.getString("ECUSERIALNUMBER", mVCString))
                .thenReturn(Error.ERR_FAILED);
        assertEquals("", mSerialNumber.getSerialNumber());
    }

    @Test
    public void getSerialNumberConfigReaderNull() throws Exception {
        mockStatic(ExtSrvManager.class);
        mockStatic(VehicleConfigManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(null);
        mSerialNumber = new SerialNumber();
        whenNew(VCString.class).withNoArguments().thenReturn(mVCString);
        when(mVehicleConfigManager.getString("ECUSERIALNUMBER", mVCString))
                .thenReturn(Error.ERR_FAILED);
        assertEquals("", mSerialNumber.getSerialNumber());
    }

    @Test
    public void getSerialNumberNotConnectedToESM() {
        mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(null);
        mSerialNumber = new SerialNumber();
        assertEquals("", mSerialNumber.getSerialNumber());
    }

    @Test
    public void getSubjectName() throws Exception {
        mockStatic(ExtSrvManager.class);
        mockStatic(VehicleConfigManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(mIBinder);
        String serialNumber = "TF2461779601350";
        whenNew(VCString.class).withNoArguments().thenReturn(mVCString);
        mVCString.value = serialNumber;
        mSerialNumber = new SerialNumber();
        assertEquals("C=JP, O=FCA NV, CN=TF2461779601350", mSerialNumber.getSubjectName());
    }

    @Test
    public void getSubjectNameCountryNameNull() throws Exception {
        mockStatic(ExtSrvManager.class);
        mockStatic(VehicleConfigManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(mIBinder);
        String serialNumber = "TF2461779S01350";
        whenNew(VCString.class).withNoArguments().thenReturn(mVCString);
        mVCString.value = serialNumber;
        mSerialNumber = new SerialNumber();
        assertEquals("", mSerialNumber.getSubjectName());
    }
}
