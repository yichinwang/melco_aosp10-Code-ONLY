/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.ptt;

/**
 * Created by ashuba on 12/16/16.
 */
public interface IVREngine {
    /**
     * Could VR engine be started
     * @return
     */
    public boolean canStart();

    /**
     * Start VR engine
     * @return true if engine has been successfully started, false otherwise
     */
    public void startEngine();

    /**
     * Stop VR engine
     */
    public void stopEngine();
}
