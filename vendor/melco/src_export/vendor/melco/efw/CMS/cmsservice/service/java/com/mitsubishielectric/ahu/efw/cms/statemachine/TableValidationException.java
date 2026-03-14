/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

public class TableValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public TableValidationException(@NonNull String msg) {
        this(msg, null);
    }

    public TableValidationException(@NonNull String msg, @Nullable Exception e) {
        super(msg, e);
    }
}
