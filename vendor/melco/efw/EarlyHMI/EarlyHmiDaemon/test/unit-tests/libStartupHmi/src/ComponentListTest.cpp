/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ComponentList.h"
#include "DefaultButton.h"
#include "ImageComponent.h"
#include "app_consts.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::PARTS_ID_ACCEPT_BUTTON;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::PARTS_ID_BACKGROUND;

TEST(libStartupHMI, ComponentListDestructor)
{
    ComponentList* list = new ComponentList();
    delete list;
}

TEST(libStartupHMI, testInitComponentList)
{
    std::shared_ptr<ComponentList> componentList = nullptr;
    componentList = std::make_shared<ComponentList>();

    ASSERT_TRUE(componentList);
}

TEST(libStartupHMI, testAdd)
{
    std::shared_ptr<ComponentList> componentList = nullptr;
    componentList = std::make_shared<ComponentList>();
    componentList->add(nullptr);
    ASSERT_EQ(componentList->getComponentCount(), 0);
    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(PARTS_ID_BACKGROUND, 0, 0, true, "bg1280x768.png");
    componentList->add(imageComponent);

    ASSERT_EQ(componentList->searchVisibleContainsComponent(0, 0), imageComponent);
    ASSERT_EQ(componentList->getComponentCount(), 1);
}

TEST(libStartupHMI, testSearchVisibleContainsComponent)
{
    std::shared_ptr<ComponentList> componentList = nullptr;
    componentList = std::make_shared<ComponentList>();
    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(PARTS_ID_BACKGROUND, 0, 0, true, "bg1280x768.png");
    componentList->add(imageComponent);
    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, false, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);

    ASSERT_EQ(componentList->searchVisibleContainsComponent(0, 0), imageComponent);
    ASSERT_EQ(componentList->searchVisibleContainsComponent(534, 482), nullptr);
    ASSERT_EQ(componentList->searchVisibleContainsComponent(534, 480), nullptr);
    ASSERT_EQ(componentList->searchVisibleContainsComponent(530, 482), nullptr);
}

TEST(libStartupHMI, testSearchComponentById)
{
    std::shared_ptr<ComponentList> componentList = nullptr;
    componentList = std::make_shared<ComponentList>();
    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(PARTS_ID_BACKGROUND, 0, 0, true, "bg1280x768.png");
    componentList->add(imageComponent);

    ASSERT_EQ(componentList->searchComponentById(PARTS_ID_BACKGROUND), imageComponent);
    ASSERT_EQ(componentList->searchComponentById(PARTS_ID_ACCEPT_BUTTON), nullptr);
}
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
