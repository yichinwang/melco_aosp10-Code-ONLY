package android.net;

import android.util.Pair;
import java.net.InetAddress;
import java.net.UnknownHostException;

public final class IpPrefix {
    private final byte[] address;
    private final int prefixLength;

    public IpPrefix(String prefix) {
        Pair<InetAddress, Integer> ipAndMask = parseIpAndMask(prefix);
        this.address = ((InetAddress) ipAndMask.first).getAddress();
        this.prefixLength = (Integer) ipAndMask.second;
        //         this.checkAndMaskAddressAndPrefixLength();
    }

    private Pair<InetAddress, Integer> parseIpAndMask(String ipAndMaskString) {
        InetAddress address = null;
        int prefixLength = -1;

        try {
            String[] pieces = ipAndMaskString.split("/", 2);
            prefixLength = Integer.parseInt(pieces[1]);
            address = InetAddress.getByName(pieces[0]);
        } catch (Exception e) {
            System.out.println("IpPrefix. parseIpAndMask exception: " + e);
        }

        if (address != null && prefixLength != -1) {
            return new Pair(address, prefixLength);
        } else {
            throw new IllegalArgumentException("Invalid IP address and mask " + ipAndMaskString);
        }
    }

    public InetAddress getAddress() {
        try {
            return InetAddress.getByAddress(this.address);
        } catch (UnknownHostException var2) {
            throw new IllegalArgumentException("Address is invalid");
        }
    }

    public int getPrefixLength() {
        return this.prefixLength;
    }
}
