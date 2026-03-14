/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/DisplayViewSynchronizer/TrailerDisplayViewSynchronizer/TrailerDisplayStatusSynchronizer.h"
#include "Base/Dispatcher/DispatcherFactory.h"
#include "Camera/SwitchController/MockITargetCameraProvider.h"
#include "CpuComInteraction/MockICameraDisplayModeNotifier.h"

#include <gtest/gtest.h>

#include <future>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::chrono::milliseconds TRAILER_TIMEOUT(800);
using std::chrono_literals::operator""ms;
using ::testing::Return;

class TrailerDisplayStatusSynchronizerTest : public ::testing::Test {
protected:
    void request(ETrailerViewReq displayViewReq)
    {
        EXPECT_CALL(mCameraDisplayModeNotifier,
                    notifyCameraDisplayMode(std::vector<uint8_t>{
                        static_cast<uint8_t>(ETgwCameraDispStat::DISP_NON_CAMERA),
                        static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
                        static_cast<uint8_t>(displayViewReq)}))
            .WillOnce(Return(true));

        mFuture = std::async(std::launch::async,
                             &TrailerDisplayStatusSynchronizer::requestCameraDisplayMode,
                             &mTrailerDisplayStatusSynchronizer, displayViewReq, std::ref(mData));
    }

    void result(SynchronizerResultStatus resultStatus)
    {
        ASSERT_TRUE(mFuture.valid());
        EXPECT_EQ(mFuture.get(), resultStatus);
    }

    DispatcherFactory mDispatcherFactory;
    MockICameraDisplayModeNotifier mCameraDisplayModeNotifier;
    std::shared_ptr<MockITargetCameraProvider> mTargetCameraProvider{
        std::make_shared<MockITargetCameraProvider>()};
    TrailerDisplayStatusSynchronizer mTrailerDisplayStatusSynchronizer{
        mCameraDisplayModeNotifier, mDispatcherFactory, mTargetCameraProvider};

    TrailerDisplayViewData mData;
    std::future<SynchronizerResultStatus> mFuture;
};

TEST_F(TrailerDisplayStatusSynchronizerTest, requestCameraDisplayMode_Successful)
{
    ETrailerViewReq displayViewReq{ETrailerViewReq::VIEW_1};

    request(displayViewReq);

    TrailerDisplayViewData data;
    data.TrailerInfo = ETrailerInfo::PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::VIEW_1;

    std::this_thread::sleep_for(110ms);
    mTrailerDisplayStatusSynchronizer.onTrailerDisplayNotification(data);

    result(SynchronizerResultStatus::True);
    EXPECT_EQ(mData, data);
}

TEST_F(TrailerDisplayStatusSynchronizerTest, requestCameraDisplayMode_NotProgrammed)
{
    ETrailerViewReq displayViewReq{ETrailerViewReq::VIEW_1};

    request(displayViewReq);

    TrailerDisplayViewData data;
    data.TrailerInfo = ETrailerInfo::NOT_PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::VIEW_1;

    std::this_thread::sleep_for(110ms);
    mTrailerDisplayStatusSynchronizer.onTrailerDisplayNotification(data);

    result(SynchronizerResultStatus::False);
    data.TrailerDisplayView = ETrailerDisplayView::OFF;

    EXPECT_EQ(mData, data);
}

TEST_F(TrailerDisplayStatusSynchronizerTest, requestCameraDisplayMode_AfterFirstCallNotProgrammed)
{
    ETrailerViewReq displayViewReq{ETrailerViewReq::VIEW_1};

    TrailerDisplayViewData data;
    data.TrailerInfo = ETrailerInfo::PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::VIEW_1;

    mTrailerDisplayStatusSynchronizer.onTrailerDisplayNotification(data);

    request(displayViewReq);

    data.TrailerInfo = ETrailerInfo::NOT_PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::VIEW_1;

    // less than 50msec
    std::this_thread::sleep_for(30ms);
    mTrailerDisplayStatusSynchronizer.onTrailerDisplayNotification(data);

    result(SynchronizerResultStatus::False);
    data.TrailerDisplayView = ETrailerDisplayView::OFF;

    EXPECT_EQ(mData, data);
}

TEST_F(TrailerDisplayStatusSynchronizerTest, requestCameraDisplayMode_DoubleCallNotProgrammed)
{
    ETrailerViewReq displayViewReq{ETrailerViewReq::VIEW_1};

    request(displayViewReq);

    TrailerDisplayViewData data;
    data.TrailerInfo = ETrailerInfo::PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::VIEW_1;

    std::this_thread::sleep_for(110ms);
    mTrailerDisplayStatusSynchronizer.onTrailerDisplayNotification(data);

    result(SynchronizerResultStatus::True);
    EXPECT_EQ(mData, data);

    request(displayViewReq);
    data.TrailerInfo = ETrailerInfo::NOT_PROGRAMMED;

    // less than 50msec
    std::this_thread::sleep_for(30ms);

    mTrailerDisplayStatusSynchronizer.onTrailerDisplayNotification(data);

    result(SynchronizerResultStatus::False);
    data.TrailerDisplayView = ETrailerDisplayView::OFF;

    EXPECT_EQ(mData, data);
}

TEST_F(TrailerDisplayStatusSynchronizerTest, requestCameraDisplayMode_displayViewNotMatch)
{
    ETrailerViewReq displayViewReq{ETrailerViewReq::VIEW_1};

    request(displayViewReq);

    TrailerDisplayViewData data;
    data.TrailerInfo = ETrailerInfo::PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::VIEW_6;

    std::this_thread::sleep_for(110ms);
    mTrailerDisplayStatusSynchronizer.onTrailerDisplayNotification(data);

    result(SynchronizerResultStatus::False);
    data.TrailerDisplayView = ETrailerDisplayView::OFF;

    EXPECT_EQ(mData, data);
}

TEST_F(TrailerDisplayStatusSynchronizerTest, DISABLED_requestCameraDisplayMode_timeOut)
{
    ETrailerViewReq displayViewReq{ETrailerViewReq::VIEW_1};

    request(displayViewReq);
    TrailerDisplayViewData data;
    data.TrailerInfo = ETrailerInfo::PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::VIEW_1;

    std::this_thread::sleep_for(TRAILER_TIMEOUT + 10ms);

    mTrailerDisplayStatusSynchronizer.onTrailerDisplayNotification(data);

    result(SynchronizerResultStatus::Timeout);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
