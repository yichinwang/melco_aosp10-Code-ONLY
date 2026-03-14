/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MonitorEventProcessor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

MonitorEventProcessor::MonitorEventProcessor(IMonitorNotifier& eventNotifier,
                                             IKeyEventProcessor& keyEventProcessor,
                                             IMonitorKeyConverter& keyConverter)
    : mMonitorNotifier{eventNotifier}
    , mNextKeyEventProcessor{keyEventProcessor}
    , mKeyConverter{keyConverter}
{
}

void MonitorEventProcessor::processKeyPressEvent(KeyUniqueId keyUniqueId)
{
    EKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToMonitorEKey(keyUniqueId, key);

    if (keyFound) {
        mMonitorNotifier.notifyKeyPressEvent(key);
    }

    mNextKeyEventProcessor.processKeyPressEvent(keyUniqueId);
}

void MonitorEventProcessor::processKeyShortPressEvent(KeyUniqueId keyUniqueId)
{
    EKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToMonitorEKey(keyUniqueId, key);

    if (keyFound) {
        mMonitorNotifier.notifyKeyShortPressEvent(key);
    }

    mNextKeyEventProcessor.processKeyShortPressEvent(keyUniqueId);
}

void MonitorEventProcessor::processKeyLongPressEvent(KeyUniqueId keyUniqueId)
{
    EKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToMonitorEKey(keyUniqueId, key);

    if (keyFound) {
        mMonitorNotifier.notifyKeyLongPressEvent(key);
    }

    mNextKeyEventProcessor.processKeyLongPressEvent(keyUniqueId);
}

void MonitorEventProcessor::processKeyReleaseEvent(KeyUniqueId keyUniqueId)
{
    EKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToMonitorEKey(keyUniqueId, key);

    if (keyFound) {
        mMonitorNotifier.notifyKeyReleaseEvent(key);
    }

    mNextKeyEventProcessor.processKeyReleaseEvent(keyUniqueId);
}

void MonitorEventProcessor::processKnobTurnEvent(KeyUniqueId keyUniqueId, int data)
{
    EKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToMonitorEKey(keyUniqueId, key);

    if (keyFound) {
        mMonitorNotifier.notifyKnobTurnEvent(key, data);
    }

    mNextKeyEventProcessor.processKnobTurnEvent(keyUniqueId, data);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
