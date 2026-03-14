/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginLibUtils.executeTransactCommand;

import android.os.ParcelUuid;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.LinkEventListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.TransactCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.RemoveNetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants;
import java.util.List;
import java.util.stream.Collectors;

class BasicLinkEventHandler extends LinkEventListenerAdapter {

    private final Logger mLogger =
            new Logger(BasicLinkEventHandler.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private final ExtNetworkManager mService = ExtNetworkManager.getInstance();
    private final ExtNetworkControllerManager mController =
            ExtNetworkControllerManager.getInstance();
    private final Entity mEntity;
    private final IEntityController mEntityController;
    private final EntityRegistrar mEntityRegistrar;

    BasicLinkEventHandler(EntityRegistrar registrar, Entity entity, IEntityController controller) {
        mEntityRegistrar = registrar;
        mEntity = entity;
        mEntityController = controller;
    }

    @Override
    public void onAddUnknownInterface(String ifname) {
        mLogger.d("onAddUnknownInterface: " + ifname);
        if (isStartupLink()) {
            NetworkDeviceInformation deviceInfo = DeviceMatcher.matchDevice(mEntity);
            if (deviceInfo != null && ifname.equals(deviceInfo.getIfname())) {
                TransactCommand command = new TransactCommand();
                mEntityRegistrar.processLinkInitialization(
                        mEntity, mEntityController, deviceInfo, command);
                int execResult = executeTransactCommand(command, null);
                if (execResult == ResultCode.RC_OK.getCode()) {
                    mController.setFlagWithoutRequest(
                            mEntity.getId(), Constants.ExtraDataFlags.ENTITY_READY, true);
                }
            }
        }
    }

    @Override
    public void onChangeLinkState(ParcelUuid uuid, boolean isUp) {
        mLogger.d("onChangeLinkState: " + shortenUuid(uuid) + ", " + isUp);
        if (mEntity.getId().equals(uuid) && isUp) {
            mLogger.d("Link is UP for: " + mEntity.toString());
            Entity targetLink = mService.getEntity(uuid);
            if (targetLink != null && targetLink.hasFlag(Constants.ExtraDataFlags.ENTITY_READY)) {
                mLogger.d("Adding routes for: " + targetLink.toString());
                List<LinuxRoute> routes = createAndFilterRouteList(targetLink);
                routes.forEach(
                        r -> r.setIface(targetLink.getExtraData(Constants.ExtraData.IFNAME)));
                routes.forEach(r -> mController.addRoute(r, new PluginCallback()));
            }
        }
    }

    @Override
    public void onRemoveLinkMonitoringTarget(ParcelUuid uuid) {
        if (mEntity.getId().equals(uuid)) {
            removeNetFilterRules(mEntity);
        }
    }

    private List<LinuxRoute> createAndFilterRouteList(Entity link) {
        List<LinuxRoute> routes = link.getExtraData(LinuxRoute.class);
        List<LinuxRoute> filteredList =
                routes.stream()
                        .filter(r -> !TextUtils.isEmpty(r.getTable()))
                        .collect(Collectors.toList());
        routes.removeAll(filteredList);
        return filteredList;
    }

    private void removeNetFilterRules(Entity link) {
        TransactCommand command = new TransactCommand();
        List<NetFilterCommand> netFilterCommands = link.getExtraData(NetFilterCommand.class);
        netFilterCommands.forEach(filter -> command.addCmd(new RemoveNetFilterCommand(filter)));
        command.execute(mController);
    }

    private boolean isStartupLink() {
        return XmlConfigurationConstants.WHEN_ADD_STARTUP.equals(
                mEntity.getExtraData(Constants.ExtraData.WHEN_ADD));
    }
}
