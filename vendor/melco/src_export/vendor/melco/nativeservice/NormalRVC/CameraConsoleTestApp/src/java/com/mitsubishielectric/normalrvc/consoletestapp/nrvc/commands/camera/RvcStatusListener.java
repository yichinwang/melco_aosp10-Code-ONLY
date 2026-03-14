/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.camera;

import com.mitsubishielectric.ahu.normalrvc.IRVCStatusListener;

class RvcStatusListener extends IRVCStatusListener.Stub {
    @Override
    public void onRVCStatus(boolean b) {
        System.out.println();
        System.out.println("---");
        System.out.println("IRVCStatusListener: " + b);
        System.out.println("---");
        System.out.println();
    }
}