/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <chrono>
#include <gtest/gtest.h>
#include <thread>
#include <vector>

#include "Camera/ECameraTarget.h"
#include "Camera/EventQueue/EventQueue.h"
#include "Camera/EventQueue/EventTypes/CameraRequest.h"
#include "Camera/EventQueue/EventTypes/ECameraEvent.h"
#include "Camera/EventQueue/EventTypes/ECameraRequests.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEvent.h"

using namespace testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::vector<ECameraEvent> cameraEvents{
    ECameraEvent::ECameraActivated,   ECameraEvent::ECameraActivatedManually,
    ECameraEvent::ECameraOpened,      ECameraEvent::ECameraStarted,
    ECameraEvent::ECameraDeactivated, ECameraEvent::ECameraClosed,
    ECameraEvent::ECameraStopped,     ECameraEvent::ECameraStopChatteringActivated};

std::vector<ECameraRequests> cameraRequests{
    ECameraRequests::ECameraStart,
    ECameraRequests::ECameraStop,
};

class EventQueueTest : public Test {
protected:
    void SetUp() override {}

    EventQueue<ECameraEvent> mCameraEventQueue;
    EventQueue<ECameraRequests> mCameraRequestQueue;
};

TEST_F(EventQueueTest, CameraEventQueueTestWriteRead)
{
    for (const auto ce : cameraEvents) {
        mCameraEventQueue.putEvent(ce);
    }

    for (const auto ce : cameraEvents) {
        ASSERT_EQ(ce, mCameraEventQueue.getEvent());
    }
}

TEST_F(EventQueueTest, DISABLED_CameraEventQueueTestReadWrite)
{
    auto sleepFor = std::chrono::milliseconds(100);

    // thread for put events with some delay
    std::thread producer([&]() {
        for (const auto ce : cameraEvents) {
            std::this_thread::sleep_for(sleepFor);
            mCameraEventQueue.putEvent(ce);
        }
    });

    for (auto ce : cameraEvents) {
        ASSERT_EQ(ce, mCameraEventQueue.getEvent());
    }

    producer.join();
}

TEST_F(EventQueueTest, CameraRequestQueueTestWriteRead)
{
    for (auto ce : cameraRequests) {
        mCameraRequestQueue.putEvent(ce);
    }

    for (auto ce : cameraRequests) {
        ASSERT_EQ(ce, mCameraRequestQueue.getEvent());
    }
}

TEST_F(EventQueueTest, DISABLED_ameraRequestQueueTestReadWrite)
{
    auto sleepFor = std::chrono::milliseconds(100);

    // thread for put events with some delay
    std::thread producer([&]() {
        for (const auto ce : cameraRequests) {
            std::this_thread::sleep_for(sleepFor);
            mCameraRequestQueue.putEvent(ce);
        }
    });

    for (auto ce : cameraRequests) {
        ASSERT_EQ(ce, mCameraRequestQueue.getEvent());
    }

    producer.join();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
