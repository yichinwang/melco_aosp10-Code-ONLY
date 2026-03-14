package com.mitsubishielectric.ahu.app.engmode.domain.model.logdog;

import android.os.IBinder;

public interface ILogDogServiceManager {

    void setLogDogBinder(IBinder logDogServiceBinder);

    void unRegisterListener();

    void setExtLoggingEnabled(boolean value);

    void getExtLoggingEnabled();
}
