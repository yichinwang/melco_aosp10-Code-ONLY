/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadDataImmediateClose.h"

#include "FdrFsmContext.h"
#include "MockEndpointFileService.h"
#include "MockFdrStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class ReadDataImmediateCloseTest : public Test {
public:
    ReadDataImmediateCloseTest()
        : mReadDataImmediateClose{mMockFdrStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockFdrStateMachine, getContext()).WillByDefault(ReturnRef(mFdrFsmContext));

        mFdrFsmContext.setCurrentHandle(handle);
    }

protected:
    static constexpr uint16_t handle = 0xAA;

    NiceMock<MockFdrStateMachine> mMockFdrStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    FdrFsmContext mFdrFsmContext;

    ReadDataImmediateClose mReadDataImmediateClose;
};

TEST_F(ReadDataImmediateCloseTest, getName)
{
    EXPECT_EQ(mReadDataImmediateClose.getName(), "ReadDataImmediateClose");
}

TEST_F(ReadDataImmediateCloseTest, onRead)
{
    EXPECT_CALL(mMockEndpointFileService, close(handle)).Times(1);

    mReadDataImmediateClose.onRead(handle, EFileOperationStatus::OK, {});
}

TEST_F(ReadDataImmediateCloseTest, onTimeout)
{
    EXPECT_CALL(mMockEndpointFileService, close(handle)).Times(1);

    mReadDataImmediateClose.onTimeout(handle);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
