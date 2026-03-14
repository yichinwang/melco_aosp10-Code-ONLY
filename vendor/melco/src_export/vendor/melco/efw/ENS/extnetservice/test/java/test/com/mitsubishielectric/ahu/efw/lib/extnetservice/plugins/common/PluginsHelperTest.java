/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import java.util.Collections;
import java.util.List;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PluginsHelperTest {

    private static final String CONFIG_PATH = "test/res/pluginlib/sampleconfig.xml";

    @Spy private ExtNetworkServiceBinderAdapter mService = new ExtNetworkServiceBinderAdapter();

    @Spy
    private ExtNetworkControllerBinderAdapter mController = new ExtNetworkControllerBinderAdapter();

    @Before
    public void setUp() {
        ExtNetworkManager.setBinder(mService);
        ExtNetworkControllerManager.setBinder(mController);
    }

    @Test
    public void testGetEntities() {
        IReader reader = new Reader(CONFIG_PATH);
        Assert.assertNotEquals(reader, Constants.NULL_READER);

        PluginsHelper helper = new PluginsHelper(mController);
        List<Entity> entities = helper.getEntities(reader, null);
        Assert.assertEquals(9, entities.size());
        entities = helper.getEntities(reader, null);
        Assert.assertEquals(9, entities.size());
    }

    @Test
    public void testBuildEntityChains() {
        IReader reader = new Reader(CONFIG_PATH);
        Assert.assertNotEquals(reader, Constants.NULL_READER);

        PluginsHelper helper = new PluginsHelper(mController);
        ChainHolder chainHolder = helper.buildEntityChains(reader, new DefaultController());
        Assert.assertNotNull(chainHolder);
    }

    @Test
    public void testRegisterEntity() {
        IReader reader = new Reader(CONFIG_PATH);
        Assert.assertNotEquals(reader, Constants.NULL_READER);

        PluginsHelper helper = new PluginsHelper(mController);
        Entity entity = new Entity(Entity.EntityType.LINK);
        helper.registerEntity(entity, new DefaultController(), new PluginCallback());
        Mockito.verify(mController, Mockito.times(1))
                .addTopEntity(
                        Mockito.eq(entity), Mockito.eq(Collections.emptyList()),
                        Mockito.any(IEntityController.class), Mockito.any(IResultCallback.class));
    }
}
