/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.HashMap;
import java.util.Map;

/*
 *  SwdlLog - internal class that create log messages for Log Dog logging
 */
final class SwdlLog {
    public static final int SWDL_SECURE_LIB_FUNCTION_ID = 10060;
    public static final int LOGGING_INIT = 1;
    public static final int LOGGING_TERMINATE = 2;
    public static final int DECRYPT_PACKAGE_FAILED = 3;
    public static final int DECRYPT_PACKAGE_SUCCESS = 4;
    public static final int SWUPDATE_VERIFY_FAILED = 5;
    public static final int SWUPDATE_VERIFY_SUCCESS = 6;
    public static final int INSTANCE_INVALID = 7;
    public static final int CERT_NOT_GENERATED = 8;
    public static final int AES_INSTANCE_INVALID = 9;
    public static final int AES_CIPHER_INIT_FAILED = 10;
    public static final int CONNECTION_TO_CERT_PROVIDER_FAILED = 11;
    public static final int CONNECTION_TO_KEY_MASTER_WRAPPER_FAILED = 12;
    public static final int VERIFY_FOTA_CERT_FAILED = 13;
    public static final int DECRYPT_FAILED = 14;
    public static final int READ_DATA_FAILED = 15;
    public static final int SKIP_DATA_FAILED = 16;
    public static final int FILE_OPEN_ERROR = 17;
    public static final int SIGN_HASH = 18;
    public static final int CERT_HASH = 19;
    public static final int FWEK_OFFSET = 20;
    public static final int FWEK_SIZE = 21;
    public static final int DATA_HASH = 22;
    public static final int PAYLOAD_OFFSET = 23;
    public static final int PAYLOAD_SIZE = 24;
    public static final int CALCULATE_HASH_FAILED = 25;
    private static final Map<Integer, String> MESSAGES = new HashMap<>();

    private SwdlLog() {
        throw new IllegalStateException("Utility class");
    }

    /*
     * Initialize SWDL LogDog logging
     */
    public static void initialize() {
        MLog.initialize(SWDL_SECURE_LIB_FUNCTION_ID, MESSAGES);
        MLog.d(SWDL_SECURE_LIB_FUNCTION_ID, LOGGING_INIT);
    }

    /*
     * Terminate SWDL LogDog logging
     */
    public static void terminate() {
        MLog.d(SWDL_SECURE_LIB_FUNCTION_ID, LOGGING_TERMINATE);
        MLog.terminate(SWDL_SECURE_LIB_FUNCTION_ID);
    }

    static {
        MESSAGES.put(LOGGING_INIT, "Logging init");
        MESSAGES.put(LOGGING_TERMINATE, "Logging terminate");
        MESSAGES.put(DECRYPT_PACKAGE_FAILED, "Secure update package wasn't decrypted, file: %s");
        MESSAGES.put(
                DECRYPT_PACKAGE_SUCCESS, "Secure update package %s was decrypted successfully");
        MESSAGES.put(SWUPDATE_VERIFY_FAILED, "Signature verification failed: %s");
        MESSAGES.put(SWUPDATE_VERIFY_SUCCESS, "Signature verification succeeded: %s");
        MESSAGES.put(INSTANCE_INVALID, "Error: %s");
        MESSAGES.put(CERT_NOT_GENERATED, "Error: %s");
        MESSAGES.put(AES_INSTANCE_INVALID, "Error: %s");
        MESSAGES.put(AES_CIPHER_INIT_FAILED, "Error: %s");
        MESSAGES.put(
                CONNECTION_TO_CERT_PROVIDER_FAILED,
                "Connection with Cert Provider was not established");
        MESSAGES.put(
                CONNECTION_TO_KEY_MASTER_WRAPPER_FAILED,
                "Connection with Key Master Wrapper was not established");
        MESSAGES.put(VERIFY_FOTA_CERT_FAILED, "Error: %s");
        MESSAGES.put(DECRYPT_FAILED, "Error: %s");
        MESSAGES.put(READ_DATA_FAILED, "Data wasn't read");
        MESSAGES.put(SKIP_DATA_FAILED, "Data wasn't skipped");
        MESSAGES.put(FILE_OPEN_ERROR, "Error: %s");
        MESSAGES.put(SIGN_HASH, "Sign hash: %s");
        MESSAGES.put(CERT_HASH, "Cert hash: %s");
        MESSAGES.put(FWEK_OFFSET, "Fwek offset: %d");
        MESSAGES.put(FWEK_SIZE, "Fwek size: %d");
        MESSAGES.put(DATA_HASH, "Data hash: %s");
        MESSAGES.put(PAYLOAD_OFFSET, "Payload offset: %d");
        MESSAGES.put(PAYLOAD_SIZE, "Payload size: %d");
        MESSAGES.put(CALCULATE_HASH_FAILED, "Error: %s");
    }
}
