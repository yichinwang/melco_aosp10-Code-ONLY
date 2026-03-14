/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventMonitor.h"

#include "IDirectoryScanner.h"
#include "IFileControl.h"
#include "IPollController.h"

#include "Const.h"

#include "TmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

static std::string joinPath(const std::string& arg1, const std::string& arg2)
{
    return arg1 + "/" + arg2;
}

InputEventMonitor::InputEventMonitor(IDirectoryScanner& directoryScanner,
                                     IFileControl& fileControl,
                                     IPollController& pollController)
    : mDirectoryScanner{directoryScanner}
    , mFileControl{fileControl}
    , mPollController{pollController}
{
}

void InputEventMonitor::openDevice(const std::string& deviceFilename)
{
    const int fd = mFileControl.open(deviceFilename.c_str(), O_RDONLY);

    if (fd > 0) {
        MLOGI(FuncId::TMD_ID, LogId::InputEventMonitor_deviceOpened, deviceFilename.c_str());
        mPollController.addFd(fd);
        mNameToFd[deviceFilename] = fd;
    }
    else {
        MLOGW(FuncId::TMD_ID, LogId::InputEventMonitor_cantOpenDevice, deviceFilename.c_str());
    }
}

void InputEventMonitor::closeDevice(const std::string& deviceFilename)
{
    if (mNameToFd.count(deviceFilename)) {
        MLOGI(FuncId::TMD_ID, LogId::InputEventMonitor_closingDevice, deviceFilename.c_str());
        const int fd = mNameToFd[deviceFilename];
        mNameToFd.erase(deviceFilename);
        mPollController.removeFd(fd);
        mFileControl.close(fd);
    }
    else {
        MLOGW(FuncId::TMD_ID, LogId::InputEventMonitor_closeDeviceNoDevice, deviceFilename.c_str());
    }
}

void InputEventMonitor::scanDir()
{
    const auto directoryContent = mDirectoryScanner.scanDirectory(INPUT_DEV_DIR);

    for (const auto& entry : directoryContent) {
        openDevice(joinPath(INPUT_DEV_DIR, entry));
    }
}

void InputEventMonitor::start()
{
    scanDir();
    mPollController.start();
}

void InputEventMonitor::stop()
{
    mPollController.stop();

    for (const auto& entry : mNameToFd) {
        mFileControl.close(entry.second);
    }

    mNameToFd.clear();
}

void InputEventMonitor::onFileCreate(const std::string& path)
{
    openDevice(joinPath(INPUT_DEV_DIR, path));
}

void InputEventMonitor::onFileDelete(const std::string& path)
{
    closeDevice(joinPath(INPUT_DEV_DIR, path));
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
