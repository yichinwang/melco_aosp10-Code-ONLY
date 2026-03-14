/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

interface ICounter {

    /*
     * Reset counter
     */
    void clear();

    /*
     * Get value of counter
     *
     * @return value of counter
     */
    int getValue();

    /*
     * Increment counter
     *
     * @return operation result
     */
    boolean increment();

    /*
     * Set the counter
     *
     * @param value to set
     * @return true in case of success, false otherwise
     */
    boolean set(int value);
}
