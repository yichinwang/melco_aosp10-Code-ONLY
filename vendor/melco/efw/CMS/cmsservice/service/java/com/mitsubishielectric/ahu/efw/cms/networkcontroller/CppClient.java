/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.networkcontroller;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CppClientEnum.CALL_CONNECT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CppClientEnum.CALL_DISCONNECT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CppClientEnum.CALL_SEND_COMMAND;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CPP_CLIENT;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Objects;

public class CppClient implements ICppClient {
    private static final LogdogCMS mLog = new LogdogCMSImpl(CPP_CLIENT);
    private static final long EMPTY_SOCKET_REF = 0x00;
    private final Object mLock = new Object();
    private long mSocketRef;

    static {
        System.loadLibrary("cmsextnetdclient"); // libextnetdclient.so
    }

    private static native long create();

    private static native void delete(long socketAddress);

    private static native boolean connect(long socketAddress);

    private static native void disconnect(long socketAddress);

    private static native int sendcommand(long socketAddress, @NonNull String buf);

    @Override
    public boolean callConnect() {
        boolean result;
        mLog.m(CALL_CONNECT);
        synchronized (mLock) {
            if (mSocketRef == EMPTY_SOCKET_REF) {
                mSocketRef = create();
                result = connect(mSocketRef);
                if (!result) {
                    delete(mSocketRef);
                    mSocketRef = EMPTY_SOCKET_REF;
                }
            } else {
                mLog.m(CALL_CONNECT, "Unable to connect, socket: " + mSocketRef);
                result = false;
            }
        }
        mLog.m(CALL_CONNECT, result, mSocketRef);
        return result;
    }

    @Override
    public void callDisconnect() {
        synchronized (mLock) {
            mLog.m(CALL_DISCONNECT, "Disconnecting socket: " + mSocketRef);
            disconnect(mSocketRef);
            delete(mSocketRef);
            mSocketRef = EMPTY_SOCKET_REF;
        }
    }

    @Override
    public int callSendCommand(@NonNull String buf) {
        mLog.m(CALL_SEND_COMMAND, buf);
        return sendcommand(mSocketRef, Objects.requireNonNull(buf));
    }

    public CppClient() {
        mLog.m(CPP_CLIENT);
    }
}
