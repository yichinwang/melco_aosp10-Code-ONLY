/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirmwareUpdateMsgScheduler.h"
#include "IFirmwareMsg.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>

using std::chrono_literals::operator""ms;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

FirmwareUpdateMsgScheduler::FirmwareUpdateMsgScheduler(IFirmwareMsgHolder& firmwareMsgHolder)
    : mFirmwareMsgHolder{firmwareMsgHolder}
    , mIsLoopRunning{false}
    , mTerminateMainThread{false}
{
    mThread = std::thread{&FirmwareUpdateMsgScheduler::mainThread, this};
}

void FirmwareUpdateMsgScheduler::mainThread()
{
    while (!mTerminateMainThread) {
        bool loopIsRunning = false;
        {
            std::unique_lock<std::mutex> lock(mMutex);
            mCv.wait(lock, [&] { return mIsLoopRunning || mTerminateMainThread; });
            loopIsRunning = mIsLoopRunning.load();
        }
        if (loopIsRunning) {
            std::unique_ptr<IFirmwareMsg> currentMsg = mFirmwareMsgHolder.getMessage();
            if (currentMsg) {
                std::this_thread::sleep_for(currentMsg->getInterval());
                currentMsg->process();
            }
        }
    }
}

void FirmwareUpdateMsgScheduler::startLoop()
{
    MLOGD(LogFuncId::NRVC, LogId::FirmwareUpdateMsgScheduler_startLoop);
    mIsLoopRunning = true;
    mCv.notify_all();
}
void FirmwareUpdateMsgScheduler::stopLoop()
{
    MLOGD(LogFuncId::NRVC, LogId::FirmwareUpdateMsgScheduler_stopLoop);
    mIsLoopRunning = false;
    mCv.notify_all();
}

bool FirmwareUpdateMsgScheduler::isLoopRunning() const { return mIsLoopRunning; }

FirmwareUpdateMsgScheduler::~FirmwareUpdateMsgScheduler()
{
    mIsLoopRunning = false;
    mTerminateMainThread = true;
    mCv.notify_all();
    mThread.join();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
