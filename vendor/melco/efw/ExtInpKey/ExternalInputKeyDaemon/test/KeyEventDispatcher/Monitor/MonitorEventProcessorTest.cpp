/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MonitorEventProcessor.h"
#include "MockIKeyEventProcessor.h"
#include "MockIMonitorKeyConverter.h"
#include "MockIMonitorNotifier.h"

#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using testing::_;
using testing::Matcher;
using testing::Return;
using testing::SetArgReferee;

class MonitorEventProcessorTest : public ::testing::Test {
protected:
    MonitorEventProcessorTest()
        : mKeyUniqueId(KeyUniqueId::BROWSE_ENTER)
        , mExpectedKey(BROWSE_ENTER)
        , mMonitorEventProcessor(std::make_unique<MonitorEventProcessor>(mMonitorNotifier,
                                                                         mKeyEventProcessor,
                                                                         mMonitorKeyConverter))
    {
    }

    KeyUniqueId mKeyUniqueId;
    EKey mExpectedKey;

    MockIMonitorNotifier mMonitorNotifier;
    MockIKeyEventProcessor mKeyEventProcessor;
    MockIMonitorKeyConverter mMonitorKeyConverter;

    std::unique_ptr<MonitorEventProcessor> mMonitorEventProcessor;
};

TEST_F(MonitorEventProcessorTest, processKeyPressEvent_keyNotFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMonitorNotifier, notifyKeyPressEvent(Matcher<EKey>(_))).Times(0);
    EXPECT_CALL(mKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);

    mMonitorEventProcessor->processKeyPressEvent(mKeyUniqueId);
}

TEST_F(MonitorEventProcessorTest, processKeyPressEvent_keyFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(DoAll(SetArgReferee<1>(mExpectedKey), Return(true)));
    EXPECT_CALL(mMonitorNotifier, notifyKeyPressEvent(Matcher<EKey>(mExpectedKey))).Times(1);
    EXPECT_CALL(mKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);

    mMonitorEventProcessor->processKeyPressEvent(mKeyUniqueId);
}

TEST_F(MonitorEventProcessorTest, processKeyShortPressEvent_keyNotFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMonitorNotifier, notifyKeyShortPressEvent(Matcher<EKey>(_))).Times(0);
    EXPECT_CALL(mKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId)).Times(1);

    mMonitorEventProcessor->processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(MonitorEventProcessorTest, processKeyShortPressEvent_keyFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(DoAll(SetArgReferee<1>(mExpectedKey), Return(true)));
    EXPECT_CALL(mMonitorNotifier, notifyKeyShortPressEvent(Matcher<EKey>(mExpectedKey))).Times(1);
    EXPECT_CALL(mKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId)).Times(1);

    mMonitorEventProcessor->processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(MonitorEventProcessorTest, processKeyLongPressEvent_keyNotFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMonitorNotifier, notifyKeyLongPressEvent(Matcher<EKey>(_))).Times(0);
    EXPECT_CALL(mKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId)).Times(1);

    mMonitorEventProcessor->processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(MonitorEventProcessorTest, processKeyLongPressEvent_keyFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(DoAll(SetArgReferee<1>(mExpectedKey), Return(true)));
    EXPECT_CALL(mMonitorNotifier, notifyKeyLongPressEvent(Matcher<EKey>(mExpectedKey))).Times(1);
    EXPECT_CALL(mKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId)).Times(1);

    mMonitorEventProcessor->processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(MonitorEventProcessorTest, processKeyReleaseEvent_keyNotFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMonitorNotifier, notifyKeyReleaseEvent(Matcher<EKey>(_))).Times(0);
    EXPECT_CALL(mKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId)).Times(1);

    mMonitorEventProcessor->processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(MonitorEventProcessorTest, processKeyReleaseEvent_keyFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(DoAll(SetArgReferee<1>(mExpectedKey), Return(true)));
    EXPECT_CALL(mMonitorNotifier, notifyKeyReleaseEvent(Matcher<EKey>(mExpectedKey))).Times(1);
    EXPECT_CALL(mKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId)).Times(1);

    mMonitorEventProcessor->processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(MonitorEventProcessorTest, processKnobTurnEvent_keyNotFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMonitorNotifier, notifyKnobTurnEvent(Matcher<EKey>(_), Matcher<int>(_))).Times(0);
    EXPECT_CALL(mKeyEventProcessor, processKnobTurnEvent(mKeyUniqueId, 0)).Times(1);

    mMonitorEventProcessor->processKnobTurnEvent(mKeyUniqueId, 0);
}

TEST_F(MonitorEventProcessorTest, processKnobTurnEvent_keyFound)
{
    EXPECT_CALL(mMonitorKeyConverter, keyUniqueIdToMonitorEKey(mKeyUniqueId, _))
        .WillOnce(DoAll(SetArgReferee<1>(mExpectedKey), Return(true)));
    EXPECT_CALL(mMonitorNotifier, notifyKnobTurnEvent(Matcher<EKey>(mExpectedKey), Matcher<int>(0)))
        .Times(1);
    EXPECT_CALL(mKeyEventProcessor, processKnobTurnEvent(mKeyUniqueId, 0)).Times(1);

    mMonitorEventProcessor->processKnobTurnEvent(mKeyUniqueId, 0);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
