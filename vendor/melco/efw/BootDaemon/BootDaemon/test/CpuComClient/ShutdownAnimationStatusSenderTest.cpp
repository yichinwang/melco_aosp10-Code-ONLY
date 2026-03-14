/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutdownAnimationStatusSender.h"
#include "CpuCommands.h"

#include <mock/mock_CpuCom.h>

#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using cpucom::v2::mock_ICpuCom;

using ::testing::_;
using ::testing::StrictMock;
using ::testing::Test;

static const uint8_t SHUTDOWN_ANIMATION_DATA_TYPE = 13;

static const std::vector<uint8_t> HIDE_DATA = {SHUTDOWN_ANIMATION_DATA_TYPE, 0, 0};
static const std::vector<uint8_t> SHOW_DATA = {SHUTDOWN_ANIMATION_DATA_TYPE, 0, 1};

class ShutdownAnimationStatusSenderTest : public Test {
public:
    ShutdownAnimationStatusSenderTest()
        : mCpuComMock{std::make_shared<StrictMock<mock_ICpuCom>>()}
        , mShutdownAnimationStatusSender{mCpuComMock}
    {
    }

protected:
    ~ShutdownAnimationStatusSenderTest();

    std::shared_ptr<StrictMock<mock_ICpuCom>> mCpuComMock;
    ShutdownAnimationStatusSender mShutdownAnimationStatusSender;
};

ShutdownAnimationStatusSenderTest::~ShutdownAnimationStatusSenderTest() {}

TEST_F(ShutdownAnimationStatusSenderTest, trigger_all_destructors)
{
    auto shutdownAnimationStatusSender{
        std::make_unique<ShutdownAnimationStatusSender>(mCpuComMock)};
}

TEST_F(ShutdownAnimationStatusSenderTest, sendShutdownAnimationShow)
{
    EXPECT_CALL(*mCpuComMock, send(MAIN_STATUS_CHANGE_NOTIFICATION, SHOW_DATA)).Times(1);

    mShutdownAnimationStatusSender.sendShutdownAnimationShow();
}

TEST_F(ShutdownAnimationStatusSenderTest, sendShutdownAnimationHide)
{
    EXPECT_CALL(*mCpuComMock, send(MAIN_STATUS_CHANGE_NOTIFICATION, HIDE_DATA)).Times(1);

    mShutdownAnimationStatusSender.sendShutdownAnimationHide();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
