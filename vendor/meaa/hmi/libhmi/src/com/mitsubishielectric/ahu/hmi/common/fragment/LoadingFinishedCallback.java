/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.fragment;

/**
 * Created by Pavlo Markin (pavlo.markin@globallogic.com)
 */

/**
 * The callback which should be notified,
 * when the MeaaFragment has finished to load the internal content.
 */
public interface LoadingFinishedCallback {

    /**
     * This method is triggered to notify the listener that the target fragment
     * has finished the content loading.
     */
    void onLoadingFinished();
}
