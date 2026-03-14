/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventQueue.h"
#include "Event.h"
#include "ExternalEvent.h"
#include "app_consts.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::
    EVENT_ID_DISCLAIMER_IS_READY_TO_END;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT;

TEST(libStartupHMI_EventQueue, EventQueueDestructor)
{
    EventQueue* queue = new EventQueue();
    delete queue;
}

TEST(libStartupHMI_EventQueue, testPostEvent)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();

    eventQueue->postEvent(Event::create<ExternalEvent>(EVENT_ID_DISCLAIMER_IS_READY_TO_END));
    std::shared_ptr<Event> event = eventQueue->getNextEvent();

    ASSERT_EQ(event->getEventType(), Event::EventType_ExternalEvent);

    // add event without getting it
    // test destructor with not empty queue
    eventQueue->postEvent(Event::create<ExternalEvent>(EVENT_ID_DISCLAIMER_SHOW_ACCEPT));
}

TEST(libStartupHMI_EventQueue, testPostEventNull)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    eventQueue->postEvent(nullptr);

    ASSERT_EQ(eventQueue->getNextEvent(), nullptr);
}

TEST(libStartupHMI_EventQueue, EmptyQueueGetEvent)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();

    ASSERT_EQ(eventQueue->getNextEvent(), nullptr);
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
