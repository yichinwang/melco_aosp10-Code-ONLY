/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SuspendedKeyManager.h"
#include "KeyConverter.h"
#include "MockIMessageServer.h"
#include "SuspendKeyRequests.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

class SuspendedKeyManagerTest : public ::testing::Test {
protected:
    using SessionID = IMessageServer::SessionID;

    SuspendedKeyManagerTest()
        : mKey(BROWSE_ENTER)
        , mKeys({BROWSE_ENTER, SCREEN_OFF})
        , mSuspendKeyRequests(mKeyConverter)
        , mSuspendedKeyManager(
              std::make_unique<SuspendedKeyManager>(mSuspendKeyRequests, mMockIMessageServer))
    {
    }

    const SessionID mSessionId{"some_session_id"};
    const EKey mKey;
    const std::vector<EKey> mKeys;

    MockIMessageServer mMockIMessageServer;
    KeyConverter mKeyConverter;
    SuspendKeyRequests mSuspendKeyRequests;
    std::unique_ptr<SuspendedKeyManager> mSuspendedKeyManager;
};

TEST_F(SuspendedKeyManagerTest, SuspendKeyEventsSuccess)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSuspendKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);

    ASSERT_TRUE(mSuspendedKeyManager->suspendKeyEvents(mSessionId, mKey));
}

TEST_F(SuspendedKeyManagerTest, SuspendKeyEventsDoubleAdding)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSuspendKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(mMockIMessageServer,
                sendSuspendKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_FAILED))
        .Times(1);

    ASSERT_TRUE(mSuspendedKeyManager->suspendKeyEvents(mSessionId, mKey));
    ASSERT_FALSE(mSuspendedKeyManager->suspendKeyEvents(mSessionId, mKey));
}

TEST_F(SuspendedKeyManagerTest, SuspendKeyEventsListSuccess)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSuspendKeyEventsListResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);

    ASSERT_TRUE(mSuspendedKeyManager->suspendKeyEvents(mSessionId, mKeys));
}

TEST_F(SuspendedKeyManagerTest, ResumeKeyEventsNotFound)
{
    EXPECT_CALL(mMockIMessageServer,
                sendResumeKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_FAILED))
        .Times(1);

    ASSERT_FALSE(mSuspendedKeyManager->resumeKeyEvents(mSessionId, mKey));
}

TEST_F(SuspendedKeyManagerTest, ResumeKeyEventsSuccess)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSuspendKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(mMockIMessageServer,
                sendResumeKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);

    ASSERT_TRUE(mSuspendedKeyManager->suspendKeyEvents(mSessionId, mKey));
    ASSERT_TRUE(mSuspendedKeyManager->resumeKeyEvents(mSessionId, mKey));
}

TEST_F(SuspendedKeyManagerTest, ResumeKeyEventsDoubleRemoving)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSuspendKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(mMockIMessageServer,
                sendResumeKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(mMockIMessageServer,
                sendResumeKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_FAILED))
        .Times(1);

    ASSERT_TRUE(mSuspendedKeyManager->suspendKeyEvents(mSessionId, mKey));
    ASSERT_TRUE(mSuspendedKeyManager->resumeKeyEvents(mSessionId, mKey));
    ASSERT_FALSE(mSuspendedKeyManager->resumeKeyEvents(mSessionId, mKey));
}

TEST_F(SuspendedKeyManagerTest, ResumeKeyEventsListSuccess)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSuspendKeyEventsListResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(mMockIMessageServer,
                sendResumeKeyEventsListResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);

    ASSERT_TRUE(mSuspendedKeyManager->suspendKeyEvents(mSessionId, mKeys));
    ASSERT_TRUE(mSuspendedKeyManager->resumeKeyEvents(mSessionId, mKeys));
}

TEST_F(SuspendedKeyManagerTest, OnClientDisconnected)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSuspendKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(mMockIMessageServer,
                sendResumeKeyEventsResultMsg(mSessionId, mKey, common::Error::ERR_FAILED))
        .Times(1);

    ASSERT_TRUE(mSuspendedKeyManager->suspendKeyEvents(mSessionId, mKey));
    mSuspendedKeyManager->onClientDisconnected(mSessionId);
    ASSERT_FALSE(mSuspendedKeyManager->resumeKeyEvents(mSessionId, mKey));
}

TEST_F(SuspendedKeyManagerTest, SuspendKeyEventsMonitoredKey)
{
    EKey monitoredKey = POWER;

    EXPECT_CALL(mMockIMessageServer,
                sendSuspendKeyEventsResultMsg(mSessionId, monitoredKey, common::Error::ERR_FAILED))
        .Times(1);

    EXPECT_FALSE(mSuspendedKeyManager->suspendKeyEvents(mSessionId, monitoredKey));
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
