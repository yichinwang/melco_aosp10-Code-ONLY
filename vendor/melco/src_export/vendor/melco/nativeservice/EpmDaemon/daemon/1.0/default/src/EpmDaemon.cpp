/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmDaemon.h"

#include "ELinkState.h"
#include "IAvtpReceiver.h"
#include "IAvtpSocket.h"
#include "IEndpointPowerControl.h"
#include "IEpmdInternalEventListener.h"
#include "IGetVersionHandler.h"
#include "IHealthCheckKeepAliveControl.h"
#include "ILinkStateChangeListener.h"
#include "IReadDiagnosisInformationController.h"
#include "IResultCallbackHolder.h"
#include "IResultNotifier.h"
#include "IStartStopCommandSender.h"
#include "IStartupHealthChecker.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

EpmDaemon::EpmDaemon(IResultCallbackHolder& resultCallbackHolder,
                     IEndpointPowerControl& endpointPowerControl,
                     IAvtpReceiver& avtpReceiver,
                     IStartStopCommandSender& startStopCommandSender,
                     IEpmdInternalEventListener& epmdInternalEventListener,
                     IStartupHealthChecker& startupHealthChecker,
                     IGetVersionHandler& getVersionHandler,
                     IHealthCheckKeepAliveControl& healthCheckKeepAliveControl,
                     IReadDiagnosisInformationController& readDiagnosisInformationController,
                     ILinkStateChangeListener& linkStateChangeListener)
    : mResultCallbackHolder{resultCallbackHolder}
    , mEnpointPowerControl{endpointPowerControl}
    , mAvtpReceiver{avtpReceiver}
    , mStartStopCommandSender{startStopCommandSender}
    , mEpmdInternalEventListener{epmdInternalEventListener}
    , mStartupHealthChecker(startupHealthChecker)
    , mGetVersionHandler(getVersionHandler)
    , mHealthCheckKeepAliveControl{healthCheckKeepAliveControl}
    , mReadDiagnosisInformationController{readDiagnosisInformationController}
    , mLinkStateChangeListener{linkStateChangeListener}
{
}

// Methods from
// ::com::mitsubishielectric::ahu::appservice::epm::daemon::V1_0::IEpmDaemon follow.
Return<void> EpmDaemon::enableEndpoint()
{
    MLOGI(LogId::EpmDaemon_enableEndpoint);
    mEnpointPowerControl.enableEndpoint();
    return Void();
}

Return<void> EpmDaemon::disableEndpoint()
{
    MLOGI(LogId::EpmDaemon_disableEndpoint);
    mEnpointPowerControl.disableEndpoint();
    return Void();
}

Return<void> EpmDaemon::hwReset()
{
    MLOGI(LogId::EpmDaemon_hwReset);
    mEnpointPowerControl.resetEndpoint();
    return Void();
}

Return<bool> EpmDaemon::connect(
    const hidl_string& interfaceName,
    const sp<::com::mitsubishielectric::ahu::appservice::epm::daemon::V1_0::IEpmdCallback>&
        callback)
{
    MLOGI(LogId::EpmDaemon_connect, interfaceName.c_str());
    callback->linkToDeath(this, 0);
    mResultCallbackHolder.setCallback(callback);
    return mAvtpReceiver.start(interfaceName);
}

Return<void> EpmDaemon::disconnect()
{
    MLOGI(LogId::EpmDaemon_disconnect);
    mEpmdInternalEventListener.onDisconnect();
    mAvtpReceiver.stop();
    mLinkStateChangeListener.onLinkStateChange(ELinkState::LINK_DOWN);
    return Void();
}

Return<void> EpmDaemon::checkStartup()
{
    MLOGI(LogId::EpmDaemon_checkStartup);
    mStartupHealthChecker.startHealthCheck();
    return Void();
}

Return<void> EpmDaemon::startHealthCheck()
{
    MLOGI(LogId::EpmDaemon_startHealthCheck);
    mHealthCheckKeepAliveControl.startHealthCheck();
    return Void();
}

Return<void> EpmDaemon::stopHealthCheck()
{
    MLOGI(LogId::EpmDaemon_stopHealthCheck);
    mHealthCheckKeepAliveControl.stopHealthCheck();
    return Void();
}

Return<void> EpmDaemon::startDiagRead()
{
    MLOGI(LogId::EpmDaemon_startDiagRead);
    mReadDiagnosisInformationController.start();
    return Void();
}

Return<void> EpmDaemon::stopDiagRead()
{
    MLOGI(LogId::EpmDaemon_stopDiagRead);
    mReadDiagnosisInformationController.stop();
    return Void();
}

Return<void> EpmDaemon::startAudioStream()
{
    MLOGI(LogId::EpmDaemon_startAudioStream);
    mStartStopCommandSender.sendStart();
    return Void();
}

Return<void> EpmDaemon::stopAudioStream()
{
    MLOGI(LogId::EpmDaemon_stopAudioStream);
    mStartStopCommandSender.sendStop();
    return Void();
}

Return<void> EpmDaemon::startUpdate(const hidl_string& folderPath)
{
    MLOGI(LogId::EpmDaemon_startUpdate, folderPath.c_str());
    mEpmdInternalEventListener.onStartUpdate(folderPath);
    return Void();
}

Return<void> EpmDaemon::continueUpdate()
{
    MLOGI(LogId::EpmDaemon_continueUpdate);
    mEpmdInternalEventListener.onContinueUpdate();
    return Void();
}

Return<void> EpmDaemon::stopUpdate()
{
    MLOGI(LogId::EpmDaemon_stopUpdate);
    mEpmdInternalEventListener.onStopUpdate();
    return Void();
}

Return<void> EpmDaemon::requestVersion()
{
    MLOGI(LogId::EpmDaemon_requestVersion);
    mGetVersionHandler.requestVersion();
    return Void();
}

Return<void> EpmDaemon::usbConnectionTimeout()
{
    MLOGI(LogId::EpmDaemon_usbConnectionTimeout);
    mEpmdInternalEventListener.onUsbConnectionTimeout();
    return Void();
}

void EpmDaemon::serviceDied(uint64_t, const android::wp<::android::hidl::base::V1_0::IBase>&)
{
    MLOGW(LogId::EpmDaemon_callbackDied);
    mAvtpReceiver.stop();
    mResultCallbackHolder.setCallback(nullptr);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
