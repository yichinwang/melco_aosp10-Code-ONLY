/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <FactoryAnimationLoader.h>
#include <Frame.h>
#include <FrameUnpacker.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

std::shared_ptr<IFrameUnpacker> FactoryAnimationLoader::generateFrameUnpacker(
    const ssize_t frameSize,
    IFrameTaskSource& taskSource,
    const int idx)
{
    return std::make_shared<FrameUnpacker>(frameSize, taskSource, idx);
}

std::shared_ptr<IFrame> FactoryAnimationLoader::generateFrameTasks(uint32_t count)
{
    return std::make_shared<Frame>(count);
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com