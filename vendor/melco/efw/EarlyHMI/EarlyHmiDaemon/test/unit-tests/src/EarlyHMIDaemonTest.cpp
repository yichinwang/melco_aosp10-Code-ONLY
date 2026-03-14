/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHMIDaemon.h"
#include "ISMDaemonConnector.h"
#include "app_consts.h"
#include "gui/IBinder.h"
#include "libbootd/BootdClientCreator.h"
#include "libbootd/IEarlyHmiClient.h"
#include "libbootd/IEarlyHmiListener.h"
#include <binder/IServiceManager.h>
#include <cutils/properties.h>
#include <gtest/gtest.h>
#include <memory>

extern bool mockEglDisplayNoDisplay;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using ::android::IBinder;
using ::android::IServiceManager;
using ::android::sp;
using ::com::mitsubishielectric::ahu::bootdaemon::lib::BootdClientCreator;
using ::com::mitsubishielectric::ahu::bootdaemon::lib::IEarlyHmiClient;
using ::com::mitsubishielectric::ahu::bootdaemon::lib::IEarlyHmiListener;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::EventQueue;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformType_t;

TEST(Early_HMI_Daemon, testStart)
{
    EarlyHMIDaemon daemon;

    std::thread m_Ismd([] {
        usleep(1000);
        BootdClientCreator::getListener().lock()->showBlackScreenViaEarlyDrm();
        usleep(1000);
        BootdClientCreator::getListener().lock()->displayDisclaimerViaSurfaceflinger();
        usleep(1000);
        BootdClientCreator::getListener().lock()->finishRole();
        usleep(1000);
        BootdClientCreator::getListener().lock()->endScreen();
    });

    IServiceManager::resetMockData();
    IServiceManager::defaultManager = new IServiceManager();
    IServiceManager::m_DummyBinder = sp<IBinder>(new IBinder());

    EXPECT_EQ(EXIT_SUCCESS, daemon.start());

    IEarlyHmiClient::resetCounters();
    if (m_Ismd.joinable()) {
        m_Ismd.join();
    }
}

TEST(Early_HMI_Daemon, testStartApplicationNotInitialized)
{
    mockEglDisplayNoDisplay = true;
    EarlyHMIDaemon daemon;

    IServiceManager::resetMockData();
    IServiceManager::defaultManager = new IServiceManager();
    IServiceManager::m_DummyBinder = sp<IBinder>(new IBinder());

    EXPECT_EQ(EXIT_FAILURE, daemon.start());
}

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
