/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

public class LogDogEvEnums {

    public static final int RECORDS_PER_ITEM = 2;

    // NetworkPolicyHelper methods
    public enum NetworkPolicyHelper implements LogDogEvEnumInterface {

        /*setDefaultPolicy(int type, NetworkCapabilities capabilities, boolean isBlockedByDefault)*/
        SET_DEFAULT_POLICY(
                new LogParameter[] {
                    new LogParameter("type", 3, 4),
                    new LogParameter("capabilities", 7, 128),
                    new LogParameter("isBlockedByDefault", 7, 5)
                }),
        /*replacePolicies(int type, NetworkCapabilities capabilities, List<NetworkPolicyRule> rules)*/
        REPLACE_POLICIES(
                new LogParameter[] {
                    new LogParameter("type", 3, 4),
                    new LogParameter("capabilities", 7, 128),
                    new LogParameter("rules", 7, 128)
                });

        private final int mShift = 1;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NetworkPolicyHelper(LogParameter[] value) {
            mParameters = value;
        }

        NetworkPolicyHelper() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ExtNetworkServiceBinder methods
    public enum ExtNetworkServiceBinder implements LogDogEvEnumInterface {

        /*getEntitiesByQuery(EntityQuery entityQuery)*/
        GET_ENTITIES_BY_QUERY(new LogParameter[] {new LogParameter("entityQuery", 7, 128)}),
        /*getEntity(ParcelUuid parcelUuid)*/
        GET_ENTITY(new LogParameter[] {new LogParameter("parcelUuid", 7, 36)}),
        /*getLowerEntities(ParcelUuid parcelUuid)*/
        GET_LOWER_ENTITIES(new LogParameter[] {new LogParameter("parcelUuid", 7, 36)}),
        /*getAllNetworksDeviceInformation()*/
        GET_ALL_NETWORKS_DEVICE_INFORMATION,
        /*getUpperEntities(ParcelUuid parcelUuid)*/
        GET_UPPER_ENTITIES(new LogParameter[] {new LogParameter("parcelUuid", 7, 36)}),
        /*registerEntityEventListener(IEntityEventListener listener, EntityQuery filter)*/
        REGISTER_ENTITY_EVENT_LISTENER(
                new LogParameter[] {
                    new LogParameter("listener", 7, 128), new LogParameter("filter", 7, 128)
                }),
        /*registerLinkEventListener(ILinkEventListener iLinkEventListener, EntityQuery entityQuery)*/
        REGISTER_LINK_EVENT_LISTENER(
                new LogParameter[] {
                    new LogParameter("iLinkEventListener", 7, 128),
                    new LogParameter("entityQuery", 7, 128)
                }),
        /*registerPlugin(IExtNetworkPlugin iExtNetworkPlugin)*/
        REGISTER_PLUGIN(new LogParameter[] {new LogParameter("iExtNetworkPlugin", 7, 128)}),
        /*unregisterEntityEventListener(IEntityEventListener listener)*/
        UNREGISTER_ENTITY_EVENT_LISTENER(new LogParameter[] {new LogParameter("listener", 7, 128)}),
        /*unregisterLinkEventListener(ILinkEventListener iLinkEventListener)*/
        UNREGISTER_LINK_EVENT_LISTENER(
                new LogParameter[] {new LogParameter("iLinkEventListener", 7, 128)}),
        /*updateEntityEventFilter(IEntityEventListener listener, EntityQuery filter)*/
        UPDATE_ENTITY_EVENT_FILTER(
                new LogParameter[] {
                    new LogParameter("listener", 7, 128), new LogParameter("filter", 7, 128)
                }),
        /*getLinkProperties(String iface, ILinkPropertiesCallback iLinkPropertiesCallback)*/
        GET_LINK_PROPERTIES(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("iLinkPropertiesCallback", 7, 128)
                }),
        /*getNetworkInterfaces()*/
        GET_NETWORK_INTERFACES,
        /*enforceEnsAccessPermission(String caller)*/
        ENFORCE_ENS_ACCESS_PERMISSION(new LogParameter[] {new LogParameter("caller", 7, 128)}),
        /*enforceEnsControlPermission(String caller)*/
        ENFORCE_ENS_CONTROL_PERMISSION(new LogParameter[] {new LogParameter("caller", 7, 128)}),
        /*getNetworkDeviceInformation(String ifname)*/
        GET_NETWORK_DEVICE_INFORMATION(new LogParameter[] {new LogParameter("ifname", 7, 128)});

        private final int mShift = 8193;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ExtNetworkServiceBinder(LogParameter[] value) {
            mParameters = value;
        }

        ExtNetworkServiceBinder() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LogMessage methods
    public enum LogMessage implements LogDogEvEnumInterface {

        /*getLogDogCyclicData()*/
        GET_LOG_DOG_CYCLIC_DATA,
        /*getLogLevel()*/
        GET_LOG_LEVEL;

        private final int mShift = 16385;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LogMessage(LogParameter[] value) {
            mParameters = value;
        }

        LogMessage() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LogWrapperImpl methods
    public enum LogWrapperImpl implements LogDogEvEnumInterface {

        /*stopLogging()*/
        STOP_LOGGING,
        /*i(LogDogEvEnumInterface log, String string)*/
        I(new LogParameter[] {new LogParameter("log", 7, 128), new LogParameter("string", 7, 128)}),
        /*d(LogDogEvEnumInterface log)*/
        D(new LogParameter[] {new LogParameter("log", 7, 128)}),
        /*d(LogDogEvEnumInterface log, String string)*/
        D__LE21SG6(
                new LogParameter[] {
                    new LogParameter("log", 7, 128), new LogParameter("string", 7, 128)
                }),
        /*e(LogDogEvEnumInterface log, String string)*/
        E(new LogParameter[] {new LogParameter("log", 7, 128), new LogParameter("string", 7, 128)}),
        /*w(LogDogEvEnumInterface log, String string)*/
        W(new LogParameter[] {new LogParameter("log", 7, 128), new LogParameter("string", 7, 128)}),
        /*e(LogDogEvEnumInterface log, String string, Exception ex)*/
        E__LE21SG6EN9(
                new LogParameter[] {
                    new LogParameter("log", 7, 128),
                    new LogParameter("string", 7, 128),
                    new LogParameter("ex", 7, 128)
                }),
        /*putMessage(LogMessage logMessage)*/
        PUT_MESSAGE(new LogParameter[] {new LogParameter("logMessage", 7, 128)}),
        /*write()*/
        WRITE,
        /*getLogWrapper()*/
        GET_LOG_WRAPPER;

        private final int mShift = 24577;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LogWrapperImpl(LogParameter[] value) {
            mParameters = value;
        }

        LogWrapperImpl() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LogMessageBuilderImpl methods
    public enum LogMessageBuilderImpl implements LogDogEvEnumInterface {

        /*makeOutputPreparations(LogDogEvEnumInterface log)*/
        MAKE_OUTPUT_PREPARATIONS(new LogParameter[] {new LogParameter("log", 7, 128)}),
        /*setDesiredStringSize(String text, int size)*/
        SET_DESIRED_STRING_SIZE(
                new LogParameter[] {
                    new LogParameter("text", 7, 128), new LogParameter("size", 3, 4)
                }),
        /*nextParam()*/
        NEXT_PARAM,
        /*add(int integer)*/
        ADD(new LogParameter[] {new LogParameter("integer", 3, 4)}),
        /*add(boolean bool)*/
        ADD__BN7(new LogParameter[] {new LogParameter("bool", 7, 5)}),
        /*add(String string, boolean useCustomLength)*/
        ADD__SG6BN7(
                new LogParameter[] {
                    new LogParameter("string", 7, 128), new LogParameter("useCustomLength", 7, 5)
                }),
        /*d(String string)*/
        D(new LogParameter[] {new LogParameter("string", 7, 128)}),
        /*add(LinkAddress address)*/
        ADD__LS11(new LogParameter[] {new LogParameter("address", 7, 50)}),
        /*add(ParcelUuid uuid)*/
        ADD__PD10(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*add(ResultCode code)*/
        ADD__RE10(new LogParameter[] {new LogParameter("code", 7, 32)}),
        /*add(NetworkDeviceInformation info)*/
        ADD__NN24(new LogParameter[] {new LogParameter("info", 7, 128)}),
        /*add(ChangeAvailableEvent event)*/
        ADD__CT20(new LogParameter[] {new LogParameter("event", 7, 20)}),
        /*addHashToLog(Object o)*/
        ADD_HASH_TO_LOG(new LogParameter[] {new LogParameter("o", 7, 128)}),
        /*addToString(Object o)*/
        ADD_TO_STRING(new LogParameter[] {new LogParameter("o", 7, 128)}),
        /*add(Object o)*/
        ADD__OT6(new LogParameter[] {new LogParameter("o", 7, 128)}),
        /*write()*/
        WRITE;

        private final int mShift = 32769;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LogMessageBuilderImpl(LogParameter[] value) {
            mParameters = value;
        }

        LogMessageBuilderImpl() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LogCallback methods
    public enum LogCallback implements LogDogEvEnumInterface {

        /*onFinish(int code, String message)*/
        ON_FINISH(
                new LogParameter[] {
                    new LogParameter("code", 3, 4), new LogParameter("message", 7, 128)
                });

        private final int mShift = 40961;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LogCallback(LogParameter[] value) {
            mParameters = value;
        }

        LogCallback() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ExtNetworkControllerBinder methods
    public enum ExtNetworkControllerBinder implements LogDogEvEnumInterface {

        /*addEntity(Entity entity, IEntityController controller, IResultCallback cb)*/
        ADD_ENTITY(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("cb", 7, 8)
                }),
        /*addLinkMonitoringTarget(ParcelUuid uuid, IResultCallback callback)*/
        ADD_LINK_MONITORING_TARGET(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("callback", 7, 8)
                }),
        /*removeLinkMonitoringTarget(ParcelUuid uuid, IResultCallback callback)*/
        REMOVE_LINK_MONITORING_TARGET(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("callback", 7, 8)
                }),
        /*addTopEntity(Entity top, List<ParcelUuid> lowerIds, IEntityController controller, IResultCallback cb)*/
        ADD_TOP_ENTITY(
                new LogParameter[] {
                    new LogParameter("top", 7, 8),
                    new LogParameter("lowerIds", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("cb", 7, 8)
                }),
        /*getService()*/
        GET_SERVICE,
        /*removeEntity(ParcelUuid uuid, IResultCallback cb)*/
        REMOVE_ENTITY(
                new LogParameter[] {new LogParameter("uuid", 7, 36), new LogParameter("cb", 7, 8)}),
        /*setAvailable(ParcelUuid uuid, boolean available, IResultCallback cb)*/
        SET_AVAILABLE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("available", 7, 5),
                    new LogParameter("cb", 7, 8)
                }),
        /*setExtraData(ParcelUuid uuid, String key, String value, IResultCallback cb)*/
        SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128),
                    new LogParameter("cb", 7, 8)
                }),
        /*setFlag(ParcelUuid uuid, String flag, boolean add, IResultCallback cb)*/
        SET_FLAG(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("add", 7, 5),
                    new LogParameter("cb", 7, 8)
                }),
        /*setAvailableWithoutRequest(ParcelUuid uuid, boolean available)*/
        SET_AVAILABLE_WITHOUT_REQUEST(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("available", 7, 5)
                }),
        /*setExtraDataWithoutRequest(ParcelUuid uuid, String key, String value)*/
        SET_EXTRA_DATA_WITHOUT_REQUEST(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*setFlagWithoutRequest(ParcelUuid uuid, String flag, boolean add)*/
        SET_FLAG_WITHOUT_REQUEST(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("add", 7, 5)
                }),
        /*addRoute(LinuxRoute route, IResultCallback callback)*/
        ADD_ROUTE(
                new LogParameter[] {
                    new LogParameter("route", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeRoute(LinuxRoute route, IResultCallback callback)*/
        REMOVE_ROUTE(
                new LogParameter[] {
                    new LogParameter("route", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*addIpRule(LinuxIpRule rule, IResultCallback callback)*/
        ADD_IP_RULE(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeIpRule(LinuxIpRule rule, IResultCallback callback)*/
        REMOVE_IP_RULE(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*addVlan(String iface, int vlanId, IResultCallback callback)*/
        ADD_VLAN(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("vlanId", 3, 4),
                    new LogParameter("callback", 7, 8)
                }),
        /*addIpFilter(NetFilterCommand rule, IResultCallback callback)*/
        ADD_IP_FILTER(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeIpFilter(NetFilterCommand rule, IResultCallback callback)*/
        REMOVE_IP_FILTER(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeVlan(String iface, IResultCallback callback)*/
        REMOVE_VLAN(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*setLinkProperties(LinkProperties props, IResultCallback callback)*/
        SET_LINK_PROPERTIES(
                new LogParameter[] {
                    new LogParameter("props", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*setInterfaceStatus(String iface, boolean status, IResultCallback callback)*/
        SET_INTERFACE_STATUS(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("status", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*removePpp(int pppId, IResultCallback callback)*/
        REMOVE_PPP(
                new LogParameter[] {
                    new LogParameter("pppId", 3, 4), new LogParameter("callback", 7, 8)
                }),
        /*changeModemControlFlag(String ttyPath, String flagName, boolean flagValue, IResultCallback callback)*/
        CHANGE_MODEM_CONTROL_FLAG(
                new LogParameter[] {
                    new LogParameter("ttyPath", 7, 128),
                    new LogParameter("flagName", 7, 128),
                    new LogParameter("flagValue", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*getModemControlFlags(String ttyPath, IResultCallback callback)*/
        GET_MODEM_CONTROL_FLAGS(
                new LogParameter[] {
                    new LogParameter("ttyPath", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*enforceEnsVlanControlPermission(String caller)*/
        ENFORCE_ENS_VLAN_CONTROL_PERMISSION(
                new LogParameter[] {new LogParameter("caller", 7, 128)}),
        /*enforceEnsPppControlPermission(String caller)*/
        ENFORCE_ENS_PPP_CONTROL_PERMISSION(new LogParameter[] {new LogParameter("caller", 7, 128)}),
        /*onFinishPermissionDenied(IResultCallback callback)*/
        ON_FINISH_PERMISSION_DENIED(new LogParameter[] {new LogParameter("callback", 7, 8)}),
        /*queueExecution(Runnable runnable, IResultCallback callback)*/
        QUEUE_EXECUTION(
                new LogParameter[] {
                    new LogParameter("runnable", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*addPpp(PppConnectionCommand pppConnectionCommand, IResultCallback callback)*/
        ADD_PPP(
                new LogParameter[] {
                    new LogParameter("pppConnectionCommand", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*setDefaultPolicy(int type, NetworkCapabilities capabilities, boolean isBlocked, IResultCallback callback)*/
        SET_DEFAULT_POLICY(
                new LogParameter[] {
                    new LogParameter("type", 3, 4),
                    new LogParameter("capabilities", 7, 128),
                    new LogParameter("isBlocked", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*replacePolicies(int type, NetworkCapabilities capabilities, List<NetworkPolicyRule> rules, IResultCallback callback)*/
        REPLACE_POLICIES(
                new LogParameter[] {
                    new LogParameter("type", 3, 4),
                    new LogParameter("capabilities", 7, 128),
                    new LogParameter("rules", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*addArpEntry(ArpEntry arpEntry, IResultCallback callback)*/
        ADD_ARP_ENTRY(
                new LogParameter[] {
                    new LogParameter("arpEntry", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeArpEntry(ArpEntry arpEntry, IResultCallback callback)*/
        REMOVE_ARP_ENTRY(
                new LogParameter[] {
                    new LogParameter("arpEntry", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*setMacAddress(String iface, String macAddr, IResultCallback callback)*/
        SET_MAC_ADDRESS(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("macAddr", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*isNonNull(Object obj)*/
        IS_NON_NULL(new LogParameter[] {new LogParameter("obj", 7, 128)}),
        /*setMtu(String iface, int mtu, IResultCallback callback)*/
        SET_MTU(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("mtu", 3, 4),
                    new LogParameter("callback", 7, 8)
                });

        private final int mShift = 49153;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ExtNetworkControllerBinder(LogParameter[] value) {
            mParameters = value;
        }

        ExtNetworkControllerBinder() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ExtnetdClient methods
    public enum ExtnetdClient implements LogDogEvEnumInterface {

        /*addRoute(LinuxRoute route, IResultCallback callback)*/
        ADD_ROUTE(
                new LogParameter[] {
                    new LogParameter("route", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeRoute(LinuxRoute route, IResultCallback callback)*/
        REMOVE_ROUTE(
                new LogParameter[] {
                    new LogParameter("route", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*routeRunCommand(LinuxRoute route, IResultCallback callback, boolean addFlag)*/
        ROUTE_RUN_COMMAND(
                new LogParameter[] {
                    new LogParameter("route", 7, 128),
                    new LogParameter("callback", 7, 8),
                    new LogParameter("addFlag", 7, 5)
                }),
        /*routeCallback(boolean ret, IResultCallback callback)*/
        ROUTE_CALLBACK(
                new LogParameter[] {
                    new LogParameter("ret", 7, 5), new LogParameter("callback", 7, 8)
                }),
        /*addRouteInternal(RouteInfo info)*/
        ADD_ROUTE_INTERNAL(new LogParameter[] {new LogParameter("info", 7, 128)}),
        /*addIpRule(LinuxIpRule rule, IResultCallback callback)*/
        ADD_IP_RULE(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeIpRule(LinuxIpRule rule, IResultCallback callback)*/
        REMOVE_IP_RULE(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*ipRuleRunCommand(LinuxIpRule rule, IResultCallback callback, boolean addFlag)*/
        IP_RULE_RUN_COMMAND(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128),
                    new LogParameter("callback", 7, 8),
                    new LogParameter("addFlag", 7, 5)
                }),
        /*getAndroidNetIdInteger(String iface)*/
        GET_ANDROID_NET_ID_INTEGER(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*performSetInterfaceStatusCmd(String iface, boolean status)*/
        PERFORM_SET_INTERFACE_STATUS_CMD(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("status", 7, 5)
                }),
        /*insertDhcpRule(String iface)*/
        INSERT_DHCP_RULE(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*runIpManager(String iface)*/
        RUN_IP_MANAGER(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*setLinkProperties(LinkProperties props, IResultCallback callback)*/
        SET_LINK_PROPERTIES(
                new LogParameter[] {
                    new LogParameter("props", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*setInterfaceConfigForProperties(LinkProperties props, String iface)*/
        SET_INTERFACE_CONFIG_FOR_PROPERTIES(
                new LogParameter[] {
                    new LogParameter("props", 7, 128), new LogParameter("iface", 7, 128)
                }),
        /*setDnsServers(LinkProperties props, IResultCallback callback)*/
        SET_DNS_SERVERS(
                new LogParameter[] {
                    new LogParameter("props", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*getLinkProperties(String iface, ILinkPropertiesCallback callback)*/
        GET_LINK_PROPERTIES(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("callback", 7, 128)
                }),
        /*setInterfaceStatus(String iface, boolean status, IResultCallback callback)*/
        SET_INTERFACE_STATUS(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("status", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*getLinkPropsFromState(List<NetworkState> netStates, String iface)*/
        GET_LINK_PROPS_FROM_STATE(
                new LogParameter[] {
                    new LogParameter("netStates", 7, 128), new LogParameter("iface", 7, 128)
                }),
        /*getLinkPropsWithInterfaceConfig(String iface)*/
        GET_LINK_PROPS_WITH_INTERFACE_CONFIG(
                new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*parseForLinkProperties(String iface, LinkProperties props)*/
        PARSE_FOR_LINK_PROPERTIES(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("props", 7, 128)
                }),
        /*getNetworkInterfaces()*/
        GET_NETWORK_INTERFACES,
        /*runCommand(String cmd)*/
        RUN_COMMAND(new LogParameter[] {new LogParameter("cmd", 7, 128)}),
        /*changeIpFilter(NetFilterCommand rule, IResultCallback callback, boolean isAdd)*/
        CHANGE_IP_FILTER(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128),
                    new LogParameter("callback", 7, 8),
                    new LogParameter("isAdd", 7, 5)
                }),
        /*addIpFilter(NetFilterCommand rule, IResultCallback callback)*/
        ADD_IP_FILTER(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeIpFilter(NetFilterCommand rule, IResultCallback callback)*/
        REMOVE_IP_FILTER(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*getAllNetworkDeviceInformation()*/
        GET_ALL_NETWORK_DEVICE_INFORMATION,
        /*getNetworkDeviceInformation(String iface)*/
        GET_NETWORK_DEVICE_INFORMATION(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*addVlan(String iface, int vlanId, IResultCallback callback)*/
        ADD_VLAN(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("vlanId", 3, 4),
                    new LogParameter("callback", 7, 8)
                }),
        /*addVlanProcessCommands(String iface, int vlanId, IResultCallback callback)*/
        ADD_VLAN_PROCESS_COMMANDS(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("vlanId", 3, 4),
                    new LogParameter("callback", 7, 8)
                }),
        /*removeVlan(String iface, IResultCallback callback)*/
        REMOVE_VLAN(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removePpp(int pppId, IResultCallback callback)*/
        REMOVE_PPP(
                new LogParameter[] {
                    new LogParameter("pppId", 3, 4), new LogParameter("callback", 7, 8)
                }),
        /*changeModemControlFlag(String ttyPath, String flagName, boolean flagValue, IResultCallback callback)*/
        CHANGE_MODEM_CONTROL_FLAG(
                new LogParameter[] {
                    new LogParameter("ttyPath", 7, 128),
                    new LogParameter("flagName", 7, 128),
                    new LogParameter("flagValue", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*getModemControlFlags(String ttyPath, IResultCallback callback)*/
        GET_MODEM_CONTROL_FLAGS(
                new LogParameter[] {
                    new LogParameter("ttyPath", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*addPppRunCommand(PppConfig pppConfig, IResultCallback callback)*/
        ADD_PPP_RUN_COMMAND(
                new LogParameter[] {
                    new LogParameter("pppConfig", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removePppRunCommand(int pppId, IResultCallback callback)*/
        REMOVE_PPP_RUN_COMMAND(
                new LogParameter[] {
                    new LogParameter("pppId", 3, 4), new LogParameter("callback", 7, 8)
                }),
        /*pppCallback(boolean ret, int pid, IResultCallback callback)*/
        PPP_CALLBACK(
                new LogParameter[] {
                    new LogParameter("ret", 7, 5),
                    new LogParameter("pid", 3, 4),
                    new LogParameter("callback", 7, 8)
                }),
        /*removeVlanProcessParameters(String iface, IResultCallback callback)*/
        REMOVE_VLAN_PROCESS_PARAMETERS(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeVlanProcessCommands(String iface, IResultCallback callback)*/
        REMOVE_VLAN_PROCESS_COMMANDS(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*getIfaceUpDownCommand(String iface, boolean up)*/
        GET_IFACE_UP_DOWN_COMMAND(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("up", 7, 5)
                }),
        /*printInvalidParamsMessage(LogDogEvEnumInterface log)*/
        PRINT_INVALID_PARAMS_MESSAGE(new LogParameter[] {new LogParameter("log", 7, 128)}),
        /*trySetLinkUpDown(LinkProperties props, String iface, IResultCallback callback)*/
        TRY_SET_LINK_UP_DOWN(
                new LogParameter[] {
                    new LogParameter("props", 7, 128),
                    new LogParameter("iface", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*initDhcp(LinkProperties props, String iface)*/
        INIT_DHCP(
                new LogParameter[] {
                    new LogParameter("props", 7, 128), new LogParameter("iface", 7, 128)
                }),
        /*trySetInterfaceConfigForProperties(LinkProperties props, String iface, IResultCallback callback)*/
        TRY_SET_INTERFACE_CONFIG_FOR_PROPERTIES(
                new LogParameter[] {
                    new LogParameter("props", 7, 128),
                    new LogParameter("iface", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*handlePppRunCommand(PppConnectionCommand pppConnectionCommand, IResultCallback callback)*/
        HANDLE_PPP_RUN_COMMAND(
                new LogParameter[] {
                    new LogParameter("pppConnectionCommand", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*pppConnectRunCommand(PppConnectionCommand pppCommand, IResultCallback cb)*/
        PPP_CONNECT_RUN_COMMAND(
                new LogParameter[] {
                    new LogParameter("pppCommand", 7, 128), new LogParameter("cb", 7, 8)
                }),
        /*pppSecretsRunCommand(PppConnectionCommand pppCommand)*/
        PPP_SECRETS_RUN_COMMAND(new LogParameter[] {new LogParameter("pppCommand", 7, 128)}),
        /*changeModemControlFlagRunCommand(String ttyPath, String flagName, boolean flagValue, IResultCallback callback)*/
        CHANGE_MODEM_CONTROL_FLAG_RUN_COMMAND(
                new LogParameter[] {
                    new LogParameter("ttyPath", 7, 128),
                    new LogParameter("flagName", 7, 128),
                    new LogParameter("flagValue", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*getModemControlFlagsRunCommand(String ttyPath, IResultCallback callback)*/
        GET_MODEM_CONTROL_FLAGS_RUN_COMMAND(
                new LogParameter[] {
                    new LogParameter("ttyPath", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*addPpp(PppConnectionCommand pppConnectionCommand, IResultCallback callback)*/
        ADD_PPP(
                new LogParameter[] {
                    new LogParameter("pppConnectionCommand", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*extnetdCommonCallback(boolean ret, IResultCallback callback)*/
        EXTNETD_COMMON_CALLBACK(
                new LogParameter[] {
                    new LogParameter("ret", 7, 5), new LogParameter("callback", 7, 8)
                }),
        /*addArpEntry(ArpEntry arpEntry, IResultCallback callback)*/
        ADD_ARP_ENTRY(
                new LogParameter[] {
                    new LogParameter("arpEntry", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeArpEntry(ArpEntry arpEntry, IResultCallback callback)*/
        REMOVE_ARP_ENTRY(
                new LogParameter[] {
                    new LogParameter("arpEntry", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*setMacAddress(String iface, String mac, IResultCallback callback)*/
        SET_MAC_ADDRESS(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("mac", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*getMacAddress(String iface)*/
        GET_MAC_ADDRESS(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*getSetMacAddressCommand(String iface, String mac)*/
        GET_SET_MAC_ADDRESS_COMMAND(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("mac", 7, 128)
                }),
        /*modifyArpCommand(ArpEntry entry, IResultCallback callback, boolean addFlag)*/
        MODIFY_ARP_COMMAND(
                new LogParameter[] {
                    new LogParameter("entry", 7, 128),
                    new LogParameter("callback", 7, 8),
                    new LogParameter("addFlag", 7, 5)
                }),
        /*getNdiStringToLog(String iface, NetworkDeviceInformation deviceInfo)*/
        GET_NDI_STRING_TO_LOG(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("deviceInfo", 7, 128)
                }),
        /*setMtu(String iface, int mtu, IResultCallback callback)*/
        SET_MTU(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("mtu", 3, 4),
                    new LogParameter("callback", 7, 8)
                }),
        /*getMtu(String iface)*/
        GET_MTU(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*getSetMtuCommand(String iface, int mtu)*/
        GET_SET_MTU_COMMAND(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("mtu", 3, 4)
                });

        private final int mShift = 57345;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ExtnetdClient(LogParameter[] value) {
            mParameters = value;
        }

        ExtnetdClient() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // CppClient methods
    public enum CppClient implements LogDogEvEnumInterface {

        /*sendcommand(String buf)*/
        SENDCOMMAND(new LogParameter[] {new LogParameter("buf", 7, 128)});

        private final int mShift = 65537;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        CppClient(LogParameter[] value) {
            mParameters = value;
        }

        CppClient() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // EntityControllerManager methods
    public enum EntityControllerManager implements LogDogEvEnumInterface {

        /*setBinder(IEntityController binder)*/
        SET_BINDER(new LogParameter[] {new LogParameter("binder", 7, 8)}),
        /*getInstance()*/
        GET_INSTANCE,
        /*setAvailable(ParcelUuid id, boolean available, RequestType type)*/
        SET_AVAILABLE(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("available", 7, 5),
                    new LogParameter("type", 7, 128)
                }),
        /*setExtraData(ParcelUuid id, String key, String value)*/
        SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*setFlag(ParcelUuid id, String flag, boolean addNotRemove)*/
        SET_FLAG(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("addNotRemove", 7, 5)
                }),
        /*remove(ParcelUuid id, RequestType type)*/
        REMOVE(
                new LogParameter[] {
                    new LogParameter("id", 7, 36), new LogParameter("type", 7, 128)
                }),
        /*invoke(BinderInvoker b)*/
        INVOKE(new LogParameter[] {new LogParameter("b", 7, 128)});

        private final int mShift = 73729;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        EntityControllerManager(LogParameter[] value) {
            mParameters = value;
        }

        EntityControllerManager() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // EntityManager methods
    public enum EntityManager implements LogDogEvEnumInterface {

        /*registerListener(IEntityEventListener listener, EntityQuery filter)*/
        REGISTER_LISTENER(
                new LogParameter[] {
                    new LogParameter("listener", 7, 128), new LogParameter("filter", 7, 128)
                }),
        /*unregisterListener(IEntityEventListener listener)*/
        UNREGISTER_LISTENER(new LogParameter[] {new LogParameter("listener", 7, 128)}),
        /*updateListener(IEntityEventListener listener, EntityQuery filter)*/
        UPDATE_LISTENER(
                new LogParameter[] {
                    new LogParameter("listener", 7, 128), new LogParameter("filter", 7, 128)
                }),
        /*getEntitiesByQuery(EntityQuery query)*/
        GET_ENTITIES_BY_QUERY(new LogParameter[] {new LogParameter("query", 7, 128)}),
        /*getLowerEntities(ParcelUuid topId)*/
        GET_LOWER_ENTITIES(new LogParameter[] {new LogParameter("topId", 7, 36)}),
        /*getUpperEntities(ParcelUuid lowerId)*/
        GET_UPPER_ENTITIES(new LogParameter[] {new LogParameter("lowerId", 7, 36)}),
        /*addEntity(Entity entity, IEntityController controller)*/
        ADD_ENTITY(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8), new LogParameter("controller", 7, 8)
                }),
        /*removeEntity(ParcelUuid id)*/
        REMOVE_ENTITY(new LogParameter[] {new LogParameter("id", 7, 36)}),
        /*addTopEntity(Entity top, List<ParcelUuid> lowers, IEntityController controller)*/
        ADD_TOP_ENTITY(
                new LogParameter[] {
                    new LogParameter("top", 7, 8),
                    new LogParameter("lowers", 7, 8),
                    new LogParameter("controller", 7, 8)
                }),
        /*addTopEntityWithCopyingExtraData(Entity top, ParcelUuid lowerId, IEntityController controller)*/
        ADD_TOP_ENTITY_WITH_COPYING_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("top", 7, 8),
                    new LogParameter("lowerId", 7, 36),
                    new LogParameter("controller", 7, 8)
                }),
        /*setAvailable(ParcelUuid id, boolean available)*/
        SET_AVAILABLE(
                new LogParameter[] {
                    new LogParameter("id", 7, 36), new LogParameter("available", 7, 5)
                }),
        /*setExtraData(ParcelUuid id, String key, String value)*/
        SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*setFlag(ParcelUuid id, String flag, boolean addNotRemove)*/
        SET_FLAG(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("addNotRemove", 7, 5)
                }),
        /*setAvailableWithoutRequest(ParcelUuid id, boolean available)*/
        SET_AVAILABLE_WITHOUT_REQUEST(
                new LogParameter[] {
                    new LogParameter("id", 7, 36), new LogParameter("available", 7, 5)
                }),
        /*setExtraDataWithoutRequest(ParcelUuid id, String key, String value)*/
        SET_EXTRA_DATA_WITHOUT_REQUEST(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*setFlagWithoutRequest(ParcelUuid id, String flag, boolean addNotRemove)*/
        SET_FLAG_WITHOUT_REQUEST(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("addNotRemove", 7, 5)
                }),
        /*setAvailable(ParcelUuid id, boolean available, boolean withRequest)*/
        SET_AVAILABLE__PD10BN7BN7(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("available", 7, 5),
                    new LogParameter("withRequest", 7, 5)
                }),
        /*setExtraData(ParcelUuid id, String key, String value, boolean withRequest)*/
        SET_EXTRA_DATA__PD10SG6SG6BN7(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128),
                    new LogParameter("withRequest", 7, 5)
                }),
        /*setFlag(ParcelUuid id, String flag, boolean addNotRemove, boolean withRequest)*/
        SET_FLAG__PD10SG6BN7BN7(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("addNotRemove", 7, 5),
                    new LogParameter("withRequest", 7, 5)
                }),
        /*setNodeAvailable(Node node, boolean available, RequestType type, boolean withRequest)*/
        SET_NODE_AVAILABLE(
                new LogParameter[] {
                    new LogParameter("node", 7, 128),
                    new LogParameter("available", 7, 5),
                    new LogParameter("type", 7, 128),
                    new LogParameter("withRequest", 7, 5)
                }),
        /*setNodeExtraData(Node node, String key, String value, boolean withRequest)*/
        SET_NODE_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("node", 7, 128),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128),
                    new LogParameter("withRequest", 7, 5)
                }),
        /*setNodeFlag(Node node, String flag, boolean addNotRemove, boolean withRequest)*/
        SET_NODE_FLAG(
                new LogParameter[] {
                    new LogParameter("node", 7, 128),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("addNotRemove", 7, 5),
                    new LogParameter("withRequest", 7, 5)
                }),
        /*removeNode(Node node, RequestType requestType)*/
        REMOVE_NODE(
                new LogParameter[] {
                    new LogParameter("node", 7, 128), new LogParameter("requestType", 7, 128)
                }),
        /*processControllerResultCode(ResultCode rc, Node node)*/
        PROCESS_CONTROLLER_RESULT_CODE(
                new LogParameter[] {
                    new LogParameter("rc", 7, 32), new LogParameter("node", 7, 128)
                }),
        /*getAllEntities()*/
        GET_ALL_ENTITIES;

        private final int mShift = 81921;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        EntityManager(LogParameter[] value) {
            mParameters = value;
        }

        EntityManager() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // DeadObjectListener methods
    public enum DeadObjectListener implements LogDogEvEnumInterface {

        /*binderDied()*/
        BINDER_DIED,
        /*cleanDeadControllers()*/
        CLEAN_DEAD_CONTROLLERS;

        private final int mShift = 90113;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        DeadObjectListener(LogParameter[] value) {
            mParameters = value;
        }

        DeadObjectListener() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // Node methods
    public enum Node implements LogDogEvEnumInterface {

        /*addTopNode(Node node)*/
        ADD_TOP_NODE(new LogParameter[] {new LogParameter("node", 7, 128)}),
        /*removeTopNode(Node node)*/
        REMOVE_TOP_NODE(new LogParameter[] {new LogParameter("node", 7, 128)}),
        /*getEntity()*/
        GET_ENTITY,
        /*getController()*/
        GET_CONTROLLER,
        /*getTopNodes()*/
        GET_TOP_NODES,
        /*getLowerEntities()*/
        GET_LOWER_ENTITIES,
        /*getLowerNodes()*/
        GET_LOWER_NODES,
        /*getUpperEntities()*/
        GET_UPPER_ENTITIES,
        /*isLowerNodeAvailable()*/
        IS_LOWER_NODE_AVAILABLE,
        /*getEntities(Collection<Node> nodes)*/
        GET_ENTITIES(new LogParameter[] {new LogParameter("nodes", 7, 128)});

        private final int mShift = 98305;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        Node(LogParameter[] value) {
            mParameters = value;
        }

        Node() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ExtNetworkService methods
    public enum ExtNetworkService implements LogDogEvEnumInterface {

        /*onBind(Intent intent)*/
        ON_BIND(new LogParameter[] {new LogParameter("intent", 7, 50)}),
        /*subscribeToVehiclePowerService()*/
        SUBSCRIBE_TO_VEHICLE_POWER_SERVICE,
        /*onCreate()*/
        ON_CREATE,
        /*onStartCommand(Intent intent, int flags, int startId)*/
        ON_START_COMMAND(
                new LogParameter[] {
                    new LogParameter("intent", 7, 50),
                    new LogParameter("flags", 3, 4),
                    new LogParameter("startId", 3, 4)
                }),
        /*onDestroy()*/
        ON_DESTROY,
        /*getSystemService(String name)*/
        GET_SYSTEM_SERVICE(new LogParameter[] {new LogParameter("name", 7, 128)}),
        /*registerToEsm(Intent intent)*/
        REGISTER_TO_ESM(new LogParameter[] {new LogParameter("intent", 7, 50)}),
        /*createPlugins()*/
        CREATE_PLUGINS,
        /*registerPlugin(IExtNetworkPlugin plugin)*/
        REGISTER_PLUGIN(new LogParameter[] {new LogParameter("plugin", 7, 128)}),
        /*setupExternalServices(IBinder binder)*/
        SETUP_EXTERNAL_SERVICES(new LogParameter[] {new LogParameter("binder", 7, 8)}),
        /*buildExplicitIntentForEsm()*/
        BUILD_EXPLICIT_INTENT_FOR_ESM,
        /*start()*/
        START,
        /*stop()*/
        STOP,
        /*resume()*/
        RESUME,
        /*restart()*/
        RESTART,
        /*sendVpmIntent(String action)*/
        SEND_VPM_INTENT(new LogParameter[] {new LogParameter("action", 7, 128)});

        private final int mShift = 106497;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ExtNetworkService(LogParameter[] value) {
            mParameters = value;
        }

        ExtNetworkService() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // VehiclePowerManagerListener methods
    public enum VehiclePowerManagerListener implements LogDogEvEnumInterface {

        /*onAppStart()*/
        ON_APP_START,
        /*onAppRestart()*/
        ON_APP_RESTART,
        /*onAppResume()*/
        ON_APP_RESUME,
        /*onAppStop()*/
        ON_APP_STOP,
        /*notifyVps(IVpsNotifier vpsMethod, String logAction)*/
        NOTIFY_VPS(
                new LogParameter[] {
                    new LogParameter("vpsMethod", 7, 128), new LogParameter("logAction", 7, 128)
                });

        private final int mShift = 114689;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        VehiclePowerManagerListener(LogParameter[] value) {
            mParameters = value;
        }

        VehiclePowerManagerListener() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // RemoteListenerList methods
    public enum RemoteListenerList implements LogDogEvEnumInterface {

        /*registerListener(T listener, EntityQuery filter)*/
        REGISTER_LISTENER(
                new LogParameter[] {
                    new LogParameter("listener", 7, 128), new LogParameter("filter", 7, 128)
                }),
        /*unregisterListener(T listener)*/
        UNREGISTER_LISTENER(new LogParameter[] {new LogParameter("listener", 7, 128)}),
        /*generateEvent(Entity entity, OnRemoteConsumer<T> c)*/
        GENERATE_EVENT(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8), new LogParameter("c", 7, 128)
                });

        private final int mShift = 122881;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        RemoteListenerList(LogParameter[] value) {
            mParameters = value;
        }

        RemoteListenerList() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LinkMonitor methods
    public enum LinkMonitor implements LogDogEvEnumInterface {

        /*setupExtNetworkController(IExtNetworkControllerBinder controller)*/
        SETUP_EXT_NETWORK_CONTROLLER(new LogParameter[] {new LogParameter("controller", 7, 8)}),
        /*registerObserverSystem()*/
        REGISTER_OBSERVER_SYSTEM,
        /*unregisterObserverSystem()*/
        UNREGISTER_OBSERVER_SYSTEM,
        /*getEntityByUuid(ParcelUuid uuid)*/
        GET_ENTITY_BY_UUID(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*addLinkMonitoringTarget(ParcelUuid uuid)*/
        ADD_LINK_MONITORING_TARGET(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*registerLinkEventListener(ILinkEventListener listener, EntityQuery entityQuery)*/
        REGISTER_LINK_EVENT_LISTENER(
                new LogParameter[] {
                    new LogParameter("listener", 7, 128), new LogParameter("entityQuery", 7, 128)
                }),
        /*removeLinkMonitoringTarget(ParcelUuid uuid)*/
        REMOVE_LINK_MONITORING_TARGET(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*unregisterLinkEventListener(ILinkEventListener listener)*/
        UNREGISTER_LINK_EVENT_LISTENER(new LogParameter[] {new LogParameter("listener", 7, 128)}),
        /*updateLinks()*/
        UPDATE_LINKS,
        /*interfaceStatusChanged(String ifname, boolean status)*/
        INTERFACE_STATUS_CHANGED(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128), new LogParameter("status", 7, 5)
                }),
        /*interfaceLinkStateChanged(String ifname, boolean status)*/
        INTERFACE_LINK_STATE_CHANGED(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128), new LogParameter("status", 7, 5)
                }),
        /*interfaceAdded(String ifname)*/
        INTERFACE_ADDED(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*interfaceRemoved(String ifname)*/
        INTERFACE_REMOVED(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*addressUpdated(String ifname, LinkAddress linkAddress)*/
        ADDRESS_UPDATED(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128), new LogParameter("linkAddress", 7, 50)
                }),
        /*addressRemoved(String ifname, LinkAddress linkAddress)*/
        ADDRESS_REMOVED(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128), new LogParameter("linkAddress", 7, 50)
                }),
        /*limitReached(String limitName, String ifname)*/
        LIMIT_REACHED(
                new LogParameter[] {
                    new LogParameter("limitName", 7, 128), new LogParameter("ifname", 7, 128)
                }),
        /*interfaceClassDataActivityChanged(String label, boolean active, long tsNanos)*/
        INTERFACE_CLASS_DATA_ACTIVITY_CHANGED(
                new LogParameter[] {
                    new LogParameter("label", 7, 128),
                    new LogParameter("active", 7, 5),
                    new LogParameter("tsNanos", 7, 128)
                }),
        /*interfaceDnsServerInfo(String ifname, long lifetime, String[] servers)*/
        INTERFACE_DNS_SERVER_INFO(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128),
                    new LogParameter("lifetime", 7, 128),
                    new LogParameter("servers", 7, 128)
                }),
        /*routeUpdated(RouteInfo routeInfo)*/
        ROUTE_UPDATED(new LogParameter[] {new LogParameter("routeInfo", 7, 128)}),
        /*routeRemoved(RouteInfo routeInfo)*/
        ROUTE_REMOVED(new LogParameter[] {new LogParameter("routeInfo", 7, 128)}),
        /*getEntity(String ifname)*/
        GET_ENTITY(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*changeLinkState(String ifname, boolean status)*/
        CHANGE_LINK_STATE(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128), new LogParameter("status", 7, 5)
                }),
        /*onStart(IExtNetworkControllerBinder controller)*/
        ON_START(new LogParameter[] {new LogParameter("controller", 7, 8)}),
        /*onStop()*/
        ON_STOP,
        /*onResumeRestart()*/
        ON_RESUME_RESTART,
        /*registerEntityEvent()*/
        REGISTER_ENTITY_EVENT,
        /*getNetworkManagementService()*/
        GET_NETWORK_MANAGEMENT_SERVICE,
        /*getUuidByIfname(String ifname)*/
        GET_UUID_BY_IFNAME(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*removeAllLinkMonitoringTargets()*/
        REMOVE_ALL_LINK_MONITORING_TARGETS,
        /*isHandledByLinkMonitor(String iface)*/
        IS_HANDLED_BY_LINK_MONITOR(new LogParameter[] {new LogParameter("iface", 7, 128)});

        private final int mShift = 131073;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LinkMonitor(LogParameter[] value) {
            mParameters = value;
        }

        LinkMonitor() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NetworkAgentProvider methods
    public enum NetworkAgentProvider implements LogDogEvEnumInterface {

        /*onAdd(ParcelUuid uuid)*/
        ON_ADD(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*buildNetworkAgent(Entity entity)*/
        BUILD_NETWORK_AGENT(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*setDnsServers(LinkProperties props, Entity entity)*/
        SET_DNS_SERVERS(
                new LogParameter[] {
                    new LogParameter("props", 7, 128), new LogParameter("entity", 7, 8)
                }),
        /*setRoutes(LinkProperties props, Entity entity)*/
        SET_ROUTES(
                new LogParameter[] {
                    new LogParameter("props", 7, 128), new LogParameter("entity", 7, 8)
                }),
        /*registerNetworkAgent(LinkProperties extLinkProps, Entity entity, NetworkInfo info)*/
        REGISTER_NETWORK_AGENT(
                new LogParameter[] {
                    new LogParameter("extLinkProps", 7, 128),
                    new LogParameter("entity", 7, 8),
                    new LogParameter("info", 7, 128)
                }),
        /*getNetworkScoreFromEntity(Entity entity)*/
        GET_NETWORK_SCORE_FROM_ENTITY(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*createNetworkCapabilities(String networkCapabilities)*/
        CREATE_NETWORK_CAPABILITIES(
                new LogParameter[] {new LogParameter("networkCapabilities", 7, 128)}),
        /*onRemove(ParcelUuid uuid)*/
        ON_REMOVE(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onAvailableChange(ParcelUuid uuid, ChangeAvailableEvent event)*/
        ON_AVAILABLE_CHANGE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("event", 7, 20)
                }),
        /*onExtraDataChange(ParcelUuid uuid, ChangeExtraDataEvent event)*/
        ON_EXTRA_DATA_CHANGE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("event", 7, 128)
                }),
        /*onFlagChange(ParcelUuid uuid, ChangeFlagEvent event)*/
        ON_FLAG_CHANGE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("event", 7, 128)
                }),
        /*updateLinkProperties(android.net.LinkProperties prop)*/
        UPDATE_LINK_PROPERTIES(new LogParameter[] {new LogParameter("prop", 7, 128)}),
        /*unregisterAllNetworkAgents()*/
        UNREGISTER_ALL_NETWORK_AGENTS,
        /*updateNetworkAgents()*/
        UPDATE_NETWORK_AGENTS,
        /*registerNetworkRequest(NetworkCapabilities caps)*/
        REGISTER_NETWORK_REQUEST(new LogParameter[] {new LogParameter("caps", 7, 128)}),
        /*unregisterNetworkCallback(NetworkCallback cb)*/
        UNREGISTER_NETWORK_CALLBACK(new LogParameter[] {new LogParameter("cb", 7, 128)}),
        /*removeAgent(ParcelUuid uuid)*/
        REMOVE_AGENT(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*eventString(Object event)*/
        EVENT_STRING(new LogParameter[] {new LogParameter("event", 7, 128)}),
        /*getDnsServersFromLowers(Entity path)*/
        GET_DNS_SERVERS_FROM_LOWERS(new LogParameter[] {new LogParameter("path", 7, 8)}),
        /*getRoutesFromLowers(Entity path)*/
        GET_ROUTES_FROM_LOWERS(new LogParameter[] {new LogParameter("path", 7, 8)});

        private final int mShift = 139265;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NetworkAgentProvider(LogParameter[] value) {
            mParameters = value;
        }

        NetworkAgentProvider() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ExtNetworkAgent methods
    public enum ExtNetworkAgent implements LogDogEvEnumInterface {

        /*getIfname()*/
        GET_IFNAME,
        /*getInfo()*/
        GET_INFO,
        /*setInfo(NetworkInfo info)*/
        SET_INFO(new LogParameter[] {new LogParameter("info", 7, 128)}),
        /*getCapabilities()*/
        GET_CAPABILITIES,
        /*setCapabilities(NetworkCapabilities capabilities)*/
        SET_CAPABILITIES(new LogParameter[] {new LogParameter("capabilities", 7, 128)}),
        /*getLinkProperties()*/
        GET_LINK_PROPERTIES,
        /*setProperties(android.net.LinkProperties properties)*/
        SET_PROPERTIES(new LogParameter[] {new LogParameter("properties", 7, 128)}),
        /*getMisc()*/
        GET_MISC,
        /*setMisc(NetworkMisc misc)*/
        SET_MISC(new LogParameter[] {new LogParameter("misc", 7, 128)}),
        /*getNetworkCallback()*/
        GET_NETWORK_CALLBACK,
        /*unwanted()*/
        UNWANTED,
        /*update()*/
        UPDATE,
        /*handleMessage(Message msg)*/
        HANDLE_MESSAGE(new LogParameter[] {new LogParameter("msg", 7, 128)});

        private final int mShift = 147457;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ExtNetworkAgent(LogParameter[] value) {
            mParameters = value;
        }

        ExtNetworkAgent() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ProxiInformationProvider methods
    public enum ProxiInformationProvider implements LogDogEvEnumInterface {

        /*getInstance()*/
        GET_INSTANCE,
        /*getCurrentCarline()*/
        GET_CURRENT_CARLINE,
        /*hasTcu(String tcuVersion)*/
        HAS_TCU(new LogParameter[] {new LogParameter("tcuVersion", 7, 128)}),
        /*getVehicleConfigService()*/
        GET_VEHICLE_CONFIG_SERVICE;

        private final int mShift = 155649;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ProxiInformationProvider(LogParameter[] value) {
            mParameters = value;
        }

        ProxiInformationProvider() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LinkInitHelper methods
    public enum LinkInitHelper implements LogDogEvEnumInterface {

        /*createAndFilterRouteList(Entity link)*/
        CREATE_AND_FILTER_ROUTE_LIST(new LogParameter[] {new LogParameter("link", 7, 8)}),
        /*storeConfigInfoToEntity(IReader networkNode, Entity entity, String ifname, Logger logger)*/
        STORE_CONFIG_INFO_TO_ENTITY(
                new LogParameter[] {
                    new LogParameter("networkNode", 7, 8),
                    new LogParameter("entity", 7, 8),
                    new LogParameter("ifname", 7, 128),
                    new LogParameter("logger", 7, 128)
                }),
        /*storeRouteInfoToEntity(IReader netConfig, Entity link, String ifname, Logger logger)*/
        STORE_ROUTE_INFO_TO_ENTITY(
                new LogParameter[] {
                    new LogParameter("netConfig", 7, 8),
                    new LogParameter("link", 7, 8),
                    new LogParameter("ifname", 7, 128),
                    new LogParameter("logger", 7, 128)
                }),
        /*storeDnsInfoToEntity(IReader netConfig, Entity link, Logger logger)*/
        STORE_DNS_INFO_TO_ENTITY(
                new LogParameter[] {
                    new LogParameter("netConfig", 7, 8),
                    new LogParameter("link", 7, 8),
                    new LogParameter("logger", 7, 128)
                }),
        /*storeDeviceInfoToEntity(IReader network, Entity link, Logger logger)*/
        STORE_DEVICE_INFO_TO_ENTITY(
                new LogParameter[] {
                    new LogParameter("network", 7, 8),
                    new LogParameter("link", 7, 8),
                    new LogParameter("logger", 7, 128)
                });

        private final int mShift = 163841;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LinkInitHelper(LogParameter[] value) {
            mParameters = value;
        }

        LinkInitHelper() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // VlanPluginController methods
    public enum VlanPluginController implements LogDogEvEnumInterface {

        /*addVlanByEntity(Entity entity)*/
        ADD_VLAN_BY_ENTITY(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*removeVlanByParcelUuid(ParcelUuid uuid)*/
        REMOVE_VLAN_BY_PARCEL_UUID(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*matchNetLink(String link, String network, Entity entity)*/
        MATCH_NET_LINK(
                new LogParameter[] {
                    new LogParameter("link", 7, 128),
                    new LogParameter("network", 7, 128),
                    new LogParameter("entity", 7, 8)
                }),
        /*getUuidList(Entity entity)*/
        GET_UUID_LIST(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*createChain(String vlanName, IReader network, String ifname)*/
        CREATE_CHAIN(
                new LogParameter[] {
                    new LogParameter("vlanName", 7, 128),
                    new LogParameter("network", 7, 8),
                    new LogParameter("ifname", 7, 128)
                }),
        /*createLink(String vlanName, IReader network, String ifname)*/
        CREATE_LINK(
                new LogParameter[] {
                    new LogParameter("vlanName", 7, 128),
                    new LogParameter("network", 7, 8),
                    new LogParameter("ifname", 7, 128)
                });

        private final int mShift = 172033;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        VlanPluginController(LogParameter[] value) {
            mParameters = value;
        }

        VlanPluginController() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // AddVlanByEntityCmd methods
    public enum AddVlanByEntityCmd implements LogDogEvEnumInterface {

        /*execute(ExtNetworkControllerManager manager)*/
        EXECUTE(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*rollback(ExtNetworkControllerManager manager)*/
        ROLLBACK(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*toString()*/
        TO_STRING;

        private final int mShift = 180225;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        AddVlanByEntityCmd(LogParameter[] value) {
            mParameters = value;
        }

        AddVlanByEntityCmd() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // VlanEntityListener methods
    public enum VlanEntityListener implements LogDogEvEnumInterface {

        /*onAdd(ParcelUuid parcelUuid)*/
        ON_ADD(new LogParameter[] {new LogParameter("parcelUuid", 7, 36)}),
        /*onRemove(ParcelUuid parcelUuid)*/
        ON_REMOVE(new LogParameter[] {new LogParameter("parcelUuid", 7, 36)}),
        /*processEvent(ParcelUuid parcelUuid, boolean addFlag)*/
        PROCESS_EVENT(
                new LogParameter[] {
                    new LogParameter("parcelUuid", 7, 36), new LogParameter("addFlag", 7, 5)
                });

        private final int mShift = 188417;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        VlanEntityListener(LogParameter[] value) {
            mParameters = value;
        }

        VlanEntityListener() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // VlanPlugin methods
    public enum VlanPlugin implements LogDogEvEnumInterface {

        /*onRegister(IExtNetworkControllerBinder controller)*/
        ON_REGISTER(new LogParameter[] {new LogParameter("controller", 7, 8)}),
        /*setNetworkPolicies(IReader network)*/
        SET_NETWORK_POLICIES(new LogParameter[] {new LogParameter("network", 7, 8)}),
        /*getLinkInfo(IReader network)*/
        GET_LINK_INFO(new LogParameter[] {new LogParameter("network", 7, 8)}),
        /*createPluginReader()*/
        CREATE_PLUGIN_READER,
        /*getPluginConfig()*/
        GET_PLUGIN_CONFIG,
        /*getEntityController()*/
        GET_ENTITY_CONTROLLER,
        /*chainPostActions(ChainHolder chainHolder)*/
        CHAIN_POST_ACTIONS(new LogParameter[] {new LogParameter("chainHolder", 7, 128)}),
        /*registerListeners()*/
        REGISTER_LISTENERS,
        /*addVlanByEntity(Entity entity)*/
        ADD_VLAN_BY_ENTITY(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*checkCustomOptions()*/
        CHECK_CUSTOM_OPTIONS,
        /*getRootLinksQuery()*/
        GET_ROOT_LINKS_QUERY,
        /*removeVlanByEntity(Entity link)*/
        REMOVE_VLAN_BY_ENTITY(new LogParameter[] {new LogParameter("link", 7, 8)});

        private final int mShift = 196609;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        VlanPlugin(LogParameter[] value) {
            mParameters = value;
        }

        VlanPlugin() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ConditionResolver methods
    public enum ConditionResolver implements LogDogEvEnumInterface {

        /*getActiveNetworks(IReader pluginConfig)*/
        GET_ACTIVE_NETWORKS(new LogParameter[] {new LogParameter("pluginConfig", 7, 8)}),
        /*evaluateCondition(IReader parentExpr)*/
        EVALUATE_CONDITION(new LogParameter[] {new LogParameter("parentExpr", 7, 8)}),
        /*logWrongExpressionNode(IReader exprNode)*/
        LOG_WRONG_EXPRESSION_NODE(new LogParameter[] {new LogParameter("exprNode", 7, 8)}),
        /*evaluateParam(IReader param)*/
        EVALUATE_PARAM(new LogParameter[] {new LogParameter("param", 7, 8)}),
        /*validateNetworkNames(List<IReader> networks)*/
        VALIDATE_NETWORK_NAMES(new LogParameter[] {new LogParameter("networks", 7, 128)}),
        /*getName(IReader network)*/
        GET_NAME(new LogParameter[] {new LogParameter("network", 7, 8)}),
        /*isTopologyItemAllowed(IReader topologyItem)*/
        IS_TOPOLOGY_ITEM_ALLOWED(new LogParameter[] {new LogParameter("topologyItem", 7, 8)}),
        /*evaluateNetworkCondition(IReader conditionConf)*/
        EVALUATE_NETWORK_CONDITION(new LogParameter[] {new LogParameter("conditionConf", 7, 8)}),
        /*getConditionName(IReader condition)*/
        GET_CONDITION_NAME(new LogParameter[] {new LogParameter("condition", 7, 8)});

        private final int mShift = 204801;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ConditionResolver(LogParameter[] value) {
            mParameters = value;
        }

        ConditionResolver() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NativeIFEntityListener methods
    public enum NativeIFEntityListener implements LogDogEvEnumInterface {

        /*onAdd(ParcelUuid parcelUuid)*/
        ON_ADD(new LogParameter[] {new LogParameter("parcelUuid", 7, 36)});

        private final int mShift = 212993;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NativeIFEntityListener(LogParameter[] value) {
            mParameters = value;
        }

        NativeIFEntityListener() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NativeIFChainKeeper methods
    public enum NativeIFChainKeeper implements LogDogEvEnumInterface {

        /*createChain(IReader network, NetworkDeviceInformation info, Entity rootLink)*/
        CREATE_CHAIN(
                new LogParameter[] {
                    new LogParameter("network", 7, 8),
                    new LogParameter("info", 7, 128),
                    new LogParameter("rootLink", 7, 8)
                }),
        /*addAllUpperEntities(List<IReader> entities, Set<String> savedNames, IReader secondaryNetwork)*/
        ADD_ALL_UPPER_ENTITIES(
                new LogParameter[] {
                    new LogParameter("entities", 7, 128),
                    new LogParameter("savedNames", 7, 128),
                    new LogParameter("secondaryNetwork", 7, 8)
                }),
        /*addLinkEntity(IReader origin, IReader network, NetworkDeviceInformation info)*/
        ADD_LINK_ENTITY(
                new LogParameter[] {
                    new LogParameter("origin", 7, 8),
                    new LogParameter("network", 7, 8),
                    new LogParameter("info", 7, 128)
                }),
        /*addPathNodeEntities(List<IReader> entities, Set<String> savedNames, IReader secondaryNetwork)*/
        ADD_PATH_NODE_ENTITIES(
                new LogParameter[] {
                    new LogParameter("entities", 7, 128),
                    new LogParameter("savedNames", 7, 128),
                    new LogParameter("secondaryNetwork", 7, 8)
                }),
        /*addPathEntities(List<IReader> entities, Set<String> savedNames)*/
        ADD_PATH_ENTITIES(
                new LogParameter[] {
                    new LogParameter("entities", 7, 128), new LogParameter("savedNames", 7, 128)
                }),
        /*getLink()*/
        GET_LINK,
        /*getEntity(EntityType type)*/
        GET_ENTITY(new LogParameter[] {new LogParameter("type", 7, 128)});

        private final int mShift = 221185;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NativeIFChainKeeper(LogParameter[] value) {
            mParameters = value;
        }

        NativeIFChainKeeper() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NativeIFConfigMatcher methods
    public enum NativeIFConfigMatcher implements LogDogEvEnumInterface {

        /*compare(IReader network, NetworkDeviceInformation device)*/
        COMPARE(
                new LogParameter[] {
                    new LogParameter("network", 7, 8), new LogParameter("device", 7, 128)
                }),
        /*convertToInt(String value)*/
        CONVERT_TO_INT(new LogParameter[] {new LogParameter("value", 7, 128)});

        private final int mShift = 229377;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NativeIFConfigMatcher(LogParameter[] value) {
            mParameters = value;
        }

        NativeIFConfigMatcher() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NativeIFLinkListener methods
    public enum NativeIFLinkListener implements LogDogEvEnumInterface {

        /*onAddUnknownInterface(String ifname)*/
        ON_ADD_UNKNOWN_INTERFACE(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*onRemoveLinkMonitoringTarget(ParcelUuid uuid)*/
        ON_REMOVE_LINK_MONITORING_TARGET(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onChangeLinkState(ParcelUuid uuid, boolean linkStatus)*/
        ON_CHANGE_LINK_STATE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("linkStatus", 7, 5)
                }),
        /*getEntityByUuid(ParcelUuid uuid)*/
        GET_ENTITY_BY_UUID(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onAddMonitoringTarget(ParcelUuid uuid)*/
        ON_ADD_MONITORING_TARGET(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onRemoveUnknownInterface(String ifname)*/
        ON_REMOVE_UNKNOWN_INTERFACE(new LogParameter[] {new LogParameter("ifname", 7, 128)});

        private final int mShift = 237569;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NativeIFLinkListener(LogParameter[] value) {
            mParameters = value;
        }

        NativeIFLinkListener() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NativeIFChainManager methods
    public enum NativeIFChainManager implements LogDogEvEnumInterface {

        /*buildNewChain(IReader network, NetworkDeviceInformation info)*/
        BUILD_NEW_CHAIN(
                new LogParameter[] {
                    new LogParameter("network", 7, 8), new LogParameter("info", 7, 128)
                }),
        /*buildNewChain(IReader network, Entity rootLink)*/
        BUILD_NEW_CHAIN__IR7EY6(
                new LogParameter[] {
                    new LogParameter("network", 7, 8), new LogParameter("rootLink", 7, 8)
                }),
        /*buildNewChain(IReader network, NetworkDeviceInformation info, Entity rootLink)*/
        BUILD_NEW_CHAIN__IR7NN24EY6(
                new LogParameter[] {
                    new LogParameter("network", 7, 8),
                    new LogParameter("info", 7, 128),
                    new LogParameter("rootLink", 7, 8)
                });

        private final int mShift = 245761;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NativeIFChainManager(LogParameter[] value) {
            mParameters = value;
        }

        NativeIFChainManager() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NativeIFPlugin methods
    public enum NativeIFPlugin implements LogDogEvEnumInterface {

        /*onRegister(IExtNetworkControllerBinder controller)*/
        ON_REGISTER(new LogParameter[] {new LogParameter("controller", 7, 8)}),
        /*initNetworkUponLink(IReader network, Entity rootLink)*/
        INIT_NETWORK_UPON_LINK(
                new LogParameter[] {
                    new LogParameter("network", 7, 8), new LogParameter("rootLink", 7, 8)
                }),
        /*registerListeners()*/
        REGISTER_LISTENERS,
        /*initNetworkUponDevice(IReader network, NetworkDeviceInformation info)*/
        INIT_NETWORK_UPON_DEVICE(
                new LogParameter[] {
                    new LogParameter("network", 7, 8), new LogParameter("info", 7, 128)
                }),
        /*initNetwork(IReader network, String message, IntSupplier builder)*/
        INIT_NETWORK(
                new LogParameter[] {
                    new LogParameter("network", 7, 8),
                    new LogParameter("message", 7, 128),
                    new LogParameter("builder", 7, 128)
                }),
        /*initNetworkChain(IReader pluginConf)*/
        INIT_NETWORK_CHAIN(new LogParameter[] {new LogParameter("pluginConf", 7, 8)}),
        /*getPluginConfig()*/
        GET_PLUGIN_CONFIG,
        /*getEntityController()*/
        GET_ENTITY_CONTROLLER,
        /*chainPostActions(ChainHolder chainHolder)*/
        CHAIN_POST_ACTIONS(new LogParameter[] {new LogParameter("chainHolder", 7, 128)}),
        /*getChainHolder()*/
        GET_CHAIN_HOLDER,
        /*setUsbExtraData(ParcelUuid uuid, NetworkDeviceInformation info)*/
        SET_USB_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("info", 7, 128)
                }),
        /*checkCustomOptions()*/
        CHECK_CUSTOM_OPTIONS,
        /*setExtraData(ParcelUuid uuid, String key, String value)*/
        SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*registerPostponedChains()*/
        REGISTER_POSTPONED_CHAINS,
        /*removeEntity(ParcelUuid uuid)*/
        REMOVE_ENTITY(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*tryLockChain()*/
        TRY_LOCK_CHAIN,
        /*unlockChain()*/
        UNLOCK_CHAIN,
        /*doesNetworkRequireRegistration(ParcelUuid uuid)*/
        DOES_NETWORK_REQUIRE_REGISTRATION(new LogParameter[] {new LogParameter("uuid", 7, 36)});

        private final int mShift = 253953;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NativeIFPlugin(LogParameter[] value) {
            mParameters = value;
        }

        NativeIFPlugin() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NativeIFController methods
    public enum NativeIFController implements LogDogEvEnumInterface {

        /*requestSetAvailable(ParcelUuid uuid, boolean available)*/
        REQUEST_SET_AVAILABLE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("available", 7, 5)
                }),
        /*requestSetExtraData(ParcelUuid uuid, String key, String value)*/
        REQUEST_SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*requestSetFlag(ParcelUuid uuid, String flag, boolean addNotRemove)*/
        REQUEST_SET_FLAG(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("addNotRemove", 7, 5)
                }),
        /*requestRemove(ParcelUuid uuid)*/
        REQUEST_REMOVE(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*checkEntityExistInConfig(Entity entity)*/
        CHECK_ENTITY_EXIST_IN_CONFIG(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*isAvailable(String ifname)*/
        IS_AVAILABLE(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*getEntityByUuid(ParcelUuid uuid)*/
        GET_ENTITY_BY_UUID(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*needSwitchState(String ifname, boolean state)*/
        NEED_SWITCH_STATE(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128), new LogParameter("state", 7, 5)
                }),
        /*addLinkMonitoringTarget(Entity entity)*/
        ADD_LINK_MONITORING_TARGET(new LogParameter[] {new LogParameter("entity", 7, 8)});

        private final int mShift = 262145;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NativeIFController(LogParameter[] value) {
            mParameters = value;
        }

        NativeIFController() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PluginInitHelper methods
    public enum PluginInitHelper implements LogDogEvEnumInterface {

        /*registerPlugin(Supplier<IExtNetworkPlugin> creator)*/
        REGISTER_PLUGIN(new LogParameter[] {new LogParameter("creator", 7, 128)}),
        /*register(IExtNetworkPlugin plugin)*/
        REGISTER(new LogParameter[] {new LogParameter("plugin", 7, 128)});

        private final int mShift = 270337;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PluginInitHelper(LogParameter[] value) {
            mParameters = value;
        }

        PluginInitHelper() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // Utils methods
    public enum Utils implements LogDogEvEnumInterface {

        /*isNull(Object object)*/
        IS_NULL(new LogParameter[] {new LogParameter("object", 7, 128)}),
        /*getParcelUuid(Entity entity)*/
        GET_PARCEL_UUID(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*parseIntWithRadix(String string, int radix, int defaultValue)*/
        PARSE_INT_WITH_RADIX(
                new LogParameter[] {
                    new LogParameter("string", 7, 128),
                    new LogParameter("radix", 3, 4),
                    new LogParameter("defaultValue", 3, 4)
                }),
        /*getIntFromStr(String string, int defaultValue)*/
        GET_INT_FROM_STR(
                new LogParameter[] {
                    new LogParameter("string", 7, 128), new LogParameter("defaultValue", 3, 4)
                }),
        /*getIntFromStr(String string)*/
        GET_INT_FROM_STR__SG6(new LogParameter[] {new LogParameter("string", 7, 128)}),
        /*getIntFromHexStr(String string, int defaultValue)*/
        GET_INT_FROM_HEX_STR(
                new LogParameter[] {
                    new LogParameter("string", 7, 128), new LogParameter("defaultValue", 3, 4)
                }),
        /*getIntFromHexStr(String string)*/
        GET_INT_FROM_HEX_STR__SG6(new LogParameter[] {new LogParameter("string", 7, 128)}),
        /*getIntFromEntityExtraData(Entity entity, String key, int defaultValue)*/
        GET_INT_FROM_ENTITY_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("key", 7, 128),
                    new LogParameter("defaultValue", 3, 4)
                }),
        /*getIntFromEntityExtraData(Entity entity, String key)*/
        GET_INT_FROM_ENTITY_EXTRA_DATA__EY6SG6(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8), new LogParameter("key", 7, 128)
                }),
        /*getIntFromEntityExtraDataWithRadix(Entity entity, String key, int radix, int defaultValue)*/
        GET_INT_FROM_ENTITY_EXTRA_DATA_WITH_RADIX(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("key", 7, 128),
                    new LogParameter("radix", 3, 4),
                    new LogParameter("defaultValue", 3, 4)
                }),
        /*getIntFromEntityExtraDataWithRadix(Entity entity, String key, int radix)*/
        GET_INT_FROM_ENTITY_EXTRA_DATA_WITH_RADIX__EY6SG6IT3(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("key", 7, 128),
                    new LogParameter("radix", 3, 4)
                }),
        /*logIfNotOk(int code, Consumer<String> log, String prefix)*/
        LOG_IF_NOT_OK(
                new LogParameter[] {
                    new LogParameter("code", 3, 4),
                    new LogParameter("log", 7, 128),
                    new LogParameter("prefix", 7, 128)
                }),
        /*logIfNotOk(int code, Consumer<String> log)*/
        LOG_IF_NOT_OK__IT3CZ16(
                new LogParameter[] {
                    new LogParameter("code", 3, 4), new LogParameter("log", 7, 128)
                }),
        /*getDecimalCapabilitiesString(IReader network)*/
        GET_DECIMAL_CAPABILITIES_STRING(new LogParameter[] {new LogParameter("network", 7, 8)}),
        /*isUserdebugBuild()*/
        IS_USERDEBUG_BUILD,
        /*fileExists(String path)*/
        FILE_EXISTS(new LogParameter[] {new LogParameter("path", 7, 128)}),
        /*onFinish(IResultCallback cb, int result, String message)*/
        ON_FINISH(
                new LogParameter[] {
                    new LogParameter("cb", 7, 8),
                    new LogParameter("result", 3, 4),
                    new LogParameter("message", 7, 128)
                }),
        /*onFinish(IResultCallback cb, ResultCode result, String message)*/
        ON_FINISH__IK15RE10SG6(
                new LogParameter[] {
                    new LogParameter("cb", 7, 8),
                    new LogParameter("result", 7, 32),
                    new LogParameter("message", 7, 128)
                }),
        /*getRootDocumentNode(String path)*/
        GET_ROOT_DOCUMENT_NODE(new LogParameter[] {new LogParameter("path", 7, 128)}),
        /*getCapsFromCapabilitiesString(String valueSequence)*/
        GET_CAPS_FROM_CAPABILITIES_STRING(
                new LogParameter[] {new LogParameter("valueSequence", 7, 128)}),
        /*getCapsFromSubtypeString(String valueSequence)*/
        GET_CAPS_FROM_SUBTYPE_STRING(
                new LogParameter[] {new LogParameter("valueSequence", 7, 128)}),
        /*getDecimalTransportString(IReader network)*/
        GET_DECIMAL_TRANSPORT_STRING(new LogParameter[] {new LogParameter("network", 7, 8)}),
        /*createNetworkCapabilities(String networkCapabilities, String networkTransport)*/
        CREATE_NETWORK_CAPABILITIES(
                new LogParameter[] {
                    new LogParameter("networkCapabilities", 7, 128),
                    new LogParameter("networkTransport", 7, 128)
                }),
        /*unpackBits(long val)*/
        UNPACK_BITS(new LogParameter[] {new LogParameter("val", 7, 128)}),
        /*packBits(int[] bits)*/
        PACK_BITS(new LogParameter[] {new LogParameter("bits", 7, 128)}),
        /*getTransportFromTransportString(String valueSequence)*/
        GET_TRANSPORT_FROM_TRANSPORT_STRING(
                new LogParameter[] {new LogParameter("valueSequence", 7, 128)}),
        /*isNonNull(Object obj)*/
        IS_NON_NULL(new LogParameter[] {new LogParameter("obj", 7, 128)}),
        /*shortenUuid(ParcelUuid uuid)*/
        SHORTEN_UUID(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*shortenUuid(ParcelUuid uuid, int from_start, int from_end)*/
        SHORTEN_UUID__PD10IT3IT3(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("from_start", 3, 4),
                    new LogParameter("from_end", 3, 4)
                }),
        /*shortenUuidList(List<ParcelUuid> list)*/
        SHORTEN_UUID_LIST(new LogParameter[] {new LogParameter("list", 7, 8)}),
        /*shortenInstanceOutput(Object obj)*/
        SHORTEN_INSTANCE_OUTPUT(new LogParameter[] {new LogParameter("obj", 7, 128)}),
        /*isEmpty(List<?> list)*/
        IS_EMPTY(new LogParameter[] {new LogParameter("list", 7, 128)}),
        /*quote(Object obj)*/
        QUOTE(new LogParameter[] {new LogParameter("obj", 7, 128)});

        private final int mShift = 278529;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        Utils(LogParameter[] value) {
            mParameters = value;
        }

        Utils() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LinuxIpRule methods
    public enum LinuxIpRule implements LogDogEvEnumInterface {

        /*getOutputInterface()*/
        GET_OUTPUT_INTERFACE,
        /*getDestinationIpPrefix()*/
        GET_DESTINATION_IP_PREFIX,
        /*getLookupTable()*/
        GET_LOOKUP_TABLE,
        /*toCommand(boolean add)*/
        TO_COMMAND(new LogParameter[] {new LogParameter("add", 7, 5)}),
        /*toString()*/
        TO_STRING,
        /*validateInputParameters()*/
        VALIDATE_INPUT_PARAMETERS,
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeToParcel(Parcel dest, int flags)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("dest", 7, 128), new LogParameter("flags", 3, 4)
                });

        private final int mShift = 286721;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LinuxIpRule(LogParameter[] value) {
            mParameters = value;
        }

        LinuxIpRule() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NetUtils methods
    public enum NetUtils implements LogDogEvEnumInterface {

        /*validateIpAddress(String ipAddr)*/
        VALIDATE_IP_ADDRESS(new LogParameter[] {new LogParameter("ipAddr", 7, 128)}),
        /*validateRoutingTableName(String table)*/
        VALIDATE_ROUTING_TABLE_NAME(new LogParameter[] {new LogParameter("table", 7, 128)}),
        /*isIpv6(String ipAddr)*/
        IS_IPV_6(new LogParameter[] {new LogParameter("ipAddr", 7, 128)});

        private final int mShift = 294913;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NetUtils(LogParameter[] value) {
            mParameters = value;
        }

        NetUtils() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NetFilterCommand methods
    public enum NetFilterCommand implements LogDogEvEnumInterface {

        /*getTable()*/
        GET_TABLE,
        /*setTable(Table table)*/
        SET_TABLE(new LogParameter[] {new LogParameter("table", 7, 128)}),
        /*getChain()*/
        GET_CHAIN,
        /*setChain(Chain chain)*/
        SET_CHAIN(new LogParameter[] {new LogParameter("chain", 7, 128)}),
        /*getAction()*/
        GET_ACTION,
        /*setAction(Action action)*/
        SET_ACTION(new LogParameter[] {new LogParameter("action", 7, 128)}),
        /*getTarget()*/
        GET_TARGET,
        /*setTarget(Target target)*/
        SET_TARGET(new LogParameter[] {new LogParameter("target", 7, 128)}),
        /*setTemplate(String template)*/
        SET_TEMPLATE(new LogParameter[] {new LogParameter("template", 7, 128)}),
        /*getTemplate()*/
        GET_TEMPLATE,
        /*toString()*/
        TO_STRING,
        /*toCommand(boolean isAdd)*/
        TO_COMMAND(new LogParameter[] {new LogParameter("isAdd", 7, 5)}),
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeEnum(Parcel dest, E e)*/
        WRITE_ENUM(
                new LogParameter[] {
                    new LogParameter("dest", 7, 128), new LogParameter("e", 7, 128)
                }),
        /*writeToParcel(Parcel dest, int flags)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("dest", 7, 128), new LogParameter("flags", 3, 4)
                });

        private final int mShift = 303105;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NetFilterCommand(LogParameter[] value) {
            mParameters = value;
        }

        NetFilterCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LinuxRoute methods
    public enum LinuxRoute implements LogDogEvEnumInterface {

        /*setIface(String iface)*/
        SET_IFACE(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*getIpPrefix()*/
        GET_IP_PREFIX,
        /*getGateway()*/
        GET_GATEWAY,
        /*getDevice()*/
        GET_DEVICE,
        /*getProto()*/
        GET_PROTO,
        /*getScope()*/
        GET_SCOPE,
        /*getTable()*/
        GET_TABLE,
        /*getSrc()*/
        GET_SRC,
        /*logStart()*/
        LOG_START,
        /*toString()*/
        TO_STRING,
        /*toCommand(boolean add)*/
        TO_COMMAND(new LogParameter[] {new LogParameter("add", 7, 5)}),
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeToParcel(Parcel dest, int flags)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("dest", 7, 128), new LogParameter("flags", 3, 4)
                });

        private final int mShift = 311297;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LinuxRoute(LogParameter[] value) {
            mParameters = value;
        }

        LinuxRoute() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LinkProperties methods
    public enum LinkProperties implements LogDogEvEnumInterface {

        /*writeToParcel(Parcel dest, int flags)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("dest", 7, 128), new LogParameter("flags", 3, 4)
                }),
        /*toString()*/
        TO_STRING,
        /*setAvailable(boolean available)*/
        SET_AVAILABLE(new LogParameter[] {new LogParameter("available", 7, 5)}),
        /*isAvailable()*/
        IS_AVAILABLE,
        /*setAutoConfiguration(boolean auto)*/
        SET_AUTO_CONFIGURATION(new LogParameter[] {new LogParameter("auto", 7, 5)}),
        /*getAutoConfiguration()*/
        GET_AUTO_CONFIGURATION,
        /*setNetID(int id)*/
        SET_NET_ID(new LogParameter[] {new LogParameter("id", 3, 4)}),
        /*getNetID()*/
        GET_NET_ID,
        /*setInterfaceName(String iface)*/
        SET_INTERFACE_NAME(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*getInterfaceName()*/
        GET_INTERFACE_NAME,
        /*addLinkAddress(LinkAddress address)*/
        ADD_LINK_ADDRESS(new LogParameter[] {new LogParameter("address", 7, 50)}),
        /*removeLinkAddress(LinkAddress address)*/
        REMOVE_LINK_ADDRESS(new LogParameter[] {new LogParameter("address", 7, 50)}),
        /*getLinkAddresses()*/
        GET_LINK_ADDRESSES,
        /*setLinkAddresses(Collection<LinkAddress> addresses)*/
        SET_LINK_ADDRESSES(new LogParameter[] {new LogParameter("addresses", 7, 128)}),
        /*addDnsServer(InetAddress dnsServer)*/
        ADD_DNS_SERVER(new LogParameter[] {new LogParameter("dnsServer", 7, 128)}),
        /*removeDnsServer(InetAddress dnsServer)*/
        REMOVE_DNS_SERVER(new LogParameter[] {new LogParameter("dnsServer", 7, 128)}),
        /*setDnsServers(Collection<InetAddress> dnsServers)*/
        SET_DNS_SERVERS(new LogParameter[] {new LogParameter("dnsServers", 7, 128)}),
        /*getDnsServers()*/
        GET_DNS_SERVERS,
        /*setDomains(String domains)*/
        SET_DOMAINS(new LogParameter[] {new LogParameter("domains", 7, 128)}),
        /*getDomains()*/
        GET_DOMAINS,
        /*newRouteInfo(String ipPrefix, InetAddress gateway, String iface, RouteType type)*/
        NEW_ROUTE_INFO(
                new LogParameter[] {
                    new LogParameter("ipPrefix", 7, 128),
                    new LogParameter("gateway", 7, 128),
                    new LogParameter("iface", 7, 128),
                    new LogParameter("type", 7, 128)
                }),
        /*addRoute(String ipPrefix, InetAddress gateway, String iface, RouteType type)*/
        ADD_ROUTE(
                new LogParameter[] {
                    new LogParameter("ipPrefix", 7, 128),
                    new LogParameter("gateway", 7, 128),
                    new LogParameter("iface", 7, 128),
                    new LogParameter("type", 7, 128)
                }),
        /*addRoute(RouteInfo r)*/
        ADD_ROUTE__RO9(new LogParameter[] {new LogParameter("r", 7, 128)}),
        /*removeRoute(RouteInfo r)*/
        REMOVE_ROUTE(new LogParameter[] {new LogParameter("r", 7, 128)}),
        /*clearRoutes()*/
        CLEAR_ROUTES,
        /*addDns(InetAddress dnsServer)*/
        ADD_DNS(new LogParameter[] {new LogParameter("dnsServer", 7, 128)}),
        /*getRoutes()*/
        GET_ROUTES,
        /*getSystemRepresentation()*/
        GET_SYSTEM_REPRESENTATION,
        /*describeContents()*/
        DESCRIBE_CONTENTS;

        private final int mShift = 319489;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LinkProperties(LogParameter[] value) {
            mParameters = value;
        }

        LinkProperties() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NetworkDeviceInformation methods
    public enum NetworkDeviceInformation implements LogDogEvEnumInterface {

        /*getIfname()*/
        GET_IFNAME,
        /*getDeviceId()*/
        GET_DEVICE_ID,
        /*getVendorId()*/
        GET_VENDOR_ID,
        /*getVlanId()*/
        GET_VLAN_ID,
        /*getBusType()*/
        GET_BUS_TYPE,
        /*getSerialNumber()*/
        GET_SERIAL_NUMBER,
        /*getModAlias()*/
        GET_MOD_ALIAS,
        /*getBus()*/
        GET_BUS,
        /*getPortNumber()*/
        GET_PORT_NUMBER,
        /*getInterfaceSubType()*/
        GET_INTERFACE_SUB_TYPE,
        /*isEmpty()*/
        IS_EMPTY,
        /*initDeviceInfo(String iface)*/
        INIT_DEVICE_INFO(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*setDeviceIfnameAndVlanId(String iface)*/
        SET_DEVICE_IFNAME_AND_VLAN_ID(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*setDetailedDeviceInfo(String iface)*/
        SET_DETAILED_DEVICE_INFO(new LogParameter[] {new LogParameter("iface", 7, 128)}),
        /*writeToParcel(Parcel dest, int flags)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("dest", 7, 128), new LogParameter("flags", 3, 4)
                }),
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*toString()*/
        TO_STRING,
        /*getIfacePath()*/
        GET_IFACE_PATH,
        /*equals(Object obj)*/
        EQUALS(new LogParameter[] {new LogParameter("obj", 7, 128)}),
        /*hashCode()*/
        HASH_CODE,
        /*toDetailedString()*/
        TO_DETAILED_STRING;

        private final int mShift = 327681;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NetworkDeviceInformation(LogParameter[] value) {
            mParameters = value;
        }

        NetworkDeviceInformation() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // FileUtils methods
    public enum FileUtils implements LogDogEvEnumInterface {

        /*exists(String path)*/
        EXISTS(new LogParameter[] {new LogParameter("path", 7, 128)}),
        /*readStringValue(String path)*/
        READ_STRING_VALUE(new LogParameter[] {new LogParameter("path", 7, 128)}),
        /*readIntFromFile(String path, int radix)*/
        READ_INT_FROM_FILE(
                new LogParameter[] {
                    new LogParameter("path", 7, 128), new LogParameter("radix", 3, 4)
                }),
        /*getCanonicalPath(String path)*/
        GET_CANONICAL_PATH(new LogParameter[] {new LogParameter("path", 7, 128)}),
        /*readFile(String path)*/
        READ_FILE(new LogParameter[] {new LogParameter("path", 7, 128)});

        private final int mShift = 335873;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        FileUtils(LogParameter[] value) {
            mParameters = value;
        }

        FileUtils() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ChangeExtraDataEvent methods
    public enum ChangeExtraDataEvent implements LogDogEvEnumInterface {

        /*getKey()*/
        GET_KEY,
        /*getNewValue()*/
        GET_NEW_VALUE,
        /*getOldValue()*/
        GET_OLD_VALUE,
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeToParcel(Parcel out, int i)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {new LogParameter("out", 7, 128), new LogParameter("i", 3, 4)}),
        /*toString()*/
        TO_STRING;

        private final int mShift = 344065;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ChangeExtraDataEvent(LogParameter[] value) {
            mParameters = value;
        }

        ChangeExtraDataEvent() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ChangeFlagEvent methods
    public enum ChangeFlagEvent implements LogDogEvEnumInterface {

        /*getFlag()*/
        GET_FLAG,
        /*isAdded()*/
        IS_ADDED,
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeToParcel(Parcel out, int i)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {new LogParameter("out", 7, 128), new LogParameter("i", 3, 4)}),
        /*toString()*/
        TO_STRING;

        private final int mShift = 352257;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ChangeFlagEvent(LogParameter[] value) {
            mParameters = value;
        }

        ChangeFlagEvent() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // Entity methods
    public enum Entity implements LogDogEvEnumInterface {

        /*getId()*/
        GET_ID,
        /*renewId()*/
        RENEW_ID,
        /*getType()*/
        GET_TYPE,
        /*getName()*/
        GET_NAME,
        /*setName(String name)*/
        SET_NAME(new LogParameter[] {new LogParameter("name", 7, 128)}),
        /*isAvailable()*/
        IS_AVAILABLE,
        /*setAvailable(boolean available)*/
        SET_AVAILABLE(new LogParameter[] {new LogParameter("available", 7, 5)}),
        /*setExtraData(String key, String value)*/
        SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("key", 7, 128), new LogParameter("value", 7, 128)
                }),
        /*setExtraData(Class<T> type, T value)*/
        SET_EXTRA_DATA__CZ8TT1(
                new LogParameter[] {
                    new LogParameter("type", 7, 128), new LogParameter("value", 7, 128)
                }),
        /*removeExtraData(Class<T> type, T value)*/
        REMOVE_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("type", 7, 128), new LogParameter("value", 7, 128)
                }),
        /*copyExtraDataFrom(Entity entity)*/
        COPY_EXTRA_DATA_FROM(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*getExtraData(String key)*/
        GET_EXTRA_DATA(new LogParameter[] {new LogParameter("key", 7, 128)}),
        /*getExtraData(Class<T> typeKey)*/
        GET_EXTRA_DATA__CZ8(new LogParameter[] {new LogParameter("typeKey", 7, 128)}),
        /*hasExtraData(String key)*/
        HAS_EXTRA_DATA(new LogParameter[] {new LogParameter("key", 7, 128)}),
        /*hasExtraData(Class<T> key)*/
        HAS_EXTRA_DATA__CZ8(new LogParameter[] {new LogParameter("key", 7, 128)}),
        /*setFlag(String flag, boolean addNotRemove)*/
        SET_FLAG(
                new LogParameter[] {
                    new LogParameter("flag", 7, 128), new LogParameter("addNotRemove", 7, 5)
                }),
        /*hasFlag(String flag)*/
        HAS_FLAG(new LogParameter[] {new LogParameter("flag", 7, 128)}),
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeToParcel(Parcel parcel, int flags)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("parcel", 7, 128), new LogParameter("flags", 3, 4)
                }),
        /*equals(Object obj)*/
        EQUALS(new LogParameter[] {new LogParameter("obj", 7, 128)}),
        /*hashCode()*/
        HASH_CODE,
        /*toString()*/
        TO_STRING;

        private final int mShift = 360449;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        Entity(LogParameter[] value) {
            mParameters = value;
        }

        Entity() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ChangeAvailableEvent methods
    public enum ChangeAvailableEvent implements LogDogEvEnumInterface {

        /*isAvailable()*/
        IS_AVAILABLE,
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeToParcel(Parcel out, int i)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {new LogParameter("out", 7, 128), new LogParameter("i", 3, 4)}),
        /*toString()*/
        TO_STRING;

        private final int mShift = 368641;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ChangeAvailableEvent(LogParameter[] value) {
            mParameters = value;
        }

        ChangeAvailableEvent() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // EntityQuery methods
    public enum EntityQuery implements LogDogEvEnumInterface {

        /*eval(List<Entity> entities)*/
        EVAL(new LogParameter[] {new LogParameter("entities", 7, 128)}),
        /*eval(Entity entity)*/
        EVAL__EY6(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*eqId(ParcelUuid uuid)*/
        EQ_ID(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*eqIds(List<ParcelUuid> uuids)*/
        EQ_IDS(new LogParameter[] {new LogParameter("uuids", 7, 8)}),
        /*eqType(EntityType entityType)*/
        EQ_TYPE(new LogParameter[] {new LogParameter("entityType", 7, 128)}),
        /*isLink()*/
        IS_LINK,
        /*isPathNode()*/
        IS_PATH_NODE,
        /*isPath()*/
        IS_PATH,
        /*eqName(String name)*/
        EQ_NAME(new LogParameter[] {new LogParameter("name", 7, 128)}),
        /*isAvailable()*/
        IS_AVAILABLE,
        /*isUnavailable()*/
        IS_UNAVAILABLE,
        /*hasFlag(String flag)*/
        HAS_FLAG(new LogParameter[] {new LogParameter("flag", 7, 128)}),
        /*notHaveFlag(String flag)*/
        NOT_HAVE_FLAG(new LogParameter[] {new LogParameter("flag", 7, 128)}),
        /*matchExtraData(String key, String value)*/
        MATCH_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("key", 7, 128), new LogParameter("value", 7, 128)
                }),
        /*notMatchExtraData(String key, String value)*/
        NOT_MATCH_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("key", 7, 128), new LogParameter("value", 7, 128)
                }),
        /*hasExtraData(String key)*/
        HAS_EXTRA_DATA(new LogParameter[] {new LogParameter("key", 7, 128)}),
        /*notHaveExtraData(String key)*/
        NOT_HAVE_EXTRA_DATA(new LogParameter[] {new LogParameter("key", 7, 128)}),
        /*and(EntityQuery query)*/
        AND(new LogParameter[] {new LogParameter("query", 7, 128)}),
        /*or(EntityQuery query)*/
        OR(new LogParameter[] {new LogParameter("query", 7, 128)}),
        /*xor(EntityQuery query)*/
        XOR(new LogParameter[] {new LogParameter("query", 7, 128)}),
        /*exclude(EntityQuery query)*/
        EXCLUDE(new LogParameter[] {new LogParameter("query", 7, 128)}),
        /*createLogicalQuery(int cmd, EntityQuery q1, EntityQuery q2)*/
        CREATE_LOGICAL_QUERY(
                new LogParameter[] {
                    new LogParameter("cmd", 3, 4),
                    new LogParameter("q1", 7, 128),
                    new LogParameter("q2", 7, 128)
                }),
        /*composeIfNotDefault(EntityQuery newQuery)*/
        COMPOSE_IF_NOT_DEFAULT(new LogParameter[] {new LogParameter("newQuery", 7, 128)}),
        /*putParam(Object param)*/
        PUT_PARAM(new LogParameter[] {new LogParameter("param", 7, 128)}),
        /*getCmd()*/
        GET_CMD,
        /*getQuery()*/
        GET_QUERY,
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*readFromParcel(Parcel parcel, int cmd)*/
        READ_FROM_PARCEL(
                new LogParameter[] {
                    new LogParameter("parcel", 7, 128), new LogParameter("cmd", 3, 4)
                }),
        /*writeToParcel(Parcel parcel, int i)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("parcel", 7, 128), new LogParameter("i", 3, 4)
                }),
        /*toString()*/
        TO_STRING,
        /*getParameters()*/
        GET_PARAMETERS,
        /*checkEmptyString(String param, String paramName)*/
        CHECK_EMPTY_STRING(
                new LogParameter[] {
                    new LogParameter("param", 7, 128), new LogParameter("paramName", 7, 128)
                });

        private final int mShift = 376833;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        EntityQuery(LogParameter[] value) {
            mParameters = value;
        }

        EntityQuery() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // Logger methods
    public enum Logger implements LogDogEvEnumInterface {

        /*d(String message)*/
        D(new LogParameter[] {new LogParameter("message", 7, 128)}),
        /*e(String message)*/
        E(new LogParameter[] {new LogParameter("message", 7, 128)}),
        /*e(String message, Throwable e)*/
        E__SG6TE9(
                new LogParameter[] {
                    new LogParameter("message", 7, 128), new LogParameter("e", 7, 128)
                }),
        /*uml(int debuglevel, String message)*/
        UML(
                new LogParameter[] {
                    new LogParameter("debuglevel", 3, 4), new LogParameter("message", 7, 128)
                }),
        /*uml1(String message)*/
        UML_1(new LogParameter[] {new LogParameter("message", 7, 128)}),
        /*uml2(String message)*/
        UML_2(new LogParameter[] {new LogParameter("message", 7, 128)}),
        /*umle(int debuglevel, String message)*/
        UMLE(
                new LogParameter[] {
                    new LogParameter("debuglevel", 3, 4), new LogParameter("message", 7, 128)
                }),
        /*getTag()*/
        GET_TAG;

        private final int mShift = 385025;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        Logger(LogParameter[] value) {
            mParameters = value;
        }

        Logger() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ExtNetworkControllerManager methods
    public enum ExtNetworkControllerManager implements LogDogEvEnumInterface {

        /*setBinder(IBinder iBinder)*/
        SET_BINDER(new LogParameter[] {new LogParameter("iBinder", 7, 8)}),
        /*getInstance()*/
        GET_INSTANCE,
        /*setInterface(IBinder iBinder)*/
        SET_INTERFACE(new LogParameter[] {new LogParameter("iBinder", 7, 8)}),
        /*addEntity(Entity entity, IEntityController controller, IResultCallback callback)*/
        ADD_ENTITY(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*addLinkMonitoringTarget(ParcelUuid uuid, IResultCallback callback)*/
        ADD_LINK_MONITORING_TARGET(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("callback", 7, 8)
                }),
        /*removeLinkMonitoringTarget(ParcelUuid uuid, IResultCallback callback)*/
        REMOVE_LINK_MONITORING_TARGET(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("callback", 7, 8)
                }),
        /*addTopEntity(Entity top, List<ParcelUuid> lowerIds, IEntityController controller, IResultCallback callback)*/
        ADD_TOP_ENTITY(
                new LogParameter[] {
                    new LogParameter("top", 7, 8),
                    new LogParameter("lowerIds", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*getService()*/
        GET_SERVICE,
        /*removeEntity(ParcelUuid uuid, IResultCallback callback)*/
        REMOVE_ENTITY(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("callback", 7, 8)
                }),
        /*setAvailable(ParcelUuid uuid, boolean available, IResultCallback callback)*/
        SET_AVAILABLE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("available", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*setExtraData(ParcelUuid uuid, String key, String value, IResultCallback callback)*/
        SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*setFlag(ParcelUuid uuid, String flag, boolean add, IResultCallback callback)*/
        SET_FLAG(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("add", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*addRoute(LinuxRoute route, IResultCallback callback)*/
        ADD_ROUTE(
                new LogParameter[] {
                    new LogParameter("route", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeRoute(LinuxRoute route, IResultCallback callback)*/
        REMOVE_ROUTE(
                new LogParameter[] {
                    new LogParameter("route", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*addIpRule(LinuxIpRule rule, IResultCallback callback)*/
        ADD_IP_RULE(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeIpRule(LinuxIpRule rule, IResultCallback callback)*/
        REMOVE_IP_RULE(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*addVlan(String iface, int vlanId, IResultCallback callback)*/
        ADD_VLAN(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("vlanId", 3, 4),
                    new LogParameter("callback", 7, 8)
                }),
        /*addIpFilter(NetFilterCommand rule, IResultCallback callback)*/
        ADD_IP_FILTER(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeIpFilter(NetFilterCommand rule, IResultCallback callback)*/
        REMOVE_IP_FILTER(
                new LogParameter[] {
                    new LogParameter("rule", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeVlan(String iface, IResultCallback callback)*/
        REMOVE_VLAN(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*setLinkProperties(LinkProperties props, IResultCallback callback)*/
        SET_LINK_PROPERTIES(
                new LogParameter[] {
                    new LogParameter("props", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*setInterfaceStatus(String iface, boolean status, IResultCallback callback)*/
        SET_INTERFACE_STATUS(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("status", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*asBinder()*/
        AS_BINDER,
        /*setAvailableWithoutRequest(ParcelUuid uuid, boolean available)*/
        SET_AVAILABLE_WITHOUT_REQUEST(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("available", 7, 5)
                }),
        /*setExtraDataWithoutRequest(ParcelUuid uuid, String key, String value)*/
        SET_EXTRA_DATA_WITHOUT_REQUEST(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*setFlagWithoutRequest(ParcelUuid uuid, String flag, boolean add)*/
        SET_FLAG_WITHOUT_REQUEST(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("add", 7, 5)
                }),
        /*checkCallbackForNull(IResultCallback callback)*/
        CHECK_CALLBACK_FOR_NULL(new LogParameter[] {new LogParameter("callback", 7, 8)}),
        /*notifyCallbackIfExceptionCaught(int status, IResultCallback cb)*/
        NOTIFY_CALLBACK_IF_EXCEPTION_CAUGHT(
                new LogParameter[] {
                    new LogParameter("status", 3, 4), new LogParameter("cb", 7, 8)
                }),
        /*isCallbackNull(IResultCallback callback)*/
        IS_CALLBACK_NULL(new LogParameter[] {new LogParameter("callback", 7, 8)}),
        /*callBinder(BinderInvoker b)*/
        CALL_BINDER(new LogParameter[] {new LogParameter("b", 7, 128)}),
        /*removePpp(int pppId, IResultCallback callback)*/
        REMOVE_PPP(
                new LogParameter[] {
                    new LogParameter("pppId", 3, 4), new LogParameter("callback", 7, 8)
                }),
        /*changeModemControlFlag(String ttyPath, String flagName, boolean flagValue, IResultCallback callback)*/
        CHANGE_MODEM_CONTROL_FLAG(
                new LogParameter[] {
                    new LogParameter("ttyPath", 7, 128),
                    new LogParameter("flagName", 7, 128),
                    new LogParameter("flagValue", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*getModemControlFlags(String ttyPath, IResultCallback callback)*/
        GET_MODEM_CONTROL_FLAGS(
                new LogParameter[] {
                    new LogParameter("ttyPath", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*addPpp(PppConnectionCommand pppConnectionCommand, IResultCallback callback)*/
        ADD_PPP(
                new LogParameter[] {
                    new LogParameter("pppConnectionCommand", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*setDefaultPolicy(int type, NetworkCapabilities capabilities, boolean isBlocked, IResultCallback callback)*/
        SET_DEFAULT_POLICY(
                new LogParameter[] {
                    new LogParameter("type", 3, 4),
                    new LogParameter("capabilities", 7, 128),
                    new LogParameter("isBlocked", 7, 5),
                    new LogParameter("callback", 7, 8)
                }),
        /*replacePolicies(int type, NetworkCapabilities capabilities, List<NetworkPolicyRule> rules, IResultCallback callback)*/
        REPLACE_POLICIES(
                new LogParameter[] {
                    new LogParameter("type", 3, 4),
                    new LogParameter("capabilities", 7, 128),
                    new LogParameter("rules", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*addArpEntry(ArpEntry arpEntry, IResultCallback callback)*/
        ADD_ARP_ENTRY(
                new LogParameter[] {
                    new LogParameter("arpEntry", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*removeArpEntry(ArpEntry arpEntry, IResultCallback callback)*/
        REMOVE_ARP_ENTRY(
                new LogParameter[] {
                    new LogParameter("arpEntry", 7, 128), new LogParameter("callback", 7, 8)
                }),
        /*setMacAddress(String iface, String macAddr, IResultCallback callback)*/
        SET_MAC_ADDRESS(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("macAddr", 7, 128),
                    new LogParameter("callback", 7, 8)
                }),
        /*throwIfNull(Object object, String objectType)*/
        THROW_IF_NULL(
                new LogParameter[] {
                    new LogParameter("object", 7, 128), new LogParameter("objectType", 7, 128)
                }),
        /*isControllerNull(IEntityController controller)*/
        IS_CONTROLLER_NULL(new LogParameter[] {new LogParameter("controller", 7, 8)}),
        /*setMtu(String iface, int mtu, IResultCallback callback)*/
        SET_MTU(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128),
                    new LogParameter("mtu", 3, 4),
                    new LogParameter("callback", 7, 8)
                }),
        /*throwIfNull(int intVal, String objectType)*/
        THROW_IF_NULL__IT3SG6(
                new LogParameter[] {
                    new LogParameter("intVal", 3, 4), new LogParameter("objectType", 7, 128)
                });

        private final int mShift = 393217;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ExtNetworkControllerManager(LogParameter[] value) {
            mParameters = value;
        }

        ExtNetworkControllerManager() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LinkEventListenerAdapter methods
    public enum LinkEventListenerAdapter implements LogDogEvEnumInterface {

        /*onAddMonitoringTarget(ParcelUuid uuid)*/
        ON_ADD_MONITORING_TARGET(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onAddUnknownInterface(String ifname)*/
        ON_ADD_UNKNOWN_INTERFACE(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*onChangeLinkState(ParcelUuid uuid, boolean isUp)*/
        ON_CHANGE_LINK_STATE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("isUp", 7, 5)
                }),
        /*onIpAddrAttach(ParcelUuid uuid, LinkAddress addr)*/
        ON_IP_ADDR_ATTACH(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("addr", 7, 50)
                }),
        /*onIpAddrDetach(ParcelUuid uuid, LinkAddress addr)*/
        ON_IP_ADDR_DETACH(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("addr", 7, 50)
                }),
        /*onRemoveLinkMonitoringTarget(ParcelUuid uuid)*/
        ON_REMOVE_LINK_MONITORING_TARGET(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onRemoveUnknownInterface(String ifname)*/
        ON_REMOVE_UNKNOWN_INTERFACE(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*onChangeLinkStateUnknownInterface(String ifname, boolean isUp)*/
        ON_CHANGE_LINK_STATE_UNKNOWN_INTERFACE(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128), new LogParameter("isUp", 7, 5)
                }),
        /*onIpAddrAttachUnknownInterface(String ifname, LinkAddress addr)*/
        ON_IP_ADDR_ATTACH_UNKNOWN_INTERFACE(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128), new LogParameter("addr", 7, 50)
                }),
        /*onIpAddrDetachUnknownInterface(String ifname, LinkAddress addr)*/
        ON_IP_ADDR_DETACH_UNKNOWN_INTERFACE(
                new LogParameter[] {
                    new LogParameter("ifname", 7, 128), new LogParameter("addr", 7, 50)
                });

        private final int mShift = 401409;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LinkEventListenerAdapter(LogParameter[] value) {
            mParameters = value;
        }

        LinkEventListenerAdapter() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PppConfig methods
    public enum PppConfig implements LogDogEvEnumInterface {

        /*getTtyDeviceName()*/
        GET_TTY_DEVICE_NAME,
        /*getPathToChatScript()*/
        GET_PATH_TO_CHAT_SCRIPT,
        /*getTtyControlDeviceName()*/
        GET_TTY_CONTROL_DEVICE_NAME,
        /*getPathToOptionsFile()*/
        GET_PATH_TO_OPTIONS_FILE,
        /*getOptions()*/
        GET_OPTIONS,
        /*getCustomAtCommand()*/
        GET_CUSTOM_AT_COMMAND,
        /*setPppId(int id)*/
        SET_PPP_ID(new LogParameter[] {new LogParameter("id", 3, 4)}),
        /*getPppId()*/
        GET_PPP_ID,
        /*getPppCommand(boolean connect)*/
        GET_PPP_COMMAND(new LogParameter[] {new LogParameter("connect", 7, 5)}),
        /*toString()*/
        TO_STRING,
        /*setPathToCustomChatFile(String path)*/
        SET_PATH_TO_CUSTOM_CHAT_FILE(new LogParameter[] {new LogParameter("path", 7, 128)}),
        /*getPathToCustomChatFile()*/
        GET_PATH_TO_CUSTOM_CHAT_FILE,
        /*validateInputParameters()*/
        VALIDATE_INPUT_PARAMETERS,
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeToParcel(Parcel dest, int flags)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("dest", 7, 128), new LogParameter("flags", 3, 4)
                });

        private final int mShift = 409601;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PppConfig(LogParameter[] value) {
            mParameters = value;
        }

        PppConfig() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // AddRouteCommand methods
    public enum AddRouteCommand implements LogDogEvEnumInterface {

        /*processAction(IReader config, String iface, ExtNetworkControllerManager manager, PluginCallback callback)*/
        PROCESS_ACTION(
                new LogParameter[] {
                    new LogParameter("config", 7, 8),
                    new LogParameter("iface", 7, 128),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*toString()*/
        TO_STRING;

        private final int mShift = 417793;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        AddRouteCommand(LogParameter[] value) {
            mParameters = value;
        }

        AddRouteCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // RemoveNetFilterCommand methods
    public enum RemoveNetFilterCommand implements LogDogEvEnumInterface {

        /*execute(ExtNetworkControllerManager manager)*/
        EXECUTE(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*rollback(ExtNetworkControllerManager manager)*/
        ROLLBACK(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*toString()*/
        TO_STRING;

        private final int mShift = 425985;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        RemoveNetFilterCommand(LogParameter[] value) {
            mParameters = value;
        }

        RemoveNetFilterCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // AddRulesCommand methods
    public enum AddRulesCommand implements LogDogEvEnumInterface {

        /*processAction(IReader config, String iface, ExtNetworkControllerManager manager, PluginCallback callback)*/
        PROCESS_ACTION(
                new LogParameter[] {
                    new LogParameter("config", 7, 8),
                    new LogParameter("iface", 7, 128),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*toString()*/
        TO_STRING;

        private final int mShift = 434177;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        AddRulesCommand(LogParameter[] value) {
            mParameters = value;
        }

        AddRulesCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // AddNetFilterCommand methods
    public enum AddNetFilterCommand implements LogDogEvEnumInterface {

        /*execute(ExtNetworkControllerManager manager)*/
        EXECUTE(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*rollback(ExtNetworkControllerManager manager)*/
        ROLLBACK(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*toString()*/
        TO_STRING;

        private final int mShift = 442369;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        AddNetFilterCommand(LogParameter[] value) {
            mParameters = value;
        }

        AddNetFilterCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // AddLinkPropsCommand methods
    public enum AddLinkPropsCommand implements LogDogEvEnumInterface {

        /*processAction(IReader config, String iface, ExtNetworkControllerManager manager, PluginCallback callback)*/
        PROCESS_ACTION(
                new LogParameter[] {
                    new LogParameter("config", 7, 8),
                    new LogParameter("iface", 7, 128),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*toString()*/
        TO_STRING;

        private final int mShift = 450561;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        AddLinkPropsCommand(LogParameter[] value) {
            mParameters = value;
        }

        AddLinkPropsCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // AddLinkCommand methods
    public enum AddLinkCommand implements LogDogEvEnumInterface {

        /*processAction(Entity entity, ExtNetworkControllerManager manager, PluginCallback callback)*/
        PROCESS_ACTION(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*revertAction(Entity entity, ExtNetworkControllerManager manager, PluginCallback callback)*/
        REVERT_ACTION(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*toString()*/
        TO_STRING;

        private final int mShift = 458753;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        AddLinkCommand(LogParameter[] value) {
            mParameters = value;
        }

        AddLinkCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // AddLinkPropertiesByEntityCommand methods
    public enum AddLinkPropertiesByEntityCommand implements LogDogEvEnumInterface {

        /*processAction(Entity entity, ExtNetworkControllerManager manager, PluginCallback callback)*/
        PROCESS_ACTION(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*toString()*/
        TO_STRING;

        private final int mShift = 466945;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        AddLinkPropertiesByEntityCommand(LogParameter[] value) {
            mParameters = value;
        }

        AddLinkPropertiesByEntityCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // AddEntityCommand methods
    public enum AddEntityCommand implements LogDogEvEnumInterface {

        /*processAction(Entity entity, ExtNetworkControllerManager manager, PluginCallback callback)*/
        PROCESS_ACTION(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*revertAction(Entity entity, ExtNetworkControllerManager manager, PluginCallback callback)*/
        REVERT_ACTION(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*toString()*/
        TO_STRING;

        private final int mShift = 475137;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        AddEntityCommand(LogParameter[] value) {
            mParameters = value;
        }

        AddEntityCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // BasePluginConfigCmd methods
    public enum BasePluginConfigCmd implements LogDogEvEnumInterface {

        /*execute(ExtNetworkControllerManager manager)*/
        EXECUTE(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*rollback(ExtNetworkControllerManager manager)*/
        ROLLBACK(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*processAction(IReader config, String iface, ExtNetworkControllerManager manager, PluginCallback callback)*/
        PROCESS_ACTION(
                new LogParameter[] {
                    new LogParameter("config", 7, 8),
                    new LogParameter("iface", 7, 128),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*revertAction(IReader config, String iface, ExtNetworkControllerManager manager, PluginCallback callback)*/
        REVERT_ACTION(
                new LogParameter[] {
                    new LogParameter("config", 7, 8),
                    new LogParameter("iface", 7, 128),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                });

        private final int mShift = 483329;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        BasePluginConfigCmd(LogParameter[] value) {
            mParameters = value;
        }

        BasePluginConfigCmd() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // BasePluginEntityCmd methods
    public enum BasePluginEntityCmd implements LogDogEvEnumInterface {

        /*execute(ExtNetworkControllerManager manager)*/
        EXECUTE(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*rollback(ExtNetworkControllerManager manager)*/
        ROLLBACK(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*processAction(Entity entity, ExtNetworkControllerManager manager, PluginCallback callback)*/
        PROCESS_ACTION(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*revertAction(Entity entity, ExtNetworkControllerManager manager, PluginCallback callback)*/
        REVERT_ACTION(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("manager", 7, 8),
                    new LogParameter("callback", 7, 8)
                });

        private final int mShift = 491521;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        BasePluginEntityCmd(LogParameter[] value) {
            mParameters = value;
        }

        BasePluginEntityCmd() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // DefaultController methods
    public enum DefaultController implements LogDogEvEnumInterface {

        /*requestSetAvailable(ParcelUuid id, boolean available)*/
        REQUEST_SET_AVAILABLE(
                new LogParameter[] {
                    new LogParameter("id", 7, 36), new LogParameter("available", 7, 5)
                }),
        /*requestSetExtraData(ParcelUuid id, String key, String value)*/
        REQUEST_SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*requestSetFlag(ParcelUuid id, String flag, boolean addNotRemove)*/
        REQUEST_SET_FLAG(
                new LogParameter[] {
                    new LogParameter("id", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("addNotRemove", 7, 5)
                }),
        /*requestRemove(ParcelUuid parcelUuid)*/
        REQUEST_REMOVE(new LogParameter[] {new LogParameter("parcelUuid", 7, 36)});

        private final int mShift = 499713;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        DefaultController(LogParameter[] value) {
            mParameters = value;
        }

        DefaultController() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PluginCallback methods
    public enum PluginCallback implements LogDogEvEnumInterface {

        /*onFinish(int code, String message)*/
        ON_FINISH(
                new LogParameter[] {
                    new LogParameter("code", 3, 4), new LogParameter("message", 7, 128)
                }),
        /*getResultCode()*/
        GET_RESULT_CODE,
        /*getResultMessage()*/
        GET_RESULT_MESSAGE,
        /*getResult()*/
        GET_RESULT;

        private final int mShift = 507905;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PluginCallback(LogParameter[] value) {
            mParameters = value;
        }

        PluginCallback() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // MacroCommand methods
    public enum MacroCommand implements LogDogEvEnumInterface {

        /*addCmd(ICommand command)*/
        ADD_CMD(new LogParameter[] {new LogParameter("command", 7, 128)}),
        /*execute(ExtNetworkControllerManager manager)*/
        EXECUTE(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*rollback(ExtNetworkControllerManager manager)*/
        ROLLBACK(new LogParameter[] {new LogParameter("manager", 7, 8)});

        private final int mShift = 516097;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        MacroCommand(LogParameter[] value) {
            mParameters = value;
        }

        MacroCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PoliciesParser methods
    public enum PoliciesParser implements LogDogEvEnumInterface {

        /*getPoliciesList(IReader rootNode)*/
        GET_POLICIES_LIST(new LogParameter[] {new LogParameter("rootNode", 7, 8)}),
        /*isBlockedByDefault(String policy)*/
        IS_BLOCKED_BY_DEFAULT(new LogParameter[] {new LogParameter("policy", 7, 128)}),
        /*getPolicyType(String type)*/
        GET_POLICY_TYPE(new LogParameter[] {new LogParameter("type", 7, 128)});

        private final int mShift = 524289;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PoliciesParser(LogParameter[] value) {
            mParameters = value;
        }

        PoliciesParser() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // XmlTreeBuilder methods
    public enum XmlTreeBuilder implements LogDogEvEnumInterface {

        /*initDocument()*/
        INIT_DOCUMENT,
        /*buildDomTree()*/
        BUILD_DOM_TREE,
        /*addTagToDocument(XmlPullParser parser)*/
        ADD_TAG_TO_DOCUMENT(new LogParameter[] {new LogParameter("parser", 7, 128)});

        private final int mShift = 532481;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        XmlTreeBuilder(LogParameter[] value) {
            mParameters = value;
        }

        XmlTreeBuilder() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NullReader methods
    public enum NullReader implements LogDogEvEnumInterface {

        /*getName()*/
        GET_NAME,
        /*getTagValue(String tagName)*/
        GET_TAG_VALUE(new LogParameter[] {new LogParameter("tagName", 7, 128)}),
        /*getTagValues(String tagName)*/
        GET_TAG_VALUES(new LogParameter[] {new LogParameter("tagName", 7, 128)}),
        /*getAttributeValue(String attrName)*/
        GET_ATTRIBUTE_VALUE(new LogParameter[] {new LogParameter("attrName", 7, 128)}),
        /*getChildElement(String childName)*/
        GET_CHILD_ELEMENT(new LogParameter[] {new LogParameter("childName", 7, 128)}),
        /*getChildElements(String childName)*/
        GET_CHILD_ELEMENTS(new LogParameter[] {new LogParameter("childName", 7, 128)}),
        /*getAllChildElements()*/
        GET_ALL_CHILD_ELEMENTS,
        /*isEmpty()*/
        IS_EMPTY;

        private final int mShift = 540673;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NullReader(LogParameter[] value) {
            mParameters = value;
        }

        NullReader() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // Reader methods
    public enum Reader implements LogDogEvEnumInterface {

        /*getName()*/
        GET_NAME,
        /*getTagValue(String tagName)*/
        GET_TAG_VALUE(new LogParameter[] {new LogParameter("tagName", 7, 128)}),
        /*getTagValues(String tagName)*/
        GET_TAG_VALUES(new LogParameter[] {new LogParameter("tagName", 7, 128)}),
        /*getAttributeValue(String attrName)*/
        GET_ATTRIBUTE_VALUE(new LogParameter[] {new LogParameter("attrName", 7, 128)}),
        /*getChildElement(String childName)*/
        GET_CHILD_ELEMENT(new LogParameter[] {new LogParameter("childName", 7, 128)}),
        /*getChildElements(String childName)*/
        GET_CHILD_ELEMENTS(new LogParameter[] {new LogParameter("childName", 7, 128)}),
        /*getAllChildElements()*/
        GET_ALL_CHILD_ELEMENTS,
        /*isEmpty()*/
        IS_EMPTY,
        /*findTargetNodes(Node topNode, String name)*/
        FIND_TARGET_NODES(
                new LogParameter[] {
                    new LogParameter("topNode", 7, 128), new LogParameter("name", 7, 128)
                }),
        /*readConfigsFromResources(Context ctx, int id)*/
        READ_CONFIGS_FROM_RESOURCES(
                new LogParameter[] {new LogParameter("ctx", 7, 8), new LogParameter("id", 3, 4)}),
        /*isWhitespaceNode(Node n)*/
        IS_WHITESPACE_NODE(new LogParameter[] {new LogParameter("n", 7, 128)});

        private final int mShift = 548865;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        Reader(LogParameter[] value) {
            mParameters = value;
        }

        Reader() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // LowerEntitiesHandler methods
    public enum LowerEntitiesHandler implements LogDogEvEnumInterface {

        /*onAdd(ParcelUuid uuid)*/
        ON_ADD(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onFlagChange(ParcelUuid uuid, ChangeFlagEvent event)*/
        ON_FLAG_CHANGE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("event", 7, 128)
                }),
        /*onRemove(ParcelUuid uuid)*/
        ON_REMOVE(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*selfDestructIfNeeded()*/
        SELF_DESTRUCT_IF_NEEDED;

        private final int mShift = 557057;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        LowerEntitiesHandler(LogParameter[] value) {
            mParameters = value;
        }

        LowerEntitiesHandler() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ChainHolder methods
    public enum ChainHolder implements LogDogEvEnumInterface {

        /*registerStartupChains()*/
        REGISTER_STARTUP_CHAINS,
        /*registerPostponedChain(String networkName)*/
        REGISTER_POSTPONED_CHAIN(new LogParameter[] {new LogParameter("networkName", 7, 128)}),
        /*isPostponedNetwork(String networkName)*/
        IS_POSTPONED_NETWORK(new LogParameter[] {new LogParameter("networkName", 7, 128)}),
        /*getNetworkNames()*/
        GET_NETWORK_NAMES,
        /*getStartupLinks()*/
        GET_STARTUP_LINKS,
        /*getEntityList(EntityQuery query)*/
        GET_ENTITY_LIST(new LogParameter[] {new LogParameter("query", 7, 128)}),
        /*registerUpperPathNodes(String linkName)*/
        REGISTER_UPPER_PATH_NODES(new LogParameter[] {new LogParameter("linkName", 7, 128)}),
        /*registerUpperPaths(String pathNodeName)*/
        REGISTER_UPPER_PATHS(new LogParameter[] {new LogParameter("pathNodeName", 7, 128)}),
        /*setExtraData(ParcelUuid uuid, String key, String value)*/
        SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*registerMissingLowers(String lowerNames)*/
        REGISTER_MISSING_LOWERS(new LogParameter[] {new LogParameter("lowerNames", 7, 128)});

        private final int mShift = 565249;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ChainHolder(LogParameter[] value) {
            mParameters = value;
        }

        ChainHolder() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PostponedLinkEntityHandler methods
    public enum PostponedLinkEntityHandler implements LogDogEvEnumInterface {

        /*onAdd(ParcelUuid uuid)*/
        ON_ADD(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onExtraDataChange(ParcelUuid uuid, ChangeExtraDataEvent event)*/
        ON_EXTRA_DATA_CHANGE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("event", 7, 128)
                }),
        /*executeLinkCommand(Entity targetLink)*/
        EXECUTE_LINK_COMMAND(new LogParameter[] {new LogParameter("targetLink", 7, 8)});

        private final int mShift = 573441;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PostponedLinkEntityHandler(LogParameter[] value) {
            mParameters = value;
        }

        PostponedLinkEntityHandler() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PluginConfigProvider methods
    public enum PluginConfigProvider implements LogDogEvEnumInterface {

        /*getPluginConfig(int xmlResourceId, String pluginConfigPath)*/
        GET_PLUGIN_CONFIG(
                new LogParameter[] {
                    new LogParameter("xmlResourceId", 3, 4),
                    new LogParameter("pluginConfigPath", 7, 128)
                }),
        /*configFileExists(String path)*/
        CONFIG_FILE_EXISTS(new LogParameter[] {new LogParameter("path", 7, 128)});

        private final int mShift = 581633;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PluginConfigProvider(LogParameter[] value) {
            mParameters = value;
        }

        PluginConfigProvider() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // EntityRegistrar methods
    public enum EntityRegistrar implements LogDogEvEnumInterface {

        /*registerEntity(Entity entity, List<ParcelUuid> lowerIds, IEntityController controller, IResultCallback callback)*/
        REGISTER_ENTITY(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("lowerIds", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*registerPostponedUsbLink(Entity entity, IEntityController controller, IResultCallback callback)*/
        REGISTER_POSTPONED_USB_LINK(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*addEntityWithUnknownLowers(Entity entity, IEntityController controller, IResultCallback callback)*/
        ADD_ENTITY_WITH_UNKNOWN_LOWERS(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*registerLinkEntity(Entity entity, IEntityController controller, IResultCallback callback)*/
        REGISTER_LINK_ENTITY(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*processLinkInitialization(Entity entity, IEntityController controller, NetworkDeviceInformation deviceInfo, TransactCommand command)*/
        PROCESS_LINK_INITIALIZATION(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("deviceInfo", 7, 128),
                    new LogParameter("command", 7, 128)
                }),
        /*addNetFilterRules(Entity link, TransactCommand command)*/
        ADD_NET_FILTER_RULES(
                new LogParameter[] {
                    new LogParameter("link", 7, 8), new LogParameter("command", 7, 128)
                }),
        /*replaceNetFilterPlaceholders(Entity link)*/
        REPLACE_NET_FILTER_PLACEHOLDERS(new LogParameter[] {new LogParameter("link", 7, 8)}),
        /*registerUpperEntityWithUnknownLowers(Entity entity, IEntityController controller, IResultCallback callback)*/
        REGISTER_UPPER_ENTITY_WITH_UNKNOWN_LOWERS(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("controller", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*isStartupEntity(Entity entity)*/
        IS_STARTUP_ENTITY(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*registerNetworkRestrictionsIfApplicable(Entity entity)*/
        REGISTER_NETWORK_RESTRICTIONS_IF_APPLICABLE(
                new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*setMacAddress(Entity link)*/
        SET_MAC_ADDRESS(new LogParameter[] {new LogParameter("link", 7, 8)}),
        /*setMtu(Entity link)*/
        SET_MTU(new LogParameter[] {new LogParameter("link", 7, 8)});

        private final int mShift = 589825;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        EntityRegistrar(LogParameter[] value) {
            mParameters = value;
        }

        EntityRegistrar() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // DeviceMatcher methods
    public enum DeviceMatcher implements LogDogEvEnumInterface {

        /*matchDevice(Entity link)*/
        MATCH_DEVICE(new LogParameter[] {new LogParameter("link", 7, 8)});

        private final int mShift = 598017;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        DeviceMatcher(LogParameter[] value) {
            mParameters = value;
        }

        DeviceMatcher() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PluginLibUtils methods
    public enum PluginLibUtils implements LogDogEvEnumInterface {

        /*executeTransactCommand(TransactCommand command, IResultCallback callback)*/
        EXECUTE_TRANSACT_COMMAND(
                new LogParameter[] {
                    new LogParameter("command", 7, 128), new LogParameter("callback", 7, 8)
                });

        private final int mShift = 606209;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PluginLibUtils(LogParameter[] value) {
            mParameters = value;
        }

        PluginLibUtils() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PluginsHelper methods
    public enum PluginsHelper implements LogDogEvEnumInterface {

        /*getEntities(IReader pluginConfig, EntityQuery query)*/
        GET_ENTITIES(
                new LogParameter[] {
                    new LogParameter("pluginConfig", 7, 8), new LogParameter("query", 7, 128)
                }),
        /*registerEntity(Entity entity, IEntityController entityController, IResultCallback callback)*/
        REGISTER_ENTITY(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("entityController", 7, 8),
                    new LogParameter("callback", 7, 8)
                }),
        /*buildEntityChains(IReader pluginConfig, IEntityController entityController)*/
        BUILD_ENTITY_CHAINS(
                new LogParameter[] {
                    new LogParameter("pluginConfig", 7, 8),
                    new LogParameter("entityController", 7, 8)
                }),
        /*registerTopEntity(Entity entity, List<ParcelUuid> lowers, IEntityController entityController, IResultCallback callback)*/
        REGISTER_TOP_ENTITY(
                new LogParameter[] {
                    new LogParameter("entity", 7, 8),
                    new LogParameter("lowers", 7, 8),
                    new LogParameter("entityController", 7, 8),
                    new LogParameter("callback", 7, 8)
                });

        private final int mShift = 614401;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PluginsHelper(LogParameter[] value) {
            mParameters = value;
        }

        PluginsHelper() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // BasePlugin methods
    public enum BasePlugin implements LogDogEvEnumInterface {

        /*registerListeners()*/
        REGISTER_LISTENERS,
        /*getPluginConfig()*/
        GET_PLUGIN_CONFIG,
        /*getEntityController()*/
        GET_ENTITY_CONTROLLER,
        /*chainPostActions(ChainHolder chainHolder)*/
        CHAIN_POST_ACTIONS(new LogParameter[] {new LogParameter("chainHolder", 7, 128)}),
        /*registerCapabilityResolver()*/
        REGISTER_CAPABILITY_RESOLVER,
        /*checkCustomOptions()*/
        CHECK_CUSTOM_OPTIONS,
        /*onRegister(IExtNetworkControllerBinder controller)*/
        ON_REGISTER(new LogParameter[] {new LogParameter("controller", 7, 8)}),
        /*doInitConfig()*/
        DO_INIT_CONFIG;

        private final int mShift = 622593;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        BasePlugin(LogParameter[] value) {
            mParameters = value;
        }

        BasePlugin() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // Log methods
    public enum Log implements LogDogEvEnumInterface {

        /*i(String msg)*/
        I(new LogParameter[] {new LogParameter("msg", 7, 128)});

        private final int mShift = 630785;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        Log(LogParameter[] value) {
            mParameters = value;
        }

        Log() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // BasicLinkEventHandler methods
    public enum BasicLinkEventHandler implements LogDogEvEnumInterface {

        /*onAddUnknownInterface(String ifname)*/
        ON_ADD_UNKNOWN_INTERFACE(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*onChangeLinkState(ParcelUuid uuid, boolean isUp)*/
        ON_CHANGE_LINK_STATE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("isUp", 7, 5)
                }),
        /*onRemoveLinkMonitoringTarget(ParcelUuid uuid)*/
        ON_REMOVE_LINK_MONITORING_TARGET(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*createAndFilterRouteList(Entity link)*/
        CREATE_AND_FILTER_ROUTE_LIST(new LogParameter[] {new LogParameter("link", 7, 8)}),
        /*removeNetFilterRules(Entity link)*/
        REMOVE_NET_FILTER_RULES(new LogParameter[] {new LogParameter("link", 7, 8)});

        private final int mShift = 638977;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        BasicLinkEventHandler(LogParameter[] value) {
            mParameters = value;
        }

        BasicLinkEventHandler() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ConfigurationParser methods
    public enum ConfigurationParser implements LogDogEvEnumInterface {

        /*getEntities(EntityQuery query)*/
        GET_ENTITIES(new LogParameter[] {new LogParameter("query", 7, 128)}),
        /*initLinks(List<IReader> links)*/
        INIT_LINKS(new LogParameter[] {new LogParameter("links", 7, 128)}),
        /*storeDeviceInfoToLink(IReader device, Entity link)*/
        STORE_DEVICE_INFO_TO_LINK(
                new LogParameter[] {
                    new LogParameter("device", 7, 8), new LogParameter("link", 7, 8)
                }),
        /*storeNetworkConfigToLink(IReader netConfig, Entity linkEntity)*/
        STORE_NETWORK_CONFIG_TO_LINK(
                new LogParameter[] {
                    new LogParameter("netConfig", 7, 8), new LogParameter("linkEntity", 7, 8)
                }),
        /*storeRoutesToLink(List<IReader> routes, Entity linkEntity)*/
        STORE_ROUTES_TO_LINK(
                new LogParameter[] {
                    new LogParameter("routes", 7, 128), new LogParameter("linkEntity", 7, 8)
                }),
        /*storeFiltersToLink(List<IReader> netFilterRules, Entity linkEntity)*/
        STORE_FILTERS_TO_LINK(
                new LogParameter[] {
                    new LogParameter("netFilterRules", 7, 128), new LogParameter("linkEntity", 7, 8)
                }),
        /*initPathNodes(List<IReader> pathNodes)*/
        INIT_PATH_NODES(new LogParameter[] {new LogParameter("pathNodes", 7, 128)}),
        /*initPaths(List<IReader> paths)*/
        INIT_PATHS(new LogParameter[] {new LogParameter("paths", 7, 128)}),
        /*storeNetworkAgentDataToPath(IReader networkAgent, Entity pathEntity)*/
        STORE_NETWORK_AGENT_DATA_TO_PATH(
                new LogParameter[] {
                    new LogParameter("networkAgent", 7, 8), new LogParameter("pathEntity", 7, 8)
                }),
        /*storeCommonEntityData(IReader topologyItem, Entity entity)*/
        STORE_COMMON_ENTITY_DATA(
                new LogParameter[] {
                    new LogParameter("topologyItem", 7, 8), new LogParameter("entity", 7, 8)
                }),
        /*isMatchConditions(IReader topologyItem)*/
        IS_MATCH_CONDITIONS(new LogParameter[] {new LogParameter("topologyItem", 7, 8)}),
        /*storeSpecificDataToLink(IReader device, Entity link)*/
        STORE_SPECIFIC_DATA_TO_LINK(
                new LogParameter[] {
                    new LogParameter("device", 7, 8), new LogParameter("link", 7, 8)
                }),
        /*storeArpInfoToLink(List<IReader> arpNodes, Entity linkEntity)*/
        STORE_ARP_INFO_TO_LINK(
                new LogParameter[] {
                    new LogParameter("arpNodes", 7, 128), new LogParameter("linkEntity", 7, 8)
                });

        private final int mShift = 647169;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ConfigurationParser(LogParameter[] value) {
            mParameters = value;
        }

        ConfigurationParser() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // EntityEventListenerAdapter methods
    public enum EntityEventListenerAdapter implements LogDogEvEnumInterface {

        /*onAdd(ParcelUuid uuid)*/
        ON_ADD(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onRemove(ParcelUuid uuid)*/
        ON_REMOVE(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*onAvailableChange(ParcelUuid uuid, ChangeAvailableEvent event)*/
        ON_AVAILABLE_CHANGE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("event", 7, 20)
                }),
        /*onExtraDataChange(ParcelUuid uuid, ChangeExtraDataEvent event)*/
        ON_EXTRA_DATA_CHANGE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("event", 7, 128)
                }),
        /*onFlagChange(ParcelUuid uuid, ChangeFlagEvent event)*/
        ON_FLAG_CHANGE(
                new LogParameter[] {
                    new LogParameter("uuid", 7, 36), new LogParameter("event", 7, 128)
                });

        private final int mShift = 655361;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        EntityEventListenerAdapter(LogParameter[] value) {
            mParameters = value;
        }

        EntityEventListenerAdapter() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // TransactCommand methods
    public enum TransactCommand implements LogDogEvEnumInterface {

        /*addCmd(ICommand command)*/
        ADD_CMD(new LogParameter[] {new LogParameter("command", 7, 128)}),
        /*execute(ExtNetworkControllerManager manager)*/
        EXECUTE(new LogParameter[] {new LogParameter("manager", 7, 8)});

        private final int mShift = 663553;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        TransactCommand(LogParameter[] value) {
            mParameters = value;
        }

        TransactCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ExtNetworkManager methods
    public enum ExtNetworkManager implements LogDogEvEnumInterface {

        /*setBinder(IBinder iBinder)*/
        SET_BINDER(new LogParameter[] {new LogParameter("iBinder", 7, 8)}),
        /*getInstance()*/
        GET_INSTANCE,
        /*setInterface(IBinder iBinder)*/
        SET_INTERFACE(new LogParameter[] {new LogParameter("iBinder", 7, 8)}),
        /*getEntitiesByQuery(EntityQuery query)*/
        GET_ENTITIES_BY_QUERY(new LogParameter[] {new LogParameter("query", 7, 128)}),
        /*getEntity(ParcelUuid uuid)*/
        GET_ENTITY(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*getLowerEntities(ParcelUuid uuid)*/
        GET_LOWER_ENTITIES(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*getAllNetworksDeviceInformation()*/
        GET_ALL_NETWORKS_DEVICE_INFORMATION,
        /*getUpperEntities(ParcelUuid uuid)*/
        GET_UPPER_ENTITIES(new LogParameter[] {new LogParameter("uuid", 7, 36)}),
        /*registerEntityEventListener(IEntityEventListener listener, EntityQuery filter)*/
        REGISTER_ENTITY_EVENT_LISTENER(
                new LogParameter[] {
                    new LogParameter("listener", 7, 128), new LogParameter("filter", 7, 128)
                }),
        /*registerLinkEventListener(ILinkEventListener listener, EntityQuery filter)*/
        REGISTER_LINK_EVENT_LISTENER(
                new LogParameter[] {
                    new LogParameter("listener", 7, 128), new LogParameter("filter", 7, 128)
                }),
        /*registerPlugin(IExtNetworkPlugin plugin)*/
        REGISTER_PLUGIN(new LogParameter[] {new LogParameter("plugin", 7, 128)}),
        /*unregisterEntityEventListener(IEntityEventListener listener)*/
        UNREGISTER_ENTITY_EVENT_LISTENER(new LogParameter[] {new LogParameter("listener", 7, 128)}),
        /*unregisterLinkEventListener(ILinkEventListener listener)*/
        UNREGISTER_LINK_EVENT_LISTENER(new LogParameter[] {new LogParameter("listener", 7, 128)}),
        /*updateEntityEventFilter(IEntityEventListener listener, EntityQuery filter)*/
        UPDATE_ENTITY_EVENT_FILTER(
                new LogParameter[] {
                    new LogParameter("listener", 7, 128), new LogParameter("filter", 7, 128)
                }),
        /*getLinkProperties(String iface, ILinkPropertiesCallback callback)*/
        GET_LINK_PROPERTIES(
                new LogParameter[] {
                    new LogParameter("iface", 7, 128), new LogParameter("callback", 7, 128)
                }),
        /*getNetworkInterfaces()*/
        GET_NETWORK_INTERFACES,
        /*asBinder()*/
        AS_BINDER,
        /*callBinder(BinderInvoker b)*/
        CALL_BINDER(new LogParameter[] {new LogParameter("b", 7, 128)}),
        /*filterToString(EntityQuery filter)*/
        FILTER_TO_STRING(new LogParameter[] {new LogParameter("filter", 7, 128)}),
        /*getNetworkDeviceInformation(String ifname)*/
        GET_NETWORK_DEVICE_INFORMATION(new LogParameter[] {new LogParameter("ifname", 7, 128)});

        private final int mShift = 671745;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ExtNetworkManager(LogParameter[] value) {
            mParameters = value;
        }

        ExtNetworkManager() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // VlanEntityController methods
    public enum VlanEntityController implements LogDogEvEnumInterface {

        /*requestSetAvailable(ParcelUuid parcelUuid, boolean available)*/
        REQUEST_SET_AVAILABLE(
                new LogParameter[] {
                    new LogParameter("parcelUuid", 7, 36), new LogParameter("available", 7, 5)
                }),
        /*requestSetExtraData(ParcelUuid parcelUuid, String key, String value)*/
        REQUEST_SET_EXTRA_DATA(
                new LogParameter[] {
                    new LogParameter("parcelUuid", 7, 36),
                    new LogParameter("key", 7, 128),
                    new LogParameter("value", 7, 128)
                }),
        /*requestSetFlag(ParcelUuid parcelUuid, String flag, boolean addNotRemove)*/
        REQUEST_SET_FLAG(
                new LogParameter[] {
                    new LogParameter("parcelUuid", 7, 36),
                    new LogParameter("flag", 7, 128),
                    new LogParameter("addNotRemove", 7, 5)
                }),
        /*requestRemove(ParcelUuid parcelUuid)*/
        REQUEST_REMOVE(new LogParameter[] {new LogParameter("parcelUuid", 7, 36)});

        private final int mShift = 679937;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        VlanEntityController(LogParameter[] value) {
            mParameters = value;
        }

        VlanEntityController() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PppConnectionCommand methods
    public enum PppConnectionCommand implements LogDogEvEnumInterface {

        /*getTtyDeviceName()*/
        GET_TTY_DEVICE_NAME,
        /*getPathToChatScript()*/
        GET_PATH_TO_CHAT_SCRIPT,
        /*getTtyControlDeviceName()*/
        GET_TTY_CONTROL_DEVICE_NAME,
        /*getPathToOptionsFile()*/
        GET_PATH_TO_OPTIONS_FILE,
        /*getOptions()*/
        GET_OPTIONS,
        /*getCustomAtCommand()*/
        GET_CUSTOM_AT_COMMAND,
        /*setPppId(int id)*/
        SET_PPP_ID(new LogParameter[] {new LogParameter("id", 3, 4)}),
        /*getPppId()*/
        GET_PPP_ID,
        /*getChapUsername()*/
        GET_CHAP_USERNAME,
        /*setChapUsername(String chapUsername)*/
        SET_CHAP_USERNAME(new LogParameter[] {new LogParameter("chapUsername", 7, 128)}),
        /*getChapPassword()*/
        GET_CHAP_PASSWORD,
        /*setChapPassword(String chapPassword)*/
        SET_CHAP_PASSWORD(new LogParameter[] {new LogParameter("chapPassword", 7, 128)}),
        /*isChapCredentialsValid()*/
        IS_CHAP_CREDENTIALS_VALID,
        /*getPppCommand(boolean connect)*/
        GET_PPP_COMMAND(new LogParameter[] {new LogParameter("connect", 7, 5)}),
        /*getAddSecretsCommand()*/
        GET_ADD_SECRETS_COMMAND,
        /*toString()*/
        TO_STRING,
        /*setPathToCustomChatFile(String path)*/
        SET_PATH_TO_CUSTOM_CHAT_FILE(new LogParameter[] {new LogParameter("path", 7, 128)}),
        /*getPathToCustomChatFile()*/
        GET_PATH_TO_CUSTOM_CHAT_FILE,
        /*validateInputParameters()*/
        VALIDATE_INPUT_PARAMETERS,
        /*getTtyBaseName()*/
        GET_TTY_BASE_NAME,
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeToParcel(Parcel dest, int flags)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("dest", 7, 128), new LogParameter("flags", 3, 4)
                }),
        /*getChatScriptParameter()*/
        GET_CHAT_SCRIPT_PARAMETER,
        /*getChapServer()*/
        GET_CHAP_SERVER,
        /*setChapServer(String chapServer)*/
        SET_CHAP_SERVER(new LogParameter[] {new LogParameter("chapServer", 7, 128)}),
        /*getChapIpAddress()*/
        GET_CHAP_IP_ADDRESS,
        /*setChapIpAddress(String chapIpAddress)*/
        SET_CHAP_IP_ADDRESS(new LogParameter[] {new LogParameter("chapIpAddress", 7, 128)}),
        /*isDefaultChapUsername()*/
        IS_DEFAULT_CHAP_USERNAME,
        /*getChapParameterOrDefault(String parameter)*/
        GET_CHAP_PARAMETER_OR_DEFAULT(new LogParameter[] {new LogParameter("parameter", 7, 128)}),
        /*getChatScriptForCommandLine(String chatScript)*/
        GET_CHAT_SCRIPT_FOR_COMMAND_LINE(
                new LogParameter[] {new LogParameter("chatScript", 7, 128)});

        private final int mShift = 688129;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PppConnectionCommand(LogParameter[] value) {
            mParameters = value;
        }

        PppConnectionCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NetworkType methods
    public enum NetworkType implements LogDogEvEnumInterface {

        /*fromString(String netTypeString)*/
        FROM_STRING(new LogParameter[] {new LogParameter("netTypeString", 7, 128)});

        private final int mShift = 696321;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NetworkType(LogParameter[] value) {
            mParameters = value;
        }

        NetworkType() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // PluginUtils methods
    public enum PluginUtils implements LogDogEvEnumInterface {

        /*setLinkPropsByEntity(Entity entity)*/
        SET_LINK_PROPS_BY_ENTITY(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*configureLinkByEntity(Entity entity)*/
        CONFIGURE_LINK_BY_ENTITY(new LogParameter[] {new LogParameter("entity", 7, 8)}),
        /*executeCommand(ICommand command)*/
        EXECUTE_COMMAND(new LogParameter[] {new LogParameter("command", 7, 128)});

        private final int mShift = 704513;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        PluginUtils(LogParameter[] value) {
            mParameters = value;
        }

        PluginUtils() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // VehicleInformationProvider methods
    public enum VehicleInformationProvider implements LogDogEvEnumInterface {

        /*getInstance()*/
        GET_INSTANCE,
        /*getCurrentCarline()*/
        GET_CURRENT_CARLINE,
        /*hasTcu(String tcuVersion)*/
        HAS_TCU(new LogParameter[] {new LogParameter("tcuVersion", 7, 128)}),
        /*getVehicleConfigService()*/
        GET_VEHICLE_CONFIG_SERVICE,
        /*getTbmKey(String tbmVersion)*/
        GET_TBM_KEY(new LogParameter[] {new LogParameter("tbmVersion", 7, 128)}),
        /*isProductEnabled()*/
        IS_PRODUCT_ENABLED;

        private final int mShift = 712705;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        VehicleInformationProvider(LogParameter[] value) {
            mParameters = value;
        }

        VehicleInformationProvider() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // Properties methods
    public enum Properties implements LogDogEvEnumInterface {

        /*set(String key, String value)*/
        SET(
                new LogParameter[] {
                    new LogParameter("key", 7, 128), new LogParameter("value", 7, 128)
                }),
        /*set(String key, int value)*/
        SET__SG6IT3(
                new LogParameter[] {
                    new LogParameter("key", 7, 128), new LogParameter("value", 3, 4)
                }),
        /*get(String key)*/
        GET(new LogParameter[] {new LogParameter("key", 7, 128)}),
        /*getOrDefault(String key, int defVal)*/
        GET_OR_DEFAULT(
                new LogParameter[] {
                    new LogParameter("key", 7, 128), new LogParameter("defVal", 3, 4)
                });

        private final int mShift = 720897;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        Properties(LogParameter[] value) {
            mParameters = value;
        }

        Properties() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // AddArpEntryCommand methods
    public enum AddArpEntryCommand implements LogDogEvEnumInterface {

        /*execute(ExtNetworkControllerManager manager)*/
        EXECUTE(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*rollback(ExtNetworkControllerManager manager)*/
        ROLLBACK(new LogParameter[] {new LogParameter("manager", 7, 8)}),
        /*toString()*/
        TO_STRING;

        private final int mShift = 729089;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        AddArpEntryCommand(LogParameter[] value) {
            mParameters = value;
        }

        AddArpEntryCommand() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // ArpEntry methods
    public enum ArpEntry implements LogDogEvEnumInterface {

        /*getIp()*/
        GET_IP,
        /*setIp(String ip)*/
        SET_IP(new LogParameter[] {new LogParameter("ip", 7, 128)}),
        /*getMac()*/
        GET_MAC,
        /*setMac(String mac)*/
        SET_MAC(new LogParameter[] {new LogParameter("mac", 7, 128)}),
        /*getDev()*/
        GET_DEV,
        /*setDev(String dev)*/
        SET_DEV(new LogParameter[] {new LogParameter("dev", 7, 128)}),
        /*validate()*/
        VALIDATE,
        /*toCommand(boolean add)*/
        TO_COMMAND(new LogParameter[] {new LogParameter("add", 7, 5)}),
        /*toString()*/
        TO_STRING,
        /*describeContents()*/
        DESCRIBE_CONTENTS,
        /*writeToParcel(Parcel dest, int flags)*/
        WRITE_TO_PARCEL(
                new LogParameter[] {
                    new LogParameter("dest", 7, 128), new LogParameter("flags", 3, 4)
                });

        private final int mShift = 737281;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        ArpEntry(LogParameter[] value) {
            mParameters = value;
        }

        ArpEntry() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // TunnelEventListener methods
    public enum TunnelEventListener implements LogDogEvEnumInterface {

        /*onAddUnknownInterface(String ifname)*/
        ON_ADD_UNKNOWN_INTERFACE(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*onRemoveUnknownInterface(String ifname)*/
        ON_REMOVE_UNKNOWN_INTERFACE(new LogParameter[] {new LogParameter("ifname", 7, 128)}),
        /*setSystemProperty(String key, String val)*/
        SET_SYSTEM_PROPERTY(
                new LogParameter[] {
                    new LogParameter("key", 7, 128), new LogParameter("val", 7, 128)
                });

        private final int mShift = 745473;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        TunnelEventListener(LogParameter[] value) {
            mParameters = value;
        }

        TunnelEventListener() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }

    // NetworkInterfaceProvider methods
    public enum NetworkInterfaceProvider implements LogDogEvEnumInterface {

        /*getByName(String name)*/
        GET_BY_NAME(new LogParameter[] {new LogParameter("name", 7, 128)});

        private final int mShift = 753665;

        private LogParameter[] mParameters;

        public int getShift() {
            return mShift;
        }

        public LogParameter[] getParameters() {
            return mParameters;
        }

        NetworkInterfaceProvider(LogParameter[] value) {
            mParameters = value;
        }

        NetworkInterfaceProvider() {
            mParameters = new LogParameter[] {new LogParameter("text", 7, 127)};
        }
    }
}
