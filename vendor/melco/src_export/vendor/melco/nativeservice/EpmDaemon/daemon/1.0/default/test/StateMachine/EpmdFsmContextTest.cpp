/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdFsmContext.h"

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

using ::testing::Test;

class EpmdFsmContextTest : public Test {
public:
    EpmdFsmContextTest()
        : mEpmdFsmContext{}
    {
    }

protected:
    EpmdFsmContext mEpmdFsmContext;
};

TEST_F(EpmdFsmContextTest, Set_and_Get_UpdateFilesPath_Test)
{
    const std::string testFilePath = "PATH";

    mEpmdFsmContext.setUpdateFilesPath(testFilePath);

    EXPECT_EQ(testFilePath, mEpmdFsmContext.getUpdateFilesPath());
}

TEST_F(EpmdFsmContextTest, Set_and_Get_CfgUpdateState_Test)
{
    constexpr EFileUpdateState expectedUpdateState = EFileUpdateState::UPDATE_DONE;

    mEpmdFsmContext.setCfgUpdateState(expectedUpdateState);

    EXPECT_EQ(expectedUpdateState, mEpmdFsmContext.getCfgUpdateState());
}

TEST_F(EpmdFsmContextTest, Set_and_Get_FwUpdateState_Test)
{
    constexpr EFileUpdateState expectedUpdateState = EFileUpdateState::UPDATE_DONE;

    mEpmdFsmContext.setFwUpdateState(expectedUpdateState);

    EXPECT_EQ(expectedUpdateState, mEpmdFsmContext.getFwUpdateState());
}

TEST_F(EpmdFsmContextTest, Set_and_Get_CurrentFileHandle_Test)
{
    constexpr uint16_t testFileHandle = 0x0001;

    mEpmdFsmContext.setCurrentFileHandle(testFileHandle);

    EXPECT_EQ(testFileHandle, mEpmdFsmContext.getCurrentFileHandle());
}

TEST_F(EpmdFsmContextTest, Set_and_Get_StartupResult_Test)
{
    constexpr ECheckStartupResult testStartupResult = ECheckStartupResult::NO_ERROR_UNDER_UPDATE;

    mEpmdFsmContext.setStartupResult(testStartupResult);

    EXPECT_EQ(testStartupResult, mEpmdFsmContext.getStartupResult());
}

TEST_F(EpmdFsmContextTest, EpmdFsmContextTest_ClearContext_Test)
{
    mEpmdFsmContext.clearContext();

    EXPECT_EQ("", mEpmdFsmContext.getUpdateFilesPath());
    EXPECT_EQ(EFileUpdateState::UP_TO_DATE, mEpmdFsmContext.getCfgUpdateState());
    EXPECT_EQ(EFileUpdateState::UP_TO_DATE, mEpmdFsmContext.getFwUpdateState());
    EXPECT_EQ(0, mEpmdFsmContext.getCurrentFileHandle());
    EXPECT_EQ(EpmdStateId::NormalOperation, mEpmdFsmContext.getNextState());
    EXPECT_EQ(false, mEpmdFsmContext.getRetry());
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
