/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Application.h"
#include <DrawDestination.h>
#include <HmiView.h>

#include "BootAnimationBase.h"
#include "EGLWindowManager.h"
#include "EarlyHMIDaemonLog.h"
#include "Event.h"
#include "EventHandler.h"
#include "EventQueue.h"
#include "TransitionalEvent.h"
#include "platform/PlatformIntegration.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
/**
 * @brief libStartupHmi namespace
 * @ingroup libStartupHmi
 */
namespace lib {

Application::Application(std::shared_ptr<HmiView> view)
    : m_View(view)
    , m_EGLWindowManager(nullptr)
    , m_ExitPending(false)
{
}

Application::~Application()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::Application_destructor_start_debug,
          m_View ? PlatformIntegration::getPlatformByEnum(m_View->getPlatformType()) : "nullptr");
    if (m_EGLWindowManager != nullptr) {
        m_EGLWindowManager->finalize();
    }
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::Application_destructor_end_debug,
          m_View ? PlatformIntegration::getPlatformByEnum(m_View->getPlatformType()) : "nullptr");
}  // LCOV_EXCL_LINE

bool Application::initialize()
{
    if (m_View == nullptr) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::Application_view_error);
        return false;
    }
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::Application_initialize,
          PlatformIntegration::getPlatformByEnum(m_View->getPlatformType()));

    m_EGLWindowManager = PlatformIntegration::CreateEGLWindowManager(m_View->getPlatformType());

    bool ret = m_EGLWindowManager->initialize();

    if (!ret) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::Application_windowmanager_error);
        return false;
    }

    ret = m_View->initialize(std::static_pointer_cast<DrawDestination>(m_EGLWindowManager));

    if (!ret) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::Application_viewinit_error);
        return false;
    }

    return true;
}

bool Application::start()
{
    m_Thread = std::thread([this] { run(); });

    return true;
}

void Application::run()
{
    bool ret = m_EGLWindowManager->switchCurrent();
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::Application_run,
          PlatformIntegration::getPlatformByEnum(m_View->getPlatformType()));

    if (!ret) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::Application_switchcurrent_error);
    }
    else {
        while (!m_ExitPending) {
            // Wait + イベント取得
            m_View->waitForDraw();
            std::shared_ptr<Event> event = m_View->getEventQueue()->getNextEvent();

            if (event != nullptr) {
                if (event->getEventType() == Event::EventType_ExitEvent) {
                    m_ExitPending = true;
                }
                else {
                    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::Application_notifying_event,
                          PlatformIntegration::getPlatformByEnum(m_View->getPlatformType()),
                          event->toString());
                    m_View->notifyEvent(event);
                }
            }

            m_View->draw();
        }
    }
}

void Application::join()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::Application_join_debug,
          PlatformIntegration::getPlatformByEnum(m_View->getPlatformType()));
    if (m_Thread.joinable()) {
        m_Thread.join();
    }
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::Application_join_end,
          PlatformIntegration::getPlatformByEnum(m_View->getPlatformType()));
}

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
