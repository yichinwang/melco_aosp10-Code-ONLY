package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.storage;

/** Interface to storing current ignition count in persistent storage */
public interface IIgnitionCountStorage {
    /**
     * Read ignition count from persistent storage
     *
     * @return current ignition count value
     */
    int readIgnitionCount();

    /**
     * Write current ignition count value to persistent storage
     *
     * @param count
     */
    void writeIgnitionCount(int count);
}
