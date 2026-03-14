/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr;

public interface IVehiclePowerServiceListener {

    public void onAppStart();
    public void onAppRestart();
    public void onAppStop();
    public void onAppResume();

    public static class Stub implements IVehiclePowerServiceListener {
        public void onAppStart() {

        }
        public void onAppRestart() {

        }
        public void onAppStop() {

        }
        public void onAppResume() {

        }
    }
}