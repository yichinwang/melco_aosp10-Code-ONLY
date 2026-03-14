/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.NrvcCommandLoop;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.service.NrvcService;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("CameraConsoleTestApp (c) 2019");

        System.out.println("Bind to NRVC service");
        NrvcService.getInstance().initialize();

        System.out.println("Start");
        System.out.println("Use help commands to get help");
        NrvcCommandLoop loop = new NrvcCommandLoop();
        loop.start();
    }
}
