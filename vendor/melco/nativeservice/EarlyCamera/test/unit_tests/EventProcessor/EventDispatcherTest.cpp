/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/EventDispatcher.h"
#include "EventProcessor/EventDispatcherStopper.h"
#include "EventProcessor/InternalEventPusher.h"
#include "EventProcessor/MockIInternalEventListener.h"

#include <condition_variable>
#include <gtest/gtest.h>
#include <mutex>
#include <thread>
#include <vector>

namespace {
const int cWaitingForMessageTestTimeout = 200;

using com::mitsubishielectric::ahu::earlycamera::EInternalEvent;

// For breaking message loop the last event in vector should be Terminate
const std::vector<EInternalEvent> internalEvents{EInternalEvent::CameraOff,
                                                 EInternalEvent::CameraOn,
                                                 EInternalEvent::QCarCamSignalLost,
                                                 EInternalEvent::QCarCamSignalValid,
                                                 EInternalEvent::QCarCamStartFailed,
                                                 EInternalEvent::QCarCamError,
                                                 EInternalEvent::BootDaemonSubscribed,
                                                 EInternalEvent::ScreenOn,
                                                 EInternalEvent::ScreenOff,
                                                 EInternalEvent::EventDispatcherStopped,
                                                 EInternalEvent::UndefinedEvent,
                                                 EInternalEvent::Terminate};
}  // namespace

using ::testing::Invoke;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class EventDispatcherTest : public ::testing::Test {
public:
    EventDispatcherTest() {}
    ~EventDispatcherTest() {}

    void SetUp() override
    {
        mEventDispatcher = std::make_shared<EventDispatcher>();
        ASSERT_NE(mEventDispatcher, nullptr);

        mListener = std::make_shared<MockIInternalEventListener>();
        ASSERT_NE(mListener, nullptr);

        mPusher = std::make_shared<InternalEventPusher>(mEventDispatcher);
        ASSERT_NE(mPusher, nullptr);

        mDispatcherStopper = std::make_shared<EventDispatcherStopper>(mEventDispatcher);
        ASSERT_NE(mDispatcherStopper, nullptr);

        EXPECT_TRUE(mEventDispatcher->addListener(*mListener));

        EXPECT_TRUE(mEventDispatcher->addListener(*mDispatcherStopper));

        mDone = false;

        mThread = std::make_unique<std::thread>([this]() {
            mDispatcherStopper->start();
            mEventDispatcher->start();
        });

        ASSERT_NE(mThread, nullptr);

        std::this_thread::sleep_for(std::chrono::milliseconds(cWaitingForMessageTestTimeout));
    }

    void TearDown() override
    {
        EXPECT_TRUE(mEventDispatcher->removeListener(*mListener));
        mDispatcherStopper->stop();

        if (mThread && mThread->joinable()) {
            mThread->join();
            mThread.reset();
        }
    }

protected:
    std::shared_ptr<EventDispatcher> mEventDispatcher;
    std::shared_ptr<MockIInternalEventListener> mListener;
    std::shared_ptr<InternalEventPusher> mPusher;
    std::shared_ptr<EventDispatcherStopper> mDispatcherStopper;
    std::unique_ptr<std::thread> mThread;

    std::mutex mMutex;
    std::condition_variable mCondVar;
    bool mDone;
};

TEST_F(EventDispatcherTest, Terminate_event_pushed)
{
    bool firstChecking{true};

    EXPECT_CALL(*mListener, onInternalEvent(EInternalEvent::Terminate))
        .Times(1)
        .WillOnce(Invoke([this](EInternalEvent) -> void {
            std::lock_guard<std::mutex> lock(mMutex);
            mDone = true;
            mCondVar.notify_one();
        }));

    std::unique_lock<std::mutex> lock(mMutex);
    EXPECT_TRUE(mCondVar.wait_for(lock, std::chrono::milliseconds(cWaitingForMessageTestTimeout),
                                  [this, &firstChecking] {
                                      if (firstChecking) {
                                          mPusher->pushEvent(EInternalEvent::Terminate);
                                          firstChecking = false;
                                      }
                                      return mDone;
                                  }));
}

TEST_F(EventDispatcherTest, list_of_events_pushed)
{
    for (auto event : internalEvents) {
        bool firstChecking{true};
        mDone = false;

        EXPECT_CALL(*mListener, onInternalEvent(event))
            .Times(1)
            .WillOnce(Invoke([this](EInternalEvent) -> void {
                std::lock_guard<std::mutex> lock(mMutex);
                mDone = true;
                mCondVar.notify_one();
            }));

        std::unique_lock<std::mutex> lock(mMutex);
        EXPECT_TRUE(mCondVar.wait_for(lock,
                                      std::chrono::milliseconds(cWaitingForMessageTestTimeout),
                                      [this, event, &firstChecking] {
                                          if (firstChecking) {
                                              mPusher->pushEvent(event);
                                              firstChecking = false;
                                          }
                                          return mDone;
                                      }));
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
