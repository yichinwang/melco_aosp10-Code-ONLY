/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_CONF_HELPER_GET_FS_PATH;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_CONF_HELPER_READ_CONFIG_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_CONF_HELPER_USING_RESOURCES;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.logException;

import android.annotation.Nullable;
import android.content.res.AssetManager;
import android.os.Build;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.pppconservice.PppLogWrapper;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public final class PppConfigurationHelper {

    private static final String USERDEBUG = "userdebug";
    private final PppLogWrapper mLog = new PppLogWrapper();
    private final AssetManager mAssetManager;

    public PppConfigurationHelper(AssetManager assetManager) {
        mAssetManager = assetManager;
    }

    @Nullable
    public String getFilesystemConfigPath(String path) {
        mLog.i(PPP_CONF_HELPER_GET_FS_PATH, path);
        String result = null;
        if (isUserdebug() && !TextUtils.isEmpty(path) && fileExists(path)) {
            result = path;
        } else {
            mLog.i(PPP_CONF_HELPER_USING_RESOURCES);
        }
        return result;
    }

    @Nullable
    public String getDefaultConfigFromFile(String fileName) {
        String result = null;
        try (BufferedReader reader =
                new BufferedReader(new InputStreamReader(mAssetManager.open(fileName)))) {
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
            result = String.join(" ", lines);
        } catch (IOException e) {
            logException(PPP_CONF_HELPER_READ_CONFIG_EXCEPTION, e);
        }
        return result;
    }

    private static boolean isUserdebug() {
        return USERDEBUG.equals(Build.TYPE);
    }

    private static boolean fileExists(String path) {
        File file = new File(path);
        return file.exists() && !file.isDirectory();
    }
}
