/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.ILinkStatusNotification;

/** Runnable for executing notification of link status result. */
public final class LinkStatusNotificationTask implements Runnable {
    private final ILinkStatusNotification mLinkStatusNotification;
    private final boolean mStatus;

    public LinkStatusNotificationTask(ILinkStatusNotification statusNotification, boolean status) {
        mLinkStatusNotification = statusNotification;
        mStatus = status;
    }

    @Override
    public void run() {
        mLinkStatusNotification.notifyLinkStatus(mStatus);
    }
}
