/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraEventSubscription/ImageShown/CameraImageShownSubscription.h"
#include "Camera/CameraEventSubscription/ImageShown/MockICameraImageShownEventListener.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Mock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraImageShownSubscriptionTest : public ::testing::Test {
protected:
    MockICameraImageShownEventListener mCameraImageShownEventListener;
    CameraImageShownSubscription mCameraImageShownSubscription;
};

TEST_F(CameraImageShownSubscriptionTest, add_removeCameraEventListener_test)
{
    EXPECT_CALL(mCameraImageShownEventListener, onCameraImageShown(_));
    mCameraImageShownSubscription.addCameraEventListener(mCameraImageShownEventListener);

    EXPECT_CALL(mCameraImageShownEventListener, onCameraImageShown(_)).Times(0);
    mCameraImageShownSubscription.addCameraEventListener(mCameraImageShownEventListener);

    mCameraImageShownSubscription.removeCameraEventListener(mCameraImageShownEventListener);
    mCameraImageShownSubscription.removeCameraEventListener(mCameraImageShownEventListener);
}

TEST_F(CameraImageShownSubscriptionTest, onCameraImageShown_test)
{
    EXPECT_CALL(mCameraImageShownEventListener, onCameraImageShown(ECameraTarget::MainCam));
    EXPECT_CALL(mCameraImageShownEventListener, onCameraImageShown(ECameraTarget::NONE));

    mCameraImageShownSubscription.addCameraEventListener(mCameraImageShownEventListener);
    mCameraImageShownSubscription.onCameraImageShown(ECameraTarget::MainCam);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com