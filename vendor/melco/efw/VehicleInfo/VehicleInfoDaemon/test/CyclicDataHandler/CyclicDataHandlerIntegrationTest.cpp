/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicDataHandler.h"
#include "MockIAndroidPropertySystem.h"
#include "MockICyclicConfigProvider.h"
#include "MockIDataUpdate.h"
#include "MockIDataValidatorUpdate.h"
#include "MockISubscriptionNotificationSender.h"

#include <SignalNameConverter.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

/**
 * Integration test according to IPC_VEHICLE_SETUP2 sample frame
 *
 * offset                                *  **
 * |7|6|5|4|3|2|1|0||15|14|13|12|11|10|9|8||23|22|21|20|19|18|17|16||31|30|29|28|27|26|25|24|
 * ----------------  ---------------------  -----------------------  ------------------------
 * |x|x|x|x|x|x|x|x   6| 5| 4| 3| 3| 2|2|1|| 1| 8| 8| x| x| 7| 7| 7||10|10| 9| 9| 9| 9| 9| x|
 * params
 */
class CyclicDataHandlerTest : public Test {
public:
    CyclicDataHandlerTest()
    {
        ON_CALL(mMockICyclicConfigProvider, getCyclicConfig())
            .WillByDefault(Return(createTestConfig()));
        mCyclicDataHandler.reset(new CyclicDataHandler(
            mMockICyclicConfigProvider, mMockIDataUpdate, mDataValidatorUpdateMock,
            mMockISubscriptionNotificationSender, mMockIAndroidPropertySystem));

        receiver = &mCyclicDataHandler->getCyclicDataReceiver();
    }
    CyclicDataConfig createTestConfig();

    const std::string mCanChannelName_1_1{"FD8"};
    const std::string mFrameName_1_1{"IPC_VEHICLE_SETUP2"};

    NiceMock<MockICyclicConfigProvider> mMockICyclicConfigProvider;
    NiceMock<MockIDataUpdate> mMockIDataUpdate;
    NiceMock<MockIDataValidatorUpdate> mDataValidatorUpdateMock;
    NiceMock<MockIAndroidPropertySystem> mMockIAndroidPropertySystem;
    MockISubscriptionNotificationSender mMockISubscriptionNotificationSender;

    std::unique_ptr<CyclicDataHandler> mCyclicDataHandler;

    ICyclicDataReceiver* receiver;
};

CyclicDataConfig CyclicDataHandlerTest::createTestConfig()
{
    /* 2*/ FrameParamConfig param1_1{"TyrePressureUnit",  2 /*size*/, 9 /*offset*/, 0.0, 0.0,
                                     ByteOrder::BigEndian};
    /* 3*/ FrameParamConfig param1_2{"HeadlightsOffDelay", 2, 11, 0.0, 0.0,
                                     ByteOrder::BigEndian};
    /* 4*/ FrameParamConfig param1_3{"AutoUnlockDoorExit", 1, 13, 0.0, 0.0,
                                     ByteOrder::BigEndian};
    /* 5*/ FrameParamConfig param1_4{"FlashLightWLock", 1, 14, 0.0, 0.0, ByteOrder::BigEndian};
    /* 6*/ FrameParamConfig param1_5{"EPB_MaintenceModel", 1, 15, 0.0, 0.0,
                                     ByteOrder::BigEndian};
    /* 7*/ FrameParamConfig param1_6{"FSFCWPlusSetting", 3, 16, 0.0, 0.0, ByteOrder::BigEndian};
    /* 8*/ FrameParamConfig param1_7{"LDW_Intensity", 2, 21, 0.0, 0.0, ByteOrder::BigEndian};
    /* 1*/ FrameParamConfig param1_8{"LDW_Sensibility", 2, 23, 0.0, 0.0, ByteOrder::BigEndian};
    /* 9*/ FrameParamConfig param1_9{"EPB_Maintenance_Fdbk", 5, 25, 0.0, 0.0,
                                     ByteOrder::BigEndian};
    /*10*/ FrameParamConfig param1_10{"FSFCWPlusActivationMode", 2, 30, 0.0, 0.0,
                                      ByteOrder::BigEndian};

    std::list<FrameParamConfig> FrameParamConfigList = {param1_1, param1_2, param1_3, param1_4,
                                                        param1_5, param1_6, param1_7, param1_8,
                                                        param1_9, param1_10};

    CyclicDataFrame frame_1_1{mFrameName_1_1, FrameParamConfigList /*params*/, 3 /*frame size*/,
                              0, mCanChannelName_1_1};

    std::list<CyclicDataFrame> testFrames;
    testFrames.push_back(frame_1_1);

    return CyclicDataConfig(1, testFrames, 100);
}

TEST_F(CyclicDataHandlerTest, Update_EPB_Maintenance_Fdbk_WithNewValue)
{
    std::vector<uint8_t> data1{0x01, 0x00, 0x00, 0x3e};
    std::vector<uint8_t> expected1{0x1f};

    std::vector<uint8_t> data2{0x01, 0x00, 0x00, 0x0f};
    std::vector<uint8_t> expected2{0x07};

    const auto signalName{common::SignalNameConverter::assembleFullName(
        mCanChannelName_1_1, mFrameName_1_1, "EPB_Maintenance_Fdbk")};

    ON_CALL(mMockIDataUpdate, update(signalName, _)).WillByDefault(Return(true));

    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected1));
    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected2));

    receiver->stateChangeNotification(data1);
    receiver->stateChangeNotification(data2);
}

TEST_F(CyclicDataHandlerTest, Update_HeadlightsOffDelay_WithNewValue)
{
    std::vector<uint8_t> data1{0x01, 0x10, 0x00, 0x00};
    std::vector<uint8_t> expected1{0x02};

    std::vector<uint8_t> data2{0x01, 0x08, 0x00, 0x00};
    std::vector<uint8_t> expected2{0x01};

    const auto signalName{common::SignalNameConverter::assembleFullName(
        mCanChannelName_1_1, mFrameName_1_1, "HeadlightsOffDelay")};

    ON_CALL(mMockIDataUpdate, update(signalName, _)).WillByDefault(Return(true));

    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected1));
    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected2));

    receiver->stateChangeNotification(data1);
    receiver->stateChangeNotification(data2);
}

TEST_F(CyclicDataHandlerTest, Update_AutoUnlockDoorExit_WithNewValue)
{
    std::vector<uint8_t> data1{0x01, 0x00, 0x00, 0x00};
    std::vector<uint8_t> expected1{0x00};

    std::vector<uint8_t> data2{0x01, 0x20, 0x00, 0x00};
    std::vector<uint8_t> expected2{0x01};

    const auto signalName{common::SignalNameConverter::assembleFullName(
        mCanChannelName_1_1, mFrameName_1_1, "AutoUnlockDoorExit")};

    ON_CALL(mMockIDataUpdate, update(signalName, _)).WillByDefault(Return(true));

    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected1));
    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected2));

    receiver->stateChangeNotification(data1);
    receiver->stateChangeNotification(data2);
}

TEST_F(CyclicDataHandlerTest, Update_LDW_Sensibility_WithNewValue)
{
    std::vector<uint8_t> data1{0x01, 0x00, 0x00, 0x00};
    std::vector<uint8_t> expected1{0x00};

    std::vector<uint8_t> data2{0x01, 0x00, 0x80, 0x00};
    std::vector<uint8_t> expected2{0x01};

    std::vector<uint8_t> data3{0x01, 0x01, 0x00, 0x00};
    std::vector<uint8_t> expected3{0x02};

    std::vector<uint8_t> data4{0x01, 0x01, 0x80, 0x00};
    std::vector<uint8_t> expected4{0x03};

    const auto signalName{common::SignalNameConverter::assembleFullName(
        mCanChannelName_1_1, mFrameName_1_1, "LDW_Sensibility")};

    ON_CALL(mMockIDataUpdate, update(signalName, _)).WillByDefault(Return(true));

    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected1));
    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected2));
    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected3));
    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalName, expected4));

    receiver->stateChangeNotification(data1);
    receiver->stateChangeNotification(data2);
    receiver->stateChangeNotification(data3);
    receiver->stateChangeNotification(data4);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
