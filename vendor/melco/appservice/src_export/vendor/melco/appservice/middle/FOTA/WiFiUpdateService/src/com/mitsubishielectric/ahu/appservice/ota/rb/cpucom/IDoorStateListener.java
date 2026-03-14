package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

public interface IDoorStateListener {
    int DOOR_CLOSED = 0x0;
    int DOOR_OPENED = 0x1;
    int DOOR_DEFAULT = 0xFF;
    void onDoorStateChanged(final int state);
}
