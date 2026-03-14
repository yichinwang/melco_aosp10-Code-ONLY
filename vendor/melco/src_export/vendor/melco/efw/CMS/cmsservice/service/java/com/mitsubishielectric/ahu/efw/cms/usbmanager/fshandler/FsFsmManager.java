/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.FILE_CREATED;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.START;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.STOP;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.GenericFsmController;
import java.util.Objects;

public class FsFsmManager {

    private final GenericFsmController mController;

    public FsFsmManager(@NonNull GenericFsmController controller) {
        mController = Objects.requireNonNull(controller);
    }

    public boolean start() {
        return mController.handleEvent(START);
    }

    public boolean stop() {
        return mController.handleEvent(STOP);
    }

    public boolean fileCreated() {
        return mController.handleEvent(FILE_CREATED);
    }
}
