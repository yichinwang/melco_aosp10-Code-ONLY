/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.wireless;

/** Notifies when adapters operation was finished. */
public interface ISwitchCallback {
    /**
     * Notifies about operation status.
     *
     * @param status status of operation. It can be {@link SwitcherQueue#SWITCH_STATE_ENABLED} when
     *     adapter was enabled, {@link SwitcherQueue#SWITCH_STATE_DISABLED} when adapter was
     *     disabled and {@link SwitcherQueue#SWITCH_STATE_ERROR} when switch operation was failed.
     */
    void onFinish(int status);
}
