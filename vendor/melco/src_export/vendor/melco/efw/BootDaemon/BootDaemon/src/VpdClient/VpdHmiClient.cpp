/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VpdHmiClient.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

VpdHmiClient::VpdHmiClient(vpdlib::IBootDaemonCallback& vpdHmiSubscription)
    : mBootDaemonClient{nullptr}
    , mVpdHmiSubscription{vpdHmiSubscription}
{
}

void VpdHmiClient::subscribeToVpd(vpdlib::IBootDaemonClient* client)
{
    mBootDaemonClient = client;
    if (mBootDaemonClient) {
        mBootDaemonClient->subscribeBootdHmiClient(&mVpdHmiSubscription);
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::VpdHmiClient_Cannot_create_Bootd_Client);
    }
}

void VpdHmiClient::handOffResponsibility()
{
    if (mBootDaemonClient) {
        MLOGW(LogFuncId::BOOTD, LogId::VpdHmiClient_handOffResp);
        mBootDaemonClient->handOffResponsibility();
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::VpdHmiClient_handOffResp_Bootd_Client_is_null);
    }
}

void VpdHmiClient::handOffResponsibilityStartupAnimationDisplayed()
{
    if (mBootDaemonClient) {
        MLOGW(LogFuncId::BOOTD, LogId::VpdHmiClient_handOffRespStartupAnim);
        mBootDaemonClient->handOffResponsibilityStartupAnimationDisplayed();
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::VpdHmiClient_handOffRespStartupAnim_Bootd_Client_is_null);
    }
}

void VpdHmiClient::handOffResponsibilityStartupAnimationAndDiDisplayed()
{
    if (mBootDaemonClient) {
        MLOGW(LogFuncId::BOOTD, LogId::VpdHmiClient_handOffRespStartupAnimDiDisplayed);
        mBootDaemonClient->handOffResponsibilityStartupAnimationAndDiDisplayed();
    }
    else {
        MLOGW(LogFuncId::BOOTD,
              LogId::VpdHmiClient_handOffRespStartupAnimDiDisplayed_Bootd_Client_is_null);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
