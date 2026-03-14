/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

/** This interface determines class calling LogDog Service to record reset reason. */
public interface ILogSnapshotWriter {
    /**
     * method allows to request LogDog Service do snapshot log
     *
     * @param tag - reason of creating snapshot, will be used as postfix part of name
     */
    void doSnapshot(String tag);

    /** method allows to request LogDog Service backup event log */
    void backupEventLog();
}
