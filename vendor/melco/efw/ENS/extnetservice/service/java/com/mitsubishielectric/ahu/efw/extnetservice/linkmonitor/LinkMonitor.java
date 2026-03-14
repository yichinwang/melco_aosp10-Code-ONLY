/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.ADDRESS_REMOVED;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.ADDRESS_UPDATED;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.ADD_LINK_MONITORING_TARGET;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.CHANGE_LINK_STATE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.GET_ENTITY;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.INTERFACE_ADDED;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.INTERFACE_LINK_STATE_CHANGED;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.INTERFACE_REMOVED;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.INTERFACE_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.REGISTER_LINK_EVENT_LISTENER;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.REGISTER_OBSERVER_SYSTEM;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.REMOVE_LINK_MONITORING_TARGET;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.SETUP_EXT_NETWORK_CONTROLLER;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.UNREGISTER_LINK_EVENT_LISTENER;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.UNREGISTER_OBSERVER_SYSTEM;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.LinkMonitor.UPDATE_LINKS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNull;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;

import android.annotation.Nullable;
import android.content.Context;
import android.net.INetworkManagementEventObserver;
import android.net.LinkAddress;
import android.net.RouteInfo;
import android.os.IBinder;
import android.os.INetworkManagementService;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.extnetservice.RemoteListenerList;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeExtraDataEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeFlagEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Class used for listen for the system and ExtNetDClient link status events. */
public class LinkMonitor extends INetworkManagementEventObserver.Stub {

    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger(LinkMonitor.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private static final String[] EXCLUDED_INTERFACES = {
        "lo",
        "dummy0",
        "sit0",
        "bond0",
        "p2p0",
        "bonding_masters",
        "wlan0",
        "wlan1",
        "softap0",
        "ip6_vti0",
        "ip6tnl0",
        "ip_vti0"
    };
    private static final String LOG_RETURN_MSG = "return=";
    private static final String LOG_STATUS_MSG = ", status=";
    private static final String LOG_IFNAME_MSG = "ifname=";

    /** The arraymap of interface names to link Entities */
    private final ConcurrentMap<String, Entity> mLinkNameMap = new ConcurrentHashMap<>();

    /** Class list of listeners and generate event */
    private final RemoteListenerList<ILinkEventListener> mListenersList =
            new RemoteListenerList<>();

    /**
     * It is provided by ExtNetworkService and should be used for getting data from
     * ExtNetworkService and registering plugins
     */
    private ExtNetworkManager mExtNetworkManager;

    /** Method get Binder from IExtNetworkControllerBinder */
    private void setupExtNetworkController(IExtNetworkControllerBinder controller) {
        mLogger.d("-> setupExtNetworkController (" + isNull(controller) + ")");
        mLogWrapper.d(SETUP_EXT_NETWORK_CONTROLLER).add(controller).write();
        try {
            IExtNetworkServiceBinder binder = controller.getService();
            if (binder != null) {
                ExtNetworkManager.setBinder(binder.asBinder());
                mExtNetworkManager = ExtNetworkManager.getInstance();
                registerEntityEvent();
            } else {
                mLogger.e("error setupExtNetworkController binder is null");
                mLogWrapper.e(SETUP_EXT_NETWORK_CONTROLLER, "binder is null").write();
            }
        } catch (RemoteException e) {
            mLogger.e("error getBinder remote exception", e);
            mLogWrapper.e(SETUP_EXT_NETWORK_CONTROLLER, "getBinder remote exception", e).write();
        }
    }

    /**
     * Register observer in the system
     *
     * @return true if success, false otherwise
     */
    private boolean registerObserverSystem() {
        mLogger.d("-> registerObserverSystem ()");
        mLogWrapper.d(REGISTER_OBSERVER_SYSTEM).write();
        boolean result = false;
        INetworkManagementService service = getNetworkManagementService();

        if (service != null) {
            try {
                service.registerObserver(this);
                result = true;
            } catch (RemoteException e) {
                mLogger.e("error registerObserverSystem remote exception", e);
                mLogWrapper.e(REGISTER_OBSERVER_SYSTEM, "Remote Exception", e).write();
            }
        } else {
            mLogger.e("error registerObserverSystem network management service is null");
            mLogWrapper.e(REGISTER_OBSERVER_SYSTEM, "Service is null").write();
        }
        mLogger.d("<- registerObserverSystem return:" + result);
        mLogWrapper.d(REGISTER_OBSERVER_SYSTEM, LOG_RETURN_MSG + result).write();
        return result;
    }

    /** Unregister observer in the system */
    private void unregisterObserverSystem() {
        mLogger.d("-> unregisterObserverSystem ()");

        mLogWrapper.d(UNREGISTER_OBSERVER_SYSTEM).write();
        INetworkManagementService service = getNetworkManagementService();
        if (service != null) {
            try {
                service.unregisterObserver(this);
            } catch (RemoteException e) {
                mLogger.e("error unregisterObserverSystem remote exception", e);
                mLogWrapper.e(UNREGISTER_OBSERVER_SYSTEM, "Remote exception").write();
            }
        } else {
            mLogger.e("error unregisterObserverSystem network management service is null");
            mLogWrapper.e(UNREGISTER_OBSERVER_SYSTEM, "Service is null").write();
        }
    }

    /**
     * Method return Entity by ParcelUuid
     *
     * @param uuid of the monitoring target
     * @return entity or null if Entity with required Uuid does not exist
     */
    private Entity getEntityByUuid(ParcelUuid uuid) {
        Entity entity = null;
        if (mExtNetworkManager != null) {
            entity = mExtNetworkManager.getEntity(uuid);
        }
        return entity;
    }

    /**
     * Activates monitoring for the link Entity with specified Uuid
     *
     * @param uuid of the monitoring target
     * @return resultCode - operation result code
     */
    public ResultCode addLinkMonitoringTarget(@Nullable ParcelUuid uuid) {
        mLogger.d("-> addLinkMonitoringTarget (" + shortenUuid(uuid) + ")");
        mLogWrapper.d(ADD_LINK_MONITORING_TARGET).add(shortenUuid(uuid)).write();
        ResultCode result;
        if (uuid != null) {
            Entity entity = getEntityByUuid(uuid);
            if (entity != null) {
                String ifName = entity.getExtraData(Constants.ExtraData.IFNAME);
                if (!TextUtils.isEmpty(ifName)) {
                    mLogger.d("Link monitoring is registered for " + ifName);
                    mLinkNameMap.put(ifName, entity);
                    result = ResultCode.RC_OK;
                } else {
                    result = ResultCode.RC_INTERFACE_NOT_FOUND_BY_ENTITY;
                }
            } else {
                result = ResultCode.RC_ENTITY_NOT_FOUND_BY_UUID;
            }
        } else {
            result = ResultCode.RC_INCORRECT_PARAMETERS;
        }
        mLogger.d(
                "<- addLinkMonitoringTarget return:"
                        + ResultCode.getStringRepresentationFor(result.getCode()));
        mLogWrapper
                .d(
                        ADD_LINK_MONITORING_TARGET,
                        LOG_RETURN_MSG + ResultCode.getStringRepresentationFor(result.getCode()))
                .write();
        return result;
    }

    /**
     * Registers listener for for link status change events, used by plugins
     *
     * @param listener - link status change listener
     * @return resultCode - operation result code
     */
    public int registerLinkEventListener(ILinkEventListener listener, EntityQuery entityQuery) {
        mLogger.d("-> registerLinkEventListener (" + isNull(listener) + "," + entityQuery + ")");
        mLogWrapper
                .d(
                        REGISTER_LINK_EVENT_LISTENER,
                        "listener=" + isNull(listener) + ", query=" + entityQuery)
                .write();
        return mListenersList.registerListener(listener, entityQuery).getCode();
    }

    /**
     * Deactivates monitoring for the link Entity with specified Uuid
     *
     * @param uuid of the monitoring target
     * @return resultCode - operation result code
     */
    public ResultCode removeLinkMonitoringTarget(@Nullable ParcelUuid uuid) {
        mLogger.d("-> removeLinkMonitoringTarget (" + shortenUuid(uuid) + ")");
        mLogWrapper.d(REMOVE_LINK_MONITORING_TARGET).add(shortenUuid(uuid)).write();
        ResultCode result;
        if (uuid != null) {
            Entity entity = getEntityByUuid(uuid);
            mLogger.d("removeLinkMonitoringTarget() called with " + entity);
            mLogWrapper.d(REMOVE_LINK_MONITORING_TARGET, "" + entity).write();
            if (entity != null) {
                String ifName = entity.getExtraData(Constants.ExtraData.IFNAME);
                if (!TextUtils.isEmpty(ifName)) {
                    if (mLinkNameMap.remove(ifName, entity)) {
                        mListenersList.generateEvent(
                                entity, l -> l.onRemoveLinkMonitoringTarget(uuid));
                        result = ResultCode.RC_OK;
                    } else {
                        result = ResultCode.RC_NOTHING_TO_REMOVE;
                    }
                } else {
                    result = ResultCode.RC_INTERFACE_NOT_FOUND_BY_ENTITY;
                }
            } else {
                result = ResultCode.RC_ENTITY_NOT_FOUND_BY_UUID;
            }
        } else {
            result = ResultCode.RC_INCORRECT_PARAMETERS;
        }
        mLogger.d(
                "<- removeLinkMonitoringTarget return:"
                        + ResultCode.getStringRepresentationFor(result.getCode()));
        mLogWrapper
                .d(
                        REMOVE_LINK_MONITORING_TARGET,
                        LOG_RETURN_MSG + ResultCode.getStringRepresentationFor(result.getCode()))
                .write();
        return result;
    }

    /**
     * Removes specified ILinkEventListener from LinkMonitor
     *
     * @param listener - instance of previously registered ILinkEventListener
     * @return resultCode - operation result code
     */
    public int unregisterLinkEventListener(ILinkEventListener listener) {
        mLogger.d("-> unregisterLinkEventListener (" + isNull(listener) + ")");
        mLogWrapper.d(UNREGISTER_LINK_EVENT_LISTENER, "listener=" + isNull(listener)).write();
        return mListenersList.unregisterListener(listener).getCode();
    }

    /** Updates links to the actual state, used in AppResume and AppRestart sequences */
    public void updateLinks() {
        mLogger.d("-> updateLinks ()");
        mLogWrapper.d(UPDATE_LINKS).write();
        Set<String> allInterfaces = mExtNetworkManager.getNetworkInterfaces().keySet();
        allInterfaces.stream()
                .filter(LinkMonitor::isHandledByLinkMonitor)
                .forEach(
                        ifname ->
                                mListenersList.generateEvent(
                                        null, l -> l.onAddUnknownInterface(ifname)));
    }

    /**
     * Interface status change
     *
     * @param ifname interface name
     * @param status status interface
     */
    @Override
    public void interfaceStatusChanged(String ifname, boolean status) {
        mLogger.d("-> interfaceStatusChanged (" + ifname + "," + status + ")");
        mLogWrapper
                .d(INTERFACE_STATUS_CHANGED, LOG_IFNAME_MSG + ifname + LOG_STATUS_MSG + status)
                .write();
        if (!TextUtils.isEmpty(ifname)) {
            changeLinkState(ifname, status);
        } else {
            mLogger.e("interfaceStatusChanged() ifname is empty");
            mLogWrapper.i(INTERFACE_STATUS_CHANGED, "ifname is empty").write();
        }
    }

    /**
     * Interface link state change
     *
     * @param ifname interface name
     * @param status status interface
     */
    @Override
    public void interfaceLinkStateChanged(String ifname, boolean status) {
        mLogger.d("-> interfaceLinkStateChanged (" + ifname + "," + status + ")");
        mLogWrapper
                .d(INTERFACE_LINK_STATE_CHANGED, LOG_IFNAME_MSG + ifname + LOG_STATUS_MSG + status)
                .write();
        if (!TextUtils.isEmpty(ifname)) {
            changeLinkState(ifname, status);
        } else {
            mLogger.e("interfaceLinkStateChanged() ifname is empty");
            mLogWrapper.i(INTERFACE_LINK_STATE_CHANGED, "ifname is empty").write();
        }
    }

    /**
     * Add interface by interface name
     *
     * @param ifname interface name
     */
    @Override
    public void interfaceAdded(String ifname) {
        mLogger.d("-> interfaceAdded (" + ifname + ")");
        mLogWrapper.d(INTERFACE_ADDED).add(ifname, true).write();
        ParcelUuid uuid = getUuidByIfname(ifname);
        if (uuid != null) {
            mListenersList.generateEvent(getEntityByUuid(uuid), l -> l.onAddMonitoringTarget(uuid));
        } else if (!TextUtils.isEmpty(ifname) && isHandledByLinkMonitor(ifname)) {
            mListenersList.generateEvent(null, l -> l.onAddUnknownInterface(ifname));
        }
    }

    /**
     * Remove interface by interface name
     *
     * @param ifname interface name
     */
    @Override
    public void interfaceRemoved(String ifname) {
        mLogger.d("-> interfaceRemoved (" + ifname + ")");
        mLogWrapper.d(INTERFACE_REMOVED).add(ifname, true).write();
        ParcelUuid uuid = getUuidByIfname(ifname);

        removeLinkMonitoringTarget(uuid);

        if (uuid == null && !TextUtils.isEmpty(ifname) && isHandledByLinkMonitor(ifname)) {
            mListenersList.generateEvent(null, l -> l.onRemoveUnknownInterface(ifname));
        }
    }

    /**
     * Add new ip by interface name and ip address
     *
     * @param ifname interface name
     * @param linkAddress ip address data
     */
    @Override
    public void addressUpdated(String ifname, LinkAddress linkAddress) {
        mLogger.d("-> addressUpdated (" + ifname + "," + linkAddress + ")");
        mLogWrapper.d(ADDRESS_UPDATED, LOG_IFNAME_MSG + ifname + ", addr=" + linkAddress).write();
        ParcelUuid uuid = getUuidByIfname(ifname);
        if (isHandledByLinkMonitor(ifname) && uuid != null && linkAddress != null) {
            mListenersList.generateEvent(
                    getEntityByUuid(uuid), l -> l.onIpAddrAttach(uuid, linkAddress));
        } else {
            mListenersList.generateEvent(
                    null, l -> l.onIpAddrAttachUnknownInterface(ifname, linkAddress));
            mLogger.e("addressUpdated ifname:" + ifname + " linkAddress:" + linkAddress);
        }
    }

    /**
     * Delete ip by interface name and ip address
     *
     * @param ifname interface name
     * @param linkAddress ip address data
     */
    @Override
    public void addressRemoved(String ifname, LinkAddress linkAddress) {
        mLogger.d("-> addressRemoved (" + ifname + "," + linkAddress + ")");
        ParcelUuid uuid = getUuidByIfname(ifname);
        if (isHandledByLinkMonitor(ifname) && uuid != null && linkAddress != null) {
            mLogWrapper
                    .d(ADDRESS_REMOVED, LOG_IFNAME_MSG + ifname + ", addr=" + linkAddress)
                    .write();
            mListenersList.generateEvent(
                    getEntityByUuid(uuid), l -> l.onIpAddrDetach(uuid, linkAddress));
        } else {
            mListenersList.generateEvent(
                    null, l -> l.onIpAddrDetachUnknownInterface(ifname, linkAddress));
            mLogger.e("addressRemoved ifname:" + ifname + " linkAddress:" + linkAddress);
        }
    }

    @Override
    public void limitReached(String limitName, String ifname) {
        // not used
    }

    @Override
    public void interfaceClassDataActivityChanged(String label, boolean active, long tsNanos) {
        // not used
    }

    @Override
    public void interfaceDnsServerInfo(String ifname, long lifetime, String[] servers) {
        // not used
    }

    @Override
    public void routeUpdated(RouteInfo routeInfo) {
        // not used
    }

    @Override
    public void routeRemoved(RouteInfo routeInfo) {
        // not used
    }

    /**
     * Get Entity by interface
     *
     * @param ifname interface
     * @return entity
     */
    private Entity getEntity(String ifname) {
        Entity entity = null;
        if (!TextUtils.isEmpty(ifname)) {
            entity = mLinkNameMap.get(ifname);
            if (entity == null) {
                mLogger.e("->getEntity() entity for " + ifname + " is not registered");
                mLogWrapper.i(GET_ENTITY, "Not found entity for " + ifname).write();
            }
        }
        return entity;
    }

    /**
     * Change link state by interface name
     *
     * @param ifname interface name
     * @param status status interface
     */
    protected void changeLinkState(String ifname, boolean status) {
        mLogger.d("-> changeLinkState (" + ifname + "," + status + ")");
        mLogWrapper.d(CHANGE_LINK_STATE, LOG_IFNAME_MSG + ifname + LOG_STATUS_MSG + status).write();
        if (isHandledByLinkMonitor(ifname)) {
            ParcelUuid uuid = getUuidByIfname(ifname);
            if (uuid != null) {
                mListenersList.generateEvent(
                        getEntityByUuid(uuid), l -> l.onChangeLinkState(uuid, status));
            } else {
                mListenersList.generateEvent(
                        null, l -> l.onChangeLinkStateUnknownInterface(ifname, status));
            }
        }
    }

    /**
     * Method register observer in system
     *
     * @param controller is an instance of IExtNetworkControllerBinder
     */
    public boolean onStart(IExtNetworkControllerBinder controller) {
        setupExtNetworkController(controller);
        return registerObserverSystem();
    }

    /** Deinitialize LinkMonitor observer */
    public void onStop() {
        unregisterObserverSystem();
        removeAllLinkMonitoringTargets();
    }

    /** Reinitialize LinkMonitor observer */
    public void onResumeRestart() {
        registerObserverSystem();
        updateLinks();
    }

    /** Method register listener to track the state of the entity */
    private void registerEntityEvent() {
        IEntityEventListener iEntityEventListener =
                new IEntityEventListener.Stub() {
                    @Override
                    public void onAdd(ParcelUuid parcelUuid) {
                        // not used
                    }

                    @Override
                    public void onRemove(ParcelUuid parcelUuid) {
                        removeLinkMonitoringTarget(parcelUuid);
                    }

                    @Override
                    public void onAvailableChange(
                            ParcelUuid parcelUuid, ChangeAvailableEvent changeAvailableEvent) {
                        // not used
                    }

                    @Override
                    public void onExtraDataChange(
                            ParcelUuid parcelUuid, ChangeExtraDataEvent changeExtraDataEvent) {
                        // not used
                    }

                    @Override
                    public void onFlagChange(
                            ParcelUuid parcelUuid, ChangeFlagEvent changeFlagEvent) {
                        // not used
                    }
                };
        EntityQuery entityQuery = new EntityQuery().eqType(Entity.EntityType.LINK);
        mExtNetworkManager.registerEntityEventListener(iEntityEventListener, entityQuery);
    }

    /**
     * Get system service INetworkManagementService
     *
     * @return INetworkManagementService
     */
    protected INetworkManagementService getNetworkManagementService() {
        IBinder iBinderService = ServiceManager.getService(Context.NETWORKMANAGEMENT_SERVICE);
        return INetworkManagementService.Stub.asInterface(iBinderService);
    }

    /**
     * Get uuid by ifname
     *
     * @param ifname interface name
     * @return uuid
     */
    private ParcelUuid getUuidByIfname(String ifname) {
        ParcelUuid uuid = null;
        Entity entity = getEntity(ifname);
        if (entity != null) {
            uuid = Utils.getParcelUuid(entity);
        }
        return uuid;
    }

    /**
     * Unconditionally removes all link monitoring targets, this action initiates sequence that
     * removes all associated entities and eventually the NetworkAgent. Used in the onAppStop
     * sequence
     */
    private void removeAllLinkMonitoringTargets() {
        List<ParcelUuid> uuids = new ArrayList<>();
        for (Entity e : mLinkNameMap.values()) {
            uuids.add(e.getId());
        }
        uuids.forEach(this::removeLinkMonitoringTarget);
    }

    private static boolean isHandledByLinkMonitor(String iface) {
        return !Arrays.asList(EXCLUDED_INTERFACES).contains(iface);
    }
}
