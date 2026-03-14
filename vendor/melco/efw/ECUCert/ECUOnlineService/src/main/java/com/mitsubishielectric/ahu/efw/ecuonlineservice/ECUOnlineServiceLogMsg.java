/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import java.util.HashMap;
import java.util.Map;

public final class ECUOnlineServiceLogMsg {
    public static final int ECU_ONLINE_SERVICE_FUNCTION_ID = 1175;

    public static final int WAIT_EXCEPTION = 1;
    public static final int IMPORT_ECU_CERT_EXCEPTION = 2;
    public static final int GET_ECU_CERT_STATUS_EXCEPTION = 3;
    public static final int TOTAL_RETRIAL_MAX_EXCEPTION = 4;
    public static final int GET_SERIAL_NUMBER_EXCEPTION = 5;
    public static final int ON_BIND = 6;
    public static final int ON_CREATE = 7;
    public static final int ON_START_COMMAND = 8;
    public static final int ON_DESTROY = 9;
    public static final int EMPTY_BINDER = 10;
    public static final int CONNECTED_TO = 11;
    public static final int SUCCESS_SET_BINDERS = 12;
    public static final int CAN_NOT_SET_BINDERS = 13;
    public static final int DISCONNECTED_FROM = 14;
    public static final int CERT_DOWNLOAD_START = 15;
    public static final int CERT_DOWNLOAD_FINISH_WAITING = 16;
    public static final int SENDING_PENDING_INTENT = 17;
    public static final int EMPTY_PENDING_INTENT = 18;
    public static final int DOWNLOAD_ECU_CERT = 19;
    public static final int CAN_NOT_CREATE_ONLINE_SERVICE = 20;
    public static final int AWAIT_EXCEPTION = 21;
    public static final int SEND_EXCEPTION = 22;
    public static final int TOTAL_RETRIAL_MAX = 23;
    public static final int CERT_CHAIN_DOWNLOAD_SUCCESS = 24;
    public static final int CAN_NOT_ADD_CERT_TO_CHAIN = 25;
    public static final int CAN_NOT_IMPORT_CERT_CHAIN = 26;
    public static final int CAN_NOT_SEND_REPORT = 27;
    public static final int NO_INTERNET_CONNECTION = 28;
    public static final int CERT_ALREADY_INSTALLED = 29;
    public static final int CERT_NEVER_DOWNLOADED = 30;
    public static final int PREVIOUS_CERT_INSTALL_ERROR = 31;
    public static final int UNKNOWN_STATUS = 32;
    public static final int PROCESSING_CERT_CHAIN = 33;
    public static final int CAN_NOT_GET_CERT_CHAIN = 34;
    public static final int NOT_CONNECTED_TO_INTERNET = 35;
    public static final int READ_EXCEPTION = 36;
    public static final int HTTP_RESPONSE = 38;
    public static final int OUTPUT_STREAM_EXCEPTION = 39;
    public static final int POST_DISCONNECT_EXCEPTION = 40;
    public static final int POST_SERVER_URL_EXCEPTION = 41;
    public static final int INPUT_STREAM_EXCEPTION = 42;
    public static final int GET_DISCONNECT_EXCEPTION = 43;
    public static final int GET_SERVER_URL_EXCEPTION = 44;
    public static final int FSS_BINDER_NOT_AVALIABLE = 45;
    public static final int UNEXPECTED_MARKET = 46;
    public static final int MARKET_AREA_ID = 47;
    public static final int FEATURE_SET_SERVICE_EXCEPTION = 48;
    public static final int GEOGRAPHIC_REGION_ID = 49;
    public static final int APAC_NOTHING_TO_DO = 50;
    public static final int EMPTY_VIN = 51;
    public static final int ACQUIRED_VIN = 52;
    public static final int CAN_NOT_GET_CPU_BINDER = 53;
    public static final int GET_VIN_NUMBER_START_WAITING = 54;
    public static final int GET_VIN_NUMBER_FINISHED_WAITING = 55;
    public static final int CPU_CMD_EMPTY = 56;
    public static final int GET_VIN_NUMBER_EXCEPTION = 57;
    public static final int DOWNLOAD_CERT_AWAIT_FAILED = 58;
    public static final int JSON_EXCEPTION = 59;
    public static final int CONFIG_NOT_FOUND = 60;
    public static final int INIT_VEHICLE_CONFIG_SERVICE_BINDER_SUCCESS = 61;
    public static final int INIT_VEHICLE_CONFIG_SERVICE_BINDER_FAILED = 62;
    public static final int SUM_INIT_VCS_FAILED = 63;
    public static final int SUM_COULD_NOT_GET_VEHICLE_LINE_BYTE = 64;
    public static final int SUM_VEHICLE_LINE_BYTE = 65;
    public static final int SUM_VCS_BINDER_NOT_AVAILABLE = 66;
    public static final int SUM_APAC_URL = 67;
    public static final int SUM_NAFTA_URL = 68;
    public static final int CLEAR_NOT_SUPPORTED = 69;
    public static final int SET_NOT_SUPPORTED = 70;
    public static final int WRITE_EXCEPTION = 71;
    public static final int REPORT_NOT_SENT = 72;
    public static final int CERT_INSTALLED_MANUALLY = 73;
    public static final int DOWNLOAD_CERTIFICATE = 74;
    public static final int SEND_REPORT = 75;
    public static final int ON_UNBIND = 76;
    public static final int REBIND = 77;
    public static final int POST_URL = 78;
    public static final int POST_ERROR_DESCRIPTION = 79;
    public static final int GET_URL = 80;
    public static final int START_WAITING = 81;
    public static final int STOP_WAITING = 82;
    public static final int URL_NULL = 83;
    public static final int CERT_READ_EXCEPTION = 84;
    public static final int CERTIFICATE_GENERATE_EXCEPTION = 85;
    public static final int GET_SERVER_CERTIFICATES_EXCEPTION = 86;
    public static final int SERVER_CERTIFICATE_NOT_VERIFIED = 87;
    public static final int LOCAL_SERVER_CERTIFICATE_NOT_READ = 88;

    protected static final Map<Integer, String> MESSAGES = new HashMap<>();

    static {
        /* Delay */
        MESSAGES.put(WAIT_EXCEPTION, "wait exception: %s");

        /* ECUCertManager */
        MESSAGES.put(IMPORT_ECU_CERT_EXCEPTION, "importEcuCert exception: %s");
        MESSAGES.put(GET_ECU_CERT_STATUS_EXCEPTION, "getEcuCertStatus exception: %s");
        MESSAGES.put(TOTAL_RETRIAL_MAX_EXCEPTION, "totalRetrialIsMax exception: %s");
        MESSAGES.put(GET_SERIAL_NUMBER_EXCEPTION, "getSerialNumber exception: %s");

        /* ECUOnlineService */
        MESSAGES.put(ON_BIND, "onBind");
        MESSAGES.put(ON_CREATE, "onCreate");
        MESSAGES.put(ON_START_COMMAND, "onStartCommand");
        MESSAGES.put(ON_DESTROY, "onDestroy");
        MESSAGES.put(EMPTY_BINDER, "%s connection: empty binder");
        MESSAGES.put(CONNECTED_TO, "Connected to %s");
        MESSAGES.put(SUCCESS_SET_BINDERS, "Successfully set binders for VIN");
        MESSAGES.put(CAN_NOT_SET_BINDERS, "Could not set binders for VIN");
        MESSAGES.put(DISCONNECTED_FROM, "Disconnected from %s");
        MESSAGES.put(CERT_DOWNLOAD_START, "Certificate download: started");
        MESSAGES.put(CERT_DOWNLOAD_FINISH_WAITING, "Connection to all Melco services established");
        MESSAGES.put(SENDING_PENDING_INTENT, "Sending pending intent");
        MESSAGES.put(EMPTY_PENDING_INTENT, "Empty pending intent");
        MESSAGES.put(DOWNLOAD_ECU_CERT, "downloadEcuCert: %d");
        MESSAGES.put(CAN_NOT_CREATE_ONLINE_SERVICE, "Could not create ECUOnlineService instance");
        MESSAGES.put(AWAIT_EXCEPTION, "downloadCertificate: await exception: %s");
        MESSAGES.put(SEND_EXCEPTION, "downloadCertificate: send exception: %s");
        MESSAGES.put(DOWNLOAD_CERT_AWAIT_FAILED, "Await failed");
        MESSAGES.put(
                INIT_VEHICLE_CONFIG_SERVICE_BINDER_SUCCESS,
                "Initialization of Vehicle" + " Config Binder in URL Manager: Success");
        MESSAGES.put(
                INIT_VEHICLE_CONFIG_SERVICE_BINDER_FAILED,
                "Initialization of Vehicle" + " Config Binder in URL Manager: Failed");
        MESSAGES.put(DOWNLOAD_CERTIFICATE, "downloadCertificate");
        MESSAGES.put(ON_UNBIND, "onUnbind");
        MESSAGES.put(REBIND, "onRebind");
        MESSAGES.put(SEND_REPORT, "sendReport()");

        /* ECUOnlineServiceImpl */
        MESSAGES.put(TOTAL_RETRIAL_MAX, "Total retrial is max");
        MESSAGES.put(CERT_CHAIN_DOWNLOAD_SUCCESS, "Certificate chain successfully downloaded");
        MESSAGES.put(CAN_NOT_ADD_CERT_TO_CHAIN, "Could not add certificate to chain");
        MESSAGES.put(CAN_NOT_IMPORT_CERT_CHAIN, "Could not import certificate chain: %d");
        MESSAGES.put(CAN_NOT_SEND_REPORT, "Could not send report");
        MESSAGES.put(NO_INTERNET_CONNECTION, "No internet connection");
        MESSAGES.put(
                CERT_ALREADY_INSTALLED,
                "Certificate already downloaded and installed, nothing to do");
        MESSAGES.put(CERT_NEVER_DOWNLOADED, "Certificate never downloaded");
        MESSAGES.put(PREVIOUS_CERT_INSTALL_ERROR, "Previous certificate installation error");
        MESSAGES.put(UNKNOWN_STATUS, "Unknown status: %d");
        MESSAGES.put(PROCESSING_CERT_CHAIN, "Processing certificate chain");
        MESSAGES.put(CAN_NOT_GET_CERT_CHAIN, "Could not get certificate chain");
        MESSAGES.put(NOT_CONNECTED_TO_INTERNET, "Not connected to the Internet, nothing to do");
        MESSAGES.put(REPORT_NOT_SENT, "Report was not send to server");
        MESSAGES.put(
                CERT_INSTALLED_MANUALLY, "Certificate installed manually, retry strategy finished");
        MESSAGES.put(START_WAITING, "Start waiting: %d sec");
        MESSAGES.put(STOP_WAITING, "Stop waiting");

        /* FileOperationWrapper */
        MESSAGES.put(READ_EXCEPTION, "read exception: %s");
        MESSAGES.put(WRITE_EXCEPTION, "write exception: %s");

        /* HTTPWrapper */
        MESSAGES.put(HTTP_RESPONSE, "HTTP response: %d, URL: %s");
        MESSAGES.put(OUTPUT_STREAM_EXCEPTION, "getOutputStream: %s");
        MESSAGES.put(POST_DISCONNECT_EXCEPTION, "postRequest: disconnect: %s");
        MESSAGES.put(POST_SERVER_URL_EXCEPTION, "postRequest: formServerUrl: %s");
        MESSAGES.put(INPUT_STREAM_EXCEPTION, "getInputStream: %s");
        MESSAGES.put(GET_DISCONNECT_EXCEPTION, "getRequest: disconnect: %s");
        MESSAGES.put(GET_SERVER_URL_EXCEPTION, "getResuest: formServerUrl: %s");
        MESSAGES.put(POST_URL, "POST request URL: %s");
        MESSAGES.put(POST_ERROR_DESCRIPTION, "POST request error description: %s");
        MESSAGES.put(GET_URL, "GET request URL: %s");
        MESSAGES.put(URL_NULL, "URL is null");
        MESSAGES.put(CERT_READ_EXCEPTION, "Certificate %s read exception: %s");
        MESSAGES.put(CERTIFICATE_GENERATE_EXCEPTION, "Certificate generate exception: %s");
        MESSAGES.put(GET_SERVER_CERTIFICATES_EXCEPTION, "getServerCertificates: %s");
        MESSAGES.put(SERVER_CERTIFICATE_NOT_VERIFIED, "Server certificate not verified");
        MESSAGES.put(LOCAL_SERVER_CERTIFICATE_NOT_READ, "Local server certificate not read");

        /* ServerUrlManager */
        MESSAGES.put(UNEXPECTED_MARKET, "Unexpected Market Area ID: %d");
        MESSAGES.put(MARKET_AREA_ID, "Market Area ID: %d, URL: %s");
        MESSAGES.put(GEOGRAPHIC_REGION_ID, "Geographic region ID: %d");
        MESSAGES.put(APAC_NOTHING_TO_DO, "APAC region, but not China. Nothing to do.");
        MESSAGES.put(
                SUM_INIT_VCS_FAILED,
                "Could not get Vehicle Config Service Binder from " + "Ext Service Manager");
        MESSAGES.put(
                SUM_COULD_NOT_GET_VEHICLE_LINE_BYTE, "Could not get Vehicle Line Byte, error %d");
        MESSAGES.put(SUM_VEHICLE_LINE_BYTE, "Vehicle Line Byte: %d");
        MESSAGES.put(
                SUM_VCS_BINDER_NOT_AVAILABLE,
                "Vehicle Config Service Binder not available, " + "using the default servers");
        MESSAGES.put(SUM_APAC_URL, "APAC URL calculated: %s");
        MESSAGES.put(SUM_NAFTA_URL, "NAFTA URL calculated: %s");

        /* ServerUrlManagerFactory */
        MESSAGES.put(FSS_BINDER_NOT_AVALIABLE, "Feature Set Service Binder not available");
        MESSAGES.put(FEATURE_SET_SERVICE_EXCEPTION, "Remote exception: %s");

        /* StatusReporter */
        MESSAGES.put(EMPTY_VIN, "Empty VIN");

        /* VinNumber */
        MESSAGES.put(ACQUIRED_VIN, "Acquired VIN: %s");
        MESSAGES.put(CAN_NOT_GET_CPU_BINDER, "Could not get CPU binder");
        MESSAGES.put(GET_VIN_NUMBER_START_WAITING, "Get VIN number: started waiting");
        MESSAGES.put(GET_VIN_NUMBER_FINISHED_WAITING, "Get VIN number: finished waiting");
        MESSAGES.put(CPU_CMD_EMPTY, "CPU command empty, probably binders not set");
        MESSAGES.put(GET_VIN_NUMBER_EXCEPTION, "getVinNumber: %s");

        /* RetryStrategyParametersManager */
        MESSAGES.put(JSON_EXCEPTION, "JSON exception: %s");
        MESSAGES.put(CONFIG_NOT_FOUND, "Could not read config file");

        /* TotalRetrialCounter */
        MESSAGES.put(CLEAR_NOT_SUPPORTED, "Clear operation does not supported");
        MESSAGES.put(SET_NOT_SUPPORTED, "Set operation does not supported");
    }
}
