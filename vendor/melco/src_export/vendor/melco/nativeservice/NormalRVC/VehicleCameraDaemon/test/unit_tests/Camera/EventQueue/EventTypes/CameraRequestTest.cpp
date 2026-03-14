/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/EventQueue/EventTypes/CameraRequest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraRequestTest : public ::testing::Test {
protected:
    void SetUp() override {}
    CameraRequest mCameraRequest{ECameraRequests::ECameraOpen, ECameraTarget::MainCam};
};

TEST_F(CameraRequestTest, operators)
{
    CameraRequest mFirstCameraRequest{ECameraRequests::ECameraStart, ECameraTarget::MainCam};
    CameraRequest mSecondCameraRequest{mCameraRequest};
    CameraRequest mThirdCameraRequest{ECameraRequests::ECameraStart, ECameraTarget::NONE};
    EXPECT_TRUE(mFirstCameraRequest != mCameraRequest);
    EXPECT_FALSE(mSecondCameraRequest != mCameraRequest);
    EXPECT_TRUE(mSecondCameraRequest == mCameraRequest);
    EXPECT_FALSE(mFirstCameraRequest == mSecondCameraRequest);
    EXPECT_FALSE(mFirstCameraRequest == mThirdCameraRequest);
    EXPECT_FALSE(mSecondCameraRequest < mCameraRequest);
    EXPECT_TRUE(mSecondCameraRequest < mThirdCameraRequest);
    EXPECT_FALSE(mFirstCameraRequest < mSecondCameraRequest);
}

TEST_F(CameraRequestTest, getters)
{
    CameraRequest mFirstCameraRequest{ECameraRequests::ECameraStart, ECameraTarget::MainCam};
    CameraRequest mSecondCameraRequest{mCameraRequest};

    EXPECT_EQ(mSecondCameraRequest.getCamera(), mFirstCameraRequest.getCamera());
    EXPECT_EQ(mSecondCameraRequest.getRequest(), mCameraRequest.getRequest());
    EXPECT_NE(mSecondCameraRequest.getRequest(), mFirstCameraRequest.getRequest());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
