/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "TMDTEST"

#include <libtouchmonitor/libTouchMonitor.h>

#include <log/log.h>

#include <thread>

using namespace com::mitsubishielectric::ahu::touchmonitordaemon;

class TouchEventListener final : public ITouchEventListener {
public:
    void onTouchEvent(const std::vector<input_event>& inputEvents)
    {
        ALOGI("Touch events received, cout %ld", inputEvents.size());
        for (const auto& inputEvent : inputEvents) {
            ALOGI("type %d, code %d, value %d", inputEvent.type, inputEvent.code, inputEvent.value);
        }
    }
};

int main()
{
    ALOGI("Daemon started");
    auto client = ITouchMonitor::create();

    auto listener = std::make_shared<TouchEventListener>();
    client->subscribe(listener);

    while (true) {
        using namespace std::chrono_literals;

        ALOGI("Starting client...");
        client->start();
        std::this_thread::sleep_for(5s);

        ALOGI("Stoping client...");
        client->stop();
        std::this_thread::sleep_for(5s);
    }

    return 0;
}
