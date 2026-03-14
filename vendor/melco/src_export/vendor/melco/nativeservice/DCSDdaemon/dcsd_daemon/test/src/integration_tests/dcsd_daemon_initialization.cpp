/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_daemon.h"
#include "dcsd_event_listener.h"
#include "helpers/environment/environment.h"
#include "helpers/substitutor/cable_link_imitator.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

class MockDcsdEventReader : public DcsdEventReader {
public:
    MockDcsdEventReader() {}
    /**
     * Parse and notify listeners about DCSD event.
     */
    void readEvent(const uint8_t*, size_t) final {}

    /**
     * Register listener for notification about DCSD events.
     */
    void registerListener(std::weak_ptr<IDcsdEventListener> listener) final
    {
        listeners_.push_back(listener);
    }

    /**
     * Listeners container
     */
    std::vector<std::weak_ptr<IDcsdEventListener>> listeners_;
};

class I_MRL15407_DcsdDaemonInitialization : public ::testing::Test {
public:
    I_MRL15407_DcsdDaemonInitialization()
        : env_()
    {
    }
    DcsdDaemonEnvironment env_;

protected:
    void SetUp() override
    {
        env_.system_->apply();
        env_.imitLinkInt();
    }
    void TearDown() override
    {
        clearSysData();
        env_.system_->misuse();
    }

    void clearSysData()
    {
        std::dynamic_pointer_cast<TouchDeviceImitator>(
            env_.system_->getImplementationByName(TOUCH_DEVICE_NAME))
            ->clearEvents();
    }
};

TEST_F(I_MRL15407_DcsdDaemonInitialization, DISABLED_TestListenersRegistration)
{
    auto reader = std::make_shared<MockDcsdEventReader>();
    DcsdDaemon daemon{reader, 5};

    std::thread thr{[&daemon]() { daemon.run(); }};
    thr.detach();

    std::this_thread::sleep_for(std::chrono::milliseconds(30));
    ASSERT_EQ(4, reader->listeners_.size());

    std::this_thread::sleep_for(std::chrono::milliseconds(3));
    env_.system_->getImplementationByName(SYSFS_SER_LINK_DET_PATH)
        ->addSubstData(SubstituteQueue::read, {'1'});
    std::this_thread::sleep_for(std::chrono::milliseconds(3));
    env_.system_->getImplementationByName(SYSFS_SER_LINK_DET_PATH)
        ->addSubstData(SubstituteQueue::read, {'1'});
    std::this_thread::sleep_for(std::chrono::milliseconds(3));
    env_.system_->getImplementationByName(SYSFS_SER_LINK_DET_PATH)
        ->addSubstData(SubstituteQueue::read, {'1'});
}
