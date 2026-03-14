package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces;

public interface ITCPConnect {
    void connect(String ip, int port);

    void stopTCP();

    void sendMessage(String mess);
}
