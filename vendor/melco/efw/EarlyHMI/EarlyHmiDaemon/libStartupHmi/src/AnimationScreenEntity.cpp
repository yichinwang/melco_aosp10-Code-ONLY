/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "AnimationScreenEntity.h"

#include "platform/PlatformIntegration.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

AnimationScreenEntity::AnimationScreenEntity(PlatformType_t platform,
                                             uint32_t screenId,
                                             const std::string& animationPath)
    : ScreenEntity(platform, screenId)
{
    m_BootAnimation = PlatformIntegration::CreateBootAnimation(platformType, animationPath);
}

void AnimationScreenEntity::activate()
{
    m_BootAnimation->setDrawDestination(m_DrawDestination);

    m_BootAnimation->activate();

    ScreenEntity::activate();
}

void AnimationScreenEntity::deactivate()
{
    m_BootAnimation->deactivate();

    ScreenEntity::deactivate();
}

void AnimationScreenEntity::waitForDraw() { m_BootAnimation->waitForDraw(); }

void AnimationScreenEntity::draw() { m_BootAnimation->draw(); }

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
