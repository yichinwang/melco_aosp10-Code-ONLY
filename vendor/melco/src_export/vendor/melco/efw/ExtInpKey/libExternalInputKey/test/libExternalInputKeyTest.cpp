/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <chrono>
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <memory>

#include "KeyMessage.h"
#include "Log.h"
#include "Policy.h"
#include "TExternalInputKeyListenerImpl.h"
#include "ThreadPolicy.h"
#include "libExternalInputKey.h"
#include "mock/MockIAndroidFwKeyEventListener.h"
#include "mock/MockIKeyListener.h"
#include "mock/MockIKeyLongPressListener.h"
#include "mock/MockIKeyShortPressListener.h"
#include "mock/MockISecondPartyAppKeyEventListener.h"
#include "mock/mock_IExecutor.h"
#include "mock/mock_Socket.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using common::mock_IExecutor;
using common::mock_Socket;
using ::testing::_;
using ::testing::Assign;
using ::testing::NiceMock;
using ::testing::Return;

class CallbackSameThreadPolicy : public common::SameThreadThreadPolicy {
public:
    CallbackSameThreadPolicy() {}
};
class WriteSameThreadPolicy : public common::SameThreadThreadPolicy {
public:
    WriteSameThreadPolicy() {}
};

class DummyNotifyPolicy {
public:
    explicit DummyNotifyPolicy()
        : m_notifyFlag(false)
    {
    }

    bool wait(const std::chrono::milliseconds&)
    {
        std::unique_lock<std::mutex> lock(m_cvMutex);
        return m_cv.wait_for(lock, k_duration, std::bind(&DummyNotifyPolicy::getNotifyFlag, this));
    }

    void notify()
    {
        {
            std::lock_guard<std::mutex> lock(m_cvMutex);
            m_notifyFlag = true;
        }
        m_cv.notify_all();
    }

    bool getNotifyFlag() const { return m_notifyFlag; }

private:
    std::mutex m_cvMutex;
    bool m_notifyFlag;
    std::condition_variable m_cv;
    static constexpr std::chrono::milliseconds k_duration = std::chrono::milliseconds(10);
};

class DummySubscribeResultPolicy : public DummyNotifyPolicy {
};
class DummySubscribeLongPressResultPolicy : public DummyNotifyPolicy {
};
class DummySubscribeShortPressResultPolicy : public DummyNotifyPolicy {
};
class DummyUnsubscribeResultPolicy : public DummyNotifyPolicy {
};
class DummyUnsubscribeLongPressResultPolicy : public DummyNotifyPolicy {
};
class DummyUnsubscribeShortPressResultPolicy : public DummyNotifyPolicy {
};
class DummySubscribeAndroidFwKeyEventsResultPolicy : public DummyNotifyPolicy {
};
class DummySubscribeSecondPartyAppKeyEventsResultPolicy : public DummyNotifyPolicy {
};
class DummyResumeKeyEventsNotificationResultPolicy : public DummyNotifyPolicy {
};
class DummySuspendKeyEventsNotificationResultPolicy : public DummyNotifyPolicy {
};
class DummySubscribeMonitorKeyResultPolicy : public DummyNotifyPolicy {
};
class DummyUnsubscribeMonitorResultPolicy : public DummyNotifyPolicy {
};

using TestExternalInputKeyListener =
    TExternalInputKeyListenerImpl<CallbackSameThreadPolicy,
                                  WriteSameThreadPolicy,
                                  DummySubscribeResultPolicy,
                                  DummySubscribeLongPressResultPolicy,
                                  DummySubscribeShortPressResultPolicy,
                                  DummyUnsubscribeResultPolicy,
                                  DummyUnsubscribeLongPressResultPolicy,
                                  DummyUnsubscribeShortPressResultPolicy,
                                  DummySubscribeAndroidFwKeyEventsResultPolicy,
                                  DummySubscribeSecondPartyAppKeyEventsResultPolicy,
                                  DummyResumeKeyEventsNotificationResultPolicy,
                                  DummySuspendKeyEventsNotificationResultPolicy,
                                  DummySubscribeMonitorKeyResultPolicy,
                                  DummyUnsubscribeMonitorResultPolicy>;

class libExternalInputKeyTest : public ::testing::Test {
public:
    libExternalInputKeyTest()
        : m_keyPriorityForeground(EKey::SCREEN_OFF, PRIORITY_FOREGROUND)
        , m_keyPriorityResident(EKey::SCREEN_OFF, PRIORITY_RESIDENT)
        , mKeyEventProcessingSecondPartyAppKey(SecondPartyAppKey::UNKNOWN)
        , mKeyEventProcessingEKeyEvent(PRESS_EVENT)
        , mKeyList({m_keyPriorityResident.first})
        , mKeyPriorityResidentList({m_keyPriorityResident})
        , mMonitorKeyExmpl(EKey::STEERING_WHEEL_MUTE)
        , m_messageSubscribeForeground(EKeyCommand::Subscribe,
                                       common::pack(m_keyPriorityForeground))
        , m_messageSubscribeResident(EKeyCommand::Subscribe, common::pack(m_keyPriorityResident))
        , m_messageUnsubscribeForeground(EKeyCommand::Unsubscribe,
                                         common::pack(m_keyPriorityForeground))
        , m_messageUnsubscribeResident(EKeyCommand::Unsubscribe,
                                       common::pack(m_keyPriorityResident))
        , m_messageSubscribeLongPress(EKeyCommand::SubscribeLongPress,
                                      common::pack(m_keyPriorityForeground.first))
        , m_messageSubscribeShortPress(EKeyCommand::SubscribeShortPress,
                                       common::pack(m_keyPriorityForeground.first))
        , m_messageUnsubscribeLongPress(EKeyCommand::UnsubscribeLongPress,
                                        common::pack(m_keyPriorityForeground.first))
        , m_messageUnsubscribeShortPress(EKeyCommand::UnsubscribeShortPress,
                                         common::pack(m_keyPriorityForeground.first))
        , m_messageDaemonShortPressForeground(EKeyCommand::Notification,
                                              common::pack(m_keyPriorityForeground.first,
                                                           m_keyPriorityForeground.second,
                                                           SHORT_PRESS_EVENT))
        , m_messageDaemonShortPressResident(EKeyCommand::Notification,
                                            common::pack(m_keyPriorityResident.first,
                                                         m_keyPriorityResident.second,
                                                         SHORT_PRESS_EVENT))
        , m_messageDaemonLongPressEvent(EKeyCommand::LongPressEvent,
                                        common::pack(m_keyPriorityForeground.first))
        , m_messageDaemonShortPressEvent(EKeyCommand::ShortPressEvent,
                                         common::pack(m_keyPriorityForeground.first))
        , m_messageDaemonSubscribe(EKeyCommand::SubscribeResult,
                                   common::pack(m_keyPriorityForeground.first,
                                                m_keyPriorityForeground.second,
                                                common::Error::ERR_SUCCESS))
        , m_messageDaemonLongPress(
              EKeyCommand::SubscribeLongPressResult,
              common::pack(m_keyPriorityForeground.first, common::Error::ERR_SUCCESS))
        , m_messageDaemonShortPress(
              EKeyCommand::SubscribeShortPressResult,
              common::pack(m_keyPriorityForeground.first, common::Error::ERR_SUCCESS))
        , m_messageDaemonLongPressUnsubscribe(EKeyCommand::UnsubscribeLongPressResult,
                                              common::pack(common::Error::ERR_SUCCESS))
        , m_messageDaemonShortPressUnsubscribe(EKeyCommand::UnsubscribeShortPressResult,
                                               common::pack(common::Error::ERR_SUCCESS))
        , m_messageDaemonUnsubscribeAll(EKeyCommand::UnsubscribeAllResult,
                                        common::pack(common::Error::ERR_SUCCESS))
        , m_messageDaemonUnsubscribe(EKeyCommand::UnsubscribeResult,
                                     common::pack(common::Error::ERR_SUCCESS))
        , m_messageDaemonSuspendKeyEventsNotification(
              EKeyCommand::SuspendKeyEventsNotificationResult,
              common::pack(m_keyPriorityResident.first, common::Error::ERR_SUCCESS))
        , m_messageDaemonSuspendKeyEventsNotificationList(
              EKeyCommand::SuspendKeyEventsNotificationListResult,
              common::pack(common::Error::ERR_SUCCESS))
        , m_messageDaemonResumeKeyEventsNotification(
              EKeyCommand::ResumeKeyEventsNotificationResult,
              common::pack(m_keyPriorityResident.first, common::Error::ERR_SUCCESS))
        , m_messageDaemonResumeKeyEventsNotificationList(
              EKeyCommand::ResumeKeyEventsNotificationListResult,
              common::pack(common::Error::ERR_SUCCESS))
        , mMessageKeyEventProcessing(
              EKeyCommand::RequestKeyEventProcessing,
              common::pack(mKeyEventProcessingSecondPartyAppKey, mKeyEventProcessingEKeyEvent))
        , mMessageAndroidFwKeyEvents(EKeyCommand::SubscribeAndroidFwKeyEvents)
        , mMessageSecondPartyAppKeyEvents(EKeyCommand::SubscribeSecondPartyAppKeyEvents)
        , mMessageSuspendKeyEventsNotification(EKeyCommand::SuspendKeyEventsNotification,
                                               common::pack(m_keyPriorityResident.first))
        , mMessageSuspendKeyEventsNotificationList(EKeyCommand::SuspendKeyEventsNotificationList,
                                                   common::pack(mKeyList))
        , mMessageResumeKeyEventsNotification(EKeyCommand::ResumeKeyEventsNotification,
                                              common::pack(m_keyPriorityResident.first))
        , mMessageResumeKeyEventsNotificationList(EKeyCommand::ResumeKeyEventsNotificationList,
                                                  common::pack(mKeyList))
        , mMessageSubscribeResidentKeyList(EKeyCommand::SubscribeList,
                                           common::pack(mKeyPriorityResidentList))
        , mMessageUnsubscribeLongPress(EKeyCommand::UnsubscribeLongPress,
                                       common::pack(m_keyPriorityResident.first))
        , mMessageUnsubscribeShortPress(EKeyCommand::UnsubscribeShortPress,
                                        common::pack(m_keyPriorityResident.first))
        , mMessageUnsubscribeAll(EKeyCommand::UnsubscribeAll)
        , mMessageSubscribeMonitorKey(EKeyCommand::SubscribeMonitorKey,
                                      common::pack(mMonitorKeyExmpl))
        , mMessageUnsubscribeMonitorKey(EKeyCommand::UnsubscribeMonitorKey,
                                        common::pack(mMonitorKeyExmpl))
        , mMessageSubscribeMonitorAllKeys(EKeyCommand::SubscribeMonitor)
        , mMessageDaemonSubscribeMonitorKeyResult(
              EKeyCommand::SubscribeMonitorResult,
              common::pack(mMonitorKeyExmpl, common::Error::ERR_SUCCESS))
        , mMessageDaemonUnsubscribeMonitorKeyResult(
              EKeyCommand::UnsubscribeMonitorResult,
              common::pack(mMonitorKeyExmpl, common::Error::ERR_SUCCESS))
        , mMessageDaemonMonitorKeyShortPressEvent(EKeyCommand::MonitorKeyEvent,
                                                  common::pack(mMonitorKeyExmpl, SHORT_PRESS_EVENT))
        , mKeyListForMonitorSubscription(getMinotorList())
        , mMessageSubscribeMonitorKeyList(EKeyCommand::SubscribeMonitorKeyList,
                                          common::pack(mKeyListForMonitorSubscription))
        , mSocket(new NiceMock<mock_Socket>())
        , mSocketRawPtr(mSocket.get())
        , mDisconnectExecutor(new NiceMock<mock_IExecutor>())
        , mKeyListener(new MockIKeyListener())
        , mKeyLongPressListener(new MockIKeyLongPressListener())
        , mKeyShortPressListener(new MockIKeyShortPressListener())
        , mAndroidFwKeyEventListener(new MockIAndroidFwKeyEventListener())
        , mSecondPartyAppKeyEventListener(new MockISecondPartyAppKeyEventListener())
        , mMonitorListener(new MockIKeyListener())
        , mSecondMonitorListener(new MockIKeyListener())
    {
        mEmptyData.clear();

        for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
            KeyMessage msg{EKeyCommand::MonitorKeyEvent,
                           common::pack(static_cast<EKey>(i), SHORT_PRESS_EVENT)};
            mMessageDaemonMonitorAllKeysEvent.push_back(msg);
        }
    }

    ~libExternalInputKeyTest() {}

    void SetUp() { InitializeLibExternalInputKeyLogMessages(); }

    void TearDown() { TerminateLibExternalInputKeyLogMessages(); }

public:
    const KeyPriority m_keyPriorityForeground;
    const KeyPriority m_keyPriorityResident;
    const SecondPartyAppKey mKeyEventProcessingSecondPartyAppKey;
    const EKeyEvent mKeyEventProcessingEKeyEvent;
    std::vector<EKey> mKeyList;
    std::vector<KeyPriority> mKeyPriorityResidentList;
    std::vector<uint8_t> mEmptyData;
    const EKey mMonitorKeyExmpl;

    const KeyMessage m_messageSubscribeForeground;
    const KeyMessage m_messageSubscribeResident;
    const KeyMessage m_messageUnsubscribeForeground;
    const KeyMessage m_messageUnsubscribeResident;
    const KeyMessage m_messageSubscribeLongPress;
    const KeyMessage m_messageSubscribeShortPress;
    const KeyMessage m_messageUnsubscribeLongPress;
    const KeyMessage m_messageUnsubscribeShortPress;
    const KeyMessage m_messageDaemonShortPressForeground;
    const KeyMessage m_messageDaemonShortPressResident;
    const KeyMessage m_messageDaemonLongPressEvent;
    const KeyMessage m_messageDaemonShortPressEvent;
    const KeyMessage m_messageDaemonSubscribe;
    const KeyMessage m_messageDaemonLongPress;
    const KeyMessage m_messageDaemonShortPress;
    const KeyMessage m_messageDaemonLongPressUnsubscribe;
    const KeyMessage m_messageDaemonShortPressUnsubscribe;
    const KeyMessage m_messageDaemonUnsubscribeAll;
    const KeyMessage m_messageDaemonUnsubscribe;
    const KeyMessage m_messageDaemonSuspendKeyEventsNotification;
    const KeyMessage m_messageDaemonSuspendKeyEventsNotificationList;
    const KeyMessage m_messageDaemonResumeKeyEventsNotification;
    const KeyMessage m_messageDaemonResumeKeyEventsNotificationList;
    const KeyMessage mMessageKeyEventProcessing;
    const KeyMessage mMessageAndroidFwKeyEvents;
    const KeyMessage mMessageSecondPartyAppKeyEvents;
    const KeyMessage mMessageSuspendKeyEventsNotification;
    const KeyMessage mMessageSuspendKeyEventsNotificationList;
    const KeyMessage mMessageResumeKeyEventsNotification;
    const KeyMessage mMessageResumeKeyEventsNotificationList;
    const KeyMessage mMessageSubscribeResidentKeyList;
    const KeyMessage mMessageUnsubscribeLongPress;
    const KeyMessage mMessageUnsubscribeShortPress;
    const KeyMessage mMessageUnsubscribeAll;
    const KeyMessage mMessageSubscribeMonitorKey;
    const KeyMessage mMessageUnsubscribeMonitorKey;
    const KeyMessage mMessageSubscribeMonitorAllKeys;
    const KeyMessage mMessageDaemonSubscribeMonitorKeyResult;
    const KeyMessage mMessageDaemonUnsubscribeMonitorKeyResult;
    const KeyMessage mMessageDaemonMonitorKeyShortPressEvent;
    std::vector<KeyMessage> mMessageDaemonMonitorAllKeysEvent;
    std::vector<EKey> mKeyListForMonitorSubscription;
    KeyMessage mMessageSubscribeMonitorKeyList;

    std::unique_ptr<mock_Socket> mSocket;
    mock_Socket* mSocketRawPtr;
    std::unique_ptr<mock_IExecutor> mDisconnectExecutor;
    std::unique_ptr<MockIKeyListener> mKeyListener;
    std::unique_ptr<MockIKeyLongPressListener> mKeyLongPressListener;
    std::unique_ptr<MockIKeyShortPressListener> mKeyShortPressListener;
    std::unique_ptr<MockIAndroidFwKeyEventListener> mAndroidFwKeyEventListener;
    std::unique_ptr<MockISecondPartyAppKeyEventListener> mSecondPartyAppKeyEventListener;
    std::unique_ptr<MockIKeyListener> mMonitorListener;
    std::unique_ptr<MockIKeyListener> mSecondMonitorListener;

private:
    std::vector<EKey> getMinotorList()
    {
        std::vector<EKey> keyList;
        for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
            if (i != mMonitorKeyExmpl) {
                keyList.push_back(static_cast<EKey>(i));
            }
        }

        return keyList;
    }
};

TEST_F(libExternalInputKeyTest, connect)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
}

TEST_F(libExternalInputKeyTest, mustRetryIfConnectFails)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).WillOnce(Return(false)).WillOnce(Return(true));

    TestExternalInputKeyListener{std::move(mSocket), std::move(mDisconnectExecutor)};
}

TEST_F(libExternalInputKeyTest, subscribeKey)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(2)
        .WillRepeatedly(
            DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                  Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(3)
        .WillRepeatedly(Return(m_messageDaemonShortPressForeground.serialize()));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mKeyListener.get(), onKeyPress).Times(2);

    libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
    libExternalInputKey->unsubscribeKey(m_keyPriorityForeground.first, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
    libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeKeyDisconnectConnectionFailed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(2).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(1).WillOnce(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(1).WillOnce(Return(mEmptyData));
    EXPECT_CALL(*mSocketRawPtr, valid())
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->m_stopfd, -1), Return(false)));
    EXPECT_CALL(*mSocketRawPtr, disconnect()).Times(1);

    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(libExternalInputKey->m_stopfd, -1);
}

TEST_F(libExternalInputKeyTest, onDisconnectWait)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(3).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(3).WillRepeatedly(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(2).WillRepeatedly(Return(mEmptyData));
    EXPECT_CALL(*mSocketRawPtr, disconnect()).Times(2);

    libExternalInputKey->onReadyReadFromDaemon();
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeKeyDisconnectConnectionSuccessful)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(2).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(2).WillRepeatedly(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, disconnect()).Times(1);
    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(1).WillOnce(Return(mEmptyData));

    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, onDisconnectResubscribeKeys)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(2).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(2).WillRepeatedly(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeResidentKeyList.serialize()))
        .Times(2)
        .WillRepeatedly(
            DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                  Return(true)));
    EXPECT_CALL(*mSocketRawPtr, disconnect()).Times(1);
    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(1).WillOnce(Return(mEmptyData));

    libExternalInputKey->subscribeKeyList(mKeyPriorityResidentList, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, onDisconnectResubscribeShortPress)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(2).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(2).WillRepeatedly(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(3)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeShortPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, disconnect()).Times(1);
    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(1).WillOnce(Return(mEmptyData));

    libExternalInputKey->subscribeKeyShortPress(m_keyPriorityForeground.first,
                                                mKeyShortPressListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, onDisconnectResubscribeLongPress)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(2).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(2).WillRepeatedly(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(3)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeLongPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, disconnect()).Times(1);
    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(1).WillOnce(Return(mEmptyData));

    libExternalInputKey->subscribeKeyLongPress(m_keyPriorityForeground.first,
                                               mKeyLongPressListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, onDisconnectResubscribeAndroidFwKeyEvents)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(2).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(2).WillRepeatedly(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(3)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeAndroidFwKeyEventsResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(1).WillOnce(Return(mEmptyData));

    libExternalInputKey->subscribeAndroidFwKeyEvents(mAndroidFwKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, onDisconnectResubscribeSecondPartyAppKeyEvents)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(2).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(2).WillRepeatedly(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(3)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeSecondPartyAppKeyEventsResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(1).WillOnce(Return(mEmptyData));

    libExternalInputKey->subscribeSecondPartyAppKeyEvents(mSecondPartyAppKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, onDisconnectResubscribeMonitorKey)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(2).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(2).WillRepeatedly(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(3)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, disconnect()).Times(1);
    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(1).WillOnce(Return(mEmptyData));

    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, onDisconnectResubscribeMonitorAllKeys)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(2).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(2).WillRepeatedly(Return(true));

    auto disconnectExecutor = std::make_unique<common::SameThreadExecutor>();
    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(disconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(3)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, disconnect()).Times(1);
    EXPECT_CALL(*mSocketRawPtr, readAll()).Times(1).WillOnce(Return(mEmptyData));

    libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeKeyWithoutListener)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonShortPressForeground.serialize()));

    libExternalInputKey->subscribeKey(m_keyPriorityForeground, nullptr);
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeKeyEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonShortPressForeground(EKeyCommand::Notification,
                                                            common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonShortPressForeground.serialize()));
    EXPECT_CALL(*mKeyListener.get(), onKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, subscribeKeyNotSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_FAILED),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(Return(true));

    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeKeyNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

// ExternalInputKey maps subscribers as follows:
// <key, priority> - <clientID>
// but unsubscribeKey API method does not take priority as an input parameter,
// so to unsubscribe from a correct <key,priority> libExternalInputKey uses the listener value to
// look up for a priority the listener was subscribed with, and passes this priority to the daemon
// in the unsubscribe message. As a consequence, if libExternalInputKeys's client subscribes the
// same listener to a different <key, priority> pairs and then tries to unsubscribe one - both will
// be unsubscribed. This test tests that look up process is accurate and a proper protocol message
// is sent in a responce to unsubscribeKey call and emphasizes the above side-effect.
TEST_F(libExternalInputKeyTest, unsubscribeKey)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeResident.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)))
        .RetiresOnSaturation();
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(Return(true))
        .RetiresOnSaturation();
    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)))
        .RetiresOnSaturation();
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(Return(true))
        .RetiresOnSaturation();
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeResident.serialize()))
        .Times(1)
        .WillOnce(Return(true));

    std::unique_ptr<MockIKeyListener> listenerA(new MockIKeyListener());
    std::unique_ptr<MockIKeyListener> listenerB(new MockIKeyListener());

    libExternalInputKey->subscribeKey(m_keyPriorityResident, listenerA.get());
    libExternalInputKey->subscribeKey(m_keyPriorityForeground, listenerB.get());
    libExternalInputKey->unsubscribeKey(m_keyPriorityForeground.first, listenerB.get());
    libExternalInputKey->subscribeKey(m_keyPriorityForeground, listenerA.get());
    libExternalInputKey->unsubscribeKey(m_keyPriorityForeground.first, listenerA.get());
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyFailed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeResident.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeResident.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mUnsubscribeResult, common::Error::ERR_FAILED),
                        Return(true)));

    libExternalInputKey->subscribeKey(m_keyPriorityResident, mKeyListener.get());
    auto result =
        libExternalInputKey->unsubscribeKey(m_keyPriorityResident.first, mKeyListener.get());

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeResident.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeResident.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto subscribeResult =
        libExternalInputKey->subscribeKey(m_keyPriorityResident, mKeyListener.get());
    auto unsubscribeResult =
        libExternalInputKey->unsubscribeKey(m_keyPriorityResident.first, mKeyListener.get());

    EXPECT_EQ(subscribeResult, common::Error::ERR_SUCCESS);
    EXPECT_EQ(unsubscribeResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeySuccessTimeout)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeResident.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeResident.serialize()))
        .Times(1)
        .WillOnce(
            DoAll(Assign(&libExternalInputKey->mUnsubscribeResult, common::Error::ERR_SUCCESS),
                  Return(true)));

    libExternalInputKey->subscribeKey(m_keyPriorityResident, mKeyListener.get());
    auto result =
        libExternalInputKey->unsubscribeKey(m_keyPriorityResident.first, mKeyListener.get());

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeySuccess)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(
            DoAll(Assign(&libExternalInputKey->mUnsubscribeResult, common::Error::ERR_SUCCESS),
                  Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(2)
        .WillOnce(Return(m_messageDaemonSubscribe.serialize()))
        .WillOnce(Return(m_messageDaemonUnsubscribe.serialize()));

    std::thread t1(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto subscribeResult =
        libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    t1.join();

    std::thread t2(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result =
        libExternalInputKey->unsubscribeKey(m_keyPriorityForeground.first, mKeyListener.get());
    t2.join();

    EXPECT_EQ(subscribeResult, common::Error::ERR_SUCCESS);
    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onUnsubscribeResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonUnsubscribe(EKeyCommand::UnsubscribeResult,
                                                   common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonUnsubscribe.serialize()));

    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(libExternalInputKey->mUnsubscribeResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, requestKeyEventProcessing)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageKeyEventProcessing.serialize()));

    libExternalInputKey->requestKeyEventProcessing(mKeyEventProcessingSecondPartyAppKey,
                                                   mKeyEventProcessingEKeyEvent);
}

TEST_F(libExternalInputKeyTest, subscribeAndroidFwKeyEvents)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    const KeyMessage messageDaemonAndroidFwKeyEvents(
        EKeyCommand::AndroidFwKeyEvent,
        common::pack(m_keyPriorityResident.first, SHORT_PRESS_EVENT));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageAndroidFwKeyEvents.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeAndroidFwKeyEventsResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(messageDaemonAndroidFwKeyEvents.serialize()));
    EXPECT_CALL(*mAndroidFwKeyEventListener.get(), onAndroidFwKeyPress).Times(1);

    libExternalInputKey->subscribeAndroidFwKeyEvents(mAndroidFwKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_NE(nullptr, libExternalInputKey->mIAndroidFwKeyEventListener);
}

TEST_F(libExternalInputKeyTest, subscribeAndroidFwKeyEventsEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    const KeyMessage emptyMessageDaemonAndroidFwKeyEvents(EKeyCommand::AndroidFwKeyEvent,
                                                          common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageAndroidFwKeyEvents.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonAndroidFwKeyEvents.serialize()));
    EXPECT_CALL(*mAndroidFwKeyEventListener.get(), onAndroidFwKeyPress).Times(0);

    libExternalInputKey->subscribeAndroidFwKeyEvents(mAndroidFwKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(nullptr, libExternalInputKey->mIAndroidFwKeyEventListener);
}

TEST_F(libExternalInputKeyTest, subscribeSecondPartyAppKeyEvents)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    const KeyMessage messageDaemonSecondPartyAppKeyEvents(
        EKeyCommand::SecondPartyAppKeyEvent,
        common::pack(m_keyPriorityResident.first, SHORT_PRESS_EVENT));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSecondPartyAppKeyEvents.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeSecondPartyAppKeyEventsResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(messageDaemonSecondPartyAppKeyEvents.serialize()));
    EXPECT_CALL(*mSecondPartyAppKeyEventListener.get(), onSecondPartyAppKeyPress).Times(1);

    libExternalInputKey->subscribeSecondPartyAppKeyEvents(mSecondPartyAppKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_NE(nullptr, libExternalInputKey->mISecondPartyAppKeyEventListener);
}

TEST_F(libExternalInputKeyTest, subscribeSecondPartyAppKeyEventsEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    const KeyMessage emptyMessageDaemonSecondPartyAppKeyEvents(EKeyCommand::SecondPartyAppKeyEvent,
                                                               common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSecondPartyAppKeyEvents.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonSecondPartyAppKeyEvents.serialize()));
    EXPECT_CALL(*mSecondPartyAppKeyEventListener.get(), onSecondPartyAppKeyPress).Times(0);

    libExternalInputKey->subscribeSecondPartyAppKeyEvents(mSecondPartyAppKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(nullptr, libExternalInputKey->mISecondPartyAppKeyEventListener);
}

TEST_F(libExternalInputKeyTest, subscribeLongPress)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeLongPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonLongPressEvent.serialize()));
    EXPECT_CALL(*mKeyLongPressListener.get(), onLongKeyPress).Times(1);

    libExternalInputKey->subscribeKeyLongPress(m_keyPriorityForeground.first,
                                               mKeyLongPressListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeLongPressWithoutListener)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeLongPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonLongPressEvent.serialize()));

    libExternalInputKey->subscribeKeyLongPress(m_keyPriorityForeground.first, nullptr);
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeLongPressEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonLongPressEvent(EKeyCommand::LongPressEvent,
                                                      common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonLongPressEvent.serialize()));
    EXPECT_CALL(*mKeyLongPressListener.get(), onLongKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeKeyLongPress(m_keyPriorityForeground.first,
                                                             mKeyLongPressListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeLongPressNotSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeLongPressResult, common::Error::ERR_FAILED),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonLongPressEvent.serialize()));
    EXPECT_CALL(*mKeyLongPressListener.get(), onLongKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeKeyLongPress(m_keyPriorityForeground.first,
                                                             mKeyLongPressListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeLongPressNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(*mKeyLongPressListener.get(), onLongKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeKeyLongPress(m_keyPriorityForeground.first,
                                                             mKeyLongPressListener.get());

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeShortPress)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeShortPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonShortPressEvent.serialize()));
    EXPECT_CALL(*mKeyShortPressListener.get(), onShortKeyPress).Times(1);

    libExternalInputKey->subscribeKeyShortPress(m_keyPriorityForeground.first,
                                                mKeyShortPressListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeShortPressWithoutListener)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeShortPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonShortPressEvent.serialize()));

    libExternalInputKey->subscribeKeyShortPress(m_keyPriorityForeground.first, nullptr);
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeShortPressEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonShortPressEvent(EKeyCommand::ShortPressEvent,
                                                       common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonShortPressEvent.serialize()));
    EXPECT_CALL(*mKeyShortPressListener.get(), onShortKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeKeyShortPress(m_keyPriorityForeground.first,
                                                              mKeyShortPressListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeShortPressNotSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeShortPressResult, common::Error::ERR_FAILED),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonShortPressEvent.serialize()));
    EXPECT_CALL(*mKeyShortPressListener.get(), onShortKeyPress).Times(0);

    libExternalInputKey->subscribeKeyShortPress(m_keyPriorityForeground.first,
                                                mKeyShortPressListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeShortPressNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(*mKeyShortPressListener.get(), onShortKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeKeyShortPress(m_keyPriorityForeground.first,
                                                              mKeyShortPressListener.get());

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscriberPriorities)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    std::unique_ptr<MockIKeyListener> listener(new MockIKeyListener());
    std::unique_ptr<MockIKeyListener> residentListener(new MockIKeyListener());

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeResident.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(2)
        .WillOnce(Return(m_messageDaemonShortPressResident.serialize()))
        .WillOnce(Return(m_messageDaemonShortPressForeground.serialize()));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*listener.get(), onKeyPress).Times(1);
    EXPECT_CALL(*residentListener.get(), onKeyPress).Times(1);

    libExternalInputKey->subscribeKey(m_keyPriorityResident, residentListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
    libExternalInputKey->subscribeKey(m_keyPriorityForeground, listener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, singleSubscriberLongAndShortPress)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeResident.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeLongPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(2)
        .WillOnce(Return(m_messageDaemonShortPressResident.serialize()))
        .WillOnce(Return(m_messageDaemonLongPressEvent.serialize()));
    EXPECT_CALL(*mKeyListener.get(), onKeyPress).Times(1);
    EXPECT_CALL(*mKeyLongPressListener.get(), onLongKeyPress).Times(1);

    libExternalInputKey->subscribeKey(m_keyPriorityResident, mKeyListener.get());
    libExternalInputKey->subscribeKeyLongPress(m_keyPriorityResident.first,
                                               mKeyLongPressListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, connectValid)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));
    EXPECT_CALL(*mSocketRawPtr, valid()).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_NE(libExternalInputKey->m_stopfd, -1);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotification)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSuspendKeyEventsNotification.serialize()));

    auto result = libExternalInputKey->suspendKeyEventsNotification(m_keyPriorityResident.first);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSuspendKeyEventsNotificationResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotificationEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonSuspendKeyEventsNotification(
        EKeyCommand::SuspendKeyEventsNotificationResult, common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonSuspendKeyEventsNotification.serialize()));

    auto result = libExternalInputKey->suspendKeyEventsNotification(m_keyPriorityResident.first);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSuspendKeyEventsNotificationResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotificationWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSuspendKeyEventsNotification.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSuspendKeyEventsNotificationResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));

    auto result = libExternalInputKey->suspendKeyEventsNotification(m_keyPriorityResident.first);

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotificationNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSuspendKeyEventsNotification.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSuspendKeyEventsNotificationResult,
                               common::Error::ERR_FAILED),
                        Return(true)));

    auto result = libExternalInputKey->suspendKeyEventsNotification(m_keyPriorityResident.first);

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotificationKeyList)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSuspendKeyEventsNotificationList.serialize()));

    auto result = libExternalInputKey->suspendKeyEventsNotification(mKeyList);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSuspendKeyEventsNotificationResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotificationKeyListNotSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSuspendKeyEventsNotificationList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSuspendKeyEventsNotificationResult,
                               common::Error::ERR_FAILED),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSuspendKeyEventsNotificationList.serialize()));

    auto result = libExternalInputKey->suspendKeyEventsNotification(mKeyList);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotificationKeyListEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    const KeyMessage emptyMessageDaemonSuspendKeyEventsNotificationList(
        EKeyCommand::SuspendKeyEventsNotificationListResult, common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonSuspendKeyEventsNotificationList.serialize()));

    auto result = libExternalInputKey->suspendKeyEventsNotification(mKeyList);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSuspendKeyEventsNotificationResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotificationKeyListWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSuspendKeyEventsNotificationList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSuspendKeyEventsNotificationResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));

    auto result = libExternalInputKey->suspendKeyEventsNotification(mKeyList);

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotification)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonResumeKeyEventsNotification.serialize()));

    auto result = libExternalInputKey->resumeKeyEventsNotification(m_keyPriorityResident.first);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mResumeKeyEventsNotificationResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotificationNotResponded)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageResumeKeyEventsNotification.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mResumeKeyEventsNotificationResult,
                               common::Error::ERR_FAILED),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonResumeKeyEventsNotification.serialize()));

    auto result = libExternalInputKey->resumeKeyEventsNotification(m_keyPriorityResident.first);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotificationEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonResumeKeyEventsNotification(
        EKeyCommand::ResumeKeyEventsNotificationResult, common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonResumeKeyEventsNotification.serialize()));

    auto result = libExternalInputKey->resumeKeyEventsNotification(m_keyPriorityResident.first);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mResumeKeyEventsNotificationResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotificationWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageResumeKeyEventsNotification.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mResumeKeyEventsNotificationResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));

    auto result = libExternalInputKey->resumeKeyEventsNotification(m_keyPriorityResident.first);

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotificationList)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonResumeKeyEventsNotificationList.serialize()));

    auto result = libExternalInputKey->resumeKeyEventsNotification(mKeyList);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mResumeKeyEventsNotificationResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotificationListNotResponded)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageResumeKeyEventsNotificationList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mResumeKeyEventsNotificationResult,
                               common::Error::ERR_FAILED),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonResumeKeyEventsNotificationList.serialize()));

    auto result = libExternalInputKey->resumeKeyEventsNotification(mKeyList);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotificationListEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    const KeyMessage emptyMessageDaemonResumeKeyEventsNotificationList(
        EKeyCommand::ResumeKeyEventsNotificationListResult, common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonResumeKeyEventsNotificationList.serialize()));

    auto result = libExternalInputKey->resumeKeyEventsNotification(mKeyList);
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mResumeKeyEventsNotificationResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotificationListWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageResumeKeyEventsNotificationList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mResumeKeyEventsNotificationResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));

    auto result = libExternalInputKey->resumeKeyEventsNotification(mKeyList);

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, subscribeKeyList)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage messageSubscribeKeyList(EKeyCommand::SubscribeList,
                                             common::pack(mKeyPriorityResidentList));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeResidentKeyList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(messageSubscribeKeyList.serialize()));

    auto result =
        libExternalInputKey->subscribeKeyList(mKeyPriorityResidentList, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, subscribeKeyListNotSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage messageSubscribeKeyList(EKeyCommand::SubscribeList,
                                             common::pack(mKeyPriorityResidentList));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeResidentKeyList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_FAILED),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(m_messageUnsubscribeResident.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(messageSubscribeKeyList.serialize()));

    auto result =
        libExternalInputKey->subscribeKeyList(mKeyPriorityResidentList, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeKeyListNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage messageSubscribeKeyList(EKeyCommand::SubscribeList,
                                             common::pack(mKeyPriorityResidentList));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeResidentKeyList.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto result =
        libExternalInputKey->subscribeKeyList(mKeyPriorityResidentList, mKeyListener.get());

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeKeyListWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeResidentKeyList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));

    auto result =
        libExternalInputKey->subscribeKeyList(mKeyPriorityResidentList, mKeyListener.get());

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyLongPressFailed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mUnsubscribeLongPressResult, common::Error::ERR_FAILED),
            Return(true)));

    auto result = libExternalInputKey->unsubscribeKeyLongPress(m_keyPriorityResident.first,
                                                               mKeyLongPressListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyLongNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto result = libExternalInputKey->unsubscribeKeyLongPress(m_keyPriorityResident.first,
                                                               mKeyLongPressListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyLongPressTimeoutSuccess)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mUnsubscribeLongPressResult, common::Error::ERR_SUCCESS),
            Return(true)));

    auto result = libExternalInputKey->unsubscribeKeyLongPress(m_keyPriorityResident.first,
                                                               mKeyLongPressListener.get());
    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyLongPressSuccess)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mUnsubscribeLongPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonLongPressUnsubscribe.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->unsubscribeKeyLongPress(m_keyPriorityForeground.first,
                                                               mKeyLongPressListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onUnsubscribeKeyLongPressResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonUnsubscribeKeyLongPress(
        EKeyCommand::UnsubscribeLongPressResult, common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonUnsubscribeKeyLongPress.serialize()));

    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(libExternalInputKey->mUnsubscribeLongPressResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyShortPressFailed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mUnsubscribeShortPressResult, common::Error::ERR_FAILED),
            Return(true)));

    auto result = libExternalInputKey->unsubscribeKeyShortPress(m_keyPriorityResident.first,
                                                                mKeyShortPressListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyShortNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto result = libExternalInputKey->unsubscribeKeyShortPress(m_keyPriorityResident.first,
                                                                mKeyShortPressListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyShortPressTimeoutSuccess)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mUnsubscribeShortPressResult, common::Error::ERR_SUCCESS),
            Return(true)));

    auto result = libExternalInputKey->unsubscribeKeyShortPress(m_keyPriorityResident.first,
                                                                mKeyShortPressListener.get());
    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, unsubscribeKeyShortPressSuccess)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mUnsubscribeShortPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonShortPressUnsubscribe.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->unsubscribeKeyShortPress(m_keyPriorityResident.first,
                                                                mKeyShortPressListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onUnsubscribeKeyShortPressResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonUnsubscribeKeyShortPress(
        EKeyCommand::UnsubscribeShortPressResult, common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonUnsubscribeKeyShortPress.serialize()));

    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(libExternalInputKey->mUnsubscribeShortPressResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeAllKeyFailed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeAll.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mUnsubscribeResult, common::Error::ERR_FAILED),
                        Return(true)));

    auto subscribeResult =
        libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    auto unsubscribeResult = libExternalInputKey->unsubscribeAllKey();

    EXPECT_EQ(subscribeResult, common::Error::ERR_SUCCESS);
    EXPECT_EQ(unsubscribeResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeAllNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeResident.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeAll.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto subscribeResult =
        libExternalInputKey->subscribeKey(m_keyPriorityResident, mKeyListener.get());
    auto unsubscribeResult = libExternalInputKey->unsubscribeAllKey();

    EXPECT_EQ(subscribeResult, common::Error::ERR_SUCCESS);
    EXPECT_EQ(unsubscribeResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeAllSuccessTimeout)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeResident.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeAll.serialize()))
        .Times(1)
        .WillOnce(
            DoAll(Assign(&libExternalInputKey->mUnsubscribeResult, common::Error::ERR_SUCCESS),
                  Return(true)));

    libExternalInputKey->subscribeKey(m_keyPriorityResident, mKeyListener.get());
    auto result = libExternalInputKey->unsubscribeAllKey();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, unsubscribeAllKeySuccess)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeAll.serialize()))
        .Times(1)
        .WillOnce(
            DoAll(Assign(&libExternalInputKey->mUnsubscribeResult, common::Error::ERR_SUCCESS),
                  Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(2)
        .WillOnce(Return(m_messageDaemonSubscribe.serialize()))
        .WillOnce(Return(m_messageDaemonUnsubscribeAll.serialize()));

    std::thread t1(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto subscribeResult =
        libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    t1.join();

    std::thread t2(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto unsubscribeResult = libExternalInputKey->unsubscribeAllKey();
    t2.join();

    EXPECT_EQ(subscribeResult, common::Error::ERR_SUCCESS);
    EXPECT_EQ(unsubscribeResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onUnsubscribeAllResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonUnsubscribeAll(EKeyCommand::UnsubscribeAllResult,
                                                      common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonUnsubscribeAll.serialize()));

    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(libExternalInputKey->mUnsubscribeResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, requestKeyEventProcessingWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageKeyEventProcessing.serialize()))
        .Times(1)
        .WillOnce(Return(true));

    libExternalInputKey->requestKeyEventProcessing(mKeyEventProcessingSecondPartyAppKey,
                                                   mKeyEventProcessingEKeyEvent);
}

TEST_F(libExternalInputKeyTest, subscribeAndroidFwKeyEventsNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageAndroidFwKeyEvents.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto result =
        libExternalInputKey->subscribeAndroidFwKeyEvents(mAndroidFwKeyEventListener.get());

    EXPECT_NE(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, subscribeAndroidFwKeyEventsNullptr)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageAndroidFwKeyEvents.serialize())).Times(0);

    auto result = libExternalInputKey->subscribeAndroidFwKeyEvents(nullptr);

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeSecondPartyAppKeyEventsNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSecondPartyAppKeyEvents.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto result = libExternalInputKey->subscribeSecondPartyAppKeyEvents(
        mSecondPartyAppKeyEventListener.get());

    EXPECT_NE(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, subscribeSecondPartyAppKeyEventsNullptr)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSecondPartyAppKeyEvents.serialize())).Times(0);

    auto result = libExternalInputKey->subscribeSecondPartyAppKeyEvents(nullptr);

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeKeyDoubleSubscription)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(2)
        .WillRepeatedly(
            DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                  Return(true)));

    auto result1 = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    auto result2 = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());

    EXPECT_EQ(result1, common::Error::ERR_SUCCESS);
    EXPECT_EQ(result2, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onSubscribeResult)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSubscribe.serialize()));

    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onSubscribeResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonSubscribe(EKeyCommand::SubscribeResult,
                                                 common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonSubscribe.serialize()));

    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSubscribeResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, onSubscribeLongPressResult)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonLongPress.serialize()));

    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeLongPressResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onSubscribeLongPressResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonLongPress(EKeyCommand::SubscribeLongPressResult,
                                                 common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonLongPress.serialize()));

    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSubscribeLongPressResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, onSubscribeShortPressResult)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonShortPress.serialize()));

    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeShortPressResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onSubscribeShortPressResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonShortPress(EKeyCommand::SubscribeShortPressResult,
                                                  common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonShortPress.serialize()));

    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSubscribeShortPressResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, onSubscribeAndroidFwKeyEventsResult)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage messageDaemonSubscribeAndroidFwKeyEventsResult(
        EKeyCommand::SubscribeAndroidFwKeyEventsResult, common::pack(common::Error::ERR_SUCCESS));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageAndroidFwKeyEvents.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeAndroidFwKeyEventsResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(messageDaemonSubscribeAndroidFwKeyEventsResult.serialize()));

    auto result =
        libExternalInputKey->subscribeAndroidFwKeyEvents(mAndroidFwKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeAndroidFwKeyEventsResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onSubscribeAndroidFwKeyEventsResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonSubscribeAndroidFwKeyEventsResult(
        EKeyCommand::SubscribeAndroidFwKeyEventsResult, common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageAndroidFwKeyEvents.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonSubscribeAndroidFwKeyEventsResult.serialize()));

    auto result =
        libExternalInputKey->subscribeAndroidFwKeyEvents(mAndroidFwKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSubscribeAndroidFwKeyEventsResult, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, onSubscribeSecondPartyAppKeyEventsResult)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage messageDaemonSubscribeSecondPartyAppKeyEventsResult(
        EKeyCommand::SubscribeSecondPartyAppKeyEventsResult,
        common::pack(common::Error::ERR_SUCCESS));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSecondPartyAppKeyEvents.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeSecondPartyAppKeyEventsResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(messageDaemonSubscribeSecondPartyAppKeyEventsResult.serialize()));

    auto result = libExternalInputKey->subscribeSecondPartyAppKeyEvents(
        mSecondPartyAppKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeSecondPartyAppKeyEventsResult,
              common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onSubscribeSecondPartyAppKeyEventsResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonSubscribeSecondPartyAppKeyEventsResult(
        EKeyCommand::SubscribeSecondPartyAppKeyEventsResult, common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSecondPartyAppKeyEvents.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonSubscribeSecondPartyAppKeyEventsResult.serialize()));

    auto result = libExternalInputKey->subscribeSecondPartyAppKeyEvents(
        mSecondPartyAppKeyEventListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSubscribeSecondPartyAppKeyEventsResult,
              common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, onSubscribeResultNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeForeground.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSubscribe.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->subscribeKey(m_keyPriorityForeground, mKeyListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, subscribeKeyListNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeResidentKeyList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSubscribe.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result =
        libExternalInputKey->subscribeKeyList(mKeyPriorityResidentList, mKeyListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onSubscribeLongPressResultNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeLongPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeLongPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonLongPress.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->subscribeKeyLongPress(m_keyPriorityForeground.first,
                                                             mKeyLongPressListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeLongPressResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onSubscribeShortPressResultNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(m_messageSubscribeShortPress.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeShortPressResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonShortPress.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->subscribeKeyShortPress(m_keyPriorityForeground.first,
                                                              mKeyShortPressListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeShortPressResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, subscribeAndroidFwKeyEventsNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageAndroidFwKeyEvents.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeAndroidFwKeyEventsResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSubscribe.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result =
        libExternalInputKey->subscribeAndroidFwKeyEvents(mAndroidFwKeyEventListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeAndroidFwKeyEventsResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, subscribeSecondPartyAppKeyEventsNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSecondPartyAppKeyEvents.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSubscribeSecondPartyAppKeyEventsResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSubscribe.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->subscribeSecondPartyAppKeyEvents(
        mSecondPartyAppKeyEventListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeSecondPartyAppKeyEventsResult,
              common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotificationNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSuspendKeyEventsNotification.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSuspendKeyEventsNotificationResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSuspendKeyEventsNotification.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->suspendKeyEventsNotification(m_keyPriorityResident.first);
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSuspendKeyEventsNotificationResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, suspendKeyEventsNotificationKeyListNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSuspendKeyEventsNotificationList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mSuspendKeyEventsNotificationResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonSuspendKeyEventsNotificationList.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->suspendKeyEventsNotification(mKeyList);
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSuspendKeyEventsNotificationResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotificationNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageResumeKeyEventsNotification.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mResumeKeyEventsNotificationResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonResumeKeyEventsNotification.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->resumeKeyEventsNotification(m_keyPriorityResident.first);
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mResumeKeyEventsNotificationResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, resumeKeyEventsNotificationListNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageResumeKeyEventsNotificationList.serialize()))
        .Times(1)
        .WillOnce(DoAll(Assign(&libExternalInputKey->mResumeKeyEventsNotificationResult,
                               common::Error::ERR_SUCCESS),
                        Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(m_messageDaemonResumeKeyEventsNotificationList.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->resumeKeyEventsNotification(mKeyList);
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mResumeKeyEventsNotificationResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, waitPolicy)
{
    std::unique_ptr<WaitNotifyPolicy> waitNotifyPolicy(new WaitNotifyPolicy());

    auto start = std::chrono::steady_clock::now();
    auto result = waitNotifyPolicy->wait(sDefaultWaitInterval);
    auto end = std::chrono::steady_clock::now();
    auto duration = std::chrono::duration_cast<std::chrono::milliseconds>(end - start);

    EXPECT_EQ(duration, sDefaultWaitInterval);
    EXPECT_FALSE(result);
}

TEST_F(libExternalInputKeyTest, notifyPolicy)
{
    std::unique_ptr<WaitNotifyPolicy> waitNotifyPolicy(new WaitNotifyPolicy());

    std::thread t(&WaitNotifyPolicy::notify, waitNotifyPolicy.get());
    auto result = waitNotifyPolicy->wait(sDefaultWaitInterval);
    t.join();

    EXPECT_TRUE(result);
}

/**
 * @brief test verifies the flow: subscrube monitor key -> receive key notification -> unsibscribe
 * monitor key -> do not receive key notification -> subscribe and receive notification after new
 * subscription
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKey)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(2)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(3)
        .WillRepeatedly(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));
    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(2);

    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
    libExternalInputKey->unsubscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

/**
 * @brief test verifies subscription two monitor listeners for one key and correct unsubscription
 * one of the listeners
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyTwoListeners)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));  // one call only for first listener to subscribe library
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(2)
        .WillRepeatedly(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(2);
    EXPECT_CALL(*mSecondMonitorListener.get(), onKeyPress).Times(1);

    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mSecondMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
    libExternalInputKey->unsubscribeMonitorKey(mMonitorKeyExmpl, mSecondMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeMonitorKeyWithoutListener)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));

    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, nullptr);
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, subscribeMonitorKeyEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonShortPressEvent(EKeyCommand::MonitorKeyEvent,
                                                       common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonShortPressEvent.serialize()));
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);

    auto result =
        libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

/**
 * @brief test verifies that library doesn't add the listener if the Daemon didn't responce to
 * subscribe request.
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyNotSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_FAILED),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(Return(true));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);

    auto result =
        libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);

    libExternalInputKey->onReadyReadFromDaemon();
}

/**
 * @brief test verifies that the librari doesn't add the listener if writting subscribe message to
 * socket has been failed
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);

    auto result =
        libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());

    EXPECT_EQ(result, common::Error::ERR_FAILED);

    libExternalInputKey->onReadyReadFromDaemon();
}

/**
 * @brief test verifies that library rejects next subscription from the same listener for the same
 * key
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyDoubleSubscription)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    auto result1 =
        libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    auto result2 =
        libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());

    EXPECT_EQ(result1, common::Error::ERR_SUCCESS);
    EXPECT_EQ(result2, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, subscribeMonitorKeyNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonSubscribeMonitorKeyResult.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result =
        libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS);
}

/**
 * @brief if there are no any monitor listeners for any keys, the library must send
 * "subscribeMonitor" command to subscribe itselfs to all keys, and notify this listenerwhen key
 * event received
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeys)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());

    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

/**
 * @brief library must successfully subscribe monitor for all keys and unsubscribe from one key
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysUnsubscribeOneKey)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    // subscribe monitor
    libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);
        libExternalInputKey->onReadyReadFromDaemon();
    }

    // unsubscribe monitor from one key
    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));

    // do not receive notification after unsubscription
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);
    libExternalInputKey->unsubscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

/**
 * @brief if lisbrary is already subscribed for all monitored keys, the second listener must be
 * added to listeners's list and receives the key events, but second subscribe request mustn't be
 * sent to Daemon
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysTwoListeners)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));  // one call only for first listener to subscribe library

    // subscribe and notifies two listeners
    libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    libExternalInputKey->subscribeMonitorAllKeys(mSecondMonitorListener.get());
    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);
        EXPECT_CALL(*mSecondMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);

        libExternalInputKey->onReadyReadFromDaemon();
    }

    // unsubscribe one listener and notify again
    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeMonitorKey.serialize())).Times(0);
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));

    // do not receive notification after unsubscription
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);
    EXPECT_CALL(*mSecondMonitorListener.get(), onKeyPress(mMonitorKeyExmpl, _, _)).Times(1);

    libExternalInputKey->unsubscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();
}

/**
 * @brief test verifies that library won't crash if the listener is nullptr
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysWithoutListener)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));

    libExternalInputKey->subscribeMonitorAllKeys(nullptr);
    libExternalInputKey->onReadyReadFromDaemon();
}

/**
 * @brief test verifies that no notification will be sent to minitor listener if empty data received
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonShortPressEvent(EKeyCommand::MonitorKeyEvent,
                                                       common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonShortPressEvent.serialize()));
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

/**
 * @brief test verifies that library doesn't add the listener if the Daemon didn't responce to
 * subscribe request, and send unsubscribe library from all keys.
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysNotSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(EKey::KEYS_COUNT + 1)  // for subscribe message and unsubscribe keys one by one
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_FAILED),
            Return(true)));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);

    libExternalInputKey->onReadyReadFromDaemon();
}

/**
 * @brief test verifies that the librari doesn't add the listener if writting subscribe message to
 * socket has been failed
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto result = libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);

    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

/**
 * @brief test verifies that library reject next subscription from the same listener for the same
 * key
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysDoubleSubscription)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    auto result1 = libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    auto result2 = libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());

    EXPECT_EQ(result1, common::Error::ERR_SUCCESS);
    EXPECT_EQ(result2, common::Error::ERR_FAILED);
}

/**
 * @brief test verifies that if the monitor listener has been already subscribed for the one key, on
 * subscribeMonitorAllKeys() from this listener it will be subscribed only for all other keys
 * without double subscriptions
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysAlreadySubscribedOneKey)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKeyList.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());

    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

/**
 * @brief if library is already subscribed for some key, on subscribeMonitorAllKeys() it must send
 * "SubscribeMonitorKeyList" request. This test verifies correct handling error on
 * "subscribeMonitorKeyList" sending
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysFailedWithOneKeySubscribedEarlier)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(mKeyListForMonitorSubscription.size() +
               2)  // subscribeKey, subsckibeList, unsubscribe each key when subscribeList failed
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)))  // subscrube key
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_FAILED),
            Return(true)))              // subscribe key list failed
        .WillRepeatedly(Return(true));  // unsubscribe

    // subscribe one listener to all keys, second listener - to key list
    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        if (i != mMonitorKeyExmpl) {
            EXPECT_CALL(*mSocketRawPtr, readAll())
                .Times(1)
                .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

            EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);

            libExternalInputKey->onReadyReadFromDaemon();
        }
        else {
            EXPECT_CALL(*mSocketRawPtr, readAll())
                .Times(1)
                .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

            EXPECT_CALL(*mMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);

            libExternalInputKey->onReadyReadFromDaemon();
        }
    }
}

TEST_F(libExternalInputKeyTest, subscribeMonitorAllKeysNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonSubscribeMonitorKeyResult.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS);
}

/**
 * @brief if there are no any monitor listeners for keys from provided list, the library must send
 * "subscribeMonitorKeyList" command to subscribe itselfs to provided keys, and notify this
 * listenerwhen key event received
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyList)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKeyList.serialize()))
        .Times(1)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                 mMonitorListener.get());

    for (auto key : mKeyListForMonitorSubscription) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[key].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress(key, _, _)).Times(1);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

/**
 * @brief if lisbrary is already subscribed for monitored key\keys, the second listener must be
 * added to listeners's list and receives the key events, but second subscribe request mustn't be
 * sent to Daemon
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyListTwoListeners)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));  // one call only for first listener to subscribe library
    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKeyList.serialize())).Times(0);

    // subscribe one listener to all keys, second listener - to key list
    libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                 mSecondMonitorListener.get());
    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        if (i != mMonitorKeyExmpl) {
            EXPECT_CALL(*mSocketRawPtr, readAll())
                .Times(1)
                .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

            EXPECT_CALL(*mMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);
            EXPECT_CALL(*mSecondMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _))
                .Times(1);

            libExternalInputKey->onReadyReadFromDaemon();
        }
        else {
            EXPECT_CALL(*mSocketRawPtr, readAll())
                .Times(1)
                .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

            EXPECT_CALL(*mMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);
            EXPECT_CALL(*mSecondMonitorListener.get(), onKeyPress).Times(0);

            libExternalInputKey->onReadyReadFromDaemon();
        }
    }
}

/**
 * @brief test verifies that library won't crash if the listener is nullptr
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyListWithoutListener)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKeyList.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));

    libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription, nullptr);
    libExternalInputKey->onReadyReadFromDaemon();
}

/**
 * @brief test verifies that no notification will be sent to minitor listener if empty data received
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyListEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonShortPressEvent(EKeyCommand::MonitorKeyEvent,
                                                       common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKeyList.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonShortPressEvent.serialize()));
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                               mMonitorListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

/**
 * @brief test verifies that library doesn't add the listener if the Daemon didn't responce to
 * subscribe request, and send unsubscribe library from all keys.
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyListNotSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(mKeyListForMonitorSubscription.size() +
               1)  // for subscribe message and unsubscribe keys one by one
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_FAILED),
            Return(true)));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));
    EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);

    auto result = libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                               mMonitorListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);

    libExternalInputKey->onReadyReadFromDaemon();
}

/**
 * @brief test verifies that the librari doesn't add the listener if writting subscribe message to
 * socket has been failed
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyListNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKeyList.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto result = libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                               mMonitorListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);

    for (auto key : mKeyListForMonitorSubscription) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[key].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

/**
 * @brief test verifies that library reject next subscription from the same listener for the same
 * key
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyListDoubleSubscription)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKeyList.serialize()))
        .Times(1)
        .WillRepeatedly(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    auto result1 = libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                                mMonitorListener.get());
    auto result2 = libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                                mMonitorListener.get());

    EXPECT_EQ(result1, common::Error::ERR_SUCCESS);
    EXPECT_EQ(result2, common::Error::ERR_FAILED);
}

/**
 * @brief test verifies that if the monitor listener has been already subscribed for the one key, on
 * subscribeMonitorKeyList() from this listener with previous key it will be subscribed only for all
 * other keys without double subscriptions
 */
TEST_F(libExternalInputKeyTest, subscribeMonitorKeyListAlreadySubscribedOneKey)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    KeyMessage subscribeMessage{EKeyCommand::SubscribeMonitorKey, common::pack(EKey::BROWSE_ENTER)};
    std::vector<EKey> expectedKeyList{mKeyListForMonitorSubscription};
    auto it = std::find(expectedKeyList.begin(), expectedKeyList.end(), EKey::BROWSE_ENTER);
    expectedKeyList.erase(it);
    KeyMessage expectedSubscribeListMessage{EKeyCommand::SubscribeMonitorKeyList,
                                            common::pack(expectedKeyList)};

    EXPECT_CALL(*mSocketRawPtr, write(subscribeMessage.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    EXPECT_CALL(*mSocketRawPtr, write(expectedSubscribeListMessage.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    libExternalInputKey->subscribeMonitorKey(EKey::BROWSE_ENTER, mMonitorListener.get());
    libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                 mMonitorListener.get());

    for (auto key : mKeyListForMonitorSubscription) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[key].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress(key, _, _)).Times(1);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

TEST_F(libExternalInputKeyTest, subscribeMonitorKeyListNotified)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKeyList.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonSubscribeMonitorKeyResult.serialize()));

    std::thread t(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto result = libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                               mMonitorListener.get());
    t.join();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, unsubscribeMonitorKey)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)  // subscribe and unsubscribe
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)))
        .WillRepeatedly(Return(true));

    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));

    EXPECT_CALL(*mMonitorListener.get(), onKeyPress(mMonitorKeyExmpl, _, _)).Times(1);
    libExternalInputKey->onReadyReadFromDaemon();

    libExternalInputKey->unsubscribeMonitorKey(mMonitorKeyExmpl, mSecondMonitorListener.get());

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonMonitorKeyShortPressEvent.serialize()));

    EXPECT_CALL(*mMonitorListener.get(), onKeyPress(mMonitorKeyExmpl, _, _)).Times(1);
    libExternalInputKey->onReadyReadFromDaemon();
}

TEST_F(libExternalInputKeyTest, unsubscribeMonitorKeyFailed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mUnsubscribeMonitorKeyResult, common::Error::ERR_FAILED),
            Return(true)));

    auto result =
        libExternalInputKey->unsubscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeMonitorKeyNotWritten)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(Return(false));

    auto result =
        libExternalInputKey->unsubscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());

    EXPECT_EQ(result, common::Error::ERR_FAILED);
}

TEST_F(libExternalInputKeyTest, unsubscribeMonitorKeySuccessTimeout)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());

    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mUnsubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    auto result =
        libExternalInputKey->unsubscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, unsubscribeMonitorKeySuccess)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, write(mMessageUnsubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mUnsubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(2)
        .WillOnce(Return(mMessageDaemonSubscribeMonitorKeyResult.serialize()))
        .WillOnce(Return(mMessageDaemonUnsubscribeMonitorKeyResult.serialize()));

    std::thread t1(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto subscribeResult =
        libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    t1.join();

    std::thread t2(&TestExternalInputKeyListener::onReadyReadFromDaemon, libExternalInputKey.get());
    auto unsubscribeResult =
        libExternalInputKey->unsubscribeMonitorKey(mMonitorKeyExmpl, mMonitorListener.get());
    t2.join();

    EXPECT_EQ(subscribeResult, common::Error::ERR_SUCCESS);
    EXPECT_EQ(unsubscribeResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onUnsubscribeMonitorKeyResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonUnsubscribe(EKeyCommand::UnsubscribeMonitorResult,
                                                   common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonUnsubscribe.serialize()));

    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(libExternalInputKey->mUnsubscribeMonitorKeyResult, common::Error::ERR_FAILED);
}

/**
 * @brief test verifies the case when there is only one monitor listener for all keys. On
 * unsubscribeAllMonitorKeys the library must unsubscribe itselfs from keys events
 */
TEST_F(libExternalInputKeyTest, unsubscribeMonitorAllKeysOnlyOneListener)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(EKey::KEYS_COUNT + 1)  // subscribe and unsubscribe for each key
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)))
        .WillRepeatedly(Return(true));

    libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);
        libExternalInputKey->onReadyReadFromDaemon();
    }

    libExternalInputKey->unsubscribeMonitorAllKeys(mMonitorListener.get());
    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

/**
 * @brief test verifies the case when there are two monitor listener for all keys. On
 * unsubscribeAllMonitorKeys call from one listener the library mustn't unsubscribe itselfs from
 keys events
 */
TEST_F(libExternalInputKeyTest, unsubscribeMonitorAllKeysTwoListeners)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorAllKeys.serialize()))
        .Times(1)  // only for first listener
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    libExternalInputKey->subscribeMonitorAllKeys(mMonitorListener.get());
    libExternalInputKey->subscribeMonitorAllKeys(mSecondMonitorListener.get());

    libExternalInputKey->unsubscribeMonitorAllKeys(mMonitorListener.get());
    for (int i = EKey::BROWSE_ENTER; i < EKey::KEYS_COUNT; ++i) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[i].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);
        EXPECT_CALL(*mSecondMonitorListener.get(), onKeyPress(static_cast<EKey>(i), _, _)).Times(1);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

/**
 * @brief test verifies the case when unsubscribeMonitorAllKeys is called from not subscribed
 listener
 */
TEST_F(libExternalInputKeyTest, unsubscribeMonitorAllKeysNeverSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_)).Times(0);

    libExternalInputKey->unsubscribeMonitorAllKeys(mMonitorListener.get());
}

/**
 * @brief test verifies the case when there is only one monitor listener for keys from received key
 * list. On unsubscribeMonitorKeyList the library must unsubscribe itselfs from keys events
 */
TEST_F(libExternalInputKeyTest, unsubscribeMonitorKeyListOnlyOneListener)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_))
        .Times(mKeyListForMonitorSubscription.size() + 1)  // subscribe and unsubscribe for each key
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)))
        .WillRepeatedly(Return(true));

    libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                 mMonitorListener.get());
    libExternalInputKey->unsubscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                   mMonitorListener.get());

    for (auto key : mKeyListForMonitorSubscription) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[key].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

/**
 * @brief test verifies the case when there are two monitor listener for keys from list. On
 * unsubscribeMonitorKeyList call from one listener the library mustn't unsubscribe itselfs from
 * keys events
 */
TEST_F(libExternalInputKeyTest, unsubscribeMonitorKeyListTwoListeners)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKeyList.serialize()))
        .Times(1)  // only for first listener
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));

    libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                 mMonitorListener.get());
    libExternalInputKey->subscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                 mSecondMonitorListener.get());

    libExternalInputKey->unsubscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                   mMonitorListener.get());
    for (auto key : mKeyListForMonitorSubscription) {
        EXPECT_CALL(*mSocketRawPtr, readAll())
            .Times(1)
            .WillOnce(Return(mMessageDaemonMonitorAllKeysEvent[key].serialize()));

        EXPECT_CALL(*mMonitorListener.get(), onKeyPress).Times(0);
        EXPECT_CALL(*mSecondMonitorListener.get(), onKeyPress(static_cast<EKey>(key), _, _))
            .Times(1);
        libExternalInputKey->onReadyReadFromDaemon();
    }
}

/**
 * @brief test verifies the case when unsubscribeMonitorKeyList is called from not subscribed
 listener
 */
TEST_F(libExternalInputKeyTest, unsubscribeMonitorKeyListNeverSubscribed)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(_)).Times(0);

    libExternalInputKey->unsubscribeMonitorKeyList(mKeyListForMonitorSubscription,
                                                   mMonitorListener.get());
}

TEST_F(libExternalInputKeyTest, onSubscribeMonitorResult)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));

    EXPECT_CALL(*mSocketRawPtr, write(mMessageSubscribeMonitorKey.serialize()))
        .Times(1)
        .WillOnce(DoAll(
            Assign(&libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS),
            Return(true)));
    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(mMessageDaemonSubscribeMonitorKeyResult.serialize()));

    auto result = libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_SUCCESS);
    EXPECT_EQ(libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_SUCCESS);
}

TEST_F(libExternalInputKeyTest, onSubscribeMonitorResultEmptyData)
{
    EXPECT_CALL(*mSocketRawPtr, connect(_)).Times(1).WillOnce(Return(true));

    std::unique_ptr<TestExternalInputKeyListener> libExternalInputKey(
        new TestExternalInputKeyListener(std::move(mSocket), std::move(mDisconnectExecutor)));
    const KeyMessage emptyMessageDaemonSubscribe(EKeyCommand::SubscribeMonitorResult,
                                                 common::pack(mEmptyData));

    EXPECT_CALL(*mSocketRawPtr, readAll())
        .Times(1)
        .WillOnce(Return(emptyMessageDaemonSubscribe.serialize()));

    auto result = libExternalInputKey->subscribeMonitorKey(mMonitorKeyExmpl, mKeyListener.get());
    libExternalInputKey->onReadyReadFromDaemon();

    EXPECT_EQ(result, common::Error::ERR_FAILED);
    EXPECT_EQ(libExternalInputKey->mSubscribeMonitorKeyResult, common::Error::ERR_FAILED);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
