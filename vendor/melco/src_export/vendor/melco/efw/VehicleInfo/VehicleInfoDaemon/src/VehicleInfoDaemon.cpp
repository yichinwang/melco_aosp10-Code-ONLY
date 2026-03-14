/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "VehicleInfoDaemon.h"

#include "ClientCreator.h"
#include <CpuCom.h>
#include <VimConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

namespace vpdlib = com::mitsubishielectric::ahu::vehiclepwrmgr::lib;

static const TimerIdDurationMap kTimerIdDurationMap{
    {TimerId::WaitForValidDataFromLdt, std::chrono::seconds{5}}};

VehicleInfoDaemon::VehicleInfoDaemon()
    : mVpdClient{vpdlib::ClientCreator::CreateNativeClient()}
    , mCpuComClient{cpucom::ICpuCom::create()}
    , mVehicleConfigReader{vehicleconfig::IVehicleConfigReader::create()}
    , mVehicleModelProvider{*mVehicleConfigReader}
    , mVehicleModelProviderCache{mVehicleModelProvider}
    , mVehicleLineProvider{*mVehicleConfigReader}
    , mVehicleLineConfStateChecker{mVehicleLineProvider}
    , mConfigPathProviderFactory{mFileSystem,
                                 mVehicleModelProviderCache,
                                 mVehicleLineProvider,
                                 mVehicleLineConfStateChecker,
                                 mConfigPathTypeChecker,
                                 mConfigMsgLoggerWrapper}
    , mConfigProvider{mFileLoader}
    , mCyclicReceiveCallback{mConfigProvider.getLdtConfigProvider()}
    , mLdtControl{largedatatrans::ILargeDataTrans::create(), mCyclicReceiveCallback,
                  mConfigProvider.getLdtConfigProvider()}
    , mLdtCommunicationRestartHandler{mLdtControl}
    , mConfigStateMachine{mConfigStatesFactory, mConfigMsgLoggerWrapper, mSingleThreadExecutor}
    , mTimerCtrl{mConfigStateMachine, kTimerIdDurationMap}
    , mConfigStatesFactoryConfig{mConfigStatesFactory,
                                 mConfigProvider,
                                 mConfigPathProviderFactory,
                                 mFnumStorage,
                                 mLdtCommunicationRestartHandler,
                                 mConfigStatusProceccor,
                                 mConfigMsgLoggerWrapper,
                                 mTimerCtrl,
                                 mCpuComClient.getSelfRebootRequester()}
    , mVidDataConvertorHolder{mConfigProvider.getCyclicSignalConfigProvider(),
                              mConfigProvider.getCanSignalConfigProvider()}
    , mSetRequestHandling{mConfigProvider.getCanSignalConfigProvider(),
                          mConfigProvider.getChangeMessageConfigProvider(),
                          mCpuComClient.getCpuComChangeSender(),
                          mVidDataConvertorHolder.getTXDataConverter()}
    , mSetResponseHandlerHolder{mSetRequestHandling.getSequenceNumberGenerator(),
                                mSetRequestHandling.getChangeMessageSenderSubscription(),
                                mSetRequestHandling.getChangeMessageSender(),
                                mCpuComClient.getSelfRebootRequester(),
                                mCpuComClient.getSettingChangeResponseReceiver()}
    , mSocketServer{common::VIM_SOCKET_FILE, mMessageReceiver}
    , mStartupSequenceControl{mCpuComClient.getVehicleInfoResponseReceiver(),
                              mConfigProvider.getConfigValidityChecker(),
                              mCyclicReceiveCallback,
                              mCpuComClient.getVehicleInfoCpuComRequest(),
                              mLdtControl,
                              mVpdClient,
                              mCpuComClient.getSelfRebootRequester()}

    , mVehicleInfoProcessor{mConfigStateMachine,
                            mConfigProvider,
                            mSocketServer,
                            mMessageReceiver,
                            mCyclicReceiveCallback,
                            mSetRequestHandling,
                            mVidDataConvertorHolder.getRXDataConverter(),
                            mAndroidPropertySystem,
                            mConfigStatusProceccor}
{
    mConfigStatesFactoryConfig.doConfig();
    mConfigStateMachine.setState(ConfigStateId::InitialState);
    mVpdClient.subscribe(&(mStartupSequenceControl.getVehiclePowerStateListener()));
    mVpdClient.subscribe(&mSetRequestHandling.getDosMeasurementDecorator());
}

VehicleInfoDaemon::~VehicleInfoDaemon() { stop(); }

void VehicleInfoDaemon::start() { mSocketServer.start(); }

void VehicleInfoDaemon::stop() { mSocketServer.stop(); }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
