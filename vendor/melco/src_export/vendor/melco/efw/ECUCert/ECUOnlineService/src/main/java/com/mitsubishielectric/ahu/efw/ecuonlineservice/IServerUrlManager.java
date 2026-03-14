/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import java.net.MalformedURLException;
import java.net.URL;

interface IServerUrlManager {
    /*
     * Provides the type of used server
     * @return true, if SXM server is used
     */
    boolean isNaftaSxmServersUsageRequested();

    /*
     * Provides the URL for the HTTP GET request
     * @return HTTP GET request path
     */
    URL formGetRequestUrl(String serialNumber) throws MalformedURLException;

    /*
     * Provides the URL for the HTTP POST request
     * @return HTTP POST request path
     */
    URL formPostRequestUrl(String serialNumber, String errorId) throws MalformedURLException;

    /*
     * Initializes VehicleConfig service binder
     * @return true, if initialized successfully
     */
    boolean initVehicleConfigServiceBinder();
}
