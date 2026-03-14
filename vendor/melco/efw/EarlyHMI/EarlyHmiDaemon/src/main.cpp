/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <sys/resource.h>

#include <binder/ProcessState.h>
#include <libMelcoCommon.h>
#include <utils/ThreadDefs.h>

#include "EarlyHMIDaemon.h"
#include "FileSystemProvider.h"
#include "SignalHandler.h"
#include "SystemContext.h"
#include "SystemSignal.h"
#include "app_consts.h"

#include "EarlyHMIDaemonLog.h"
#include <LogKpi.h>
#include <cutils/properties.h>

namespace impl = com::mitsubishielectric::ahu::earlyhmi::impl;
namespace lib = com::mitsubishielectric::ahu::earlyhmi::lib;
namespace common = com::mitsubishielectric::ahu::common;

/** @mainpage Overview
    1. Early HMI Daemon is used to show Startup/Shutdown animations or Disclaimer screen (DI) early
    during Android boot process before SurfaceFlinger is ready.
    2. HMI Asset
    Early HMI Daemon shall display the following HMI Asset(format: PNG).
    And these screen shall change according to the PROXI value(Vehicle Brand).
    Moreover, Disclaimer screen shall change according to the system language.

       - Startup animation
       - Splash screen
       - Simple HMI
       - Disclaimer screen
       - Shutdown animation
       - We would like Early HMI Daemon to make and implement the HMI Assets above, and please
       investigate how to change the HMI Assets according to the PROXI and system language.(disscuss
       with HMI GL).

    3. Touch event
    The started timing of InputFlinger is later than that of SurfaceFlinger.
    So Early HMI Daemon can not get touch event in the early stage if it gets touch event via
    InputFlinger.
    We would like Early HMI Daemon to get touch event via Touch driver without InputFlinger.

    4. Switch the rendering component to DRM from eDRM
    Early HMI Daemon shall display simple HMI on eDRM at first.
    When SurfaceFlinger get running, Ealey HMI Daemon shall switch the simple HMI on DRM.
    Please investigate to switch the rendering component to DRM from eDRM dynamically and
 seamlessly.

    [2019.08.19 Additional ]

    -# Early HMI Daemon shall send "ready to display" to ISM Daemon when it can display via eDRM .
    -# Early HMI Daemon shall get the surfaces from Surfaceflinger directly when it displays on
    Main DRM.
    -# Early HMI Daemon shall display screen on Main DRM with highest Zorder when it displays on
    Main DRM.
    -# Early HMI Daemon shall stop updating screen after receiving "Finish role of Early HMI" from
    ISM Daemon.
    -# Early HMI Daemon shall hide screen after receiving "End screen of Early HMI" from ISM Daemon.
    -# If Early HMI Daemon displays Startup and Splash animation, it shall notify "Splashscreen_
    Display end"
    to ISM Daemon after Splash animation is displayed for 1.5 seconds.
    -# Early HMI Daemon shall send touch events to VCPU via CPUCOM when it gets touch event for RVC.
    -# Early HMI Daemon shall switch from loading image to the accept button in DI screen.
    And after switching the accept button, Early HMI Daemon shall notify "DI screen is ready to end
    "to ISM Daemon when the button is pushed or timeout occurs.

    More details: http://tux600.tad.melco.co.jp/JIRA2/browse/CACAQ-6055

 * @defgroup EarlyHMIDaemon Early HMI Daemon
 * Core of the Early HMI Daemon.
 * @defgroup ISMDaemonConnector ISM Daemon Connector
 * Connector between ISM Daemon and Early HMI Daemon.
 * @defgroup HMIAssetProvider HMI Asset Provider
 * Provides HMI Assets for different languages and vehicle models.
 */

/**
 * Application main entry point.
 * @return 0 if no error, 1 in case of error
 * @ingroup EarlyHMIDaemon
 */

#define ABNORMAL_TERM_PROP "vendor.emerg.coldboot"
#define ABNORMAL_TERM_VALUE "EHMI"

int main()
{
    lib::SystemSignal systemSignal;
    impl::SignalHandler signalHandler(systemSignal);

    signalHandler.addFunction([]() { property_set(ABNORMAL_TERM_PROP, ABNORMAL_TERM_VALUE); });
    signalHandler.registerHandlers();

    setpriority(PRIO_PROCESS, 0, ANDROID_PRIORITY_VIDEO);
    int result;

    common::printMarker("EarlyHMIDaemon - Starting");

    lib::SystemContext::getInstance().setFileSystemProvider(new lib::FileSystemProvider());

    // by default the daemon tries to connect to SurfaceFlinger through /dev/vndbinder
    // SurfaceFlinger accepts connections on /dev/binder
    android::ProcessState::initWithDriver("/dev/binder");

    impl::InitializeLogMessages();
    {
        MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::Main_Daemon_started);

        impl::EarlyHMIDaemon earlyHmiDaemon;

        result = earlyHmiDaemon.start();

        MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::Main_Daemon_stopped);
    }  // explicit destruction of the daemon before TerminateLog for displaying logs from
       // destructors
    impl::TerminateLogMessages();

    common::printMarker("EarlyHMIDaemon - Finishing");
    return result;
}
