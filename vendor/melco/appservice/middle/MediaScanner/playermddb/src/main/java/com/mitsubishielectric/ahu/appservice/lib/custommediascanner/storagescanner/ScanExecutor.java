/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import androidx.annotation.NonNull;

import java.util.concurrent.Future;

interface ScanExecutor {
    Future<?> submit(@NonNull Runnable task);

    void stop();
}
