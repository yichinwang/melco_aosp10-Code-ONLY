/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.mode;

import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;

public interface IEngModeCmdHandler {
    void onEngModeObtained(IEngineeringMode engineeringMode);
}
