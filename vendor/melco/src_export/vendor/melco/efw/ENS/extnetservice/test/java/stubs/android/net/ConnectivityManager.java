package android.net;

public class ConnectivityManager {

    public static final int TYPE_MOBILE = 0;
    public static final int TYPE_ETHERNET = 9;
    public static final int TYPE_VPN = 17;

    public static final int MAX_NETWORK_TYPE = TYPE_VPN;

    private static final int MIN_NETWORK_TYPE = TYPE_MOBILE;

    private NetworkAgent mNetworkAgent = null;

    private int mNetId = 1;

    public static String getNetworkTypeName(int type) {
        switch (type) {
            case -1:
                return "NONE";
            case 0:
                return "MOBILE";
            case 1:
                return "WIFI";
            case 2:
                return "MOBILE_MMS";
            case 3:
                return "MOBILE_SUPL";
            case 4:
                return "MOBILE_DUN";
            case 5:
                return "MOBILE_HIPRI";
            case 6:
                return "WIMAX";
            case 7:
                return "BLUETOOTH";
            case 8:
                return "DUMMY";
            case 9:
                return "ETHERNET";
            case 10:
                return "MOBILE_FOTA";
            case 11:
                return "MOBILE_IMS";
            case 12:
                return "MOBILE_CBS";
            case 13:
                return "WIFI_P2P";
            case 14:
                return "MOBILE_IA";
            case 15:
                return "MOBILE_EMERGENCY";
            case 16:
                return "PROXY";
            case 17:
                return "VPN";
            default:
                return Integer.toString(type);
        }
    }

    public static boolean isNetworkTypeValid(int networkType) {
        return MIN_NETWORK_TYPE <= networkType && networkType <= MAX_NETWORK_TYPE;
    }

    public NetworkInfo getNetworkInfo(Network network) {
        return new NetworkInfo(0, 0, "", "");
    }

    public void requestNetwork(NetworkRequest request, NetworkCallback networkCallback) {}

    public void unregisterNetworkCallback(NetworkCallback nc) {}

    public NetworkCapabilities getNetworkCapabilities(Network network) {
        return null;
    }

    public Network[] getAllNetworks() {
        return new Network[1];
    }

    public static class NetworkCallback {
        public void onAvailable(Network network) {}
    }

    public void setNetworkAgent(NetworkAgent agent) {
        agent.netId = mNetId;
        mNetworkAgent = agent;
    }

    public NetworkAgent getNetworkAgent() {
        return mNetworkAgent;
    }

    public void clearNetworkAgent() {
        mNetworkAgent = null;
    }

    public void setNetId(int netId) {
        mNetId = netId;
    }
}
