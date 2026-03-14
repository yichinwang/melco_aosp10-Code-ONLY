/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.displays;

import com.mitsubishielectric.ahu.normalrvc.IEMDisplayControl;

public interface ISelectDisplayHandler {
    void onControlSelected(int index, IEMDisplayControl control);
}
