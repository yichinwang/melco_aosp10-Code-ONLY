/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_hal_wrapper.h"
#include "version_builder.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

// using namespace ::testing;

using com::mitsubishielectric::ahu::dcsdinterface::V1_0::IDCSDCallback;
using HAL = com::mitsubishielectric::ahu::dcsdinterface::V1_0::IDCSDNotifyer;

class MockedIDCSDNotifyer : public HAL {
public:
    MockedIDCSDNotifyer() { SetNullPtrService(); }
    static void SetNullPtrService() { IDCSDNotifyer::notifier_.clear(); }
    static android::sp<HAL> notifier_null;
};

class MockedDcsdCallback : public IDCSDCallback {
public:
    MockedDcsdCallback()
        : dcsdType{0}
    {
    }

    void notifyDcsdType(uint8_t type) override { dcsdType = type; }

    uint8_t getCurrentType() { return dcsdType; }

private:
    uint8_t dcsdType;
};

class DcsdHalWrapperTest : public ::testing::Test {
public:
    void SetUp() override { halWrapper = std::make_shared<DcsdHalWrapper>(); }

    std::shared_ptr<DcsdHalWrapper> halWrapper;
    std::shared_ptr<DcsdEventReader> eventReader_;

protected:
    DcsdHalWrapper mDCSDHalWrapper;
};

TEST_F(DcsdHalWrapperTest, DcsdHalWrapperNotifyTest)
{
    std::vector<uint8_t> dummy;

    DcsdEvent event_{0, VERSION_DATA_ID, dummy, 123};

    android::sp<HAL> hal = HAL::getService();
    android::sp<MockedDcsdCallback> cb = new MockedDcsdCallback();
    hal->registerListener(cb);
    EXPECT_NO_THROW(halWrapper->notify(event_));
}

TEST_F(DcsdHalWrapperTest, VersionDataIdParse)
{
    DcsdEvent event_{0, VERSION_DATA_ID,
                     RawVersion(1, 2, 3, 5, DcsdType::DCSD84_NOMT).getRawPacket(), 123};

    android::sp<HAL> hal = HAL::getService();
    android::sp<MockedDcsdCallback> cb = new MockedDcsdCallback();
    hal->registerListener(cb);
    halWrapper->notify(event_);

    ASSERT_EQ(cb->getCurrentType(), 1);
}

TEST_F(DcsdHalWrapperTest, WrongEventId)
{
    DcsdEvent event_{0, KNOB_CTRL_ID, RawVersion(1, 2, 3, 5, DcsdType::DCSD84_NOMT).getRawPacket(),
                     123};

    android::sp<HAL> hal = HAL::getService();
    android::sp<MockedDcsdCallback> cb = new MockedDcsdCallback();
    hal->registerListener(cb);
    halWrapper->notify(event_);
    ASSERT_EQ(cb->getCurrentType(), 0);
}

TEST_F(DcsdHalWrapperTest, TuneKnobListener)
{
    android::sp<HAL> hal = HAL::getService();
    EXPECT_NO_THROW(halWrapper->notifyKnobStateChanged(0, knoChange));
}

TEST_F(DcsdHalWrapperTest, SerEventsListener)
{
    android::sp<HAL> hal = HAL::getService();
    EXPECT_NO_THROW(halWrapper->onLinkStateChanged(true));
}

TEST_F(DcsdHalWrapperTest, NullPtrException)
{
    const DcsdEvent* event_ = nullptr;
    android::sp<MockedDcsdCallback> cb = new MockedDcsdCallback();
    MockedIDCSDNotifyer::SetNullPtrService();
    halWrapper = std::make_shared<DcsdHalWrapper>();
    EXPECT_THROW(halWrapper->notify(*event_), std::logic_error);
    MockedIDCSDNotifyer::reinit();
}

TEST_F(DcsdHalWrapperTest, TuneKnobListenerExceptionHalServiceFailed)
{
    android::sp<HAL> hal = HAL::getService();
    EXPECT_THROW(halWrapper->notifyKnobStateChanged(0, knoChange), std::logic_error);
}

TEST_F(DcsdHalWrapperTest, SerEventsListenerExceptionHalServiceFailed)
{
    android::sp<HAL> hal = HAL::getService();
    EXPECT_THROW(halWrapper->onLinkStateChanged(true), std::logic_error);
}

TEST_F(DcsdHalWrapperTest, DestructorTest)
{
    DcsdHalWrapper* wrapper = new DcsdHalWrapper();
    EXPECT_NO_THROW(delete wrapper);
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
