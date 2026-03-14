/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcpuInfoController.h"

#include "SysfsNode.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

VcpuInfoController::VcpuInfoController(IEventReceiver& eventReceiver,
                                       std::shared_ptr<ISysfsNode> shiftPositionNode,
                                       std::shared_ptr<ISysfsNode> userStatusNode,
                                       ISysfsNodeValueChecker& sysfsNodeValueChecker)
    : mShiftPositionNode{shiftPositionNode}
    , mUserStatusNode{userStatusNode}
    , mShiftPositionHandler{eventReceiver}
    , mUserStatusHandler{eventReceiver}
    , mSysFsNodeValueChecker{sysfsNodeValueChecker}
{
}

void VcpuInfoController::stopPollingVcpuNodes()
{
    mSysFsNodeValueChecker.unsubscribe(mUserStatusHandler);
    mSysFsNodeValueChecker.unsubscribe(mShiftPositionHandler);
}

void VcpuInfoController::start()
{
    mSysFsNodeValueChecker.subscribe(mShiftPositionNode, mShiftPositionHandler);
    mSysFsNodeValueChecker.subscribe(mUserStatusNode, mUserStatusHandler);

    mSysFsNodeValueChecker.start();
}

void VcpuInfoController::stop() { mSysFsNodeValueChecker.stop(); }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
