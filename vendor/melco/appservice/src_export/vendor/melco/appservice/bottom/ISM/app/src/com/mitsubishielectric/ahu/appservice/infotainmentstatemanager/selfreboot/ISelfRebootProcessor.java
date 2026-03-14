/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot;

/**
 * Counting a system uptime period and send the Self-Reboot command to V-CPU on timeout.
 * ISelfRebootProcessor does not counting when system switched to suspend
 */
public interface ISelfRebootProcessor {
    /**
     * Enables or disables the system up counting
     *
     * @param enable indicates whether counting is needed
     */
    void enableCounting(boolean enable);

    /** Remembers current system uptime. */
    void saveUptime();

    /**
     * Verifies is timeout is reached or not. If the timeout is reached the ISelfRebootProcessor
     * sends the Self-Reboot command to the V-CPU
     */
    void checkSelfReboot();
}
