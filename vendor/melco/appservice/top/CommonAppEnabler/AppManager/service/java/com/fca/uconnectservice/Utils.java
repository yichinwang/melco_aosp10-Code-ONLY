package com.fca.uconnectservice;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.ClipData;
import android.content.Context;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.StringBuilderPrinter;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;

public final class Utils {

    /**
     * Get File content
     *
     * @param file
     * @return file content or null
     */
    @Nullable
    public static String getFileContentRaw(@NonNull File file) {
        if (!file.exists()) {
            return null;
        }

        /// INFO: it's very necessary that the String content maintains the same in file
        ///       include the '\n' character, otherwise it will process fail
        final StringBuilder sb = new StringBuilder();
        final StringBuilderPrinter sp = new StringBuilderPrinter(sb);
        String line;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            while ((line = reader.readLine()) != null) {
                sp.println(line);
            }
        } catch (SecurityException | IOException e) {
            MLog.e(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_UTILS_GET_FILE_CONTENT_RAW_EXCEPTION,
                    Objects.toString(e.getMessage()));
            return null;
        }

        return sb.toString();
    }

    public final static int CREATE_HANDLER = 0;
    public final static int CREATE_MESSAGE = 1;
    public static void sendMessage(@NonNull Messenger messenger, @Nullable Bundle data,
            int requestCode, int arg1, int arg2, int flag) {
        Message message;
        if (flag == CREATE_HANDLER) {
            message = (new Handler()).obtainMessage(requestCode);
        } else if (flag == CREATE_MESSAGE){
            message = new Message();
            message.what = requestCode;
        } else {
            return;
        }

        if (data != null) {
            message.setData(data);
        }
        message.arg1 = arg1;
        message.arg2 = arg2;
        try {
            messenger.send(message);
        } catch (RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_UTILS_REMOTE_EXCEPTION,
                    requestCode, Objects.toString(e.getMessage()));
        }
    }

    @NonNull
    public static String getFileHash(@NonNull String filePath) {
        String hash = "";
        File srcFile = new File(filePath);
        if (srcFile.exists()) {
            try (InputStream inputStream = new FileInputStream(srcFile)) {
                MessageDigest md = MessageDigest.getInstance("SHA-256");

                byte[] data = new byte[65536];
                while (inputStream.read(data) != -1) {
                    md.update(data, 0, data.length);
                }

                byte[] bytes = md.digest();
                StringBuilder sb = new StringBuilder();

                for (byte b : bytes) {
                    sb.append(String.format("%02X", b));
                }
                hash = sb.toString();

            } catch (IOException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_UTILS_GET_FILE_HASH_IO_EXCEPTION,
                        Objects.toString(e.getMessage()));
            } catch (NoSuchAlgorithmException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_UTILS_GET_FILE_HASH_NO_SUCH_ALGORITHM);
            }
        }
        return hash;
    }

    @NonNull
    public static String getFileHash(@NonNull byte[] bytes) {
        String hash = "";
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        hash = sb.toString();
        return hash;
    }

    /**
     * The method compare hash of apk and installed aplication
     * @param packageName of installed service
     * @param hash of installed service
     * @return true if hashes is equal, and false if it is not
     */
    public static boolean apkHashMatch(@NonNull String packageName, @Nullable String hash) {
        boolean result = false;
        String launchingApkPath = new PackageManagerApi().
                launchingApkPath(packageName);
        if (launchingApkPath != null && !launchingApkPath.isEmpty()) {
           result = Utils.getFileHash(launchingApkPath).equals(hash);
        }
        return result;
    }

    @NonNull
    public static String getStringHash(@Nullable String stringData) {
        String hash = "";
        if (stringData != null) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");

                byte[] bytes = md.digest(stringData.getBytes());
                StringBuilder sb = new StringBuilder();

                for (byte b : bytes) {
                    sb.append(String.format("%02X", b));
                }
                hash = sb.toString();
            } catch (NoSuchAlgorithmException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_UTILS_GET_STRING_HASH_NO_SUCH_ALGORITHM);
            }
        }
        else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_UTILS_NULLED_ARG);
        }
        return hash;
    }

    /**
     * Returns a name of the calling package. Always not null.
     * @return a name of the calling package (i.e. one that calls an AIDL interface).
     */
    @NonNull
    public static String getCallingPackage(@NonNull Context context) {
        return Objects.toString(context.getPackageManager().getNameForUid(Binder.getCallingUid()));
    }

    /**
     * Checks whether the given ClipData object is empty.
     * It is considered empty if it is null or {@link android.content.ClipData#getItemCount()}
     * returns value less than or equal to zero.
     * @param clipData An object to check against emptiness.
     * @return true - is empty, false - is not empty.
     */
    public static boolean isClipDataEmpty(@Nullable ClipData clipData) {
        if (clipData == null) {
            return true;
        }

        if (clipData.getItemCount() <= 0) {
            return true;
        }

        return false;
    }

}
