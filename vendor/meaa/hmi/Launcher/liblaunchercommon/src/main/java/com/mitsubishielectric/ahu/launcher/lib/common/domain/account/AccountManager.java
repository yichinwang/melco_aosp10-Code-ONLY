/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.account;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public interface AccountManager {

    /**
     * Gets the current account id
     *
     * @return - account id
     */
    int getCurrentAccountId();

    /**
     * Gets the previous account id
     *
     * @return - int account id
     */
    int getPreviousAccountId();

    /**
     * Updates current account id and previous account id if needed
     *
     * @param id - new account id
     */
    void updateAccountId(int id);

    /**
     * Sets new value for previous account id
     *
     * @param id - new account id
     */
    void setPreviousAccountId(int id);

    /**
     * Starts observing account changes
     *
     * @param callback - changes observer
     */
    void subscribeAccountIdUpdate(UpdateCallback callback);

    /**
     * Stops observing account changes
     *
     * @param callback - changes observer
     */
    void unsubscribeAccountIdUpdate(UpdateCallback callback);

    /**
     * Callback to listen account changes
     */
    interface UpdateCallback {
        void onAccountUpdated(int id);
    }
}
