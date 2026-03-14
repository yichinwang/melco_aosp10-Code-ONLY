/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraEventSubscription/CameraEventSubscription.h"
#include "Camera/CameraEventSubscription/InternalCameraEvent/InternalCameraEventSubscription.h"
#include "Camera/CameraEventSubscription/MockICameraEventChangedListener.h"
#include "Camera/CameraEventSubscription/MockIInternalCameraEventChangedListener.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Mock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraEventSubscriptionTest : public ::testing::Test {
protected:
    MockIInternalCameraEventChangedListener mInternalCameraEventChangedListener;
    MockICameraEventChangedListener mCameraEventChangedListener;
    CameraEventSubscription mCameraEventSubscription;
};

TEST_F(CameraEventSubscriptionTest, addCameraEventListener_test)
{
    EXPECT_CALL(mCameraEventChangedListener, onCameraEvent(ECameraEvent::EDefault));
    mCameraEventSubscription.addCameraEventListener(mCameraEventChangedListener);

    EXPECT_CALL(mCameraEventChangedListener, onCameraEvent(_)).Times(0);
    mCameraEventSubscription.addCameraEventListener(mCameraEventChangedListener);
}

TEST_F(CameraEventSubscriptionTest, removeCameraEventListener_test)
{
    EXPECT_CALL(mCameraEventChangedListener, onCameraEvent(ECameraEvent::EDefault));
    mCameraEventSubscription.addCameraEventListener(mCameraEventChangedListener);

    mCameraEventSubscription.removeCameraEventListener(mCameraEventChangedListener);
    mCameraEventSubscription.removeCameraEventListener(mCameraEventChangedListener);
}

TEST_F(CameraEventSubscriptionTest, onCameraEvent_test)
{
    EXPECT_CALL(mCameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraStarted)).Times(2);
    EXPECT_CALL(mCameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraActivated));
    EXPECT_CALL(mCameraEventChangedListener, onCameraEvent(ECameraEvent::EDefault));

    mCameraEventSubscription.addCameraEventListener(mCameraEventChangedListener);
    mCameraEventSubscription.onCameraEvent(ECameraEvent::ECameraStarted);
    mCameraEventSubscription.onCameraEvent(ECameraEvent::ECameraStarted);
    mCameraEventSubscription.onCameraEvent(ECameraEvent::ECameraActivated);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com