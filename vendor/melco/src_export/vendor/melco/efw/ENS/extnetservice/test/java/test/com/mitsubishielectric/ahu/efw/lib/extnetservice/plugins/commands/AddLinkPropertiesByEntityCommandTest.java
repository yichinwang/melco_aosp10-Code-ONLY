/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import org.junit.Before;
import org.junit.Test;

public class AddLinkPropertiesByEntityCommandTest {

    private Entity mEntity;

    public AddLinkPropertiesByEntityCommandTest() {}

    @Before
    public void init() {
        mEntity = new Entity(Entity.EntityType.LINK);
    }

    @Test
    public void testProcessActionEmptyIpPrefix() {
        AddLinkPropertiesByEntityCommand command = new AddLinkPropertiesByEntityCommand(mEntity);
        PluginCallback cb = new PluginCallback();
        command.processAction(mEntity, mock(ExtNetworkControllerManager.class), cb);
        assertEquals(ResultCode.RC_ERROR.getCode(), cb.getResultCode());
        assertNull(cb.getResultMessage());
    }

    @Test
    public void testProcessAction() {
        AddLinkPropertiesByEntityCommand command = new AddLinkPropertiesByEntityCommand(mEntity);
        PluginCallback cb = new PluginCallback();
        mEntity.setExtraData(Constants.ExtraData.IP_PREFIX, "192.168.1.4/24");
        command.processAction(mEntity, mock(ExtNetworkControllerManager.class), cb);
        assertEquals(ResultCode.RC_ERROR.getCode(), cb.getResultCode());
        assertNull(cb.getResultMessage());
    }

    // TODO FIXME temporary disabled due to migration on new platform
    //    @Test
    //    public void testToString() {
    //        AddLinkPropertiesByEntityCommand command = new
    // AddLinkPropertiesByEntityCommand(mEntity);
    //        PluginCallback cb = new PluginCallback();
    //        command.processAction(mEntity, mock(ExtNetworkControllerManager.class), cb);
    //        assertEquals(
    //                "AddLinkPropertiesByEntity( "
    //                        + "[0, -1,{LinkAddresses: []  Routes: [] DnsAddresses: [] Domains:
    // null MTU: 0}] )",
    //                command.toString());
    //        assertNull(cb.getResultMessage());
    //    }
}
