/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AnimationReader.h"
#include "Animation.h"
#include "LogConstants.h"
#include <EarlyLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

AnimationReader::AnimationReader(IStorageDevice& startupAnimationStorage,
                                 IStorageDevice& splashAnimationStorage,
                                 IHeaderReader& headerReader,
                                 IFrameReader& frameReader,
                                 IFrameDecompressor& frameDecompressor)
    : mStartupAnimationStorage{startupAnimationStorage}
    , mSplashAnimationStorage{splashAnimationStorage}
    , mHeaderReader{headerReader}
    , mFrameReader{frameReader}
    , mFrameDecompressor{frameDecompressor}
{
}

std::unique_ptr<IAnimation> AnimationReader::readStartupAnimation()
{
    std::unique_ptr<IAnimation> animation = readAnimation(mStartupAnimationStorage);

    if (animation != nullptr) {
        common::EarlyLogI(EARLYMAIN_TAG,
                          "AnimationReader::readStartupAnimation: Animation has been read: %s",
                          static_cast<std::string>(*animation).c_str());
    }
    else {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "AnimationReader::readStartupAnimation: Failed to read animation");
    }

    return animation;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::unique_ptr<IAnimation> AnimationReader::readSplashAnimation()
{
    std::unique_ptr<IAnimation> animation = readAnimation(mSplashAnimationStorage);

    if (animation != nullptr) {
        common::EarlyLogI(EARLYMAIN_TAG,
                          "AnimationReader::readSplashAnimation: Animation has been read: %s",
                          static_cast<std::string>(*animation).c_str());
    }
    else {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "AnimationReader::readSplashAnimation: Failed to read animation");
    }

    return animation;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::unique_ptr<IAnimation> AnimationReader::readAnimation(IStorageDevice& storageDevice)
{
    std::unique_ptr<IAnimation> animation{nullptr};

    if (storageDevice.open()) {
        auto header = mHeaderReader.read(storageDevice);

        if (header != nullptr) {
            std::vector<std::unique_ptr<IFrame>> frames = mFrameReader.read(storageDevice, *header);

            if (frames.size() == header->numOfFrames) {
                animation = std::make_unique<Animation>(std::move(header), std::move(frames));
                const bool framesDecompressed = mFrameDecompressor.process(*animation);

                if (!framesDecompressed) {
                    animation = nullptr;
                }
            }
        }

        storageDevice.close();
    }

    return animation;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
