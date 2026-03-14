/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/DisplayViewSynchronizer/RVCMSynchronizer/RVCMDisplayStatusCondition.h"
#include "Base/ConditionTask/ConditionTask.h"
#include "ConfigProvider/Config.h"
#include "CpuComInteraction/MockICameraDisplayModeNotifier.h"

#include <future>
#include <gtest/gtest.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
std::chrono::milliseconds ANSWER_EXPIRATION_TIMEOUT(1000);
}
using std::chrono_literals::operator""ms;
using ::testing::Return;

class RVCMDisplayStatusConditionTest : public ::testing::Test {
protected:
    void request(ECameraDisplaySts cameraDisplaySts)
    {
        EXPECT_CALL(mCameraDisplayModeNotifier,
                    notifyCameraDisplayMode(std::vector<uint8_t>{
                        static_cast<uint8_t>(ETgwCameraDispStat::DISP_NON_CAMERA),
                        static_cast<uint8_t>(cameraDisplaySts),
                        static_cast<uint8_t>(ETrailerViewReq::DEFAULT)}))
            .WillOnce(Return(true));

        mFuture = std::async(std::launch::async,
                             &ConditionTask<CameraDisplayViewData, ECameraDisplaySts>::runTask,
                             &mConditionTask, mRVCMDisplayStatusCondition, cameraDisplaySts);
    }

    void result(CameraDisplayViewData displayViewData)
    {
        ASSERT_TRUE(mFuture.valid());
        EXPECT_EQ(mFuture.get(), displayViewData);
    }

    MockICameraDisplayModeNotifier mCameraDisplayModeNotifier;
    std::shared_ptr<RVCMDisplayStatusCondition> mRVCMDisplayStatusCondition =
        std::make_shared<RVCMDisplayStatusCondition>(mCameraDisplayModeNotifier);
    ConditionTask<CameraDisplayViewData, ECameraDisplaySts> mConditionTask;
    std::future<CameraDisplayViewData> mFuture;
};

TEST_F(RVCMDisplayStatusConditionTest, requestCameraDisplayMode_Successful)
{
    ECameraDisplaySts cameraDisplaySts{ECameraDisplaySts::VIEW_2};

    request(cameraDisplaySts);
    std::this_thread::sleep_for(10ms);
    mRVCMDisplayStatusCondition->onZoomViewResp(EZoomViewResp::SNA);
    mRVCMDisplayStatusCondition->onTrailerReverseAssistStatusChanged(true);
    CameraDisplayViewData cameraDisplayViewData;
    cameraDisplayViewData.CameraDisplayView = EDisplayView::VIEW_2;
    result(cameraDisplayViewData);
}

TEST_F(RVCMDisplayStatusConditionTest, DISABLED_requestCameraDisplayMode_Failed)
{
    ECameraDisplaySts cameraDisplaySts{ECameraDisplaySts::VIEW_2};

    request(cameraDisplaySts);
    std::this_thread::sleep_for(10ms);
    mRVCMDisplayStatusCondition->onTrailerReverseAssistStatusChanged(true);
    mRVCMDisplayStatusCondition->onZoomViewResp(EZoomViewResp::TRA);
    CameraDisplayViewData cameraDisplayViewData;
    result(cameraDisplayViewData);
}

TEST_F(RVCMDisplayStatusConditionTest, DISABLED_requestCameraDisplayMode_TwoTimesInARow)
{
    ECameraDisplaySts cameraDisplaySts{ECameraDisplaySts::VIEW_2};

    request(cameraDisplaySts);
    std::this_thread::sleep_for(10ms);
    mRVCMDisplayStatusCondition->onTrailerReverseAssistStatusChanged(true);
    mRVCMDisplayStatusCondition->onZoomViewResp(EZoomViewResp::SNA);
    CameraDisplayViewData cameraDisplayViewData;
    cameraDisplayViewData.CameraDisplayView = EDisplayView::VIEW_2;
    result(cameraDisplayViewData);

    request(cameraDisplaySts);
    std::this_thread::sleep_for(10ms);
    mRVCMDisplayStatusCondition->onTrailerReverseAssistStatusChanged(true);
    mRVCMDisplayStatusCondition->onZoomViewResp(EZoomViewResp::TRA);
    cameraDisplayViewData.CameraDisplayView = EDisplayView::OFF;
    result(cameraDisplayViewData);
}

TEST_F(RVCMDisplayStatusConditionTest, DISABLED_requestCameraDisplayMode_Timeout)
{
    ECameraDisplaySts cameraDisplaySts{ECameraDisplaySts::VIEW_2};

    request(cameraDisplaySts);
    CameraDisplayViewData cameraDisplayViewData;
    result(cameraDisplayViewData);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
