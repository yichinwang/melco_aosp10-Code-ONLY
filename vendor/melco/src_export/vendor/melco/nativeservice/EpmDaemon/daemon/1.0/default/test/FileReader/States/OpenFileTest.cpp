/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenFile.h"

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

class OpenFileTest : public Test {
public:
    OpenFileTest()
        : mOpenFile{mMockFdrStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockFdrStateMachine, getContext()).WillByDefault(ReturnRef(mFdrFsmContext));
    }

protected:
    NiceMock<MockFdrStateMachine> mMockFdrStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    FdrFsmContext mFdrFsmContext;

    OpenFile mOpenFile;
};

TEST_F(OpenFileTest, getName) { EXPECT_EQ(mOpenFile.getName(), "OpenFile"); }

TEST_F(OpenFileTest, onEnter)
{
    const std::string fileName{"NAME"};
    mFdrFsmContext.setCurrentFileName(fileName);

    EXPECT_CALL(mMockEndpointFileService, open(fileName)).Times(1);

    mOpenFile.onEnter();
}

TEST_F(OpenFileTest, onOpen_status_OK)
{
    constexpr uint16_t handle = 0xAA;

    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::ReadData)).Times(1);

    mOpenFile.onOpen("", EFileOperationStatus::OK, handle);

    EXPECT_EQ(mFdrFsmContext.getCurrentHandle(), handle);
}

TEST_F(OpenFileTest, onOpen_status_NOT_OK)
{
    constexpr uint16_t handle = 0xAA;

    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NormalOperation)).Times(1);

    mOpenFile.onOpen("", EFileOperationStatus::COMMON_ERROR, handle);
}

TEST_F(OpenFileTest, onOpenTimeout)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NormalOperation)).Times(1);

    mOpenFile.onOpenTimeout("");
}

TEST_F(OpenFileTest, stopReading)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::OpenFileImmediateClose)).Times(1);

    mOpenFile.stopReading();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
