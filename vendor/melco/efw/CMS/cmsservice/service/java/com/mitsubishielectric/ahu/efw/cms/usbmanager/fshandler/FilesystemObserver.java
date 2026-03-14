/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FilesystemObserverEnum.FILESYSTEM_OBSERVER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FilesystemObserverEnum.SET_FILE_OBSERVERS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FilesystemObserverEnum.START;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FilesystemObserverEnum.STOP;

import android.os.FileObserver;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FilesystemObserver {

    private static final LogdogCMSImpl mLog =
            new LogdogCMSImpl(LogDogEnums.LogDogClass.FILESYSTEM_OBSERVER);

    private final List<SimpleFileObserver> mFileObservers = new ArrayList<>();

    @NonNull private final IFileActionListener mFileActionListener;

    public FilesystemObserver(@NonNull IFileActionListener fileActionListener) {
        mLog.i(FILESYSTEM_OBSERVER, fileActionListener);
        mFileActionListener = Objects.requireNonNull(fileActionListener);
    }

    public synchronized void setFileObservers(@NonNull List<SimpleFileObserver> observers) {
        mLog.i(SET_FILE_OBSERVERS, observers);
        mFileObservers.addAll(Objects.requireNonNull(observers));
    }

    public synchronized void start() {
        mLog.i(START, "");
        mFileObservers.forEach(
                simpleFileObserver -> simpleFileObserver.addListener(mFileActionListener));
        mFileObservers.forEach(FileObserver::startWatching);
    }

    public synchronized void stop() {
        mLog.i(STOP, "");
        mFileObservers.forEach(SimpleFileObserver::removeListener);
        mFileObservers.forEach(FileObserver::stopWatching);
        mFileObservers.clear();
    }

    public synchronized boolean filesExist() {
        return mFileObservers.stream().allMatch(SimpleFileObserver::fileExists);
    }
}
