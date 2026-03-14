/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_APP_ACTION;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_DATA_KEY;

/**
 * Created by Maksym Moroz (maksym.s.moroz@globallogic.com
 */

public final class MediaSourceIntentBuilder extends AppIntentBuilder {

    private final int mId;

    public MediaSourceIntentBuilder(int id) {
        mId = id;
    }

    @Override
    public Intent createIntent(Context context) {
        Intent intent = new Intent(MEDIA_SOURCE_APP_ACTION);
        intent.putExtra(MEDIA_SOURCE_DATA_KEY, mId);
        return intent;
    }
}
