/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest(VehicleConfigManager.class)
public class VehicleConfigManagerAdapterTest {
    private final String GEAR_BOX_TYPE = "GEAR_BOX_TYPE";

    @Mock private VehicleConfigManager mVehicleConfigMock;

    private VehicleConfigManagerAdapter mUutVehicleConfigAdapter;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mUutVehicleConfigAdapter = new VehicleConfigManagerAdapter(mVehicleConfigMock);
    }

    @Test
    //  Designate return value
    public void getIntReturnValue() {
        int testValue;
        //  Return Const.MTX (1)
        doAnswer(
                        new Answer() {
                            public Object answer(InvocationOnMock invocation) {
                                Object[] args = invocation.getArguments();
                                ((VCInt) args[1]).value = Const.GEARBOX_MTX;
                                return null;
                            }
                        })
                .when(mVehicleConfigMock)
                .getInt(eq(GEAR_BOX_TYPE), any(VCInt.class));

        //  GEAR_BOX_TYPE its a key String (map)
        testValue = mUutVehicleConfigAdapter.getInt(GEAR_BOX_TYPE);
        Assert.assertEquals(Const.GEARBOX_MTX, testValue);

        //  Return Const.ATX (4)
        doAnswer(
                        new Answer() {
                            public Object answer(InvocationOnMock invocation) {
                                Object[] args = invocation.getArguments();
                                ((VCInt) args[1]).value = Const.GEARBOX_ATX;
                                return null;
                            }
                        })
                .when(mVehicleConfigMock)
                .getInt(eq(GEAR_BOX_TYPE), any(VCInt.class));

        //  GEAR_BOX_TYPE its a key String (map)
        testValue = mUutVehicleConfigAdapter.getInt(GEAR_BOX_TYPE);
        Assert.assertEquals(Const.GEARBOX_ATX, testValue);
    }

    @Test(expected = VehicleConfigManagerException.class)
    // Designate throw exception
    public void getIntThrowException() {
        // Return error code (C++ style)
        when(mVehicleConfigMock.getInt(any(String.class), any(VCInt.class)))
                .thenReturn(VehicleConfigManager.ERR_FAILED);

        // Throw exception
        //  GEAR_BOX_TYPE its a key String (map)
        mUutVehicleConfigAdapter.getInt(GEAR_BOX_TYPE);
    }

    @Test
    //  Designate return value
    public void getByteReturnValue() {
        int testValue;
        //  Return Const.MTX (1)
        doAnswer(
                        new Answer() {
                            public Object answer(InvocationOnMock invocation) {
                                Object[] args = invocation.getArguments();
                                ((VCByte) args[1]).value = Const.GEARBOX_MTX;
                                return null;
                            }
                        })
                .when(mVehicleConfigMock)
                .getByte(eq(GEAR_BOX_TYPE), any(VCByte.class));

        //  GEAR_BOX_TYPE its a key String (map)
        testValue = mUutVehicleConfigAdapter.getByte(GEAR_BOX_TYPE);
        Assert.assertEquals(Const.GEARBOX_MTX, testValue);

        //  Return Const.ATX (4)
        doAnswer(
                        new Answer() {
                            public Object answer(InvocationOnMock invocation) {
                                Object[] args = invocation.getArguments();
                                ((VCByte) args[1]).value = Const.GEARBOX_ATX;
                                return null;
                            }
                        })
                .when(mVehicleConfigMock)
                .getByte(eq(GEAR_BOX_TYPE), any(VCByte.class));

        //  GEAR_BOX_TYPE its a key String (map)
        testValue = mUutVehicleConfigAdapter.getByte(GEAR_BOX_TYPE);
        Assert.assertEquals(Const.GEARBOX_ATX, testValue);
    }

    @Test(expected = VehicleConfigManagerException.class)
    // Designate throw exception
    public void getByteThrowException() {
        // Return error code (C++ style)
        when(mVehicleConfigMock.getByte(any(String.class), any(VCByte.class)))
                .thenReturn(VehicleConfigManager.ERR_FAILED);

        // Throw exception
        //  GEAR_BOX_TYPE its a key String (map)
        mUutVehicleConfigAdapter.getByte(GEAR_BOX_TYPE);
    }
}
