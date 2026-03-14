#include "FrameRateScheduler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

FrameRateScheduler::FrameRateScheduler(std::weak_ptr<IQCarCamUnit> framesProcessor,
                                       std::weak_ptr<IVideoBuffersDisplay> framesDisplay)
    : mFramesProcessor{framesProcessor}
    , mFramesDisplay{framesDisplay}
    , mFrameIndex{0}
{
}

void FrameRateScheduler::onQCarCamEvent(const EQCarCamEvent event)
{
    auto processor = mFramesProcessor.lock();
    if (event == EQCarCamEvent::EFrameReadyEvent && processor && processor->isStarted()) {
        auto reciever = mFramesDisplay.lock();
        if (reciever) {
            processor->startFrameProcessing();
            if (processor->getFrame(mFrameIndex)) {
                reciever->displayVideoBuffer(mFrameIndex);
                bool result = processor->releaseFrame(mFrameIndex);
                processor->stopFrameProcessing();
                if (!result) {
                    reciever->showBlueScreen();
                }
            }
            else {
                processor->stopFrameProcessing();
                reciever->showBlueScreen();
            }
        }
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
