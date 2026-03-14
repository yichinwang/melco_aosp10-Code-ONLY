/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/EventProcessorUnit.h"
#include "EventProcessor/InternalEventPusher.h"

#include "LogConstants.h"

#define NOTIFICATION_PERIOD_MS 30

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

EventProcessorUnit::EventProcessorUnit(std::shared_ptr<QCarCamUnit> qCarCamNotifier)
    : mQCarCamNotifier{qCarCamNotifier}
    , mEventDispatcher{std::make_shared<EventDispatcher>()}
    , mEventsHandler{mEventDispatcher}
    , mEarlyMainEventReceiver{std::make_shared<EarlyMainEventReceiver>()}
{
}

void EventProcessorUnit::init()
{
    if (mQCarCamNotifier)
        mQCarCamNotifier->subscribeToQCarCamEvents(mEventsHandler);

    mEarlyMainClient =
        earlymainlib::EarlymClientCreator::createEarlyCameraClient(mEarlyMainEventReceiver);

    mEarlyMainNotification = std::unique_ptr<NotificationTimer>(new NotificationTimer(
        mEventDispatcher, mEarlyMainClient.get(), NOTIFICATION_PERIOD_MS, ANSWER_TIMEOUT_MS));

    if (mEarlyMainEventReceiver) {
        mEarlyMainEventReceiver->addListener(mEventsHandler);
        mEarlyMainEventReceiver->addListener(*mEarlyMainNotification);
    }
}

void EventProcessorUnit::start()
{
    if (mEarlyMainNotification)
        mEarlyMainNotification->start();

    mEventDispatcher->start();
}

void EventProcessorUnit::stop()
{
    if (mEarlyMainNotification)
        mEarlyMainNotification->stop();

    mEventDispatcher->stop();
}

void EventProcessorUnit::deinit()
{
    EarlyLogI("EventProcessorUnit::deinit: Remove listeners");

    if (mQCarCamNotifier)
        mQCarCamNotifier->unsubscribeFromQCarCamEvents(mEventsHandler);

    if (mEarlyMainEventReceiver) {
        mEarlyMainEventReceiver->removeListener(mEventsHandler);
        if (mEarlyMainNotification)
            mEarlyMainEventReceiver->removeListener(*mEarlyMainNotification);
    }

    EarlyLogI("EventProcessorUnit::deinit: Reset mEarlyMainClient");
    mEarlyMainClient.reset();

    EarlyLogI("EventProcessorUnit::deinit: complete");
}

void EventProcessorUnit::notifyFinished()
{
    if (mEarlyMainClient)
        mEarlyMainClient->earlyCameraFinished();
}

void EventProcessorUnit::subscribeInternalEventsListener(IInternalEventListener& listener)
{
    mEventDispatcher->addListener(listener);
}

void EventProcessorUnit::unsubscribeInternalEventsListener(IInternalEventListener& listener)
{
    mEventDispatcher->removeListener(listener);
}

std::unique_ptr<IInternalEventPusher> EventProcessorUnit::getEventPusher()
{
    return std::make_unique<InternalEventPusher>(mEventDispatcher);
}

std::shared_ptr<IEventDispatcher> EventProcessorUnit::getEventDispatcher()
{
    return mEventDispatcher;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
