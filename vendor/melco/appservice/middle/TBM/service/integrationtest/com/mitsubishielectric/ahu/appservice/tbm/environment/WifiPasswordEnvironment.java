/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.environment;

import org.powermock.api.mockito.PowerMockito;

import java.net.Socket;

abstract public class WifiPasswordEnvironment extends TbmEnvironment {
    @Override
    public void setExternalInteractions() throws Exception {
        PowerMockito.mockStatic(Socket.class);
        PowerMockito.whenNew(Socket.class).withNoArguments().thenAnswer(invocation -> {
            SocketStub socket = new SocketStub();
            onNewSocket(socket);
            return socket;
        });
    }

    public abstract void onNewSocket(SocketStub socket);
}
