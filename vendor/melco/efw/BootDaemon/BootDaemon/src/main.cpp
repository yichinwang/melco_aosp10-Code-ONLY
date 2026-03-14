/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <BootDaemonLog.h>

#include "BootDaemon.h"

#include "AndroidPropertyGetter.h"
#include "EarlyServicesReceiver.h"
#include "EventQueue.h"
#include "HwComposerSwitcher.h"
#include "MessageReceiver.h"
#include "MessageServerWrapper.h"
#include "SocketServer.h"
#include "SubscriptionManager.h"
#include "SysfsNode.h"
#include "VpdHmiSubscription.h"

#include <BootDaemonClientCreator.h>
#include <ClientCreator.h>
#include <CpuCom.h>
#include <CpuComClient.h>
#include <EarlymClientCreator.h>
#include <LibVehiclePwrLog.h>
#include <libCpuCom.h>
#include <libMelcoCommon.h>

#include "BootdMessageType.h"
#include <Consts.h>
#include <Executors.h>

namespace bootd = com::mitsubishielectric::ahu::bootdaemon::impl;
namespace lmc = com::mitsubishielectric::ahu::common;
namespace lcc = com::mitsubishielectric::ahu::cpucom;
namespace lvpm = com::mitsubishielectric::ahu::vehiclepwrmgr::lib;
namespace lbootcom = com::mitsubishielectric::ahu::bootdaemon::common;
namespace lmain = com::mitsubishielectric::ahu::earlymain::lib;
namespace lcamera = com::mitsubishielectric::ahu::earlycamera::lib;

void InitializeLogMessages()
{
    lmc::InitializeCommonLogMessages();
    lcc::InitializeLibCpuComLogMessages();
    lvpm::InitializeLibVehiclePwrLogMessages();
    bootd::InitializeLogMessages();
}

void TerminateLogMessages()
{
    bootd::TerminateLogMessages();
    lvpm::TerminateLibVehiclePwrLogMessages();
    lcc::TerminateLibCpuComLogMessages();
    lmc::TerminateCommonLogMessages();
}

int main()
{
    InitializeLogMessages();

    MLOGI(bootd::LogFuncId::BOOTD, bootd::LogId::Main_Daemon_started);

    bootd::EventQueue eventQueue{};
    bootd::SubscriptionManager subscriptionManager{};
    bootd::MessageReceiver messageReceiver{eventQueue, subscriptionManager};

    lmc::MessageServer<lbootcom::BootdMessageType> messageServer(
        lbootcom::SOCKET_NAME, std::make_unique<lmc::SingleThreadExecutor>(),
        std::make_unique<lmc::SingleThreadExecutor>());
    lmc::SingleThreadExecutor executor{};
    bootd::MessageServerWrapper messageServerWrapper{messageServer, executor};

    const std::chrono::milliseconds kEarlyMainWaitTime{10000};

    std::unique_ptr<lvpm::IBootDaemonClient> vpdNativeClient{
        lvpm::ClientCreator::CreateBootDaemonClient()};

    std::shared_ptr<bootd::EarlyServicesReceiver> earlyServicesReceiver{
        std::make_shared<bootd::EarlyServicesReceiver>(eventQueue)};
    std::unique_ptr<lmain::IBootdClient> earlyServicesNativeClient{
        lmain::EarlymClientCreator::createBootdClient(earlyServicesReceiver)};

    std::shared_ptr<bootd::EarlyCameraStatusReceiver> earlyCameraStatusReceiver{
        std::make_shared<bootd::EarlyCameraStatusReceiver>(eventQueue)};
    std::unique_ptr<lcamera::IEarlyBootDaemonClient> earlyCameraNativeClient{
        lcamera::BootDaemonClientCreator::createBootDaemonClient(earlyCameraStatusReceiver)};

    bootd::AndroidPropertyGetter androidPropertyGetter{};

    bootd::HwComposerSwitcher hwComposerSwitcher{};

    const std::string userStatusNodePath{"/sys/devices/platform/vcpu-gpio/mmi_on_off_vtm"};

    std::shared_ptr<bootd::ISysfsNode> userStatusSyfsNode =
        std::make_shared<bootd::SysfsNode>(userStatusNodePath, 1);

    std::shared_ptr<lcc::v2::ICpuCom> cpuComNativeClient{lcc::v2::ICpuCom::create()};
    bootd::VpdHmiSubscription vpdHmiSubscription{eventQueue};

    bootd::BootDaemon bootDaemon{eventQueue,
                                 eventQueue,
                                 messageReceiver,
                                 subscriptionManager,
                                 subscriptionManager,
                                 messageServerWrapper,
                                 kEarlyMainWaitTime,
                                 earlyServicesReceiver,
                                 std::move(earlyServicesNativeClient),
                                 earlyCameraStatusReceiver,
                                 std::move(earlyCameraNativeClient),
                                 androidPropertyGetter,
                                 hwComposerSwitcher,
                                 userStatusSyfsNode,
                                 cpuComNativeClient,
                                 vpdHmiSubscription,
                                 std::move(vpdNativeClient)};

    bootDaemon.start();

    TerminateLogMessages();

    return 0;
}
