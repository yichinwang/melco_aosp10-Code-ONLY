/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.ENTITY_READY;

import android.os.ParcelUuid;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ChainHolder {

    private final Logger mLogger =
            new Logger(ChainHolder.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private final List<Entity> mEntityList;
    private final IEntityController mEntityController;
    private final EntityRegistrar mEntityRegistrar;
    private final List<Entity> mCurrentChain = new ArrayList<>();

    ChainHolder(
            List<Entity> entities,
            IEntityController entityController,
            EntityRegistrar entityRegistrar) {
        mEntityList = new ArrayList<>(entities);
        mEntityController = entityController;
        mEntityRegistrar = entityRegistrar;
    }

    public void registerStartupChains() {
        mLogger.d("Begin startup chains registering");
        EntityQuery startupLinksQuery =
                new EntityQuery()
                        .eqType(Entity.EntityType.LINK)
                        .matchExtraData(
                                Constants.ExtraData.WHEN_ADD,
                                XmlConfigurationConstants.WHEN_ADD_STARTUP);
        List<Entity> startupLinks = startupLinksQuery.eval(mEntityList);
        for (Entity linkEntity : startupLinks) {
            linkEntity.setFlag(ENTITY_READY, false);
            mCurrentChain.clear();
            mCurrentChain.add(linkEntity);
            PluginCallback callback = new PluginCallback();
            mEntityRegistrar.registerEntity(linkEntity, null, mEntityController, callback);
            registerUpperPathNodes(linkEntity.getName());
        }
    }

    public void registerPostponedChain(String networkName) {
        mLogger.d("Begin postponed chain registering: " + networkName);
        EntityQuery detectedLinkQuery =
                new EntityQuery()
                        .eqType(Entity.EntityType.LINK)
                        .eqName(networkName)
                        .matchExtraData(
                                Constants.ExtraData.WHEN_ADD,
                                XmlConfigurationConstants.WHEN_ADD_DETECTED);
        List<Entity> detectedList = detectedLinkQuery.eval(mEntityList);
        if (!detectedList.isEmpty()) {
            Entity targetLink = detectedList.iterator().next();
            targetLink.setFlag(ENTITY_READY, false);
            mCurrentChain.clear();
            mCurrentChain.add(targetLink);
            PluginCallback callback = new PluginCallback();
            String busType = targetLink.getExtraData(Constants.ExtraData.BUS_TYPE);
            if (XmlConfigurationConstants.BUS_TYPE_USB.equals(busType)) {
                mEntityRegistrar.registerPostponedUsbLink(targetLink, mEntityController, callback);
            } else {
                mEntityRegistrar.registerEntity(targetLink, null, mEntityController, callback);
            }
            registerUpperPathNodes(targetLink.getName());
        }
    }

    public boolean isPostponedNetwork(String networkName) {
        Entity targetEntity =
                mEntityList.stream()
                        .filter(e -> networkName.equals(e.getName()))
                        .findFirst()
                        .orElse(null);
        return targetEntity != null
                && !XmlConfigurationConstants.WHEN_ADD_STARTUP.equals(
                        targetEntity.getExtraData(Constants.ExtraData.WHEN_ADD));
    }

    @NonNull
    public List<String> getNetworkNames() {
        return new EntityQuery()
                .eqType(Entity.EntityType.LINK).eval(mEntityList).stream()
                        .map(Entity::getName)
                        .collect(Collectors.toList());
    }

    @NonNull
    public List<Entity> getStartupLinks() {
        return new EntityQuery()
                .eqType(Entity.EntityType.LINK).eval(mEntityList).stream()
                        .filter(
                                entity ->
                                        XmlConfigurationConstants.WHEN_ADD_STARTUP.equals(
                                                entity.getExtraData(Constants.ExtraData.WHEN_ADD)))
                        .collect(Collectors.toList());
    }

    public List<Entity> getEntityList(EntityQuery query) {
        return (query == null ? new EntityQuery() : query).eval(mEntityList);
    }

    public int setExtraData(ParcelUuid uuid, @NonNull String key, @NonNull String value) {
        int result = ResultCode.RC_ERROR.getCode();
        for (Entity entity : mEntityList) {
            if (entity.getId().equals(uuid)) {
                entity.setExtraData(key, value);
                result = ResultCode.RC_OK.getCode();
                break;
            }
        }
        return result;
    }

    private void registerUpperPathNodes(String linkName) {
        mLogger.d("Build PathNodes upon Link " + linkName);
        List<Entity> pathNodes =
                new EntityQuery().eqType(Entity.EntityType.PATHNODE).eval(mEntityList);
        for (Entity pathNode : pathNodes) {
            pathNode.setFlag(ENTITY_READY, false);
            String lowerNames = pathNode.getExtraData(LOWERS);
            if (!TextUtils.isEmpty(lowerNames)
                    && lowerNames.contains(linkName)
                    && !mCurrentChain.contains(pathNode)) {
                mCurrentChain.add(pathNode);
                PluginCallback callback = new PluginCallback();
                mEntityRegistrar.registerEntity(pathNode, null, mEntityController, callback);
                registerUpperPaths(pathNode.getName());
            }
        }
    }

    private void registerUpperPaths(String pathNodeName) {
        mLogger.d("Build Paths upon PathNode: " + pathNodeName);
        List<Entity> paths = new EntityQuery().eqType(Entity.EntityType.PATH).eval(mEntityList);
        for (Entity path : paths) {
            path.setFlag(ENTITY_READY, false);
            String lowerNames = path.getExtraData(LOWERS);
            if (!TextUtils.isEmpty(lowerNames)
                    && lowerNames.contains(pathNodeName)
                    && !mCurrentChain.contains(path)) {
                registerMissingLowers(lowerNames);
                mCurrentChain.add(path);
                PluginCallback callback = new PluginCallback();
                mEntityRegistrar.registerEntity(path, null, mEntityController, callback);
            }
        }
    }

    private void registerMissingLowers(String lowerNames) {
        String[] lowerNamesArray = lowerNames.split(XmlConfigurationConstants.SPACE_DELIMITER);

        EntityQuery lowersQuery = new EntityQuery();
        for (String lowerName : lowerNamesArray) {
            lowersQuery = lowersQuery.or(new EntityQuery().eqName(lowerName));
        }
        List<Entity> lowerEntities = lowersQuery.eval(mEntityList);
        for (Entity lower : lowerEntities) {
            if (!mCurrentChain.contains(lower)) {
                mCurrentChain.add(lower);
                PluginCallback callback = new PluginCallback();
                mEntityRegistrar.registerEntity(lower, null, mEntityController, callback);
            }
        }
    }
}
