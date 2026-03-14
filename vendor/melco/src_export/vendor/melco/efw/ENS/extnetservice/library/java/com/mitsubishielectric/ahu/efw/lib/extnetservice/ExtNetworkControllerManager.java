/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isEmpty;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNonNull;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNull;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.quote;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenInstanceOutput;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.net.NetworkCapabilities;
import android.net.NetworkPolicyRule;
import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.support.annotation.RequiresPermission;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import java.util.List;

/**
 * ExtNetworkManager inherit IExtNetworkControllerBinder and it is proxy for binder but with a
 * friendly interface and with correct processing all exceptional situations. In case if in method
 * one of the parameters is null then callback will be called immediately with {@link
 * ResultCode#RC_INCORRECT_PARAMETERS}
 */
public final class ExtNetworkControllerManager implements IExtNetworkControllerBinder {

    private static final Logger mLogger =
            new Logger(
                    ExtNetworkControllerManager.class.getSimpleName(),
                    Constants.PumlTags.TAG_CLIENT);

    private static IBinder sBinder;
    private static ExtNetworkControllerManager sInstance;
    private IExtNetworkControllerBinder mInterface;

    private static final String CB_STRING = "Callback";
    private static final String IFACE_STRING = "Iface";

    /**
     * Private constructor. Instance of this class can be obtained using only singleton pattern.
     *
     * @param iBinder iBinder is bit an instance of ExtNetworkControllerManager, It should be
     *     IExtNetworkControllerBinder instead
     */
    private ExtNetworkControllerManager(@NonNull IBinder iBinder) {
        mLogger.d("ExtNetworkControllerManager(iBinder: " + isNull(iBinder) + ")");
        setInterface(iBinder);
    }

    /**
     * Static method. Saves IBinder instance for later use.
     *
     * @param iBinder iBinder is bit an instance of ExtNetworkControllerManager, It should be
     *     IExtNetworkControllerBinder instead
     */
    public static void setBinder(@NonNull IBinder iBinder) {
        mLogger.d("setBinder(iBinder: " + isNull(iBinder) + ")");
        synchronized (ExtNetworkControllerManager.class) {
            sBinder = iBinder;
            if (sInstance != null) {
                sInstance.setInterface(iBinder);
            }
        }
    }

    /**
     * Static method. Returns manager instance using singleton pattern.
     *
     * @return ExtNetworkControllerManager instance
     */
    @NonNull
    public static synchronized ExtNetworkControllerManager getInstance() {
        mLogger.d("getInstance()");
        if (sInstance == null) {
            mLogger.d("getInstance(): sInstance=null");
            sInstance = new ExtNetworkControllerManager(sBinder);
        }

        return sInstance;
    }

    /**
     * Creates interface instance
     *
     * @param iBinder IBinder instance of the IExtNetworkControllerBinder
     */
    private void setInterface(@NonNull IBinder iBinder) {
        mLogger.d("setInterface(iBinder: " + shortenInstanceOutput(iBinder) + ")");
        if (iBinder instanceof IExtNetworkControllerBinder) {
            mInterface = (IExtNetworkControllerBinder) iBinder;
        } else {
            mInterface = IExtNetworkControllerBinder.Stub.asInterface(iBinder);
        }
    }

    /**
     * Add a new Entity to ExtNetworkService
     *
     * @param entity is a new Entity
     * @param controller is a callback for ExtNetworkService to ask plugin about change state of the
     *     entity
     * @param callback will be called in the end of operation because #addEntity is asynchronous
     *     operation
     * @throws IllegalArgumentException if callback or entity parameter is null
     */
    @Override
    public void addEntity(
            @NonNull Entity entity,
            @Nullable IEntityController controller,
            @NonNull IResultCallback callback) {
        mLogger.d(
                "addEntity(entity: "
                        + entity
                        + isControllerNull(controller)
                        + isCallbackNull(callback)
                        + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(entity, "Entity");

        int result = callBinder(b -> b.addEntity(entity, controller, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Start monitoring required Link Entity by LinkMonitor
     *
     * @param uuid is an id of required Entity. Entity should have type Link
     * @param callback is callback to process result of operation
     * @throws IllegalArgumentException if callback or uuid parameter is null
     */
    @Override
    public void addLinkMonitoringTarget(
            @NonNull ParcelUuid uuid, @NonNull IResultCallback callback) {
        mLogger.d(
                "addLinkMonitoringTarget(uuid: "
                        + shortenUuid(uuid)
                        + isCallbackNull(callback)
                        + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(uuid, "UUID");

        int result = callBinder(b -> b.addLinkMonitoringTarget(uuid, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Stop monitoring required Link Entity by LinkMonitor
     *
     * @param uuid is an id of required Entity. Entity should have type Link
     * @param callback is callback to process result of operation
     * @throws IllegalArgumentException if callback or uuid parameter is null
     */
    @Override
    public void removeLinkMonitoringTarget(
            @NonNull ParcelUuid uuid, @NonNull IResultCallback callback) {
        mLogger.d(
                "removeLinkMonitoringTarget(uuid: "
                        + shortenUuid(uuid)
                        + isCallbackNull(callback)
                        + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(uuid, "UUID");

        int result = callBinder(b -> b.removeLinkMonitoringTarget(uuid, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Add a new Entity to ExtNetworkService and setup lower entities
     *
     * @param top is a new Entity. It should be Path or PathNode
     * @param lowerIds is list with lower Entities. It is ids of PathNodes and Links
     * @param controller is an Entity Controller to reverse control Entity by ExtNetworkService
     * @param callback is a callback to process result of operation
     * @throws IllegalArgumentException if callback, top or lowerIds parameter is null
     */
    @Override
    public void addTopEntity(
            @NonNull Entity top,
            @NonNull List<ParcelUuid> lowerIds,
            @Nullable IEntityController controller,
            @NonNull IResultCallback callback) {
        mLogger.d(
                "addTopEntity(top: "
                        + top
                        + " lowerIds: "
                        + isEmpty(lowerIds)
                        + isControllerNull(controller)
                        + isCallbackNull(callback)
                        + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(top, "Top Entity");
        throwIfNull(lowerIds, "Lower ID list");

        int result = callBinder(b -> b.addTopEntity(top, lowerIds, controller, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Get IExtNetworkServiceBinder
     *
     * @return binder of IExtNetworkServiceBinder
     */
    @Override
    @Nullable
    public IExtNetworkServiceBinder getService() {
        IExtNetworkServiceBinder result = null;
        if (mInterface != null) {
            try {
                result = mInterface.getService();
            } catch (RemoteException e) {
                mLogger.e("error getService remote exception", e);
            }
        }

        mLogger.d("getService() return " + isNull(result));
        return result;
    }

    /**
     * Remove required Entity by id from ExtNetworkService
     *
     * @param uuid is an id of the required Entity
     * @param callback will be called in the then of operation because #removeEntity is an
     *     asynchronous operation
     * @throws IllegalArgumentException if callback or uuid parameter is null
     */
    @Override
    public void removeEntity(@NonNull ParcelUuid uuid, @NonNull IResultCallback callback) {
        mLogger.d("removeEntity(uuid: " + shortenUuid(uuid) + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(uuid, "UUID");

        int result = callBinder(b -> b.removeEntity(uuid, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Update available state of Entity
     *
     * @param uuid is an id of the required Entity
     * @param available is a new available state
     * @param callback will be called in the end of operation because #setAvailable is an
     *     asynchronous operation
     * @throws IllegalArgumentException if callback or uuid parameter is null
     */
    @Override
    public void setAvailable(
            @NonNull ParcelUuid uuid, boolean available, @NonNull IResultCallback callback) {
        mLogger.d(
                "setAvailable(uuid: "
                        + shortenUuid(uuid)
                        + " available: "
                        + available
                        + isCallbackNull(callback)
                        + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(uuid, "UUID");

        int result = callBinder(b -> b.setAvailable(uuid, available, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Update extra data for Entity by id
     *
     * @param uuid is an id of the required Entity
     * @param key is a key for extra data
     * @param value is a data
     * @param callback will be called in the end of operation because #setExtraData is an
     *     asynchronous operation
     * @throws IllegalArgumentException if callback, uuid or key parameter is null
     */
    @Override
    public void setExtraData(
            @NonNull ParcelUuid uuid,
            @NonNull String key,
            @Nullable String value,
            @NonNull IResultCallback callback) {
        mLogger.d(
                "setExtraData(uuid: "
                        + shortenUuid(uuid)
                        + " key: "
                        + key
                        + " value: "
                        + value
                        + isCallbackNull(callback)
                        + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(uuid, "UUID");
        throwIfNull(key, "Extradata key");

        int result = callBinder(b -> b.setExtraData(uuid, key, value, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Update flags of Entity
     *
     * @param uuid is an id of required Entity
     * @param flag is a bit mask of flags to be updated
     * @param callback will be called in the end of operation because #setFlag is an asynchronous
     *     operation
     * @throws IllegalArgumentException if callback, uuid or flag parameter is null
     */
    @Override
    public void setFlag(
            @NonNull ParcelUuid uuid,
            @NonNull String flag,
            boolean add,
            @NonNull IResultCallback callback) {
        mLogger.d(
                "setFlag(uuid: "
                        + shortenUuid(uuid)
                        + " flag: "
                        + isNull(flag)
                        + " add: "
                        + add
                        + isCallbackNull(callback)
                        + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(uuid, "UUID");
        throwIfNull(flag, "Extradata flag");

        int result = callBinder(b -> b.setFlag(uuid, flag, add, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Add a new network route
     *
     * @param route - structure representing config values
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback or route parameter is null
     */
    @Override
    public void addRoute(@NonNull LinuxRoute route, @NonNull IResultCallback callback) {
        mLogger.d("addRoute(route: " + quote(route) + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(route, "Route object");

        int result = callBinder(b -> b.addRoute(route, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Remove network route. Opposite method for #addRoute
     *
     * @param route structure representing config values
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback or route parameter is null
     * @see #addRoute
     */
    @Override
    public void removeRoute(@NonNull LinuxRoute route, @NonNull IResultCallback callback) {
        mLogger.d("removeRoute(route: " + quote(route) + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(route, "Route object");

        int result = callBinder(b -> b.removeRoute(route, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Add a new routing policy rule
     *
     * @param rule structure representing Ip rule parameters
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback or rule parameter is null
     */
    @Override
    public void addIpRule(@NonNull LinuxIpRule rule, @NonNull IResultCallback callback) {
        mLogger.d("addIpRule(rule: " + quote(rule) + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(rule, "IP rule");

        int result = callBinder(b -> b.addIpRule(rule, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Delete routing policy rule. Opposite method for #addIpRule
     *
     * @param rule structure representing Ip rule parameters
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback or rule parameter is null
     * @see #addIpRule
     */
    @Override
    public void removeIpRule(@NonNull LinuxIpRule rule, @NonNull IResultCallback callback) {
        mLogger.d("removeIpRule(" + quote(rule) + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(rule, "IP rule");

        int result = callBinder(b -> b.removeIpRule(rule, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Add new Vlan interface to the system
     *
     * @param iface is a interface name which should be linked to new vlan interface
     * @param vlanId is an index of new Vlan interface
     * @param callback is a callback method to process result of operation
     * @throws IllegalArgumentException if callback or iface parameter is null
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_VLAN_CONTROL is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_VLAN_CONTROL)
    @Override
    public void addVlan(@NonNull String iface, int vlanId, @NonNull IResultCallback callback) {
        mLogger.d(
                "addVlan(iface: " + iface + " vlanId: " + vlanId + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(iface, IFACE_STRING);

        int result = callBinder(b -> b.addVlan(iface, vlanId, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Request for add/modify/remove iptables rule
     *
     * @param rule is a descriptor of rule, see {@link NetFilterCommand}
     * @param callback is a callback object to process result of operation
     * @throws IllegalArgumentException if callback or rule parameter is null
     */
    @Override
    public void addIpFilter(@NonNull NetFilterCommand rule, @NonNull IResultCallback callback) {
        mLogger.d("addIpFilter(rule: " + quote(rule) + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(rule, "Filter rule");

        int result = callBinder(b -> b.addIpFilter(rule, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Request for remove iptables rule
     *
     * @param rule is a descriptor of rule, see {@link NetFilterCommand}
     * @param callback is a callback object to process result of operation
     * @throws IllegalArgumentException if callback or rule parameter is null
     */
    @Override
    public void removeIpFilter(@NonNull NetFilterCommand rule, @NonNull IResultCallback callback) {
        mLogger.d("removeIpFilter(rule: " + quote(rule) + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(rule, "Filter rule");

        int result = callBinder(b -> b.removeIpFilter(rule, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Remove vlan interface. This is opposite method for #addVlan
     *
     * @param iface is an interface name
     * @param callback is a callback to process result of operation
     * @throws IllegalArgumentException if callback or iface parameter is null
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_VLAN_CONTROL is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_VLAN_CONTROL)
    @Override
    public void removeVlan(@NonNull String iface, @NonNull IResultCallback callback) {
        mLogger.d("removeVlan(iface: " + iface + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(iface, IFACE_STRING);

        int result = callBinder(b -> b.removeVlan(iface, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Setup link properties for interface.
     *
     * @param props is a LinkProperties
     * @param callback is a callback to process result of operation
     * @throws IllegalArgumentException if callback or props parameter is null
     */
    @Override
    public void setLinkProperties(
            @NonNull LinkProperties props, @NonNull IResultCallback callback) {
        mLogger.d("setLinkProperties(props: " + props + isCallbackNull(callback) + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(props, "Link properties");

        int result = callBinder(b -> b.setLinkProperties(props, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Set interface status to up/down
     *
     * @param iface is an interface name
     * @param status is an interface status
     * @param callback is a callback to process result of operation
     * @throws IllegalArgumentException if callback or iface parameter is null
     */
    @Override
    public void setInterfaceStatus(
            @NonNull String iface, boolean status, @NonNull IResultCallback callback) {
        mLogger.d(
                "setInterfaceStatus(iface: "
                        + iface
                        + " status: "
                        + status
                        + isCallbackNull(callback)
                        + ")");
        throwIfNull(callback, CB_STRING);
        throwIfNull(iface, IFACE_STRING);

        int result = callBinder(b -> b.setInterfaceStatus(iface, status, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Method return binder
     *
     * @return binder
     */
    @Override
    public IBinder asBinder() {
        mLogger.d("asBinder() return " + isNull(sBinder));
        return sBinder;
    }

    /**
     * Update available state of Entity
     *
     * @param uuid is an id of the required Entity
     * @param available is a new available state
     * @return {@link ResultCode} integer representation
     */
    @Override
    public int setAvailableWithoutRequest(@NonNull ParcelUuid uuid, boolean available) {
        mLogger.d(
                "setAvailableWithoutRequest(uuid: "
                        + shortenUuid(uuid)
                        + " available: "
                        + available
                        + ")");

        return isNonNull(uuid)
                ? callBinder(b -> b.setAvailableWithoutRequest(uuid, available))
                : ResultCode.RC_INCORRECT_PARAMETERS.getCode();
    }

    /**
     * Update extra data for Entity by id
     *
     * @param uuid is an id of the required Entity
     * @param key is a key for extra data
     * @param value is a data, null can be used for removing the key
     * @return {@link ResultCode} integer representation
     */
    @Override
    public int setExtraDataWithoutRequest(
            @NonNull ParcelUuid uuid, @NonNull String key, @Nullable String value) {
        mLogger.d(
                "setExtraDataWithoutRequest(uuid: "
                        + shortenUuid(uuid)
                        + " key: "
                        + key
                        + " value: "
                        + value
                        + ")");

        int result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();

        if (isNonNull(uuid) && isNonNull(key)) {
            result = callBinder(b -> b.setExtraDataWithoutRequest(uuid, key, value));
        }

        return result;
    }

    /**
     * Update flags of Entity
     *
     * @param uuid is an id of required Entity
     * @param flag is a bit mask of flags to be updated
     * @param add is a new flag state
     * @return {@link ResultCode} integer representation
     */
    @Override
    public int setFlagWithoutRequest(@NonNull ParcelUuid uuid, @NonNull String flag, boolean add) {
        mLogger.d(
                "setFlagWithoutRequest(uuid: "
                        + shortenUuid(uuid)
                        + " flag: "
                        + isNull(flag)
                        + " add: "
                        + add
                        + ")");

        int result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();

        if (isNonNull(uuid) && isNonNull(flag)) {
            result = callBinder(b -> b.setFlagWithoutRequest(uuid, flag, add));
        }

        return result;
    }

    /**
     * Add a new ARP table entry
     *
     * @param arpEntry structure representing ARP table entry
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback or arpEntry parameter is null
     */
    @Override
    public void addArpEntry(@NonNull ArpEntry arpEntry, @NonNull IResultCallback callback) {
        mLogger.d("addArpEntry(" + arpEntry + isCallbackNull(callback) + ")");
        throwIfNull(arpEntry, "ArpEntry");
        throwIfNull(callback, CB_STRING);

        int result = callBinder(b -> b.addArpEntry(arpEntry, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Delete existing ARP table entry. Opposite method for #addArpEntry
     *
     * @param arpEntry structure representing ARP table entry
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback or arpEntry parameter is null
     * @see #addArpEntry
     */
    @Override
    public void removeArpEntry(@NonNull ArpEntry arpEntry, @NonNull IResultCallback callback) {
        mLogger.d("removeArpEntry(" + arpEntry + isCallbackNull(callback) + ")");
        throwIfNull(arpEntry, "ArpEntry");
        throwIfNull(callback, CB_STRING);

        int result = callBinder(b -> b.removeArpEntry(arpEntry, callback));

        notifyCallbackIfExceptionCaught(result, callback);
    }

    public interface BinderInvoker {
        void invoke(IExtNetworkControllerBinder binder) throws RemoteException;
    }

    public int callBinder(BinderInvoker b) {
        int result = ResultCode.RC_OK.getCode();
        if (mInterface == null) {
            result = ResultCode.RC_BINDER_IS_NULL.getCode();
        } else {
            try {
                b.invoke(mInterface);
            } catch (DeadObjectException e) {
                mLogger.e("DeadObjectException: ", e);
                result = ResultCode.RC_BINDER_IS_DEAD.getCode();
            } catch (RemoteException e) {
                mLogger.e("RemoteException: ", e);
                result = ResultCode.RC_REMOTE_EXCEPTION.getCode();
            }
        }
        return result;
    }

    /**
     * Add ppp connection
     *
     * @param pppConnectionCommand configuration for staring ppp connection
     * @param callback is a callback method to process result of operation
     * @throws IllegalArgumentException if callback or pppConnectionCommand parameter is null
     */
    @RequiresPermission(Constants.MELCO_ENS_PPP_CONTROL)
    @Override
    public void addPpp(
            @NonNull PppConnectionCommand pppConnectionCommand, @NonNull IResultCallback callback) {
        mLogger.d("addPpp(" + quote(pppConnectionCommand) + isCallbackNull(callback));
        throwIfNull(pppConnectionCommand, "PPP connection command");
        throwIfNull(callback, CB_STRING);

        int result = callBinder(b -> b.addPpp(pppConnectionCommand, callback));
        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Remove ppp connection. This is opposite method for #addPpp
     *
     * @param pppId is an id of ppp connection
     * @param callback is a callback to process result of operation
     * @throws IllegalArgumentException if callback or props parameter is null
     * @throws SecurityException if permission
     *     com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_PPP_CONTROL is missing
     */
    @RequiresPermission(Constants.MELCO_ENS_PPP_CONTROL)
    @Override
    public void removePpp(int pppId, @NonNull IResultCallback callback) {
        mLogger.d("removePpp(pppId: " + pppId + isCallbackNull(callback));
        throwIfNull(callback, CB_STRING);

        int result = callBinder(b -> b.removePpp(pppId, callback));
        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Set default network policy for particular network type/capabilities.
     *
     * @param type is a network type
     * @param capabilities is a network capabilities
     * @param isBlocked is a default restriction policy value
     * @param callback is a callback to process result of operation
     * @throws IllegalArgumentException if callback or capabilities parameter is null
     */
    @Override
    public void setDefaultPolicy(
            int type,
            @NonNull NetworkCapabilities capabilities,
            boolean isBlocked,
            @NonNull IResultCallback callback) {
        mLogger.d(
                "setDefaultPolicy(type: "
                        + type
                        + " caps: "
                        + capabilities
                        + " blocked: "
                        + isBlocked
                        + isCallbackNull(callback));
        throwIfNull(capabilities, "Network caps");
        throwIfNull(callback, CB_STRING);

        int result = callBinder(b -> b.setDefaultPolicy(type, capabilities, isBlocked, callback));
        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Replace list of network policy rules for particular network type/capabilities with the passed
     * one.
     *
     * @param type is a network type
     * @param capabilities is a network capabilities
     * @param rules is a list of required network policy rules
     * @param callback is a callback to process result of operation
     * @throws IllegalArgumentException if callback, capabilities or rules parameter is null
     */
    @Override
    public void replacePolicies(
            int type,
            @NonNull NetworkCapabilities capabilities,
            @NonNull List<NetworkPolicyRule> rules,
            @NonNull IResultCallback callback) {
        mLogger.d(
                "replacePolicies(type: "
                        + type
                        + " caps: "
                        + capabilities
                        + " rules: "
                        + isEmpty(rules)
                        + isCallbackNull(callback));
        throwIfNull(capabilities, "Network caps");
        throwIfNull(rules, "NetworkPolicyRules");
        throwIfNull(callback, CB_STRING);

        int result = callBinder(b -> b.replacePolicies(type, capabilities, rules, callback));
        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Sets/clears particular serial modem control flag.
     *
     * @param ttyPath is a path to serial modem device
     * @param flagName is a target modem control flag to change
     * @param flagValue is a representation of modem control flag operation. In case of 'true'
     *     related flag will be set. In case of 'false' flag will be cleared.
     * @param callback is a callback to process result of operation
     * @throws IllegalArgumentException if callback, ttyPath or flagName parameter is null
     */
    @Override
    public void changeModemControlFlag(
            @NonNull String ttyPath,
            @NonNull String flagName,
            boolean flagValue,
            @NonNull IResultCallback callback) {
        mLogger.d(
                "changeModemControlFlag(tty: "
                        + ttyPath
                        + " flag: "
                        + flagName
                        + " value: "
                        + flagValue
                        + isCallbackNull(callback));
        throwIfNull(ttyPath, "TTY path");
        throwIfNull(flagName, "Flag name");
        throwIfNull(callback, CB_STRING);

        int result =
                callBinder(b -> b.changeModemControlFlag(ttyPath, flagName, flagValue, callback));
        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Gets serial modem control flags.
     *
     * @param ttyPath is a path to serial modem device
     * @param callback is a callback to process result of operation. ioctl execution result (flags
     *     values) will be passed by this callback.
     * @throws IllegalArgumentException if callback or ttyPath parameter is null
     */
    @Override
    public void getModemControlFlags(@NonNull String ttyPath, @NonNull IResultCallback callback) {
        mLogger.d("getModemControlFlags(tty: " + ttyPath + isCallbackNull(callback));
        throwIfNull(ttyPath, "TTY path");
        throwIfNull(callback, CB_STRING);

        int result = callBinder(b -> b.getModemControlFlags(ttyPath, callback));
        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Sets mac address of network interface
     *
     * @param iface network interface name
     * @param macAddr MAC address
     * @param callback is a callback to process result of operation.
     */
    @Override
    public void setMacAddress(
            @NonNull String iface, @NonNull String macAddr, @NonNull IResultCallback callback) {
        mLogger.d("setMacAddress(iface: " + iface + " mac: " + macAddr + isCallbackNull(callback));
        throwIfNull(iface, "Iface");
        throwIfNull(macAddr, "MacAddr");
        throwIfNull(callback, CB_STRING);
        int result = callBinder(b -> b.setMacAddress(iface, macAddr, callback));
        notifyCallbackIfExceptionCaught(result, callback);
    }

    /**
     * Sets mtu of network interface
     *
     * @param iface network interface name
     * @param mtu MTU
     * @param callback is a callback to process result of operation.
     */
    @Override
    public void setMtu(@NonNull String iface, int mtu, @NonNull IResultCallback callback) {
        mLogger.d("setMTU(iface: " + iface + " mac: " + mtu + isCallbackNull(callback));
        throwIfNull(iface, "Iface");
        throwIfNull(mtu, "MTU");
        throwIfNull(callback, CB_STRING);
        int result = callBinder(b -> b.setMtu(iface, mtu, callback));
        notifyCallbackIfExceptionCaught(result, callback);
    }

    @NonNull
    public static String isCallbackNull(@Nullable IResultCallback callback) {
        return " cb: " + isNull(callback);
    }

    @NonNull
    public static String isControllerNull(@Nullable IEntityController controller) {
        return " ctrl: " + isNull(controller);
    }

    private void notifyCallbackIfExceptionCaught(int status, IResultCallback cb) {
        if (status != ResultCode.RC_OK.getCode()) {
            try {
                cb.onFinish(status, "Method is failed");
            } catch (RemoteException e) {
                mLogger.e("Exception: ", e);
            }
        }
    }

    /** Method throw exception if object is null */
    private static void throwIfNull(@Nullable Object object, @NonNull String objectType) {
        if (object == null) {
            throw new IllegalArgumentException(objectType + " is null");
        }
    }

    /** Method throw exception if intVal <= 0 */
    private static void throwIfNull(int intVal, @NonNull String objectType) {
        if (intVal <= 0) {
            throw new IllegalArgumentException(objectType + " is ivalid: " + intVal);
        }
    }
}
