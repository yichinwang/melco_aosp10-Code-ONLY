/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.DNS_SERVERS;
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
public class REF_4611_ExtNetController_WithoutRequestSettersTest extends EnsEnvironmentExt {
    @Before
    public void setUp() throws Exception {
        setNativeConfigPath("integrationtest/res/xml/ref_4605_test_config.xml");
        init();
        startService();

        when(mExtnetdClient.getNetworkInterfaces())
                .thenReturn(Collections.singletonMap("usb0", true));

        doAnswer(
                        invocation -> {
                            IResultCallback cb = invocation.getArgument(2);
                            cb.onFinish(ResultCode.RC_OK.getCode(), "test");
                            return null;
                        })
                .when(mExtnetdClient)
                .setInterfaceStatus(eq("usb0"), eq(false), any());
    }

    @Test
    public void testSetAvailableWithoutRequest() {
        ParcelUuid uuid = getEntityByName("epms_eth_pathnode").getId();

        PluginCallback callback = new PluginCallback();
        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();
        Entity entity = ExtNetworkManager.getInstance().getEntity(uuid);
        assertNotNull(entity);
        assertTrue(entity.isAvailable());

        manager.setAvailable(uuid, false, callback);
        assertEquals(callback.getResultCode(), ResultCode.RC_OK.getCode());
        assertFalse(getEntityByName("epms_eth_pathnode").isAvailable());
        assertFalse(entity.isAvailable());

        manager.setAvailableWithoutRequest(uuid, true);
        assertTrue(entity.isAvailable());
        assertTrue(getEntityByName("epms_eth_pathnode").isAvailable());

        String value = getEntityByName("eth_path").getExtraData(DNS_SERVERS);
        assertEquals("192.168.44.1", value);
        manager.setExtraDataWithoutRequest(uuid, DNS_SERVERS, "10.0.0.1");
    }

    @Test
    public void setExtraDataWithoutRequest() {
        ParcelUuid uuid = getEntityByName("eth_path").getId();

        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();
        Entity entity = ExtNetworkManager.getInstance().getEntity(uuid);
        assertNotNull(entity);

        String value = entity.getExtraData(DNS_SERVERS);
        assertEquals("192.168.44.1", value);

        manager.setExtraDataWithoutRequest(uuid, DNS_SERVERS, "10.0.0.1");
        value = getEntityByName("eth_path").getExtraData(DNS_SERVERS);
        assertEquals("10.0.0.1", value);
    }

    @Test
    public void testSetFlagWithoutRequest() {
        final String flag_name = "custom_flag";
        EntityQuery query = new EntityQuery().hasFlag(flag_name);
        List<Entity> entities = ExtNetworkManager.getInstance().getEntitiesByQuery(query);
        assertEquals(0, entities.size());

        ParcelUuid uuid = getEntityByName("eth_path").getId();
        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();
        manager.setFlagWithoutRequest(uuid, flag_name, true);

        entities = ExtNetworkManager.getInstance().getEntitiesByQuery(query);
        assertEquals(1, entities.size());
        assertEquals("eth_path", entities.get(0).getName());
    }

    Entity getEntityByName(String name) {
        List<Entity> entities =
                ExtNetworkManager.getInstance().getEntitiesByQuery(new EntityQuery().eqName(name));

        assertFalse(entities.isEmpty());
        return entities.get(0);
    }
}
