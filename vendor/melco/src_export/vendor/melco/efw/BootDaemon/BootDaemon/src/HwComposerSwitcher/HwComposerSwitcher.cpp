/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HwComposerSwitcher.h"

#include "BootDaemonLog.h"

#include <vendor/display/config/1.0/IDisplayConfig.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

/**
 * New instance is obtained each time, so we do not need to care about its death.
 */

void HwComposerSwitcher::enableDisplaying()
{
    const auto displayConfig = vendor::display::config::V1_0::IDisplayConfig::getService();
    displayConfig->toggleScreenUpdate(true);
    MLOGI(LogFuncId::BOOTD, LogId::HwComposerSwitcher_enableDisplaying);
}

void HwComposerSwitcher::disableDisplaying()
{
    const auto displayConfig = vendor::display::config::V1_0::IDisplayConfig::getService();
    displayConfig->toggleScreenUpdate(false);
    MLOGI(LogFuncId::BOOTD, LogId::HwComposerSwitcher_disableDisplaying);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
