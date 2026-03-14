/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentExt;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtnetdClient.class, ExtNetworkService.class})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
public class REF_4605_XmlNetworkConfigurationTest extends EnsEnvironmentExt {

    @Before
    public void setUp() throws Exception {
        setNativeConfigPath("integrationtest/res/xml/ref_4605_test_config.xml");
        init();
        startService();
    }

    // Change network availability via PathNode element, requirement REF-4605
    @Test
    public void testSetAvailablePathNode() {
        ParcelUuid uuid = getEntityByName("epms_eth_pathnode").getId();

        when(mExtnetdClient.getNetworkInterfaces())
                .thenReturn(Collections.singletonMap("usb0", true));

        PluginCallback callback = new PluginCallback();
        doAnswer(
                        invocation -> {
                            IResultCallback cb = invocation.getArgument(2);
                            cb.onFinish(ResultCode.RC_OK.getCode(), "test");
                            return null;
                        })
                .when(mExtnetdClient)
                .setInterfaceStatus(eq("usb0"), eq(false), any());

        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();
        Entity entity = ExtNetworkManager.getInstance().getEntity(uuid);
        assertNotNull(entity);
        assertTrue(entity.isAvailable());
        manager.setAvailable(uuid, false, callback);

        assertEquals(callback.getResultCode(), ResultCode.RC_OK.getCode());
        assertFalse(getEntityByName("eth_path").isAvailable());
        assertFalse(getEntityByName("epms_eth_pathnode").isAvailable());
    }

    Entity getEntityByName(String name) {
        List<Entity> entities =
                ExtNetworkManager.getInstance().getEntitiesByQuery(new EntityQuery().eqName(name));

        assertFalse(entities.isEmpty());
        return entities.get(0);
    }
}
