/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SuspendedKeyChecker.h"
#include "ExternalInputKeyDaemonLog.h"
#include "KeyConverter/KeyUniqueId.h"
#include "MockIKeyEventProcessor.h"
#include "MockIKeySuspendStatus.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

class SuspendedKeyCheckerTest : public Test {
public:
    SuspendedKeyCheckerTest()
        : mKeyUniqueId{KeyUniqueId::BROWSE_ENTER}
        , mData{1}
        , mSuspendedKeyChecker{mMockIKeyEventProcessor, mMockIKeySuspendStatus}
    {
    }

    void SetUp() { extinpkey::impl::InitializeExternalInputKeyLogMessages(); }
    void TearDown() { extinpkey::impl::TerminateExternalInputKeyLogMessages(); }

    KeyUniqueId mKeyUniqueId;
    const int mData;

    NiceMock<MockIKeyEventProcessor> mMockIKeyEventProcessor;
    NiceMock<MockIKeySuspendStatus> mMockIKeySuspendStatus;

    SuspendedKeyChecker mSuspendedKeyChecker;
};

TEST_F(SuspendedKeyCheckerTest,
       sends_Press_Event_to_next_processor_if_key_notification_is_not_suspended)
{
    EXPECT_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);

    mSuspendedKeyChecker.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(SuspendedKeyCheckerTest,
       must_not_send_Press_Event_to_next_processor_if_key_notification_is_suspended)
{
    EXPECT_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(0);

    mSuspendedKeyChecker.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(SuspendedKeyCheckerTest,
       sends_Short_Press_Event_to_next_processor_if_preceded_by_not_suspended_Press_Event)
{
    ON_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillByDefault(Return(false));

    EXPECT_CALL(mMockIKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId)).Times(1);

    mSuspendedKeyChecker.processKeyPressEvent(mKeyUniqueId);
    mSuspendedKeyChecker.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(SuspendedKeyCheckerTest,
       must_not_send_Short_Press_Event_to_next_processor_if_preceded_by_suspended_Press_Event)
{
    ON_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockIKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId)).Times(0);

    mSuspendedKeyChecker.processKeyPressEvent(mKeyUniqueId);
    mSuspendedKeyChecker.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(SuspendedKeyCheckerTest,
       sends_Long_Press_Event_to_next_processor_if_preceded_by_not_suspended_Press_Event)
{
    ON_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillByDefault(Return(false));

    EXPECT_CALL(mMockIKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId)).Times(1);

    mSuspendedKeyChecker.processKeyPressEvent(mKeyUniqueId);
    mSuspendedKeyChecker.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(SuspendedKeyCheckerTest,
       must_not_send_Long_Press_Event_to_next_processor_if_preceded_by_suspended_Press_Event)
{
    ON_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockIKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId)).Times(0);

    mSuspendedKeyChecker.processKeyPressEvent(mKeyUniqueId);
    mSuspendedKeyChecker.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(SuspendedKeyCheckerTest,
       sends_Release_Event_to_next_processor_if_preceded_by_not_suspended_Press_Event)
{
    ON_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillByDefault(Return(false));

    EXPECT_CALL(mMockIKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId)).Times(1);

    mSuspendedKeyChecker.processKeyPressEvent(mKeyUniqueId);
    mSuspendedKeyChecker.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(SuspendedKeyCheckerTest,
       must_not_send_Release_Event_to_next_processor_if_preceded_by_suspended_Press_Event)
{
    ON_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockIKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId)).Times(0);

    mSuspendedKeyChecker.processKeyPressEvent(mKeyUniqueId);
    mSuspendedKeyChecker.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(SuspendedKeyCheckerTest,
       sends_Knob_Turn_Event_to_next_processor_if_key_notification_is_not_suspended)
{
    ON_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillByDefault(Return(false));

    EXPECT_CALL(mMockIKeyEventProcessor, processKnobTurnEvent(mKeyUniqueId, mData)).Times(1);

    mSuspendedKeyChecker.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(SuspendedKeyCheckerTest,
       must_not_send_Knob_Turn_Event_to_next_processor_if_key_notification_is_suspended)
{
    ON_CALL(mMockIKeySuspendStatus, isKeyNotificationSuspended(mKeyUniqueId))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockIKeyEventProcessor, processKnobTurnEvent(mKeyUniqueId, mData)).Times(0);

    mSuspendedKeyChecker.processKnobTurnEvent(mKeyUniqueId, mData);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
