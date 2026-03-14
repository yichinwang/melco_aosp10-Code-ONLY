/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcapersistfileservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaPersistFileServiceLog {

    public static final int FUNC_ID = 1151;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_ON_GET_PERSIST_FILE_LIST = 5;
    public static final int LOG_ID_ON_DELETE_PERSIST_FILES = 6;
    public static final int LOG_ID_ON_RETREIVE_PERSIST_FILES = 7;
    public static final int LOG_ID_ON_WRITE_PERSIST_FILES = 8;
    public static final int LOG_ID_ON_IOERROR_LIST_FILES = 9;
    public static final int LOG_ID_ON_IOERROR_FILE_TO_BYTE = 10;
    public static final int LOG_ID_ON_IOERROR = 11;
    public static final int LOG_ID_SAM_ONRECEIVE = 12;
    public static final int LOG_ID_SAM_ENABLED = 13;
    public static final int LOG_ID_SAM_DISABLED = 14;
    public static final int LOG_ID_IN_REQUEST_SAM_STATUS = 15;
    public static final int LOG_ID_SAM_REQUEST_SENT = 16;
    public static final int LOG_ID_SAM_DISABLED_CHECK_PERMISSION = 17;
    public static final int LOG_ID_REQUEST_WRITE = 18;
    public static final int LOG_ID_FILE_WRITTEN = 19;
    public static final int LOG_ID_PARENT_IS_NULL = 20;
    public static final int LOG_ID_IO_OPERATION_MKDIRS_RETURNED_FALSE = 21;
    public static final int LOG_ID_IO_OPERATION_CREATENEWFILE_RETURNED_FALSE = 22;
    public static final int LOG_ID_IO_RELATIVE_FILE_PATH_IS_NULL = 23;

    final static Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_ON_GET_PERSIST_FILE_LIST, "getPersistFilesList()\n");
        logMessageFormats.put(LOG_ID_ON_DELETE_PERSIST_FILES, "deletePersistFiles()\n");
        logMessageFormats.put(LOG_ID_ON_RETREIVE_PERSIST_FILES, "retrievePersistFiles()\n");
        logMessageFormats.put(LOG_ID_ON_WRITE_PERSIST_FILES, "writePersistFiles()\n");
        logMessageFormats.put(LOG_ID_ON_IOERROR_LIST_FILES, "listAllFilesIOException()\n");
        logMessageFormats.put(LOG_ID_ON_IOERROR_FILE_TO_BYTE, "fileToByteIOException()\n");
        logMessageFormats.put(LOG_ID_ON_IOERROR, "fileOperationIOException()\n");
        logMessageFormats.put(LOG_ID_SAM_ONRECEIVE, "onReceive\n");
        logMessageFormats.put(LOG_ID_SAM_ENABLED, "SAM is enabled\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED, "SAM is disabled\n");
        logMessageFormats.put(LOG_ID_IN_REQUEST_SAM_STATUS, "requestSamStatus\n");
        logMessageFormats.put(LOG_ID_SAM_REQUEST_SENT, "sendBroadcast\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED_CHECK_PERMISSION, "enforceCallingPermission\n");
        logMessageFormats.put(LOG_ID_REQUEST_WRITE, "Received request to write file %s\n");
        logMessageFormats.put(LOG_ID_FILE_WRITTEN, "File is written %s\n");
        logMessageFormats.put(LOG_ID_PARENT_IS_NULL, "Parent file of the persistFile object is null\n");
        logMessageFormats.put(LOG_ID_IO_OPERATION_MKDIRS_RETURNED_FALSE, "I/O operation (mkdirs) has returned false\n");
        logMessageFormats.put(LOG_ID_IO_OPERATION_CREATENEWFILE_RETURNED_FALSE, "I/O operation (createNewFile) has returned false\n");
        logMessageFormats.put(LOG_ID_IO_RELATIVE_FILE_PATH_IS_NULL,
                "The result of converting the absolute file path to the relative is null");
    }
}
