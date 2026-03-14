/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Regist Result.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({
        RegistResult.FAILED,
        RegistResult.SUCCESS,
        RegistResult.CANCEL,
        RegistResult.MAX_MDDB_DATA})
public @interface RegistResult {
    int FAILED = 0;
    int SUCCESS = 1;
    int CANCEL = 2;
    int MAX_MDDB_DATA = 3;
}
