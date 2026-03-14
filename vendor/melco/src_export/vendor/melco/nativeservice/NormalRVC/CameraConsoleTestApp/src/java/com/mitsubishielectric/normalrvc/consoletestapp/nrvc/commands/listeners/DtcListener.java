/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.listeners;

import com.mitsubishielectric.ahu.normalrvc.IDTCListener;

class DtcListener extends IDTCListener.Stub {
    @Override
    public void onVideoInputStatusChanged(boolean b) {
        System.out.println();
        System.out.println("---");
        System.out.println("IDTCListener: " + b);
        System.out.println("---");
        System.out.println();
    }
}
