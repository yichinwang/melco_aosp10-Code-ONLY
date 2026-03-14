/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_152444_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_152444_H_

#include "Base/Dispatcher/DispatcherFactory.h"
#include "CpuComInteraction/MockICameraDisplayModeNotifier.h"
#include "ServiceProvider/DisplayViewSubscription/CameraDisplayViewSubscription/CameraDisplayViewConverter.h"
#include "ServiceProvider/DisplayViewSynchronizer/CVPMSynchronizer/CVPMDisplayStatusSynchronizer.h"
#include <gtest/gtest.h>

using namespace ::testing;

namespace com::mitsubishielectric::ahu::normalrvc {

class CACDF_152444 : public ::testing::Test {
public:
    CACDF_152444()
        : mCVPMDisplayStatusSynchronizer{mMockICameraDisplayModeNotifier, mDispatcherFactory}
    {
    }

    void checkTRSCStatus()
    {
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_1, ECameraDisplaySts::VIEW_1, ETRSCStatus::STANDBY));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_1, ECameraDisplaySts::VIEW_1, ETRSCStatus::PREACTIVE));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_1, ECameraDisplaySts::VIEW_1, ETRSCStatus::ACTIVE));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_1, ECameraDisplaySts::VIEW_1, ETRSCStatus::SNA));
        ASSERT_FALSE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_1, ECameraDisplaySts::VIEW_1, ETRSCStatus::CALIBRATING));
    }
    void checkDisplayStatus()
    {
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_1, ECameraDisplaySts::VIEW_1, ETRSCStatus::STANDBY));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_1, ECameraDisplaySts::VIEW_12, ETRSCStatus::STANDBY));

        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_2, ECameraDisplaySts::VIEW_1, ETRSCStatus::STANDBY));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_2, ECameraDisplaySts::VIEW_14, ETRSCStatus::STANDBY));

        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_3, ECameraDisplaySts::VIEW_1, ETRSCStatus::STANDBY));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_3, ECameraDisplaySts::VIEW_3, ETRSCStatus::STANDBY));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_3, ECameraDisplaySts::VIEW_13, ETRSCStatus::STANDBY));

        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_4, ECameraDisplaySts::VIEW_1, ETRSCStatus::STANDBY));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_4, ECameraDisplaySts::VIEW_11, ETRSCStatus::STANDBY));

        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_5, ECameraDisplaySts::VIEW_2, ETRSCStatus::STANDBY));

        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_6, ECameraDisplaySts::VIEW_4, ETRSCStatus::STANDBY));

        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_7, ECameraDisplaySts::VIEW_5, ETRSCStatus::STANDBY));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_7, ECameraDisplaySts::VIEW_6, ETRSCStatus::STANDBY));
        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_7, ECameraDisplaySts::VIEW_7, ETRSCStatus::STANDBY));

        ASSERT_TRUE(mCameraDisplayViewConverter.isDisplayStsMatchToCameraDisplayView(
            EDisplayView::VIEW_8, ECameraDisplaySts::VIEW_3, ETRSCStatus::STANDBY));
    }

    void setUpSequence()
    {
        mCVPMDisplayStatusSynchronizer.onCameraEvent(
            {ECameraEvent::ECameraStarted, ECameraTarget::MainCam});
    }

    CameraDisplayViewConverter mCameraDisplayViewConverter;
    DispatcherFactory mDispatcherFactory;
    CVPMDisplayStatusSynchronizer mCVPMDisplayStatusSynchronizer;

    MockICameraDisplayModeNotifier mMockICameraDisplayModeNotifier;
    CameraDisplayViewData mCameraDisplayViewData;
    CameraDisplayViewData mSavedCameraDisplayViewData;
};

TEST_F(CACDF_152444, checkIsDisplayStsMatchToCameraDisplayView)
{
    checkTRSCStatus();
    checkDisplayStatus();
}

TEST_F(CACDF_152444, checkRequestCameraDisplayMode_ConditionsNotFulfilled)
{
    setUpSequence();

    mSavedCameraDisplayViewData.CameraDisplayView = EDisplayView::VIEW_1;
    mCVPMDisplayStatusSynchronizer.onCameraDisplayNotification(mSavedCameraDisplayViewData);

    mCVPMDisplayStatusSynchronizer.requestCameraDisplayMode(ECameraDisplaySts::VIEW_3,
                                                            mSavedCameraDisplayViewData);

    mCameraDisplayViewData.CameraDisplayView = EDisplayView::VIEW_1;
    mCVPMDisplayStatusSynchronizer.onCameraDisplayNotification(mCameraDisplayViewData);
    EXPECT_EQ(mSavedCameraDisplayViewData.CameraDisplayView,
              mCameraDisplayViewData.CameraDisplayView);
}

TEST_F(CACDF_152444, checkRequestCameraDisplayMode_ConditionsFulfilled)
{
    setUpSequence();

    mSavedCameraDisplayViewData.CameraDisplayView = EDisplayView::VIEW_1;
    mCVPMDisplayStatusSynchronizer.onCameraDisplayNotification(mSavedCameraDisplayViewData);

    mCVPMDisplayStatusSynchronizer.requestCameraDisplayMode(ECameraDisplaySts::VIEW_1,
                                                            mSavedCameraDisplayViewData);

    mCameraDisplayViewData.CameraDisplayView = EDisplayView::VIEW_12;
    mCVPMDisplayStatusSynchronizer.onCameraDisplayNotification(mCameraDisplayViewData);
    EXPECT_NE(mSavedCameraDisplayViewData.CameraDisplayView,
              mCameraDisplayViewData.CameraDisplayView);
}

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_152444_H_