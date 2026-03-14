/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDSSchedulerController.h"

#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

LVDSSchedulerController::LVDSSchedulerController(ILVDSMsgScheduler& lvdsMsgScheduler,
                                                 ILVDSMsgScheduler& firmwareMsgScheduler,
                                                 ILvdsFacade& lvdsFacade)
    : mLvdsMsgScheduler{lvdsMsgScheduler}
    , mFirmwareMsgScheduler{firmwareMsgScheduler}
    , mLvdsFacade{lvdsFacade}
    , mRestoreGateway{false}
    , mIsVideoMissing{false}
{
}

void LVDSSchedulerController::onFirmwareLoopStateChanged(bool isNeedToStart)
{
    std::lock_guard<std::mutex> lock{mMutex};

    do {
        // FirmwareLoop should not stop even if Video Missing.
        // "mResendMsgCounter" at FirmwareResponseMsg::process() will stop FirmwareLoop.
        if (isNeedToStart && mFirmwareMsgScheduler.isLoopRunning()) {
            MLOGD(
                LogFuncId::NRVC,
                LogId::LVDSSchedulerController_onFirmwareLoopStateChanged_updateLoopAlreadyRunning);
            break;
        }

        if (isNeedToStart && !mFirmwareMsgScheduler.isLoopRunning()) {
            MLOGD(LogFuncId::NRVC,
                  LogId::LVDSSchedulerController_onFirmwareLoopStateChanged_startUpdateLoop);
            mRestoreGateway = true;

            if (mLvdsMsgScheduler.isLoopRunning()) {
                mLvdsMsgScheduler.stopLoop();
            }

            mFirmwareMsgScheduler.startLoop();
            break;
        }

        if (isNeedToStart && !mLvdsMsgScheduler.isLoopRunning()) {
            MLOGD(
                LogFuncId::NRVC,
                LogId::
                    LVDSSchedulerController_onFirmwareLoopStateChanged_lvdsCommunicationNotStarted);
            break;
        }

        if (!isNeedToStart) {
            MLOGD(LogFuncId::NRVC,
                  LogId::LVDSSchedulerController_onFirmwareLoopStateChanged_stopUpdateLoop);
            if (mFirmwareMsgScheduler.isLoopRunning()) {
                mFirmwareMsgScheduler.stopLoop();
            }

            if (mRestoreGateway) {
                mRestoreGateway = false;
                mLvdsMsgScheduler.startLoop();
            }
        }
    } while (false);
}

void LVDSSchedulerController::onQCarCamEvent(qcarcam_event_t eventId, unsigned payload)
{
    if (eventId == QCARCAM_EVENT_INPUT_SIGNAL) {
        MLOGD(LogFuncId::NRVC, LogId::LVDSSchedulerController_onQCarCamEvent,
              static_cast<uint32_t>(payload));

        bool isVideoMissing = false;

        switch (payload) {
        case QCARCAM_INPUT_SIGNAL_VALID:
            isVideoMissing = false;
            break;
        case QCARCAM_INPUT_SIGNAL_LOST:
            isVideoMissing = true;
            break;
        default:
            // keep current
            break;
        }

        std::lock_guard<std::mutex> lock{mMutex};

        if (mIsVideoMissing != isVideoMissing) {
            mIsVideoMissing = isVideoMissing;
            if (mIsVideoMissing) {
                processVideoMissing();
            }
            else {
                processVideoRestore();
            }
        }
    }
}

void LVDSSchedulerController::onCameraStateChanged(ECameraState state)
{
    do {
        if (state != ECameraState::Opened && state != ECameraState::Closed) {
            break;
        }

        std::lock_guard<std::mutex> lock{mMutex};
        if (mIsVideoMissing) {
            MLOGD(LogFuncId::NRVC,
                  LogId::LVDSSchedulerController_onCameraStateChanged_videoMissing);
            break;
        }

        if (ECameraState::Closed == state && mLvdsMsgScheduler.isLoopRunning()) {
            MLOGD(LogFuncId::NRVC, LogId::LVDSSchedulerController_onCameraStateChanged_stopGateway);
            mLvdsMsgScheduler.stopLoop();
            mLvdsFacade.setShutDown(true);
            mLvdsFacade.sendMsg(ELvdsMsgIds::VehicleUpdate1);
            using std::chrono_literals::operator""ms;
            std::this_thread::sleep_for(10ms);
            mLvdsFacade.sendMsg(ELvdsMsgIds::ShutDownNotification);
            break;
        }

        if (ECameraState::Opened == state && !mLvdsMsgScheduler.isLoopRunning()) {
            MLOGD(LogFuncId::NRVC,
                  LogId::LVDSSchedulerController_onCameraStateChanged_startGateway);
            mLvdsFacade.setShutDown(false);
            mLvdsMsgScheduler.startLoop();
            mRestoreGateway = false;
        }
    } while (false);
}

void LVDSSchedulerController::processVideoMissing()
{
    if (mLvdsMsgScheduler.isLoopRunning()) {
        MLOGD(LogFuncId::NRVC,
              LogId::LVDSSchedulerController_processVideoMissing_videoMissingStopGatewayLoop);
        mRestoreGateway = true;
        mLvdsMsgScheduler.stopLoop();
    }
}

void LVDSSchedulerController::processVideoRestore()
{
    do {
        if (mFirmwareMsgScheduler.isLoopRunning()) {
            MLOGD(LogFuncId::NRVC,
                  LogId::LVDSSchedulerController_processVideoRestore_updateLoopRunning);
            break;
        }

        if (!mRestoreGateway) {
            MLOGD(LogFuncId::NRVC,
                  LogId::LVDSSchedulerController_processVideoRestore_noNeedToRunLoop);
            break;
        }

        if (mLvdsMsgScheduler.isLoopRunning()) {
            MLOGD(LogFuncId::NRVC,
                  LogId::LVDSSchedulerController_processVideoRestore_gatewayLoopRunning);
            break;
        }

        MLOGD(LogFuncId::NRVC,
              LogId::LVDSSchedulerController_processVideoRestore_videoRestoreStartGatewayLoop);

        mRestoreGateway = false;
        mLvdsMsgScheduler.startLoop();
    } while (false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
