/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HmiScreenEntity.h"
#include "AbstractButton.h"
#include "ColorLayerComponent.h"
#include "EarlyHMIDaemonLog.h"
#include "EventQueue.h"
#include "ImageComponent.h"
#include "TextComponent.h"
#include "TouchEvent.h"
#include "app_consts.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

HmiScreenEntity::HmiScreenEntity(PlatformType_t platform,
                                 uint32_t screenId,
                                 std::shared_ptr<ComponentList> componentList,
                                 std::shared_ptr<EventQueue> eventQueue)
    : ScreenEntity(platform, screenId)
    , m_previousPressComponentID(INVALID_ID)
    , m_ClickEventDisabled(false)
    , m_ComponentList(componentList)
    , m_eventQueue(eventQueue)
{
}

std::shared_ptr<ComponentDrawerBase> HmiScreenEntity::createComponentDrawer(
    std::shared_ptr<Component> comp)
{
    int type = comp->getType();

    switch (type) {
    case ComponentTypes::ImageType: {
        std::shared_ptr<ImageComponent> pic = std::static_pointer_cast<ImageComponent>(comp);
        return PlatformIntegration::CreateImageDrawer(platformType, pic, m_DrawDestination,
                                                      m_imageLoader);
    }

    case ComponentTypes::ButtonType: {
        std::shared_ptr<AbstractButton> button = std::static_pointer_cast<AbstractButton>(comp);
        return PlatformIntegration::CreateButtonDrawer(platformType, button, m_DrawDestination,
                                                       m_imageLoader);
    }

    case ComponentTypes::ColorLayerType: {
        std::shared_ptr<ColorLayerComponent> colorLayer =
            std::static_pointer_cast<ColorLayerComponent>(comp);
        return PlatformIntegration::CreateColorLayerDrawer(platformType, colorLayer,
                                                           m_DrawDestination);
    }

    case ComponentTypes::TextType: {
        std::shared_ptr<TextComponent> textComp = std::static_pointer_cast<TextComponent>(comp);
        return PlatformIntegration::CreateTextDrawer(platformType, textComp, m_DrawDestination);
    }

    case ComponentTypes::TextButtonType: {
        std::shared_ptr<AbstractButton> button = std::static_pointer_cast<AbstractButton>(comp);
        return PlatformIntegration::CreateTextButtonDrawer(platformType, button, m_DrawDestination,
                                                           m_imageLoader);
    }

    default:
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::HmiScreenEntity_create_unknowncomponent,
              comp->getId());
        return nullptr;
    }
}

void HmiScreenEntity::activate()
{
    if (m_ComponentList == nullptr) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::HmiScreenEntity_activate_error);
        return;
    }

    std::vector<std::shared_ptr<Component>>& components = m_ComponentList->getComponents();
    int componentCount = components.size();

    m_drawers.clear();
    m_drawers.reserve(componentCount);

    for (int i = 0; i < componentCount; i++) {
        std::shared_ptr<Component> comp = components.at(i);
        std::shared_ptr<ComponentDrawerBase> drawer = createComponentDrawer(comp);

        m_drawers.push_back(drawer);
    }
    m_drawers.shrink_to_fit();

    ScreenEntity::activate();
}

void HmiScreenEntity::deactivate()
{
    m_drawers.clear();
    m_drawers.reserve(0);
    m_drawers.shrink_to_fit();

    ScreenEntity::deactivate();
}

void HmiScreenEntity::draw()
{
    m_DrawDestination->clear();

    int max = m_drawers.size();
    for (int i = 0; i < max; i++) {
        m_drawers[i]->draw();
    }
    m_DrawDestination->flush();
}

void HmiScreenEntity::notifyEvent(std::shared_ptr<Event> event)
{
    if (event->getEventType() == Event::EventType_ExternalEvent) {
        std::shared_ptr<ExternalEvent> externalEvent =
            std::static_pointer_cast<ExternalEvent>(event);
        if (externalEvent->getEventId() == impl::appconsts::EVENT_ID_HIDE_SCREEN &&
            m_ScreenID == impl::appconsts::SCREEN_ID_TRANSPARENT) {
            m_ClickEventDisabled = true;
        }
    }

    if (event->getEventType() == Event::EventType_TouchEvent) {
        std::shared_ptr<TouchEvent> touchEvent = std::static_pointer_cast<TouchEvent>(event);

        std::shared_ptr<Component> comp =
            m_ComponentList->searchVisibleContainsComponent(touchEvent->getX(), touchEvent->getY());

        // If receiving the Release event,
        // release event is notified to component which receives Press event.
        // Releaseだった場合、Pressされた部品に通知する。
        if (touchEvent->getAction() == TouchEvent::ACTION_BUTTON_RELEASE) {
            if (m_previousPressComponentID != INVALID_ID) {
                std::shared_ptr<Component> previousComp =
                    m_ComponentList->searchComponentById(m_previousPressComponentID);
                long compId = INVALID_ID;

                if (comp != nullptr) {
                    compId = comp->getId();
                }

                // If the component that received Press event
                // and the component that received the release event are the same,
                // it will be notified later, so it do not notify in here.
                // press した部品と release した部品が同一の場合は、
                // あとで通知されるので、ここでは通知しない。
                if ((comp == nullptr) || (compId != m_previousPressComponentID)) {
                    previousComp->notifyEvent(event, false);
                }
            }
        }

        if (comp == nullptr) {
            // No parts in touched position.
            // タッチされた場所に部品が無かった
            m_previousPressComponentID = INVALID_ID;
            return;
        }

        bool pressed = touchEvent->getAction() == TouchEvent::Action::ACTION_BUTTON_PRESS;

        bool click = false;

        if (pressed) {
            m_previousPressComponentID = comp->getId();
            auto infoItr = m_clickWithInfoListenerMap.find(m_previousPressComponentID);
            if (infoItr != m_clickWithInfoListenerMap.end() && !m_ClickEventDisabled) {
                m_clickWithInfoListenerMap[comp->getId()](touchEvent);
            }
        }
        else {
            if (((int64_t)comp->getId()) == m_previousPressComponentID) {
                click = true;
                // When press Component & release Component is same Component, event occur.
                // press & releaseが同一部品の時は、イベントを発生させる。
                auto itr = m_clickListenerMap.find(comp->getId());
                auto infoItr = m_clickWithInfoListenerMap.find(comp->getId());

                if (itr != m_clickListenerMap.end()) {
                    m_clickListenerMap[comp->getId()]();
                }
                if (infoItr != m_clickWithInfoListenerMap.end() && !m_ClickEventDisabled) {
                    m_clickWithInfoListenerMap[comp->getId()](touchEvent);
                }
            }

            m_previousPressComponentID = INVALID_ID;
        }

        comp->notifyEvent(event, click);
    }  // LCOV_EXCL_LINE
    else {
        ScreenEntity::notifyEvent(event);
    }
}

std::shared_ptr<Component> HmiScreenEntity::getComponent(uint32_t componentId)
{
    return m_ComponentList->searchComponentById(componentId);
}

void HmiScreenEntity::waitForDraw() { m_eventQueue->waitForNextEvent(); }

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
