/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
*   \file sxm_sn_defs.h $
*   \author Leslie French (refactoring by Ozzy Romero)
*   \date 07/24/2014
*
*    The sxm_sn_constants.c implements the Subscription Notification functionally
*
********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_SUBNOTIFICATION

#include <string.h>

/** 
Used for the Subscription Notification Calculation. Defines the 
number of days in the month Used   
*/
const char XmMonthDays[12] = {
        31,             //January
        28,             //February
        31,             //March
        30,             //April
        31,             //May
        30,             //June
        31,             //July
        31,             //August
        30,             //September
        31,             //October
        30,             //November
        31              //December
};




/*****************************************************************************/
/*        Short Text String Format                                           */
/*****************************************************************************/
/** 
Subscription Notification Text String Reason Codes 2 & 4.   
*/
const char SXM_Renew_Title[15] = 	   {"Keep SXM! Call"};

/** 
Subscription Notification Text String Reason Code 5.   
*/
const char SXM_Renew_Title2[15] = 	   {"Renew SXM Call"};

/** 
Subscription Notification Text String Reason Codes 0,7,9,10,27,12 & 26.
*/
const char SXM_CallSXM_Title[14] =     {"Call SiriusXM"};

/** 
Subscription Notification Text String Reason Code 8.
*/
const char SXM_RenewCall_Title[15] =   {"Renew Now Call"};

/** 
Subscription Notification Text String Reason Codes 24 & 25.
*/
const char SXM_Welcome_Title[15] =     {"Welcome to SXM"};

/** 
Subscription Notification Phone Number for Reason Code 0.
*/
const char SXM_Phone15[13] = {"866-303-7474"};

/** 
Subscription Notification Phone Number for Reason Code 27.
*/
const char SXM_Phone3[13] = {"866-695-2846"};

/** 
Subscription Notification Phone Number for Reason Code 2.
*/
const char SXM_Phone1[13] = {"855-568-SAVE"};

/** 
Subscription Notification Phone Number for Reason Code 4.
*/
const char SXM_Phone4[13] = {"855-761-SAVE"};

/** 
Subscription Notification Phone Number for Reason Codes 5,7 & 12.
*/
const char SXM_Phone2[13] = {"877-438-9677"};

/** 
Subscription Notification Phone Number for Reason Code 8.
*/
const char SXM_Phone16[13] = {"888-973-6396"};

/** 
Subscription Notification Phone Number for Reason Code 9 & 10.
*/
const char SXM_Phone5[13] = {"866-695-2846"};

/** 
Subscription Notification Phone Number for Reason Code 24.
*/
const char SXM_Phone6[13] = {"855-889-1796"};

/** 
Subscription Notification Phone Number for Reason Code 25.
*/
const char SXM_Phone7[13] = {"855-582-2378"};

/** 
Subscription Notification Phone Number for Reason Code 26.
*/
const char SXM_Phone8[13] = {"855-543-8796"};



/*****************************************************************************/
/*        Long Text String Format                                            */
/*****************************************************************************/
/** 
Subscription Notification Long Text String for Reason Codes 0,7,27 & 12.
*/
const char SXM_AcctUpdate_Title[39] =     {"SXM account update needed. Please Call"};

/** 
Subscription Notification Long Text String for Reason Code 2.
*/
const char SXM_SubWillEndCall_Title[47] = {"Your SXM trial will end soon. To keep SXM call"};

/** 
Subscription Notification Long Text String for Reason Code 4.
*/
const char SXM_KeepSXMT_Title[53] =       {"Your SXM Radio trial will end soon. To keep SXM call"};

/** 
Subscription Notification Long Text String for Reason Code 5.
*/
const char SXM_KeepSXMS_Title[61] =       {"Your SXM Radio subscription will end soon. To keep SXM call:"};

/** 
Subscription Notification Long Text String for Reason Code 8.
*/
const char SXM_SubWillEnd_Title[42] =     {"Your SXM Radio Subscription will end soon"};

/** 
Subscription Notification Long Text String for Reason Codes 9 & 10.
*/
const char SXM_Call_Title[14] =           {"Call SiriusXM"};

/** 
Subscription Notification Long Text String for Reason Codes 24 & 25.
*/
const char SXM_WelcomeLong_Title[47] =    {"Welcome to your SiriusXM trial. Call for info!"};

/** 
Subscription Notification Long Text String for Reason Code 26.
*/
const char SXM_SpecialOffer_Title[48] =   {"Special offer for SiriusXM service. Call today!"};

/** 
Subscription Notification Long Text String for Reason Code 8.
*/
const char SXM_Phone11[30] =              {"888-9RENEWNOW\n(888-973-6396)"};

/** 
Subscription Notification Long Text String for Reason Code 24.
*/
const char SXM_Phone12[13] =              {"855-889-1SXM"};

/** 
Subscription Notification Long Text String for Reason Code 25.
*/
const char SXM_Phone13[13] =              {"855-582-BEST"};

/** 
Subscription Notification Long Text String for Reason Code 26.
*/
const char SXM_Phone14[29] =              {"855-5-GETSXM\n(855-543-8796)"};

#endif /* SXM_USE_SUBNOTIFICATION */
