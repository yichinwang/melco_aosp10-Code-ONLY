/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DispStatusSender.h"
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

using ::testing::StrictMock;
using ::testing::Test;

static const uint8_t DISP_STATUS_DATA_TYPE = 7;

static const std::vector<uint8_t> NORMAL_MODE_DATA = {DISP_STATUS_DATA_TYPE, 0, 2};
static const std::vector<uint8_t> SPLASHSCREEN_DATA = {DISP_STATUS_DATA_TYPE, 0, 9};
static const std::vector<uint8_t> DISPLAY_OFF = {DISP_STATUS_DATA_TYPE, 0, 0};

class DispStatusSenderTest : public Test {
public:
    DispStatusSenderTest()
        : mCpuComMock{std::make_shared<StrictMock<mock_ICpuCom>>()}
        , mDispStatusSender{mCpuComMock}
    {
    }

protected:
    ~DispStatusSenderTest();

    std::shared_ptr<StrictMock<mock_ICpuCom>> mCpuComMock;
    DispStatusSender mDispStatusSender;
};

DispStatusSenderTest::~DispStatusSenderTest() {}

TEST_F(DispStatusSenderTest, trigger_all_destructors)
{
    auto dispStatusSender{std::make_unique<DispStatusSender>(mCpuComMock)};
}

TEST_F(DispStatusSenderTest, sendNormalMode)
{
    EXPECT_CALL(*mCpuComMock, send(MAIN_STATUS_CHANGE_NOTIFICATION, NORMAL_MODE_DATA)).Times(1);

    mDispStatusSender.sendNormalMode();
}

TEST_F(DispStatusSenderTest, sendSplashscreenDisplay)
{
    EXPECT_CALL(*mCpuComMock, send(MAIN_STATUS_CHANGE_NOTIFICATION, SPLASHSCREEN_DATA)).Times(1);

    mDispStatusSender.sendSplashscreenDisplay();
}

TEST_F(DispStatusSenderTest, sendDisplayOff)
{
    EXPECT_CALL(*mCpuComMock, send(MAIN_STATUS_CHANGE_NOTIFICATION, DISPLAY_OFF)).Times(1);

    mDispStatusSender.sendDisplayOff();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
