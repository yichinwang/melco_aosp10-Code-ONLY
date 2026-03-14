/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMCameraConfigList.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

int EMCameraConfigList::getSize() const { return static_cast<int>(mCameraConfigs.size()); }

std::weak_ptr<ICameraConfig> EMCameraConfigList::getItem(int index)
{
    if (index < 0 || index >= static_cast<int>(mCameraConfigs.size())) {
        return {};
    }

    return mCameraConfigs[index];
}

void EMCameraConfigList::addItem(const std::shared_ptr<ICameraConfig>& config)
{
    mCameraConfigs.push_back(config);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
