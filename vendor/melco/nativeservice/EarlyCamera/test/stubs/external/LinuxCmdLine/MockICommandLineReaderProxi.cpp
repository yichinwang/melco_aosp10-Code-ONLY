/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockICommandLineReaderProxi.h"

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

std::weak_ptr<MockICommandLineReaderProxi> wpMockICommandLineReaderProxiObject;

std::shared_ptr<MockICommandLineReaderProxi> getMockICommandLineReader()
{
    auto mockPtr = wpMockICommandLineReaderProxiObject.lock();
    if (nullptr == mockPtr) {
        mockPtr = std::make_shared<MockICommandLineReaderProxi>();
        wpMockICommandLineReaderProxiObject = mockPtr;
    }
    return mockPtr;
}

std::shared_ptr<MockICommandLineReaderProxi> getCommandLineMockPtr()
{
    return wpMockICommandLineReaderProxiObject.lock()
               ? wpMockICommandLineReaderProxiObject.lock()
               : std::make_shared<NaggyMock<MockICommandLineReaderProxi>>();
}

using com::mitsubishielectric::ahu::earlycamera::getCommandLineMockPtr;

bool ReadFileToString(const std::string& path,std::string* content)
{
    return getCommandLineMockPtr()->ReadFileToString(path, content);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com