/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFController.GET_ENTITY_BY_UUID;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFController.REQUEST_REMOVE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFController.REQUEST_SET_AVAILABLE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFController.REQUEST_SET_EXTRA_DATA;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFController.REQUEST_SET_FLAG;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;

import android.annotation.NonNull;
import android.os.ConditionVariable;
import android.os.ParcelUuid;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/** Native interface controller for Entities. */
public class NativeIFController extends IEntityController.Stub {

    private static final int CONDVAR_WAIT_TIME = 1000;
    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger(NativeIFController.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private static final String LOG_RETURN_MSG = "return=";
    private final ExtNetworkControllerManager mController =
            ExtNetworkControllerManager.getInstance();
    private final ExtNetworkManager mExtNetworkManager = ExtNetworkManager.getInstance();
    private NativeIFPlugin mPlugin;

    public NativeIFController(NativeIFPlugin plugin) {
        mPlugin = plugin;
    }

    /**
     * If Entity does not have correct controller then availability should be changed by any
     * request.
     */
    @Override
    public boolean requestSetAvailable(@NonNull ParcelUuid uuid, boolean available) {
        mLogger.d(
                "requestSetAvailable(uuid:"
                        + shortenUuid(uuid)
                        + ", "
                        + "available:"
                        + available
                        + " )");
        mLogWrapper.d(REQUEST_SET_AVAILABLE).add(uuid).add(available).write();
        AtomicBoolean result = new AtomicBoolean(false);
        ConditionVariable condVar = new ConditionVariable();
        Entity entity = getEntityByUuid(uuid);
        if (entity != null) {
            if (entity.getType() == Entity.EntityType.LINK) {
                String ifname = entity.getExtraData(IFNAME);
                if (needSwitchState(ifname, available)) {
                    addLinkMonitoringTarget(entity);
                    mController.setInterfaceStatus(
                            ifname,
                            available,
                            new IResultCallback.Stub() {
                                @Override
                                public void onFinish(int code, String message) {
                                    result.set(code == ResultCode.RC_OK.getCode());
                                    mLogger.d(message);
                                    condVar.open();
                                }
                            });
                    if (!condVar.block(CONDVAR_WAIT_TIME)) {
                        mLogger.d("requestSetAvailable. CondVar timeout");
                    }
                } else {
                    result.set(true);
                }
            } else {
                result.set(true);
            }
        } else {
            mLogger.e("requestSetAvailable. cannot find network interface by passed UUID");
        }

        mLogWrapper.d(REQUEST_SET_AVAILABLE, LOG_RETURN_MSG + result.get()).write();
        mLogger.d(
                "<- requestSetAvailable(uuid:"
                        + shortenUuid(uuid)
                        + ", "
                        + "available:"
                        + available
                        + " )"
                        + ". result = "
                        + result.get());
        return result.get();
    }

    /**
     * If Entity does not have correct controller then any extra data can be set except case if key
     * is <code>null</code> or empty.
     */
    @Override
    public boolean requestSetExtraData(
            @NonNull ParcelUuid uuid, @NonNull String key, @NonNull String value) {
        mLogger.d(
                "->requestSetExtraData(uuid:"
                        + shortenUuid(uuid)
                        + ", key:"
                        + key
                        + ", value: "
                        + value
                        + ")");
        mLogWrapper.d(REQUEST_SET_EXTRA_DATA).add(uuid).add(key, false).add(value, false).write();
        boolean result = false;
        if (!TextUtils.isEmpty(key) && !TextUtils.isEmpty(value)) {
            Entity entity = getEntityByUuid(uuid);
            if (entity != null) {
                result = true;
            }
        }
        mLogWrapper.d(REQUEST_SET_EXTRA_DATA, LOG_RETURN_MSG + result).write();
        return result;
    }

    /**
     * If Entity does not have correct controller then any flag can be set and unset except case
     * when flag is <code>null</code> or empty.
     */
    @Override
    public boolean requestSetFlag(
            @NonNull ParcelUuid uuid, @NonNull String flag, boolean addNotRemove) {
        mLogger.d(
                "requestSetFlag(uuid:"
                        + shortenUuid(uuid)
                        + ", flag:"
                        + flag
                        + ", addNotRemove:"
                        + addNotRemove
                        + ")");
        boolean result = false;
        Entity entity = getEntityByUuid(uuid);
        if (entity != null && !TextUtils.isEmpty(flag)) {
            if (addNotRemove) {
                if (!entity.hasFlag(flag)) {
                    result = true;
                }
            } else {
                if (entity.hasFlag(flag)) {
                    result = true;
                }
            }
        }
        mLogWrapper.d(REQUEST_SET_FLAG, LOG_RETURN_MSG + result).write();
        return result;
    }

    /** If Entity does not have correct controller then Entity should be removed by any request. */
    @Override
    public boolean requestRemove(@NonNull ParcelUuid uuid) {
        mLogWrapper.d(REQUEST_REMOVE).add(uuid).write();
        boolean match = checkEntityExistInConfig(getEntityByUuid(uuid));
        mLogger.d(
                "->requestRemove(uuid:"
                        + shortenUuid(uuid)
                        + ") matching "
                        + (match ? "success" : "failed"));
        mLogWrapper.d(REQUEST_REMOVE, (match ? "success" : "failed")).write();
        return match;
    }

    private boolean checkEntityExistInConfig(Entity entity) {
        mLogger.d("checkEntityExistInConfig");
        boolean match = false;
        if (entity != null) {
            List<Entity> entityList =
                    mPlugin.getChainHolder().getEntityList(new EntityQuery().eqId(entity.getId()));
            if (!entityList.isEmpty()) {
                match = true;
            } else {
                mLogger.d("Entity: " + entity.getName() + " can't be found in config");
            }
        } else {
            mLogger.d("Entity is null");
        }

        return match;
    }

    private boolean needSwitchState(String ifname, boolean state) {
        boolean result = false;
        mLogger.d("needSwitchState. ifname: " + ifname + ",state: " + state);
        if (!TextUtils.isEmpty(ifname)) {
            Map<String, Boolean> interfaces = mExtNetworkManager.getNetworkInterfaces();
            if (interfaces.containsKey(ifname)) {
                Boolean currentState = interfaces.get(ifname);
                if (currentState != null && currentState != state) {
                    result = true;
                } else {
                    mLogger.d("needSwitchState. currState null or equals");
                }
            } else {
                mLogger.d("needSwitchState. No iFace found with name: " + ifname);
            }
        } else {
            mLogger.d("needSwitchState. ifname is null");
        }

        return result;
    }

    private Entity getEntityByUuid(@NonNull ParcelUuid uuid) {
        mLogger.d("-> getEntityByUuid(uuid:" + shortenUuid(uuid) + ")");
        mLogWrapper.d(GET_ENTITY_BY_UUID).add(uuid).write();
        Entity entity = mExtNetworkManager.getEntity(uuid);
        if (entity == null) {
            mLogger.e("error getEntityByUuid entity is null");
        }
        mLogWrapper.d(GET_ENTITY_BY_UUID, LOG_RETURN_MSG + entity).write();
        return entity;
    }

    private void addLinkMonitoringTarget(Entity entity) {
        PluginCallback callback = new PluginCallback();
        mController.addLinkMonitoringTarget(entity.getId(), callback);
        if (callback.getResultCode() != ResultCode.RC_OK.getCode()) {
            mLogger.d("addLinkMonitoringTarget: error. " + callback.getResultMessage());
        } else {
            mLogger.d("addLinkMonitoringTarget: successfully added for link: " + entity.getName());
        }
    }
}
