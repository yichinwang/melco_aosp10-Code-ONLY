///
/// @file		RadioHALCyclicLog.cpp
/// @brief		RadioHALCyclicLog class source file
/// @author		S.Kamei
/// @date		2021/08/20
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2021/08/20,	S.Kamei,	Initial version
/// @internal
/// COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#include "RadioHALCyclicLog.h"

// ***************************************************************************
// Macro definition
// ***************************************************************************


// ***************************************************************************
// Constant definition (as for declaration a header file)
// ***************************************************************************


// ***************************************************************************
// Function definition
// ***************************************************************************


namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace nativeservice {
namespace broadcastRadioAudio {

	CyclicLogCallbackOutputHALRADIONoParam					RadioHALCyclicLog::m_fnOutputHALRADIONoParam = nullptr;
	CyclicLogCallbackOutputHALRADIOResultParam				RadioHALCyclicLog::m_fnOutputHALRADIOResultParam = nullptr;
	CyclicLogCallbackOutputHALRADIOINTParam					RadioHALCyclicLog::m_fnOutputHALRADIOINTParam = nullptr;
	CyclicLogCallbackOutputHALRADIOINTU32Param				RadioHALCyclicLog::m_fnOutputHALRADIOINTU32Param = nullptr;
	CyclicLogCallbackOutputHALRADIOU32U32Param				RadioHALCyclicLog::m_fnOutputHALRADIOU32U32Param = nullptr;

	bool RadioHALCyclicLog::m_outputFilterFlag = true;


// ***************************************************************************
// @~english
// Register callback function<br>
// @brief		Register callback function
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~japanese
// コールバック関数の登録<br>
// @brief		コールバック関数の登録
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~
	void RadioHALCyclicLog::RegisterCallbackOutputHALRADIONoParam(CyclicLogCallbackOutputHALRADIONoParam aLogCallbackFn)
	{
		m_fnOutputHALRADIONoParam = aLogCallbackFn;
	}

// ***************************************************************************
// @~english
// Register callback function<br>
// @brief		Register callback function
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~japanese
// コールバック関数の登録<br>
// @brief		コールバック関数の登録
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~
	void RadioHALCyclicLog::RegisterCallbackOutputHALRADIOResultParam(CyclicLogCallbackOutputHALRADIOResultParam aLogCallbackFn)
	{
		m_fnOutputHALRADIOResultParam = aLogCallbackFn;
	}

// ***************************************************************************
// @~english
// Register callback function<br>
// @brief		Register callback function
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~japanese
// コールバック関数の登録<br>
// @brief		コールバック関数の登録
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~
	void RadioHALCyclicLog::RegisterCallbackOutputHALRADIOINTParam(CyclicLogCallbackOutputHALRADIOINTParam aLogCallbackFn)
	{
		m_fnOutputHALRADIOINTParam = aLogCallbackFn;
	}

// ***************************************************************************
// @~english
// Register callback function<br>
// @brief		Register callback function
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~japanese
// コールバック関数の登録<br>
// @brief		コールバック関数の登録
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~
	void RadioHALCyclicLog::RegisterCallbackOutputHALRADIOINTU32Param(CyclicLogCallbackOutputHALRADIOINTU32Param aLogCallbackFn)
	{
		m_fnOutputHALRADIOINTU32Param = aLogCallbackFn;
	}

// ***************************************************************************
// @~english
// Register callback function<br>
// @brief		Register callback function
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~japanese
// コールバック関数の登録<br>
// @brief		コールバック関数の登録
// @param		[in] aLogCallbackFn	: callback function
// @return		void
// @~
	void RadioHALCyclicLog::RegisterCallbackOutputHALRADIOU32U32Param(CyclicLogCallbackOutputHALRADIOU32U32Param aLogCallbackFn)
	{
		m_fnOutputHALRADIOU32U32Param = aLogCallbackFn;
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for no parameter<br>
// @brief		RadioCyclicLog output for no parameter
// @param		[in] aLogId : Log Id
// @~japanese
// RadioCyclicLogパラメータ無出力<br>
// @brief		RadioCyclicLogパラメータ無出力
// @param		[in] aLogId : Log Id
// @~
	void RadioHALCyclicLog::outputHALRADIONoParam( const int aLogId ) {
		if(nullptr != m_fnOutputHALRADIONoParam){
			m_fnOutputHALRADIONoParam(aLogId);
		}
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for no parameter<br>
// @brief		RadioCyclicLog output for no parameter
// @param		[in] aLogId : Log Id
// @param		[in] e_result : Result
// @~japanese
// RadioCyclicLogパラメータ無出力<br>
// @brief		RadioCyclicLogパラメータ無出力
// @param		[in] aLogId : Log Id
// @param		[in] e_result : Result
// @~
	void RadioHALCyclicLog::outputHALRADIOResultParam( const int aLogId , int32_t e_result ) {
		if(nullptr != m_fnOutputHALRADIOResultParam){
			m_fnOutputHALRADIOResultParam(aLogId, e_result);
		}
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for no parameter<br>
// @brief		RadioCyclicLog output for no parameter
// @param		[in] aLogId : Log Id
// @param		[in] iVal1 : int64_t value1
// @~japanese
// RadioCyclicLogパラメータ無出力<br>
// @brief		RadioCyclicLogパラメータ無出力
// @param		[in] aLogId : Log Id
// @param		[in] iVal1 : int64_t value1
// @~
	void RadioHALCyclicLog::outputHALRADIOINTParam( const int aLogId , int64_t iVal1 ) {
		if(nullptr != m_fnOutputHALRADIOINTParam){
			m_fnOutputHALRADIOINTParam(aLogId, iVal1);
		}
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for no parameter<br>
// @brief		RadioCyclicLog output for no parameter
// @param		[in] aLogId : Log Id
// @param		[in] iVal1 : int64_t value1
// @param		[in] u32Val2 : uint32_t value2
// @~japanese
// RadioCyclicLogパラメータ無出力<br>
// @brief		RadioCyclicLogパラメータ無出力
// @param		[in] aLogId : Log Id
// @param		[in] iVal1 : int64_t value1
// @param		[in] u32Val2 : uint32_t value2
// @~
	void RadioHALCyclicLog::outputHALRADIOINTU32Param( const int aLogId , int64_t iVal1 , uint32_t u32Val2 ) {
		if(nullptr != m_fnOutputHALRADIOINTU32Param){
			m_fnOutputHALRADIOINTU32Param(aLogId, iVal1, u32Val2);
		}
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for no parameter<br>
// @brief		RadioCyclicLog output for no parameter
// @param		[in] aLogId : Log Id
// @param		[in] u32Val1 : uint32_t value1
// @param		[in] u32Val2 : uint32_t value2
// @~japanese
// RadioCyclicLogパラメータ無出力<br>
// @brief		RadioCyclicLogパラメータ無出力
// @param		[in] aLogId : Log Id
// @param		[in] u32Val1 : uint32_t value1
// @param		[in] u32Val2 : uint32_t value2
// @~
	void RadioHALCyclicLog::outputHALRADIOU32U32Param( const int aLogId , uint32_t u32Val1 , uint32_t u32Val2 ) {
		if(nullptr != m_fnOutputHALRADIOU32U32Param){
			m_fnOutputHALRADIOU32U32Param(aLogId, u32Val1, u32Val2);
		}
	}

// ***************************************************************************
// @~english
// Set flag of cyclicLog output fiSet <br>
// @brief		Set flag of cyclicLog output filter
// @param		[in] flag : flag of cyclicLog output filter
// @~japanese
// CyclicLog出力フィルタフラグ設定<br>
// @brief		CyclicLog出力フィルタフラグ設定
// @param		[in] flag : CyclicLog出力フィルタフラグ
// @~
	void RadioHALCyclicLog::setOutputFilterFlag( const bool flag )
	{
		m_outputFilterFlag = flag;
	}


}  // namespace broadcastRadioAudio
}  // namespace nativeservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
