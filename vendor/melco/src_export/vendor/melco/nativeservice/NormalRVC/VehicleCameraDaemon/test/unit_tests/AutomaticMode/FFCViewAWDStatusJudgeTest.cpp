/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/FFCViewAWDStatusJudge.h"
#include "AutomaticMode/MockIFFCViewAWD4LOListener.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

class FFCViewAWDStatusJudgeTest : public ::testing::Test {
protected:
    MockIFFCViewAWD4LOListener mListener;
    std::unique_ptr<FFCViewAWDStatusJudge> mFFCViewAWDStatusJudge{new FFCViewAWDStatusJudge};
};

TEST_F(FFCViewAWDStatusJudgeTest, NonFFC4LO_AND_NonFFCnon4LO)
{
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFC4LO));
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFCnon4LO));

    mFFCViewAWDStatusJudge->addListener(mListener);
    mFFCViewAWDStatusJudge->onAWDStatusChanged(EAWDStatus::LO_4);
    mFFCViewAWDStatusJudge->onAWDStatusChanged(EAWDStatus::HI_4);
}

TEST_F(FFCViewAWDStatusJudgeTest, NonFFC4LO_AND_VIEW_8)
{
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFC4LO));
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFCnon4LO)).Times(0);

    mFFCViewAWDStatusJudge->addListener(mListener);
    mFFCViewAWDStatusJudge->onAWDStatusChanged(EAWDStatus::LO_4);

    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_8;
    mFFCViewAWDStatusJudge->onCameraDisplayNotification(data);
}

TEST_F(FFCViewAWDStatusJudgeTest, NonFFCNon4LO)
{
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFC4LO));
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFCnon4LO));

    mFFCViewAWDStatusJudge->addListener(mListener);
    mFFCViewAWDStatusJudge->onAWDStatusChanged(EAWDStatus::LO_4);
    mFFCViewAWDStatusJudge->onAWDStatusChanged(EAWDStatus::HI_4);

    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFCnon4LO)).Times(0);

    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_7;
    mFFCViewAWDStatusJudge->onCameraDisplayNotification(data);
}

TEST_F(FFCViewAWDStatusJudgeTest, onAWDStatusChanged_same_status)
{
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFC4LO));
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFCnon4LO));
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::FFC4LO));

    mFFCViewAWDStatusJudge->addListener(mListener);
    mFFCViewAWDStatusJudge->onAWDStatusChanged(EAWDStatus::LO_4);

    InternalCameraEvent mainCameraStarted{ECameraEvent::ECameraStarted, ECameraTarget::MainCam};
    mFFCViewAWDStatusJudge->onCameraEvent(mainCameraStarted);

    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_8;
    mFFCViewAWDStatusJudge->onCameraDisplayNotification(data);

    ::testing::Mock::VerifyAndClearExpectations(&mFFCViewAWDStatusJudge);

    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::FFC4LO)).Times(0);

    mFFCViewAWDStatusJudge->onAWDStatusChanged(EAWDStatus::LO_4);
    mFFCViewAWDStatusJudge->onCameraDisplayNotification(data);
}

TEST_F(FFCViewAWDStatusJudgeTest, onFFC4LOModeChanged_to_4LO_and_back)
{
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFC4LO));
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFCnon4LO));
    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::FFC4LO));

    mFFCViewAWDStatusJudge->addListener(mListener);
    mFFCViewAWDStatusJudge->onAWDStatusChanged(EAWDStatus::LO_4);

    InternalCameraEvent mainCameraStarted{ECameraEvent::ECameraStarted, ECameraTarget::MainCam};
    mFFCViewAWDStatusJudge->onCameraEvent(mainCameraStarted);

    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_8;
    mFFCViewAWDStatusJudge->onCameraDisplayNotification(data);

    ::testing::Mock::VerifyAndClearExpectations(&mFFCViewAWDStatusJudge);

    EXPECT_CALL(mListener, onFFCViewAWD4LOStatusChanged(EFFC4LO::FFCNon4LO));

    mFFCViewAWDStatusJudge->onAWDStatusChanged(EAWDStatus::NEUTRAL);
    mFFCViewAWDStatusJudge->onCameraDisplayNotification(data);
}
