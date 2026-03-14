/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.efw.firewall;

import android.net.LocalSocket;
import android.net.LocalSocketAddress;
import android.support.annotation.NonNull;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** Connect to firewall daemon via socket and execute commands */
final class FirewallDaemonClient {
    private static final String FIREWALL_SOCKET = "efw_firewall";
    private static final String EXEC_OK = "OK";
    private static final String EXEC_FAIL = "FAIL";
    private static final int BUF_SIZE = 4096;
    private LocalSocket mSocket;
    private OutputStream mOutStream;
    private InputStream mInStream;
    private boolean mConnected = false;

    FirewallDaemonClient(LocalSocket socket) {
        try {
            mSocket = socket;
            LocalSocketAddress address =
                    new LocalSocketAddress(FIREWALL_SOCKET, LocalSocketAddress.Namespace.RESERVED);
            mSocket.connect(address);
            mInStream = mSocket.getInputStream();
            mOutStream = mSocket.getOutputStream();
            if (mOutStream != null) {
                mConnected = true;
            }
        } catch (IOException ex) {
            FirewallLogMsg.w("FIREWALL_SERVICE. Socket create, error: %s", ex.toString());
        }
    }

    synchronized void cleanUp() {
        if (mConnected) {
            try {
                mOutStream.close();
            } catch (IOException ex) {
                FirewallLogMsg.w("FIREWALL_SERVICE. Closing OutStream error: %s", ex.toString());
            }
            try {
                mInStream.close();
            } catch (IOException ex) {
                FirewallLogMsg.w("FIREWALL_SERVICE. Closing InStream error: %s", ex.toString());
            }
            try {
                mSocket.close();
            } catch (IOException ex) {
                FirewallLogMsg.w("FIREWALL_SERVICE. Close socket, error: %s", ex.toString());
            }
            mConnected = false;
        }
    }

    /**
     * Execute commands from array
     *
     * @param commands - List of commands
     * @return true if commands succeeded / false otherwise
     */
    synchronized boolean execCommands(@NonNull String[] commands) {
        boolean result = true;

        if (commands.length == 0) {
            FirewallLogMsg.w("FIREWALL_SERVICE. Nothing to be executed");
            return result;
        }

        for (String command : commands) {
            FirewallLogMsg.d("FIREWALL_SERVICE. Executing command: %s", command);
            byte[] buf = new byte[BUF_SIZE];
            int length = 0;
            try {
                mOutStream.write(command.getBytes());
                mOutStream.flush();
                length = mInStream.read(buf, 0, BUF_SIZE);
            } catch (IOException ex) {
                FirewallLogMsg.w(
                        "FIREWALL_SERVICE. exception when write to socket, error: %s",
                        ex.toString());
                result = false;
                break;
            }
            if (length > 0) {
                final String inResultMsg = new String(buf, 0, length, StandardCharsets.UTF_8);
                if (inResultMsg.equals(EXEC_FAIL)) {
                    result = false;
                    FirewallLogMsg.w("FIREWALL_SERVICE. Command failed to execute: %s", command);
                    break;
                } else if (inResultMsg.equals(EXEC_OK)) {
                    FirewallLogMsg.d("FIREWALL_SERVICE. Command success: %s", command);
                } else {
                    result = false;
                    FirewallLogMsg.w("FIREWALL_SERVICE. Unknown result message: %s", inResultMsg);
                    break;
                }
            } else {
                FirewallLogMsg.w("FIREWALL_SERVICE. input length: %d", length);
                result = false;
                break;
            }
        }
        return result;
    }
}
