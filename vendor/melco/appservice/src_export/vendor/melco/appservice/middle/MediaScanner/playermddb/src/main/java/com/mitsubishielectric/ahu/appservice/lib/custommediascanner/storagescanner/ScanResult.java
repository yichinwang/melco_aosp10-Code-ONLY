/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.SOURCE)
@IntDef({
        ScanResult.SUCCEED,
        ScanResult.MAX_SCAN_CONTENTS,
        ScanResult.DB_ERROR,
        ScanResult.SCAN_STOP,
        ScanResult.MAX_MDDB_DATA})
@interface ScanResult {
    int SUCCEED = 0;
    int MAX_SCAN_CONTENTS = 1;
    int DB_ERROR = 2;
    int SCAN_STOP = 3;
    int MAX_MDDB_DATA = 4;
}
