/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import android.util.Log;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Paths;

class ServerUrlManagerFactory {

    static final String testConfigFolder = "/vendor/etc";
    /* IP example: 192.168.2.3 */
    static final String serverIpFileName = "ecu_test_web_server_ip.txt";
    static final String TAG = "ECUOnlineService";

    static String readTestWebServerUrl() {
        String serverIp = null;
        try (FileInputStream inputStream =
                new FileInputStream(Paths.get(testConfigFolder, serverIpFileName).toFile()); ) {
            byte[] buffer = new byte[1024];
            int readBytes = inputStream.read(buffer);
            serverIp =
                    "https://"
                            + (new String(buffer, 0, readBytes)).replace("\n", "").replace("\r", "")
                            + ":4443/";
        } catch (IOException e) {
            Log.i(TAG, e.getMessage());
        }
        return serverIp;
    }

    public static IServerUrlManager getInstance(
            FeatureSetServiceWrapper wrapper, IVinNumber vinNumber) {
        String testWebServerUrl = readTestWebServerUrl();

        if (testWebServerUrl != null) {
            Log.i(TAG, "Using test server: " + testWebServerUrl);
            ((VinNumber) vinNumber).setVin("dummy".getBytes());

            return new IServerUrlManager() {
                @Override
                public URL formGetRequestUrl(String serialNumber) throws MalformedURLException {
                    return new URL(testWebServerUrl + "api/v1/certificates/" + serialNumber);
                }

                @Override
                public URL formPostRequestUrl(String serialNumber, String errorId)
                        throws MalformedURLException {
                    return new URL(
                            testWebServerUrl
                                    + "v1/certificate/"
                                    + serialNumber
                                    + "/error/"
                                    + errorId);
                }

                @Override
                public boolean initVehicleConfigServiceBinder() {
                    return true;
                }

                @Override
                public boolean isNaftaSxmServersUsageRequested() {
                    return false;
                }
            };
        } else {
            return new ServerUrlManager(wrapper);
        }
    }
}
