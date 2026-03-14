/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisclaimerScreenBuilder.h"
#include "AssetProvider.h"
#include "ColorLayerComponent.h"
#include "Component.h"
#include "ComponentList.h"
#include "CpuCom.h"
#include "DefaultButton.h"
#include "DisclaimerScreenProperties.h"
#include "EventQueue.h"
#include "ExitEvent.h"
#include "HmiScreenEntity.h"
#include "ImageComponent.h"
#include "SystemVarsProvider.h"
#include "TextButton.h"
#include "TextComponent.h"
#include "Timer.h"
#include <thread>

#include "app_consts.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using ::com::mitsubishielectric::ahu::cpucom::ICpuCom;

using com::mitsubishielectric::ahu::earlyhmi::lib::AssetProvider;
using com::mitsubishielectric::ahu::earlyhmi::lib::ColorLayerComponent;
using com::mitsubishielectric::ahu::earlyhmi::lib::ComponentList;
using com::mitsubishielectric::ahu::earlyhmi::lib::DefaultButton;
using com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using com::mitsubishielectric::ahu::earlyhmi::lib::ExternalEvent;
using com::mitsubishielectric::ahu::earlyhmi::lib::HmiScreenEntity;
using com::mitsubishielectric::ahu::earlyhmi::lib::ImageComponent;
using com::mitsubishielectric::ahu::earlyhmi::lib::SystemVarsProvider;
using com::mitsubishielectric::ahu::earlyhmi::lib::TextButton;
using com::mitsubishielectric::ahu::earlyhmi::lib::TextComponent;
using com::mitsubishielectric::ahu::earlyhmi::lib::Timer;
using com::mitsubishielectric::ahu::earlyhmi::lib::screenconsts::ScreenState;

/**
 * @defgroup DisclaimerScreen Disclaimer screen
 * @ingroup EarlyHMIDaemon
 */

/**
 * @ingroup DisclaimerScreen
 */
namespace disclamerscreenconsts {
static const common::CpuCommand TOUCH_SOUND_COMMAND = {0x95, 0x16};
};  // namespace disclamerscreenconsts

/**
 * @ingroup DisclaimerScreen
 */
class DisclaimerEventListener {
private:
    std::shared_ptr<ComponentList> m_ComponentList;
    /**
     * lib::EventQueue for events from ISMDaemonConnector
     */
    std::shared_ptr<EventQueue> m_eventQueue;
    /**
     * lib::EventQueue for events to ISMDaemonConnector
     */
    std::shared_ptr<EventQueue> m_eventQueueExternal;
    /**
     * true if Accept button has been clicked
     */
    bool m_acceptButtonClicked;
    /**
     * Accept button timer handler
     */
    std::shared_ptr<Timer> m_timerButton;

    std::unique_ptr<ICpuCom> mCpuCom = nullptr;

public:
    DisclaimerEventListener(std::shared_ptr<ComponentList>& componentList,
                            std::shared_ptr<EventQueue> eventQueue,
                            std::shared_ptr<EventQueue> eventQueueExternal)
        : m_ComponentList(componentList)
        , m_eventQueue(std::move(eventQueue))
        , m_eventQueueExternal(std::move(eventQueueExternal))
        , m_acceptButtonClicked(false)
    {
        mCpuCom = ICpuCom::create();
    }

    /**
     * Destructor. Waits for internal thread to stop
     */
    ~DisclaimerEventListener()
    {
        if (m_timerButton != nullptr) {
            m_timerButton->stop();
        }
    }

    /**
     * Show accept button instead of Loading banner
     */
    void showAcceptButton(std::shared_ptr<ExternalEvent>)
    {
        m_ComponentList->searchComponentById(appconsts::PARTS_ID_LOADING)->setVisible(false);
        m_ComponentList->searchComponentById(appconsts::PARTS_ID_ACCEPT_BUTTON)->setVisible(true);

        m_timerButton = Timer::start(5000, &DisclaimerEventListener::timeout, this, false);
    }

    /**
     * Screen shown timeout
     */
    void timeout()
    {
        m_eventQueueExternal->postEvent(
            Event::create<ExternalEvent>(appconsts::EVENT_ID_DISCLAIMER_IS_READY_TO_END));
    }

    /**
     * Refreshes screen periodically
     */
    void refresh()
    {
        m_eventQueue->postEvent(Event::create<ExternalEvent>(appconsts::EVENT_ID_REFRESH));
    }

    /**
     * Handles screen activated event
     */
    void activated() {}

    /**
     * Handles screen deactivated event
     */
    void deactivated()
    {
        if (m_timerButton != nullptr) {
            m_timerButton->stop();
        }
    }

    /**
     * Handles Accept button clicked event
     */
    void acceptButtonClicked()
    {
        if (!m_acceptButtonClicked) {
            m_acceptButtonClicked = true;

            if (m_timerButton != nullptr) {
                m_timerButton->stop();
            }
            m_eventQueueExternal->postEvent(
                Event::create<ExternalEvent>(appconsts::EVENT_ID_DISCLAIMER_IS_READY_TO_END));

            std::vector<uint8_t> data(3);
            data[0] = 1;  // Sequence
            data[1] = 0;  // Default key tone
            data[2] = 0;  // Not pre-recorded
            mCpuCom->send(disclamerscreenconsts::TOUCH_SOUND_COMMAND, data);
        }
    }
};

/**
 * @return ID of this screen
 */
uint32_t DisclaimerScreenBuilder::getId() { return appconsts::SCREEN_ID_DISCLAIMER; }

/**
 * Build ScreenEntity for Disclaimer Screen
 * @param platform type of platform
 * @param eventQueue lib::EventQueue for events from ISMDaemonConnector
 * @param eventQueueExternal lib::EventQueue for events to ISMDaemonConnector
 * @return ScreenEntity for Disclaimer Screen
 */
std::shared_ptr<ScreenEntity> DisclaimerScreenBuilder::build(
    PlatformType_t platform,
    std::shared_ptr<EventQueue> eventQueue,
    std::shared_ptr<EventQueue> eventQueueExternal)
{
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    // Add Components to ComponentList.

    DisclaimerScreenProperties layout(
        *AssetProvider::getInstance().getProperties("disclaimer-layout.json"));

    componentList->add(std::make_shared<ColorLayerComponent>(appconsts::PARTS_ID_FILL, 0, 0, true,
                                                             layout.getBgFillColor()));

    const uint32_t logoImageX = layout.getLogoImageX();
    const uint32_t logoImageY = layout.getLogoImageY();
    componentList->add(std::make_shared<ImageComponent>(appconsts::PARTS_ID_LOGO, logoImageX,
                                                        logoImageY, true, "disclaimer_logo.png"));

    componentList->add(std::make_shared<TextComponent>(appconsts::PARTS_ID_DISCLAIMER_TITLE,
                                                       *layout.getTitle(), true, 0));

    if (layout.getText1()->getTextName() != "empty") {
        componentList->add(std::make_shared<TextComponent>(appconsts::PARTS_ID_DISCLAIMER_TEXT,
                                                           *layout.getText1(), true,
                                                           layout.getTextLineSpacing()));
    }

    if (layout.getText2()->getTextName() != "empty") {
        componentList->add(std::make_shared<TextComponent>(appconsts::PARTS_ID_DISCLAIMER_TEXT,
                                                           *layout.getText2(), true,
                                                           layout.getTextLineSpacing()));
    }

    if (layout.getText3()->getTextName() != "empty") {
        componentList->add(std::make_shared<TextComponent>(appconsts::PARTS_ID_DISCLAIMER_TEXT,
                                                           *layout.getText3(), true,
                                                           layout.getTextLineSpacing()));
    }

    componentList->add(std::make_shared<TextButton>(
        appconsts::PARTS_ID_ACCEPT_BUTTON, false, "acceptButton.png", "acceptButtonPush.png",
        *layout.getAcceptText(), *layout.getAcceptPushedText()));

    componentList->add(std::make_shared<TextComponent>(appconsts::PARTS_ID_LOADING,
                                                       *layout.getLoadingText(), true, 0));

    std::shared_ptr<DisclaimerEventListener> eventListener =
        std::make_shared<DisclaimerEventListener>(componentList, eventQueue, eventQueueExternal);
    std::shared_ptr<HmiScreenEntity> screen =
        std::make_shared<HmiScreenEntity>(platform, getId(), componentList, eventQueue);

    screen->setTouchHandlingEnabled(true);

    /**
     * ボタンのIDと、メソッドの参照を引数で登録する事により、ボタン押下時の通知をメソッドで受けられるようになる。
     * Register button ID and method reference.
     * By doing this, the method will be called when the button is clicked.
     */

    screen->registerClickListener(appconsts::PARTS_ID_ACCEPT_BUTTON,
                                  &DisclaimerEventListener::acceptButtonClicked, eventListener);

    screen->registerExternalEventListener(appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT,
                                          &DisclaimerEventListener::showAcceptButton,
                                          eventListener);

    screen->registerStateChangeListener(ScreenState::DEACTIVATE,
                                        &DisclaimerEventListener::deactivated, eventListener);

    screen->registerStateChangeListener(ScreenState::ACTIVATE, &DisclaimerEventListener::activated,
                                        eventListener);

    return screen;
}

// LCOV_EXCL_START
}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP