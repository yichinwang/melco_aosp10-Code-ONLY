/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.os.SystemProperties;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigReaderImpl;
import java.lang.reflect.Field;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(SystemProperties.class)
public class VehicleInformationProviderTest {

    private static final String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
    private static final String VEHICLE_MODEL_KEY = "VEHICLE_MODEL";
    private static final String CAN_NODE_35 = "PROXI_CAN_NODE_35";
    private static final String CAN_NODE_PNET_TBM = "PNET_PROXI_TBM_SECOND_GENERATION";
    private static final String TBM_PRESENCE_KEY_PNET_RU = "PNET_PROXI_TBM";
    private static final String TBM_GEN1_DEF = "TBM_Present";
    private static final String TBM_GEN2_DEF = "TBM_Second_Generation";
    private static final String TBM_GEN2_DEF_RU = "NetCfg_TBM";

    private VehicleInformationProvider mInformationProvider;

    @Test
    public void testNullBinder() throws Exception {
        ExtSrvManager.setReturnNull(true);
        resetSingleton();
        assertEquals("invalid", VehicleInformationProvider.getInstance().getCurrentCarline());
        assertFalse(VehicleInformationProvider.getInstance().hasTcu(TBM_GEN1_DEF));
        ExtSrvManager.setReturnNull(false);
        resetSingleton();
    }

    @Test
    public void testGetCurrentCarlineSuccessful() {
        VehicleConfigManager.setReaderBinder(new MockSucceedConfigReader());
        assertEquals("r1l_mx", mInformationProvider.getCurrentCarline());
        // get again, from cache
        assertEquals("r1l_mx", mInformationProvider.getCurrentCarline());
    }

    @Test
    public void testGetCurrentCarlineFailedToGetProxiData() {
        VehicleConfigManager.setReaderBinder(new MockFailedConfigReader());
        assertEquals("invalid", mInformationProvider.getCurrentCarline());
    }

    @Test
    public void testHasTcuFalse() {
        VehicleConfigManager.setReaderBinder(new MockSucceedConfigReader());

        assertFalse(mInformationProvider.hasTcu("SomeUnknownTbmVersion"));
        assertFalse(mInformationProvider.hasTcu(TBM_GEN1_DEF));
    }

    @Test
    public void testHasTcuSecondGenerationSuccess() {
        MockSucceedConfigReader reader = new MockSucceedConfigReader();
        reader.setTbmPresent(true);
        VehicleConfigManager.setReaderBinder(reader);

        reader.setModelString("DT");
        assertTrue(mInformationProvider.hasTcu(TBM_GEN2_DEF));
    }

    @Test
    public void testHasTcuSecondGenerationFailed() {
        MockSucceedConfigReader reader = new MockSucceedConfigReader();
        reader.setTbmPresent(true);
        VehicleConfigManager.setReaderBinder(reader);
        assertFalse(mInformationProvider.hasTcu(TBM_GEN2_DEF));
    }

    @Test
    public void testHasTcuPacificaSuccess() {
        MockSucceedConfigReader reader = new MockSucceedConfigReader();
        reader.setTbmPresent(true);
        VehicleConfigManager.setReaderBinder(reader);

        reader.setModelString("RU");
        assertTrue(mInformationProvider.hasTcu(TBM_GEN2_DEF_RU));
    }

    @Test
    public void testHasTcuCacheTrue() {
        MockSucceedConfigReader reader = new MockSucceedConfigReader();
        reader.setTbmPresent(true);
        VehicleConfigManager.setReaderBinder(reader);

        assertFalse(mInformationProvider.hasTcu("SomeUnknownTbmVersion"));
        assertTrue(mInformationProvider.hasTcu(TBM_GEN1_DEF));
        assertTrue(mInformationProvider.hasTcu(TBM_GEN1_DEF));
    }

    @Test
    public void testHasTcuFail() {
        MockSucceedConfigReader reader = spy(new MockSucceedConfigReader());
        reader.setTbmPresent(true);
        when(reader.getByte(eq(CAN_NODE_35), any())).thenReturn(-1);
        VehicleConfigManager.setReaderBinder(reader);

        assertFalse(mInformationProvider.hasTcu(TBM_GEN1_DEF));
    }

    @Test
    public void testIsProductEnabled() {
        when(SystemProperties.get(anyString())).thenReturn("true");
        assertTrue(mInformationProvider.isProductEnabled());

        when(SystemProperties.get(anyString())).thenReturn("false");
        assertFalse(mInformationProvider.isProductEnabled());

        when(SystemProperties.get(anyString())).thenReturn("randomValue");
        assertFalse(mInformationProvider.isProductEnabled());
    }

    @Before
    public void setUp() throws Exception {
        resetSingleton();
        mInformationProvider = VehicleInformationProvider.getInstance();
        PowerMockito.mockStatic(SystemProperties.class);
    }

    private void resetSingleton() throws Exception {
        Field instance =
                VehicleInformationProvider.class.getDeclaredField("sVehicleInformationProvider");
        instance.setAccessible(true);
        instance.set(null, null);
    }

    private static class MockFailedConfigReader extends VehicleConfigReaderImpl {
        @Override
        public int getByte(String s, VCByte vcByte) {
            vcByte.value = 0;
            return -1;
        }

        @Override
        public int getString(String s, VCString vcString) {
            int result = -1;
            vcString.value = "";
            return result;
        }
    }

    private static class MockSucceedConfigReader extends VehicleConfigReaderImpl {
        private boolean mTbmPresent = false;
        private String mModelString = "Compass";

        @Override
        public int getByte(String s, VCByte vcByte) {
            int result = -1;
            if (VEHICLE_LINE_CONFIGURATION.equals(s)) {
                vcByte.value = 105;
                result = Error.ERR_SUCCESS;
            } else if (CAN_NODE_35.equals(s)
                    || CAN_NODE_PNET_TBM.equals(s)
                    || TBM_PRESENCE_KEY_PNET_RU.equals(s)) {
                vcByte.value = (byte) (mTbmPresent ? 1 : 0);
                result = Error.ERR_SUCCESS;
            }
            return result;
        }

        @Override
        public int getString(String s, VCString vcString) {
            int result = -1;
            if (VEHICLE_MODEL_KEY.equals(s)) {
                vcString.value = mModelString;
                result = Error.ERR_SUCCESS;
            }
            return result;
        }

        public void setTbmPresent(boolean present) {
            mTbmPresent = present;
        }

        public void setModelString(String model) {
            mModelString = model;
        }
    }
}
