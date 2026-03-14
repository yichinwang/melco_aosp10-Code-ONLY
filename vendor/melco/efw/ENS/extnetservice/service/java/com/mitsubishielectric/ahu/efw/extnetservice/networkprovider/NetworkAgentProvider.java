/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.networkprovider;

import static android.net.ConnectivityManager.getNetworkTypeName;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.GET_NETWORK_SCORE_FROM_ENTITY;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.ON_ADD;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.ON_AVAILABLE_CHANGE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.ON_EXTRA_DATA_CHANGE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.ON_FLAG_CHANGE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.ON_REMOVE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.REGISTER_NETWORK_REQUEST;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.REMOVE_AGENT;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.UNREGISTER_ALL_NETWORK_AGENTS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.UNREGISTER_NETWORK_CALLBACK;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.UPDATE_LINK_PROPERTIES;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkAgentProvider.UPDATE_NETWORK_AGENTS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.createNetworkCapabilities;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNull;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.packBits;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenInstanceOutput;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;

import android.annotation.NonNull;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.ConnectivityManager.NetworkCallback;
import android.net.Network;
import android.net.NetworkAgent;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkMisc;
import android.net.NetworkRequest;
import android.os.Looper;
import android.os.Message;
import android.os.ParcelUuid;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeExtraDataEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeFlagEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties.RouteType;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import libcore.net.InetAddressUtils;

public final class NetworkAgentProvider extends IEntityEventListener.Stub {

    private static final int BASE_SCORE = 50;
    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger(NetworkAgentProvider.class.getSimpleName(), Constants.PumlTags.TAG_SERVICE);
    private final ExtNetworkServiceBinder mExtNetServiceBinder;
    private final Context mContext;
    private final Map<ParcelUuid, ExtNetworkAgent> mNetworkAgents = new ArrayMap<>();

    private static final String MSG_UUID_NULL = "UUID equals null";
    private static final String MSG_NETAGENT_NOTREG = "There are no registered networkAgents";
    private static final String MSG_ENTITY_NULL = "Can not get Entity by received UUID";

    /**
     * Initialize new instance of NetworkAgentProvider
     *
     * @param serviceBinder is an instance of {@link
     *     com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder}
     * @param context service context
     */
    public NetworkAgentProvider(
            @NonNull ExtNetworkServiceBinder serviceBinder, @NonNull Context context) {
        mLogger.d(
                "-> ctor(iBinder="
                        + isNull(serviceBinder)
                        + " context="
                        + shortenInstanceOutput(context)
                        + ")");
        mExtNetServiceBinder = serviceBinder;
        mContext = context;
    }

    /**
     * Implementation of IEntityEventListener#onAdd method. EntityManger notifies manager about new
     * Path Entity and manger will register a new NetworkAgent in the system for it.
     *
     * @param uuid is an id of the new Path
     */
    @Override
    public void onAdd(@NonNull ParcelUuid uuid) {
        mLogger.d("-> onAdd(uuid=" + shortenUuid(uuid) + ")");
        mLogWrapper.d(ON_ADD).add(uuid).write();
        final Entity entity = mExtNetServiceBinder.getEntity(uuid);
        if (entity != null) {
            mLogger.d("onAdd. Path availability: " + entity.isAvailable());
            if (entity.isAvailable()) {
                buildNetworkAgent(entity);
            } else {
                mLogger.d(
                        "Entity "
                                + entity
                                + " is not ready for NetworkAgent building. "
                                + "Waiting for onAvailableChange(true) event.");
            }
        } else {
            mLogger.e(MSG_ENTITY_NULL);
            mLogWrapper.w(ON_ADD, MSG_ENTITY_NULL).write();
        }
    }

    private void buildNetworkAgent(@NonNull Entity entity) {
        final int networkType = Utils.getIntFromEntityExtraData(entity, ExtraData.NETWORK_TYPE);
        final String ifname = entity.getExtraData(ExtraData.IFNAME);
        final int networkSubtype = Constants.NetworkSubtypeFlags.UNRESTRICTED.getMask();

        if (TextUtils.isEmpty(ifname)) {
            mLogger.e("Error interface name isn't set in ExtraData");
        } else if (networkType == Constants.INT_ERROR_VALUE) {
            mLogger.e("Error parsing network type for " + entity.getName());
        } else if (networkSubtype == Constants.INT_ERROR_VALUE) {
            mLogger.e("Error parsing network subtype for " + entity.getName());
        } else {
            int resultCode =
                    mExtNetServiceBinder.getLinkProperties(
                            ifname,
                            new ILinkPropertiesCallback.Stub() {
                                @Override
                                public void onLinkPropertiesRetrieve(LinkProperties extLinkProps) {
                                    NetworkInfo info =
                                            new NetworkInfo(
                                                    networkType,
                                                    networkSubtype,
                                                    getNetworkTypeName(networkType),
                                                    entity.getExtraData(ExtraData.NETWORK_NAME));
                                    info.setIsAvailable(entity.isAvailable());
                                    info.setDetailedState(
                                            NetworkInfo.DetailedState.CONNECTED, null, null);
                                    setRoutes(extLinkProps, entity);
                                    setDnsServers(extLinkProps, entity);
                                    registerNetworkAgent(extLinkProps, entity, info);
                                }
                            });
            if (resultCode == ResultCode.RC_OK.getCode()) {
                mLogger.d("getLinkProperties( " + ifname + " ) successfully called");
            } else {
                mLogger.e(
                        "getLinkProperties( "
                                + ifname
                                + " ) error code "
                                + ResultCode.getStringRepresentationFor(resultCode));
            }
            mLogWrapper
                    .d(ON_ADD, "result=" + ResultCode.getStringRepresentationFor(resultCode))
                    .write();
        }
    }

    private void setDnsServers(LinkProperties props, Entity entity) {
        String dnsFromConfig = entity.getExtraData(ExtraData.DNS_SERVERS);
        String dnsFromLowers = getDnsServersFromLowers(entity);
        String dnsString = "";

        mLogger.d(
                "setDnsServers: dnsFromConfig: "
                        + dnsFromConfig
                        + ", dnsFromLowers: "
                        + dnsFromLowers);

        if (!TextUtils.isEmpty(dnsFromLowers)) {
            dnsString = dnsFromLowers;
        }

        if (!TextUtils.isEmpty(dnsFromConfig)) {
            if (!TextUtils.isEmpty(dnsString)) {
                dnsString += " " + dnsFromConfig;
            } else {
                dnsString = dnsFromConfig;
            }
        }

        mLogger.d("setDnsServers: dnsString: " + dnsString);

        if (!TextUtils.isEmpty(dnsString)) {
            String[] dnsRawList = dnsString.split(" ");
            List<InetAddress> dnsList =
                    Arrays.stream(dnsRawList)
                            .map(
                                    dns -> {
                                        InetAddress addr = null;
                                        try {
                                            addr = InetAddressUtils.parseNumericAddress(dns);
                                        } catch (IllegalArgumentException e) {
                                            mLogger.d("addDns(" + dns + "): " + e);
                                        }
                                        return addr;
                                    })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
            props.setDnsServers(dnsList);

            mLogger.d("DNSes: " + props.getDnsServers());
        }
    }

    private String getDnsServersFromLowers(Entity path) {
        String result = "";
        List<Entity> lowers = mExtNetServiceBinder.getLowerEntities(path.getId());
        for (Entity pathNode : lowers) {
            lowers = mExtNetServiceBinder.getLowerEntities(pathNode.getId());
            if (!lowers.isEmpty()) {
                Entity link = lowers.get(0);
                result = link.getExtraData(ExtraData.DNS_SERVERS);
                mLogger.d("DNS servers found: " + result);
                break;
            } else {
                mLogger.d(
                        "Can not get dns servers: Lowers for PATHNODE "
                                + pathNode.getName()
                                + " not found!");
            }
        }

        if (TextUtils.isEmpty(result)) {
            mLogger.d("Can not get dns servers: not found in lowers");
        }
        return result;
    }

    private void setRoutes(LinkProperties props, Entity entity) {
        props.clearRoutes();
        List<LinuxRoute> routes = getRoutesFromLowers(entity);
        for (LinuxRoute r : routes) {
            mLogger.d("Add route: " + r);
            try {
                final String gw = TextUtils.isEmpty(r.getGateway()) ? r.getSrc() : r.getGateway();
                props.addRoute(
                        r.getIpPrefix(),
                        TextUtils.isEmpty(gw) ? null : InetAddress.getByName(gw),
                        props.getInterfaceName(),
                        RouteType.UNICAST);
            } catch (UnknownHostException e) {
                mLogger.d(e.getMessage());
            }
        }
        mLogger.d(entity.getName() + " routes: " + props.getRoutes());
    }

    private List<LinuxRoute> getRoutesFromLowers(Entity path) {
        List<LinuxRoute> result = Collections.emptyList();
        List<Entity> lowers = mExtNetServiceBinder.getLowerEntities(path.getId());

        for (Entity pathNode : lowers) {
            lowers = mExtNetServiceBinder.getLowerEntities(pathNode.getId());
            if (!lowers.isEmpty()) {
                result = lowers.get(0).getExtraData(LinuxRoute.class);
                break;
            } else {
                mLogger.d(
                        "Can not get routes: Lowers for PATHNODE "
                                + pathNode.getName()
                                + " not found!");
            }
        }

        if (result.isEmpty()) {
            mLogger.d("Can not get routes - not found");
        }
        return result;
    }

    private void registerNetworkAgent(
            LinkProperties extLinkProps, Entity entity, NetworkInfo info) {

        NetworkCapabilities caps =
                createNetworkCapabilities(
                        entity.getExtraData(ExtraData.NETWORK_CAPABILITY),
                        entity.getExtraData(ExtraData.NETWORK_TRANSPORT));
        mLogger.d("caps for " + entity.getName() + ":" + caps);
        NetworkCallback networkCallback = registerNetworkRequest(caps);
        android.net.LinkProperties props = extLinkProps.getSystemRepresentation();
        NetworkMisc misc = new NetworkMisc();
        int score = getNetworkScoreFromEntity(entity);
        try {
            ExtNetworkAgent na =
                    new ExtNetworkAgent(
                            props.getInterfaceName(),
                            info,
                            caps,
                            props,
                            score,
                            misc,
                            networkCallback);
            entity.setExtraData(ExtraData.NETWORK_ID, Integer.toString(na.netId));
            mNetworkAgents.put(entity.getId(), na);
        } catch (IllegalArgumentException e) {
            mLogger.e("Registering new NetworkAgent failed: " + e.getMessage());
        }
    }

    private int getNetworkScoreFromEntity(@NonNull Entity entity) {
        mLogger.d("getNetworkScoreFromEntity(" + entity + ")");
        mLogWrapper.d(GET_NETWORK_SCORE_FROM_ENTITY).add(entity).write();
        int result = BASE_SCORE;
        String score = entity.getExtraData(ExtraData.NETWORK_SCORE);
        if (!TextUtils.isEmpty(score)) {
            try {
                result = Integer.decode(score);
            } catch (NumberFormatException e) {
                mLogger.e("Failed to parse network score");
                mLogWrapper
                        .w(GET_NETWORK_SCORE_FROM_ENTITY, "Failed to parse network score")
                        .write();
            }
        } else {
            mLogger.e(entity + " has not NETWORK_SCORE ExtraData");
            mLogWrapper
                    .w(GET_NETWORK_SCORE_FROM_ENTITY, entity + " has not NETWORK_SCORE ExtraData")
                    .write();
        }
        mLogger.d("getNetworkScoreFromEntity result=" + result);
        mLogWrapper.d(GET_NETWORK_SCORE_FROM_ENTITY, "result=" + result).write();
        return result;
    }

    /**
     * Implementation of IEntityEventListener#onRemove method. NetworkAgentProvider will remove
     * NetworkAgent from the system for the removed Path
     *
     * @param uuid is id of the removed Path
     */
    @Override
    public void onRemove(@NonNull ParcelUuid uuid) {
        mLogger.d("-> onRemove(uuid=" + shortenUuid(uuid) + ")");
        mLogWrapper.d(ON_REMOVE).add(uuid).write();
        removeAgent(uuid);
    }

    /**
     * Implementation of IEntityEventListener#onAvailableChange method. NetworkAgentProvider updates
     * NetworkInfo availability and update
     *
     * @param uuid is id of changed Path
     * @param event is a descriptor with changes
     */
    @Override
    public void onAvailableChange(@NonNull ParcelUuid uuid, ChangeAvailableEvent event) {
        mLogger.d("-> onAvailableChange(uuid=" + shortenUuid(uuid) + eventString(event) + ")");
        mLogWrapper.d(ON_AVAILABLE_CHANGE).add(uuid).add(event).write();
        if (event != null) {
            ExtNetworkAgent agent = mNetworkAgents.get(uuid);
            if (agent == null) {
                if (event.isAvailable()) {
                    Entity entity = mExtNetServiceBinder.getEntity(uuid);
                    if (entity != null) {
                        mLogger.d("onAvailableChange. start NetworkAgent building");
                        mLogWrapper.i(ON_AVAILABLE_CHANGE, "start NetworkAgent building").write();
                        buildNetworkAgent(entity);
                    }
                }
            } else {
                if (!event.isAvailable()) {
                    removeAgent(uuid);
                }
            }
        } else {
            mLogger.e("onAvailableChange Err event is null");
            mLogWrapper.i(ON_AVAILABLE_CHANGE, "event is null").write();
        }
    }

    /**
     * Implementation of IEntityEventListener#onExtraDataChange method. NetworkAgentProvider updates
     * NetworkInfo if corresponding extra data has been changed
     *
     * @param uuid is id of changed Path
     * @param event is a descriptor with changes
     */
    @Override
    public void onExtraDataChange(@NonNull ParcelUuid uuid, ChangeExtraDataEvent event) {
        mLogger.d("-> onExtraDataChange(uuid=" + shortenUuid(uuid) + eventString(event) + ")");
        mLogWrapper.d(ON_EXTRA_DATA_CHANGE).add(uuid).add(eventString(event)).write();

        ExtNetworkAgent agent = mNetworkAgents.get(uuid);
        if (event != null && agent != null) {
            if (ExtraData.NETWORK_CAPABILITY.equals(event.getKey())) {
                int[] transportArrBackup = agent.getCapabilities().getTransportTypes();
                long transportMask = packBits(transportArrBackup);
                String transportStr = Long.toString(transportMask);
                NetworkCapabilities newCaps =
                        createNetworkCapabilities(event.getNewValue(), transportStr);
                agent.setCapabilities(newCaps);
                agent.update();
            } else if (ExtraData.NETWORK_TRANSPORT.equals(event.getKey())) {
                int[] capArrayBackup = agent.getCapabilities().getCapabilities();
                long capMask = packBits(capArrayBackup);
                String capStr = Long.toString(capMask);
                NetworkCapabilities newCaps =
                        createNetworkCapabilities(capStr, event.getNewValue());
                agent.setCapabilities(newCaps);
                agent.update();
            }
        } else {
            mLogger.e("onExtraDataChange Err event is null");
            mLogWrapper.i(ON_EXTRA_DATA_CHANGE, "event is null").write();
        }
    }

    /**
     * Implementation of IEntityEventListener#onFlagChange method. NetworkAgentProvider updates
     * NetworkInfo if corresponding flag has been changed
     *
     * @param uuid is an id of the changed Entity
     * @param event is a descriptor with changes
     */
    @Override
    public void onFlagChange(@NonNull ParcelUuid uuid, ChangeFlagEvent event) {
        mLogger.d("-> onFlagChange(uuid=" + shortenUuid(uuid) + eventString(event) + ")");
        mLogWrapper.d(ON_FLAG_CHANGE).add(uuid).add(eventString(event)).write();
    }

    /**
     * Updates LinkProperties in the system for required Link Entity
     *
     * @param prop is an updated LinkProperties
     */
    public void updateLinkProperties(android.net.LinkProperties prop) {
        mLogger.d("-> updateLinkProperties(prop=" + (prop == null ? "null" : prop) + ")");
        mLogWrapper.d(UPDATE_LINK_PROPERTIES).add(prop).write();
        if (prop != null) {
            final String ifname = prop.getInterfaceName();
            if (!TextUtils.isEmpty(ifname)) {
                ExtNetworkAgent targetAgent =
                        mNetworkAgents.values().stream()
                                .filter(agent -> ifname.equals(agent.getIfname()))
                                .findAny()
                                .orElse(null);
                if (targetAgent != null) {
                    mLogger.d("LinkProperties will be updated for " + ifname);
                    targetAgent.setProperties(prop);
                    targetAgent.update();
                } else {
                    mLogger.d("No match for updateLinkProperties ifname " + ifname);
                    mLogWrapper.d(UPDATE_LINK_PROPERTIES, "No match for ifname " + ifname).write();
                }
            }
        } else {
            mLogger.e("updateLinkProperties error, property is null");
            mLogWrapper.i(UPDATE_LINK_PROPERTIES, "Property is null").write();
        }
    }

    /** Set state for all registered NetworkAgents to disconnected, used for AppStop state */
    public void unregisterAllNetworkAgents() {
        mLogger.d("-> unregisterAllNetworkAgents()");
        mLogWrapper.d(UNREGISTER_ALL_NETWORK_AGENTS).write();
        if (mNetworkAgents.isEmpty()) {
            mLogger.d(MSG_NETAGENT_NOTREG);
            mLogWrapper.d(UNREGISTER_ALL_NETWORK_AGENTS, MSG_NETAGENT_NOTREG).write();
        } else {
            for (ParcelUuid uuid : mNetworkAgents.keySet()) {
                removeAgent(uuid);
            }
        }
    }

    /** Sync all NetworkAgents with their path Entity, used for AppRestart sequence */
    public void updateNetworkAgents() {
        mLogger.d("-> updateNetworkAgents()");
        mLogWrapper.d(UPDATE_NETWORK_AGENTS).write();
        if (mNetworkAgents.isEmpty()) {
            mLogger.d(MSG_NETAGENT_NOTREG);
            mLogWrapper.d(UPDATE_NETWORK_AGENTS, MSG_NETAGENT_NOTREG).write();
        } else {
            mNetworkAgents.forEach((k, v) -> v.update());
        }
    }

    private class ExtNetworkAgent extends NetworkAgent {

        private String mIfname;
        private NetworkInfo mInfo;
        private NetworkCapabilities mCapabilities;
        private android.net.LinkProperties mProperties;
        private NetworkMisc mMisc;
        private int mNetworkScore;
        private NetworkCallback mNetworkCallback;

        ExtNetworkAgent(
                String ifname,
                NetworkInfo info,
                NetworkCapabilities caps,
                android.net.LinkProperties props,
                int networkScore,
                NetworkMisc misc,
                NetworkCallback cb) {

            super(
                    Looper.getMainLooper(),
                    mContext,
                    Constants.PumlTags.TAG_SERVICE,
                    info,
                    caps,
                    props,
                    networkScore,
                    misc);

            mIfname = ifname;
            mInfo = info;
            mCapabilities = caps;
            mProperties = props;
            mNetworkScore = networkScore;
            mMisc = misc;
            mNetworkCallback = cb;
        }

        public String getIfname() {
            return mIfname;
        }

        public NetworkInfo getInfo() {
            return mInfo;
        }

        public void setInfo(NetworkInfo info) {
            mInfo = info;
        }

        public NetworkCapabilities getCapabilities() {
            return mCapabilities;
        }

        public void setCapabilities(NetworkCapabilities capabilities) {
            mCapabilities = capabilities;
        }

        public android.net.LinkProperties getLinkProperties() {
            return mProperties;
        }

        public void setProperties(android.net.LinkProperties properties) {
            mProperties = properties;
        }

        public NetworkMisc getMisc() {
            return mMisc;
        }

        public void setMisc(NetworkMisc misc) {
            mMisc = misc;
        }

        public NetworkCallback getNetworkCallback() {
            return mNetworkCallback;
        }

        @Override
        protected void unwanted() {
            mLogger.e(getIfname() + " NetworkAgent low level connection is lost");
        }

        public void update() {
            super.sendNetworkInfo(mInfo);
            super.sendNetworkCapabilities(mCapabilities);
            super.sendLinkProperties(mProperties);
            super.sendNetworkScore(mNetworkScore);
        }

        @Override
        public void handleMessage(Message msg) {
            try {
                super.handleMessage(msg);
            } catch (RuntimeException e) {
                mLogger.e("ExtNetworkAgent: Exception occurred", e);
            }
        }
    }

    private NetworkCallback registerNetworkRequest(NetworkCapabilities caps) {
        ConnectivityManager cm =
                (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkCallback netCallback = null;
        if (cm != null) {
            NetworkRequest request = new NetworkRequest.Builder().setCapabilities(caps).build();
            netCallback =
                    new NetworkCallback() {
                        @Override
                        public void onAvailable(Network network) {
                            NetworkInfo info = cm.getNetworkInfo(network);
                            mLogger.d("NetworkRequest is satisfied for " + info);
                        }
                    };
            cm.requestNetwork(request, netCallback);
        } else {
            mLogger.d("registerNetworkRequest() - failed to get ConnectivityService");
            mLogWrapper.d(REGISTER_NETWORK_REQUEST, "Failed to get ConnectivityService").write();
        }
        return netCallback;
    }

    private void unregisterNetworkCallback(NetworkCallback cb) {
        ConnectivityManager cm =
                (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cb != null && cm != null) {
            cm.unregisterNetworkCallback(cb);
        } else {
            final String msg = "cb: " + cb + ", cm: " + cm;
            mLogger.d("unregisterNetworkCallback() - " + msg);
            mLogWrapper.d(UNREGISTER_NETWORK_CALLBACK, "Error: " + msg).write();
        }
    }

    private void removeAgent(ParcelUuid uuid) {
        mLogger.d("-> removeNetworkAgent() uuid=" + shortenUuid(uuid));
        mLogWrapper.d(REMOVE_AGENT).add(uuid).write();
        if (mNetworkAgents.isEmpty()) {
            mLogger.d(MSG_NETAGENT_NOTREG);
            mLogWrapper.d(REMOVE_AGENT, MSG_NETAGENT_NOTREG).write();
        } else if (uuid == null) {
            mLogger.d(MSG_UUID_NULL);
            mLogWrapper.e(REMOVE_AGENT, MSG_UUID_NULL).write();
        } else {
            ExtNetworkAgent agent = mNetworkAgents.get(uuid);
            if (agent != null) {
                unregisterNetworkCallback(agent.getNetworkCallback());
                agent.getInfo().setDetailedState(NetworkInfo.DetailedState.DISCONNECTED, "", "");
                agent.update();
                mNetworkAgents.remove(uuid);
                mLogWrapper.d(REMOVE_AGENT, "Removed agent by uuid=" + uuid).write();
            } else {
                mLogger.e("Failed to remove NetworkAgent: UUID not found");
                mLogWrapper
                        .w(REMOVE_AGENT, "Failed to remove NetworkAgent: UUID not found")
                        .write();
            }
        }
    }

    private static String eventString(Object event) {
        return " event=" + (event == null ? "null" : event.toString());
    }
}
