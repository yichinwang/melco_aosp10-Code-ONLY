/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMDisplayConfigList.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

int EMDisplayConfigList::getSize() const { return static_cast<int>(mDisplayConfigs.size()); }

std::weak_ptr<IDisplayConfig> EMDisplayConfigList::getItem(int index)
{
    if (index < 0 || index >= static_cast<int>(mDisplayConfigs.size())) {
        return {};
    }

    return mDisplayConfigs[index];
}

void EMDisplayConfigList::addItem(const std::shared_ptr<IDisplayConfig>& config)
{
    mDisplayConfigs.push_back(config);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
