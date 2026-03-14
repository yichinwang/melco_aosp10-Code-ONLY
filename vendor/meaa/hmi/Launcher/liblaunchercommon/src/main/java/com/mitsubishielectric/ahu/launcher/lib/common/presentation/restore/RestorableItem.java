/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore;

import android.content.ComponentName;
import android.os.Bundle;
import android.widget.RemoteViews;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class RestorableItem {
    private final ComponentName mComponentName;
    private final Bundle mBundle;
    private final int mId;
    private final RemoteViews mRemoteViews;

    RestorableItem(ComponentName componentName, RemoteViews remoteViews,
                   Bundle bundle, int id) {
        mComponentName = componentName;
        mRemoteViews = remoteViews;
        mBundle = bundle;
        mId = id;
    }

    public ComponentName getComponentName() {
        return mComponentName;
    }

    public RemoteViews getRemoteViews() {
        return mRemoteViews;
    }

    public Bundle getBundle() {
        return mBundle;
    }

    public int getId() {
        return mId;
    }
}