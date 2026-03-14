/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ManualMode/DTVController.h"
#include "Base/MockISynchronizer.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "CpuComInteraction/DisplayView/MockICameraDisplayNotificationListener.h"

#include <gtest/gtest.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::NiceMock;
using testing::Return;

class DTVControllerTest : public testing::Test {
protected:
    void SetUp() override
    {
        ON_CALL(mSynchronizer, runTask(_, _)).WillByDefault(Return(true));
        ON_CALL(*mManualControl, enable()).WillByDefault(Return(true));

        mDtvController.addListener(mListener);
        ASSERT_TRUE(mManualControl);
    }

    std::shared_ptr<MockICameraActor> mManualControl{new MockICameraActor};
    NiceMock<MockISynchronizer<CameraDisplayViewData>> mSynchronizer;
    MockICameraDisplayNotificationListener mListener;

    DTVController mDtvController{mManualControl, mSynchronizer};
};

TEST_F(DTVControllerTest, Success_Start)
{
    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_4;

    EXPECT_CALL(mListener, onCameraDisplayNotification(data)).Times(1);

    mDtvController.onCameraLaunchButton(ELaunchButtonStatus::PRESSED);
    mDtvController.onCameraDisplayNotification(data);
}

TEST_F(DTVControllerTest, Success_Start_Double)
{
    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_4;

    EXPECT_CALL(mListener, onCameraDisplayNotification(data)).Times(1);

    mDtvController.onCameraLaunchButton(ELaunchButtonStatus::PRESSED);
    mDtvController.onCameraDisplayNotification(data);

    mDtvController.onCameraLaunchButton(ELaunchButtonStatus::PRESSED);
    mDtvController.onCameraDisplayNotification(data);
}

TEST_F(DTVControllerTest, Success_Start_DoublePressed)
{
    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_4;

    EXPECT_CALL(mListener, onCameraDisplayNotification(data)).Times(1);

    mDtvController.onCameraLaunchButton(ELaunchButtonStatus::PRESSED);
    mDtvController.onCameraLaunchButton(ELaunchButtonStatus::PRESSED);
    mDtvController.onCameraDisplayNotification(data);
}

TEST_F(DTVControllerTest, Success_Start_DoubleView)
{
    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_4;

    EXPECT_CALL(mListener, onCameraDisplayNotification(data)).Times(1);

    mDtvController.onCameraLaunchButton(ELaunchButtonStatus::PRESSED);
    mDtvController.onCameraDisplayNotification(data);
    mDtvController.onCameraDisplayNotification(data);
}

TEST_F(DTVControllerTest, Fail_Start_Timeout)
{
    EXPECT_CALL(mSynchronizer, runTask(_, _)).WillOnce(Return(false));
    EXPECT_CALL(*mManualControl, enable()).Times(0);
    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_4;

    EXPECT_CALL(mListener, onCameraDisplayNotification(data)).Times(0);

    mDtvController.onCameraLaunchButton(ELaunchButtonStatus::PRESSED);
    mDtvController.onCameraDisplayNotification(data);
}

TEST_F(DTVControllerTest, Fail_Start_WrongDisplayView)
{
    EXPECT_CALL(mSynchronizer, runTask(_, _)).WillOnce(Return(false));
    EXPECT_CALL(*mManualControl, enable()).Times(0);
    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_4;

    EXPECT_CALL(mListener, onCameraDisplayNotification(data)).Times(0);

    mDtvController.onCameraLaunchButton(ELaunchButtonStatus::PRESSED);

    data.CameraDisplayView = EDisplayView::VIEW_3;

    mDtvController.onCameraDisplayNotification(data);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
