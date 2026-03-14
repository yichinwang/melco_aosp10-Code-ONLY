/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.listeners;

import com.mitsubishielectric.ahu.normalrvc.ICameraStatusListener;

class CameraStatusListener extends ICameraStatusListener.Stub {
    @Override
    public void onCameraStatusSet(int i) {
        System.out.println();
        System.out.println("---");
        System.out.println("ICameraStatusListener: " + i);
        System.out.println("---");
        System.out.println();
    }
}