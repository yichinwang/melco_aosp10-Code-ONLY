/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CountryCodeTableListenerEnum.START_OBSERVING;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CountryCodeTableListenerEnum.STOP_OBSERVING;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.COUNTRY_CODE_TABLE_LISTENER;

import android.content.SharedPreferences;
import android.os.FileObserver;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.utils.RecursiveFileObserver;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import java.nio.file.Paths;

public class CountryCodeTableListener {
    private final LogdogCMS mLogdog = new LogdogCMSImpl(COUNTRY_CODE_TABLE_LISTENER);
    private final RecursiveFileObserver mObserver;

    public CountryCodeTableListener(
            @NonNull CountryCodeTableEventListener listener,
            @NonNull ConnectionManagementService context) {
        SharedPreferences prefs = context.getSharedPreferences();
        String path =
                prefs.getString(
                        Constants.COUNTRY_CODE_TABLE_ROOT_PATH_KEY,
                        Constants.DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH);

        String observingPath = Paths.get(path).getParent().toString();
        mObserver = new RecursiveFileObserver(observingPath, FileObserver.ALL_EVENTS, listener);
    }

    public void startObserving() {
        mLogdog.m(START_OBSERVING);
        mObserver.startWatching();
    }

    public void stopObserving() {
        mLogdog.m(STOP_OBSERVING);
        mObserver.stopWatching();
    }
}
