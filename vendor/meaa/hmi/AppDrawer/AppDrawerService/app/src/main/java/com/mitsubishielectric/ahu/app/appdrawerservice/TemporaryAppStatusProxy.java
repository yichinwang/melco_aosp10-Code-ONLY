/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice;

import android.os.Handler;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by sergii.muzychuk@globallogic.com on 27.04.21.
 */
public class TemporaryAppStatusProxy {

    private final Handler mHandler;
    private final RepositoryUpdater mRepositoryUpdater;
    private final Map<String, String> mAppStatus;
    private final RestorerApplicationStatus mRestorerApplicationStatus;

    public TemporaryAppStatusProxy(@NonNull Handler handler,
                                   @NonNull RepositoryUpdater repositoryUpdater,
                                   @NonNull RestorerApplicationStatus restorerApplicationStatus) {
        mAppStatus = new ConcurrentHashMap<>();
        mHandler = handler;
        mRepositoryUpdater = repositoryUpdater;
        mRestorerApplicationStatus = restorerApplicationStatus;
    }

    public void setAndUpdateRepository(String packageName, String newValue) {
        String value = mAppStatus.get(packageName);
        if (!Objects.equals(value, newValue)) {
            mAppStatus.put(packageName, newValue);
            mHandler.removeCallbacksAndMessages(mAppStatus);
            mHandler.postAtTime(() -> mRepositoryUpdater.updateRepository(mAppStatus),
                    mAppStatus, 0);
        }
    }

    public String getStatus(String appPackage) {
        return mAppStatus.get(appPackage);
    }

    private void setIfNotExist(String packageName, String value) {
        if (!mAppStatus.containsKey(packageName)) {
            mAppStatus.put(packageName, value);
        }
    }

    public void restoreAppStatus(Map<String, String> receivedMap, Map<String, R1LApplication> packageToApplications) {
        for (String packageName : receivedMap.keySet()) {
            //Fill out array with saved values but do not override existing since
            //they can be set before remotely.
            setIfNotExist(packageName, receivedMap.get(packageName));
        }

        for (String packageName : mAppStatus.keySet()) {
            R1LApplication application = packageToApplications.get(packageName);
            if (application != null) {
                String status = mAppStatus.get(packageName);
                mRestorerApplicationStatus.restore(application, status);
            }
        }
    }

    public interface RepositoryUpdater {
        void updateRepository(Map<String, String> mAppStatus);
    }

    public interface RestorerApplicationStatus {
        void restore(R1LApplication application, String status);
    }

    @Override
    public String toString() {
        return super.toString() + mAppStatus.toString();
    }
}
