package com.mitsubishielectric.ahu.lib.systemsettingserviceinterface;

import android.os.Binder;
import android.os.IInterface;

public interface ISystemSettingServiceListener extends IInterface {

    public abstract static class Stub extends Binder implements ISystemSettingServiceListener {
        public void notifyStatus(int kind, int value){

        }
    }

    void notifyStatus(int kind, int value);
}
