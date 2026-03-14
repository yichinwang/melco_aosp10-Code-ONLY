/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import android.content.Context;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.pppconservice.environment.PppEnvironment;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppPlugin;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.sun.org.apache.xerces.*",
    "javax.xml.*",
    "org.xml.*",
    "org.w3c.*",
})
public class REF_4625_PluginXmlConfigurationTest extends PppEnvironment {

    @Before
    @Override
    public void setUp() {
        super.setUp();
        Properties.set(Constants.PROP_PLUGIN_CONF_PATH, "src/test/res/xml/pppconfig.xml");
    }

    @Test
    public void testPppConfig() {
        PppPlugin plugin = new PppPlugin(mock(Context.class));
        ExtNetworkManager manager = ExtNetworkManager.getInstance();

        int result = manager.registerPlugin(plugin);
        assertEquals(ResultCode.RC_OK.getCode(), result);
        Entity link =
                manager.getEntitiesByQuery(new EntityQuery().isLink()).stream()
                        .findFirst()
                        .orElse(null);

        assertNotNull(link);
        assertEquals("path/to/options/file", link.getExtraData(ExtraData.PPPD_OPTIONS_FILE));
        assertEquals("path/to/chat/script", link.getExtraData(ExtraData.PPPD_CHAT_SCRIPT));
        assertEquals("path/to/chap/secrets", link.getExtraData(ExtraData.PPPD_CHAP_SECRETS));
        assertEquals("pppd startup args", link.getExtraData(ExtraData.PPPD_ARGS));
        assertEquals("path/to/tty/device", link.getExtraData(ExtraData.PPPD_TTY_DEVICE_PATH));
        assertEquals(
                "path/to/tty/control/device",
                link.getExtraData(ExtraData.PPPD_TTY_CONTROL_DEVICE_PATH));
    }
}
