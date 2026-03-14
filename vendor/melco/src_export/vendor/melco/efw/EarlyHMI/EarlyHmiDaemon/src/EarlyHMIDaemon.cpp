/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHMIDaemon.h"

#include "app_consts.h"

#include "AssetProvider.h"
#include "BlackScreenBuilder.h"
#include "DisclaimerAcceptScreenBuilder.h"
#include "DisclaimerScreenBuilder.h"
#include "EarlyHMIDaemonLog.h"
#include "EventQueue.h"
#include "ExitEvent.h"
#include "ISMDaemonConnector.h"
#include "ShutdownScreenBuilder.h"
#include "SplashScreenBuilder.h"
#include "StartupScreenBuilder.h"
#include "TransitionalEvent.h"
#include "TransparentScreenBuilder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using com::mitsubishielectric::ahu::earlyhmi::lib::AssetProvider;
using com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using com::mitsubishielectric::ahu::earlyhmi::lib::ExitEvent;
using com::mitsubishielectric::ahu::earlyhmi::lib::ExternalEvent;
using com::mitsubishielectric::ahu::earlyhmi::lib::PlatformAndroid;
using com::mitsubishielectric::ahu::earlyhmi::lib::PlatformEarlyDrm;
using com::mitsubishielectric::ahu::earlyhmi::lib::TransitionalEvent;

/**
 * @brief Class used for handling events in EarlyHMIDaemon on Main DRM
 * @ingroup EarlyHMIDaemon
 */
class MainDrmEventListener {
private:
    std::shared_ptr<EventQueue> m_eventQueueEdrm; /*!< Event queue, used by eDrm platform */

    bool m_shouldDeinitEdrm; /*!< Used for determine is eDrm platform need to be deinitialized */

public:
    /**
     * @brief Constructor
     * @param eventQueueEdrm eDrm platform event queue ptr
     */
    MainDrmEventListener(std::shared_ptr<EventQueue> eventQueueEdrm)
        : m_eventQueueEdrm(std::move(eventQueueEdrm))
        , m_shouldDeinitEdrm(false)
    {
    }
    ~MainDrmEventListener()
    {
        MLOGD(LogFuncId::EARLYHMI, LogId::EarlyHmiListener_destructor_debug);
    }

    /**
     * @brief 1st frame rendered event listener
     */
    void firstFrameRenderedOnMainDrm()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::MainDrmEventListener_1st_frame_rendered_clbk_info);
        m_eventQueueEdrm->postEvent(Event::create<ExitEvent>());
        m_shouldDeinitEdrm = true;
    }

    /**
     * @brief Get deinit flag of eDrm platform
     */
    bool shouldDeinitEdrm() const
    {
        MLOGD(LogFuncId::EARLYHMI, LogId::MainDrmEventListener_should_deinit_edrm_info,
              static_cast<int32_t>(m_shouldDeinitEdrm));
        return m_shouldDeinitEdrm;
    }
};

EarlyHMIDaemon::EarlyHMIDaemon()
    : m_eventQueueExternal(std::make_shared<EventQueue>())
    , m_eventQueueEdrm(std::make_shared<EventQueue>())
    , m_viewEdrm(
          std::make_shared<HmiView>(PlatformEarlyDrm, m_eventQueueEdrm, m_eventQueueExternal))
    , m_applicationEdrm(std::make_unique<Application>(m_viewEdrm))
    , m_eventQueueMainDrm(std::make_shared<EventQueue>())
    , m_viewMainDrm(
          std::make_shared<HmiView>(PlatformAndroid, m_eventQueueMainDrm, m_eventQueueExternal))
    , m_applicationMainDrm(std::make_unique<Application>(m_viewMainDrm))
{
    AssetProvider::getInstance().setBaseDir("/vendor/odm/usr/share/earlyhmi");
}

EarlyHMIDaemon::~EarlyHMIDaemon()
{
    MLOGD(LogFuncId::EARLYHMI, LogId::EarlyHMIDaemon_destructor_debug);
}

/**
 * Start EarlyHMIDaemon
 * @return EarlyHMIDaemon exit status: 0 - no error, 1 - with errors
 */
int EarlyHMIDaemon::start()
{
    int err = EXIT_SUCCESS;

    ISMDaemonConnector daemonConnector =
        ISMDaemonConnector(m_eventQueueEdrm, m_eventQueueMainDrm, m_eventQueueExternal);
    daemonConnector.start();

    MLOGD(LogFuncId::EARLYHMI, LogId::EarlyHMIDaemon_edrm_ready_debug);
    if (!m_applicationMainDrm->initialize()) {
        MLOGW(LogFuncId::EARLYHMI, LogId::EarlyHMIDeamon_maindrm_init_error);

        daemonConnector.stop();
        m_eventQueueEdrm->postEvent(Event::create<ExitEvent>());
        err = EXIT_FAILURE;
        goto exit;
    }
    MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHMIDaemon_maindrm_init_success_debug);

    addScreenBuilders(m_viewMainDrm);

    m_applicationMainDrm->start();

    m_eventQueueExternal->postEvent(
        Event::create<ExternalEvent>(appconsts::EVENT_ID_NOTIFY_EARLY_HMI_READY));

    m_applicationMainDrm->join();
    MLOGD(LogFuncId::EARLYHMI, LogId::EarlyHMIDaemon_mainDrm_join_debug);
    daemonConnector.stop();

    waitForEndScreenEvent(m_eventQueueMainDrm);

exit:
    return err;
}

void EarlyHMIDaemon::addScreenBuilders(std::shared_ptr<HmiView> view)
{
    view->addScreenBuilder(std::make_unique<StartupScreenBuilder>());
    view->addScreenBuilder(std::make_unique<SplashScreenBuilder>());
    view->addScreenBuilder(std::make_unique<DisclaimerScreenBuilder>());
    view->addScreenBuilder(std::make_unique<ShutdownScreenBuilder>());
    view->addScreenBuilder(std::make_unique<DisclaimerAcceptScreenBuilder>());
    view->addScreenBuilder(std::make_unique<BlackScreenBuilder>());
    view->addScreenBuilder(std::make_unique<TransparentScreenBuilder>());
}

void EarlyHMIDaemon::waitForEndScreenEvent(std::shared_ptr<EventQueue> eventQueue)
{
    MLOGI(LogFuncId::EARLYHMI, LogId::EarlyHMIDaemon_waitForEndScreenEvent);
    while (true) {
        eventQueue->waitForNextEvent();
        std::shared_ptr<Event> event = eventQueue->getNextEvent();
        if (event->getEventType() == Event::EventType_ExternalEvent &&
            std::static_pointer_cast<ExternalEvent>(event)->getEventId() ==
                appconsts::EVENT_ID_END_SCREEN) {
            break;
        }
    }  // LCOV_EXCL_LINE
}

// LCOV_EXCL_START
}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP
