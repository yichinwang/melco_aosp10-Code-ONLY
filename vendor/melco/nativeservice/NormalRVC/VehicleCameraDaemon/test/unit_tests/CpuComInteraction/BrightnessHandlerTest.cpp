/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/BrightnessHandler.h"
#include "CpuComInteraction/MockICpuComClient.h"

#include <chrono>
#include <functional>
#include <thread>
#include <utility>
#include <vector>

#include <gtest/gtest.h>

using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint8_t DEFAULT_BRIGHTNESS_VALUE{30};
const uint8_t MIN_BRIGHTNESS_VALUE{0};
const uint8_t MAX_BRIGHTNESS_VALUE{100};

const common::CpuCommand ENGMODE_BRIGHTNESS_SETTER_COMMAND{0x85, 0x16};
const common::CpuCommand ENGMODE_BRIGHTNESS_NOTIFICATION_COMMAND{0x85, 0x96};

unsigned BRIGHTNESS_INDEX = 1;
const uint8_t ENGMODE_OFF_VALUE{0x00};
const uint8_t ENGMODE_ON_VALUE{0x01};
const std::vector<uint8_t> ENGMODE_OFF_PAYLOAD{ENGMODE_OFF_VALUE, 0};
const std::vector<uint8_t> ENGMODE_ON_PAYLOAD{ENGMODE_ON_VALUE, 0};
const std::vector<uint8_t> WRONG_PAYLOAD{0x0F, 0x00};

const std::function<void(BrightnessHandler&, uint8_t, std::chrono::milliseconds)>
    makeFakeCpuComResponse =
        [](BrightnessHandler& handler, uint8_t brightness, std::chrono::milliseconds waitingTime) {
            std::this_thread::sleep_for(waitingTime);
            handler.process({ENGMODE_ON_VALUE, brightness});
        };
}  // namespace

class BrightnessHandlerTest : public ::testing::Test {
protected:
    NiceMock<MockICpuComClient> mCpuComClient;
    BrightnessHandler mBrightnessHandler{mCpuComClient};
};

TEST_F(BrightnessHandlerTest, getCommand)
{
    EXPECT_EQ(mBrightnessHandler.getCommand(), ENGMODE_BRIGHTNESS_NOTIFICATION_COMMAND);
}

TEST_F(BrightnessHandlerTest, onEngineeringModeStateChange_Off)
{
    EXPECT_CALL(mCpuComClient, sendCommand(ENGMODE_BRIGHTNESS_SETTER_COMMAND, ENGMODE_OFF_PAYLOAD))
        .Times(1);
    mBrightnessHandler.onEngineeringModeStateChange(false);
}

TEST_F(BrightnessHandlerTest, onEngineeringModeStateChange_On)
{
    std::vector<uint8_t> expectedPayload = ENGMODE_ON_PAYLOAD;
    expectedPayload[BRIGHTNESS_INDEX] = DEFAULT_BRIGHTNESS_VALUE;
    EXPECT_CALL(mCpuComClient, sendCommand(ENGMODE_BRIGHTNESS_SETTER_COMMAND, expectedPayload))
        .Times(1);
    mBrightnessHandler.onEngineeringModeStateChange(true);
}

TEST_F(BrightnessHandlerTest, setBrightness_InvalidInput)
{
    // Precondition:
    mBrightnessHandler.onEngineeringModeStateChange(true);

    EXPECT_FALSE(mBrightnessHandler.setBrightness(MAX_BRIGHTNESS_VALUE + 30));
}

TEST_F(BrightnessHandlerTest, setBrightness_EngModeOff)
{
    mBrightnessHandler.onEngineeringModeStateChange(false);
    EXPECT_TRUE(mBrightnessHandler.setBrightness(MIN_BRIGHTNESS_VALUE));
}

TEST_F(BrightnessHandlerTest, DISABLED_setBrightness_EngModeOn_CpuComResponseTimeout)
{
    // Precondition:
    mBrightnessHandler.onEngineeringModeStateChange(true);

    const uint8_t newBrightness = MAX_BRIGHTNESS_VALUE - 1;
    std::vector<uint8_t> expectedPayload = ENGMODE_ON_PAYLOAD;
    expectedPayload[BRIGHTNESS_INDEX] = newBrightness;

    EXPECT_CALL(mCpuComClient, sendCommand(ENGMODE_BRIGHTNESS_SETTER_COMMAND, expectedPayload))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_FALSE(mBrightnessHandler.setBrightness(newBrightness));
}

TEST_F(BrightnessHandlerTest, DISABLED_setBrightness_EngModeOn_CpuComResponseReceived)
{
    // Precondition:
    BrightnessHandler brightnessHandler(mCpuComClient, std::chrono::milliseconds(3000));
    brightnessHandler.onEngineeringModeStateChange(true);

    uint8_t resultingBrightness = 0;
    const uint8_t targetBrightness = MAX_BRIGHTNESS_VALUE - 1;
    std::vector<uint8_t> expectedPayload = ENGMODE_ON_PAYLOAD;
    expectedPayload[BRIGHTNESS_INDEX] = targetBrightness;

    EXPECT_CALL(mCpuComClient, sendCommand(ENGMODE_BRIGHTNESS_SETTER_COMMAND, expectedPayload))
        .Times(1)
        .WillOnce(Return(true));

    std::thread fakeCpuCom_1(makeFakeCpuComResponse, std::ref(brightnessHandler),
                             MIN_BRIGHTNESS_VALUE, std::chrono::milliseconds(200));
    std::thread fakeCpuCom_2(makeFakeCpuComResponse, std::ref(brightnessHandler), targetBrightness,
                             std::chrono::milliseconds(500));
    std::thread fakeCpuCom_3(makeFakeCpuComResponse, std::ref(brightnessHandler),
                             DEFAULT_BRIGHTNESS_VALUE, std::chrono::milliseconds(100));

    bool status = brightnessHandler.setBrightness(targetBrightness);
    fakeCpuCom_1.join();
    fakeCpuCom_2.join();
    fakeCpuCom_3.join();

    brightnessHandler.getBrightness(resultingBrightness);

    EXPECT_TRUE(status);
    EXPECT_EQ(resultingBrightness, targetBrightness);
}

TEST_F(BrightnessHandlerTest, process_EmptyPayload)
{
    EXPECT_FALSE(mBrightnessHandler.process({}));
}

TEST_F(BrightnessHandlerTest, process_WrongPayload)
{
    EXPECT_FALSE(mBrightnessHandler.process(WRONG_PAYLOAD));
}

TEST_F(BrightnessHandlerTest, process_EngModeOff)
{
    EXPECT_TRUE(mBrightnessHandler.process(ENGMODE_OFF_PAYLOAD));
}

TEST_F(BrightnessHandlerTest, process_EngModeOn)
{
    EXPECT_TRUE(mBrightnessHandler.process(ENGMODE_ON_PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
