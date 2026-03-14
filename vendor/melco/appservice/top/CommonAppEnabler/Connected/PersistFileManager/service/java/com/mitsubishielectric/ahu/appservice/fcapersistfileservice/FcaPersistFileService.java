/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcapersistfileservice;

import android.annotation.NonNull;
import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.os.IBinder;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.OutputStream;
import java.io.IOException;

import java.io.FileOutputStream;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.nio.file.Path;

import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcapersistfileserviceinterface.IFcaPersistFileService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Created by Maryna Chernysh on 23-AUG-2019
 */
public final class FcaPersistFileService extends Service {

    private static final String FOLDER_NAME_PERSIST = "/data/vendor/persist-2nd-party-app/";

    private boolean mSamStatus;
    private boolean mSamStatusReceived;
    private Context mContext;

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_SAM_ONRECEIVE);
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false);
                    mSamStatusReceived = true;

                    MLog.i(FcaPersistFileServiceLog.FUNC_ID,
                        mSamStatus ? FcaPersistFileServiceLog.LOG_ID_SAM_ENABLED
                        : FcaPersistFileServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver, new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_IN_REQUEST_SAM_STATUS);
        if (!mSamStatusReceived) {
            if (mContext != null) {
                Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
                intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
                intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
                this.sendBroadcast(intent);
                MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_SAM_REQUEST_SENT);
            }
        }
    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus) {
            MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
            enforceCallingPermission(permission, message);
        }
    }

    private String absToRelPath(Path absPath, String packageName) {
        String relPath = null;
        try {
            for (int i = 0; i < absPath.getNameCount(); ++i) {
                Path current = absPath.getName(i);
                if (current.toString().equals(packageName)) {
                    relPath = absPath.subpath(i + 1, absPath.getNameCount()).toString();
                    break;
                }
            }
        } catch (IllegalArgumentException  e) {
            //returns null in case of issues
        }
        return relPath;
    }

    private List<String> listAllFiles(Path folderPath) {
        List<String> filesList = new ArrayList<String>();

        try (Stream<Path> walk = Files.walk(folderPath)) {
            filesList = walk.filter(s -> Files.isRegularFile(s)).map(s -> folderPath.relativize(s).toString())
                    .collect(Collectors.toList());
        } catch (IOException e) {
            MLog.w(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_IOERROR_LIST_FILES);
        }
        return filesList;
    }

    private byte[] readFileToByteArray(Path persistFileAbs) {
        byte[] array = new byte[0];
        try {
            array = Files.readAllBytes(persistFileAbs);
        } catch (IOException e) {
            MLog.w(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_IOERROR_FILE_TO_BYTE);
            array = null;
        }
        return array;
    }

    private final IFcaPersistFileService.Stub mBinder = new IFcaPersistFileService.Stub() {

        /**
         * Receive write persist files request
         */
        @Override
        public boolean writePersistFiles(@NonNull String packageName, @NonNull String absFilePath,
                byte[] data) {
            MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_WRITE_PERSIST_FILES);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_WRITE_LOW",
                "writePersistFiles()");

            boolean result = false;

            if (data == null) {
                return result;
            }

            MLog.i(FcaPersistFileServiceLog.FUNC_ID,
                    FcaPersistFileServiceLog.LOG_ID_REQUEST_WRITE,
                    absFilePath);

            // truncate an absFilePath to obtain a relative file path
            String relFilePath = absToRelPath(Paths.get(absFilePath), packageName);

            if (relFilePath == null) {
                MLog.w(FcaPersistFileServiceLog.FUNC_ID,
                        FcaPersistFileServiceLog.LOG_ID_IO_RELATIVE_FILE_PATH_IS_NULL);
                return result;
            }

            /*
             * the location of the persist data storage corresponds to the
             * package name of a calling app
             */
            final File persistFile =
                    new File(FOLDER_NAME_PERSIST + packageName + "/" + relFilePath);
            final File parent = persistFile.getParentFile();

            try {
                // create a directory in the persistent storage that corresponds to the package name of a calling app
                if (!(parent.exists() || parent.mkdirs())) {
                    MLog.w(FcaPersistFileServiceLog.FUNC_ID,
                            FcaPersistFileServiceLog.LOG_ID_IO_OPERATION_MKDIRS_RETURNED_FALSE);
                    return result;
                }

                // create an empty file to copy the requested file into
                if (!(persistFile.exists() || persistFile.createNewFile())) {
                    MLog.w(FcaPersistFileServiceLog.FUNC_ID,
                            FcaPersistFileServiceLog.LOG_ID_IO_OPERATION_CREATENEWFILE_RETURNED_FALSE);
                    return result;
                }

                // replace content of a file if it already exists
                try (OutputStream os = new FileOutputStream(persistFile, false)) {
                    os.write(data);
                    result = true;
                    MLog.i(FcaPersistFileServiceLog.FUNC_ID,
                            FcaPersistFileServiceLog.LOG_ID_FILE_WRITTEN,
                            persistFile.getAbsolutePath());
                }

            } catch (IOException e) {
                MLog.w(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_IOERROR);
            }

            return result;
        }

        /**
         * Receive retrieve persist files request
         */
        @Override
        public byte[] retrievePersistFiles(@NonNull String packageName,
                @NonNull String relFilePath) {
            MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_RETREIVE_PERSIST_FILES);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_WRITE_LOW",
                "retrievePersistFiles()");

            File tmpFile = new File(FOLDER_NAME_PERSIST + packageName + "/" + relFilePath);
            return tmpFile.exists() ? readFileToByteArray(tmpFile.toPath()) : null;
        }

        /**
         * Receive delete persist files request
         */
        @Override
        public boolean deletePersistFiles(@NonNull String packageName,
                @NonNull String[] relFilePath) {
            MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_DELETE_PERSIST_FILES);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_WRITE_LOW",
                "deletePersistFiles()");

            boolean result = true;
            for (String filePath : relFilePath) {
                File file = new File(FOLDER_NAME_PERSIST + packageName + "/" + filePath);
                result = file.delete();
            }
            return result;
        }

        /**
         * Receive persist files list request
         */
        @Override
        public String[] getPersistFilesList(@NonNull String packageName) {
            MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_GET_PERSIST_FILE_LIST);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_READ_LOW",
                "getPersistFilesList()");

            List<String> filesList = listAllFiles(
                    Paths.get(FOLDER_NAME_PERSIST + packageName));
            return filesList.toArray(new String[filesList.size()]);
        }
    };

    /**
     * onBind request handler.
     *
     * @param intent intent that was used to bind to this service, as given to
     *               bindService()
     * @return IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_BIND);
        requestSamStatus();

        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return value indicates what semantics the system should use for the
     *         service's current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_START_COMMAND);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.logMessageFormats);
        MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_CREATE);

        mContext = this;
        super.onCreate();
        registerIntentReceiver();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaPersistFileServiceLog.FUNC_ID, FcaPersistFileServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaPersistFileServiceLog.FUNC_ID);

        this.unregisterReceiver(mSamStatusReceiver);
        super.onDestroy();
    }
}
