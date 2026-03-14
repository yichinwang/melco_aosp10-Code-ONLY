/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "CpuComClient.h"
#include "CpuComCommands.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CpuComClient::CpuComClient(std::shared_ptr<cpucom::ICpuCom> inCpuCom)
    : mCpuCom(inCpuCom)
    , mCpuComChangeSender{mCpuCom}
    , mVehicleInfoCpuComRequest(mCpuCom)
    , mSelfRebootRequester{mCpuCom}
{
    mCpuCom->setErrorCallback(&mCpuComListener);
    mCpuCom->subscribe(STATE_DATA_RECEIVE_START_RESPONSE, &mCpuComListener);
    mCpuCom->subscribe(SETTING_CHANGE_RESPONSE, &mCpuComListener);
    mCpuComListener.subscribe(STATE_DATA_RECEIVE_START_RESPONSE.first,
                              STATE_DATA_RECEIVE_START_RESPONSE.second,
                              mVehicleInfoResponseReceiver);
    mCpuComListener.subscribe(SETTING_CHANGE_RESPONSE.first, SETTING_CHANGE_RESPONSE.second,
                              mSettingChangeResponseReceiver);
}

IVehicleInfoRequest& CpuComClient::getVehicleInfoCpuComRequest()
{
    return mVehicleInfoCpuComRequest;
}

IVehicleInfoStateSubscription& CpuComClient::getVehicleInfoResponseReceiver()
{
    return mVehicleInfoResponseReceiver;
}

ISettingChangeResponseSubscription& CpuComClient::getSettingChangeResponseReceiver()
{
    return mSettingChangeResponseReceiver;
}

ICpuComChangeSender& CpuComClient::getCpuComChangeSender() { return mCpuComChangeSender; }

ISelfRebootRequester& CpuComClient::getSelfRebootRequester() { return mSelfRebootRequester; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
