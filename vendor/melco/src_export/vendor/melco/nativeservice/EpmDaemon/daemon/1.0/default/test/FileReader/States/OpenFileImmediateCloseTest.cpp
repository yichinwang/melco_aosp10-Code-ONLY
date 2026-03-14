/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenFileImmediateClose.h"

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
using ::testing::Test;

class OpenFileImmediateCloseTest : public Test {
public:
    OpenFileImmediateCloseTest()
        : mOpenFileImmediateClose{mMockFdrStateMachine, mMockEndpointFileService}
    {
    }

protected:
    static constexpr uint16_t handle = 0xAA;

    NiceMock<MockFdrStateMachine> mMockFdrStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;

    OpenFileImmediateClose mOpenFileImmediateClose;
};

TEST_F(OpenFileImmediateCloseTest, getName)
{
    EXPECT_EQ(mOpenFileImmediateClose.getName(), "OpenFileImmediateClose");
}

TEST_F(OpenFileImmediateCloseTest, onOpen_status_OK)
{
    EXPECT_CALL(mMockEndpointFileService, close(handle)).Times(1);
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::CloseFileImmediateClose)).Times(1);

    mOpenFileImmediateClose.onOpen("", EFileOperationStatus::OK, handle);
}

TEST_F(OpenFileImmediateCloseTest, onOpen_status_ALREADY_OPEN)
{
    EXPECT_CALL(mMockEndpointFileService, close(handle)).Times(1);
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::CloseFileImmediateClose)).Times(1);

    mOpenFileImmediateClose.onOpen("", EFileOperationStatus::ALREADY_OPEN, handle);
}

TEST_F(OpenFileImmediateCloseTest, onOpen_status_FAILURE)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NotifyCloseResult)).Times(1);

    mOpenFileImmediateClose.onOpen("", EFileOperationStatus::NOT_FOUND, handle);
}

TEST_F(OpenFileImmediateCloseTest, onOpenTimeout)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NotifyCloseResult)).Times(1);

    mOpenFileImmediateClose.onOpenTimeout("");
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
