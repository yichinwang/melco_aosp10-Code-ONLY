/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants;
import java.util.List;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ConfigurationParserTest {

    private static final String CONFIG_PATH = "test/res/pluginlib/sampleconfig.xml";

    @Mock private ConditionResolver mConditionResolver;

    @Test
    public void testEntitiesRetrievingFromConfiguration() {
        IReader reader = new Reader(CONFIG_PATH);
        Assert.assertNotEquals(reader, Constants.NULL_READER);

        Mockito.when(mConditionResolver.isTopologyItemAllowed(Mockito.any(IReader.class)))
                .thenReturn(true);
        ConfigurationParser parser = new ConfigurationParser(reader, mConditionResolver);
        List<Entity> entities = parser.getEntities(null);
        Assert.assertEquals(9, entities.size());

        entities = parser.getEntities(new EntityQuery().eqType(Entity.EntityType.LINK));
        Assert.assertEquals(3, entities.size());

        entities = parser.getEntities(new EntityQuery().eqName("hac_luf"));
        Assert.assertEquals(1, entities.size());
        Entity link = entities.iterator().next();
        Assert.assertTrue(link.isAvailable());
        Assert.assertEquals("usb", link.getExtraData(Constants.ExtraData.BUS_TYPE));
        Assert.assertEquals("0x4a00", link.getExtraData(Constants.ExtraData.PRODUCT_ID));
        Assert.assertEquals(
                XmlConfigurationConstants.WHEN_ADD_STARTUP,
                link.getExtraData(Constants.ExtraData.WHEN_ADD));
        List<NetFilterCommand> netFilterCommands = link.getExtraData(NetFilterCommand.class);
        Assert.assertEquals(netFilterCommands.size(), 2);
        Assert.assertEquals(NetFilterCommand.Target.DROP, netFilterCommands.get(0).getTarget());
        Assert.assertEquals(NetFilterCommand.Target.ACCEPT, netFilterCommands.get(1).getTarget());
        Assert.assertFalse(link.getExtraData(ArpEntry.class).isEmpty());
        Assert.assertEquals(2, link.getExtraData(ArpEntry.class).size());

        entities = parser.getEntities(new EntityQuery().eqName("hac_luf_link_ref"));
        Assert.assertEquals(1, entities.size());
        link = entities.iterator().next();
        Assert.assertTrue(link.isAvailable());
        Assert.assertEquals("usb_link", link.getExtraData(LOWERS));
    }

    @Test
    public void testEntitiesRetrievingFromConfigurationRestrictedByCondition() {
        IReader reader = new Reader(CONFIG_PATH);
        Assert.assertNotEquals(reader, Constants.NULL_READER);

        Mockito.when(mConditionResolver.isTopologyItemAllowed(Mockito.any(IReader.class)))
                .thenReturn(false);
        ConfigurationParser parser = new ConfigurationParser(reader, mConditionResolver);
        List<Entity> entities = parser.getEntities(null);
        Assert.assertTrue(entities.isEmpty());
    }

    @Test
    public void testPppConfigRetrievedFromConfiguration() {
        IReader reader = new Reader(CONFIG_PATH);
        Assert.assertNotEquals(reader, Constants.NULL_READER);

        Mockito.when(mConditionResolver.isTopologyItemAllowed(Mockito.any(IReader.class)))
                .thenReturn(true);
        ConfigurationParser parser = new ConfigurationParser(reader, mConditionResolver);

        List<Entity> entities = parser.getEntities(new EntityQuery().eqName("hac_luf"));
        Assert.assertEquals(1, entities.size());
        Entity link = entities.iterator().next();
        Assert.assertEquals(
                "path/to/options/file", link.getExtraData(Constants.ExtraData.PPPD_OPTIONS_FILE));
        Assert.assertEquals(
                "path/to/chat/script", link.getExtraData(Constants.ExtraData.PPPD_CHAT_SCRIPT));
        Assert.assertEquals(
                "path/to/chap/secrets", link.getExtraData(Constants.ExtraData.PPPD_CHAP_SECRETS));
        Assert.assertEquals(
                "multiline\n" + "at\n" + "command",
                link.getExtraData(Constants.ExtraData.PPPD_CUSTOM_AT_COMMAND));
        Assert.assertEquals(
                "/dev/ttyACM0", link.getExtraData(Constants.ExtraData.PPPD_TTY_DEVICE_PATH));
        Assert.assertEquals(
                "/dev/ttyACM1",
                link.getExtraData(Constants.ExtraData.PPPD_TTY_CONTROL_DEVICE_PATH));

        Assert.assertEquals(
                XmlConfigurationConstants.WHEN_ADD_STARTUP,
                link.getExtraData(Constants.ExtraData.WHEN_ADD));
        Assert.assertEquals("0x4a00", link.getExtraData(Constants.ExtraData.PRODUCT_ID));
    }
}
