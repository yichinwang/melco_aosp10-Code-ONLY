/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootAnimationBase.h"

#include "AssetProvider.h"
#include "DrawDestination.h"
#include "EarlyHMIDaemonLog.h"

#include "IFrameTaskSource.h"

#include <chrono>
#include <thread>
using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

/*!
 *  @if japanese
 *  @brief FPSを計測する
 *  @endif
 *  @if english
 *  @brief Measure FPS.
 *  @endif
 */
class AnimationCounter {
private:
    using clock = std::chrono::steady_clock;
    using time_point = std::chrono::time_point<clock>;
    using duration_nano = std::chrono::nanoseconds;

    duration_nano m_FrameDuration;

    time_point m_StartPoint;

    time_point m_NextPoint;

    time_point m_FinishPoint;

public:
    AnimationCounter(const uint32_t number, const uint32_t fps)
        : m_FrameDuration(0ns)
        , m_StartPoint(clock::now())
        , m_NextPoint(m_StartPoint)
        , m_FinishPoint(m_StartPoint)
    {
        // Timeout animation's is 3 seconds
        // important - splash screen doesn't have INTERRUPT
        if (number < 12 && number > 0) {
            m_FrameDuration = duration_nano{static_cast<int64_t>(s2ns(3))};
            m_FinishPoint += number * m_FrameDuration;
        }
        else if (fps > 0) {
            // d - diff between current and next timepoint
            int64_t d = s2ns(1) / fps;
            m_FrameDuration = duration_nano{d};
            m_FinishPoint = m_StartPoint + 3s;  // max time of animation is 3 seconds
        }
    }

    ~AnimationCounter() = default;  // LCOV_EXCL_LINE

    void reset()
    {
        m_StartPoint = clock::now();
        m_NextPoint = m_StartPoint + m_FrameDuration;
    }

    void printAnimationTime()
    {
        time_point timePointPrint = clock::now();
        std::chrono::duration<double, std::milli> diff = timePointPrint - m_StartPoint;
        MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::BootAnimation_anim_printtime,
              static_cast<int>(diff.count()));
    }

    void wait(const bool isLastCall)
    {
        time_point tmpPoint;
        if (isLastCall) {
            tmpPoint = m_FinishPoint;
        }
        else {
            tmpPoint = m_NextPoint;
        }
        std::this_thread::sleep_until(tmpPoint);
        m_NextPoint = clock::now() + m_FrameDuration;
    }

    bool durationIsEmpty() { return (m_FrameDuration.count() == 0); }
};

BootAnimationBase::BootAnimationBase(std::shared_ptr<IFrameTaskSource>& animationLoader)
    : m_DrawDestination(nullptr)
    , m_AnimationFinListener(nullptr)
    , m_AnimationFinCalled(false)
{
    m_AnimationLoader = animationLoader;
    const uint32_t nums = m_AnimationLoader->getNumOfFrames();
    const uint32_t fps = m_AnimationLoader->getFps();
    m_AnimationCounter = std::make_shared<AnimationCounter>(nums, fps);
}

void BootAnimationBase::setDrawDestination(std::shared_ptr<DrawDestination> drawDestination)
{
    m_DrawDestination = std::move(drawDestination);
}

void BootAnimationBase::activate()
{
    m_AnimationCounter->reset();
    m_AnimationFinCalled = false;

    activatePlatform();
}

void BootAnimationBase::deactivate()
{
    m_AnimationLoader->stop();
    deactivatePlatform();
}

void BootAnimationBase::waitForDraw()
{
    bool isLastScreen = m_AnimationLoader->isLastFrame();
    m_AnimationCounter->wait(isLastScreen);
}

void BootAnimationBase::draw()
{
    if (m_AnimationCounter->durationIsEmpty()) {
        notifyAnimationFin();
        return;
    }

    if (m_AnimationLoader->isLastFrame()) {
        m_AnimationCounter->printAnimationTime();
        notifyAnimationFin();
        return;
    }

    drawPlatform();

    if (m_DrawDestination) {
        m_DrawDestination->flush();
    }
}

void BootAnimationBase::registerAnimationFinListener(std::function<void()> animationFinListener)
{
    m_AnimationFinListener = std::move(animationFinListener);
}

void BootAnimationBase::notifyAnimationFin()
{
    if (m_AnimationFinCalled) {
        return;
    }

    if (m_AnimationFinListener) {
        m_AnimationFinListener();
    }
    m_AnimationFinCalled = true;
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
