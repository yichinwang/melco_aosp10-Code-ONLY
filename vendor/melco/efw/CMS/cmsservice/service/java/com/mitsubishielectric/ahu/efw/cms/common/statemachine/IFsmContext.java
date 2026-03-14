/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.statemachine;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

public interface IFsmContext {

    @Nullable
    <T> T getResource(@NonNull Class<T> clazz);
}
