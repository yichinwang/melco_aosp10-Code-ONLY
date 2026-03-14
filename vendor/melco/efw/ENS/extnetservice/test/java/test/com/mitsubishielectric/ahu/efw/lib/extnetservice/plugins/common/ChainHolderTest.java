/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ChainHolderTest {

    @Mock private EntityRegistrar mEntityRegistrar;

    @Test
    public void testGetEntityList() {
        String firstLinkName = "Link_1";
        String secondLinkName = "Link_2";
        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setName(firstLinkName);
        Entity secondLink = new Entity(Entity.EntityType.LINK);
        secondLink.setName(secondLinkName);

        ChainHolder chainHolder =
                new ChainHolder(
                        Arrays.asList(firstLink, secondLink),
                        new DefaultController(),
                        mEntityRegistrar);
        List<Entity> links =
                chainHolder.getEntityList(new EntityQuery().eqType(Entity.EntityType.LINK));
        Assert.assertEquals(2, links.size());
        Assert.assertTrue(links.contains(firstLink));
        Assert.assertTrue(links.contains(secondLink));
    }

    @Test
    public void testGetEntityListQueryIsNull() {
        String firstLinkName = "Link_1";
        String secondLinkName = "Link_2";
        String pathNodeName = "PathNode";
        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setName(firstLinkName);
        Entity secondLink = new Entity(Entity.EntityType.LINK);
        secondLink.setName(secondLinkName);
        Entity pathNode = new Entity(Entity.EntityType.PATHNODE);
        pathNode.setName(pathNodeName);

        ChainHolder chainHolder =
                new ChainHolder(
                        Arrays.asList(firstLink, secondLink, pathNode),
                        new DefaultController(),
                        mEntityRegistrar);
        List<Entity> links = chainHolder.getEntityList(null);
        Assert.assertEquals(3, links.size());
        Assert.assertTrue(links.contains(firstLink));
        Assert.assertTrue(links.contains(secondLink));
        Assert.assertTrue(links.contains(pathNode));
    }

    @Test
    public void testGetNetworkNames() {
        String firstLinkName = "Link_1";
        String secondLinkName = "Link_2";
        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setName(firstLinkName);
        Entity secondLink = new Entity(Entity.EntityType.LINK);
        secondLink.setName(secondLinkName);
        Entity pathNode = new Entity(Entity.EntityType.PATHNODE);
        Entity path = new Entity(Entity.EntityType.PATH);

        ChainHolder chainHolder =
                new ChainHolder(
                        Arrays.asList(firstLink, secondLink, path, pathNode),
                        new DefaultController(),
                        mEntityRegistrar);
        List<String> networks = chainHolder.getNetworkNames();
        Assert.assertEquals(2, networks.size());
        Assert.assertTrue(networks.contains(firstLinkName));
        Assert.assertTrue(networks.contains(secondLinkName));
    }

    @Test
    public void testIsPostponedNetwork() {
        String firstLinkName = "Link_1";
        String secondLinkName = "Link_2";
        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setName(firstLinkName);
        firstLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        Entity secondLink = new Entity(Entity.EntityType.LINK);
        secondLink.setName(secondLinkName);
        secondLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_DETECTED);

        ChainHolder chainHolder =
                new ChainHolder(
                        Arrays.asList(firstLink, secondLink),
                        new DefaultController(),
                        mEntityRegistrar);
        Assert.assertFalse(chainHolder.isPostponedNetwork("Unknown_Link"));
        Assert.assertFalse(chainHolder.isPostponedNetwork(firstLinkName));
        Assert.assertTrue(chainHolder.isPostponedNetwork(secondLinkName));
    }

    @Test
    public void getStartupLinks() {
        String firstLinkName = "Link_1";
        String secondLinkName = "Link_2";
        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setName(firstLinkName);
        firstLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        Entity secondLink = new Entity(Entity.EntityType.LINK);
        secondLink.setName(secondLinkName);
        secondLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_DETECTED);

        ChainHolder chainHolder =
                new ChainHolder(
                        Arrays.asList(firstLink, secondLink),
                        new DefaultController(),
                        mEntityRegistrar);
        Assert.assertEquals(firstLinkName, chainHolder.getStartupLinks().get(0).getName());
        Assert.assertEquals(1, chainHolder.getStartupLinks().size());
    }

    @Test
    public void testRegisterStartupChainsWithoutStartupNetworks() {
        String linkName = "Link_1";
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setName(linkName);
        link.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_DETECTED);

        ChainHolder chainHolder =
                new ChainHolder(
                        Collections.singletonList(link), new DefaultController(), mEntityRegistrar);
        chainHolder.registerStartupChains();
        Mockito.verifyZeroInteractions(mEntityRegistrar);
    }

    @Test
    public void testRegisterStartupChainsFullChain() {
        String linkName = "Link_1";
        String firstPathNodeName = "PathNode_1";
        String secondPathNodeName = "PathNode_2";
        String thirdPathNodeName = "PathNode_3";
        String pathName = "Path_1";
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setName(linkName);
        link.setExtraData(Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        Entity firstPathNode = new Entity(Entity.EntityType.PATHNODE);
        firstPathNode.setName(firstPathNodeName);
        firstPathNode.setExtraData(Constants.ExtraData.LOWERS, linkName);
        Entity secondPathNode = new Entity(Entity.EntityType.PATHNODE);
        secondPathNode.setName(secondPathNodeName);
        secondPathNode.setExtraData(Constants.ExtraData.LOWERS, linkName);
        Entity thirdPathNode = new Entity(Entity.EntityType.PATHNODE);
        thirdPathNode.setName(thirdPathNodeName);
        Entity path = new Entity(Entity.EntityType.PATH);
        path.setName(pathName);
        path.setExtraData(
                Constants.ExtraData.LOWERS,
                String.join(
                        " ",
                        Arrays.asList(firstPathNodeName, secondPathNodeName, thirdPathNodeName)));

        ChainHolder chainHolder =
                new ChainHolder(
                        Arrays.asList(link, firstPathNode, secondPathNode, thirdPathNode, path),
                        new DefaultController(),
                        mEntityRegistrar);
        chainHolder.registerStartupChains();
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerEntity(
                        Mockito.eq(link),
                        Mockito.eq(null),
                        Mockito.any(DefaultController.class),
                        Mockito.any(PluginCallback.class));
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerEntity(
                        Mockito.eq(firstPathNode),
                        Mockito.eq(null),
                        Mockito.any(DefaultController.class),
                        Mockito.any(PluginCallback.class));
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerEntity(
                        Mockito.eq(secondPathNode),
                        Mockito.eq(null),
                        Mockito.any(DefaultController.class),
                        Mockito.any(PluginCallback.class));
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerEntity(
                        Mockito.eq(thirdPathNode),
                        Mockito.eq(null),
                        Mockito.any(DefaultController.class),
                        Mockito.any(PluginCallback.class));
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerEntity(
                        Mockito.eq(path),
                        Mockito.eq(null),
                        Mockito.any(DefaultController.class),
                        Mockito.any(PluginCallback.class));
        Mockito.verifyNoMoreInteractions(mEntityRegistrar);
    }

    @Test
    public void testRegisterStartupChainsPathNodesWithWrongLowers() {
        String linkName = "Link_1";
        String firstPathNodeName = "PathNode_1";
        String secondPathNodeName = "PathNode_2";
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setName(linkName);
        link.setExtraData(Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        Entity firstPathNode = new Entity(Entity.EntityType.PATHNODE);
        firstPathNode.setName(firstPathNodeName);
        firstPathNode.setExtraData(Constants.ExtraData.LOWERS, "");
        Entity secondPathNode = new Entity(Entity.EntityType.PATHNODE);
        secondPathNode.setName(secondPathNodeName);
        secondPathNode.setExtraData(Constants.ExtraData.LOWERS, "Another_Link");

        ChainHolder chainHolder =
                new ChainHolder(
                        Arrays.asList(link, firstPathNode, secondPathNode),
                        new DefaultController(),
                        mEntityRegistrar);
        chainHolder.registerStartupChains();
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerEntity(
                        Mockito.eq(link),
                        Mockito.eq(null),
                        Mockito.any(DefaultController.class),
                        Mockito.any(PluginCallback.class));
        Mockito.verifyNoMoreInteractions(mEntityRegistrar);
    }

    @Test
    public void testRegisterStartupChainsPathsWithWrongLowers() {
        String linkName = "Link_1";
        String pathNodeName = "PathNode_1";
        String firstPathName = "Path_1";
        String secondPathName = "Path_2";
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setName(linkName);
        link.setExtraData(Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        Entity pathNode = new Entity(Entity.EntityType.PATHNODE);
        pathNode.setName(pathNodeName);
        pathNode.setExtraData(Constants.ExtraData.LOWERS, linkName);
        Entity firstPath = new Entity(Entity.EntityType.PATH);
        firstPath.setName(firstPathName);
        firstPath.setExtraData(Constants.ExtraData.LOWERS, "");
        Entity secondPath = new Entity(Entity.EntityType.PATH);
        secondPath.setName(secondPathName);
        secondPath.setExtraData(Constants.ExtraData.LOWERS, "Another_PathNode");

        ChainHolder chainHolder =
                new ChainHolder(
                        Arrays.asList(link, pathNode, firstPath, secondPath),
                        new DefaultController(),
                        mEntityRegistrar);
        chainHolder.registerStartupChains();
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerEntity(
                        Mockito.eq(link),
                        Mockito.eq(null),
                        Mockito.any(DefaultController.class),
                        Mockito.any(PluginCallback.class));
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerEntity(
                        Mockito.eq(pathNode),
                        Mockito.eq(null),
                        Mockito.any(DefaultController.class),
                        Mockito.any(PluginCallback.class));
        Mockito.verifyNoMoreInteractions(mEntityRegistrar);
    }

    @Test
    public void testRegisterPostponedChainWithoutPostponedNetworks() {
        String linkName = "Link_1";
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setName(linkName);
        link.setExtraData(Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);

        ChainHolder chainHolder =
                new ChainHolder(
                        Collections.singletonList(link), new DefaultController(), mEntityRegistrar);
        chainHolder.registerPostponedChain("Link_1");
        Mockito.verifyZeroInteractions(mEntityRegistrar);
    }

    @Test
    public void testRegisterPostponedChainNetworkWithUsbBusType() {
        String linkName = "Link_1";
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setName(linkName);
        link.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_DETECTED);
        link.setExtraData(Constants.ExtraData.BUS_TYPE, "usb");

        ChainHolder chainHolder =
                new ChainHolder(
                        Collections.singletonList(link), new DefaultController(), mEntityRegistrar);
        chainHolder.registerPostponedChain("Link_1");
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerPostponedUsbLink(
                        Mockito.eq(link),
                        Mockito.any(IEntityController.class),
                        Mockito.any(PluginCallback.class));
    }

    @Test
    public void testSetExtraData() {
        String firstLinkName = "Link_1";
        String secondLinkName = "Link_2";
        String testIfname = "Test_Ifname";
        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setName(firstLinkName);
        Entity secondLink = new Entity(Entity.EntityType.LINK);
        secondLink.setName(secondLinkName);

        ChainHolder chainHolder =
                new ChainHolder(
                        Arrays.asList(firstLink, secondLink),
                        new DefaultController(),
                        mEntityRegistrar);
        List<Entity> links =
                chainHolder.getEntityList(new EntityQuery().eqType(Entity.EntityType.LINK));
        for (Entity link : links) {
            chainHolder.setExtraData(link.getId(), IFNAME, testIfname + link.getId());
        }

        links = chainHolder.getEntityList(new EntityQuery().eqType(Entity.EntityType.LINK));
        for (Entity link : links) {
            Assert.assertEquals(testIfname + link.getId(), link.getExtraData(IFNAME));
        }
    }

    @Test
    public void testRegisterPostponedChainNetworkWithPciBusType() {
        String linkName = "Link_1";
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setName(linkName);
        link.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_DETECTED);
        link.setExtraData(Constants.ExtraData.BUS_TYPE, "pci");

        ChainHolder chainHolder =
                new ChainHolder(
                        Collections.singletonList(link), new DefaultController(), mEntityRegistrar);
        chainHolder.registerPostponedChain("Link_1");
        Mockito.verify(mEntityRegistrar, Mockito.times(1))
                .registerEntity(
                        Mockito.eq(link),
                        Mockito.eq(null),
                        Mockito.any(IEntityController.class),
                        Mockito.any(PluginCallback.class));
    }
}
