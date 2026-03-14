/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FileActionListenerImplEnum.ON_EVENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FileActionListenerImplEnum.SET_FS_FSM_MANAGER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.FILE_ACTION_LISTENER_IMPL;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Objects;

public class FileActionListenerImpl implements IFileActionListener {

    private static final LogdogCMSImpl mLog = new LogdogCMSImpl(FILE_ACTION_LISTENER_IMPL);
    private FsFsmManager mFsFsmManager;

    @Override
    public boolean onEvent(int actionMask) {
        mLog.i(ON_EVENT, actionMask);
        return mFsFsmManager != null && mFsFsmManager.fileCreated();
    }

    public void setFsFsmManager(@NonNull FsFsmManager fsFsmManager) {
        mLog.i(SET_FS_FSM_MANAGER, fsFsmManager);
        mFsFsmManager = Objects.requireNonNull(fsFsmManager);
    }
}
