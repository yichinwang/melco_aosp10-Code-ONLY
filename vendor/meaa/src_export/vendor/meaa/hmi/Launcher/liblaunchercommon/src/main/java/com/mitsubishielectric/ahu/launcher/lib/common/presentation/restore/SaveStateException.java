/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class SaveStateException extends Exception {

    SaveStateException(final String message) {
        super(message);
    }
}
