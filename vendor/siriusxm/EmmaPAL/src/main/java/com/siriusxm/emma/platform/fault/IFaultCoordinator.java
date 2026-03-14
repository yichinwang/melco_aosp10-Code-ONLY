package com.siriusxm.emma.platform.fault;


public interface IFaultCoordinator {
    boolean willHandleFault(int faultCode);
}
