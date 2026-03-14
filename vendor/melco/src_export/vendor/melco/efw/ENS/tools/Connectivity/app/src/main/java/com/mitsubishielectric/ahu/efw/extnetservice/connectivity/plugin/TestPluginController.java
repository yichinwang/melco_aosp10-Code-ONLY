package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TYPE;

import android.support.annotation.NonNull;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.MacroCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddEntityCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestPluginController {

    public static final String TAG = Utils.getTag(TestPluginController.class.getSimpleName());
    private List<IReader> mNetworks;
    private ExtNetworkControllerManager mController;
    private final Logger mLog = new Logger(TAG);

    public TestPluginController(
            List<IReader> networks, @NonNull ExtNetworkControllerManager controller) {
        mNetworks = networks;
        mController = controller;
    }

    void addVlanByEntity(@NonNull Entity entity) {
        mLog.d("addVlanByEntity()");
        if (mNetworks != null) {
            for (IReader config : mNetworks) {
                if (TextUtils.equals(config.getAttributeValue("name"), entity.getName())) {
                    String parentIface = entity.getExtraData(IFNAME);
                    String vlanIfaceName = parentIface + "." + 1;

                    Map<String, Entity> entityChain = createEntityChain(vlanIfaceName);
                    Entity link = entityChain.get(Entity.EntityType.LINK.toString());
                    Entity path = entityChain.get(Entity.EntityType.PATH.toString());
                    Entity pathNode = entityChain.get(Entity.EntityType.PATHNODE.toString());
                    mLog.d("entity 2 = " + link.toString());
                    mLog.d("entity 3 = " + path.toString());
                    mLog.d("entity 4 = " + pathNode.toString());

                    DefaultController defaultController = new DefaultController();
                    MacroCommand chain =
                            new MacroCommand()
                                    .addCmd(new AddEntityCommand(link, defaultController))
                                    .addCmd(new AddEntityCommand(path, defaultController))
                                    .addCmd(new AddEntityCommand(pathNode, defaultController));

                    int rez = chain.execute(mController);
                    mLog.d("addVlanByEntity result=" + ResultCode.getStringRepresentationFor(rez));
                }
            }
        }
    }

    private Map<String, Entity> createEntityChain(@NonNull String vlanName) {
        mLog.d("createEntityChain()");
        Map<String, Entity> result = new HashMap<>();

        Entity link = new Entity(Entity.EntityType.LINK);
        link.setName(vlanName);
        link.setExtraData(NETWORK_TYPE, "1");
        Entity pathNode = new Entity(Entity.EntityType.PATHNODE);
        pathNode.setName(vlanName);
        pathNode.setExtraData(NETWORK_TYPE, "1");
        Entity path = new Entity(Entity.EntityType.PATH);
        path.setName(vlanName);
        path.setExtraData(NETWORK_TYPE, "1");

        result.put(Entity.EntityType.LINK.toString(), link);
        result.put(Entity.EntityType.PATHNODE.toString(), pathNode);
        result.put(Entity.EntityType.PATH.toString(), path);

        return result;
    }

    void addLinuxIpRule(@NonNull Entity entity) {
        String outInterface = entity.getExtraData(IFNAME);
        String ipPrefix = "192.168.55.11";
        String table = "main";

        IResultCallback callback =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        if (i == ResultCode.RC_OK.getCode()) {
                            mLog.d("addIpRule passed");
                        } else {
                            mLog.d("addIpRule failed");
                        }
                    }
                };

        LinuxIpRule rule = new LinuxIpRule(outInterface, ipPrefix, table);

        mController.addIpRule(rule, callback);
    }
}
