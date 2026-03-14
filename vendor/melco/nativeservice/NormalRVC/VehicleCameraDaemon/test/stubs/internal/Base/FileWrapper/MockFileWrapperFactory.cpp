/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Base/FileWrapper/MockIFileWrapperFactory.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

static std::weak_ptr<MockIFileWrapperFactory> sMockFileWrapperFactory;

std::shared_ptr<MockIFileWrapperFactory> getMockFileWrapperFactory()
{
    auto mockPtr{sMockFileWrapperFactory.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<MockIFileWrapperFactory>();
        sMockFileWrapperFactory = mockPtr;
    }
    return mockPtr;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
