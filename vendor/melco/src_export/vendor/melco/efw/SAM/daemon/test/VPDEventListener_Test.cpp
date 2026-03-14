/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VPDEventHandler_mock.h"
#include "mock/MockINativeClient.h"
#include "VPDEventListener.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

using vehiclepwrmgr::lib::MockINativeClient;
using ::testing::_;

class VPDEventListener_Test: public ::testing::Test
{
public:
    std::unique_ptr<VPDEventHandlerMock> mHandler;
    std::unique_ptr<MockINativeClient> mNativeClient;
    std::unique_ptr<VPDEventListener> mListener;

    VPDEventListener_Test()
    {
        mHandler = std::make_unique<VPDEventHandlerMock>();
        mNativeClient = std::make_unique<MockINativeClient>();
    }
    ~VPDEventListener_Test() {}
    void SetUp() {}
    void TearDown() {}
};

TEST_F(VPDEventListener_Test, start_NF)
{
    EXPECT_CALL(*mNativeClient, subscribe(_))
        .Times(1);

    EXPECT_CALL(*mNativeClient, unsubscribe())
        .Times(1);

    mListener = std::make_unique<VPDEventListener>(std::move(mHandler), std::move(mNativeClient));
    mListener->start();
    mListener->stop();
}

TEST_F(VPDEventListener_Test, stop_NF)
{
    EXPECT_CALL(*mNativeClient, unsubscribe())
        .Times(1);

    mListener = std::make_unique<VPDEventListener>(std::move(mHandler), std::move(mNativeClient));
    mListener->stop();
}

TEST_F(VPDEventListener_Test, start_NA_EV)
{
    EXPECT_CALL(*mHandler, on_APP_START_NA_Event())
        .Times(1);

    mListener = std::make_unique<VPDEventListener>(std::move(mHandler), std::move(mNativeClient));
    mListener->onSystemStateChange(EVpdState::APP_START_NA);
}

TEST_F(VPDEventListener_Test, start_COLDBOOT_EV)
{
    EXPECT_CALL(*mHandler, on_APP_START_COLDBOOT_Event())
        .Times(1);

    mListener = std::make_unique<VPDEventListener>(std::move(mHandler), std::move(mNativeClient));
    mListener->onSystemStateChange(EVpdState::APP_START_COLDBOOT);
}

TEST_F(VPDEventListener_Test, stop_EV)
{
    EXPECT_CALL(*mHandler, on_APP_STOP_Event())
        .Times(1);

    EXPECT_CALL(*mNativeClient, stopProcessingComplete())
        .Times(1);

    mListener = std::make_unique<VPDEventListener>(std::move(mHandler), std::move(mNativeClient));
    mListener->onSystemStateChange(EVpdState::APP_STOP);
}

TEST_F(VPDEventListener_Test, resume_EV)
{
    EXPECT_CALL(*mHandler, on_APP_RESUME_Event())
        .Times(1);

    mListener = std::make_unique<VPDEventListener>(std::move(mHandler), std::move(mNativeClient));
    mListener->onSystemStateChange(EVpdState::APP_RESUME);
}

TEST_F(VPDEventListener_Test, restart_EV)
{
    EXPECT_CALL(*mHandler, on_APP_RESTART_Event())
        .Times(1);

    mListener = std::make_unique<VPDEventListener>(std::move(mHandler), std::move(mNativeClient));
    mListener->onSystemStateChange(EVpdState::APP_RESTART);
}

TEST_F(VPDEventListener_Test, default_EV)
{
    EXPECT_CALL(*mHandler, on_Default())
        .Times(1);

    mListener = std::make_unique<VPDEventListener>(std::move(mHandler), std::move(mNativeClient));
    mListener->onSystemStateChange(static_cast<EVpdState>(-1));
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
