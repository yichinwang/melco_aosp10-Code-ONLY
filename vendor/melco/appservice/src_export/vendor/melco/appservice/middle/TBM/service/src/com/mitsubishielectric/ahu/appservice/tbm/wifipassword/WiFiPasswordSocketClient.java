/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import com.mitsubishielectric.ahu.appservice.tbm.Properties;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPSC_OBTAINING_SET_RESULT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPSC_OBTAINING_SET_RESULT_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPSC_OBTAINING_PASSWORD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPSC_OBTAINING_PASSWORD_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPSC_SENDING_GET_PASSWORD_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPSC_SENDING_SET_PASSWORD_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPSC_SET_PASSWORD_TOO_LONG;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * This class performs bytes conversion. Also, it sends requests to TBM and receives and processes
 * responses from it.
 */
public final class WiFiPasswordSocketClient implements IWiFiPasswordSocketClient {

    private static final int RESPONSE_TIMEOUT =
            Properties.getIntProp(Properties.PROR_WIFI_PASSWORD_RESPONSE_TIMEOUT);

    private static final int GET_REQUEST_MESSAGE_ID = 0x00;
    private static final int SET_REQUEST_MESSAGE_ID = 0x02;

    private final ISocketAdapter mSocketAdapter;

    private final ExecutorService mExecutor = Executors.newSingleThreadExecutor();

    public WiFiPasswordSocketClient(ISocketAdapter socketAdapter) {
        mSocketAdapter = Objects.requireNonNull(socketAdapter, "ISocketAdapter " +
                "instance is null.");
    }

    @Override
    public String sendGetPasswordRequest() {

        MLog.i(TBM_FUNCTION_ID, WPSC_SENDING_GET_PASSWORD_REQUEST);

        String password = sendGetPasswordRequestAsync();

        return password;
    }

    @Override
    public boolean sendSetPasswordRequest(String password) {
        if (password.length() > 255) {
            MLog.w(TBM_FUNCTION_ID, WPSC_SET_PASSWORD_TOO_LONG);
            return false;
        }

        MLog.i(TBM_FUNCTION_ID, WPSC_SENDING_SET_PASSWORD_REQUEST);

        boolean setResult = sendSetPasswordRequestAsync(password);

        return setResult;
    }

    private boolean executeSetPasswordRequest(String password) {

        final byte[] passwordBytes = password.getBytes(StandardCharsets.US_ASCII);

        // 4 bytes for start frame sequence + 1 byte for message ID
        // 1 byte for password size + password size
        final byte[] setRequestPacket = new byte[6 + passwordBytes.length];
        setRequestPacket[4] = SET_REQUEST_MESSAGE_ID;
        setRequestPacket[5] = (byte) passwordBytes.length;
        System.arraycopy(passwordBytes, 0, setRequestPacket, 6, passwordBytes.length);

        if (!mSocketAdapter.connect()) {
            return false;
        }

        mSocketAdapter.writeBytes(setRequestPacket);

        SetPasswordResponseParser parser = new SetPasswordResponseParser();

        while (!parser.setResponseReady()) {
            final byte[] readBytes = mSocketAdapter.readBytes();
            if (readBytes.length == 0) {
                break;
            }
            parser.addBytes(readBytes);
        }

        mSocketAdapter.disconnect();

        return parser.result();
    }

    private String executeGetPasswordRequest() {
        // 4 0x00 bytes - start frame sequence, 0x00 - get password request message ID
        final byte[] getRequestPacket = new byte[]{0x00, 0x00, 0x00, 0x00, GET_REQUEST_MESSAGE_ID};

        if (!mSocketAdapter.connect()) {
            return null;
        }

        mSocketAdapter.writeBytes(getRequestPacket);

        GetPasswordResponseParser parser = new GetPasswordResponseParser();

        while (!parser.getResponseReady()) {
            final byte[] readBytes = mSocketAdapter.readBytes();
            if (readBytes.length == 0) {
                break;
            }
            parser.addBytes(readBytes);
        }

        mSocketAdapter.disconnect();

        return parser.result();
    }

    private boolean sendSetPasswordRequestAsync(String password) {
        boolean result = false;
        Future<Boolean> future = mExecutor.submit(() -> executeSetPasswordRequest(password));
        try {
            MLog.i(TBM_FUNCTION_ID, WPSC_OBTAINING_SET_RESULT);
            result = future.get(RESPONSE_TIMEOUT, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            logException(WPSC_OBTAINING_SET_RESULT_EXCEPTION, e);
        } finally {
            future.cancel(true);
        }
        return result;
    }

    private String sendGetPasswordRequestAsync() {
        String result = null;
        Future<String> future = mExecutor.submit(this::executeGetPasswordRequest);
        try {
            MLog.i(TBM_FUNCTION_ID, WPSC_OBTAINING_PASSWORD);
            result = future.get(RESPONSE_TIMEOUT, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            logException(WPSC_OBTAINING_PASSWORD_EXCEPTION, e);
        } finally {
            future.cancel(true);
        }
        return result;
    }
}
