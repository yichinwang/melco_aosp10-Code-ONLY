/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFPlugin.GET_PLUGIN_CONFIG;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanPlugin.ADD_VLAN_BY_ENTITY;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanPlugin.CHAIN_POST_ACTIONS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanPlugin.CHECK_CUSTOM_OPTIONS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanPlugin.GET_ENTITY_CONTROLLER;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanPlugin.GET_ROOT_LINKS_QUERY;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanPlugin.REGISTER_LISTENERS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanPlugin.REMOVE_VLAN_BY_ENTITY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.VLANPLG_VID;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.VLAN_IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.INT_ERROR_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.getIntFromStr;

import android.annotation.NonNull;
import android.content.Context;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.extnetservice.R;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.PluginUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.BasePlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginConfigProvider;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.List;

public class VlanPlugin extends BasePlugin {

    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger(VlanPlugin.class.getSimpleName(), Constants.PumlTags.TAG_SERVICE);
    private final ExtNetworkManager mExtNetManager = ExtNetworkManager.getInstance();
    private final Context mContext;
    private ChainHolder mChainHolder;

    public VlanPlugin(Context context) {
        super("VlanPlugin");
        mContext = context;
    }

    @Override
    public IReader getPluginConfig() {
        mLogger.d("getPluginConfig");
        mLogWrapper.d(GET_PLUGIN_CONFIG).write();
        PluginConfigProvider configProvider = new PluginConfigProvider(mContext);
        int xmlResourceId = R.xml.vlanconfig;
        String configPath = Properties.get(Constants.PROP_VLAN_PLUGIN_DEBUG_CONFIG_PATH);
        return configProvider.getPluginConfig(xmlResourceId, configPath);
    }

    @Override
    public IEntityController getEntityController() {
        mLogger.d("getEntityController");
        mLogWrapper.d(GET_ENTITY_CONTROLLER);
        return new VlanEntityController();
    }

    @Override
    public boolean chainPostActions(@NonNull ChainHolder chainHolder) {
        mLogWrapper.d(CHAIN_POST_ACTIONS).add(chainHolder).write();
        mChainHolder = chainHolder;

        return true;
    }

    @Override
    public int registerListeners() {
        mLogWrapper.d(REGISTER_LISTENERS).write();
        EntityQuery query = getRootLinksQuery();
        query = query.or(new EntityQuery().hasExtraData(VLAN_IFNAME));

        return mExtNetManager.registerEntityEventListener(new VlanEntityListener(this), query);
    }

    public int addVlanByEntity(Entity entity) {
        mLogger.d("addVlanByEntity");
        mLogWrapper.d(ADD_VLAN_BY_ENTITY).add(entity).write();
        EntityQuery query = new EntityQuery().isLink();
        List<Entity> linkList = mChainHolder.getEntityList(query);
        int result = ResultCode.RC_ERROR.getCode();
        for (Entity vlanLink : linkList) {
            if (entity.getName().equals(vlanLink.getExtraData(LOWERS))) {
                String parentIface = entity.getExtraData(IFNAME);
                int vlanId = getIntFromStr(vlanLink.getExtraData(VLANPLG_VID));
                PluginCallback cb = new PluginCallback();
                if (!TextUtils.isEmpty(parentIface) && vlanId != INT_ERROR_VALUE) {
                    ExtNetworkControllerManager controllerManager =
                            ExtNetworkControllerManager.getInstance();
                    mLogger.d("adding vlan. ifname: " + parentIface + ", vlanId: " + vlanId);
                    controllerManager.addVlan(parentIface, vlanId, cb);
                    result = cb.getResultCode();
                    if (ResultCode.RC_OK.getCode() == result) {
                        final String vlanIfaceName = parentIface + "." + vlanId;
                        mChainHolder.setExtraData(vlanLink.getId(), VLAN_IFNAME, vlanIfaceName);
                        mChainHolder.setExtraData(vlanLink.getId(), IFNAME, vlanIfaceName);
                        mChainHolder.registerPostponedChain(vlanLink.getName());
                        controllerManager.addLinkMonitoringTarget(
                                vlanLink.getId(), new PluginCallback());
                        PluginUtils.configureLinkByEntity(vlanLink);
                    } else {
                        mLogger.d("AddVlan error");
                    }
                } else {
                    mLogger.d("parentIface == null or vlanId == error");
                }
                mLogger.d("addVlan() result " + ResultCode.getStringRepresentationFor(result));
                mLogWrapper
                        .d(
                                ADD_VLAN_BY_ENTITY,
                                "result: " + ResultCode.getStringRepresentationFor(result))
                        .write();
            }
        }

        return result;
    }

    public void removeVlanByEntity(Entity link) {
        mLogWrapper.d(REMOVE_VLAN_BY_ENTITY).add(link).write();
        PluginCallback cb = new PluginCallback();
        ExtNetworkControllerManager.getInstance().removeVlan(link.getExtraData(VLAN_IFNAME), cb);
        final int result = cb.getResultCode();
        mLogger.d("removeVlanByEntity() result " + ResultCode.getStringRepresentationFor(result));
    }

    @Override
    public int checkCustomOptions() {
        mLogger.d("checkCustomOptions");
        mLogWrapper.d(CHECK_CUSTOM_OPTIONS).write();
        int result = ResultCode.RC_OK.getCode();

        List<Entity> linkList = mExtNetManager.getEntitiesByQuery(getRootLinksQuery());

        for (Entity link : linkList) {
            if (addVlanByEntity(link) != ResultCode.RC_OK.getCode()) {
                mLogger.d("Error adding vlan for network with name: " + link.getName());
            } else {
                mLogger.d("Vlan added for network with name: " + link.getName());
            }
        }

        return result;
    }

    public EntityQuery getRootLinksQuery() {
        mLogWrapper.d(GET_ROOT_LINKS_QUERY).write();
        EntityQuery query = new EntityQuery().isLink();
        List<Entity> linkList = mChainHolder.getEntityList(query.hasExtraData(LOWERS));
        for (Entity link : linkList) {
            query = query.or(new EntityQuery().eqName(link.getExtraData(LOWERS)));
        }

        return query;
    }
}
