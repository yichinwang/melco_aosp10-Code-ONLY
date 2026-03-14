/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/CameraHandler/CameraRequestsQueueHandler.h"
#include "Camera/CameraHandler/MockICameraRequestsHandler.h"
#include "Camera/EventQueue/MockIEventQueue.h"

#include <memory>

using testing::_;
using ::testing::Return;
using std::chrono_literals::operator""ms;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraRequestsQueueHandlerTest : public testing::Test {
protected:
    std::shared_ptr<MockIEventQueue<CameraRequest>> mEventQueue =
        std::make_shared<MockIEventQueue<CameraRequest>>();
    std::shared_ptr<MockICameraRequestsHandler<ECameraRequests>> mRequestHandlerUnit =
        std::make_shared<MockICameraRequestsHandler<ECameraRequests>>();

    CameraRequestsQueueHandler mCameraRequestsQueueHandler{mEventQueue};
    void SetUp() override { ASSERT_TRUE(mRequestHandlerUnit); }

    const ECameraRequests INEXISTENT_EVENT = static_cast<ECameraRequests>(100500);
};

TEST_F(CameraRequestsQueueHandlerTest, addRequestHandler)
{
    {
        testing::InSequence seq;

        EXPECT_CALL(*mEventQueue, getEvent())
            .WillOnce(Return(CameraRequest(ECameraRequests::ECameraClose, ECameraTarget::MainCam)));

        EXPECT_CALL(*mEventQueue, getEvent())
            .WillRepeatedly(Return(CameraRequest(INEXISTENT_EVENT, ECameraTarget::NONE)));
    }
    EXPECT_CALL(*mEventQueue, putEvent(CameraRequest(INEXISTENT_EVENT, ECameraTarget::NONE)))
        .Times(0);

    EXPECT_CALL(*mRequestHandlerUnit, process(ECameraRequests::ECameraClose));
    EXPECT_CALL(*mEventQueue, wakeUp());

    EXPECT_TRUE(
        mCameraRequestsQueueHandler.addRequestHandler(ECameraTarget::MainCam, mRequestHandlerUnit));
    EXPECT_FALSE(
        mCameraRequestsQueueHandler.addRequestHandler(ECameraTarget::NONE, mRequestHandlerUnit));

    std::this_thread::sleep_for(10ms);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
