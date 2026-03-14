///
/// @file		RadioVpCallback.cpp
/// @brief		RadioVpCallback class source file
/// @author		K.Nagaoka
/// @date		2018/09/25
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2018/09/25,	K.Nagaoka,	Initial version
/// @internal
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#include "RadioVpCallback.h"
#include "RadioVpState.h"
#include "ReqNotifyVpState.h"
#include "RadioHALLog.h"

// ***************************************************************************
// Macro definition
// ***************************************************************************


// ***************************************************************************
// Constant definition (as for declaration a header file)
// ***************************************************************************


// ***************************************************************************
// Function definition
// ***************************************************************************


namespace android {
namespace hardware {
namespace broadcastradio {
namespace melco {
namespace V1_0 {
namespace implementation {

// ***************************************************************************
// @~english
// Initialize member variable<br>
// @brief		Constructor
// @param		[in] foreControl	: ForeControl Object
// @~japanese	
// メンバ変数の初期化を行う<br>
// @brief		コンストラクタ
// @param		[in] foreControl	: ForeControlオブジェクト
// @~
	RadioVpCallback::RadioVpCallback(ForeControl* foreControl)
#ifdef VPD_SUPPORT
								: mForeControl(foreControl)
#endif
	{
		// warinig対策
		if(foreControl != nullptr){}
	}

// ***************************************************************************
// @~english
// Destruction processing<br>
// @brief		Destructor
// @~japanese
// 破棄処理を行う<br>
// @brief		デストラクタ
// @~
	RadioVpCallback::~RadioVpCallback()
	{
	}

#ifdef VPD_SUPPORT
// ***************************************************************************
// @~english
// Receive SystemStateChange<br>
// @brief		Receive SystemStateChange
// @param		[in] state	: state
// @return		void
// @~japanese
// システム状態変化通知受信処理<br>
// @brief		システム状態変化通知受信
// @param		[in] state	: state
// @return		void
// @~
    void RadioVpCallback::onSystemStateChange(EVpdState state)
	{
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("[RadioHAL]RadioVpCallback::%s start state(%d)\n", __func__, state);

		uint8_t chgState = RadioVpState::C_VP_STATE_UNKNOWN;

		switch(state){
			case EVpdState::APP_START_NA:
			{
				chgState = RadioVpState::C_VP_STATE_APP_START_NA;
				break;
			}
			case  EVpdState::APP_START_COLDBOOT:
			{
				chgState = RadioVpState::C_VP_STATE_APP_START_COLDBOOT;
				break;
			}
			case  EVpdState::APP_STOP:
			{
				chgState = RadioVpState::C_VP_STATE_APP_STOP;
				break;
			}
			case  EVpdState::APP_RESUME:
			{
				chgState = RadioVpState::C_VP_STATE_APP_RESUME;
				break;
			}
			case  EVpdState::APP_RESTART:
			{
				chgState = RadioVpState::C_VP_STATE_APP_RESTART;
				break;
			}
			default :
			{
				break;
			}
		}

		if( chgState != RadioVpState::C_VP_STATE_UNKNOWN) {
			ReqNotifyVpState* notifyVpState = new ReqNotifyVpState(chgState);
			if( notifyVpState != nullptr) {
				mForeControl->addRequest(notifyVpState);
			} else {
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("[RadioHAL]RadioVpCallback::%s new notifyVpState error\n", __func__);
			}
		}

		return;
	
	}
#endif

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
