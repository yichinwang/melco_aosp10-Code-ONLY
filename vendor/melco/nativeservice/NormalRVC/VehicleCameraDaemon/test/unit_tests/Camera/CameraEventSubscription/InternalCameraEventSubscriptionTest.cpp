/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraEventSubscription/InternalCameraEvent/InternalCameraEventSubscription.h"
#include "Camera/CameraEventSubscription/MockIInternalCameraEventChangedListener.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Mock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class InternalCameraEventSubscriptionTest : public ::testing::Test {
protected:
    MockIInternalCameraEventChangedListener mFirstInternalCameraEventListener;
    MockIInternalCameraEventChangedListener mSecondInternalCameraEventListener;
    std::shared_ptr<MockIInternalCameraEventChangedListener> mCameraOptionsStatusSubscription{
        std::make_shared<MockIInternalCameraEventChangedListener>()};
    InternalCameraEventSubscription mInternalCameraEventSubscription{
        mFirstInternalCameraEventListener, mCameraOptionsStatusSubscription};
};

TEST_F(InternalCameraEventSubscriptionTest, add_removeCameraEventListener_test)
{
    EXPECT_CALL(mFirstInternalCameraEventListener, onCameraEvent(_));
    mInternalCameraEventSubscription.addCameraEventListener(mFirstInternalCameraEventListener);

    EXPECT_CALL(mSecondInternalCameraEventListener, onCameraEvent(_));
    mInternalCameraEventSubscription.addCameraEventListener(mSecondInternalCameraEventListener);

    EXPECT_CALL(mFirstInternalCameraEventListener, onCameraEvent(_)).Times(0);
    mInternalCameraEventSubscription.addCameraEventListener(mFirstInternalCameraEventListener);

    mInternalCameraEventSubscription.removeCameraEventListener(mFirstInternalCameraEventListener);
    mInternalCameraEventSubscription.removeCameraEventListener(mFirstInternalCameraEventListener);
}

TEST_F(InternalCameraEventSubscriptionTest, onCameraEvent_test)
{
    EXPECT_CALL(mFirstInternalCameraEventListener, onCameraEvent(_)).WillRepeatedly(Return());
    mInternalCameraEventSubscription.addCameraEventListener(mFirstInternalCameraEventListener);
    mInternalCameraEventSubscription.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::MainCam));
    mInternalCameraEventSubscription.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::MainCam));
    mInternalCameraEventSubscription.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::OptionCam1));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
