/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/DisplayViewSynchronizer/CameraDisplayViewSynchronizer/CameraDisplayViewSynchronizer.h"
#include "CpuComInteraction/DisplayView/MockICameraDisplayNotificationListener.h"
#include "ServiceProvider/DisplayViewSynchronizer/MockIDisplayStatusSynchronizer.h"

#include <com/mitsubishielectric/ahu/normalrvc/BnNormalRVCService.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::DoAll;
using testing::Return;
using testing::SetArgReferee;
using testing::Values;

struct DisplayParamsMatcher {
    int32_t CAMERA_VIEW;
    ECameraDisplaySts DISPLAY_STS;
    EDisplayView DISPLAY_VIEW;
};

class CameraDisplayViewSynchronizerTest : public ::testing::TestWithParam<DisplayParamsMatcher> {
protected:
    void SetUp() override
    {
        ASSERT_TRUE(mDisplayStatusSynchronizer);
        mCameraDisplayViewSynchronizer.addListener(mDisplayViewChangeListener);
    }
    std::shared_ptr<MockIDisplayStatusSynchronizer<ECameraDisplaySts, CameraDisplayViewData>>
        mDisplayStatusSynchronizer{
            new MockIDisplayStatusSynchronizer<ECameraDisplaySts, CameraDisplayViewData>};

    MockICameraDisplayNotificationListener mDisplayViewChangeListener;
    CameraDisplayViewSynchronizer mCameraDisplayViewSynchronizer{mDisplayStatusSynchronizer};
};

INSTANTIATE_TEST_CASE_P(
    DisplayParamsMatcherInstantiate,
    CameraDisplayViewSynchronizerTest,
    Values(DisplayParamsMatcher{INormalRVCService::CAMERA_VIEW_REAR, ECameraDisplaySts::VIEW_2,
                                EDisplayView::VIEW_5},
           DisplayParamsMatcher{INormalRVCService::CAMERA_VIEW_FRONT_FACING,
                                ECameraDisplaySts::VIEW_3, EDisplayView::VIEW_8},
           DisplayParamsMatcher{INormalRVCService::CAMERA_VIEW_SURROUND, ECameraDisplaySts::VIEW_1,
                                EDisplayView::VIEW_1},
           DisplayParamsMatcher{INormalRVCService::CAMERA_VIEW_CHMSL, ECameraDisplaySts::VIEW_4,
                                EDisplayView::VIEW_6},
           DisplayParamsMatcher{INormalRVCService::CAMERA_VIEW_TRG, ECameraDisplaySts::VIEW_5,
                                EDisplayView::VIEW_7},
           DisplayParamsMatcher{INormalRVCService::CAMERA_VIEW_LEFT, ECameraDisplaySts::VIEW_6,
                                EDisplayView::VIEW_7},
           DisplayParamsMatcher{INormalRVCService::CAMERA_VIEW_RIGHT, ECameraDisplaySts::VIEW_7,
                                EDisplayView::VIEW_7}));

TEST_P(CameraDisplayViewSynchronizerTest, requestView_successfulRequests)
{
    DisplayParamsMatcher params = GetParam();
    CameraDisplayViewData data;
    data.CameraDisplayView = params.DISPLAY_VIEW;
    EXPECT_CALL(*mDisplayStatusSynchronizer, requestCameraDisplayMode(params.DISPLAY_STS, _))
        .WillOnce(DoAll(SetArgReferee<1>(data), Return(SynchronizerResultStatus::True)));

    EXPECT_CALL(mDisplayViewChangeListener, onCameraDisplayNotification(data));
    EXPECT_TRUE(mCameraDisplayViewSynchronizer.requestView(params.CAMERA_VIEW));
}

TEST_P(CameraDisplayViewSynchronizerTest, requestView_timeout)
{
    DisplayParamsMatcher params = GetParam();
    CameraDisplayViewData data;
    data.CameraDisplayView = params.DISPLAY_VIEW;
    EXPECT_CALL(*mDisplayStatusSynchronizer, requestCameraDisplayMode(params.DISPLAY_STS, _))
        .WillOnce(Return(SynchronizerResultStatus::Timeout));

    EXPECT_CALL(mDisplayViewChangeListener, onCameraDisplayNotification(data));
    EXPECT_TRUE(mCameraDisplayViewSynchronizer.requestView(params.CAMERA_VIEW));
}

TEST_F(CameraDisplayViewSynchronizerTest, requestView_wrongView)
{
    auto wrongView = -1;

    EXPECT_CALL(*mDisplayStatusSynchronizer, requestCameraDisplayMode(_, _)).Times(0);
    EXPECT_CALL(mDisplayViewChangeListener, onCameraDisplayNotification(_)).Times(0);
    EXPECT_FALSE(mCameraDisplayViewSynchronizer.requestView(wrongView));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
