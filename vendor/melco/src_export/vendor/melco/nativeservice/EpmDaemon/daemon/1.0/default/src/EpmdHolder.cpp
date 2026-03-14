/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdHolder.h"

#include "IAvtpReceiver.h"
#include "Timer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

EpmdHolder::EpmdHolder(IAvtpSocket& avtpSocket,
                       IAvtpReceiver& avtpReceiver,
                       IGpio& loopbackGpio,
                       IGpio& hwResetGpio,
                       IGpio& vbusGpio,
                       IAecpTimeoutControl& aecpTimeoutControl,
                       IAecpTimeoutControl& aecpResponseTimeoutControl,
                       common::IPeriodicTaskExecutor& healthCheckPeriodicExecutor,
                       common::IPeriodicTaskExecutor& diagPeriodicExecutor,
                       common::IExecutor& updateFsmExecutor,
                       common::IExecutor& fdrFsmExecutor,
                       IZipFileReader& zipFileReader,
                       ITimer& stopDiagReadTimer,
                       ISystemPropertyBool& systemPropertyBool)
    : avtpSocket{avtpSocket}
    , avtpReceiver{avtpReceiver}
    , gpioUnit{loopbackGpio, hwResetGpio, vbusGpio}
    , aecpTimeoutControl{aecpTimeoutControl}
    , aecpResponseTimeoutControl{aecpResponseTimeoutControl}
    , epmdStateMachineExecutor{updateFsmExecutor, epmdStateMachine}
    , fdrStateMachineExecutor{fdrFsmExecutor, fdrStateMachine}
    , zipFileReader{zipFileReader}
    , stopDiagReadTimer{stopDiagReadTimer}
    , systemPropertyBool{systemPropertyBool}
    , healthCheckKeepAliveControl{getStatusRequestSender, healthCheckPeriodicExecutor}
    , diagController{diagPeriodicExecutor, avnuCountersHandler, diagHandler,
                     fdrStateMachineExecutor, loggingConfig}
{
    avtpReceiver.setListener(avtpParser);

    systemSetControlDispatcher->subscribe(0x0000U, rebootResponseHandler);
    systemSetControlDispatcher->subscribe(0x0001U, readMetaInfoResponseHandler);
    setControlResponseReceiver.subscribe(0x0000U, systemSetControlDispatcher);

    aecp.subscribe(0x0022U, startStopResponseHandler);
    aecp.subscribe(0x0023U, startStopResponseHandler);
    aecp.subscribe(0x0018U, setControlResponseReceiver);

    systemSetControlDispatcher->subscribe(0x0002U, getStatusResponseReceiver);

    healthCheckKeepAliveControl.setStatusResponseLister(keepAliveGetStatusResponseListener);

    fsResponseDispatcher.addListener(epmdStateMachineExecutor);
    fsResponseDispatcher.addListener(fwSignatureVerifier);

    setControlResponseReceiver.subscribe(0x0001U, fileAccessService);

    comoAccessSetControlDispatcher->subscribe(0x0004U, getStateResponseReceiver);
    comoAccessSetControlDispatcher->subscribe(0x0007U, getCountersResponseReceiver);
    setControlResponseReceiver.subscribe(0x0002U, comoAccessSetControlDispatcher);
    aecp.subscribe(0x0029U, getAvnuCountersResponseReceiver);

    fsResponseDispatcher.addListener(fdrStateMachineExecutor);

    stopDiagReadTimer.initialize(
        std::bind(&EpmdStateMachineExecutor::onStopDiagReadTimeout, epmdStateMachineExecutor));

    epmdStateFactoryConfig.doConfig();
    epmdStateMachine.transitionTo(EpmdStateId::InitialState);

    fdrStateFactoryConfig.doConfig();
    fdrStateMachine.transitionTo(FdrStateId::NormalOperation);
}

const android::sp<IEpmDaemon>& EpmdHolder::getService() const { return service; }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
