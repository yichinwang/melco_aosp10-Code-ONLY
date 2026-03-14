package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TYPE;

import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.LinkEventListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.List;

public class TestPlugin extends IExtNetworkPlugin.Stub {

    public static final String TAG = Utils.getTag(TestPlugin.class.getSimpleName());
    private static Logger mLog = new Logger(TAG);

    private List<IReader> mNetworks;

    public TestPlugin(List<IReader> networks) {
        mNetworks = networks;
    }

    @Override
    public void onRegister(IExtNetworkControllerBinder controllerBinder) {
        mLog.d("onRegister(" + Utils.isNull(controllerBinder) + ")");
        if (controllerBinder != null && !mNetworks.isEmpty()) {
            ExtNetworkControllerManager.setBinder(controllerBinder.asBinder());
            ExtNetworkControllerManager controller = ExtNetworkControllerManager.getInstance();
            IExtNetworkServiceBinder serviceBinder = controller.getService();
            if (serviceBinder != null) {
                ExtNetworkManager.setBinder(serviceBinder.asBinder());
                ExtNetworkManager manager = ExtNetworkManager.getInstance();

                TestPluginController testPluginController =
                        new TestPluginController(mNetworks, controller);
                TestEntityListener entityListener =
                        new TestEntityListener(testPluginController, manager);

                Entity entity = new Entity(Entity.EntityType.LINK);

                entity.setName("VLAN1");
                entity.setExtraData(IFNAME, "eth0");
                entity.setExtraData(NETWORK_TYPE, "1");
                mLog.d("entity 1 = " + entity.toString());
                PluginCallback pluginCallback = new PluginCallback();
                controller.addEntity(entity, new DefaultController(), pluginCallback);

                testPluginController.addLinuxIpRule(entity);

                EntityQuery entityQuery = new EntityQuery();
                for (IReader netConfig : mNetworks) {
                    entityQuery.or(new EntityQuery().eqName(netConfig.getAttributeValue("name")));
                }
                entityQuery = entityQuery.and(new EntityQuery().eqType(Entity.EntityType.LINK));
                manager.registerLinkEventListener(new LinkEventListenerAdapter(), entityQuery);
                manager.registerEntityEventListener(entityListener, entityQuery);
                mLog.d(
                        "got "
                                + manager.getEntitiesByQuery(entityQuery).size()
                                + " entities from query");
                manager.getEntitiesByQuery(entityQuery)
                        .forEach(testPluginController::addVlanByEntity);
            }
        }
    }
}
