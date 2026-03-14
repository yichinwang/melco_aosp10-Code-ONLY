#define LOG_TAG "RadioAudioBridge"
#define LOG_NDEBUG 1
#include <log/log.h>

#include <android-base/logging.h>
#include <hidl/HidlTransportSupport.h>

#include "BroadcastRadioAudio.h"

using android::hardware::configureRpcThreadpool;
using android::hardware::joinRpcThreadpool;
using namespace com::mitsubishielectric::RadioAudio::RadioAudioDaemon::V1_0;
//using namespace V1_0::implementation;

int main() {
	configureRpcThreadpool(4, true);

	BroadcastRadioAudio radioAudio;
	auto status = radioAudio.registerAsService();

	CHECK_EQ(status, android::OK) << "Failed to register Broadcast Radio HAL implementation";

	joinRpcThreadpool();

	return 1;
}
