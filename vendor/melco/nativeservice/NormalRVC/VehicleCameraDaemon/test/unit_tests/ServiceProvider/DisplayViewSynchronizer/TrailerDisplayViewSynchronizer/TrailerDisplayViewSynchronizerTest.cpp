/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/DisplayViewSynchronizer/TrailerDisplayViewSynchronizer/TrailerDisplayViewSynchronizer.h"
#include "CpuComInteraction/DisplayView/MockITrailerDisplayNotificationListener.h"
#include "ServiceProvider/DisplayViewSynchronizer/MockIDisplayStatusSynchronizer.h"

#include <com/mitsubishielectric/ahu/normalrvc/BnCameraOptionsManager.h>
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
    ETrailerViewReq DISPLAY_STS;
    ETrailerDisplayView DISPLAY_VIEW;
};

class TrailerDisplayViewSynchronizerTest : public ::testing::TestWithParam<DisplayParamsMatcher> {
protected:
    void SetUp() override
    {
        ASSERT_TRUE(mTrailerStatusSynchronizer);
        mTrailerViewSynchronizer.addListener(mTrailerViewChangeListener);
    }
    std::shared_ptr<MockIDisplayStatusSynchronizer<ETrailerViewReq, TrailerDisplayViewData>>
        mTrailerStatusSynchronizer{
            new MockIDisplayStatusSynchronizer<ETrailerViewReq, TrailerDisplayViewData>};

    MockITrailerDisplayNotificationListener mTrailerViewChangeListener;
    TrailerDisplayViewSynchronizer mTrailerViewSynchronizer{mTrailerStatusSynchronizer};
};

INSTANTIATE_TEST_CASE_P(
    DisplayParamsMatcherInstantiate,
    TrailerDisplayViewSynchronizerTest,
    Values(DisplayParamsMatcher{ICameraOptionsManager::TRAILER_VIEW_SURROUND,
                                ETrailerViewReq::VIEW_1, ETrailerDisplayView::VIEW_1},
           DisplayParamsMatcher{ICameraOptionsManager::TRAILER_VIEW_SURROUND,
                                ETrailerViewReq::VIEW_1, ETrailerDisplayView::VIEW_2},
           DisplayParamsMatcher{ICameraOptionsManager::TRAILER_VIEW_SURROUND,
                                ETrailerViewReq::VIEW_1, ETrailerDisplayView::VIEW_3},
           DisplayParamsMatcher{ICameraOptionsManager::TRAILER_VIEW_SURROUND,
                                ETrailerViewReq::VIEW_1, ETrailerDisplayView::VIEW_4},
           DisplayParamsMatcher{ICameraOptionsManager::TRAILER_VIEW_REAR, ETrailerViewReq::VIEW_2,
                                ETrailerDisplayView::VIEW_5},
           DisplayParamsMatcher{ICameraOptionsManager::TRAILER_VIEW_FRONT, ETrailerViewReq::VIEW_3,
                                ETrailerDisplayView::VIEW_6},
           DisplayParamsMatcher{ICameraOptionsManager::TRAILER_VIEW_LEFT, ETrailerViewReq::VIEW_4,
                                ETrailerDisplayView::VIEW_7},
           DisplayParamsMatcher{ICameraOptionsManager::TRAILER_VIEW_RIGHT, ETrailerViewReq::VIEW_5,
                                ETrailerDisplayView::VIEW_8}));

TEST_P(TrailerDisplayViewSynchronizerTest, requestView_successfulRequests)
{
    DisplayParamsMatcher params = GetParam();
    TrailerDisplayViewData data;
    data.TrailerDisplayView = params.DISPLAY_VIEW;

    EXPECT_CALL(*mTrailerStatusSynchronizer, requestCameraDisplayMode(params.DISPLAY_STS, _))
        .WillOnce(DoAll(SetArgReferee<1>(data), Return(SynchronizerResultStatus::True)));

//    EXPECT_CALL(mTrailerViewChangeListener, onTrailerDisplayNotification(data));
    EXPECT_TRUE(mTrailerViewSynchronizer.requestView(params.CAMERA_VIEW));
}

TEST_F(TrailerDisplayViewSynchronizerTest, requestView_wrongView)
{
    auto wrongView = -1;

    EXPECT_CALL(*mTrailerStatusSynchronizer, requestCameraDisplayMode(_, _)).Times(0);
    EXPECT_CALL(mTrailerViewChangeListener, onTrailerDisplayNotification(_)).Times(0);
    EXPECT_FALSE(mTrailerViewSynchronizer.requestView(wrongView));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
