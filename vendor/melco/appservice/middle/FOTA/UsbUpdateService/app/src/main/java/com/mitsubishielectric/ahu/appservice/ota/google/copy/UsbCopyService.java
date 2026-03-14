/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.copy;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public final class UsbCopyService extends Service {

    private final String TAG = UsbCopyService.class.getSimpleName();

    private final IUsbCopyService.Stub mBinder = new IUsbCopyService.Stub() {
        public int copy(String src, String dst) {

            Path pathSrc = FileSystems.getDefault().getPath(src);
            Path pathDst = FileSystems.getDefault().getPath(dst);

            try {
                Files.copy(pathSrc, pathDst, StandardCopyOption.REPLACE_EXISTING);
                pathDst.toFile().setReadable(true, false);
                pathDst.toFile().setExecutable(true, false);
            } catch (IOException e) {
                return Error.ERROR_GENERAL_FILE_IO;
            }
            return Error.ERROR_OK;
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
