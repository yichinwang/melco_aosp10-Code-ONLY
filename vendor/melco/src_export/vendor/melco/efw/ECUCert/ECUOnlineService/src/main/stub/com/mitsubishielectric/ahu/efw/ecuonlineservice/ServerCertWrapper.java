/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

class ServerCertWrapper {
    private static final String folderServerTypeHost = "host/";
    private static final String folderServerTypeGSDP = "GSDP/";
    private static final String serverHostCertificateName = "SVR_CA_CERTIFICATE.pem";
    private static final String serverL1CertificateName = "L1_FCA_SVR_CA_CERTIFICATE.pem";

    public static String getServerCertPath(boolean isNaftaSxmServersUsageRequested) {
        String res = "";
        if (ServerUrlManagerFactory.readTestWebServerUrl() != null) {
            res = folderServerTypeHost + serverHostCertificateName;
        } else {
            res = folderServerTypeGSDP + serverL1CertificateName;
        }
        return res;
    }
}
