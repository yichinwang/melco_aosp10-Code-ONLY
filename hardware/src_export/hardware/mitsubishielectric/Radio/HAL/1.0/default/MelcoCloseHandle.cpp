/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED */

#include "MelcoCloseHandle.h"
#include "RadioHALCyclicLog.h"
#include "RadioHALLog.h"
#include "RequnRegisterAnnouncementListener.h"

namespace android {
namespace hardware {
namespace broadcastradio {
namespace melco {
namespace V1_0 {
namespace implementation {

MelcoCloseHandle::MelcoCloseHandle(ForeControl& foreControl)
    : mForeControl(foreControl)
{
    RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoCloseHandle::%s\n", __func__ );
}

// Methods from IMelcoCloseHandle follow.
Return<void> MelcoCloseHandle::close() {
	
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoCloseHandle::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_MELCOCLOSEHANDLE_CLOSE );
	
	mIsClosed = true;
	
	RequnRegisterAnnouncementListener* unRegister = new RequnRegisterAnnouncementListener();
	if( nullptr != unRegister) {
		mForeControl.addRequest(unRegister);
	} else {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new RegisterTunerSession error\n", __func__);
	}

    // TODO implement
    return Void();
}


// Methods from ::android::hidl::base::V1_0::IBase follow.

//IMelcoCloseHandle* HIDL_FETCH_IMelcoCloseHandle(const char* /* name */) {
//    return new MelcoCloseHandle();
//}

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android

