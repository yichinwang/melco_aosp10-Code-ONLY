/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/DisplayViewSynchronizer/CameraDisplayViewSynchronizer/CameraDisplayStatusSynchronizer.h"
#include "Base/Dispatcher/DispatcherFactory.h"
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
std::chrono::milliseconds CAMERA_TIMEOUT(800);
}
using std::chrono_literals::operator""ms;
using ::testing::Return;

class CameraDisplayStatusSynchronizerTest : public ::testing::Test {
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
                             &CameraDisplayStatusSynchronizer::requestCameraDisplayMode,
                             &mCameraDisplayStatusSynchronizer, cameraDisplaySts, std::ref(mData));
    }

    void result(SynchronizerResultStatus resultStatus)
    {
        ASSERT_TRUE(mFuture.valid());
        EXPECT_EQ(mFuture.get(), resultStatus);
    }

    MockICameraDisplayModeNotifier mCameraDisplayModeNotifier;
    DispatcherFactory mDispatcheFactory;
    CameraDisplayStatusSynchronizer mCameraDisplayStatusSynchronizer{mCameraDisplayModeNotifier,
                                                                     mDispatcheFactory};

    CameraDisplayViewData mData;
    std::future<SynchronizerResultStatus> mFuture;
};

TEST_F(CameraDisplayStatusSynchronizerTest, requestCameraDisplayMode_Successful)
{
    ECameraDisplaySts cameraDisplaySts{ECameraDisplaySts::VIEW_1};

    request(cameraDisplaySts);

    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_1;

    std::this_thread::sleep_for(10ms);
    mCameraDisplayStatusSynchronizer.onCameraDisplayNotification(data);

    result(SynchronizerResultStatus::True);
    EXPECT_EQ(mData, data);
}

TEST_F(CameraDisplayStatusSynchronizerTest, requestCameraDisplayMode_displayViewNotMatch)
{
    ECameraDisplaySts cameraDisplaySts{ECameraDisplaySts::VIEW_1};

    request(cameraDisplaySts);

    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_6;

    std::this_thread::sleep_for(10ms);
    mCameraDisplayStatusSynchronizer.onCameraDisplayNotification(data);

    result(SynchronizerResultStatus::False);

    data.CameraDisplayView = EDisplayView::OFF;

    EXPECT_EQ(mData, data);
}

TEST_F(CameraDisplayStatusSynchronizerTest, DISABLED_requestCameraDisplayMode_timeOut)
{
    ECameraDisplaySts cameraDisplaySts{ECameraDisplaySts::VIEW_1};

    request(cameraDisplaySts);

    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_1;

    std::this_thread::sleep_for(CAMERA_TIMEOUT + 10ms);
    mCameraDisplayStatusSynchronizer.onCameraDisplayNotification(data);

    result(SynchronizerResultStatus::Timeout);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
