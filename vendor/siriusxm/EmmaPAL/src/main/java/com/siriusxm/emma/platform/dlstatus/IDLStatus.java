package com.siriusxm.emma.platform.dlstatus;

public interface IDLStatus {
    void beginModuleShutdownPeriod();
    void notifyModuleTemperature(com.siriusxm.emma.generated.IDLStatus.ModuleTemperature moduleTemperature);
    void cleanup();
}
