package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces;

public interface OnMessageReceived {
    void messageReceived(String message);

    void changeTcpConnect(boolean status);
}
