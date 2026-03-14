
/************************************************************************
 *                                                                      *
 *            SXM_SN_INTERNAL.H                                         *
 *            ===================                                       *
 *            SN =  (Subscriber Notification)                           *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if SXM_USE_SUBNOTIFICATION

#include <string.h>
#include "sxm_sn_internal.h"
#include "sxm_sn_defs.h"

/***************************************************************************//**
 * The function sxm_sn_init initializes all the variable for the SN algorithm.
 *
 *
 * \return No return value for this function. 
 *
 ******************************************************************************/
void sxm_sn_init(SN_STRUCT *profile)
{
    INT8 x;
    
    //Clear out all SN profile variables
    profile->suspend_day = 0;
    profile->suspend_month = 0;
    profile->suspend_year = 0;
    profile->current_day = 0;
    profile->current_month = 0;
    profile->current_year = 0;
    
    //Null out the string arrays with spaces
    for (x = 0; x < (SHORT_MESSAGE_SIZE - 1); x++)
    {
        //Clear out with spaces
        profile->Short_Message[x] = 0x20;
        profile->Short_Phone[x] = 0x20;	
    }
    
    profile->Short_Message[SHORT_MESSAGE_SIZE-1] = 0x0;
    profile->Short_Phone[SHORT_MESSAGE_SIZE-1] = 0x0;
    
    //Null out the string arrays with spaces
    for (x = 0; x < (LONG_MESSAGE_SIZE - 1); x++)
    {
        //Clear out with spaces
        profile->Long_Message[x] = 0x20;
        profile->Long_Phone[x] = 0x20;
    }
    
    profile->Long_Message[LONG_MESSAGE_SIZE-1] = 0x0;
    profile->Long_Phone[LONG_MESSAGE_SIZE-1] = 0x0;

}

/***************************************************************************//**
 * The function sxm_sn_current_day_calc calculates the count to the next event.
 *
 * \param[in] profile, pointer to SN_STRUCT structure.
 *
 * \retval count  The default count to the largest negative number possible.  
 *                 When count equal 0, Algorithm begins to count up and depending 
 *                 on reason codes, it will display alert messages and change states
 *                 Count will be returned -127 if there is a long period of time 
 *                 needed before the Start of the Algorithm. Count will return 
 *                 127 if somehow the expiration date of algorithm was missed and 
 *                 the last alert was never sent. Count will return from -61 to 61 
 *                 under normal calculations.  However, while the count will decrease
 *                 to -1 and back below -30 when month wraps and we have not reached 
 *                 the sub notification month.  This is not an accurate count, 
 *                 however, the algorithm only cares about count = 0, 6,7,10,19,24,28,29
 *
 ******************************************************************************/
INT8 sxm_sn_current_day_calc(SN_STRUCT *profile)
{
    byte day, month, year;
    int count;
    byte monthdays[12];
    
    
    count = -127;
    
    memcpy(&monthdays, &XmMonthDays, 12);
    
    month = profile->suspend_month;
    day = profile->suspend_day;
    
    //UTC is in a different format, only care about last two year digits.
    year = (byte)(profile->suspend_year - SN_OFFSET_YEARS);
    
    if (year == profile->current_year)
    {
        if (month ==  profile->current_month)
        {
            // Count is negative or positive, but never more than 30
            count = profile->current_day - day;
        }
        else if (month > profile->current_month)
        {
            // Count will fluctuate between -61 to -1, but when set to "0" above that is the important event
            count = -(day + (monthdays[profile->current_month-1] - profile->current_day));
        }
        else
        {
            // This should only count up once until the max period of trial ends, 28, 10 etc..., This code will not executed after alerts have been renedered
            count = (monthdays[month-1] - day) + profile->current_day;
            
            if (profile->current_month > (month + 1))
            {
                // Need to trap the case when unit is off past algorithm turn off date and then is turned on.
                count = 127;
            }
        }
    }
    else if (year > profile->current_year)
    {
        if(( month == JANUARY) && (profile->current_month == DECEMBER))
        {
            count = -(day + (monthdays[profile->current_month-1] - profile->current_day));
        }
    }
    else
    {
        if (( month == DECEMBER) && (profile->current_month == JANUARY))
        {
            count = (monthdays[month-1] - day) + profile->current_day;
        }
        else
        {
            //Module was turned on way past Trial period, set count to highest number
            count = 127;
        }
    }
    
    return (INT8)(count & 0xFF);
}


/***************************************************************************//**
 * The function sxm_sn_alert uses the reason code parameter and the SN_STRUCT to 
 * determine the appropriate action (message to be displayed) based on subscription 
 * and current time progression for the next event. 
 *
 * \param[in] reason_code, dictates the Subscription Notification User Message text
 *                         strings and timing. Reason Codes are based on multiple 
 *                         subscription related factors including the type of SiriusXM 
 *                         subscription (e.g., trial, pre-paid, etc.) and the subscriber 
 *                         home country.
 * \param[in] profile, pointer to SN_STRUCT structure.
 *
 * \return No return value for this function
 *
 ******************************************************************************/
void sxm_sn_alert(UINT8 reason_code, SN_STRUCT *profile)
{

    //Short Text String : Display Label
    switch (reason_code) {
           
        case (2):
        case (4):
        
                strcpy(profile->Short_Message, SXM_Renew_Title);
        
                break;
                
        case (0):
        case (7):
        case (9):
        case (10):
        case (12):
        case (26):
        case (27):
        
                strcpy(profile->Short_Message, SXM_CallSXM_Title);
        
                break;
        
        case (5):
                strcpy(profile->Short_Message, SXM_Renew_Title2);
        
                break;
        
        case (8):
                strcpy(profile->Short_Message, SXM_RenewCall_Title);
        
                break;
        
        case (24):
        case (25):
                strcpy(profile->Short_Message, SXM_Welcome_Title);
        
                break;
        
        default:
        
                break;
                
    
    }
    
    //Short Text String: Phone Label
    switch (reason_code) {
         
        case (0):
        
                strcpy(profile->Short_Phone, SXM_Phone15);
        
                break;
        
        
        case (2):
                
                strcpy(profile->Short_Phone, SXM_Phone1);
        
                break;
                
        case (4):
        
                strcpy(profile->Short_Phone, SXM_Phone4);
        
                break;
        
        case (5):
        case (7):
        case (12):
        
                strcpy(profile->Short_Phone, SXM_Phone2);
        
                break;
                
        case (8):
                
                strcpy(profile->Short_Phone, SXM_Phone16);
                
                break;
        
        case (9):
        case (10):
                
                strcpy(profile->Short_Phone, SXM_Phone5);
                
                break;
        
        case (24):
                
                strcpy(profile->Short_Phone, SXM_Phone6);
                
                break;
        
        case (25):
                
                strcpy(profile->Short_Phone, SXM_Phone7);
                
                break;
        
        case (26):
                
                strcpy(profile->Short_Phone, SXM_Phone8);
                
                break;
        
        case (27):
        
                strcpy(profile->Short_Phone, SXM_Phone3);
        
                break;
        
        default:
        
                break;
                
    
    
    }
    
    
    //Long Text String : Display Label
    switch (reason_code) {
         
        case (0):
        case (7):
        case (12):
        case (27):
                strcpy(profile->Long_Message, SXM_AcctUpdate_Title);
        
                break;
        
        case (2):
                strcpy(profile->Long_Message, SXM_SubWillEndCall_Title);
        
                break;
                                
        case (4):
        
                strcpy(profile->Long_Message, SXM_KeepSXMT_Title);
        
                break;
        
        case (5):
        
                strcpy(profile->Long_Message, SXM_KeepSXMS_Title);
        
                break;
        
        case (8):
        
                strcpy(profile->Long_Message, SXM_SubWillEnd_Title);
        
                break;
        
        
        
        case (9):
        case (10):
        
                strcpy(profile->Long_Message, SXM_Call_Title);
                
                break;
                                        
        case (24):
        case (25):
        
                strcpy(profile->Long_Message, SXM_WelcomeLong_Title);
        
                break;
        
        case (26):
        
                strcpy(profile->Long_Message, SXM_SpecialOffer_Title);
        
                break;
        
        default:
        
                break;
                
    
    }
    
    //Long Text String: Phone Label
    switch (reason_code) {
         
        case (0):
        
                strcpy(profile->Long_Phone, SXM_Phone15);
        
                break;
        
        case (2):
        
                strcpy(profile->Long_Phone, SXM_Phone1);
        
                break;
        case (4):
                
                strcpy(profile->Long_Phone, SXM_Phone4);
        
                break;
                
        case (5):
        case (7):
        case (12):
        
                strcpy(profile->Long_Phone, SXM_Phone2);
                
                break;
        case (8):
        
                strcpy(profile->Long_Phone, SXM_Phone11);
        
                break;
        
        case (9):
        case (10):
        
                strcpy(profile->Long_Phone, SXM_Phone5);
        
                break;
        
        
        case (24):
        
                strcpy(profile->Long_Phone, SXM_Phone12);
        
                break;
                
        case (25):
                
                strcpy(profile->Long_Phone, SXM_Phone13);
                
                break;
        
        case (26):
                
                strcpy(profile->Long_Phone, SXM_Phone14);
                
                break;
        
        case (27):
                
                strcpy(profile->Long_Phone, SXM_Phone3);
        
                break;
        
        default:
        
                break;
    
    }

}

#endif /* !SXM_USE_SUBNOTIFICATION */
