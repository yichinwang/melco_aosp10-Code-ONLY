/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.MAC_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.MTU;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TRANSPORT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.createNetworkCapabilities;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isEmpty;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNull;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginLibUtils.executeTransactCommand;

import android.net.NetworkCapabilities;
import android.net.NetworkPolicyRule;
import android.os.ParcelUuid;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.TransactCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddEntityCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddLinkCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddNetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.util.PoliciesParser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

class EntityRegistrar {

    private static final Predicate<Entity> ENTITY_IFNAME_PREDICATE =
            e -> e.hasExtraData(IFNAME) && !TextUtils.isEmpty(e.getExtraData(IFNAME));
    private final Logger mLogger =
            new Logger(EntityRegistrar.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private final ExtNetworkManager mService = ExtNetworkManager.getInstance();
    private final ExtNetworkControllerManager mController;

    private final ArrayMap<ParcelUuid, ILinkEventListener> mCachedLinkHandlers = new ArrayMap<>();

    EntityRegistrar(IExtNetworkControllerBinder controllerBinder) {
        ExtNetworkControllerManager.setBinder(controllerBinder.asBinder());
        mController = ExtNetworkControllerManager.getInstance();
        if (mController.getService() != null) {
            ExtNetworkManager.setBinder(mController.getService().asBinder());
        }
    }

    void registerEntity(
            Entity entity,
            List<ParcelUuid> lowerIds,
            IEntityController controller,
            IResultCallback callback) {

        mLogger.d(
                "registerEntity("
                        + "entity="
                        + entity
                        + " lowers="
                        + isEmpty(lowerIds)
                        + " ctrl="
                        + isNull(controller)
                        + " cb="
                        + isNull(callback));
        registerNetworkRestrictionsIfApplicable(entity);
        if (lowerIds == null || lowerIds.isEmpty()) {
            addEntityWithUnknownLowers(entity, controller, callback);
        } else {
            TransactCommand command = new TransactCommand();
            command.addCmd(new AddEntityCommand(entity, lowerIds, controller));
            executeTransactCommand(command, callback);
        }
    }

    void registerPostponedUsbLink(
            Entity entity, IEntityController controller, IResultCallback callback) {
        mLogger.d(
                "registerPostponedUsbLink("
                        + "entity="
                        + entity
                        + " ctrl="
                        + isNull(controller)
                        + " cb="
                        + isNull(callback));
        boolean status =
                new EntityQuery()
                        .eqType(Entity.EntityType.LINK)
                        .matchExtraData(
                                Constants.ExtraData.WHEN_ADD,
                                XmlConfigurationConstants.WHEN_ADD_DETECTED)
                        .eval(entity);
        if (status) {
            PostponedLinkEntityHandler listener = new PostponedLinkEntityHandler();
            mService.registerEntityEventListener(
                    listener, new EntityQuery().eqName(entity.getName()));
            TransactCommand command = new TransactCommand();
            command.addCmd(new AddEntityCommand(entity, controller));
            executeTransactCommand(command, callback);
        }
    }

    private void addEntityWithUnknownLowers(
            Entity entity, IEntityController controller, IResultCallback callback) {
        if (entity.getType() == Entity.EntityType.LINK) {
            registerLinkEntity(entity, controller, callback);
        } else {
            String lowers = entity.getExtraData(Constants.ExtraData.LOWERS);
            if (TextUtils.isEmpty(lowers)) {
                TransactCommand command = new TransactCommand();
                command.addCmd(new AddEntityCommand(entity, controller));
                executeTransactCommand(command, callback);
            } else {
                registerUpperEntityWithUnknownLowers(entity, controller, callback);
            }
        }
    }

    private void registerLinkEntity(
            Entity entity, IEntityController controller, IResultCallback callback) {
        mLogger.d(
                "registerLinkEntity("
                        + "entity="
                        + entity
                        + " ctrl="
                        + isNull(controller)
                        + " cb="
                        + isNull(callback));
        String busType = entity.getExtraData(Constants.ExtraData.BUS_TYPE);
        if (XmlConfigurationConstants.BUS_TYPE_USB.equals(busType)) {
            if (isStartupEntity(entity)) {
                TransactCommand command = new TransactCommand();
                command.addCmd(new AddEntityCommand(entity, controller));
                executeTransactCommand(command, callback);
            }
            PostponedLinkEntityHandler listener = new PostponedLinkEntityHandler();
            mService.registerEntityEventListener(
                    listener, new EntityQuery().eqName(entity.getName()));
        } else {
            TransactCommand command = new TransactCommand();
            if (isStartupEntity(entity)) {
                command.addCmd(new AddEntityCommand(entity, controller));
            }
            NetworkDeviceInformation deviceInfo = DeviceMatcher.matchDevice(entity);
            if (deviceInfo != null) {
                mLogger.d("Network Device matched: " + deviceInfo);
                processLinkInitialization(entity, controller, deviceInfo, command);
            } else if (!isStartupEntity(entity)) {
                mLogger.d("Network Device match failed");
                command.addCmd(new AddEntityCommand(entity, controller));
            } else {
                mLogger.d("Appropriate physical interface was not detected");
            }
            mLogger.d("Registering LinkEventListener to handle link events");

            ILinkEventListener linkEventListener = mCachedLinkHandlers.get(entity.getId());
            if (linkEventListener != null) {
                mService.unregisterLinkEventListener(linkEventListener);
            }
            linkEventListener = new BasicLinkEventHandler(this, entity, controller);
            mCachedLinkHandlers.put(entity.getId(), linkEventListener);
            mService.registerLinkEventListener(linkEventListener, null);
            executeTransactCommand(command, callback);
        }
    }

    void processLinkInitialization(
            Entity entity,
            IEntityController controller,
            NetworkDeviceInformation deviceInfo,
            TransactCommand command) {
        entity.setExtraData(Constants.ExtraData.IFNAME, deviceInfo.getIfname());
        if (!isStartupEntity(entity)) {
            command.addCmd(new AddEntityCommand(entity, controller));
        }
        command.addCmd(new AddLinkCommand(entity));
        addNetFilterRules(entity, command);
        setMacAddress(entity);
        setMtu(entity);
        entity.setFlag(Constants.ExtraDataFlags.ENTITY_READY, true);
    }

    private void setMacAddress(Entity link) {
        String ifname = link.getExtraData(IFNAME);
        String mac = link.getExtraData(MAC_ADDRESS);
        if (!TextUtils.isEmpty(ifname) && !TextUtils.isEmpty(mac)) {
            PluginCallback cb = new PluginCallback();

            mController.setMacAddress(ifname, mac, cb);
            if (cb.getResultCode() == ResultCode.RC_OK.getCode()) {
                mLogger.d("setMacAddress: success");
            } else {
                mLogger.d("setMacAddress: callback fail");
            }
        } else {
            mLogger.d(
                    "setMacAddress: argument missing: ifname or mac is null. ifname: "
                            + ifname
                            + ", mac: "
                            + mac);
        }
    }

    private void setMtu(Entity link) {
        String ifname = link.getExtraData(IFNAME);
        String mtu = link.getExtraData(MTU);
        if (!TextUtils.isEmpty(ifname) && !TextUtils.isEmpty(mtu)) {
            PluginCallback cb = new PluginCallback();

            mController.setMtu(ifname, Integer.parseInt(mtu), cb);
            if (cb.getResultCode() == ResultCode.RC_OK.getCode()) {
                mLogger.d("setMtu: success");
            } else {
                mLogger.d("setMtu: callback fail");
            }
        } else {
            mLogger.d(
                    "setMtu: argument missing: ifname or mtu is null. ifname: "
                            + ifname
                            + ", mtu: "
                            + mtu);
        }
    }

    private void addNetFilterRules(Entity link, TransactCommand command) {
        List<NetFilterCommand> netFilterCommands = replaceNetFilterPlaceholders(link);
        netFilterCommands.forEach(filter -> command.addCmd(new AddNetFilterCommand(filter)));
    }

    private List<NetFilterCommand> replaceNetFilterPlaceholders(Entity link) {
        List<NetFilterCommand> netFilterCommands = link.getExtraData(NetFilterCommand.class);
        List<NetFilterCommand> containErrors = new ArrayList<>();
        netFilterCommands.forEach(
                filter -> {
                    filter.setTemplate(
                            filter.getTemplate()
                                    .replace(
                                            NetFilterCommand.IFNAME_PLACEHOLDER,
                                            link.getExtraData(Constants.ExtraData.IFNAME)));
                    String ipPrefix = link.getExtraData(Constants.ExtraData.IP_PREFIX);
                    if (ipPrefix != null) {
                        ipPrefix = ipPrefix.split(XmlConfigurationConstants.SPACE_DELIMITER)[0];
                        filter.setTemplate(
                                filter.getTemplate()
                                        .replace(NetFilterCommand.IPADDR_PLACEHOLDER, ipPrefix));
                    } else if (filter.getTemplate().contains(NetFilterCommand.IPADDR_PLACEHOLDER)) {
                        mLogger.e(
                                "replaceNetFilterPlaceholders() "
                                        + filter
                                        + " contains placeholder but the link lacks this extradata");
                        containErrors.add(filter);
                    }
                });
        netFilterCommands.removeAll(containErrors);
        return netFilterCommands;
    }

    private void registerUpperEntityWithUnknownLowers(
            Entity entity, IEntityController controller, IResultCallback callback) {
        mLogger.d(
                "registerUpperEntityWithUnknownLowers("
                        + "entity="
                        + entity
                        + " ctrl="
                        + isNull(controller)
                        + " cb="
                        + isNull(controller));
        List<String> lowerNames =
                Arrays.asList(
                        entity.getExtraData(Constants.ExtraData.LOWERS)
                                .split(XmlConfigurationConstants.SPACE_DELIMITER));
        EntityQuery lowersQuery = new EntityQuery();
        for (String lowerName : lowerNames) {
            lowersQuery = lowersQuery.or(new EntityQuery().eqName(lowerName));
        }
        List<Entity> lowerEntities = mService.getEntitiesByQuery(lowersQuery);
        List<ParcelUuid> lowerIds =
                lowerEntities.stream().map(Entity::getId).collect(Collectors.toList());
        if (lowerNames.size() == lowerEntities.size()) {
            Entity initializedLower =
                    lowerEntities.stream().filter(ENTITY_IFNAME_PREDICATE).findFirst().orElse(null);
            if (initializedLower != null) {
                String ifname = initializedLower.getExtraData(Constants.ExtraData.IFNAME);
                entity.setExtraData(Constants.ExtraData.IFNAME, ifname);
                entity.setFlag(Constants.ExtraDataFlags.ENTITY_READY, true);
            } else {
                LowerEntitiesHandler entityEventListener =
                        new LowerEntitiesHandler(
                                entity, controller, lowerIds, callback, lowerNames.size());
                mService.registerEntityEventListener(entityEventListener, lowersQuery);
            }
            TransactCommand command = new TransactCommand();
            command.addCmd(new AddEntityCommand(entity, lowerIds, controller));
            executeTransactCommand(command, callback);
        } else {
            LowerEntitiesHandler entityEventListener =
                    new LowerEntitiesHandler(
                            entity, controller, lowerIds, callback, lowerNames.size());
            mService.registerEntityEventListener(entityEventListener, lowersQuery);
        }
    }

    boolean isStartupEntity(Entity entity) {
        String whenAddValue = entity.getExtraData(Constants.ExtraData.WHEN_ADD);
        return TextUtils.isEmpty(whenAddValue)
                || XmlConfigurationConstants.WHEN_ADD_STARTUP.equals(whenAddValue);
    }

    private void registerNetworkRestrictionsIfApplicable(Entity entity) {
        if (entity.getType() == Entity.EntityType.PATH) {
            NetworkCapabilities caps =
                    createNetworkCapabilities(
                            entity.getExtraData(NETWORK_CAPABILITY),
                            entity.getExtraData(NETWORK_TRANSPORT));

            int type = Utils.getIntFromStr(entity.getExtraData(Constants.ExtraData.NETWORK_TYPE));

            String defaultPolicy = entity.getExtraData(Constants.ExtraData.DEFAULT_POLICY);
            boolean isBlocked = PoliciesParser.isBlockedByDefault(defaultPolicy);
            mController.setDefaultPolicy(
                    type,
                    caps,
                    isBlocked,
                    new IResultCallback.Stub() {
                        @Override
                        public void onFinish(int code, String message) {
                            mLogger.d(
                                    "setDefaultPolicy("
                                            + type
                                            + ", "
                                            + caps
                                            + ", "
                                            + isBlocked
                                            + ") : "
                                            + ResultCode.getStringRepresentationFor(code));
                        }
                    });

            List<NetworkPolicyRule> rules = entity.getExtraData(NetworkPolicyRule.class);
            mController.replacePolicies(
                    type,
                    caps,
                    rules,
                    new IResultCallback.Stub() {
                        @Override
                        public void onFinish(int code, String message) {
                            mLogger.d(
                                    "replacePolicies("
                                            + type
                                            + ", "
                                            + caps
                                            + ", "
                                            + rules
                                            + ") : "
                                            + ResultCode.getStringRepresentationFor(code));
                        }
                    });
        }
    }
}
