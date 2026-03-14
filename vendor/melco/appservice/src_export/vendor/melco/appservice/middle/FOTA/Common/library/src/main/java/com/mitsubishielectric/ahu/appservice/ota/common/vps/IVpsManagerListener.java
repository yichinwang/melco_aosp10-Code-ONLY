/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.vps;

public interface IVpsManagerListener {
    default void onAppStop() {};
    default void onAppResume() {};
    default void onAppRestart() {};
    default void onAppStart() {};
}
