/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "com/mitsubishielectric/ahu/normalrvc/ITouchEventManager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {
int ITouchEventManager::onTouchCounter = 0;
static const android::binder::Status status;

android::binder::Status ITouchEventManager::convertToCameraCoords(const Point& screenCoords,
                                                                  Point* _aidl_return)
{
    (void)screenCoords;
    (void)_aidl_return;
    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
