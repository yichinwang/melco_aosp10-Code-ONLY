/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

/**
 * This interface describes method that can be use
 * for creating new AudioModeManagerController object
 */
public interface IAudioModeManagerControllerFactory {

    /**
     *This method creates new object AudioModeManagerController according to PROXI parameters
     */
   IAudioModeManagerController create();
}
