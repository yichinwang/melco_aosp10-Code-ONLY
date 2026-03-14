/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.ADD_IP_RULE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.ADD_PPP;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.ADD_ROUTE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.ADD_VLAN;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.CHANGE_MODEM_CONTROL_FLAG;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.GET_LINK_PROPERTIES;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.GET_MODEM_CONTROL_FLAGS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.GET_NETWORK_DEVICE_INFORMATION;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.GET_NETWORK_INTERFACES;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.REMOVE_IP_RULE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.REMOVE_PPP;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.REMOVE_ROUTE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.REMOVE_VLAN;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.RUN_COMMAND;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.SET_LINK_PROPERTIES;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.SET_MAC_ADDRESS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtnetdClient.SET_MTU;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.PROP_SET_POLL_DELAY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.onFinish;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.FileUtils.readFile;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties.INVALID_NETID;

import android.content.Context;
import android.net.IConnectivityManager;
import android.net.InterfaceConfiguration;
import android.net.LinkAddress;
import android.net.NetworkState;
import android.net.NetworkUtils;
import android.net.RouteInfo;
import android.os.IBinder;
import android.os.INetworkManagementService;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnumInterface;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.Ppp.ModemFlag;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ToolId;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ExtnetdClient implements IExtnetdClient {

    /** Represents TIOCMGET ioctl (get the status of modem bits) */
    private static final int TIOCMGET = 0x5415;

    /** Represents TIOCMBIS ioctl (set the indicated modem bits) */
    private static final int TIOCMBIS = 0x5416;

    /** Represents TIOCMBIC ioctl (clear the indicated modem bits) */
    private static final int TIOCMBIC = 0x5417;

    private static final int SETUP_RETRY_COUNT = 10;
    private static final int SETUP_POLL_DELAY = Properties.getOrDefault(PROP_SET_POLL_DELAY, 50);

    private static final String RETURN_STRING = "return:";
    private static final String TOOL_IP = Integer.toString(ToolId.TOOL_IP);

    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLog =
            new Logger(ExtnetdClient.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private final INetworkManagementService mNetworkManagementService;
    private final IConnectivityManager mConnectivityManager;
    private final NetworkInterfaceProvider mInterfaceProvider;
    private final ArrayMap<String, NetworkDeviceInformation> mNdiCache = new ArrayMap<>();

    /** ExtnetdClient constructor */
    public ExtnetdClient() {
        this(new NetworkInterfaceProvider());
    }

    /**
     * ExtnetdClient constructor
     *
     * @param provider network interface provider
     */
    public ExtnetdClient(NetworkInterfaceProvider provider) {
        mInterfaceProvider = provider;

        IBinder bCS = ServiceManager.getService(Context.CONNECTIVITY_SERVICE);
        mConnectivityManager = IConnectivityManager.Stub.asInterface(bCS);

        IBinder b = ServiceManager.getService(Context.NETWORKMANAGEMENT_SERVICE);
        mNetworkManagementService = INetworkManagementService.Stub.asInterface(b);
    }

    private static String getIfaceUpDownCommand(String iface, boolean up) {
        StringBuilder cmd = new StringBuilder();
        cmd.append(TOOL_IP)
                .append(" link set dev ")
                .append(iface)
                .append(" ")
                .append(up ? "up" : "down");
        return cmd.toString();
    }

    /**
     * Adds route to the specified interface
     *
     * @param route - LinuxRoute structure with route data
     * @param callback is callback for processing result of operation
     */
    @Override
    public void addRoute(LinuxRoute route, IResultCallback callback) {
        if (route == null || callback == null) {
            mLog.e("addRoute: invalid params error: " + route + ", " + callback);
            printInvalidParamsMessage(ADD_ROUTE);
        } else {
            mLogWrapper.d(ADD_ROUTE).add(route).add(callback).write();
            routeRunCommand(route, callback, true);
        }
    }

    /**
     * Remove network route. Opposite method for #addRoute
     *
     * @param route - LinuxRoute structure with route data
     * @param callback is callback for processing result of operation
     */
    @Override
    public void removeRoute(LinuxRoute route, IResultCallback callback) {
        if (route == null || callback == null) {
            mLog.e("removeRoute: invalid params error: " + route + ", " + callback);
            printInvalidParamsMessage(REMOVE_ROUTE);
        } else {
            mLogWrapper.d(REMOVE_ROUTE).add(route).add(callback).write();
            routeRunCommand(route, callback, false);
        }
    }

    private void routeRunCommand(LinuxRoute route, IResultCallback callback, boolean addFlag) {
        String cmd = route.toCommand(addFlag);
        int result = runCommand(cmd);
        boolean ret = result == ExecRet.OK.getCode();
        extnetdCommonCallback(ret, callback);
    }

    private void extnetdCommonCallback(boolean ret, IResultCallback callback) {
        int retCode = ret ? ResultCode.RC_OK.getCode() : ResultCode.RC_ERROR.getCode();
        onFinish(callback, retCode, "");
    }

    private void addRouteInternal(RouteInfo info) {
        mLog.d("addRouteInternal: " + info);
        String iface = info.getInterface();
        int netId = getAndroidNetIdInteger(iface);

        if (netId != INVALID_NETID) {
            String netIdStr = " netid=" + netId + " RouteInfo=" + info;
            try {
                mNetworkManagementService.addRoute(netId, info);
                mLog.d("addRoute success for " + netIdStr);
            } catch (RemoteException e) {
                mLog.e("addRoute error for " + netIdStr, e);
            }
        } else {
            mLog.e("addRouteInternal: cant proceed w/o Android netId for " + iface);
        }
    }

    /**
     * Add a new routing policy rule
     *
     * @param rule structure representing Ip rule parameters
     * @param callback is callback for processing result of operation
     */
    @Override
    public void addIpRule(LinuxIpRule rule, IResultCallback callback) {
        if (rule == null || callback == null) {
            mLog.e("addIpRule: invalid params error: " + rule + ", " + callback);
            printInvalidParamsMessage(ADD_IP_RULE);
        } else {
            mLogWrapper.d(ADD_IP_RULE).add(rule).add(callback).write();
            ipRuleRunCommand(rule, callback, true);
        }
    }

    /**
     * Delete routing policy rule. Opposite method for #addIpRule
     *
     * @param rule structure representing Ip rule parameters
     * @param callback is callback for processing result of operation
     */
    @Override
    public void removeIpRule(LinuxIpRule rule, IResultCallback callback) {
        if (rule == null || callback == null) {
            mLog.e("removeIpRule: invalid params error: " + rule + ", " + callback);
            printInvalidParamsMessage(REMOVE_IP_RULE);
        } else {
            mLogWrapper.d(REMOVE_IP_RULE).add(rule).add(callback).write();
            ipRuleRunCommand(rule, callback, false);
        }
    }

    private void ipRuleRunCommand(LinuxIpRule rule, IResultCallback callback, boolean addFlag) {
        String cmd = rule.toCommand(addFlag);
        int result = runCommand(cmd);
        boolean ret = result == ExecRet.OK.getCode();
        extnetdCommonCallback(ret, callback);
    }

    private int getAndroidNetIdInteger(String iface) {
        int ret = INVALID_NETID;
        if (iface != null) {
            List<NetworkState> netStates = new ArrayList<>();
            try {
                netStates = Arrays.asList(mConnectivityManager.getAllNetworkState());
            } catch (RemoteException e) {
                mLog.e("getNetId error: getAllNetworkState", e);
            }

            StringBuilder netStatesStr = new StringBuilder();
            netStatesStr.append(" in CM.getAllNetworkState()={");
            for (NetworkState state : netStates) {
                android.net.LinkProperties stateLP = state.linkProperties;
                String stateIface = stateLP.getInterfaceName();
                int stateId = state.network.netId;
                if (iface.equals(stateIface)) {
                    ret = stateId;
                }
                netStatesStr.append(stateIface).append("=").append(stateId).append(";");
            }
            netStatesStr.append("}");

            if (ret == INVALID_NETID) {
                mLog.e("error: Android netId not found for " + iface + netStatesStr);
            } else {
                mLog.d("Found netId " + ret + netStatesStr);
            }
        } else {
            mLog.e("getNetId error: interface is null");
        }

        return ret;
    }

    private int performSetInterfaceStatusCmd(String iface, boolean status) {
        int ret = ExecRet.EXEC_ERROR.getCode();
        if (iface != null) {
            String cmd = getIfaceUpDownCommand(iface, status);
            ret = runCommand(cmd);
            if (ret != ExecRet.OK.getCode()) {
                String error = ExecRet.getStringFor(ret);
                mLog.e(
                        "setInterfaceStatusInternal "
                                + iface
                                + ", cmd="
                                + cmd
                                + ", ret="
                                + ret
                                + ": "
                                + error);
            }
        } else {
            mLog.d("setInterfaceStatus skipped as interface not supplied");
        }
        return ret;
    }

    /**
     * Set link properties for the specified interface (encapsulated to LinkProperties)
     *
     * @param props - new link properties
     */
    @Override
    public void setLinkProperties(LinkProperties props, IResultCallback callback) {
        if (props == null || callback == null) {
            mLog.e("setLinkProperties: invalid params error: " + props + ", " + callback);
            printInvalidParamsMessage(SET_LINK_PROPERTIES);
        } else {
            mLog.d("setLinkProperties " + props);
            mLogWrapper
                    .d(SET_LINK_PROPERTIES)
                    .add(props.getSystemRepresentation())
                    .add(callback)
                    .write();
            String iface = props.getInterfaceName();

            if (trySetLinkUpDown(props, iface, callback)) {
                if (trySetInterfaceConfigForProperties(props, iface, callback)) {
                    props.getRoutes().forEach(this::addRouteInternal);
                    if (setDnsServers(props, callback)) {
                        onFinish(callback, ResultCode.RC_OK.getCode(), "");
                    }
                }
            }
        }
    }

    protected void setInterfaceConfigForProperties(LinkProperties props, String iface)
            throws RemoteException {
        for (LinkAddress linkAddress : props.getLinkAddresses()) {
            InterfaceConfiguration cfg = new InterfaceConfiguration();
            cfg.setLinkAddress(linkAddress);
            mNetworkManagementService.setInterfaceConfig(iface, cfg);
            mLog.d("setLinkProperties: setInterfaceConfig ok for " + cfg);
        }
    }

    private boolean setDnsServers(LinkProperties props, IResultCallback callback) {
        boolean status = false;
        List<InetAddress> dnsServers = props.getDnsServers();
        int dnsCount = dnsServers.size();
        if (dnsCount > 0) {
            String[] dnsServersStr = new String[dnsCount];
            for (int i = 0; i < dnsCount; i++) {
                dnsServersStr[i] = dnsServers.get(i).getHostAddress();
            }
            String domains = props.getDomains();
            int netId = props.getNetID();
            String iface = props.getInterfaceName();
            if (netId == INVALID_NETID) {
                netId = getAndroidNetIdInteger(iface);
            }

            if (netId == INVALID_NETID) {
                mLog.e(
                        "setDnsServers error: no netId for "
                                + iface
                                + ", skip dns "
                                + dnsServersStr[0]);
            } else {
                String params =
                        "setDnsConfiguration("
                                + netId
                                + ","
                                + dnsServersStr[0]
                                + ","
                                + domains
                                + ")";
                try {
                    // TODO: FIXME: setDnsConfigurationForNetwork is missing from
                    // NetworkManagementService
                    // Was added in "Add Gservices settings for resolver configuration" patch from
                    // google
                    // Possible API change in Android 10
                    //                    mNetworkManagementService.setDnsConfigurationForNetwork(
                    //                            netId, dnsServersStr, domains);
                    status = true;
                    mLog.d("setDnsServers: Ok for " + params);
                } catch (Exception e) {
                    mLog.e("setDnsServers error for " + params, e);
                    onFinish(callback, ResultCode.RC_REMOTE_EXCEPTION, e.toString());
                }
            }
        } else {
            status = true;
        }
        return status;
    }

    /**
     * Get link properties of the specified interface
     *
     * @param iface - specified interface
     * @param callback - functional interface which receives LinkProperties instance
     * @return resultCode - operation result code
     */
    @Override
    public int getLinkProperties(String iface, ILinkPropertiesCallback callback) {
        int result = ResultCode.RC_ERROR.getCode();
        if (iface == null || callback == null) {
            mLog.e("getLinkProperties: invalid params error: " + iface + ", " + callback);
            result = ResultCode.RC_INCORRECT_PARAMETERS.getCode();
        } else {
            LinkProperties props;
            List<NetworkState> netStates = new ArrayList<>();
            try {
                netStates = Arrays.asList(mConnectivityManager.getAllNetworkState());
            } catch (Exception e) {
                mLog.e("CM.getAllNetworkState error", e);
            }

            props = getLinkPropsFromState(netStates, iface);

            if (props == null) {
                props = getLinkPropsWithInterfaceConfig(iface);
            }

            if (props != null) {
                try {
                    callback.onLinkPropertiesRetrieve(props);
                    result = ResultCode.RC_OK.getCode();
                } catch (RemoteException e) {
                    mLog.e("getLinkProperties callback error " + iface, e);
                    result = ResultCode.RC_ERROR.getCode();
                }
            }
        }
        mLogWrapper
                .d(
                        GET_LINK_PROPERTIES,
                        RETURN_STRING + ResultCode.getStringRepresentationFor(result))
                .write();
        return result;
    }

    @Override
    public void setInterfaceStatus(String iface, boolean status, IResultCallback callback) {
        ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
        if (callback != null) {
            if (!TextUtils.isEmpty(iface)) {
                int ret = performSetInterfaceStatusCmd(iface, status);
                result = ret == ExecRet.OK.getCode() ? ResultCode.RC_OK : ResultCode.RC_ERROR;
            } else {
                mLog.d("setInterfaceStatus skipped as interface not supplied");
            }
            onFinish(
                    callback,
                    result,
                    "setInterfaceStatus was performed. Status:" + status + ", iface:" + iface);
        } else {
            mLog.e("Error: callback == null");
        }
    }

    private LinkProperties getLinkPropsFromState(List<NetworkState> netStates, String iface) {
        LinkProperties result = null;
        for (NetworkState state : netStates) {
            android.net.LinkProperties stateLP = state.linkProperties;
            String stateIface = stateLP.getInterfaceName();
            if (iface.equals(stateIface)) {
                mLog.d(
                        "getLinkProperties got for "
                                + iface
                                + ": "
                                + stateLP
                                + ","
                                + state.networkInfo
                                + ","
                                + state.networkCapabilities
                                + ","
                                + state.network
                                + ","
                                + state.subscriberId
                                + ","
                                + state.networkId);
                result = new LinkProperties(stateLP);
            }
        }
        return result;
    }

    private LinkProperties getLinkPropsWithInterfaceConfig(String iface) {
        InterfaceConfiguration config = null;
        try {
            config = mNetworkManagementService.getInterfaceConfig(iface);
        } catch (RemoteException e) {
            mLog.e("NMS.getInterfaceConfig error for " + iface, e);
        }
        LinkProperties props = null;
        if (config != null) {
            props = new LinkProperties();
            props.setInterfaceName(iface);
            props.addLinkAddress(config.getLinkAddress());
            parseForLinkProperties(iface, props);
        }
        return props;
    }

    private void parseForLinkProperties(String iface, LinkProperties props) {
        for (String s : readFile("/proc/net/route")) {
            String[] f = s.split("\t");
            if (f.length == 0 || !f[0].equals(iface)) {
                continue;
            }
            String dest = f[1];
            String gate = f[2];
            String mask = f[7];
            try {
                InetAddress destAddr =
                        NetworkUtils.intToInetAddress((int) Long.parseLong(dest, 16));
                int prefixLength =
                        NetworkUtils.netmaskIntToPrefixLength((int) Long.parseLong(mask, 16));
                LinkAddress linkAddress = new LinkAddress(destAddr, prefixLength);
                InetAddress gatewayAddr =
                        NetworkUtils.intToInetAddress((int) Long.parseLong(gate, 16));

                RouteInfo route = new RouteInfo(linkAddress, gatewayAddr);
                props.addRoute(route);
            } catch (NumberFormatException e) {
                mLog.e("Error parsing route string: " + s, e);
            }
        }

        for (String s : readFile("/proc/net/ipv6_route")) {
            String[] f = s.split("\\s+");
            String iface2 = f.length < 9 ? null : f[9].trim();
            if (!iface.equals(iface2)) {
                continue;
            }
            String dest = f[0];
            String prefix = f[1];
            String gate = f[4];
            try {
                int prefixLength = Integer.parseInt(prefix, 16);
                InetAddress destAddr = NetworkUtils.hexToInet6Address(dest);
                LinkAddress linkAddress = new LinkAddress(destAddr, prefixLength);
                InetAddress gateAddr = NetworkUtils.hexToInet6Address(gate);
                RouteInfo route = new RouteInfo(linkAddress, gateAddr);

                props.addRoute(route);

            } catch (IllegalArgumentException e) {
                mLog.e("Error parsing route6 string, not implemented. " + e.getMessage());
            }
        }
    }

    /**
     * Returns all network interfaces
     *
     * @return - map of available interfaces and their status, true - if link up, false - if link
     *     down
     */
    @Override
    public Map<String, Boolean> getNetworkInterfaces() {
        mLogWrapper.d(GET_NETWORK_INTERFACES).write();
        ArrayMap<String, Boolean> all = new ArrayMap<>();
        String[] ifacelist = new String[0];
        try {
            ifacelist = mNetworkManagementService.listInterfaces();
        } catch (Exception e) {
            mLog.e("NMS.listInterfaces error", e);
        }

        for (String iface : ifacelist) {
            try {
                InterfaceConfiguration config = mNetworkManagementService.getInterfaceConfig(iface);
                boolean up = config.isUp();
                all.put(iface, up);
            } catch (RemoteException e) {
                mLog.e("NMS.getInterfaceConfig error for " + iface, e);
            }
        }
        mLog.d("getNetworkInterfaces return " + all);
        mLogWrapper.d(GET_NETWORK_INTERFACES, RETURN_STRING + all).write();
        return all;
    }

    protected synchronized int runCommand(String cmd) {
        mLog.d("runCommand: " + cmd);
        mLogWrapper.d(RUN_COMMAND).add(cmd, true).write();
        int ret = CppClient.sendcommand(cmd);
        if (ret < ExecRet.OK.getCode()) {
            String error = ExecRet.getStringFor(ret);
            mLog.e("runCommand error for " + cmd + " = " + ret + ": " + error);
        } else {
            mLog.d("runCommand success for " + cmd);
        }
        mLogWrapper.d(RUN_COMMAND, RETURN_STRING + ExecRet.getStringFor(ret)).write();
        return ret;
    }

    private void changeIpFilter(NetFilterCommand rule, IResultCallback callback, boolean isAdd) {
        final String action = isAdd ? "add" : "remove";
        if (rule == null || callback == null) {
            mLog.e(action + "IpFilter invalid params error: " + rule + ", " + callback);
        } else {
            String cmd = rule.toCommand(isAdd);
            int ret = runCommand(cmd);
            int result = ResultCode.RC_OK.getCode();
            String error = "";
            if (ret != ExecRet.OK.getCode()) {
                result = ResultCode.RC_ERROR.getCode();
                error = ExecRet.getStringFor(ret);
                mLog.e(action + "IpFilter error for " + cmd + " = " + ret + ": " + error);
            }
            onFinish(callback, result, error);
        }
    }

    /**
     * Request for add iptables rule
     *
     * @param rule - is a rule for the iptables, defined by NetFilterCommand class
     * @param callback - callback for processing the result of operation
     */
    @Override
    public void addIpFilter(NetFilterCommand rule, IResultCallback callback) {
        changeIpFilter(rule, callback, true);
    }

    /**
     * Request for remove iptables rule
     *
     * @param rule - is a rule for the iptables, defined by NetFilterCommand class
     * @param callback - callback for processing the result of operation
     */
    @Override
    public void removeIpFilter(NetFilterCommand rule, IResultCallback callback) {
        changeIpFilter(rule, callback, false);
    }

    /**
     * Returns detailed information of all available networks
     *
     * @return - list with detailed info
     */
    @Override
    public List<NetworkDeviceInformation> getAllNetworkDeviceInformation() {
        ArrayList<NetworkDeviceInformation> deviceInfo = new ArrayList<>();
        Map<String, Boolean> ifacelist = this.getNetworkInterfaces();

        for (Map.Entry<String, Boolean> entry : ifacelist.entrySet()) {
            String iface = entry.getKey();
            NetworkDeviceInformation dev = getNetworkDeviceInformation(iface);
            if (dev != null) {
                deviceInfo.add(dev);
            }
        }

        mLog.d("getAllNetworkDeviceInformation return " + deviceInfo);
        return deviceInfo;
    }

    /**
     * Returns detailed information for the specified network interface
     *
     * @param iface - specified interface name
     * @return detailed info about specified interface
     */
    @Override
    public NetworkDeviceInformation getNetworkDeviceInformation(String iface) {
        mLogWrapper.d(GET_NETWORK_DEVICE_INFORMATION).add(iface, true).write();
        final String logPrefix = " getNetworkDeviceInformation(" + iface + ") ";
        NetworkDeviceInformation deviceInfo = new NetworkDeviceInformation(iface);

        String infoString;
        if (deviceInfo.isEmpty()) {
            infoString = deviceInfo.toString();
            mLog.d(logPrefix + "is empty");
        } else {
            infoString = getNdiStringToLog(iface, deviceInfo);
            mLog.d(logPrefix + "return " + infoString);
        }
        mLogWrapper.d(GET_NETWORK_DEVICE_INFORMATION, RETURN_STRING + infoString).write();
        return deviceInfo;
    }

    /**
     * Creates new VLAN interface
     *
     * @param iface - physical inteface that will be used for VLAN
     * @param vlanId - ID for the VLAN interface
     * @param callback - callback for processing the result of operation
     */
    @Override
    public void addVlan(String iface, int vlanId, IResultCallback callback) {
        if (iface == null || callback == null) {
            mLog.e("addVlan: invalid params error: " + iface + ", " + callback);
            printInvalidParamsMessage(ADD_VLAN);
        } else {
            addVlanProcessCommands(iface, vlanId, callback);
        }
    }

    private void addVlanProcessCommands(String iface, int vlanId, IResultCallback callback) {
        String ifaceVlan = iface + "." + vlanId;
        String callbackResult = ifaceVlan;
        StringBuilder cmd = new StringBuilder();
        cmd.append(TOOL_IP)
                .append(" link add link ")
                .append(iface)
                .append(" name ")
                .append(ifaceVlan)
                .append(" type vlan id ")
                .append(vlanId);
        int ret = runCommand(cmd.toString());
        int result = ResultCode.RC_ERROR.getCode();

        if (ret != ExecRet.OK.getCode()) {
            String error = callbackResult = ExecRet.getStringFor(ret);
            mLog.e("addVlan error for " + cmd + " = " + ret + ": " + error);
        } else {
            result = ResultCode.RC_OK.getCode();
            mLog.d("addVlan success for " + ifaceVlan);
            Map<String, Boolean> ifacelist = getNetworkInterfaces();
            if (!ifacelist.containsKey(iface) || Boolean.FALSE.equals(ifacelist.get(iface))) {
                mLog.e("addVlan: parent iface " + iface + " is down, so can't set up " + ifaceVlan);
            } else {
                ret = runCommand(getIfaceUpDownCommand(ifaceVlan, true));
                if (ret != ExecRet.OK.getCode()) {
                    result = ResultCode.RC_ERROR.getCode();
                    String error =
                            callbackResult =
                                    "addVlan error: "
                                            + ifaceVlan
                                            + " successfully added but could not Up it. "
                                            + ExecRet.getStringFor(ret)
                                            + " for cmd="
                                            + cmd
                                            + " ret="
                                            + ret;
                    mLog.e(error);
                }
            }
        }
        onFinish(callback, result, callbackResult);
    }

    /**
     * Removes VLAN interface
     *
     * @param iface - specified VLAN interface
     * @param callback - callback for processing the result of operation
     */
    @Override
    public void removeVlan(String iface, IResultCallback callback) {
        if (iface == null || callback == null) {
            mLog.e("removeVlan: invalid params error: " + iface + ", " + callback);
            printInvalidParamsMessage(REMOVE_VLAN);
        } else {
            removeVlanProcessParameters(iface, callback);
        }
    }

    /**
     * Add ppp connection
     *
     * @param pppConnectionCommand configuration for staring ppp connection
     * @param callback is a callback method to process result of operation
     */
    @Override
    public void addPpp(PppConnectionCommand pppConnectionCommand, IResultCallback callback) {
        if (pppConnectionCommand == null || callback == null) {
            mLog.e("addPpp: invalid params error: " + pppConnectionCommand + ", " + callback);
            printInvalidParamsMessage(ADD_PPP);
        } else {
            mLogWrapper.d(ADD_IP_RULE).add(pppConnectionCommand).add(callback).write();
            handlePppRunCommand(pppConnectionCommand, callback);
        }
    }

    /**
     * Remove ppp connection. This is opposite method for #addPpp
     *
     * @param pppId is an id of ppp connection
     * @param callback is a callback to process result of operation
     */
    @Override
    public void removePpp(int pppId, IResultCallback callback) {
        if (pppId == 0 || callback == null) {
            mLog.e("removePpp: invalid params error: " + pppId + ", " + callback);
            printInvalidParamsMessage(REMOVE_PPP);
        } else {
            mLogWrapper.d(REMOVE_PPP).add(pppId).add(callback).write();
            removePppRunCommand(pppId, callback);
        }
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
            String ttyPath, String flagName, boolean flagValue, IResultCallback callback) {
        if (TextUtils.isEmpty(ttyPath) || TextUtils.isEmpty(flagName) || callback == null) {
            mLog.e(
                    "changeModemControlFlag: invalid params error: "
                            + ttyPath
                            + ", "
                            + flagName
                            + ", "
                            + flagValue
                            + ", "
                            + callback);
            printInvalidParamsMessage(CHANGE_MODEM_CONTROL_FLAG);
        } else {
            changeModemControlFlagRunCommand(ttyPath, flagName, flagValue, callback);
        }
    }

    /**
     * Gets serial modem control flags.
     *
     * @param ttyPath is a path to serial modem device
     * @param callback is a callback to process result of operation. ioctl execution result (flags
     *     values) will be passed by this callback.
     */
    @Override
    public void getModemControlFlags(String ttyPath, IResultCallback callback) {
        if (TextUtils.isEmpty(ttyPath) || callback == null) {
            mLog.e("getModemControlFlags: invalid params error: " + ttyPath + ", " + callback);
            printInvalidParamsMessage(GET_MODEM_CONTROL_FLAGS);
        } else {
            getModemControlFlagsRunCommand(ttyPath, callback);
        }
    }

    /**
     * Add a new ARP table entry
     *
     * @param arpEntry structure representing ARP table entry
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback parameter is null
     */
    @Override
    public void addArpEntry(ArpEntry arpEntry, IResultCallback callback) {
        modifyArpCommand(arpEntry, callback, true);
    }

    /**
     * Delete existing ARP table entry. Opposite method for #addArpEntry
     *
     * @param arpEntry structure representing ARP table entry
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback parameter is null
     * @see #addIpRule
     */
    @Override
    public void removeArpEntry(ArpEntry arpEntry, IResultCallback callback) {
        modifyArpCommand(arpEntry, callback, false);
    }

    /**
     * Sets mac address of provided network interface
     *
     * @param iface is a network inteface name
     * @param mac is a mac address value
     * @param callback is a callback to process result of operation.
     * @throws IllegalArgumentException if callback parameter is null
     */
    @Override
    public void setMacAddress(
            @NonNull String iface, @NonNull String mac, @NonNull IResultCallback callback) {
        mLogWrapper.d(SET_MAC_ADDRESS).add(iface).add(mac).write();
        boolean ret = false;
        if (mac.equalsIgnoreCase(getMacAddress(iface))) {
            mLogWrapper.d(SET_MAC_ADDRESS, "Correct mac is already set").write();
            ret = true;
        } else {
            String cmd = getSetMacAddressCommand(iface, mac);
            int result = runCommand(cmd);

            if (ExecRet.OK.getCode() == result) {
                for (int i = 0; i < SETUP_RETRY_COUNT; i++) {
                    if (!mac.equalsIgnoreCase(getMacAddress(iface))) {
                        mLog.d("Mac is not set. retry count: " + i);
                        mLogWrapper.d(SET_MAC_ADDRESS, "Mac is not set. retry count: " + i).write();
                        try {
                            Thread.sleep(SETUP_POLL_DELAY);
                        } catch (InterruptedException e) {
                            mLog.e(e.getMessage());
                            Thread.currentThread().interrupt();
                        }
                    } else {
                        ret = true;
                        mLog.d("Mac is set.");
                        mLogWrapper.d(SET_MAC_ADDRESS, "Mac is set.").write();
                        break;
                    }
                }
            }
        }

        extnetdCommonCallback(ret, callback);
    }

    /**
     * Sets mtu of provided network interface
     *
     * @param iface is a network inteface name
     * @param mtu is a mtu value
     * @param callback is a callback to process result of operation.
     * @throws IllegalArgumentException if callback parameter is null
     */
    @Override
    public void setMtu(@NonNull String iface, int mtu, @NonNull IResultCallback callback) {
        mLogWrapper.d(SET_MTU).add(iface).add(mtu).write();

        boolean ret = false;
        if (mtu == getMtu(iface)) {
            mLogWrapper.d(SET_MTU, "Correct mtu is already set").write();
            ret = true;
        } else {
            String cmd = getSetMtuCommand(iface, mtu);
            int result = runCommand(cmd);

            if (ExecRet.OK.getCode() == result) {
                for (int i = 0; i < SETUP_RETRY_COUNT; i++) {
                    if (mtu != getMtu(iface)) {
                        mLog.d("Mtu is not set. retry count: " + i);
                        mLogWrapper.d(SET_MTU, "Mtu is not set. retry count: " + i).write();
                        try {
                            Thread.sleep(SETUP_POLL_DELAY);
                        } catch (InterruptedException e) {
                            mLog.e(e.getMessage());
                            Thread.currentThread().interrupt();
                        }
                    } else {
                        ret = true;
                        mLog.d("Mtu is set.");
                        mLogWrapper.d(SET_MTU, "Mtu is set.").write();
                        break;
                    }
                }
            }
        }

        extnetdCommonCallback(ret, callback);
    }

    private String getMacAddress(@NonNull String iface) {
        mLog.d("getMacAddress for: " + iface);
        String result = "";

        try {
            result = mNetworkManagementService.getInterfaceConfig(iface).getHardwareAddress();
            mLog.d("getMacAddress result: " + result);
        } catch (RemoteException e) {
            mLog.e(e.getMessage());
        }

        return result;
    }

    private int getMtu(@NonNull String iface) {
        mLog.d("getMtu for: " + iface);
        int result = 0;
        try {
            NetworkInterface netIface = mInterfaceProvider.getByName(iface);
            if (netIface != null) {
                result = netIface.getMTU();
                mLog.d("getMtu result: " + result);
            } else {
                mLog.d("getMtu. Interface not found");
            }
        } catch (SocketException e) {
            mLog.e(e.getMessage());
        }

        return result;
    }

    private String getSetMacAddressCommand(String iface, String mac) {
        StringBuilder cmd = new StringBuilder();
        cmd.append(TOOL_IP).append(" link set dev ").append(iface).append(" address ").append(mac);
        return cmd.toString();
    }

    private String getSetMtuCommand(String iface, int mtu) {
        StringBuilder cmd = new StringBuilder();
        cmd.append(TOOL_IP).append(" link set dev ").append(iface).append(" mtu ").append(mtu);
        return cmd.toString();
    }

    private void modifyArpCommand(ArpEntry entry, IResultCallback callback, boolean addFlag) {
        String cmd = entry.toCommand(addFlag);
        boolean ret;
        if (!cmd.isEmpty()) {
            int result = runCommand(cmd);
            ret = result == ExecRet.OK.getCode();
        } else {
            ret = false;
        }
        extnetdCommonCallback(ret, callback);
    }

    private void handlePppRunCommand(
            PppConnectionCommand pppConnectionCommand, IResultCallback callback) {
        // Prepare custom chap-secrets file for connection
        if (pppConnectionCommand.isChapCredentialsValid()) {
            int result = pppSecretsRunCommand(pppConnectionCommand);
            if (result == ExecRet.OK.getCode()) {
                pppConnectRunCommand(pppConnectionCommand, callback);
            } else {
                mLog.e(
                        "ChapSecrets passing error: "
                                + ResultCode.getStringRepresentationFor(result));
                Utils.onFinish(callback, ResultCode.RC_PPPSECRETS_ERROR.getCode(), null);
            }
        } else {
            // Run pppd command using default credentials
            pppConnectRunCommand(pppConnectionCommand, callback);
        }
    }

    private void pppConnectRunCommand(PppConnectionCommand pppCommand, IResultCallback cb) {
        String cmd = pppCommand.getPppCommand(true);
        int result = runCommand(cmd);
        pppCommand.setPppId(result);
        pppCallback(pppCommand.getPppId() > 0, pppCommand.getPppId(), cb);
    }

    private int pppSecretsRunCommand(PppConnectionCommand pppCommand) {
        String cmd = pppCommand.getAddSecretsCommand();
        return runCommand(cmd);
    }

    private void removePppRunCommand(int pppId, IResultCallback callback) {
        // Run kill command to stop pppd
        String cmd = ToolId.TOOL_KILL + " -INT " + pppId;
        int result = runCommand(cmd);
        pppCallback(result == ExecRet.OK.getCode(), pppId, callback);
    }

    private void changeModemControlFlagRunCommand(
            String ttyPath, String flagName, boolean flagValue, IResultCallback callback) {
        ResultCode resultCode = ResultCode.RC_INCORRECT_PARAMETERS;
        ModemFlag modemFlag = ModemFlag.fromControlFlagString(flagName);
        if (modemFlag != null) {
            String cmd =
                    String.join(
                            " ",
                            Arrays.asList(
                                    String.valueOf(ToolId.IOCTL),
                                    ttyPath,
                                    String.valueOf(flagValue ? TIOCMBIS : TIOCMBIC),
                                    String.valueOf(modemFlag.getMask())));
            resultCode =
                    runCommand(cmd) == ExecRet.OK.getCode()
                            ? ResultCode.RC_OK
                            : ResultCode.RC_ERROR;
        }
        onFinish(callback, resultCode, null);
    }

    private void getModemControlFlagsRunCommand(String ttyPath, IResultCallback callback) {
        String cmd =
                String.join(
                        " ",
                        Arrays.asList(
                                String.valueOf(ToolId.IOCTL), ttyPath, String.valueOf(TIOCMGET)));
        int result = runCommand(cmd);
        ResultCode code =
                result != ExecRet.EXEC_ERROR.getCode() ? ResultCode.RC_OK : ResultCode.RC_ERROR;
        onFinish(callback, code, String.valueOf(result));
    }

    private void pppCallback(boolean ret, int pid, IResultCallback callback) {
        int retCode = ret ? ResultCode.RC_OK.getCode() : ResultCode.RC_ERROR.getCode();
        onFinish(callback, retCode, String.valueOf(pid));
    }

    private void removeVlanProcessParameters(String iface, IResultCallback callback) {
        boolean callbackCalled = false;
        String error;
        String name = "removeVlan(iface=" + iface + ") ";

        Map<String, Boolean> ifacelist = getNetworkInterfaces();
        if (!ifacelist.containsKey(iface) || Boolean.FALSE.equals(ifacelist.get(iface))) {
            error = name + "does not exists";
            mLog.e(error);
            onFinish(callback, ResultCode.RC_INCORRECT_PARAMETERS, error);
            callbackCalled = true;
        }

        if (!callbackCalled && iface.indexOf('.') < 1) {
            error = name + "invalid iface parameter";
            mLog.e(error);
            onFinish(callback, ResultCode.RC_INCORRECT_PARAMETERS, error);
            callbackCalled = true;
        }

        if (!callbackCalled) {
            removeVlanProcessCommands(iface, callback);
        }
    }

    private void removeVlanProcessCommands(String iface, IResultCallback callback) {
        int result = ResultCode.RC_OK.getCode();
        String errorValue = "";
        String linkDownCmd = getIfaceUpDownCommand(iface, false);
        int ret = runCommand(linkDownCmd);
        if (ret != ExecRet.OK.getCode()) {
            result = ResultCode.RC_ERROR.getCode();
            errorValue =
                    "removeVlan error for cmd:" + linkDownCmd + ": " + ExecRet.getStringFor(ret);
            mLog.e(errorValue);
        } else {
            StringBuilder cmd = new StringBuilder();
            cmd.append(TOOL_IP).append(" link delete ").append(iface);
            ret = runCommand(cmd.toString());

            if (ret != ExecRet.OK.getCode()) {
                result = ResultCode.RC_ERROR.getCode();
                errorValue = "removeVlan error for cmd:" + cmd + ": " + ExecRet.getStringFor(ret);
                mLog.e(errorValue);
            }
        }

        if (result == ResultCode.RC_OK.getCode()) {
            mLog.d("removeVlan success for " + iface);
        }

        onFinish(callback, result, errorValue);
    }

    private void printInvalidParamsMessage(LogDogEvEnumInterface log) {
        mLogWrapper.i(log, "Invalid params").write();
    }

    private boolean trySetLinkUpDown(LinkProperties props, String iface, IResultCallback callback) {
        boolean result = false;

        if (performSetInterfaceStatusCmd(iface, props.isAvailable()) != ExecRet.OK.getCode()) {
            onFinish(callback, ResultCode.RC_ERROR, "Interface link up failed");
        } else {
            result = true;
        }

        return result;
    }

    private boolean trySetInterfaceConfigForProperties(
            LinkProperties props, String iface, IResultCallback callback) {
        boolean result = true;

        try {
            setInterfaceConfigForProperties(props, iface);
        } catch (Exception e) {
            mLog.e("NMS.setInterfaceConfig error iface=" + iface, e);
            onFinish(callback, ResultCode.RC_REMOTE_EXCEPTION, e.toString());
            result = false;
        }

        return result;
    }

    private enum ExecRet {
        OK(0),
        EXEC_ERROR(-1),
        PIPE_ERROR(-2);
        private final int mCode;

        ExecRet(int code) {
            this.mCode = code;
        }

        public static String getStringFor(int code) {
            String status = "UnknownError";
            for (ExecRet c : ExecRet.values()) {
                if (c.getCode() == code) {
                    status = c.toString();
                }
            }
            return status;
        }

        @Override
        public String toString() {
            return this == OK || this == EXEC_ERROR || this == PIPE_ERROR
                    ? this.name()
                    : "UnknownError";
        }

        public int getCode() {
            return mCode;
        }
    }

    private String getNdiStringToLog(String iface, NetworkDeviceInformation deviceInfo) {
        String infoString;
        NetworkDeviceInformation saved = mNdiCache.get(iface);
        if (deviceInfo.equals(saved)) {
            infoString = deviceInfo.toString();
        } else {
            mNdiCache.put(iface, deviceInfo);
            infoString = deviceInfo.toDetailedString();
        }
        return infoString;
    }
}
