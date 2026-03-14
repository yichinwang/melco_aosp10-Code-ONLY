/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DefaultButton.h"
#include "Event.h"
#include "ExternalEvent.h"
#include "TouchEvent.h"
#include "app_consts.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::PARTS_ID_ACCEPT_BUTTON;

TEST(libStartupHMI, DefaultButtonDestructor)
{
    DefaultButton* button = new DefaultButton(PARTS_ID_ACCEPT_BUTTON, 534, 482, false,
                                              "acceptButton.png", "acceptButtonPush.png");
    delete button;
}

TEST(libStartupHMI, testNotifyEventPressed)
{
    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, false, "acceptButton.png", "acceptButtonPush.png");
    std::shared_ptr<Event> touchEvent =
        Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 534, 482, 1);
    buttonComponent->notifyEvent(touchEvent, true);

    ASSERT_TRUE(buttonComponent->isPressedState());
}

TEST(libStartupHMI, testDefaultButtonIsNotPressed)
{
    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, false, "acceptButton.png", "acceptButtonPush.png");
    std::shared_ptr<Event> touchEvent =
        Event::create<ExternalEvent>(EVENT_ID_DISCLAIMER_SHOW_ACCEPT);
    buttonComponent->notifyEvent(touchEvent, true);

    ASSERT_FALSE(buttonComponent->isPressedState());
}
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
