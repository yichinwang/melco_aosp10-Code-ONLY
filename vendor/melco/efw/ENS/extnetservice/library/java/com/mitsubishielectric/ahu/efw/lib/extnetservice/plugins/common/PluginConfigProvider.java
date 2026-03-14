/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.PumlTags.TAG_CLIENT;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;

public final class PluginConfigProvider {

    private final Logger mLogger =
            new Logger(PluginConfigProvider.class.getSimpleName(), TAG_CLIENT);
    private final Context mContext;

    public PluginConfigProvider(@NonNull Context context) {
        mContext = context;
    }

    @NonNull
    public IReader getPluginConfig(int xmlResourceId, @Nullable String pluginConfigPath) {
        IReader pluginConfig = Constants.NULL_READER;
        if (Utils.isUserdebugBuild() && configFileExists(pluginConfigPath)) {
            mLogger.d("Trying to read config from filesystem: " + pluginConfigPath);
            try {
                pluginConfig = new Reader(pluginConfigPath);
            } catch (IllegalArgumentException e) {
                mLogger.e("Failed to read plugin config from file: " + e.getMessage());
            }
        }
        if (pluginConfig.isEmpty()) {
            mLogger.d("Trying to read config from Context resources");
            try {
                pluginConfig = new Reader(mContext, xmlResourceId);
            } catch (IllegalArgumentException e) {
                mLogger.e("Failed to read plugin config from resources: " + e.getMessage());
            }
        }
        return pluginConfig;
    }

    private boolean configFileExists(String path) {
        return !TextUtils.isEmpty(path) && Utils.fileExists(path);
    }
}
