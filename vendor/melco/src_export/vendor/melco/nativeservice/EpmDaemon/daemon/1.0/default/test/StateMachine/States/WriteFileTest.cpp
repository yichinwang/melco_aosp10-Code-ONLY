/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WriteFile.h"

#include "MockAecpLogger.h"
#include "MockEndpointFileService.h"
#include "MockEpmdStateMachine.h"
#include "MockUpdateFileReader.h"
#include <MockEpmdFsmContext.h>

#include <limits>
#include <random>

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

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::Test;

class WriteFileTest : public Test {
public:
    WriteFileTest()
        : distribution{0, std::numeric_limits<uint8_t>::max()}
        , mWriteFile{mMockEpmdStateMachine, mMockEndpointFileService, mMockUpdateFileReader,
                     mMockAecpLogger}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    std::default_random_engine generator;
    std::uniform_int_distribution<uint8_t> distribution;

    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    NiceMock<MockUpdateFileReader> mMockUpdateFileReader;
    NiceMock<MockAecpLogger> mMockAecpLogger;
    WriteFile mWriteFile;
};

TEST_F(WriteFileTest, getName) { EXPECT_EQ(mWriteFile.getName(), "WriteFile"); }

TEST_F(WriteFileTest, onEnter_get_Cfg_Fw_Update_no_no)
{
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockUpdateFileReader, readCfgUpdateFile()).Times(0);
    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).Times(0);
    EXPECT_CALL(mMockAecpLogger, writeCommandLogging(true, _)).Times(1);

    mWriteFile.onEnter();
}

TEST_F(WriteFileTest, onEnter_get_Cfg_Fw_Update_no_yes)
{
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockUpdateFileReader, readCfgUpdateFile()).Times(0);
    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).Times(1);
    EXPECT_CALL(mMockAecpLogger, writeCommandLogging(true, _)).Times(1);

    mWriteFile.onEnter();
}

TEST_F(WriteFileTest, onEnter_get_Cfg_Fw_Update_yes_no)
{
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockUpdateFileReader, readCfgUpdateFile()).Times(1);
    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).Times(0);
    EXPECT_CALL(mMockAecpLogger, writeCommandLogging(true, _)).Times(1);

    mWriteFile.onEnter();
}

TEST_F(WriteFileTest, onEnter_get_Cfg_Fw_Update_yes_yes)
{
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockUpdateFileReader, readCfgUpdateFile()).Times(0);
    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).Times(1);
    EXPECT_CALL(mMockAecpLogger, writeCommandLogging(true, _)).Times(1);

    mWriteFile.onEnter();
}

TEST_F(WriteFileTest, onWrite_fileOperationStatus_not_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationFailed)).Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::FATAL_ERROR);
}

TEST_F(WriteFileTest, write_empty_vector_of_data)
{
    const std::vector<uint8_t> testData{};
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillByDefault(Return(testData));

    EXPECT_CALL(mMockEndpointFileService, write(_, _, _, _)).Times(0);

    mWriteFile.onEnter();
}

TEST_F(WriteFileTest, write_vector_of_data_size_less_then_maximum)
{
    auto generateNumber = std::bind(distribution, generator);
    const uint32_t testDataVectorSize = MAX_WRITE_SIZE / 2;
    std::vector<uint8_t> testData(testDataVectorSize);
    std::generate(std::begin(testData), std::end(testData), generateNumber);
    const uint16_t testHandle{0x0001};
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillByDefault(Return(testData));

    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillOnce(Return(testData));
    EXPECT_CALL(
        mMockEndpointFileService,
        write(testHandle, 0, std::vector<uint8_t>{std::begin(testData), std::end(testData)}, true))
        .Times(1);
    EXPECT_CALL(mMockAecpLogger, writeCommandLogging(true, _)).Times(2);

    mWriteFile.onEnter();

    EXPECT_CALL(mMockEndpointFileService,
                write(testHandle, testData.size(), std::vector<uint8_t>{}, true))
        .Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SignFile)).Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);
}

TEST_F(WriteFileTest, write_vector_of_data_size_equal_to_maximum)
{
    auto generateNumber = std::bind(distribution, generator);
    const uint32_t testDataVectorSize = MAX_WRITE_SIZE;
    std::vector<uint8_t> testData(testDataVectorSize);
    std::generate(std::begin(testData), std::end(testData), generateNumber);
    const uint16_t testHandle{0x0001};
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillByDefault(Return(testData));

    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillOnce(Return(testData));
    EXPECT_CALL(
        mMockEndpointFileService,
        write(testHandle, 0, std::vector<uint8_t>{std::begin(testData), std::end(testData)}, true))
        .Times(1);
    EXPECT_CALL(mMockAecpLogger, writeCommandLogging(true, _)).Times(2);

    mWriteFile.onEnter();

    EXPECT_CALL(mMockEndpointFileService,
                write(testHandle, testData.size(), std::vector<uint8_t>{}, true))
        .Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SignFile)).Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);
}

TEST_F(WriteFileTest, write_vector_of_data_size_greater_then_maximum)
{
    auto generateNumber = std::bind(distribution, generator);
    const uint32_t testDataVectorSize = MAX_WRITE_SIZE + MAX_WRITE_SIZE / 2;
    std::vector<uint8_t> testData(testDataVectorSize);
    std::generate(std::begin(testData), std::end(testData), generateNumber);
    const uint16_t testHandle{0x0001};
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillByDefault(Return(testData));

    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillOnce(Return(testData));
    // at the first time, fileService writes input data from beginning to MAX_SIZE
    EXPECT_CALL(
        mMockEndpointFileService,
        write(testHandle, 0,
              std::vector<uint8_t>{std::begin(testData), std::begin(testData) + MAX_WRITE_SIZE},
              true))
        .Times(1);

    mWriteFile.onEnter();

    // at the second time, fileService writes input data from MAX_SIZE to the input vector's end
    EXPECT_CALL(
        mMockEndpointFileService,
        write(testHandle, MAX_WRITE_SIZE,
              std::vector<uint8_t>{std::begin(testData) + MAX_WRITE_SIZE, std::end(testData)},
              false))
        .Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);

    // after writing input data, writes empty vector
    EXPECT_CALL(mMockEndpointFileService,
                write(testHandle, testData.size(), std::vector<uint8_t>{}, true))
        .Times(1);
    EXPECT_CALL(mMockAecpLogger, writeCommandLogging(true, _)).Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);

    // in the end, transition to the next state
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SignFile)).Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);
}

TEST_F(WriteFileTest, write_vector_of_data_size_2times_greater_then_maximum)
{
    auto generateNumber = std::bind(distribution, generator);
    const uint32_t testDataVectorSize = 2 * MAX_WRITE_SIZE;
    std::vector<uint8_t> testData(testDataVectorSize);
    std::generate(std::begin(testData), std::end(testData), generateNumber);
    const uint16_t testHandle{0x0001};
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillByDefault(Return(testData));

    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillOnce(Return(testData));
    EXPECT_CALL(
        mMockEndpointFileService,
        write(testHandle, 0,
              std::vector<uint8_t>{std::begin(testData), std::begin(testData) + MAX_WRITE_SIZE},
              true))
        .Times(1);

    mWriteFile.onEnter();

    EXPECT_CALL(
        mMockEndpointFileService,
        write(testHandle, MAX_WRITE_SIZE,
              std::vector<uint8_t>{std::begin(testData) + MAX_WRITE_SIZE, std::end(testData)},
              false))
        .Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);

    EXPECT_CALL(mMockEndpointFileService,
                write(testHandle, testData.size(), std::vector<uint8_t>{}, true))
        .Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SignFile)).Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);
}

TEST_F(WriteFileTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationTimeout)).Times(1);

    mWriteFile.onTimeout(0);
}

TEST_F(WriteFileTest, printDataEndDataSizeLessThanFour)
{
    auto generateNumber = std::bind(distribution, generator);
    const uint32_t testDataVectorSize = 1;
    std::vector<uint8_t> testData(testDataVectorSize);
    std::generate(std::begin(testData), std::end(testData), generateNumber);
    const uint16_t testHandle{0x0001};
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillByDefault(Return(testData));

    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillOnce(Return(testData));
    EXPECT_CALL(
        mMockEndpointFileService,
        write(testHandle, 0, std::vector<uint8_t>{std::begin(testData), std::end(testData)}, true))
        .Times(1);

    mWriteFile.onEnter();

    EXPECT_CALL(mMockEndpointFileService,
                write(testHandle, testData.size(), std::vector<uint8_t>{}, true))
        .Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SignFile)).Times(1);

    mWriteFile.onWrite(0, EFileOperationStatus::OK);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
