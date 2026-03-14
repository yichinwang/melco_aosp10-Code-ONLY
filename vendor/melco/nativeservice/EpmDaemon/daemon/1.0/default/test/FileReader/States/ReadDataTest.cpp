/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadData.h"

#include "FdrFsmContext.h"
#include "MockEndpointFileService.h"
#include "MockFdrStateMachine.h"
#include "MockFileDataHandler.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <limits>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::InSequence;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

constexpr uint32_t READ_OFFSET = std::numeric_limits<uint32_t>::max();
constexpr uint32_t MAX_READ_COUNT = 477U;

class ReadDataTest : public Test {
public:
    ReadDataTest()
        : mReadData{mMockFdrStateMachine, mMockEndpointFileService, mMockFileDataHandler}
    {
        ON_CALL(mMockFdrStateMachine, getContext()).WillByDefault(ReturnRef(mFdrFsmContext));

        mFdrFsmContext.setCurrentHandle(handle);
    }

protected:
    static constexpr uint16_t handle = 0xAA;

    NiceMock<MockFdrStateMachine> mMockFdrStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    NiceMock<MockFileDataHandler> mMockFileDataHandler;
    FdrFsmContext mFdrFsmContext;

    ReadData mReadData;
};

TEST_F(ReadDataTest, getName) { EXPECT_EQ(mReadData.getName(), "ReadData"); }

TEST_F(ReadDataTest, onEnter_systemLogSizeGreaterThanMaxReadCount)
{
    mFdrFsmContext.setSystemLogSize(MAX_READ_COUNT + 1);

    EXPECT_CALL(mMockEndpointFileService, read(handle, READ_OFFSET, MAX_READ_COUNT)).Times(1);

    mReadData.onEnter();
}

TEST_F(ReadDataTest, onEnter_systemLogSizeLessThanMaxReadCount)
{
    const uint32_t logSize = MAX_READ_COUNT - 1;
    mFdrFsmContext.setSystemLogSize(logSize);

    EXPECT_CALL(mMockEndpointFileService, read(handle, READ_OFFSET, logSize)).Times(1);

    mReadData.onEnter();
}

TEST_F(ReadDataTest, onRead_correctHandle_status_notOk)
{
    EXPECT_CALL(mMockEndpointFileService, open(_)).Times(0);
    EXPECT_CALL(mMockEndpointFileService, read(_, _, _)).Times(0);
    EXPECT_CALL(mMockEndpointFileService, write(_, _, _, _)).Times(0);
    EXPECT_CALL(mMockEndpointFileService, erase(_)).Times(0);
    EXPECT_CALL(mMockEndpointFileService, verify(_)).Times(0);
    EXPECT_CALL(mMockEndpointFileService, sign(_, _)).Times(0);
    EXPECT_CALL(mMockEndpointFileService, close(handle)).Times(1);
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::WaitFileClosed)).Times(1);

    mReadData.onRead(handle, EFileOperationStatus::READ_NOT_PERMITTED, {});
}

TEST_F(ReadDataTest, onRead_correctHandle_Ok)
{
    const std::vector<uint8_t> testData = {0x01, 0x02, 0x03, 0x4, 0x05};
    mFdrFsmContext.setSystemLogSize(testData.size() - 1);

    // verify that FileDataReader correctly handles portion of data
    EXPECT_CALL(mMockEndpointFileService, read(handle, READ_OFFSET, testData.size() - 1)).Times(1);

    mReadData.onEnter();
    mReadData.onRead(handle, EFileOperationStatus::OK, testData);

    // verify that FileDataReader correctly handles EOF and handler receives the same data
    EXPECT_CALL(mMockEndpointFileService, read(_, _, _)).Times(0);
    {
        InSequence s1;
        EXPECT_CALL(mMockEndpointFileService, close(handle)).Times(1);
        EXPECT_CALL(mMockFileDataHandler, onFileData(testData)).Times(1);
        EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::WaitFileClosed)).Times(1);
    }

    mReadData.onRead(handle, EFileOperationStatus::OK, {});
}

TEST_F(ReadDataTest, onRead_exceeds_read_process_limit)
{
    constexpr uint32_t READ_PROCESS_LIMIT = 10;
    const std::vector<uint8_t> testData = {0x01, 0x02, 0x03, 0x4, 0x05};

    mFdrFsmContext.setSystemLogSize(testData.size() * (READ_PROCESS_LIMIT));
    mReadData.onEnter();

    for (size_t i = 0; i < READ_PROCESS_LIMIT - 1; ++i) {
        mReadData.onRead(handle, EFileOperationStatus::OK, testData);
    }

    // Test behavior at ReadProcessCount == READ_PROCESS_LIMIT
    EXPECT_CALL(mMockEndpointFileService, read(_, _, _)).Times(0);
    {
        InSequence s1;
        EXPECT_CALL(mMockEndpointFileService, close(handle)).Times(1);
        // The resulted data should be 'testData' duplicated 'READ_PROCESS_LIMIT - 1' times
        EXPECT_CALL(mMockFileDataHandler, onFileData(_)).Times(1);
        EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::WaitFileClosed)).Times(1);
    }

    mReadData.onRead(handle, EFileOperationStatus::OK, testData);
}

TEST_F(ReadDataTest, onRead_exceeds_expected_file_size_limit)
{
    const std::vector<uint8_t> testData = {0x01, 0x02, 0x03, 0x4, 0x05};

    mFdrFsmContext.setSystemLogSize(testData.size() - 1);
    mReadData.onEnter();

    EXPECT_CALL(mMockEndpointFileService, read(_, _, _)).Times(0);
    {
        InSequence s1;
        EXPECT_CALL(mMockEndpointFileService, close(handle)).Times(1);
        EXPECT_CALL(mMockFileDataHandler, onFileData(testData)).Times(1);
        EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::WaitFileClosed)).Times(1);
    }

    mReadData.onRead(handle, EFileOperationStatus::OK, testData);
}

TEST_F(ReadDataTest, onTimeout)
{
    EXPECT_CALL(mMockEndpointFileService, close(handle)).Times(1);
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::WaitFileClosed)).Times(1);

    mReadData.onTimeout(handle);
}

TEST_F(ReadDataTest, stopReading)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::ReadDataImmediateClose)).Times(1);

    mReadData.stopReading();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
