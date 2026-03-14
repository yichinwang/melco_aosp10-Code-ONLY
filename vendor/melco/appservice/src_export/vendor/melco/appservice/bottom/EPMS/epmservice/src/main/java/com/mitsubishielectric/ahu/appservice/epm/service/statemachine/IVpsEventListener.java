/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

/** IVpsEventListener an interface to notify VPS events */
public interface IVpsEventListener {
    /** onAppRestart - allows to handle the restart event which is received from VPS. */
    void onAppRestart();

    /** onAppResume - allows to handle the resume event which is received from VPS. */
    void onAppResume();

    /** onAppStart - allows to handle the start event which is received from VPS. */
    void onAppStart();

    /** onAppStop - allows to handle the stop event which is received from VPS. */
    void onAppStop();
}
