/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NodeSubscriber.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

NodeSubscriber::NodeSubscriber(std::shared_ptr<ISysfsNode> node, INodeValueChangeListener* listener)
    : mNode{node}
    , mValueChangeListener{listener}
    , mPreviousValue{""}
{
}

void NodeSubscriber::checkNodeValue()
{
    const auto val = mNode->read();

    if (val != mPreviousValue) {
        MLOGI(LogFuncId::BOOTD, LogId::NodeSubscriber_valueChanged,
              (mNode->getPath() + "' changed from '" + mPreviousValue + "' to '" + val).c_str());

        mPreviousValue = val;
        mValueChangeListener->onValueChanged(val);
    }
}

INodeValueChangeListener* NodeSubscriber::getListener() const { return mValueChangeListener; }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
