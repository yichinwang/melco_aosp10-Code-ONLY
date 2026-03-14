/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ParkingAssistance/ParkingAssistanceManager.h"
#include "ParkingAssistance/ParkInfoHandler.h"
#include "ParkingAssistance/StatusPamHandler.h"

#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcherFactory.h"
#include "ParkingAssistance/MockIParkingAssistanceListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
std::vector<uint8_t> PARK_INFO_PAYLOAD(PARK_INFO_DATA_SIZE);
std::vector<uint8_t> STATUS_PAM_PAYLOAD(STATUS_PAM_DATA_SIZE);
int32_t handle{1};
}  // namespace

class ParkingAssistanceManagerTest : public ::testing::Test {
protected:
    ::android::sp<MockIParkingAssistanceListener> mListener{new MockIParkingAssistanceListener};
    std::shared_ptr<MockDelayIDispatcher> mDispatcher;

    std::unique_ptr<ParkingAssistanceManager> mParkingAssistanceManager;

    void SetUp() override
    {
        mDispatcher = std::make_shared<MockDelayIDispatcher>();
        mParkingAssistanceManager.reset(new ParkingAssistanceManager{mDispatcher});

        android::IInterface::asBinder(mListener)->remoteBinder()->setHandle(handle);
    }
};

TEST_F(ParkingAssistanceManagerTest, addParkAssistanceListener_test)
{
    EXPECT_EQ(mParkingAssistanceManager->addParkAssistanceListener(mListener),
              ::android::binder::Status::ok());
}

TEST_F(ParkingAssistanceManagerTest, removeParkAssistanceListener_test)
{
    EXPECT_EQ(mParkingAssistanceManager->removeParkAssistanceListener(mListener),
              ::android::binder::Status::ok());
}

TEST_F(ParkingAssistanceManagerTest, onParkInfo_listener_added_camera_activated)
{
    mParkingAssistanceManager->addParkAssistanceListener(mListener);
    mParkingAssistanceManager->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));

    EXPECT_CALL(*mListener, onParkInfo(PARK_INFO_PAYLOAD)).Times(1);

    mParkingAssistanceManager->onParkInfo(PARK_INFO_PAYLOAD);
}

TEST_F(ParkingAssistanceManagerTest, onParkInfo_listener_removed_camera_activated)
{
    mParkingAssistanceManager->addParkAssistanceListener(mListener);
    mParkingAssistanceManager->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
    mParkingAssistanceManager->removeParkAssistanceListener(mListener);

    EXPECT_CALL(*mListener, onParkInfo(PARK_INFO_PAYLOAD)).Times(0);

    mParkingAssistanceManager->onParkInfo(PARK_INFO_PAYLOAD);
}

TEST_F(ParkingAssistanceManagerTest, onParkInfo_listener_added_camera_deactivated)
{
    mParkingAssistanceManager->addParkAssistanceListener(mListener);

    EXPECT_CALL(*mListener, onParkInfo(PARK_INFO_PAYLOAD)).Times(0);

    mParkingAssistanceManager->onParkInfo(PARK_INFO_PAYLOAD);
}

TEST_F(ParkingAssistanceManagerTest, onStatusPam_listener_added_camera_activated)
{
    mParkingAssistanceManager->addParkAssistanceListener(mListener);
    mParkingAssistanceManager->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));

    EXPECT_CALL(*mListener, onStatusPam(STATUS_PAM_PAYLOAD)).Times(1);

    mParkingAssistanceManager->onStatusPam(STATUS_PAM_PAYLOAD);
}

TEST_F(ParkingAssistanceManagerTest, onStatusPam_listener_removed_camera_activated)
{
    mParkingAssistanceManager->addParkAssistanceListener(mListener);
    mParkingAssistanceManager->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
    mParkingAssistanceManager->removeParkAssistanceListener(mListener);

    EXPECT_CALL(*mListener, onStatusPam(STATUS_PAM_PAYLOAD)).Times(0);

    mParkingAssistanceManager->onStatusPam(STATUS_PAM_PAYLOAD);
}

TEST_F(ParkingAssistanceManagerTest, onStatusPam_listener_added_camera_deactivated)
{
    mParkingAssistanceManager->addParkAssistanceListener(mListener);

    EXPECT_CALL(*mListener, onStatusPam(STATUS_PAM_PAYLOAD)).Times(0);

    mParkingAssistanceManager->onStatusPam(STATUS_PAM_PAYLOAD);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
