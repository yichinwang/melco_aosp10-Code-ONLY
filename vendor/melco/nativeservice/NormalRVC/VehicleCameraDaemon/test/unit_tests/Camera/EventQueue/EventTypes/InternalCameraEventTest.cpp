/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/EventQueue/EventTypes/InternalCameraEvent.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class InternalCameraEventTest : public ::testing::Test {
protected:
    void SetUp() override {}
    InternalCameraEvent mInternalCameraEvent{ECameraEvent::ECameraOpened, ECameraTarget::MainCam};
};

TEST_F(InternalCameraEventTest, operators)
{
    InternalCameraEvent mFirstInternalCameraEvent{ECameraEvent::ECameraStarted,
                                                  ECameraTarget::MainCam};
    InternalCameraEvent mSecondInternalCameraEvent{mInternalCameraEvent};

    InternalCameraEvent mThirdInternalCameraEvent{ECameraEvent::ECameraStarted,
                                                  ECameraTarget::NONE};
    EXPECT_TRUE(mFirstInternalCameraEvent != mInternalCameraEvent);
    EXPECT_FALSE(mSecondInternalCameraEvent != mInternalCameraEvent);
    EXPECT_TRUE(mSecondInternalCameraEvent == mInternalCameraEvent);
    EXPECT_FALSE(mFirstInternalCameraEvent == mSecondInternalCameraEvent);
    EXPECT_FALSE(mSecondInternalCameraEvent < mInternalCameraEvent);
    EXPECT_TRUE(mSecondInternalCameraEvent < mThirdInternalCameraEvent);
    EXPECT_FALSE(mFirstInternalCameraEvent < mSecondInternalCameraEvent);
}

TEST_F(InternalCameraEventTest, getters)
{
    InternalCameraEvent mFirstInternalCameraEvent{ECameraEvent::ECameraStarted,
                                                  ECameraTarget::MainCam};
    InternalCameraEvent mSecondInternalCameraEvent{mInternalCameraEvent};

    EXPECT_EQ(mSecondInternalCameraEvent.getCamera(), mFirstInternalCameraEvent.getCamera());
    EXPECT_EQ(mSecondInternalCameraEvent.getEvent(), mInternalCameraEvent.getEvent());
    EXPECT_NE(mSecondInternalCameraEvent.getEvent(), mFirstInternalCameraEvent.getEvent());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
