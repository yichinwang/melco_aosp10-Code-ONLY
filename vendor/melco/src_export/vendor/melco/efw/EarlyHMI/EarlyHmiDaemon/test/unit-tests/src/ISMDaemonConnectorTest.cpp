/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "EarlyHMIDaemonLog.h"
#include "Event.h"
#include "EventQueue.h"
#include "ExitEvent.h"
#include "ExternalEvent.h"
#include "ISMDaemonConnector.h"
#include "LogChecker.h"
#include "TransitionalEvent.h"
#include "app_consts.h"
#include "libbootd/BootdClientCreator.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using com::mitsubishielectric::ahu::bootdaemon::lib::BootdClientCreator;
using ::com::mitsubishielectric::ahu::bootdaemon::lib::IEarlyHmiClient;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::HmiScreenEntity_activate_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::ISMDaemonConnector_already_stopped_error;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::EventQueue;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::ExitEvent;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::ExternalEvent;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::TransitionalEvent;
using ::com::mitsubishielectric::ahu::earlyhmi::test::getLogChecker;

class TestQueue : public EventQueue {
private:
    std::queue<std::unique_ptr<Event>> m_EventQueue;

public:
    void setNextEvent(std::unique_ptr<Event> event) { m_EventQueue.push(std::move(event)); }

    std::unique_ptr<Event> getNextEvent()
    {
        std::unique_ptr<Event> event = nullptr;
        if (!m_EventQueue.empty()) {
            event = std::move(m_EventQueue.front());
            m_EventQueue.pop();
        }
        return event;
    }
};

TEST(ISM_Daemon_Connector, notifyEarlyHmiReady)
{
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(queue, queue, queue);
    IEarlyHmiClient::resetCounters();
    connector->start();

    queue->postEvent(Event::create<ExternalEvent>(appconsts::EVENT_ID_NOTIFY_EARLY_HMI_READY));

    // Sleep is necessary because there is a delay between posting event and processing it
    usleep(5000);
    ASSERT_EQ(1, IEarlyHmiClient::getNotifyEarlyHmiReadyCounter());

    IEarlyHmiClient::resetCounters();
    connector->stop();
}

TEST(ISM_Daemon_Connector, disclaimerIsReadyToEnd)
{
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(queue, queue, queue);
    connector->start();

    queue->postEvent(Event::create<ExternalEvent>(appconsts::EVENT_ID_DISCLAIMER_IS_READY_TO_END));

    // Sleep is necessary because there is a delay between posting event and processing it
    usleep(5000);
    ASSERT_EQ(1, IEarlyHmiClient::getDisclaimerIsReadyToEndCounter());

    IEarlyHmiClient::resetCounters();
    connector->stop();
}

TEST(ISM_Daemon_Connector, splashScreenDisplayEnd)
{
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(queue, queue, queue);
    connector->start();

    queue->postEvent(Event::create<ExternalEvent>(appconsts::EVENT_ID_SPLASH_SCREEN_DISPLAY_END));

    // Sleep is necessary because there is a delay between posting event and processing it
    usleep(5000);
    ASSERT_EQ(1, IEarlyHmiClient::getSplashScreenDisplayEndCounter());

    IEarlyHmiClient::resetCounters();
    connector->stop();
}

TEST(ISM_Daemon_Connector, shutdownScreenDisplayEnd)
{
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(queue, queue, queue);
    connector->start();

    queue->postEvent(Event::create<ExternalEvent>(appconsts::EVENT_ID_SHUTDOWN_SCREEN_DISPLAY_END));

    // Sleep is necessary because there is a delay between posting event and processing it
    usleep(5000);
    ASSERT_EQ(1, IEarlyHmiClient::getShutdownScreenDisplayEndCounter());

    IEarlyHmiClient::resetCounters();
    connector->stop();
}

TEST(ISM_Daemon_Connector, externalEventWithInvalidId)
{
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(queue, queue, queue);
    connector->start();

    queue->postEvent(Event::create<ExternalEvent>(-1));

    usleep(5000);
    ASSERT_EQ(0, IEarlyHmiClient::getNotifyEarlyHmiReadyCounter());
    ASSERT_EQ(0, IEarlyHmiClient::getDisclaimerIsReadyToEndCounter());
    ASSERT_EQ(0, IEarlyHmiClient::getSplashScreenDisplayEndCounter());
    ASSERT_EQ(0, IEarlyHmiClient::getShutdownScreenDisplayEndCounter());

    connector->stop();
}

TEST(ISM_Daemon_Connector, invalidEvent)
{
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(queue, queue, queue);
    connector->start();

    queue->postEvent(Event::create<Event>());

    usleep(5000);
    ASSERT_EQ(0, IEarlyHmiClient::getNotifyEarlyHmiReadyCounter());
    ASSERT_EQ(0, IEarlyHmiClient::getDisclaimerIsReadyToEndCounter());
    ASSERT_EQ(0, IEarlyHmiClient::getSplashScreenDisplayEndCounter());
    ASSERT_EQ(0, IEarlyHmiClient::getShutdownScreenDisplayEndCounter());

    connector->stop();
}

TEST(ISM_Daemon_Connector, testStartAlreadyStarted)
{
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(queue, queue, queue);
    getLogChecker().clear();
    connector->start();
    connector->start();
    connector->stop();
    EXPECT_TRUE(getLogChecker().check(ISMDaemonConnector_already_started_error));
}

TEST(ISM_Daemon_Connector, testStopNotStarted)
{
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(queue, queue, queue);
    getLogChecker().clear();
    connector->stop();
    EXPECT_TRUE(getLogChecker().check(ISMDaemonConnector_already_stopped_error));
}

TEST(ISM_Daemon_Connector, testDisplayHmiViaEarlyDrm)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->displayHmiViaEarlyDrm();
    std::shared_ptr<Event> event = edrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_DISCLAIMER, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testDisplayHmiViaSurfaceflinger)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->displayHmiViaSurfaceflinger();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_DISCLAIMER, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testShowStartupAnimationViaEarlyDrm)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->showStartupAnimationViaEarlyDrm();
    std::shared_ptr<Event> event = edrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_STARTUP_ANIMATION, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testShowStartupAnimationViaSurfaceflinger)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->showStartupAnimationViaSurfaceflinger();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_STARTUP_ANIMATION, transitEvent->getScreenId());
}

/* displaySplashScreenViaSurfaceflinger is available in GEN3, but not in R1LR */
TEST(ISM_Daemon_Connector, testShowSplashScreenViaSurfaceflinger)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->displaySplashScreenViaSurfaceflinger();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_SPLASH, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testDisplayDisclaimerViaEarlyDrm)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->displayDisclaimerViaEarlyDrm();
    std::shared_ptr<Event> event = edrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_DISCLAIMER, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testDisplayDisclaimerViaSurfaceflinger)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->displayDisclaimerViaSurfaceflinger();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_DISCLAIMER, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testDisplayDisclaimerWithAcceptButtonViaEarlyDrm)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->displayDisclaimerWithAcceptButtonViaEarlyDrm();
    std::shared_ptr<Event> event = edrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_DISCLAIMER_WITH_ACCEPT, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testDisplayDisclaimerWithAcceptButtonViaSurfaceflinger)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->displayDisclaimerWithAcceptButtonViaSurfaceflinger();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_DISCLAIMER_WITH_ACCEPT, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testDisplayTouchViaEarlyDrm)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->displayTouchViaEarlyDrm();
    std::shared_ptr<Event> event = edrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_TRANSPARENT, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testDisplayTouchViaSurfaceflinger)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->displayTouchViaSurfaceflinger();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_TRANSPARENT, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testHideTouchScreen)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->hideTouchScreen();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_ExternalEvent, event->getEventType());

    std::shared_ptr<ExternalEvent> externalEvent = std::static_pointer_cast<ExternalEvent>(event);

    EXPECT_EQ(appconsts::EVENT_ID_HIDE_SCREEN, externalEvent->getEventId());
}

TEST(ISM_Daemon_Connector, testShowBlackScreenViaEarlyDrm)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->showBlackScreenViaEarlyDrm();
    std::shared_ptr<Event> event = edrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_BLACK, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testShowBlackScreenViaSurfaceflinger)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->showBlackScreenViaSurfaceflinger();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_BLACK, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testShowShutdownAnimationViaEarlyDrm)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->showShutdownAnimationViaEarlyDrm();
    std::shared_ptr<Event> event = edrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_SHUTDOWN_ANIMATION, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testShowShutdownAnimationViaSurfaceflinger)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->showShutdownAnimationViaSurfaceflinger();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_TranstionalEvent, event->getEventType());

    std::shared_ptr<TransitionalEvent> transitEvent =
        std::static_pointer_cast<TransitionalEvent>(event);

    EXPECT_EQ(appconsts::SCREEN_ID_SHUTDOWN_ANIMATION, transitEvent->getScreenId());
}

TEST(ISM_Daemon_Connector, testCancelShutdownAnimation)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->cancelShutdownAnimation();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_ExternalEvent, event->getEventType());

    std::shared_ptr<ExternalEvent> externalEvent = std::static_pointer_cast<ExternalEvent>(event);

    EXPECT_EQ(appconsts::EVENT_ID_CANCEL_SHUTDOWN_ANIMATION, externalEvent->getEventId());
}

TEST(ISM_Daemon_Connector, testShowAcceptButton)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->showAcceptButton();
    std::shared_ptr<Event> event = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(event);
    EXPECT_EQ(Event::EventType_ExternalEvent, event->getEventType());

    std::shared_ptr<ExternalEvent> externalEvent = std::static_pointer_cast<ExternalEvent>(event);

    EXPECT_EQ(appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT, externalEvent->getEventId());
}

TEST(ISM_Daemon_Connector, testFinishRole)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->finishRole();
    std::shared_ptr<Event> mainEvent = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(mainEvent);
    EXPECT_EQ(Event::EventType_ExitEvent, mainEvent->getEventType());
    std::shared_ptr<Event> earlyEvent = edrmQueue->getNextEvent();
    ASSERT_TRUE(earlyEvent);
    EXPECT_EQ(Event::EventType_ExitEvent, earlyEvent->getEventType());
}

TEST(ISM_Daemon_Connector, testEndScreen)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> externalQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);

    BootdClientCreator::getListener().lock()->endScreen();

    std::shared_ptr<Event> mainEvent = mainDrmQueue->getNextEvent();
    ASSERT_TRUE(mainEvent);
    EXPECT_EQ(Event::EventType_ExternalEvent, mainEvent->getEventType());

    std::shared_ptr<ExternalEvent> externalMainEvent =
        std::static_pointer_cast<ExternalEvent>(mainEvent);

    EXPECT_EQ(appconsts::EVENT_ID_END_SCREEN, externalMainEvent->getEventId());

    std::shared_ptr<Event> earlyEvent = edrmQueue->getNextEvent();
    ASSERT_TRUE(earlyEvent);
    EXPECT_EQ(Event::EventType_ExternalEvent, earlyEvent->getEventType());

    std::shared_ptr<ExternalEvent> externalEarlyEvent =
        std::static_pointer_cast<ExternalEvent>(earlyEvent);

    EXPECT_EQ(appconsts::EVENT_ID_END_SCREEN, externalEarlyEvent->getEventId());
}

TEST(ISM_Daemon_Connector, testRunNullEvent)
{
    std::shared_ptr<EventQueue> edrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> mainDrmQueue = std::make_shared<EventQueue>();
    std::shared_ptr<TestQueue> externalQueue = std::make_shared<TestQueue>();
    externalQueue->setNextEvent(nullptr);
    externalQueue->setNextEvent(Event::create<ExitEvent>());

    std::shared_ptr<ISMDaemonConnector> connector =
        std::make_shared<ISMDaemonConnector>(edrmQueue, mainDrmQueue, externalQueue);
    connector->start();
    externalQueue->postEvent(Event::create<TransitionalEvent>(appconsts::SCREEN_ID_TRANSPARENT));
    usleep(1000);
    connector->stop();
}
}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
