/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <HmiView.h>
#include <vector>

#include "EarlyHMIDaemonLog.h"
#include "Event.h"
#include "EventQueue.h"
#include "InputEventMonitor.h"
#include "TransitionalEvent.h"
#include "platform/PlatformIntegration.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

HmiView::HmiView(const PlatformType_t platform,
                 std::shared_ptr<EventQueue> eventQueue,
                 std::shared_ptr<EventQueue> eventQueueExternal)
    : m_FirstFrameRendered(false)
    , m_FirstFrameRenderedListener(nullptr)
    , m_activeScreen(nullptr)
    , m_ImageLoader(std::make_shared<ImageLoader>())
    , m_DrawDestination(nullptr)
    , m_platformType(platform)
    , m_eventQueue(eventQueue)
    , m_eventQueueExternal(eventQueueExternal)
    , m_InputEventMonitor(nullptr)
{
}

HmiView::~HmiView()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_destructor_start_debug,
          PlatformIntegration::getPlatformByEnum(m_platformType));
    if (m_InputEventMonitor != nullptr) {
        if (m_InputEventMonitor->isStarted()) {
            m_InputEventMonitor->stopMonitoring();
        }
    }
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_destructor_end_debug,
          PlatformIntegration::getPlatformByEnum(m_platformType));
}  // LCOV_EXCL_LINE

void HmiView::draw()
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_draw,
          PlatformIntegration::getPlatformByEnum(m_platformType));
    if (m_activeScreen == nullptr) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_draw_activescreen_error);
        return;
    }
    m_activeScreen->draw();

    if (!m_FirstFrameRendered) {
        m_FirstFrameRendered = true;
        if (m_FirstFrameRenderedListener != nullptr) {
            MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_draw_1st_frame_notify_info);
            m_FirstFrameRenderedListener();
        }
        else {
            MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_draw_1st_frame_info);
        }
    }
}

void HmiView::notifyEvent(std::shared_ptr<Event> event)
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_notifying_event, event->toString());
    // process screen transition
    if (event->getEventType() == Event::EventType_TranstionalEvent) {
        std::shared_ptr<TransitionalEvent> transitionalEvent =
            std::static_pointer_cast<TransitionalEvent>(event);
        auto it = m_screenEntityBuilderMap.find(transitionalEvent->getScreenId());

        if (it == m_screenEntityBuilderMap.end()) {
            MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_screenbuild_error);
            return;
        }

        auto newScreen = m_screenEntityBuilderMap[transitionalEvent->getScreenId()]->build(
            m_platformType, m_eventQueue, m_eventQueueExternal);

        if (m_activeScreen != nullptr) {
            if (m_activeScreen->getTouchHandlingEnabled()) {
                m_InputEventMonitor->stopMonitoring();
            }
            m_activeScreen->deactivate();
        }

        newScreen->initialize(m_ImageLoader, m_DrawDestination);
        if (newScreen->getTouchHandlingEnabled()) {
            m_InputEventMonitor->startMonitoring();
        }
        newScreen->activate();

        m_activeScreen = newScreen;

        return;
    }

    if (m_activeScreen == nullptr) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_notify_activescreen_error);
        return;
    }

    m_activeScreen->notifyEvent(event);
}

void HmiView::addScreenBuilder(std::unique_ptr<ScreenEntityBuilder> builder)
{
    m_screenEntityBuilderMap[builder->getId()] = std::move(builder);
}

bool HmiView::initialize(std::shared_ptr<DrawDestination> drawDestination)
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_initialize,
          PlatformIntegration::getPlatformByEnum(m_platformType));
    m_DrawDestination = drawDestination;

    m_InputEventMonitor = PlatformIntegration::CreateInputEventMonitor(
        m_platformType, m_eventQueue, m_DrawDestination->getHeight(),
        m_DrawDestination->getWidth());

    if (!m_InputEventMonitor->initialize()) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_inputinit_error);
        return false;
    }

    return true;
}

void HmiView::waitForDraw()
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::HmiView_waitForDraw,
          PlatformIntegration::getPlatformByEnum(m_platformType));
    // process waitForDraw if there is active screen and it is not suspended
    if (m_activeScreen != nullptr && !m_activeScreen->getSuspendedState()) {
        m_activeScreen->waitForDraw();
    }
    else {
        m_eventQueue->waitForNextEvent();
    }
}

PlatformType_t HmiView::getPlatformType() { return m_platformType; }

std::shared_ptr<EventQueue> HmiView::getEventQueue() { return m_eventQueue; }

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP