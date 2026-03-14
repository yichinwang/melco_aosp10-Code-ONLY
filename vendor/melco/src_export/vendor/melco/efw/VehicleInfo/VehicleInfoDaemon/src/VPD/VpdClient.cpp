/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VpdClient.h"
#include "ClientCreator.h"

#include "VehicleInfoDaemonLog.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

inline const char* EVpdStateToString(vpdcommon::EVpdState v)
{
    using vpdcommon::EVpdState;

    switch (v) {
    case EVpdState::APP_START_NA:
        return "APP_START_NA";
    case EVpdState::APP_START_COLDBOOT:
        return "APP_START_COLDBOOT";
    case EVpdState::APP_STOP:
        return "APP_STOP";
    case EVpdState::APP_RESUME:
        return "APP_RESUME";
    case EVpdState::APP_RESTART:
        return "APP_RESTART";
    }

    return "UNKNOWN_STATE";
}

VpdClient::VpdClient(vpdlib::INativeClient* nativeClient)
    : mLastVpdState(vpdcommon::EVpdState::APP_START_NA)
{
    if (nativeClient) {
        mpNativeClient.reset(nativeClient);
        mpNativeClient->subscribe(this);
    }
    else {
        MLOGW(LogFuncId::VID, LogId::VpdClient_Cannot_create_Native_Client);
    }
}

VpdClient::~VpdClient()
{
    if (mpNativeClient) {
        mpNativeClient->unsubscribe();
    }
    else {
        MLOGW(LogFuncId::VID, LogId::VpdClient_Dtor_Cannot_unsubscribe);
    }
}

void VpdClient::subscribe(IVehiclePowerStateListener* listener)
{
    MLOGI(LogFuncId::VID, LogId::VpdClient_Listener_Subscribed);
    mVpStateListeners.push_back(listener);

    notifyListener(listener);
}

void VpdClient::unsubscribe(IVehiclePowerStateListener* listener)
{
    if (mVpStateListeners.size() > 0) {
        std::vector<IVehiclePowerStateListener*>::iterator i;
        i = std::remove(mVpStateListeners.begin(), mVpStateListeners.end(), listener);
        mVpStateListeners.erase(i, mVpStateListeners.end());
    }
    else {
        MLOGW(LogFuncId::VID, LogId::VpdClient_unsubscribe);
    }
}

void VpdClient::stopProcessingComplete()
{
    if (mpNativeClient) {
        mpNativeClient->stopProcessingComplete();
    }
    else {
        MLOGW(LogFuncId::VID, LogId::VpdClient_Cannot_stopProcessingComplete);
    }
}

void VpdClient::onSystemStateChange(vpdcommon::EVpdState state)
{
    MLOGI(LogFuncId::VID, LogId::VpdClient_New_State_Received,
          std::string{std::string{EVpdStateToString(mLastVpdState)} + ", new state " +
                      EVpdStateToString(state)}
              .c_str());
    mLastVpdState = state;

    if (mVpStateListeners.size() > 0) {
        for (auto listener : mVpStateListeners) {
            notifyListener(listener);
        }
    }
    else {
        MLOGW(LogFuncId::VID, LogId::VpdClient_List_of_listeners_is_empty);
    }
}

void VpdClient::notifyListener(IVehiclePowerStateListener* inListener)
{
    switch (mLastVpdState) {
    case vpdcommon::EVpdState::APP_START_NA:
        inListener->onAppStartNa();
        MLOGI(LogFuncId::VID, LogId::VpdClient_StartNA_sent);
        break;
    case vpdcommon::EVpdState::APP_START_COLDBOOT:
        inListener->onAppStartColdboot();
        MLOGI(LogFuncId::VID, LogId::VpdClient_StartColdboot_sent);
        break;
    case vpdcommon::EVpdState::APP_STOP:
        inListener->onAppStop();
        MLOGI(LogFuncId::VID, LogId::VpdClient_Stop_sent);
        break;
    case vpdcommon::EVpdState::APP_RESUME:
        inListener->onAppResume();
        MLOGI(LogFuncId::VID, LogId::VpdClient_Resume_sent);
        break;
    case vpdcommon::EVpdState::APP_RESTART:
        inListener->onAppRestart();
        MLOGI(LogFuncId::VID, LogId::VpdClient_Restart_sent);
        break;
    default:
        MLOGW(LogFuncId::VID, LogId::VpdClient_Unknown_EVpdState_received);
        break;
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
