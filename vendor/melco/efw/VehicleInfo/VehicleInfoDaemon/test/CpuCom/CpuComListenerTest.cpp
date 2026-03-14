/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "MockICpuCmdReceiver.h"
#include <CpuComListener.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class CpuComListenerTest : public Test {
protected:
    CpuComListener mCpuComListener;
    MockICpuCmdReceiver mMockICpuCmdReceiver;
};

TEST_F(CpuComListenerTest, trigger_all_destructors_for_different_memory_types)
{
    auto cpuComListener{std::make_unique<CpuComListener>()};
}

TEST_F(CpuComListenerTest, trigger_onError_method)
{
    CpuComListener cpuComListener;
    const CpuCommand cmd{0xFF, 0xFF};
    const int errorCode{-1};

    cpuComListener.onError(cmd, errorCode);
}

TEST_F(CpuComListenerTest, onReceiveCommand_subscribed)
{
    int givenCommand1 = 0xFF;
    int givenSubCommand1 = 0xFF;
    CpuCommand command1{givenCommand1, givenSubCommand1};
    const std::vector<uint8_t>& givenData1{1, 2, 3, 4, 5};

    int givenCommand2 = 0xF0;
    int givenSubCommand2 = 0xF0;
    CpuCommand command2{givenCommand2, givenSubCommand2};
    const std::vector<uint8_t>& givenData2{6, 7, 8, 9, 10};

    mCpuComListener.subscribe(givenCommand1, givenSubCommand1, mMockICpuCmdReceiver);
    mCpuComListener.subscribe(givenCommand2, givenSubCommand2, mMockICpuCmdReceiver);

    EXPECT_CALL(mMockICpuCmdReceiver, onReceiveCmd(command1, givenData1)).Times(1);
    EXPECT_CALL(mMockICpuCmdReceiver, onReceiveCmd(command2, givenData2)).Times(1);

    mCpuComListener.onReceiveCommand(command1, givenData1);
    mCpuComListener.onReceiveCommand(command2, givenData2);
}

TEST_F(CpuComListenerTest, onReceiveCommand_nonSubscribed)
{
    int givenCommandScribed = 0xFF;
    int givenSubCommandSubscribed = 0xFF;
    CpuCommand commandSubscribed{givenCommandScribed, givenSubCommandSubscribed};
    const std::vector<uint8_t>& givenDataSubscribed{1, 2, 3, 4, 5};

    int givenCommandNonScribed = 0xF0;
    int givenSubCommandNonScribed = 0xF0;
    CpuCommand commandNonScribed{givenCommandNonScribed, givenSubCommandNonScribed};
    const std::vector<uint8_t>& givenDataNonScribed{6, 7, 8, 9, 10};

    mCpuComListener.subscribe(givenCommandScribed, givenSubCommandSubscribed, mMockICpuCmdReceiver);

    EXPECT_CALL(mMockICpuCmdReceiver, onReceiveCmd(commandSubscribed, givenDataSubscribed))
        .Times(1);
    EXPECT_CALL(mMockICpuCmdReceiver, onReceiveCmd(commandNonScribed, givenDataNonScribed))
        .Times(0);
    EXPECT_CALL(mMockICpuCmdReceiver, onReceiveCmd(commandNonScribed, givenDataSubscribed))
        .Times(0);

    mCpuComListener.onReceiveCommand(commandSubscribed, givenDataSubscribed);
    mCpuComListener.onReceiveCommand(commandNonScribed, givenDataNonScribed);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
