/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.HomePagesHolder;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 01.05.20
 */
public class SubscribePagesUpdateInteractor {

    private final HomePagesHolder mHomePagesHolder;

    public SubscribePagesUpdateInteractor(HomePagesHolder homePagesHolder) {
        mHomePagesHolder = homePagesHolder;
    }

    public void subscribeUpdate(HomePagesHolder.UpdateCallback callback) {
        mHomePagesHolder.subscribeUpdate(callback);
    }

    public void unsubscribeUpdate(HomePagesHolder.UpdateCallback callback) {
        mHomePagesHolder.unsubscribeUpdate(callback);
    }

    public void subscribePagesInitialization(HomePagesHolder.PagesInitializationCallback callback) {
        mHomePagesHolder.subscribeInitialization(callback);
    }

    public void unsubscribePagesInitialization(HomePagesHolder.PagesInitializationCallback callback) {
        mHomePagesHolder.unsubscribeInitialization(callback);
    }
}
