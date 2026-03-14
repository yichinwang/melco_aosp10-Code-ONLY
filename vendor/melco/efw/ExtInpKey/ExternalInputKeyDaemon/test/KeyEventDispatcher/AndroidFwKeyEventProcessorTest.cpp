/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AndroidFwKeyEventProcessor.h"
#include "AndroidFwKey.h"
#include "AndroidFwKeyEventNotifier.h"
#include "ExternalInputKeyDaemonLog.h"
#include "KeyConverter/KeyUniqueId.h"
#include "MockIAndroidFwKeyEventNotifier.h"
#include "MockIKeyConverter.h"
#include "MockIKeyEventProcessor.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using ::testing::_;
using ::testing::DoAll;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SetArgReferee;
using ::testing::Test;

class AndroidFwKeyEventProcessorTest : public Test {
public:
    AndroidFwKeyEventProcessorTest()
        : mKeyUniqueId{KeyUniqueId::BROWSE_ENTER}
        , mData{1}
        , mAndroidFwKey{AndroidFwKey::UNKNOWN}
        , mAndroidFwKeyEventProcessor{mMockIAndroidFwKeyEventNotifier, mMockIKeyEventProcessor,
                                      mMockIKeyConverter}
    {
        ON_CALL(mMockIKeyConverter, keyUniqueIdToAndroidFwKey(mKeyUniqueId, _))
            .WillByDefault(DoAll(SetArgReferee<1>(mAndroidFwKey), Return(true)));
    }

    KeyUniqueId mKeyUniqueId;
    const int mData;

    NiceMock<MockIKeyEventProcessor> mMockIKeyEventProcessor;
    NiceMock<MockIAndroidFwKeyEventNotifier> mMockIAndroidFwKeyEventNotifier;
    NiceMock<MockIKeyConverter> mMockIKeyConverter;

    AndroidFwKey mAndroidFwKey;

    AndroidFwKeyEventProcessor mAndroidFwKeyEventProcessor;
};

TEST_F(AndroidFwKeyEventProcessorTest,
       must_call_keyUniqueIdToAndroidFwKey_in_processKeyPressEvent_method)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToAndroidFwKey(mKeyUniqueId, _));

    mAndroidFwKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       must_call_notifyKeyPressEvent_in_processKeyPressEvent_method_if_keyFound_true)
{
    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyPressEvent(mAndroidFwKey))
        .WillOnce(Return(true));

    mAndroidFwKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       not_must_call_processKeyPressEvent_in_processKeyPressEvent_method_if_keyNotified_true)
{
    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyPressEvent(mAndroidFwKey))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(0);

    mAndroidFwKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       not_must_call_notifyKeyPressEvent_in_processKeyPressEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToAndroidFwKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyPressEvent(mAndroidFwKey)).Times(0);

    mAndroidFwKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       must_call_processKeyPressEvent_in_processKeyPressEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToAndroidFwKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);

    mAndroidFwKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(
    AndroidFwKeyEventProcessorTest,
    not_must_call_notifyKeyShortPressEvent_in_processKeyShortPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyShortPressEvent(mAndroidFwKey)).Times(0);

    mAndroidFwKeyEventProcessor.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       must_call_processKeyShortPressEvent_in_processKeyShortPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId));

    mAndroidFwKeyEventProcessor.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(
    AndroidFwKeyEventProcessorTest,
    not_must_call_processKeyShortPressEvent_in_processKeyShortPressEvent_method_if_pressedKey_not_null)
{
    ON_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyPressEvent(mAndroidFwKey))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyShortPressEvent(mAndroidFwKey));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId)).Times(0);

    mAndroidFwKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
    mAndroidFwKeyEventProcessor.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       not_must_call_notifyKeyLongPressEvent_in_processKeyLongPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyLongPressEvent(mAndroidFwKey)).Times(0);

    mAndroidFwKeyEventProcessor.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       must_call_processKeyLongPressEvent_in_processKeyLongPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId));

    mAndroidFwKeyEventProcessor.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(
    AndroidFwKeyEventProcessorTest,
    not_must_call_processKeyLongPressEvent_in_processKeyLongPressEvent_method_if_pressedKey_not_null)
{
    ON_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyPressEvent(mAndroidFwKey))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyLongPressEvent(mAndroidFwKey));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId)).Times(0);

    mAndroidFwKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
    mAndroidFwKeyEventProcessor.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       not_must_call_notifyKeyReleaseEvent_in_processKeyReleaseEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyReleaseEvent(mAndroidFwKey)).Times(0);

    mAndroidFwKeyEventProcessor.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       must_call_processKeyReleaseEvent_in_processKeyReleaseEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId));

    mAndroidFwKeyEventProcessor.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       not_must_call_processKeyReleaseEvent_in_processKeyReleaseEvent_method_if_pressedKey_not_null)
{
    ON_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyPressEvent(mAndroidFwKey))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKeyReleaseEvent(mAndroidFwKey));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId)).Times(0);

    mAndroidFwKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
    mAndroidFwKeyEventProcessor.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       must_call_keyUniqueIdToAndroidFwKey_in_processKnobTurnEvent_method)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToAndroidFwKey(mKeyUniqueId, _));

    mAndroidFwKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       must_call_notifyKeyPressEvent_in_processKnobTurnEvent_method_if_keyFound_true)
{
    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKnobTurnEvent(mAndroidFwKey, mData))
        .WillOnce(Return(true));

    mAndroidFwKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       not_must_call_processKnobTurnEvent_in_processKnobTurnEvent_method_if_keyNotified_true)
{
    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKnobTurnEvent(mAndroidFwKey, mData))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockIKeyEventProcessor, processKnobTurnEvent(mKeyUniqueId, mData)).Times(0);

    mAndroidFwKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       not_must_call_notifyKnobTurnEvent_in_processKnobTurnEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToAndroidFwKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockIAndroidFwKeyEventNotifier, notifyKnobTurnEvent(mAndroidFwKey, mData))
        .Times(0);

    mAndroidFwKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(AndroidFwKeyEventProcessorTest,
       must_call_processKnobTurnEvent_in_processKnobTurnEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToAndroidFwKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockIKeyEventProcessor, processKnobTurnEvent(mKeyUniqueId, mData)).Times(1);

    mAndroidFwKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
