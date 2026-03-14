/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtNetworkControllerBinder.ENFORCE_ENS_PPP_CONTROL_PERMISSION;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtNetworkControllerBinder.ENFORCE_ENS_VLAN_CONTROL_PERMISSION;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.onFinish;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;
import android.net.NetworkCapabilities;
import android.net.NetworkPolicyRule;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.extnetservice.networkprovider.NetworkAgentProvider;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Binder of ExtNetworkService. It is provided by ExtNetworkService and should be used for
 * providing/changing Entities and related data to ExtNetworkService. Also this interface is
 * available only for plug-ins and should be used for configuring network interfaces and routes
 */
public class ExtNetworkControllerBinder extends IExtNetworkControllerBinder.Stub {

    private static final int MAX_API_CALL_DEPTH = 5;
    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger("ExtNetControllerBinder", Constants.PumlTags.TAG_SERVICE);
    private final ExtNetworkServiceBinder mExtNetworkServiceBinder;
    private final EntityManager mEntityManager;
    private final LinkMonitor mLinkMonitor;
    private final IExtnetdClient mClient;
    private final NetworkAgentProvider mNetProvider;
    private final Context mContext;
    private final ThreadPoolExecutor mExecutor;
    private final NetworkPolicyHelper mNetworkPolicyHelper;

    /**
     * ExtNetworkController constructor
     *
     * @param binder {@link ExtNetworkServiceBinder} instance
     * @param entityManager {@link EntityManager} instance
     * @param linkMonitor {@link LinkMonitor} instance
     * @param client {@link IExtnetdClient} interface
     * @param provider {@link NetworkAgentProvider} instance
     */
    public ExtNetworkControllerBinder(
            @NonNull ExtNetworkServiceBinder binder,
            @NonNull EntityManager entityManager,
            @NonNull LinkMonitor linkMonitor,
            @NonNull IExtnetdClient client,
            @NonNull NetworkAgentProvider provider,
            @NonNull Context context,
            @NonNull ThreadPoolExecutor executor,
            @NonNull NetworkPolicyHelper networkPolicyHelper) {
        mExtNetworkServiceBinder = binder;
        mEntityManager = entityManager;
        mLinkMonitor = linkMonitor;
        mClient = client;
        mNetProvider = provider;
        mContext = context;
        mExecutor = executor;
        mNetworkPolicyHelper = networkPolicyHelper;
    }

    /**
     * Add a new Entity to ExtNetworkService
     *
     * @param entity is a new Entity
     * @param controller is a callback for ExtNetworkService to ask plug-in about change state of
     *     the entity
     * @param cb will be called in the end of operation because #addEntity is asynchronous operation
     */
    @Override
    public void addEntity(
            @NonNull Entity entity,
            @Nullable IEntityController controller,
            @NonNull IResultCallback cb) {
        if (isNonNull(entity)) {
            queueExecution(
                    () -> {
                        ResultCode result = mEntityManager.addEntity(entity, controller);
                        onFinish(cb, result, null);
                    },
                    cb);
        } else {
            onFinish(cb, ResultCode.RC_INCORRECT_PARAMETERS, null);
        }
    }

    /**
     * Start monitoring required Link Entity by LinkMonitor
     *
     * @param uuid is an id of required Entity. Entity should have type Link
     * @param callback is callback to process result of operation
     */
    @Override
    public void addLinkMonitoringTarget(
            @NonNull ParcelUuid uuid, @NonNull IResultCallback callback) {
        if (isNonNull(uuid)) {
            queueExecution(
                    () -> {
                        ResultCode result = mLinkMonitor.addLinkMonitoringTarget(uuid);
                        onFinish(callback, result, null);
                    },
                    callback);
        } else {
            onFinish(callback, ResultCode.RC_INCORRECT_PARAMETERS, null);
        }
    }

    /**
     * Stop monitoring required Link Entity by LinkMonitor
     *
     * @param uuid is an id of required Entity. Entity should have type Link
     * @param callback is callback to process result of operation
     */
    @Override
    public void removeLinkMonitoringTarget(
            @NonNull ParcelUuid uuid, @NonNull IResultCallback callback) {
        if (isNonNull(uuid)) {
            queueExecution(
                    () -> {
                        ResultCode result = mLinkMonitor.removeLinkMonitoringTarget(uuid);
                        onFinish(callback, result, null);
                    },
                    callback);
        } else {
            onFinish(callback, ResultCode.RC_INCORRECT_PARAMETERS, null);
        }
    }

    /**
     * Add a new Entity to ExtNetworkService and setup lower entities
     *
     * @param top is a new Entity. It should be Path or PathNode
     * @param lowerIds is list with lower Entities. It is ids of PathNodes and Links
     * @param controller is an Entity Controller to reverse control Entity by ExtNetworkService
     * @param cb is a cb to process result of operation
     */
    @Override
    public void addTopEntity(
            @NonNull Entity top,
            @NonNull List<ParcelUuid> lowerIds,
            @Nullable IEntityController controller,
            @NonNull IResultCallback cb) {
        if (isNonNull(top) && isNonNull(lowerIds)) {
            queueExecution(
                    () -> {
                        ResultCode result = mEntityManager.addTopEntity(top, lowerIds, controller);
                        onFinish(cb, result, null);
                    },
                    cb);
        } else {
            onFinish(cb, ResultCode.RC_INCORRECT_PARAMETERS, null);
        }
    }

    /**
     * Get IExtNetworkServiceBinder
     *
     * @return binder of IExtNetworkServiceBinder
     */
    @Override
    public IExtNetworkServiceBinder getService() {
        return mExtNetworkServiceBinder;
    }

    /**
     * Remove required Entity by id from ExtNetworkService
     *
     * @param uuid is an id of the required Entity
     * @param cb will be called in the then of operation because #removeEntity is an asynchronous
     *     operation
     */
    @Override
    public void removeEntity(@NonNull ParcelUuid uuid, @NonNull IResultCallback cb) {
        queueExecution(
                () -> {
                    ResultCode result = mEntityManager.removeEntity(uuid);
                    onFinish(cb, result, null);
                },
                cb);
    }

    /**
     * Update available state of Entity
     *
     * @param uuid is an id of the required Entity
     * @param available is a new available state
     * @param cb will be called in the end of operation because #setAvailable is an asynchronous
     *     operation
     */
    @Override
    public void setAvailable(
            @NonNull ParcelUuid uuid, boolean available, @NonNull IResultCallback cb) {
        queueExecution(
                () -> {
                    ResultCode result = mEntityManager.setAvailable(uuid, available);
                    onFinish(cb, result, null);
                },
                cb);
    }

    /**
     * Update extra data for Entity by id
     *
     * @param uuid is an id of the required Entity
     * @param key is a key for extra data
     * @param value is a data
     * @param cb will be called in the end of operation because #setExtraData is an asynchronous
     *     operation
     */
    @Override
    public void setExtraData(
            @NonNull ParcelUuid uuid, String key, String value, @NonNull IResultCallback cb) {
        if (key != null) {
            queueExecution(
                    () -> {
                        ResultCode result = mEntityManager.setExtraData(uuid, key, value);
                        onFinish(cb, result, null);
                    },
                    cb);
        } else {
            onFinish(cb, ResultCode.RC_INCORRECT_PARAMETERS, null);
        }
    }

    /**
     * Update flags of Entity
     *
     * @param uuid is an id of required Entity
     * @param flag is a bit mask of flags to be updated
     * @param add true to add, false to remove
     * @param cb will be called in the end of operation because #setFlag is an asynchronous
     *     operation
     */
    @Override
    public void setFlag(
            @NonNull ParcelUuid uuid,
            @NonNull String flag,
            boolean add,
            @NonNull IResultCallback cb) {
        if (isNonNull(flag)) {
            queueExecution(
                    () -> {
                        ResultCode result = mEntityManager.setFlag(uuid, flag, add);
                        onFinish(cb, result, null);
                    },
                    cb);
        } else {
            onFinish(cb, ResultCode.RC_INCORRECT_PARAMETERS, null);
        }
    }

    /**
     * Update available state of Entity without request from EntityController
     *
     * @param uuid is an id of the required Entity
     * @param available is a new available state
     */
    @Override
    public int setAvailableWithoutRequest(@NonNull ParcelUuid uuid, boolean available) {
        return mEntityManager.setAvailableWithoutRequest(uuid, available).getCode();
    }

    /**
     * Update extra data for Entity by id without request from EntityController
     *
     * @param uuid is an id of the required Entity
     * @param key is a key for extra data
     * @param value is a data
     */
    @Override
    public int setExtraDataWithoutRequest(
            @NonNull ParcelUuid uuid, @NonNull String key, String value) {
        ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
        if (isNonNull(key)) {
            result = mEntityManager.setExtraDataWithoutRequest(uuid, key, value);
        }
        return result.getCode();
    }

    /**
     * Update flags of Entity without request from EntityController
     *
     * @param uuid is an id of required Entity
     * @param flag is a bit mask of flags to be updated
     * @param add if true, remove if false
     */
    @Override
    public int setFlagWithoutRequest(@NonNull ParcelUuid uuid, @NonNull String flag, boolean add) {
        ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
        if (isNonNull(flag)) {
            result = mEntityManager.setFlagWithoutRequest(uuid, flag, add);
        }
        return result.getCode();
    }

    /**
     * Add a new network route
     *
     * @param route structure representing route config values
     * @param callback is callback for processing result of operation
     */
    @Override
    public void addRoute(@NonNull LinuxRoute route, @NonNull IResultCallback callback) {
        queueExecution(() -> mClient.addRoute(route, callback), callback);
    }

    /**
     * Remove network route. Opposite method for #addRoute
     *
     * @param route structure representing route config values
     * @param callback is callback for processing result of operation
     * @see #addRoute
     */
    @Override
    public void removeRoute(@NonNull LinuxRoute route, @NonNull IResultCallback callback) {
        queueExecution(() -> mClient.removeRoute(route, callback), callback);
    }

    /**
     * Add a new routing policy rule
     *
     * @param rule structure representing Ip rule parameters
     * @param callback is callback for processing result of operation
     */
    @Override
    public void addIpRule(@NonNull LinuxIpRule rule, @NonNull IResultCallback callback) {
        queueExecution(() -> mClient.addIpRule(rule, callback), callback);
    }

    /**
     * Delete routing policy rule. Opposite method for #addIpRule
     *
     * @param rule structure representing Ip rule parameters
     * @param callback is callback for processing result of operation
     * @see #addIpRule
     */
    @Override
    public void removeIpRule(@NonNull LinuxIpRule rule, @NonNull IResultCallback callback) {
        queueExecution(() -> mClient.removeIpRule(rule, callback), callback);
    }

    /**
     * Add new Vlan interface to the system
     *
     * @param iface is a interface name which should be linked to new vlan interface
     * @param vlanId is an index of new Vlan interface
     * @param callback is a callback method to process result of operation
     */
    @Override
    public void addVlan(@NonNull String iface, int vlanId, @NonNull IResultCallback callback) {
        if (enforceEnsVlanControlPermission("addVlan()")) {
            queueExecution(() -> mClient.addVlan(iface, vlanId, callback), callback);
        } else {
            onFinishPermissionDenied(callback);
        }
    }

    /**
     * Request for add/modify/remove iptables rule
     *
     * @param rule is a descriptor of rule, see IpFilterCommand
     * @param callback is a callback object to process result of operation
     */
    @Override
    public void addIpFilter(@NonNull NetFilterCommand rule, @NonNull IResultCallback callback) {
        queueExecution(() -> mClient.addIpFilter(rule, callback), callback);
    }

    /**
     * Request for add/modify/remove iptables rule
     *
     * @param rule is a descriptor of rule, see IpFilterCommand
     * @param callback is a callback object to process result of operation
     */
    @Override
    public void removeIpFilter(@NonNull NetFilterCommand rule, @NonNull IResultCallback callback) {
        queueExecution(() -> mClient.removeIpFilter(rule, callback), callback);
    }

    /**
     * Remove vlan interface. This is opposite method for #addVlan
     *
     * @param iface is an interface name
     * @param callback is a callback to process result of operation
     */
    @Override
    public void removeVlan(@NonNull String iface, @NonNull IResultCallback callback) {
        if (enforceEnsVlanControlPermission("removeVlan()")) {
            queueExecution(() -> mClient.removeVlan(iface, callback), callback);
        } else {
            onFinishPermissionDenied(callback);
        }
    }

    /**
     * Setup link properties for interface
     *
     * @param props is a LinkProperties
     * @param callback is a callback to process result of operation
     */
    @Override
    public void setLinkProperties(
            @NonNull LinkProperties props, @NonNull IResultCallback callback) {
        IResultCallback netProviderCallback =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int result, String msg) throws RemoteException {
                        if (result == ResultCode.RC_OK.getCode()) {
                            mNetProvider.updateLinkProperties(props.getSystemRepresentation());
                        }
                        callback.onFinish(result, msg);
                    }
                };
        queueExecution(() -> mClient.setLinkProperties(props, netProviderCallback), callback);
    }

    /**
     * Set interface status to up/down
     *
     * @param iface is an interface name
     * @param status is an interface status
     * @param callback is a callback to process result of operation
     */
    @Override
    public void setInterfaceStatus(
            @NonNull String iface, boolean status, @NonNull IResultCallback callback) {
        queueExecution(() -> mClient.setInterfaceStatus(iface, status, callback), callback);
    }

    /**
     * Add ppp connection
     *
     * @param pppConnectionCommand configuration for staring ppp connection
     * @param callback is a callback method to process result of operation
     */
    @Override
    public void addPpp(
            @NonNull PppConnectionCommand pppConnectionCommand, @NonNull IResultCallback callback) {
        if (enforceEnsPppControlPermission("addPpp()")) {
            queueExecution(() -> mClient.addPpp(pppConnectionCommand, callback), callback);
        } else {
            onFinishPermissionDenied(callback);
        }
    }

    /**
     * Remove ppp connection. This is opposite method for #addPpp
     *
     * @param pppId is an id of ppp connection
     * @param callback is a callback to process result of operation
     * @throws SecurityException if permission com.mitsubishielectric.ahu.efw.extnetservice
     *     .permission.MELCO_ENS_PPP_CONTROL is missing
     */
    @Override
    public void removePpp(int pppId, @NonNull IResultCallback callback) {
        if (enforceEnsPppControlPermission("removePpp()")) {
            queueExecution(() -> mClient.removePpp(pppId, callback), callback);
        } else {
            onFinishPermissionDenied(callback);
        }
    }

    /**
     * Set default network policy for particular network type/capabilities.
     *
     * @param type is a network type
     * @param capabilities is a network capabilities
     * @param isBlocked is a default restriction policy value
     * @param callback is a callback to process result of operation
     */
    @Override
    public void setDefaultPolicy(
            int type,
            @NonNull NetworkCapabilities capabilities,
            boolean isBlocked,
            @NonNull IResultCallback callback) {
        queueExecution(
                () -> {
                    int resultCode =
                            mNetworkPolicyHelper.setDefaultPolicy(type, capabilities, isBlocked);
                    onFinish(callback, resultCode, null);
                },
                callback);
    }

    /**
     * Replace list of network policy rules for particular network type/capabilities with the passed
     * one.
     *
     * @param type is a network type
     * @param capabilities is a network capabilities
     * @param rules is a list of required network policy rules
     * @param callback is a callback to process result of operation
     */
    @Override
    public void replacePolicies(
            int type,
            @NonNull NetworkCapabilities capabilities,
            @NonNull List<NetworkPolicyRule> rules,
            @NonNull IResultCallback callback) {
        queueExecution(
                () -> {
                    int resultCode =
                            mNetworkPolicyHelper.replacePolicies(type, capabilities, rules);
                    onFinish(callback, resultCode, null);
                },
                callback);
    }

    /**
     * Sets/clears particular serial modem control flag.
     *
     * @param ttyPath is a path to serial modem device
     * @param flagName is a target modem control flag to change
     * @param flagValue is a representation of modem control flag operation. In case of 'true'
     *     related flag will be set. In case of 'false' flag will be cleared.
     * @param callback is a callback to process result of operation
     */
    @Override
    public void changeModemControlFlag(
            @NonNull String ttyPath,
            @NonNull String flagName,
            boolean flagValue,
            @NonNull IResultCallback callback) {
        queueExecution(
                () -> mClient.changeModemControlFlag(ttyPath, flagName, flagValue, callback),
                callback);
    }

    /**
     * Gets serial modem control flags.
     *
     * @param ttyPath is a path to serial modem device
     * @param callback is a callback to process result of operation. ioctl execution result (flags
     *     values) will be passed by this callback.
     */
    @Override
    public void getModemControlFlags(@NonNull String ttyPath, @NonNull IResultCallback callback) {
        queueExecution(() -> mClient.getModemControlFlags(ttyPath, callback), callback);
    }

    /**
     * Add a new ARP table entry
     *
     * @param arpEntry structure representing ARP table entry
     * @param callback is callback for processing result of operation
     */
    @Override
    public void addArpEntry(@NonNull ArpEntry arpEntry, @NonNull IResultCallback callback) {
        mClient.addArpEntry(arpEntry, callback);
    }

    /**
     * Delete existing ARP table entry. Opposite method for #addArpEntry
     *
     * @param arpEntry structure representing ARP table entry
     * @param callback is callback for processing result of operation
     * @see #addArpEntry
     */
    @Override
    public void removeArpEntry(@NonNull ArpEntry arpEntry, @NonNull IResultCallback callback) {
        mClient.removeArpEntry(arpEntry, callback);
    }

    /**
     * Sets mac address of netwrok interface
     *
     * @param iface network interface name
     * @param macAddr MAC address
     * @param callback is a callback to process result of operation.
     */
    @Override
    public void setMacAddress(
            @NonNull String iface, @NonNull String macAddr, @NonNull IResultCallback callback) {
        mClient.setMacAddress(iface, macAddr, callback);
    }

    /**
     * Sets mtu of network interface
     *
     * @param iface network interface name
     * @param mtu MTU
     * @param callback is a callback to process result of operation.
     */
    @Override
    public void setMtu(@NonNull String iface, @NonNull int mtu, @NonNull IResultCallback callback) {
        mClient.setMtu(iface, mtu, callback);
    }

    private boolean enforceEnsVlanControlPermission(String caller) {
        boolean result = false;
        try {
            mContext.enforceCallingOrSelfPermission(Constants.MELCO_ENS_VLAN_CONTROL, caller);
            result = true;
        } catch (SecurityException e) {
            mLogger.e("Vlan permission denied", e);
            mLogWrapper.i(ENFORCE_ENS_VLAN_CONTROL_PERMISSION, "Vlan permission denied").write();
        }
        return result;
    }

    private boolean enforceEnsPppControlPermission(String caller) {
        boolean result = false;
        try {
            mContext.enforceCallingOrSelfPermission(Constants.MELCO_ENS_PPP_CONTROL, caller);
            result = true;
        } catch (SecurityException e) {
            mLogger.e("Ppp permission denied", e);
            mLogWrapper.i(ENFORCE_ENS_PPP_CONTROL_PERMISSION, "Ppp permission denied").write();
        }
        return result;
    }

    private void onFinishPermissionDenied(IResultCallback callback) {
        onFinish(callback, ResultCode.RC_SECURITY_EXCEPTION, "Permission denied");
    }

    private void queueExecution(Runnable runnable, IResultCallback callback) {
        if (mExecutor.getActiveCount() <= MAX_API_CALL_DEPTH) {
            mExecutor.execute(runnable);
        } else {
            onFinish(callback, ResultCode.RC_ERROR, "Executors are full");
        }
    }

    /** SonarLint WA, force check regardless the annotation */
    private static boolean isNonNull(Object obj) {
        return obj != null;
    }
}
