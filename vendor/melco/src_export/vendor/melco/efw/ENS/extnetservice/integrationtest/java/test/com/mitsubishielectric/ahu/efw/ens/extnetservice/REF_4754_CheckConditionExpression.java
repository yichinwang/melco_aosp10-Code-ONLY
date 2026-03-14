/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import android.os.SystemProperties;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironment;
import com.mitsubishielectric.ahu.efw.ens.environment.ExtSrvManagerMock;
import com.mitsubishielectric.ahu.efw.ens.environment.VehicleConfigManagerMock;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginsHelper;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigReaderImpl;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtSrvManager.class, SystemProperties.class})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
public class REF_4754_CheckConditionExpression extends EnsEnvironment {

    private static final String CONFIG_PATH = "integrationtest/res/xml/ref_4754_test_config.xml";
    private static final String PRODUCT_ENABLED_PROPERTY = "ro.vendor.build.product";

    @Mock private ExtNetworkControllerManager mControllerManager;

    @Mock private VehicleConfigReaderImpl mVehicleConfigReader;

    private IReader mPluginConfig;

    private VehicleConfigManager mVehicleConfigManager;

    @Before
    public void setUp() {
        super.before();
        PowerMockito.mockStatic(SystemProperties.class);
        when(SystemProperties.get(PRODUCT_ENABLED_PROPERTY)).thenReturn("true");
        mVehicleConfigManager = getMock(VehicleConfigManagerMock.class).getInstance();
        ExtSrvManager extSrvManager = getMock(ExtSrvManagerMock.class).getInstance();
        extSrvManager.addService(Const.VEHICLE_CONFIG_READER_SERVICE, mVehicleConfigReader);
        mPluginConfig = new Reader(CONFIG_PATH);
    }

    @Test
    @DiagramReference("REF-4756")
    public void testCheckConditionExpression() {
        PluginsHelper helper = new PluginsHelper(mControllerManager);
        doAnswer(
                        invocation -> {
                            VCString vcString = invocation.getArgument(1);
                            vcString.value = "Compass";
                            return Error.ERR_SUCCESS;
                        })
                .when(mVehicleConfigManager)
                .getString(eq("VEHICLE_MODEL"), any(VCString.class));
        doAnswer(
                        invocation -> {
                            VCByte vcByte = invocation.getArgument(1);
                            vcByte.value = 1;
                            return Error.ERR_SUCCESS;
                        })
                .when(mVehicleConfigManager)
                .getByte(eq("PROXI_CAN_NODE_35"), any(VCByte.class));

        List<Entity> entities = helper.getEntities(mPluginConfig, null);
        assertFalse(entities.isEmpty());
        assertEquals(3, entities.size());
        assertFalse(entities.stream().anyMatch(e -> "usb_link".equals(e.getName())));
        assertTrue(entities.stream().anyMatch(e -> "tbm_link".equals(e.getName())));
        assertTrue(entities.stream().anyMatch(e -> "tbm_pathnode".equals(e.getName())));
        assertTrue(entities.stream().anyMatch(e -> "tbm_path".equals(e.getName())));
    }
}
