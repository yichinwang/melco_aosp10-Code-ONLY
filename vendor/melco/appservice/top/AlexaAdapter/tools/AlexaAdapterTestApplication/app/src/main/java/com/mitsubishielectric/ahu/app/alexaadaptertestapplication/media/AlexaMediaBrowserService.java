/**
 * @file       AlexaMediaBrowserService.java
 * @brief      AlexaMediaBrowserService is media browser service to manage media functionalities.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.media;

import android.os.Bundle;
import android.support.v4.media.MediaBrowserCompat;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.media.MediaBrowserServiceCompat;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.R;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Constants;

import java.util.List;


public class AlexaMediaBrowserService extends MediaBrowserServiceCompat {

    private static final String TAG = AlexaMediaBrowserService.class.getSimpleName();

    /**
     * @brief  Returns the "root" media ID that the client should request to get the list of
     *         [MediaItem]s to browse/play.
     * @param  clientPackageName : Package name.
     * @param  clientUid : client uid.
     * @param  rootHints : root hints.
     * @return returns BrowseRoot object.
     */
    @Nullable
    @Override
    public BrowserRoot onGetRoot(@NonNull String clientPackageName, int clientUid, @Nullable Bundle rootHints) {
        //AlexaAdapterLog.log(TAG, "#onGetRoot clientPackageName" + clientPackageName);
        //AlexaAdapterLog.log(TAG, "#onGetRoot getPackageName" + getPackageName());
        BrowserRoot root = null;
        if (TextUtils.equals(clientPackageName, Constants.ALEXA_ADAPTER_PKG)) {
            root = new BrowserRoot(getString(R.string.app_name), null);
        }
        return root;
    }

    /**
     * @brief Returns (via the [result] parameter) a list of [MediaItem]s that are child
     *        items of the provided [parentMediaId]. See [BrowseTree] for more details on
     *        how this is build/more details about the relationships.
     * @param parentId : Parent id.
     * @param result : result.
     */
    @Override
    public void onLoadChildren(@NonNull String parentId, @NonNull Result<List<MediaBrowserCompat.MediaItem>> result) {
        //AlexaAdapterLog.log(TAG, "#onLoadChildren");
        result.sendResult(null);
    }

    /**
     * @brief onCreate life cycle method.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        //AlexaAdapterLog.log(TAG, "#onCreate");
        AlexaTestAppMediaManager.getsInstance().init(getApplicationContext(), this);

    }
}
