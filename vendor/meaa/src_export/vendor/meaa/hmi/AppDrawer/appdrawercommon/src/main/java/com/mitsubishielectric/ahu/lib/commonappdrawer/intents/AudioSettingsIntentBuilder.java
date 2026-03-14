/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;


import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.AUDIO_SETTINGS_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.AUDIO_SETTINGS_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_APP_ACTION;

/**
 * Created by artur.menchenko@globallogic.com on 03/09/20.
 */
public final class AudioSettingsIntentBuilder extends AppIntentBuilder {

    @Override
    public Intent createIntent(Context context) {
        Intent intent = new Intent(MEDIA_SOURCE_APP_ACTION);
        intent.putExtra(AUDIO_SETTINGS_DATA_KEY, AUDIO_SETTINGS_ID);
        return intent;
    }
}
