/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NodeValueChangeListener.h"
#include "iostream"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

NodeValueChangeListener::NodeValueChangeListener(std::function<void(bool)> func)
    : mNodeValueUpdatedFunc{func}
{
}

void NodeValueChangeListener::onValueChanged(const std::string& value)
{
    if (value != mCurrentValue) {
        mCurrentValue = value;
        mNodeValueUpdatedFunc(true);
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
