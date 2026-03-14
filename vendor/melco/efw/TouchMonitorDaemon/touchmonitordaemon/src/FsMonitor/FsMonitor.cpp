/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FsMonitor.h"

#include "IInotifyControl.h"
#include "IPollController.h"

#include "TmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

FsMonitor::FsMonitor(const std::string& path,
                     IInotifyControl& inotifyControl,
                     IPollController& pollController)
    : mPath{path}
    , mInotifyControl{inotifyControl}
    , mPollController{pollController}
{
}

void FsMonitor::start()
{
    mFd = mInotifyControl.init(mPath);
    if (mFd > 0) {
        mPollController.addFd(mFd);
        mPollController.start();
    }
}

void FsMonitor::stop()
{
    mPollController.stop();
    mInotifyControl.terminate(mFd);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
