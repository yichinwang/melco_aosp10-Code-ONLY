package com.sxm.sxedl;

public class SxeDlSvc {

    public static final String ACTION_START_SERVICE = "com.siriusxm.svcsxedl.START";
    public static final String EXTRA_DEVICE_PATH = "com.siriusxm.SdarsDevicePath";
    public static final String EXTRA_RES_DIR = "com.siriusxm.ResourcesDir";
    public static final String EXTRA_RES_FORCE_GEN = "com.siriusxm.ForceResourcesGen";
    public static final String EXTRA_DATA_SERVICES = "com.siriusxm.DataServices";
    public static final String EXTRA_SERVER = "com.siriusxm.Server";
    public static final String EXTRA_IP_DIR = "com.siriusxm.IpDir";

    public static final String ACTION_SXE_RESOURCES_STATUS = "com.siriusxm.svcsxedl.SXE_RES_STATUS";
    public static final String SXE_RESOURCES_STATUS_EXTRA = "status";
    public static final String SXE_RESOURCES_STATUS_EXTRACTING = "extracting";
    public static final String SXE_RESOURCES_STATUS_GENERATING = "generating";
    public static final String SXE_RESOURCES_STATUS_READY = "ready";
    public static final String SXE_RESOURCES_STATUS_ERROR = "error";
}
