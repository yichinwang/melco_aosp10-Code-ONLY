/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ecuonlineservice;

interface IDelay {
    /*
     * Wait the given amount of time
     *
     * @param delay is the time to wait in seconds
     */
    void wait(int delay) throws InterruptedException;
}
