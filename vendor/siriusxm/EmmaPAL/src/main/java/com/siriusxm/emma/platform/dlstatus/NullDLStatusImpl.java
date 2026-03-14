package com.siriusxm.emma.platform.dlstatus;

public class NullDLStatusImpl implements IDLStatus {
    @Override
    public void beginModuleShutdownPeriod() {
        // no-op
    }

    @Override
    public void notifyModuleTemperature(com.siriusxm.emma.generated.IDLStatus.ModuleTemperature moduleTemperature) {
        // no-op
    }

    @Override
    public void cleanup() {
        // no-op
    }
}
