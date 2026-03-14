/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_CONDITION;

import android.os.ParcelUuid;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.List;
import java.util.Objects;

public final class PluginsHelper {

    private final IExtNetworkControllerBinder mControllerBinder;
    private IReader mLastParsedConfig = Constants.NULL_READER;
    private ConfigurationParser mConfigParser;

    public PluginsHelper(@NonNull IExtNetworkControllerBinder controllerBinder) {
        mControllerBinder =
                Objects.requireNonNull(
                        controllerBinder,
                        "Plugin Common Library can not operate with NULL controller");
    }

    @NonNull
    public List<Entity> getEntities(@NonNull IReader pluginConfig, @Nullable EntityQuery query) {
        if (pluginConfig != mLastParsedConfig) {
            mLastParsedConfig = pluginConfig;
            ConditionResolver conditionResolver =
                    new ConditionResolver(
                            VehicleInformationProvider.getInstance(),
                            pluginConfig.getChildElements(TAG_CONDITION));
            mConfigParser = new ConfigurationParser(pluginConfig, conditionResolver);
        }
        return mConfigParser.getEntities(query);
    }

    public void registerEntity(
            @NonNull Entity entity,
            IEntityController entityController,
            @NonNull IResultCallback callback) {
        registerTopEntity(entity, null, entityController, callback);
    }

    @NonNull
    public ChainHolder buildEntityChains(
            @NonNull IReader pluginConfig, IEntityController entityController) {
        return new ChainHolder(
                getEntities(pluginConfig, null),
                entityController,
                new EntityRegistrar(mControllerBinder));
    }

    public void registerTopEntity(
            @NonNull Entity entity,
            @Nullable List<ParcelUuid> lowers,
            IEntityController entityController,
            @NonNull IResultCallback callback) {
        EntityRegistrar entityRegistrar = new EntityRegistrar(mControllerBinder);
        entityRegistrar.registerEntity(entity, lowers, entityController, callback);
    }
}
