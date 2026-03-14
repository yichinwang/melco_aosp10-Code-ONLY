/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainEventSenderFake.h"
#include "VerifyAndClearExpectation.h"
#include <chrono>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

using namespace testing;

using namespace std::chrono_literals;

const auto TIME_TO_SEND_TERMINATE{400ms};

EarlyMainEventSenderFake::EarlyMainEventSenderFake()
{
    auto& earlyCameraClient = mEarlyCameraListenersHolder.getEarlyCameraClientMock();
    EXPECT_CALL(earlyCameraClient, earlyCameraReady())
        .Times(AtLeast(1))
        .WillRepeatedly(Invoke([this] { mFakeSenderThread.start(); }));
}

EarlyMainEventSenderFake::~EarlyMainEventSenderFake()
{
    // in case is thread is not stopped
    stopThread();
}

void EarlyMainEventSenderFake::stopThread()
{
    // manual thread stop by using classes
    mFakeSenderThread.stop();
}

void EarlyMainEventSenderFake::expectRvcOn()
{
    mFakeSenderThread.doTask([this] {
        auto cameraListener = mEarlyCameraListenersHolder.getEarlyCameraListener();

        ASSERT_TRUE(cameraListener);

        cameraListener->rvcOn();
    });
}

void EarlyMainEventSenderFake::expectRvcOff()
{
    mFakeSenderThread.doTask([this] {
        auto cameraListener = mEarlyCameraListenersHolder.getEarlyCameraListener();

        ASSERT_TRUE(cameraListener);

        cameraListener->rvcOff();
    });
}

void EarlyMainEventSenderFake::expectTerminate()
{
    mFakeSenderThread.doTask(
        [this] {
            auto cameraListener = mEarlyCameraListenersHolder.getEarlyCameraListener();

            ASSERT_TRUE(cameraListener);

            VerifyAndClearExpectations();

            cameraListener->terminateEarlyCamera();
        },
        TIME_TO_SEND_TERMINATE);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
