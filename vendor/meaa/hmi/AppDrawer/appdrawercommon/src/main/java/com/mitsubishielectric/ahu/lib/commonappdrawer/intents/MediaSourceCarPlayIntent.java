/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_CP_ACTION;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_CP_PROJECTION;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_DATA_KEY;

import android.content.Context;
import android.content.Intent;

/**
 * Created by sergii.muzychuk@globallogic.com on 24.12.21.
 */

public final class MediaSourceCarPlayIntent extends AppIntentBuilder {

    @Override
    public Intent createIntent(Context context) {
        Intent intent = new Intent(MEDIA_SOURCE_CP_ACTION);
        intent.putExtra(MEDIA_SOURCE_DATA_KEY, MEDIA_SOURCE_CP_PROJECTION);
        intent.putExtra(IS_SEND_BROADCAST, true);
        return intent;
    }
}
