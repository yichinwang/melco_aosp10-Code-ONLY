/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.net;

public class ConnectivityManager {
    public Network getActiveNetwork() {
        return new Network();
    }
    public LinkProperties getLinkProperties(Network net) {
        return new LinkProperties();
    }
}
