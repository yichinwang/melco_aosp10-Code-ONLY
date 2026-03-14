/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DtcManagerUtility.h"
#include "DiagDaemonLog.h"
#include "DtcManager.h"
#include <iostream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

using namespace com::mitsubishielectric::ahu::common;

const std::string CSVRow::m_stubString = std::string("");

DtcData& DtcData::getInstance()
{
    static DtcData mInstance;
    return mInstance;
}

DtcData::DtcData()
    : mTouchScreenLocketEventHandler(TouchScreenLockedName)
    , mUsbMediaHubOpenCircuitEventHandler(UsbMediaHubOpenCircuitName)
    , mUsbMediaHubOverCurrentEventHandler(UsbMediaHubOverCurrentName)
    , mStartupSplashCopyEventHandler(StartupSplashCopyName)
    , mDcsdTouchscreenLockEventHandler(DCSDTouchscreenName)
    , mDcsdOpenCircuitEventHandler(DCSDOpenCircuitName)
    , mDisableNotification(true)
    , mCpuCommClient(std::function<std::unique_ptr<cpucom::ICpuCom>()>(cpucom::ICpuCom::create))
{
    mDtcTable = {{
                     /*.mId =*/DTC_TOUCH_SCREEN_LOCKED_ID,
                     /*.mTroubleCode =*/DTC_TOUCH_SCREEN_LOCKED,
                     /*.mStatus =*/STATUS_NOT_TESTED,
                     /*.mName =*/TouchScreenLockedName,
                 },

                 {
                     /*.mId =*/DTC_USB_MEDIA_HUB_OPEN_CIRCUIT_ID,
                     /*.mTroubleCode =*/DTC_USB_MEDIA_HUB_OPEN_CIRCUIT,
                     /*.mStatus =*/STATUS_NOT_TESTED,
                     /*.mName =*/UsbMediaHubOpenCircuitName,
                 },

                 {
                     /*.mId =*/DTC_USB_MEDIA_HUB_OVER_CURRENT_ID,
                     /*.mTroubleCode =*/DTC_USB_MEDIA_HUB_OVER_CURRENT,
                     /*.mStatus =*/STATUS_NOT_TESTED,
                     /*.mName =*/UsbMediaHubOverCurrentName,
                 },

                 {
                     /*.mId =*/DTC_DCSD_TOUCH_SCREEN_LOCKED_ID,
                     /*.mTroubleCode =*/DTC_TOUCH_SCREEN_LOCKED,
                     /*.mStatus =*/STATUS_NOT_TESTED,
                     /*.mName =*/DCSDTouchscreenName,
                 },

                 {
                     /*.mId =*/DTC_DCSD_OPEN_CIRCUIT_ID,
                     /*.mTroubleCode =*/DTC_DCSD_OPEN_CIRCUIT,
                     /*.mStatus =*/STATUS_NOT_TESTED,
                     /*.mName =*/DCSDOpenCircuitName,
                 }};
}

DtcManagerUtility::DtcManagerUtility()
{
    registerObserver(TouchScreenLockedName, std::bind(&DtcManagerUtility::touchScreenLockedHandler,
                                                      this, std::placeholders::_1));
    registerObserver(
        UsbMediaHubOpenCircuitName,
        std::bind(&DtcManagerUtility::usbMediaHubOpenCircuitHandler, this, std::placeholders::_1));
    registerObserver(
        UsbMediaHubOverCurrentName,
        std::bind(&DtcManagerUtility::usbMediaHubOverCurrentHandler, this, std::placeholders::_1));
    registerObserver(CopyStartupName, std::bind(&DtcManagerUtility::copyStartupHandler, this,
                                                std::placeholders::_1));
    registerObserver(CopySplashName,
                     std::bind(&DtcManagerUtility::copySplashHandler, this, std::placeholders::_1));
    registerObserver(DCSDTouchscreenName,
                     std::bind(&DtcManagerUtility::dcsdTouchscreenLockEventHandler, this,
                               std::placeholders::_1));
    registerObserver(DCSDOpenCircuitName, std::bind(&DtcManagerUtility::dcsdOpenCircuitEventHandler,
                                                    this, std::placeholders::_1));
}

void DtcManagerUtility::checkStates()
{
    MLOGD(common::diag_daemon, DtcManager_checkStates);
    if (DtcData::getInstance().mDtcTable[DTC_TOUCH_SCREEN_LOCKED_ID].mStatus == STATUS_NOT_TESTED) {
        DtcData::getInstance().mDtcTable[DTC_TOUCH_SCREEN_LOCKED_ID].mStatus =
            DtcData::getInstance().mTouchScreenLocketEventHandler.getCurrentState() ==
                    TouchScreenLockedEvent::TS_LOCKED
                ? STATUS_FAULT_OCCURRED
                : STATUS_SUCCEEDED;
    }

    if (DtcData::getInstance().mDtcTable[DTC_USB_MEDIA_HUB_OPEN_CIRCUIT_ID].mStatus ==
        STATUS_NOT_TESTED) {
        DtcData::getInstance().mDtcTable[DTC_USB_MEDIA_HUB_OPEN_CIRCUIT_ID].mStatus =
            DtcData::getInstance().mUsbMediaHubOpenCircuitEventHandler.getCurrentState() ==
                    UsbMediaHubOpenCircuitEvent::USB_MEDIA_HUB_ABSENT
                ? STATUS_FAULT_OCCURRED
                : STATUS_SUCCEEDED;
    }

    if (DtcData::getInstance().mDtcTable[DTC_USB_MEDIA_HUB_OVER_CURRENT_ID].mStatus ==
        STATUS_NOT_TESTED) {
        DtcData::getInstance().mDtcTable[DTC_USB_MEDIA_HUB_OVER_CURRENT_ID].mStatus =
            DtcData::getInstance().mUsbMediaHubOverCurrentEventHandler.getCurrentState() ==
                    UsbMediaHubOverCurrentEvent::USB_MEDIA_HUB_CURRENT_OVER
                ? STATUS_FAULT_OCCURRED
                : STATUS_SUCCEEDED;
    }

    if (DtcData::getInstance().mDtcTable[DTC_DCSD_TOUCH_SCREEN_LOCKED_ID].mStatus ==
        STATUS_NOT_TESTED) {
        DtcData::getInstance().mDtcTable[DTC_DCSD_TOUCH_SCREEN_LOCKED_ID].mStatus =
            DtcData::getInstance().mDcsdTouchscreenLockEventHandler.getCurrentState() ==
                    DCSDTouchscreenLockEvent::DCSD_SCREEN_LOCKED
                ? STATUS_FAULT_OCCURRED
                : STATUS_SUCCEEDED;
    }

    if (DtcData::getInstance().mDtcTable[DTC_DCSD_OPEN_CIRCUIT_ID].mStatus == STATUS_NOT_TESTED) {
        DtcData::getInstance().mDtcTable[DTC_DCSD_OPEN_CIRCUIT_ID].mStatus =
            DtcData::getInstance().mDcsdOpenCircuitEventHandler.getCurrentState() ==
                    DCSDOpenCircuitEvent::DCSD_CURRENT_OPEN
                ? STATUS_FAULT_OCCURRED
                : STATUS_SUCCEEDED;
    }
}

void DtcManagerUtility::sendNotifications()
{
    for (int i = DTC_TOUCH_SCREEN_LOCKED_ID; i < DTC_ID_AMOUNT; i++) {
        DtcData::getInstance().mCpuCommClient.sendNotification(
            DtcData::getInstance().mDtcTable[i].mTroubleCode,
            DtcData::getInstance().mDtcTable[i].mStatus);
    }
}

void DtcManagerUtility::getEvent(const std::vector<uint8_t>& data)
{
    if (data.size() != 4) {
        MLOGE(common::diag_daemon, DtcManager_GetDtcEvent_WrongParams);
        return;
    }
    int troubleCode = ((data[0] << 16) | (data[1] << 8) | (data[2]));
    int type = data[3];

    if (type == GET_ONE_EVENT) {
        MLOGI(common::diag_daemon, DtcManager_GetOneDtcEvent_Called, troubleCode);

        for (int i = DTC_TOUCH_SCREEN_LOCKED_ID; i < DTC_ID_AMOUNT; i++) {
            if (troubleCode == DtcData::getInstance().mDtcTable[i].mTroubleCode) {
                DtcData::getInstance().mCpuCommClient.sendNotification(
                    DtcData::getInstance().mDtcTable[i].mTroubleCode,
                    DtcData::getInstance().mDtcTable[i].mStatus);
                break;
            }
        }
    }
    else if (type == GET_ALL_EVENTS) {
        MLOGI(common::diag_daemon, DtcManager_GetAllDtcEvents_Called);
        sendNotifications();
    }
    else {
        MLOGW(common::diag_daemon, DtcManager_GetDtcEvent_WrongParams);
    }
}

void DtcManagerUtility::disableNotification(const std::vector<uint8_t>& data)
{
    if (data.size() != 1) {
        MLOGE(common::diag_daemon, DtcManager_DisableNotification_WrongParams);
        return;
    }
    MLOGI(common::diag_daemon, DtcManager_DisableNotification_Called, data[0]);

    if (data[0] == 1) {
        DtcData::getInstance().mDisableNotification = true;
    }
    else if (data[0] == 0) {
        DtcData::getInstance().mDisableNotification = false;
        checkStates();
        sendNotifications();
    }
}

void DtcManagerUtility::copyStartupHandler(int status)
{
    if (status == 0) {
        DtcData::getInstance().mStartupSplashCopyEventHandler.notifyOK();
    }
    else {
        DtcData::getInstance().mStartupSplashCopyEventHandler.notifyFAIL();
    }
}

void DtcManagerUtility::copySplashHandler(int status)
{
    if (status == 0) {
        DtcData::getInstance().mStartupSplashCopyEventHandler.notifyOK();
    }
    else {
        DtcData::getInstance().mStartupSplashCopyEventHandler.notifyFAIL();
    }
}

void DtcManagerUtility::touchScreenLockedHandler(int status)
{
    MLOGD(common::diag_daemon, Handler_TouchScreenLocked, status);
    if (!DtcData::getInstance().mDisableNotification) {
        DtcData::getInstance().mCpuCommClient.sendNotification(DTC_TOUCH_SCREEN_LOCKED,
                                                               static_cast<DtcStatus_t>(status));
    }
    else {
        MLOGI(common::diag_daemon, DtcManager_NotificationIsDisabled);
    }
    DtcData::getInstance().mDtcTable[DTC_TOUCH_SCREEN_LOCKED_ID].mStatus =
        static_cast<DtcStatus_t>(status);
}

void DtcManagerUtility::usbMediaHubOpenCircuitHandler(int status)
{
    MLOGD(common::diag_daemon, Handler_UsbMediaHubOpenCircuit, status);

    if (!DtcData::getInstance().mDisableNotification) {
        DtcData::getInstance().mCpuCommClient.sendNotification(DTC_USB_MEDIA_HUB_OPEN_CIRCUIT,
                                                               static_cast<DtcStatus_t>(status));
    }
    else {
        MLOGI(common::diag_daemon, DtcManager_NotificationIsDisabled);
    }
    DtcData::getInstance().mDtcTable[DTC_USB_MEDIA_HUB_OPEN_CIRCUIT_ID].mStatus =
        static_cast<DtcStatus_t>(status);
}

void DtcManagerUtility::usbMediaHubOverCurrentHandler(int status)
{
    MLOGD(common::diag_daemon, Handler_UsbMediaHubOverCurrent, status);

    if (!DtcData::getInstance().mDisableNotification) {
        DtcData::getInstance().mCpuCommClient.sendNotification(DTC_USB_MEDIA_HUB_OVER_CURRENT,
                                                               static_cast<DtcStatus_t>(status));
    }
    else {
        MLOGI(common::diag_daemon, DtcManager_NotificationIsDisabled);
    }
    DtcData::getInstance().mDtcTable[DTC_USB_MEDIA_HUB_OVER_CURRENT_ID].mStatus =
        static_cast<DtcStatus_t>(status);
}

void DtcManagerUtility::dcsdTouchscreenLockEventHandler(int status)
{
    MLOGI(common::diag_daemon, Handler_DCSD, status);

    if (!DtcData::getInstance().mDisableNotification) {
        DtcData::getInstance().mCpuCommClient.sendNotification(DTC_TOUCH_SCREEN_LOCKED,
                                                               static_cast<DtcStatus_t>(status));
    }
    else {
        MLOGI(common::diag_daemon, DtcManager_NotificationIsDisabled);
    }
    DtcData::getInstance().mDtcTable[DTC_DCSD_TOUCH_SCREEN_LOCKED_ID].mStatus =
        static_cast<DtcStatus_t>(status);
}

void DtcManagerUtility::dcsdOpenCircuitEventHandler(int status)
{
    MLOGD(common::diag_daemon, Handler_DCSD, status);

    if (!DtcData::getInstance().mDisableNotification) {
        DtcData::getInstance().mCpuCommClient.sendNotification(DTC_DCSD_OPEN_CIRCUIT,
                                                               static_cast<DtcStatus_t>(status));
    }
    else {
        MLOGI(common::diag_daemon, DtcManager_NotificationIsDisabled);
    }
    DtcData::getInstance().mDtcTable[DTC_DCSD_OPEN_CIRCUIT_ID].mStatus =
        static_cast<DtcStatus_t>(status);
}

void DtcManagerUtility::initialize()
{
    std::map<std::string, std::function<void(const std::vector<uint8_t>&)>> cpuCommHandlers;
    cpuCommHandlers.insert(std::make_pair(
        VCpuClearStatusName, std::bind(&DtcManagerUtility::getEvent, this, std::placeholders::_1)));
    cpuCommHandlers.insert(
        std::make_pair(VCpuSetGeneralEnableName, std::bind(&DtcManagerUtility::disableNotification,
                                                           this, std::placeholders::_1)));
    DtcData::getInstance().mCommandListener = CommandListener(cpuCommHandlers);
    const CommandListener& listener = DtcData::getInstance().mCommandListener;
    DtcData::getInstance().mCpuCommClient.setCommandListener(listener);
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
