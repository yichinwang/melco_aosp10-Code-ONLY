package libcore.net;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressUtils {

    private InetAddressUtils() {}

    public static boolean isNumericAddress(String address) {
        return parseNumericAddressNoThrow(address) != null;
    }

    public static InetAddress parseNumericAddress(String address) {
        InetAddress addr = parseNumericAddressNoThrow(address);
        if (addr == null) {
            throw new IllegalArgumentException("Not a numeric IP address");
        }
        return addr;
    }

    public static InetAddress parseNumericAddressNoThrow(String address) {
        InetAddress result;
        try {
            result = InetAddress.getByName(address);
        } catch (UnknownHostException e) {
            result = null;
        }
        return result;
    }

    public static InetAddress parseNumericAddressNoThrowStripOptionalBrackets(String address) {
        return null;
    }
}
