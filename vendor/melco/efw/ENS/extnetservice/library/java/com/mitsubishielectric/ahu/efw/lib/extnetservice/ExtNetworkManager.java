/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNonNull;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNull;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenInstanceOutput;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.support.annotation.RequiresPermission;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * IBinder wrapper class of IExtNetworkServiceBinder Used for getting data from ExtNetworkService
 * and registering plugins
 *
 * @author Maksym Fedchuk
 */
public final class ExtNetworkManager implements IExtNetworkServiceBinder {

    private static final Logger mLogger =
            new Logger(ExtNetworkManager.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    private static IBinder sBinder;
    private static ExtNetworkManager sInstance;
    private IExtNetworkServiceBinder mInterface;

    /**
     * Private constructor. Instance of this class can be obtained using only singleton pattern.
     *
     * @param iBinder iBinder is bit an instance of ExtNetworkManager, It should be
     *     IExtNetworkServiceBinder instead
     */
    private ExtNetworkManager(@NonNull IBinder iBinder) {
        mLogger.d("ExtNetworkManager(iBinder: " + isNull(iBinder) + ")");
        setInterface(iBinder);
    }

    /**
     * Static method. Saves IBinder instance for later use.
     *
     * @param iBinder iBinder is bit an instance of ExtNetworkManager, It should be
     *     IExtNetworkServiceBinder instead
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    public static synchronized void setBinder(@NonNull IBinder iBinder) {
        sBinder = iBinder;
        synchronized (ExtNetworkManager.class) {
            mLogger.d(
                    "setBinder(iBinder: " + isNull(iBinder) + "); sInstance: " + isNull(sInstance));
            if (sInstance != null) {
                sInstance.setInterface(iBinder);
            }
        }
    }

    /**
     * Static method. Returns manager instance using singleton pattern.
     *
     * @return ExtNetworkManager instance
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @NonNull
    public static synchronized ExtNetworkManager getInstance() {
        mLogger.d("getInstance()");
        if (sInstance == null) {
            mLogger.d("getInstance(): sInstance: null");
            sInstance = new ExtNetworkManager(sBinder);
        }
        return sInstance;
    }

    /**
     * Cast and setup ibinder to IExtNetworkServiceBinder
     *
     * @param iBinder IBinder instance of the IExtNetworkServiceBinder
     */
    private void setInterface(@NonNull IBinder iBinder) {
        mLogger.d("setInterface(iBinder: " + shortenInstanceOutput(iBinder) + ")");
        if (iBinder instanceof IExtNetworkServiceBinder) {
            mInterface = (IExtNetworkServiceBinder) iBinder;
        } else {
            mInterface = IExtNetworkServiceBinder.Stub.asInterface(iBinder);
        }
    }

    /**
     * Get Entities by custom query
     *
     * @param query is an EntityQuery which will be constructed by ExtNetworkService clients
     * @return list of entities and never null
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @NonNull
    @Override
    public List<Entity> getEntitiesByQuery(@NonNull EntityQuery query) {
        List<Entity> result = null;
        if (isNonNull(mInterface) && isNonNull(query)) {
            try {
                result = mInterface.getEntitiesByQuery(query);
            } catch (RemoteException e) {
                mLogger.e("error getEntitiesByQuery remote exception", e);
            }
        }
        if (result == null) {
            result = Collections.emptyList();
        }
        return result;
    }

    /**
     * Get Entity by id
     *
     * @param uuid is an id of required Entity
     * @return required Entity or null if Entity with required Uuid does not exist
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @Override
    public Entity getEntity(@NonNull ParcelUuid uuid) {
        Entity result = null;
        if (isNonNull(mInterface) && isNonNull(uuid)) {
            try {
                result = mInterface.getEntity(uuid);
            } catch (RemoteException e) {
                mLogger.e("error getEntity remote exception", e);
            }
        }
        return result;
    }

    /**
     * Get Entities included into required one If Uuid of Path Entity is passed then all included
     * PathNodes will be returned If Uuid of PathNode is passed then all included Links will be
     * returned If Uuid of Link is passed then empty list will be return because Link is always the
     * lowest Entity
     *
     * @return list of lower entities. Never null
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @NonNull
    @Override
    public List<Entity> getLowerEntities(@NonNull ParcelUuid uuid) {
        List<Entity> result = null;
        if (isNonNull(mInterface) && isNonNull(uuid)) {
            try {
                result = mInterface.getLowerEntities(uuid);
            } catch (RemoteException e) {
                mLogger.e("error getLowerEntities remote exception", e);
            }
        }
        if (result == null) {
            result = Collections.emptyList();
        }
        return result;
    }

    /**
     * Returns detailed information about all available network devices
     *
     * @return list with NetworkDeviceInformation structures. Result is never null
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @NonNull
    @Override
    public List<NetworkDeviceInformation> getAllNetworksDeviceInformation() {
        List<NetworkDeviceInformation> result = null;
        if (mInterface != null) {
            try {
                result = mInterface.getAllNetworksDeviceInformation();
            } catch (RemoteException e) {
                mLogger.e("error getAllNetworksDeviceInformation remote exception", e);
            }
        }
        if (result == null) {
            result = Collections.emptyList();
        }
        return result;
    }

    /**
     * Returns detailed information
     *
     * @return NetworkDeviceInformation structures. Result is never null
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @Nullable
    @Override
    public NetworkDeviceInformation getNetworkDeviceInformation(@NonNull String ifname) {
        if (mInterface != null) {
            try {
                return mInterface.getNetworkDeviceInformation(ifname);
            } catch (RemoteException e) {
                mLogger.e("error getNetworkDeviceInformation remote exception", e);
            }
        }
        return null;
    }

    /**
     * Get Entities included into required one
     *
     * @param uuid uuid is and id of the required top Entity If Uuid of Path Entity is passed then
     *     empty list will be returned because Path is the highest Entity If Uuid of PathNode is
     *     passed then all parent Paths will be returned If Uuid of Link is passed then all PathNode
     *     will be returned
     * @return list of upper entities. Never null
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @NonNull
    @Override
    public List<Entity> getUpperEntities(@NonNull ParcelUuid uuid) {
        List<Entity> result = null;
        if (isNonNull(mInterface) && isNonNull(uuid)) {
            try {
                result = mInterface.getUpperEntities(uuid);
            } catch (RemoteException e) {
                mLogger.e("error getUpperEntity remote exception", e);
            }
        }
        if (result == null) {
            result = Collections.emptyList();
        }
        return result;
    }

    /**
     * Registers listener for "Entity state change" events
     *
     * @param listener is an event listener which should be registered
     * @param filter is an entity query which should be applied to Entity before sending
     *     notification to exclude some events
     * @return result of operation. If operation is done successfully then ResultCode#OK returned,
     *     error code return on other cases
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @Override
    public int registerEntityEventListener(
            @NonNull IEntityEventListener listener, @Nullable EntityQuery filter) {
        mLogger.d(
                "-> registerEntityEventListener(listener: "
                        + shortenInstanceOutput(listener)
                        + filterToString(filter)
                        + ")");
        int result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();
        if (isNonNull(listener)) {
            result = callBinder(b -> b.registerEntityEventListener(listener, filter));
        }
        mLogger.d(
                "<- registerEntityEventListener return:"
                        + ResultCode.getStringRepresentationFor(result));
        return result;
    }

    /**
     * Registers listener for "Link state change" events
     *
     * @param listener is an event listener which should be registered
     * @param filter is an entity query which should be applied to Entity before sending
     *     notification to exclude some events
     * @return result of operation. If operation is done successfully then ResultCode#OK returned,
     *     error code return on other cases
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @Override
    public int registerLinkEventListener(
            @NonNull ILinkEventListener listener, @Nullable EntityQuery filter) {
        mLogger.d(
                "-> registerLinkEventListener(listener: "
                        + shortenInstanceOutput(listener)
                        + filterToString(filter)
                        + ")");
        int result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();
        if (isNonNull(listener)) {
            result = callBinder(b -> b.registerLinkEventListener(listener, filter));
        }
        mLogger.d(
                "<- registerLinkEventListener return:"
                        + ResultCode.getStringRepresentationFor(result));
        return result;
    }

    /**
     * Registers new Plugin object in PluginManager
     *
     * @param plugin is an instance of IExtNetworkPlugin. If binder is valid then is will be
     *     registered and initialized with IExtNetworkControllerBinder
     * @return result of operation. If operation is done successfully then ResultCode#OK will be
     *     returned, in other cases return error code
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_CONTROL is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_CONTROL)
    @Override
    public int registerPlugin(@NonNull IExtNetworkPlugin plugin) {
        mLogger.d("-> registerPlugin (plugin: " + isNull(plugin) + ")");
        int result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();
        if (isNonNull(plugin)) {
            result = callBinder(b -> b.registerPlugin(plugin));
        }
        mLogger.d("<- registerPlugin return:" + ResultCode.getStringRepresentationFor(result));
        return result;
    }

    /**
     * Unregisters listener for "Entity state change" events
     *
     * @param listener is an event listener which should be unregistered
     * @return result of operation. If operation is done successfully then ResultCode#OK will be
     *     returned, error code return on other cases
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @Override
    public int unregisterEntityEventListener(@NonNull IEntityEventListener listener) {
        mLogger.d(
                "-> unregisterEntityEventListener (listener:"
                        + shortenInstanceOutput(listener)
                        + ")");
        int result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();
        if (isNonNull(listener)) {
            result = callBinder(b -> b.unregisterEntityEventListener(listener));
        }
        mLogger.d(
                "<- unregisterEntityEventListener return:"
                        + ResultCode.getStringRepresentationFor(result));
        return result;
    }

    /**
     * Unregisters listener for "Link state change" events
     *
     * @param listener is an event listener which should be unregistered
     * @return result of operation. If operation is done successfully then ResultCode#OK will be
     *     returned, error code return on other cases
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @Override
    public int unregisterLinkEventListener(@NonNull ILinkEventListener listener) {
        mLogger.d(
                "-> unregisterLinkEventListener (listener:"
                        + shortenInstanceOutput(listener)
                        + ")");
        int result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();
        if (isNonNull(listener)) {
            result = callBinder(b -> b.unregisterLinkEventListener(listener));
        }
        mLogger.d(
                "<- unregisterLinkEventListener return:"
                        + ResultCode.getStringRepresentationFor(result));
        return result;
    }

    /**
     * Updates already registered EntityEventListener with specified EntityQuery
     *
     * @param listener is an event listener which should be unregistered
     * @param filter is an entity query which should be applied to Entity before sending
     *     notification to exclude some events
     * @return result of operation. If operation is done successfully then ResultCode#OK will be
     *     returned, error code return on other cases
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @Override
    public int updateEntityEventFilter(
            @NonNull IEntityEventListener listener, @NonNull EntityQuery filter) {
        mLogger.d(
                "-> updateEntityEventFilter (listener:"
                        + shortenInstanceOutput(listener)
                        + filterToString(filter)
                        + ")");
        int result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();
        if (isNonNull(listener) && isNonNull(filter)) {
            result = callBinder(b -> b.updateEntityEventFilter(listener, filter));
        }
        mLogger.d(
                "<- updateEntityEventFilter return:"
                        + ResultCode.getStringRepresentationFor(result));
        return result;
    }

    /**
     * Retrieve link properties for required interface. This is asynchronous operation
     *
     * @param iface is a name of required interface
     * @param callback is a callback processor for retrieved link properties
     * @return status of operation. ResultCode#OK returned if operation started successfully
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @Override
    public int getLinkProperties(@NonNull String iface, @NonNull ILinkPropertiesCallback callback) {
        mLogger.d("-> getLinkProperties (iface:" + iface + " callback:" + isNull(callback) + ")");
        int result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();
        if (!TextUtils.isEmpty(iface) && isNonNull(callback)) {
            result = callBinder(b -> b.getLinkProperties(iface, callback));
        }
        mLogger.d("<- getLinkProperties return:" + ResultCode.getStringRepresentationFor(result));
        return result;
    }

    /**
     * Get interface list and the state of the link
     *
     * @return map of the interfaces and their availability
     * @throws SecurityException if
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS permission is
     *     missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @NonNull
    @Override
    public Map<String, Boolean> getNetworkInterfaces() {
        mLogger.d("-> getNetworkInterfaces ()");
        Map<String, Boolean> result = new ArrayMap<>();
        if (mInterface != null) {
            try {
                Map<String, Boolean> interfaces = mInterface.getNetworkInterfaces();
                if (interfaces != null) {
                    result.putAll(interfaces);
                }
            } catch (RemoteException e) {
                mLogger.e("error getNetworkInterfaces remote exception", e);
            }
        }
        return result;
    }

    /**
     * Method return binder
     *
     * @return binder
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_ACCESS)
    @Override
    public IBinder asBinder() {
        mLogger.d("<- asBinder return:" + isNull(sBinder));
        return sBinder;
    }

    /** Interface for binder call wrapping method with result check */
    private interface BinderInvoker {
        int invoke(IExtNetworkServiceBinder binder) throws RemoteException;
    }

    /** Binder call wrapping method with result check */
    private int callBinder(BinderInvoker b) {
        int result = 0;
        if (mInterface == null) {
            result = ResultCode.RC_BINDER_IS_NULL.getCode();
        } else {
            try {
                result = b.invoke(mInterface);
            } catch (DeadObjectException e) {
                result = ResultCode.RC_BINDER_IS_DEAD.getCode();
            } catch (RemoteException e) {
                result = ResultCode.RC_REMOTE_EXCEPTION.getCode();
            }
        }
        return result;
    }

    private String filterToString(@Nullable EntityQuery filter) {
        return " filter: " + filter;
    }
}
