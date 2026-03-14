/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NodeSubscriber.h"

#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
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
        common::EarlyLogI(EARLYMAIN_TAG,
                          "NodeSubscriber: Value of node '%s' changed from '%s' to '%s'.",
                          mNode->getPath().c_str(), mPreviousValue.c_str(), val.c_str());

        mPreviousValue = val;
        mValueChangeListener->onValueChanged(val);
    }
}

INodeValueChangeListener* NodeSubscriber::getListener() const { return mValueChangeListener; }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
