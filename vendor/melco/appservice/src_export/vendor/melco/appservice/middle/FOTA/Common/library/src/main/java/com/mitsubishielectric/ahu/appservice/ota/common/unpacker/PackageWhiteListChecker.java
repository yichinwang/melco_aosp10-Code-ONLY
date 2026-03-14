package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.SecuritySection;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;

import java.util.ArrayList;
import java.util.List;

public class PackageWhiteListChecker {
    public static final String MCPU_ENC = "MCPU";
    public static final String MCPU_DEC = "MCPU.dec";
    public static final String MCPU_SGN = "MCPU.sgn";
    public static final String MCPU_CRT = "MCPU.crt";
    public static final String DELTA_MLD = "delta.mld";
    public static final String RB_UPDATE_ZIP = "rb_update.zip";
    public static final String DlVC_UC1_BIN = "DlVC_UC1.bin";
    public static final String DlVC_UC2_BIN = "DlVC_UC2.bin";
    public static final String DlVC_UC3_BIN = "DlVC_UC3.bin";
    public static final String DlVC_UC1 = "DLVC_UC1";
    public static final String DlVC_UC2 = "DLVC_UC2";
    public static final String DlVC_UC3 = "DLVC_UC3";
    public static final String DlVC_UC_VER = "DlVC_UC.ver";
    public static final String VCPU_ENC = "VCPU";
    public static final String VCPU_DEC = "VCPU.dec";
    public static final String SIRIUS_XM = "SiriusXM";
    public static final String ENDPOINT_FW = "ep_fw.zip";

    public static final List<String> UNPACK_FILE_NAME_WHITELIST = new ArrayList<String>() {
        {
            add(MCPU_ENC);
            add(MCPU_DEC);
            add(MCPU_SGN);
            add(MCPU_CRT);
            add(DELTA_MLD);
            add(RB_UPDATE_ZIP);
            add(SIRIUS_XM);
            add(ENDPOINT_FW);
            add(DlVC_UC1_BIN);
            add(DlVC_UC1);
            add(DlVC_UC2_BIN);
            add(DlVC_UC2);
            add(DlVC_UC3_BIN);
            add(DlVC_UC3);
            add(DlVC_UC_VER);
            add(SecuritySection.CERTIFICATE);
            add(SecuritySection.CERTIFICATE_MAC);
            add(SecuritySection.SIGNATURE);
            add(SecuritySection.SIGNATURE_MAC);
        }
    };

    public static boolean isWhiteListed(String value, EEcuType type) {
        boolean result = false;
        int ind = UNPACK_FILE_NAME_WHITELIST.indexOf(ENDPOINT_FW);

        if (ind == -1) {
            return result;
        }
        ind++;

        if (type == EEcuType.MCPU) {
            result = UNPACK_FILE_NAME_WHITELIST.subList(0, ind).contains(value);
        } else if (type == EEcuType.VCPU){
            result = UNPACK_FILE_NAME_WHITELIST.subList( ind, UNPACK_FILE_NAME_WHITELIST.size()).contains(value);
        }

        return result;
    }

    public static boolean isWhiteListed(String value) {
        UAHelper.UAType updateType = UAHelper.getUAType();
        String prefix;
        String suffix;
        switch(updateType) {
            case WIFI:
                prefix = "delta_";
                suffix = ".mld";
                break;
            case USB:
                prefix = "ota_update_";
                suffix = ".zip";
                break;
            default:
                return false;
        }
        boolean result = (value.startsWith(prefix)) && (value.endsWith(suffix));
        return result;
    }
}
