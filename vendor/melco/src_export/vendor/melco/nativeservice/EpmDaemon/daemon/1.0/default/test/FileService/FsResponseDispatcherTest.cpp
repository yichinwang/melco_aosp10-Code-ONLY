/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FsResponseDispatcher.h"

#include "MockEndpointFileServiceResponseListener.h"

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
using ::testing::Eq;
using ::testing::Matcher;
using ::testing::Return;
using ::testing::StrictMock;
using ::testing::Test;

constexpr auto TEST_STATUS = EFileOperationStatus::OK;
constexpr uint16_t TEST_HANDLE = 0x0001;

class FsResponseDispatcherTest : public Test {
protected:
    StrictMock<MockEndpointFileServiceResponseListener> mEndpointFileServiceResponseListener;
    FsResponseDispatcher mFsResponseDispatcher;
};

TEST_F(FsResponseDispatcherTest, onOpen)
{
    const std::string testPath = "/bin/firmware.bin";

    mFsResponseDispatcher.addListener(mEndpointFileServiceResponseListener);

    EXPECT_CALL(mEndpointFileServiceResponseListener, onOpen(testPath, TEST_STATUS, TEST_HANDLE))
        .Times(1);

    mFsResponseDispatcher.onOpen(testPath, TEST_STATUS, TEST_HANDLE);
}

TEST_F(FsResponseDispatcherTest, onClose)
{
    mFsResponseDispatcher.addListener(mEndpointFileServiceResponseListener);

    EXPECT_CALL(mEndpointFileServiceResponseListener, onClose(TEST_HANDLE, TEST_STATUS)).Times(1);

    mFsResponseDispatcher.onClose(TEST_HANDLE, TEST_STATUS);
}

TEST_F(FsResponseDispatcherTest, onRead)
{
    const std::vector<uint8_t> testData = {1, 2, 3};

    mFsResponseDispatcher.addListener(mEndpointFileServiceResponseListener);

    EXPECT_CALL(mEndpointFileServiceResponseListener, onRead(TEST_HANDLE, TEST_STATUS, testData))
        .Times(1);

    mFsResponseDispatcher.onRead(TEST_HANDLE, TEST_STATUS, testData);
}

TEST_F(FsResponseDispatcherTest, onWrite)
{
    mFsResponseDispatcher.addListener(mEndpointFileServiceResponseListener);

    EXPECT_CALL(mEndpointFileServiceResponseListener, onWrite(TEST_HANDLE, TEST_STATUS)).Times(1);

    mFsResponseDispatcher.onWrite(TEST_HANDLE, TEST_STATUS);
}

TEST_F(FsResponseDispatcherTest, onErase)
{
    mFsResponseDispatcher.addListener(mEndpointFileServiceResponseListener);

    EXPECT_CALL(mEndpointFileServiceResponseListener, onErase(TEST_HANDLE, TEST_STATUS)).Times(1);

    mFsResponseDispatcher.onErase(TEST_HANDLE, TEST_STATUS);
}

TEST_F(FsResponseDispatcherTest, onVerify)
{
    const file_signature testSignature = {1, 2, 3};

    mFsResponseDispatcher.addListener(mEndpointFileServiceResponseListener);

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onVerify(TEST_HANDLE, TEST_STATUS, testSignature))
        .Times(1);

    mFsResponseDispatcher.onVerify(TEST_HANDLE, TEST_STATUS, testSignature);
}

TEST_F(FsResponseDispatcherTest, onSign)
{
    mFsResponseDispatcher.addListener(mEndpointFileServiceResponseListener);

    EXPECT_CALL(mEndpointFileServiceResponseListener, onSign(TEST_HANDLE, TEST_STATUS)).Times(1);

    mFsResponseDispatcher.onSign(TEST_HANDLE, TEST_STATUS);
}

TEST_F(FsResponseDispatcherTest, onTimeout)
{
    mFsResponseDispatcher.addListener(mEndpointFileServiceResponseListener);

    EXPECT_CALL(mEndpointFileServiceResponseListener, onTimeout(TEST_HANDLE)).Times(1);

    mFsResponseDispatcher.onTimeout(TEST_HANDLE);
}

TEST_F(FsResponseDispatcherTest, onOpenTimeout)
{
    const std::string PATH{"PATH"};
    mFsResponseDispatcher.addListener(mEndpointFileServiceResponseListener);

    EXPECT_CALL(mEndpointFileServiceResponseListener, onOpenTimeout(PATH)).Times(1);

    mFsResponseDispatcher.onOpenTimeout(PATH);
}

// This test fixture tests nothing, but improves branch coverage
TEST_F(FsResponseDispatcherTest, noListeners) { mFsResponseDispatcher.onTimeout(TEST_HANDLE); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
