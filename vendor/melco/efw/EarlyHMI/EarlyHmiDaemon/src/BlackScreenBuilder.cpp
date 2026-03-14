/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BlackScreenBuilder.h"
#include "ColorLayerComponent.h"

#include "ComponentList.h"
#include "EventQueue.h"
#include "ExitEvent.h"
#include "HmiScreenEntity.h"
#include "app_consts.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using com::mitsubishielectric::ahu::earlyhmi::lib::ColorLayerComponent;
using com::mitsubishielectric::ahu::earlyhmi::lib::ComponentList;
using com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using com::mitsubishielectric::ahu::earlyhmi::lib::ExternalEvent;
using com::mitsubishielectric::ahu::earlyhmi::lib::HmiScreenEntity;
using com::mitsubishielectric::ahu::earlyhmi::lib::screenconsts::ScreenState;

/**
 * @defgroup BlackScreen Black Screen
 * @ingroup EarlyHMIDaemon
 */

/**
 * @return ID of this screen
 */
uint32_t BlackScreenBuilder::getId() { return (uint32_t)appconsts::SCREEN_ID_BLACK; }

/**
 * Build ScreenEntity for Black Screen
 * @param platform type of platform
 * @param eventQueue lib::EventQueue for events from ISMDaemonConnector
 * @param eventQueueExternal lib::EventQueue for events to ISMDaemonConnector
 * @return ScreenEntity for Black Screen
 */
std::shared_ptr<ScreenEntity> BlackScreenBuilder::build(
    PlatformType_t platform,
    std::shared_ptr<EventQueue> eventQueue,
    std::shared_ptr<EventQueue> eventQueueExternal)
{
    (void)eventQueueExternal;

    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    uint32_t color = 0xFF000000;

    componentList->add(
        std::make_shared<ColorLayerComponent>(appconsts::PARTS_ID_BACKGROUND, 0, 0, true, color));

    std::shared_ptr<HmiScreenEntity> screen =
        std::make_shared<HmiScreenEntity>(platform, getId(), componentList, eventQueue);

    return screen;
}

// LCOV_EXCL_START
}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
