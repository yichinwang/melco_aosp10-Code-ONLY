package android.net;

import java.net.Inet4Address;
import java.net.InetAddress;

public class LinkAddress {
    public LinkAddress(String addr) {}

    public LinkAddress(InetAddress adr, int i) {}

    public boolean addLinkAddress(LinkAddress addr) {
        return true;
    }

    public InetAddress getAddress() {
        return Inet4Address.getLoopbackAddress();
    }

    public int getPrefixLength() {
        return 2;
    }
}
