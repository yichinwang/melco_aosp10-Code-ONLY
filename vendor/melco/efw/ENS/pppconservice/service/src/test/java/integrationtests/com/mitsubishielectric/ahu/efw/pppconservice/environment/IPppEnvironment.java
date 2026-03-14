/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.environment;

/** Interface provided by all mocked instances */
public interface IPppEnvironment {

    /** Setup default behavior of instance */
    void before();

    /**
     * Returns mocked object with predefined behavior
     *
     * @param <T> mocked class type
     * @return mocked object
     */
    default <T> T getInstance() {
        throw new UnsupportedOperationException("PppConSrv structural or private instance.");
    }
}
