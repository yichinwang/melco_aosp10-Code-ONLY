/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HealthCheckKeepAliveControl.h"
#include "GetStatusRequestSender.h"
#include "IPeriodicTaskExecutor.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using common::IPeriodicTaskExecutor;

HealthCheckKeepAliveControl::HealthCheckKeepAliveControl(
    IGetStatusRequestSender& sender,
    IPeriodicTaskExecutor& periodicTaskExecutor)
    : mGetStatusRequestSender{sender}
    , mPeriodicTaskExecutor{periodicTaskExecutor}
{
}

HealthCheckKeepAliveControl::~HealthCheckKeepAliveControl() { mPeriodicTaskExecutor.stop(); }

void HealthCheckKeepAliveControl::startHealthCheck()
{
    using namespace std::chrono_literals;

    constexpr auto SLEEP_TIME = 1000ms;

    mRunning = true;
    mPeriodicTaskExecutor.submitWithFixedDelay(
        [this] { mGetStatusRequestSender.sendGetStatusRequest(mGetStatusResponseListener); },
        std::bind(&HealthCheckKeepAliveControl::running, this), SLEEP_TIME);
    MLOGI(LogId::HealthCheckKeepAliveControl_startHealthCheckThreadStarted);
}

void HealthCheckKeepAliveControl::stopHealthCheck()
{
    MLOGI(LogId::HealthCheckKeepAliveControl_stopHealthCheck);
    mRunning = false;
    mPeriodicTaskExecutor.stop();
}

bool HealthCheckKeepAliveControl::running() { return mRunning; }

void HealthCheckKeepAliveControl::setStatusResponseLister(
    std::shared_ptr<IGetStatusResponseListener> listener)
{
    mGetStatusResponseListener = listener;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
