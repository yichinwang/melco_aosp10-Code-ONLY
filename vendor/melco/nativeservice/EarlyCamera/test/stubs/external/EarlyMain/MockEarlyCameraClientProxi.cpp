/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIEarlyCameraClient.h"
#include <qcarcam.h>

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

static std::weak_ptr<MockIEarlyCameraClient> gsEarlyCameraClient;

std::shared_ptr<MockIEarlyCameraClient> getMockEarlyCameraClient()
{
    auto mockPtr{gsEarlyCameraClient.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<MockIEarlyCameraClient>();
        gsEarlyCameraClient = mockPtr;
    }
    return mockPtr;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
