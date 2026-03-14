/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDSGateway/GatewayMsgScheduler.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>

using std::chrono_literals::operator""ms;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

GatewayMsgScheduler::GatewayMsgScheduler(ILvdsFacade& lvdsFacade)
    : mLvdsFacade{lvdsFacade}
    , mIntervals{{10ms, ELvdsMsgIds::ShutDownNotification},
                 {10ms, ELvdsMsgIds::VehicleUpdate2},
                 {10ms, ELvdsMsgIds::SystemStatus},
                 {10ms, ELvdsMsgIds::GridZoomRequest},
                 {10ms, ELvdsMsgIds::VehicleUpdate1},
                 {10ms, ELvdsMsgIds::ShutDownNotification},
                 {40ms, ELvdsMsgIds::VehicleUpdate2}}
    , mCurrent{mIntervals.begin()}
    , mIsLoopRunning{false}
    , mTerminateMainThread{false}
{
    mThread = std::thread{&GatewayMsgScheduler::mainThread, this};
}

void GatewayMsgScheduler::mainThread()
{
    ELvdsMsgIds msgId = ELvdsMsgIds::ShutDownNotification;
    std::chrono::microseconds delay = 10ms;
    while (!mTerminateMainThread) {
        {
            std::unique_lock<std::mutex> lock(mMutex);
            mCv.wait(lock, [&] { return mIsLoopRunning || mTerminateMainThread; });
            if (mIsLoopRunning) {
                delay = mCurrent->first;
                msgId = mCurrent->second;
                mCurrent++;
                if (mCurrent == mIntervals.end()) {
                    mCurrent = mIntervals.begin();
                }
            }
        }
        if (mIsLoopRunning) {
            mLvdsFacade.sendMsg(msgId);
            std::this_thread::sleep_for(delay);
        }
    }
}

void GatewayMsgScheduler::startLoop()
{
    MLOGD(LogFuncId::NRVC, LogId::GatewayMsgScheduler_startLoop);
    {
        std::lock_guard<std::mutex> lock(mMutex);
        mCurrent = mIntervals.begin();
    }
    mIsLoopRunning = true;
    mCv.notify_all();
}

void GatewayMsgScheduler::stopLoop()
{
    MLOGD(LogFuncId::NRVC, LogId::GatewayMsgScheduler_stopLoop);
    mIsLoopRunning = false;
    mCv.notify_all();
}

bool GatewayMsgScheduler::isLoopRunning() const { return mIsLoopRunning; }

GatewayMsgScheduler::~GatewayMsgScheduler()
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
