/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <vector>

#include "ClientCreator.h"
#include "MockINativeClient.h"
#include "MockIVehiclePowerStateListener.h"
#include "VpdClient.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::StrictMock;

namespace vpdlib = com::mitsubishielectric::ahu::vehiclepwrmgr::lib;

static std::vector<vpdcommon::EVpdState> states = {
    vpdcommon::EVpdState::APP_START_NA, vpdcommon::EVpdState::APP_START_COLDBOOT,
    vpdcommon::EVpdState::APP_STOP, vpdcommon::EVpdState::APP_RESUME,
    vpdcommon::EVpdState::APP_RESTART};

class VpdClientTest : public ::testing::Test {
protected:
    VpdClientTest()
        : mVpdClient{mNativeClientMockPtr}
    {
    }

    ~VpdClientTest();

    NiceMock<MockIVehiclePowerStateListener> mMockIVehiclePowerStateListener;
    NiceMock<MockINativeClient>* mNativeClientMockPtr = new NiceMock<MockINativeClient>;

    VpdClient mVpdClient;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
VpdClientTest::~VpdClientTest() {}

TEST_F(VpdClientTest, trigger_all_destructors_for_different_memory_types)
{
    NiceMock<MockINativeClient>* nativeClientMockPtr = new NiceMock<MockINativeClient>;
    auto vpdClient{std::make_unique<VpdClient>(nativeClientMockPtr)};
}

TEST_F(VpdClientTest, must_do_nothing_on_constructor_and_destructor_if_nativeClient_is_nullptr)
{
    StrictMock<MockINativeClient>* client = nullptr;
    VpdClient vpdClient(client);
}

/**
 * This test verifies that the VpdClient module calls handlers from listeners
 * of notifications from Vehicle Power Daemon.
 */
TEST_F(VpdClientTest, must_notify_listeners)
{
    // Expectations
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartNa()).Times(2);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartColdboot()).Times(1);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStop()).Times(1);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppResume()).Times(1);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppRestart()).Times(1);

    // Action
    mVpdClient.subscribe(&mMockIVehiclePowerStateListener);
    for (auto state : states) {
        mVpdClient.onSystemStateChange(state);
    }
}

/**
 * This test verifies that the VpdClient module does not call handlers from listeners
 * of notifications from Vehicle Power Daemon (i.e. VPD) if wrong state received from VPD.
 */
TEST_F(VpdClientTest, must_not_send_notification_to_listeners_on_wrong_state)
{
    // Arrangements
    mVpdClient.subscribe(&mMockIVehiclePowerStateListener);

    // Expectations
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartNa()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartColdboot()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStop()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppResume()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppRestart()).Times(0);

    // Action
    mVpdClient.onSystemStateChange(static_cast<vpdcommon::EVpdState>(10));
}

/**
 * This test verifies that the VpdClient module does not call handlers from listeners
 * of notifications from Vehicle Power Daemon (i.e. VPD) if wrong state received from VPD
 * but there is one initial call only.
 */
TEST_F(VpdClientTest, must_not_send_notification_to_listeners_on_erong_state_and_one_initial_call)
{
    // Expectations
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartNa()).Times(1);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartColdboot()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStop()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppResume()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppRestart()).Times(0);

    // Action
    mVpdClient.subscribe(&mMockIVehiclePowerStateListener);
    mVpdClient.onSystemStateChange(static_cast<vpdcommon::EVpdState>(10));
}

/**
 * This test verifies that the VpdClient module does not call handlers from listeners
 * of notifications from Vehicle Power Daemon if the list of listeners is empty.
 */
TEST_F(VpdClientTest, must_not_send_notification_on_empty_listeners_list)
{
    // Expectations
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartNa()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartColdboot()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStop()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppResume()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppRestart()).Times(0);

    // Action
    for (auto state : states) {
        mVpdClient.onSystemStateChange(state);
    }
}

TEST_F(VpdClientTest, must_do_nothing_on_unsubscribe_method_if_listener_has_not_been_subscribed)
{
    StrictMock<MockIVehiclePowerStateListener> mockIVehiclePowerStateListener;
    mVpdClient.unsubscribe(&mockIVehiclePowerStateListener);
}

/**
 * This test verifies that the VpdClient module removes the listener
 * of notifications from Vehicle Power Daemon.
 */
TEST_F(VpdClientTest, must_not_notify_unsubscribed_listeners)
{
    // Arrangements
    mVpdClient.subscribe(&mMockIVehiclePowerStateListener);
    mVpdClient.unsubscribe(&mMockIVehiclePowerStateListener);

    // Expectations
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartNa()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartColdboot()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStop()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppResume()).Times(0);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppRestart()).Times(0);

    // Action
    for (auto state : states) {
        mVpdClient.onSystemStateChange(state);
    }
}

/**
 * This test verifies that VpdClient module saves received state
 * from VPD and notifies the listener about current state right after
 * the listener got subscribed.
 */
TEST_F(VpdClientTest, must_notify_listeners_with_received_state_on_subscribe)
{
    // Expectations
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartNa()).Times(1);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStartColdboot()).Times(1);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppStop()).Times(1);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppResume()).Times(1);
    EXPECT_CALL(mMockIVehiclePowerStateListener, onAppRestart()).Times(1);

    // Action
    for (auto state : states) {
        mVpdClient.onSystemStateChange(state);
        mVpdClient.subscribe(&mMockIVehiclePowerStateListener);
        mVpdClient.unsubscribe(&mMockIVehiclePowerStateListener);
    }
}

TEST_F(VpdClientTest,
       must_call_corresponding_method_from_nativeClient_on_stopProcessingComplete_method)
{
    EXPECT_CALL(*mNativeClientMockPtr, stopProcessingComplete()).Times(1);

    mVpdClient.stopProcessingComplete();
}

TEST_F(VpdClientTest, must_do_nothing_on_stopProcessingMethod_if_nativeClient_is_nullptr)
{
    StrictMock<MockINativeClient>* client = nullptr;
    VpdClient vpdClient(client);
    vpdClient.stopProcessingComplete();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
