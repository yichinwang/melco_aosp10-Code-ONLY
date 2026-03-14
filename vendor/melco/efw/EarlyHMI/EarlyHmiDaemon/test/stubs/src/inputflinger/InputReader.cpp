/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputReader.h"

namespace android {

sp<EventHubInterface> InputReader::eventHub = nullptr;
sp<InputReaderPolicyInterface> InputReader::inputPolicy = nullptr;
sp<InputListenerInterface> InputReader::inputListener = nullptr;

void InputReaderConfiguration::setPhysicalDisplayViewport(ViewportType viewportType,
                                                          const DisplayViewport& viewport)
{
    viewportSetup = viewport;
    viewportTypeSetup = viewportType;
}

InputReader::InputReader(const sp<EventHubInterface>& eventHub,
                         const sp<InputReaderPolicyInterface>& policy,
                         const sp<InputListenerInterface>& listener)
{
    InputReader::eventHub = eventHub;
    InputReader::inputPolicy = policy;
    InputReader::inputListener = listener;
}

InputReader::~InputReader() {}

void InputReader::loopOnce() {}

}  // namespace android