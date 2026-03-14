/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common;

public class Error {
    public static final int ERROR_OK                       = 0x000000;
    public static final int ERROR_GENERAL                  = 0x000001;
    public static final int ERROR_GENERAL_FILE_IO          = 0x000002;
    public static final int ERROR_UNPACK_PACKAGE_HEADER    = 0x010001;
    public static final int ERROR_UNPACK_PACKAGE_VERSION   = 0x010002;
    public static final int ERROR_UNPACK_FORMAT_VERSION    = 0x010003;
    public static final int ERROR_UNPACK_MCPU_HEADER       = 0x010004;
    public static final int ERROR_UNPACK_MCPU_FILELIST     = 0x010005;
    public static final int ERROR_UNPACK_MCPU_VERSION      = 0x010006;
    public static final int ERROR_UNPACK_VCPU_HEADER       = 0x010007;
    public static final int ERROR_UNPACK_VCPU_FILELIST     = 0x010008;
    public static final int ERROR_UNPACK_VCPU_VERSION      = 0x010009;
    public static final int ERROR_UNPACK_FWEK              = 0x010010;
    public static final int ERROR_UNPACK_MCPU_BAD_VERSION  = 0x010011;
    public static final int ERROR_UNPACK_MCPU_UPDATE_MISSED= 0x010012;
    public static final int ERROR_UNPACK_VCPU_UPDATE_MISSED= 0x010013;
    public static final int ERROR_UNPACK_SIGNATURE_BYPASS  = 0x010014;
    public static final int ERROR_SECURITY_MCPU_DECRYPTION = 0x020001;
    public static final int ERROR_SECURITY_MCPU_SIGNATURE  = 0x020002;
    public static final int ERROR_SECURITY_VCPU_DECRYPTION = 0x020003;
    public static final int ERROR_SECURITY_VCPU_SIGNATURE  = 0x020004;
    public static final int ERROR_INSTALL_MCPU_BASE        = 0x030000;
    public static final int ERROR_INSTALL_MCPU_LAYOUT      = 0x040001;
    public static final int ERROR_INSTALL_MCPU_PAYLOAD     = 0x040002;
    public static final int ERROR_INSTALL_MCPU_CONFIG      = 0x040003;
    public static final int ERROR_INSTALL_MCPU_CLEANUP     = 0x040004;
    public static final int ERROR_INSTALL_VCPU_BASE        = 0x050000;
    public static final int ERROR_UPDATE_VCPU_IN_PBL_MODE  = 0x060000;
    public static final int ERROR_UPDATE_BRICKED_VCPU      = 0x060001;
    public static final int ERROR_SW_CONSISTENCY_CHECK     = 0x060003;
    public static final int ERROR_INSTALL_SXM_BASE         = 0x070000;
    public static final int ERROR_INSTALL_RR_ENDPOINT_BASE = 0x080000;
    public static final int ERROR_INSTALL_CB_ENDPOINT_BASE = 0x081000;
    public static final int ERROR_INSTALL_HC_ENDPOINT_BASE = 0x082000;
    public static final int ERROR_INSTALL_HC_ENDPOINT_NO_RES_FROM_EPMS = 0x082001;
    public static final int ERROR_USB_DETACHED             = 0x100001;
    public static final int ERROR_USB_SPACE_TOO_LOW        = 0x100002;
    public static final int ERROR_USB_COPY                 = 0x100003;
    public static final int ERROR_FOTA_INIT_SERVER         = 0x200001;
    public static final int ERROR_FOTA_INIT_USER           = 0x200002;
    public static final int ERROR_FOTA_INIT_VEHICLE        = 0x200003;
    public static final int ERROR_FOTA_NET_WIFI            = 0x210001;
    public static final int ERROR_FOTA_NET_TBM             = 0x210002;
    public static final int ERROR_FOTA_PREDOWNLOAD         = 0x220001;
    public static final int ERROR_FOTA_DOWNLOAD            = 0x230001;
    public static final int ERROR_FOTA_PREINSTALL          = 0x240001;
    public static final int ERROR_FOTA_REPORT              = 0x250001;
    public static final int ERROR_MULTIPLE_POWER_LOSS      = 0x260001;
    public static final int ERROR_ROLLBACK_LOWER_VERSION   = 0x300001;
    public static final int ERROR_ROLLBACK_SAME_VERSION    = 0x300002;
    public static final int ERROR_ROLLBACK_INTEGRITY_FAILED= 0x300003;
    public static final int ERROR_NON_IDLE_MONITOR_RESET   = 0x800001;
    public static final int ERROR_CAN_ARCH_MISMATCH        = 0x900001;
}
