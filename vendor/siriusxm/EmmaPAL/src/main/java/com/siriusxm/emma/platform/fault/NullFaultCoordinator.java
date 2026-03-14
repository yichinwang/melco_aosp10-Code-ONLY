package com.siriusxm.emma.platform.fault;


public class NullFaultCoordinator implements IFaultCoordinator {
    @Override
    public boolean willHandleFault(int faultCode) {
        return false;
    }
}
