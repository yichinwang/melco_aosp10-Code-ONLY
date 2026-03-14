/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import java.util.List;

public interface IInfotainmentStateProcessor {
    void onInfotainmentState(List<EISState> state);
}
