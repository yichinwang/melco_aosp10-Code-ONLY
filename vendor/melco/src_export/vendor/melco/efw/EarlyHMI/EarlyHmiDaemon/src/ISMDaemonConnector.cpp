/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ISMDaemonConnector.h"
#include "EarlyHMIDaemonLog.h"
#include "Event.h"
#include "ExitEvent.h"
#include "ExternalEvent.h"
#include "TransitionalEvent.h"
#include "app_consts.h"
#include "libbootd/BootdClientCreator.h"
#include "platform/PlatformIntegration.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using com::mitsubishielectric::ahu::bootdaemon::lib::BootdClientCreator;
using com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using com::mitsubishielectric::ahu::earlyhmi::lib::EventQueue;
using com::mitsubishielectric::ahu::earlyhmi::lib::ExitEvent;
using com::mitsubishielectric::ahu::earlyhmi::lib::ExternalEvent;
using com::mitsubishielectric::ahu::earlyhmi::lib::TransitionalEvent;

/**
 * Listens to events from ISM Daemon
 * @ingroup ISMDaemonConnector
 */
class EarlyHmiListener : public IEarlyHmiListener {
    /**
     * lib:EventQueue for events to EarlyHMIDaemon on Early DRM
     */
    std::shared_ptr<EventQueue> m_EarlyDrmQueue;
    /**
     * lib:EventQueue for events to EarlyHMIDaemon on Main DRM
     */
    std::shared_ptr<EventQueue> m_MainDrmQueue;

public:
    EarlyHmiListener(std::shared_ptr<EventQueue> eventQueueEdrm,
                     std::shared_ptr<EventQueue> eventQueueMainDrm)
        : m_EarlyDrmQueue(eventQueueEdrm)
        , m_MainDrmQueue(eventQueueMainDrm)
    {
    }

    /**
     * Destructor
     */
    // LCOV_EXCL_START
    ~EarlyHmiListener() = default;
    // LCOV_EXCL_STOP

    /**
     * Show Simple HMI screen on Early DRM
     */
    void displayHmiViaEarlyDrm()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_simplehmi_edrm_info);
        m_EarlyDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_DISCLAIMER));
    };
    /**
     * Show Simple HMI screen on Main DRM
     */
    void displayHmiViaSurfaceflinger()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_simplehmi_sf_info);
        m_MainDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_DISCLAIMER));
    };
    /**
     * Show Startup screen on Early DRM
     */
    void showStartupAnimationViaEarlyDrm()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_startup_edrm_info);
        m_EarlyDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_STARTUP_ANIMATION));
    };
    /**
     * Show Startup screen on Main DRM
     */
    void showStartupAnimationViaSurfaceflinger()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_startup_sf_info);
        m_MainDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_STARTUP_ANIMATION));
    };
    /**
     * Show Splash screen via Surfaceflinger
     */
    void displaySplashScreenViaSurfaceflinger()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_splash_sf_info);
        m_MainDrmQueue->postEvent(Event::create<TransitionalEvent>(appconsts::SCREEN_ID_SPLASH));
    };
    /**
     * Show Disclaimer screen on Early DRM
     */
    void displayDisclaimerViaEarlyDrm()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_disclaimer_edrm_info);
        m_EarlyDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_DISCLAIMER));
    };
    /**
     * Show Disclaimer with Accept button screen on Early DRM
     */
    void displayDisclaimerWithAcceptButtonViaEarlyDrm()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_disclaimer_accept_edrm_info);
        m_EarlyDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_DISCLAIMER_WITH_ACCEPT));
    };
    /**
     * Show Disclaimer screen on Main DRM
     */
    void displayDisclaimerViaSurfaceflinger()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_disclaimer_sf_info);
        m_MainDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_DISCLAIMER));
    };
    /**
     * Show Disclaimer with Accept button screen on Main DRM
     */
    void displayDisclaimerWithAcceptButtonViaSurfaceflinger()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_disclaimer_accept_sf_info);
        m_MainDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_DISCLAIMER_WITH_ACCEPT));
    };
    /**
     * Show Transparent screen on Early DRM
     */
    void displayTouchViaEarlyDrm()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_transparent_scrn_edrm_info);
        m_EarlyDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_TRANSPARENT));
    };
    /**
     * Show Transparent screen on Main DRM
     */
    void displayTouchViaSurfaceflinger()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_transparent_scrn_sf_info);
        m_MainDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_TRANSPARENT));
    };

    void hideTouchScreen()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_hide_scrn_info);
        m_MainDrmQueue->postEvent(Event::create<ExternalEvent>(appconsts::EVENT_ID_HIDE_SCREEN));
    };

    /**
     * Show Black screen on Early DRM
     */
    void showBlackScreenViaEarlyDrm()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_black_scrn_edrm_info);
        m_EarlyDrmQueue->postEvent(Event::create<TransitionalEvent>(appconsts::SCREEN_ID_BLACK));
    };
    /**
     * Show Black screen on Main DRM
     */
    void showBlackScreenViaSurfaceflinger()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_black_scrn_sf_info);
        m_MainDrmQueue->postEvent(Event::create<TransitionalEvent>(appconsts::SCREEN_ID_BLACK));
    };
    /**
     * Show Shutdown screen on Early DRM
     */
    void showShutdownAnimationViaEarlyDrm()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_shutdown_edrm_info);
        m_EarlyDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_SHUTDOWN_ANIMATION));
    };
    /**
     * Show Shutdown screen on Main DRM
     */
    void showShutdownAnimationViaSurfaceflinger()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_shutdown_sf_info);
        m_MainDrmQueue->postEvent(
            Event::create<TransitionalEvent>(appconsts::SCREEN_ID_SHUTDOWN_ANIMATION));
    };
    /**
     * Cancel and stop Shutdown animation
     */
    void cancelShutdownAnimation()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_cancel_shutdown_info);
        m_MainDrmQueue->postEvent(
            Event::create<ExternalEvent>(appconsts::EVENT_ID_CANCEL_SHUTDOWN_ANIMATION));
    };
    /**
     * Show Accept button on Disclaimer screen
     */
    void showAcceptButton()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_show_accept_btn_info);
        m_MainDrmQueue->postEvent(
            Event::create<ExternalEvent>(appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT));
    };
    /**
     * Stop animations, do not listen to any events.
     */
    void finishRole()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_finish_role_info);
        m_EarlyDrmQueue->postEvent(Event::create<ExitEvent>());
        m_MainDrmQueue->postEvent(Event::create<ExitEvent>());
    };
    /**
     * Exit Early HMI Daemon
     */
    void endScreen()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_notify_end_scrn_info);
        m_EarlyDrmQueue->postEvent(Event::create<ExternalEvent>(appconsts::EVENT_ID_END_SCREEN));
        m_MainDrmQueue->postEvent(Event::create<ExternalEvent>(appconsts::EVENT_ID_END_SCREEN));
    };
};

/**
 * Constructor
 * @param eventQueueEdrm lib::EventQueue for events on Early DRM
 * @param eventQueueMainDrm lib::EventQueue for events on Main DRM
 * @param eventQueueExternal lib::EventQueue for events from EarlyHMIDaemon to ISM Daemon
 */
ISMDaemonConnector::ISMDaemonConnector(std::shared_ptr<EventQueue> eventQueueEdrm,
                                       std::shared_ptr<EventQueue> eventQueueMainDrm,
                                       std::shared_ptr<EventQueue> eventQueueExternal)
    : m_IsmQueue(eventQueueExternal)
{
    m_EarlyHmiListener = std::make_shared<EarlyHmiListener>(eventQueueEdrm, eventQueueMainDrm);
    m_EarlyHmiClient = BootdClientCreator::createEarlyHmiClient(
        std::weak_ptr<IEarlyHmiListener>(m_EarlyHmiListener));
    m_ExitPending = false;
}

/**
 * Start ISMDaemonConnector
 */
void ISMDaemonConnector::start()
{
    if (!m_Thread.joinable()) {
        m_Thread = std::thread([this] { run(); });
        m_ExitPending = false;
        MLOGI(LogFuncId::EARLYHMI, LogId::ISMDaemonConnector_started_info);
    }
    else {
        MLOGW(LogFuncId::EARLYHMI, LogId::ISMDaemonConnector_already_started_error);
    }
}

/**
 * Stop ISMDaemonConnector
 */
void ISMDaemonConnector::stop()
{
    if (m_Thread.joinable()) {
        m_IsmQueue->postEvent(Event::create<ExitEvent>());
        m_Thread.join();
        MLOGI(LogFuncId::EARLYHMI, LogId::ISMDaemonConnector_stopped_info);
    }
    else {
        MLOGW(LogFuncId::EARLYHMI, LogId::ISMDaemonConnector_already_stopped_error);
    }
}

/**
 * Process events from EarlyHMIDaemon and send corresponding messages to ISM Daemon
 */
void ISMDaemonConnector::run()
{
    while (!m_ExitPending) {
        m_IsmQueue->waitForNextEvent();
        std::shared_ptr<Event> event = m_IsmQueue->getNextEvent();

        if (event == nullptr) {
            continue;
        }

        if (event->getEventType() == Event::EventType_ExternalEvent) {
            std::shared_ptr<ExternalEvent> externalEvent =
                std::static_pointer_cast<ExternalEvent>(event);

            MLOGI(LogFuncId::EARLYHMI, LogId::ISMDaemonConnector_received_event_info,
                  externalEvent->toString());

            switch (externalEvent->getEventId()) {
            case appconsts::EVENT_ID_NOTIFY_EARLY_HMI_READY:
                m_EarlyHmiClient->notifyEarlyHmiReady();
                break;

            case appconsts::EVENT_ID_DISCLAIMER_IS_READY_TO_END:
                m_EarlyHmiClient->disclaimerIsReadyToEnd();
                break;

            case appconsts::EVENT_ID_SPLASH_SCREEN_DISPLAY_END:
                m_EarlyHmiClient->splashScreenDisplayEnd();
                break;

            case appconsts::EVENT_ID_SHUTDOWN_SCREEN_DISPLAY_END:
                m_EarlyHmiClient->shutdownScreenDisplayEnd();
                break;
            default:
                break;
            }
        }
        else if (event->getEventType() == Event::EventType_ExitEvent) {
            MLOGI(LogFuncId::EARLYHMI, LogId::ISMDaemonConnector_received_exit_event);
            m_ExitPending = true;
        }
        else {
            MLOGW(LogFuncId::EARLYHMI, LogId::ISMDaemonConnector_event_unknown_type_error,
                  static_cast<int32_t>(event->getEventType()));
        }
    }  // LCOV_EXCL_LINE

    MLOGI(LogFuncId::EARLYHMI, LogId::ISMDaemonConnector_stop_thread_info);
}

// LCOV_EXCL_START
}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
