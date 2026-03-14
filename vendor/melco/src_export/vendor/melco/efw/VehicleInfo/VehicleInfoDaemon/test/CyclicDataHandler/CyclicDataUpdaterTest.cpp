/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicDataUpdater.h"
#include "MockICyclicConfigProvider.h"
#include "MockConfigStatusListener.h"
#include "MockICyclicDataLogger.h"
#include "MockIDataUpdate.h"
#include "MockIDataValidatorUpdate.h"
#include "MockISubscriptionNotificationSender.h"

#include <SignalNameConverter.h>

#include <gtest/gtest.h>

using ::testing::NiceMock;
using testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class CyclicDataUpdaterTest : public Test {
public:
    ~CyclicDataUpdaterTest();

    CyclicDataUpdaterTest()
    : mMockConfigStatusListener{new NiceMock<MockConfigStatusListener>()}
    {
        ON_CALL(mMockICyclicConfigProvider, getCyclicConfig())
                .WillByDefault(Return(createTestConfig()));

        uut = std::make_unique<CyclicDataUpdater>(
            mMockIDataUpdate, dataValidatorUpdateMock, mMockICyclicConfigProvider,
            mMockISubscriptionNotificationSender, mMockICyclicDataLogger,
            mMockConfigStatusListener);
    }

protected:
    CyclicDataConfig createTestConfig();
    NiceMock<MockIDataUpdate> mMockIDataUpdate;
    NiceMock<MockIDataValidatorUpdate> dataValidatorUpdateMock;
    NiceMock<MockISubscriptionNotificationSender> mMockISubscriptionNotificationSender;
    NiceMock<MockICyclicDataLogger> mMockICyclicDataLogger;
    NiceMock<MockICyclicConfigProvider> mMockICyclicConfigProvider;
    std::shared_ptr<NiceMock<MockConfigStatusListener>> mMockConfigStatusListener;

    std::unique_ptr<CyclicDataUpdater> uut;
};

CyclicDataUpdaterTest::~CyclicDataUpdaterTest() {}

CyclicDataConfig CyclicDataUpdaterTest::createTestConfig()
{
    std::list<CyclicDataFrame> testFrames;
    std::list<FrameParamConfig> paramsFirstFrame;
    std::list<FrameParamConfig> paramsSecondFrame;
    // Frame 1 creation
    paramsFirstFrame.emplace_back("F1P1", 8, 0, 0.0, 0.0, ByteOrder::BigEndian);
    paramsFirstFrame.emplace_back("F1P2", 8, 8, 0.0, 0.0, ByteOrder::BigEndian);
    testFrames.emplace_back("F1", paramsFirstFrame, 2, 0, "CH1");
    // Frame 2 creation
    paramsSecondFrame.emplace_back("F2P1", 4, 0, 0.0, 0.0, ByteOrder::BigEndian);
    paramsSecondFrame.emplace_back("F2P2", 4, 4, 0.0, 0.0, ByteOrder::BigEndian);
    testFrames.emplace_back("F2", paramsSecondFrame, 1, 3, "CH2");
    return CyclicDataConfig(3, testFrames, 100);
}

TEST_F(CyclicDataUpdaterTest, trigger_all_destructors_for_different_memory_types)
{
    auto cyclicDataUpdater{std::make_unique<CyclicDataUpdater>(
        mMockIDataUpdate, dataValidatorUpdateMock, mMockICyclicConfigProvider,
        mMockISubscriptionNotificationSender, mMockICyclicDataLogger, mMockConfigStatusListener)};
}

TEST_F(CyclicDataUpdaterTest, general_flow_test)
{
    std::vector<uint8_t> testData;
    testData.push_back(0xFF);
    testData.push_back(0xFF);
    testData.push_back(0xFF);
    testData.push_back(0xFF);
    testData.push_back(0xFF);

    //    EXPECT_CALL()
    const auto signalNameF1P1{common::SignalNameConverter::assembleFullName("CH1", "F1", "F1P1")};
    EXPECT_CALL(mMockIDataUpdate, update(signalNameF1P1, testing::_))
        .Times(1)
        .WillOnce(testing::Return(false));
    const auto signalNameF1P2{common::SignalNameConverter::assembleFullName("CH1", "F1", "F1P2")};
    EXPECT_CALL(mMockIDataUpdate, update(signalNameF1P2, testing::_))
        .Times(1)
        .WillOnce(testing::Return(false));
    const auto signalNameF2P1{common::SignalNameConverter::assembleFullName("CH2", "F2", "F2P1")};
    EXPECT_CALL(mMockIDataUpdate, update(signalNameF2P1, testing::_))
        .Times(1)
        .WillOnce(testing::Return(false));
    const auto signalNameF2P2{common::SignalNameConverter::assembleFullName("CH2", "F2", "F2P2")};
    EXPECT_CALL(mMockIDataUpdate, update(signalNameF2P2, testing::_))
        .Times(1)
        .WillOnce(testing::Return(true));
    EXPECT_CALL(mMockISubscriptionNotificationSender, sendChange(signalNameF2P2, testing::_))
        .Times(1);
    EXPECT_CALL(dataValidatorUpdateMock, setFrameValid(testing::_)).Times(2);
    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(1);
    uut->stateChangeNotification(testData);
}

TEST_F(CyclicDataUpdaterTest, onConfigUpdated_test)
{
    std::vector<uint8_t> testData;
    testData.push_back(0xFF);
    testData.push_back(0xFF);
    testData.push_back(0xFF);
    testData.push_back(0xFF);
    testData.push_back(0xFF);

    //    EXPECT_CALL()
    const auto signalNameF1P1{common::SignalNameConverter::assembleFullName("CH1", "F1", "F1P1")};
    EXPECT_CALL(mMockIDataUpdate, replace(signalNameF1P1, testing::_)).Times(1);
    const auto signalNameF1P2{common::SignalNameConverter::assembleFullName("CH1", "F1", "F1P2")};
    EXPECT_CALL(mMockIDataUpdate, replace(signalNameF1P2, testing::_)).Times(1);
    const auto signalNameF2P1{common::SignalNameConverter::assembleFullName("CH2", "F2", "F2P1")};
    EXPECT_CALL(mMockIDataUpdate, replace(signalNameF2P1, testing::_)).Times(1);
    const auto signalNameF2P2{common::SignalNameConverter::assembleFullName("CH2", "F2", "F2P2")};
    EXPECT_CALL(mMockIDataUpdate, replace(signalNameF2P2, testing::_)).Times(1);
    uut->onConfigUpdated();
}

TEST_F(CyclicDataUpdaterTest, general_flow_test_different_byte_order)
{
    std::vector<uint8_t> testData = {0x81, 0x03, 0x00, 0x07, 0x9C, 0xD0, 0xB2, 0x6E, 0x00};

    std::list<CyclicDataFrame> testFrames;
    std::list<FrameParamConfig> paramsFirstFrame;

    // Frame creation
    paramsFirstFrame.emplace_back("F1P1", 4, 6, 0, 0, ByteOrder::LittleEndian);
    paramsFirstFrame.emplace_back("F1P2", 2, 15, 0, 0, ByteOrder::BigEndian);
    paramsFirstFrame.emplace_back("F1P3", 16, 43, 0, 0, ByteOrder::BigEndian);
    paramsFirstFrame.emplace_back("F1P4", 16, 48, 0, 0, ByteOrder::LittleEndian);
    testFrames.emplace_back("F1", paramsFirstFrame, 8, 0, "CH1");

    CyclicDataConfig testConfig{8, testFrames, 100};

    ON_CALL(mMockICyclicConfigProvider, getCyclicConfig()).WillByDefault(Return(testConfig));

    CyclicDataUpdater cyclicDataUpdater(
        mMockIDataUpdate, dataValidatorUpdateMock, mMockICyclicConfigProvider,
        mMockISubscriptionNotificationSender, mMockICyclicDataLogger, mMockConfigStatusListener);

    // Singla 1
    const auto signalNameF1P1{common::SignalNameConverter::assembleFullName("CH1", "F1", "F1P1")};
    const std::vector<uint8_t> signal1DataExpected = {0x0E};
    EXPECT_CALL(mMockIDataUpdate, update(signalNameF1P1, signal1DataExpected))
        .Times(1)
        .WillOnce(testing::Return(false));

    // Signal 2
    const auto signalNameF1P2{common::SignalNameConverter::assembleFullName("CH1", "F1", "F1P2")};
    const std::vector<uint8_t> signal2DataExpected = {0x02};
    EXPECT_CALL(mMockIDataUpdate, update(signalNameF1P2, signal2DataExpected))
        .Times(1)
        .WillOnce(testing::Return(false));

    // Signal 3
    const auto signalNameF1P3{common::SignalNameConverter::assembleFullName("CH1", "F1", "F1P3")};
    const std::vector<uint8_t> signal3DataExpected = {0x9A, 0xF3};
    EXPECT_CALL(mMockIDataUpdate, update(signalNameF1P3, signal3DataExpected))
        .Times(1)
        .WillOnce(testing::Return(false));

    // Signal 4
    const auto signalNameF1P4{common::SignalNameConverter::assembleFullName("CH1", "F1", "F1P4")};
    const std::vector<uint8_t> signal4DataExpected = {0xB2, 0x6E};
    EXPECT_CALL(mMockIDataUpdate, update(signalNameF1P4, signal4DataExpected))
        .Times(1)
        .WillOnce(testing::Return(true));

    EXPECT_CALL(dataValidatorUpdateMock, setFrameValid(testing::_)).Times(1);
    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(1);

    cyclicDataUpdater.stateChangeNotification(testData);
}

TEST_F(CyclicDataUpdaterTest, general_flow_test_different_byte_order_with_unsupported_byte_order)
{
    std::vector<uint8_t> testData = {0x81, 0x03, 0x00, 0x07, 0x9C, 0xD0, 0xB2, 0x6E, 0x00};

    std::list<CyclicDataFrame> testFrames;
    std::list<FrameParamConfig> paramsFirstFrame;

    // Frame creation
    ByteOrder bo = static_cast<ByteOrder>(12);
    paramsFirstFrame.emplace_back("F1P1", 4, 6, 0, 0, bo);
    testFrames.emplace_back("F1", paramsFirstFrame, 8, 0, "CH1");

    CyclicDataConfig testConfig{8, testFrames, 100};

    ON_CALL(mMockICyclicConfigProvider, getCyclicConfig()).WillByDefault(Return(testConfig));

    CyclicDataUpdater cyclicDataUpdater(
        mMockIDataUpdate, dataValidatorUpdateMock, mMockICyclicConfigProvider,
        mMockISubscriptionNotificationSender, mMockICyclicDataLogger, mMockConfigStatusListener);

    // Singla 1
    const auto signalNameF1P1{common::SignalNameConverter::assembleFullName("CH1", "F1", "F1P1")};
    EXPECT_CALL(mMockIDataUpdate, update(signalNameF1P1, ::testing::_))
        .Times(0)
        .WillOnce(testing::Return(false));

    cyclicDataUpdater.stateChangeNotification(testData);
}

TEST_F(CyclicDataUpdaterTest, not_valid_frame)
{
    std::vector<uint8_t> testData;
    testData.push_back(0x00);
    testData.push_back(0xFF);
    testData.push_back(0xFF);
    testData.push_back(0x00);
    testData.push_back(0xFF);

    //    EXPECT_CALL()
    EXPECT_CALL(mMockIDataUpdate, update(testing::_, testing::_)).Times(0);
    EXPECT_CALL(dataValidatorUpdateMock, setFrameInvalid(testing::_)).Times(2);
    EXPECT_CALL(mMockICyclicDataLogger, logData(::testing::_)).Times(1);
    uut->stateChangeNotification(testData);
}

TEST_F(CyclicDataUpdaterTest, not_valid_one_frame)
{
    std::vector<uint8_t> testData;
    testData.push_back(0xFF);
    testData.push_back(0xFF);
    testData.push_back(0xFF);
    testData.push_back(0x00);
    testData.push_back(0xFF);

    //    EXPECT_CALL()
    EXPECT_CALL(mMockIDataUpdate, update(testing::_, testing::_)).Times(2);
    EXPECT_CALL(dataValidatorUpdateMock, setFrameInvalid(testing::_)).Times(1);
    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(1);
    uut->stateChangeNotification(testData);
}

TEST_F(CyclicDataUpdaterTest, invalid_frame_size)
{
    std::list<CyclicDataFrame> testFrames;
    std::list<FrameParamConfig> paramsFirstFrame;
    std::list<FrameParamConfig> paramsSecondFrame;
    // Frame 1 creation
    paramsFirstFrame.emplace_back("F1P1", 8, 0, 0.0, 0.0, ByteOrder::BigEndian);
    paramsFirstFrame.emplace_back("F1P2", 8, 8, 0.0, 0.0, ByteOrder::BigEndian);
    testFrames.emplace_back("F1", paramsFirstFrame, 3, 0, "CH1");
    // Frame 2 creation
    paramsSecondFrame.emplace_back("F2P1", 4, 0, 0.0, 0.0, ByteOrder::BigEndian);
    paramsSecondFrame.emplace_back("F2P2", 4, 4, 0.0, 0.0, ByteOrder::BigEndian);
    testFrames.emplace_back("F2", paramsSecondFrame, 1, 3, "CH2");
    CyclicDataConfig testConfig{3, testFrames, 100};

    ON_CALL(mMockICyclicConfigProvider, getCyclicConfig()).WillByDefault(Return(testConfig));

    CyclicDataUpdater updater{mMockIDataUpdate, dataValidatorUpdateMock, mMockICyclicConfigProvider,
                              mMockISubscriptionNotificationSender, mMockICyclicDataLogger,
                              mMockConfigStatusListener};

    std::vector<uint8_t> testData;
    testData.push_back(0xFF);
    testData.push_back(0xFF);

    //    EXPECT_CALL()
    EXPECT_CALL(mMockIDataUpdate, update(testing::_, testing::_)).Times(0);
    EXPECT_CALL(dataValidatorUpdateMock, setFrameInvalid(testing::_)).Times(2);
    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(1);
    updater.stateChangeNotification(testData);
}
}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
