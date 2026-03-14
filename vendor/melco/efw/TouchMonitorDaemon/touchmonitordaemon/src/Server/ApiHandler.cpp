/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ApiHandler.h"

#include "IFsMonitor.h"
#include "IInputEventMonitor.h"

#include "TmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

ApiHandler::ApiHandler(IInputEventMonitor& inputEventMonitor, IFsMonitor& fsMonitor)
    : mInputEventMonitor{inputEventMonitor}
    , mFsMonitor{fsMonitor}
{
}

void ApiHandler::start()
{
    if (!mStarted) {
        mInputEventMonitor.start();
        mFsMonitor.start();
        mStarted = true;
    }
    else {
        MLOGW(FuncId::TMD_ID, LogId::ApiHandler_doubleStart);
    }
}

void ApiHandler::stop()
{
    // no need to do any check here, double stop is completely safe
    mFsMonitor.stop();
    mInputEventMonitor.stop();
    mStarted = false;
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
