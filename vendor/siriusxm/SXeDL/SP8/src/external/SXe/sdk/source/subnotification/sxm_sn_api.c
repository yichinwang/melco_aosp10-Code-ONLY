/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/

/***************************************************************************//**
*
*   \file  sxm_sn_api.c 
*   \author  Leslie French (refactoring by Ozzy Romero)
*   \date  07/24/2014 
*
* Implementation of the SXM SDK for Subscription Notification
*
********************************************************************************/

/*==========================> INCLUDE FILES <====================*/

#include <sxm_build.h>

#if SXM_USE_SUBNOTIFICATION

#include <string.h>
#include "sxm_sn_internal.h"
#include "sxm_sn_defs.h"

SN_STRUCT     SN_profile;


/***************************************************************************//**
*
* This function is the api call into the Subscription Notification (SN) algorithm.
* It it is to be called only after radio is powered up after the SXi SubStatusInd
* and there is a valid Time Indication.
*
* \param[in] p SXMSubscription  Pointer to SXMSubscription structure in application memory.
* \param[in] sxmtime SXMTime  SXMTime passed to the function.
* \param[in] sn_state  the current subscriber notification state. 
* \param[out] sn SXMSubscriptionNotification  the following members are copied into the application
*             memory space with the appropriate message.
*             \ref SXMSubscriptionNotification::shortmessage 
*             \ref SXMSubscriptionNotification::shortphone
*             \ref SXMSubscriptionNotification::longmessage
*             \ref SXMSubscriptionNotification::longphone
*
* \retval SN_STRUCT::sn_state - Calculated subscription notification state to be 
*              used by the application along with the information in the 
*              \ref SXMSubscriptionNotification structure.
*
*******************************************************************************/
UINT8 sxm_sub_notification_calc(const SXMSubscription *p ,SXMTime sxmtime,UINT8 *sn_state,SXMSubscriptionNotification *sn)
{
        INT8 days;
        INT8 ack=FALSE;
        
        
        // Initialize profile
        sxm_sn_init(&SN_profile);
        
                
                
        SN_profile.current_day = sxmtime.day;
        SN_profile.current_month = sxmtime.mon;
        SN_profile.current_year = (byte)(sxmtime.year - 2000);
        
        

        //If HMI sends sn_state = FF force to "1" to cover first ever power up, chances are that SUB STATUS is UNSUBSCRIBED and 
        // will be changed below to SN OFF, but if not, then we can run the algorithm
        if (*sn_state == 0xff)
        {
                SN_profile.sn_state = SN_PRE_ALERT1;
        }
        else
        {
                //If HMI has received acknowledgement from User that message was viewed and confirmed, then BIT 6 will be set and we must clear it.
                if (*sn_state & ACK_BIT)
                {
                        ack = TRUE;
                        *sn_state &= ACK_MASK;
                }	
                
                // Clear out Display Alert Flag since it might of been set from previous call
                SN_profile.sn_state = *sn_state & SN_ALERT_FLAG_MASK ;
        }
        
        SN_profile.reason_code = p->reason;
        SN_profile.subscription_status =  p->status;
        SN_profile.suspend_day = p->day;
        SN_profile.suspend_month = p->month;
        SN_profile.suspend_year = p->year;
        
                    
        // Check Sub Status just in case it has changed from Suspend Alert to another state.
        // Change local state accordingly
        if ((SN_profile.subscription_status ==  NOT_SUBSCRIBED) ||
                (SN_profile.subscription_status == SUSPENDED))
        {
                SN_profile.sn_state = SN_OFF;

        }
        else if (SN_profile.subscription_status == SUBSCRIBED)
        {
                SN_profile.sn_state =  SN_PRE_ALERT1;
        }

        else // Its in the Suspend Alert state so we must run algorithm
        {

                //If HMI sends a Sub Status of SUSPEND ALERT, and sn state was off or alerts were already rendered from
                //a previous deactivation sequence, reset the algorithm back to PRE ALERT1, essenitally turns it back on
                if ((SN_profile.sn_state == SN_OFF) || (SN_profile.sn_state == SN_END_OF_NOTIFICATON_PERIOD))
                {
                        SN_profile.sn_state = SN_PRE_ALERT1;
                }
                //figure out the Day count.  It counts up from 0. Negative means we are in Pre Alert1 State still
                days = sxm_sn_current_day_calc(&SN_profile);

                if (days >= 0)
                {
                    switch ( SN_profile.sn_state) {
                                                  
                            case(SN_PRE_ALERT1):
                                        
                                switch (SN_profile.reason_code) {

                                    //End of Prepaid Trial
                                    case (2):
                                    case (4):
                                    case (5):
                                    case (8):

                                        if (days < 19)
                                        {
                                                #ifdef SEND_ALERTS
                                                //Send out First Alert
                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                #endif
                                                                        
                                                //Set next state
                                                SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;

                                        }
                                        else if (days <= 28)
                                        {
                                                #ifdef SEND_ALERTS
                                                //Send out Last Alert
                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                #endif
                                                                        
                                                //Set next state
                                                SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;

                                        }
                                        else
                                        {
                                                // if we are here, NO first Alert was ever sent out, User had radio off for more that 28 days after trial started.
                                                //Do Not Send out Alert!
                                                                                
                                                //Set next state
                                                SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                        }

                                        break;

                                    //End of Self Pay Credit Card
                                    case (9):
                                    case (12):
                                    case (27):
                                                                                
                                        if (days <= 23)
                                        {
                                                #ifdef SEND_ALERTS	
                                                //Send out first Alert
                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                #endif
                                                                        
                                                //Set next state
                                                SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;
                                                                                        
                                        }
                                        else if (days <= 28)
                                        {
                                                #ifdef SEND_ALERTS	
                                                //Send out first Alert
                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                #endif
                                                                        
                                                //Set next state
                                                SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                        }

                                        else
                                        {
                                                // if we are here, NO Alert was ever sent out, User had radio off for more that 28 days after trial started.
                                                //Do Not Send out Alert!
                                                                                        
                                                //Set next state
                                                SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;

                                                                                        
                                        }

                                        break;

                                    case (26):
                                                                                                                                        
                                                                
                                        if (days <= 6)
                                        {
                                                #ifdef SEND_ALERTS	
                                                //Send out first Alert
                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                #endif
                                                                                                                                
                                                //Set next state
                                                SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;
                                                                                                                                        
                                        }
                                        else if (days <= 29)
                                        {
                                                #ifdef SEND_ALERTS	
                                                //Send out first Alert
                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                #endif
                                                                                                                        
                                                //Set next state
                                                SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                                                                                                                
                                        }
                                        else
                                        {
                                                // if we are here, NO Alert was ever sent out, User had radio off for more that 28 days after trial started.
                                                //Do Not Send out Alert!
                                                                                                                                        
                                                //Set next state
                                                SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                                        
                                                                                                                                                
                                        }
                
                                        break;

                                    //End of Self Pay Invoice
                                    case (10):
                                    case (0):
                                    case (7):
                                    case (24):
                                    case (25):
                                                                                
                                                                
                                        if (days <= 5) 
                                        {
                                                #ifdef SEND_ALERTS
                                                //Send out first Alert
                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                #endif
                                                                                
                                                //Set next state
                                                SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;

                                        }
                                        else if (days <= 10) 
                                        {
                                                #ifdef SEND_ALERTS
                                                //Send out first Alert
                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                #endif
                                                                                
                                                //Set next state
                                                SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;

                                        }
                                        else
                                        {
                                                // if we are here, trial period has ended and no second or last alert was sent.
                                                //Do Not Send out Alert!
                                                                        
                                                //Set next state
                                                SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                        }
                                        break;

                                                                
                                                                
                                    default:
                                            break;
                                }
                                                        
                                break;
                                                              
                            case(SN_PERIOD_A_NOACK):

                                switch (SN_profile.reason_code) {
                                                
                                    //End of Prepaid Trial
                                    case (2):
                                    case (4):
                                    case (5):
                                    case (8):

                                            if ( days <= 18)
                                            {
                                                    //Check to see if Alert Message was Ack'd
                                                    if (ack)
                                                    {
                                                            //Set next state and do not send Alert Message 
                                                            SN_profile.sn_state = SN_PERIOD_A_ACK | ACK_BIT;
                                                    }
                                                    else
                                                    {
                                                            #ifdef SEND_ALERTS
                                                            //Send out First Alert
                                                            sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                            #endif
                                                                                
                                                            //Set next state
                                                            SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;
                                                    }
                                            }
                                            else if ((days > 18) && (days < 29))
                                            {
                                                    #ifdef SEND_ALERTS
                                                    //Send out Last Alert
                                                    sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                    #endif
                                                                
                                                    //Set next state
                                                    SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                
                                            }
                                            else if (days > 28)
                                            {
                                                    // if we are here, NO Last Alert was ever sent out, User had radio off after day 18 until after trial ended.
                                                    //Do Not Send out Alert!
                                                                                
                                                    //Set next state
                                                    SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;

                                            }

                                            break;
                                                
                                    //End of Self Pay Credit Card
                                    case (9):
                                    case (12):
                                    case (27):

                                            if ( days <= 23)
                                            {
                                                    //Check to see if Alert Message was Ack'd
                                                    if (ack)
                                                    {
                                                            //Set next state and do not send Alert Message 
                                                            SN_profile.sn_state = SN_PERIOD_A_ACK | ACK_BIT;
                                                    }
                                                    else
                                                    {
                                                            #ifdef SEND_ALERTS
                                                            //Send out First Alert
                                                            sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                            #endif
                                                                                
                                                            //Set next state
                                                            SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;
                                                    }

                                            }
                                            else if ((days > 23) && (days < 29))
                                            {
                                                    #ifdef SEND_ALERTS
                                                    //Send out next Alert
                                                    sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                    #endif
                                                                
                                                    //Set next state
                                                    SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                            }
                                            else if (days > 28)
                                            {
                                                    //Set next state
                                                    SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                                
                                            }
                                                        
                                            break;
                                                
                                    //End of Self Pay Invoice
                                    case (10):
                                    case (0):
                                    case (7):
                                    case (24):
                                    case (25):

                                            if ( days <= 5)
                                            {
                                                    //Check to see if Alert Message was Ack'd
                                                    if (ack)
                                                    {
                                                            //Set next state and do not send Alert Message 
                                                            SN_profile.sn_state = SN_PERIOD_A_ACK | ACK_BIT;
                                                    }
                                                    else
                                                    {
                                                            #ifdef SEND_ALERTS
                                                            //Send out First Alert
                                                            sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                            #endif
                                                                                
                                                            //Set next state
                                                            SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;
                                                    }

                                            }
                                            else if ((days > 5) && (days < 11))
                                            {
                                                    #ifdef SEND_ALERTS
                                                    //Send out Last Alert
                                                    sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                    #endif

                                                    //Set next state
                                                    SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                            }
                                            else if (days > 10)
                                            {
                                                    //Set next state
                                                    SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                
                                            }
                                            break;

                                    case (26):
                                                                        
                                            if ( days <= 6)
                                            {
                                                    //Check to see if Alert Message was Ack'd
                                                    if (ack)
                                                    {
                                                            //Set next state and do not send Alert Message 
                                                            SN_profile.sn_state = SN_PERIOD_A_ACK | ACK_BIT;
                                                    }
                                                    else
                                                    {
                                                            #ifdef SEND_ALERTS
                                                            //Send out First Alert
                                                            sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                            #endif
                                                                                
                                                            //Set next state
                                                            SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;
                                                    }

                                            }
                                            else if ((days > 6) && (days < 30))
                                            {
                                                    #ifdef SEND_ALERTS
                                                    //Send out Last Alert
                                                    sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                    #endif

                                                    //Set next state
                                                    SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                            }
                                            else if (days > 29)
                                            {
                                                    //Set next state
                                                    SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                
                                            }
                                            break;


                                    default:
                                            break;

                                }

                                        break;
                                        

                            case(SN_PERIOD_A_ACK):

                                    switch (SN_profile.reason_code) {
                                                
                                        //End of Prepaid Trial
                                        case (2):
                                        case (4):
                                        case (5):
                                        case (8):
                                                        
                                                if ( days <= 18)
                                                {
                                                        if (!(ack))
                                                        {
                                                                #ifdef SEND_ALERTS
                                                                //Send out First Alert
                                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                                #endif
                                                                                
                                                                //Set next state.  Actually going back one state in the State Macine.
                                                                SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;	
                                                        }
                                                        else
                                                        {
                                                                //Preserve the ACK Bit,  We are still under an acked condtion.
                                                                SN_profile.sn_state |= ACK_BIT;	
                                                        }

                                                }
                                                else if ((days > 18) && (days < 29))
                                                {
                                                        #ifdef SEND_ALERTS
                                                        //Send out Last Alert
                                                        sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                        #endif
                                                                
                                                        //Set next state
                                                        SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                
                                                }
                                                else if (days > 28)
                                                {
                                                        // if we are here, NO Last Alert was ever sent out, User had radio off after day 18 until after trial ended.
                                                        //Do Not Send out Alert!
                                                                                
                                                        //Set next state
                                                        SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;

                                                }

                                                break;
                                                
                                        //End of Self Pay Credit Card
                                        case (9):
                                        case (12):
                                        case (27):
                                                                        
                                                if ( days <= 23)
                                                {
                                                        if (!(ack))
                                                        {
                                                                #ifdef SEND_ALERTS
                                                                //Send out First Alert
                                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                                #endif
                                                                                
                                                                //Set next state. Actually going back one state in the State Machine.
                                                                SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;	
                                                        }
                                                        else
                                                        {
                                                                //Preserve the ACK Bit,  We are still under an acked condition.
                                                                SN_profile.sn_state |= ACK_BIT;	
                                                        }

                                                }
                                                else if ((days > 23) && (days < 29))
                                                {
                                                        #ifdef SEND_ALERTS
                                                        //Send out next Alert
                                                        sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                        #endif
                                                                
                                                        //Set next state
                                                        SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                }
                                                else if (days > 28)
                                                {
                                                        //Set next state
                                                        SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                                
                                                }
                                                        
                                                break;
                                                
                                        //End of Self Pay Invoice
                                        case (10):
                                        case (0):
                                        case (7):
                                        case (24):
                                        case (25):
                                                                        
                                                if ( days <= 5)
                                                {
                                                        if (!(ack))
                                                        {
                                                                #ifdef SEND_ALERTS
                                                                //Send out First Alert
                                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                                #endif
                                                                                
                                                                //Set next state.Actually going back one state in the State Machine. 
                                                                SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;	
                                                        }
                                                        else
                                                        {
                                                                //Preserve the ACK Bit,  We are still under an acked condition.
                                                                SN_profile.sn_state |= ACK_BIT;	
                                                        }

                                                }
                                                else if ((days > 5) && (days < 11))
                                                {
                                                        #ifdef SEND_ALERTS
                                                        //Send out Last Alert
                                                        sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                        #endif

                                                        //Set next state
                                                        SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                }
                                                else if (days > 10)
                                                {
                                                        //Set next state
                                                        SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                
                                                }
                                                break;

                                        case (26):
                                                                        
                                                if ( days <= 6)
                                                {
                                                        if (!(ack))
                                                        {
                                                                #ifdef SEND_ALERTS
                                                                //Send out First Alert
                                                                sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                                #endif
                                                                                
                                                                //Set next state. Actually going back one state in the State Machine.
                                                                SN_profile.sn_state = SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED;	
                                                        }
                                                        else
                                                        {
                                                                //Preserve the ACK Bit,  We are still under an acked condition.
                                                                SN_profile.sn_state |= ACK_BIT;	
                                                        }

                                                }		
                                                else if ((days > 6) && (days < 30))
                                                {
                                                        #ifdef SEND_ALERTS
                                                        //Send out Last Alert
                                                        sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                        #endif

                                                        //Set next state
                                                        SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                }
                                                else if (days > 29)
                                                {
                                                        //Set next state
                                                        SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                
                                                }
                                                break;


                                        default:
                                                break;

                                    }

                                        break;

                            case(SN_PERIOD_B_NOACK):

                                        switch (SN_profile.reason_code) {
                                                
                                                //End of Prepaid Trial
                                                case (2):
                                                case (4):
                                                case (5):
                                                case (8):
                                                        
                                                        if ((days > 18) && (days < 29))
                                                        {
                                                                //Check to see if Alert Message was Ack'd
                                                                if (ack)
                                                                {
                                                                        //Set next state and do not send Alert Message 
                                                                        SN_profile.sn_state = SN_PERIOD_B_ACK | ACK_BIT;
                                                                }
                                                                else
                                                                {
                                                                        #ifdef SEND_ALERTS
                                                                        //Send out Last Alert
                                                                        sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                                        #endif
                                                                        
                                                                        //Set next state. 
                                                                        SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                                }						
                                                        }
                                                        else if (days > 28)
                                                        {
                                                                // if we are here, NO Last Alert was ever sent out, User had radio off after day 18 until after trial ended.
                                                                //Do Not Send out Alert!
                                                                                
                                                                //Set next state
                                                                SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;

                                                        }

                                                        break;
                                                
                                                //End of Self Pay Credit Card
                                                case (9):
                                                case (12):
                                                case (27):
                                                                        
                                                        if ((days > 23) && (days < 29))
                                                        {
                                                                //Check to see if Alert Message was Ack'd
                                                                if (ack)
                                                                {
                                                                        //Set next state and do not send Alert Message 
                                                                        SN_profile.sn_state = SN_PERIOD_B_ACK | ACK_BIT;
                                                                }
                                                                else
                                                                {
                                                                        #ifdef SEND_ALERTS
                                                                        //Send out Last Alert
                                                                        sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                                        #endif
                                                                        
                                                                        //Set next state.
                                                                        SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                                }

                                                        }
                                                        else if (days > 28)
                                                        {
                                                                //Set next state
                                                                SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                                
                                                        }
                                                        
                                                        break;
                                                
                                                //End of Self Pay Invoice
                                                case (10):
                                                case (0):
                                                case (7):
                                                case (24):
                                                case (25):
                                                                        
                                                        if ((days > 5) && (days < 11))
                                                        {
                                                                //Check to see if Alert Message was Ack'd
                                                                if (ack)
                                                                {
                                                                        //Set next state and do not send Alert Message 
                                                                        SN_profile.sn_state = SN_PERIOD_B_ACK | ACK_BIT;
                                                                }
                                                                else
                                                                {
                                                                        #ifdef SEND_ALERTS
                                                                        //Send out Last Alert
                                                                        sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                                        #endif
                                                                        
                                                                        //Set next state.
                                                                        SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                                }

                                                        }
                                                        else if (days > 10)
                                                        {
                                                                //Set next state
                                                                SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                
                                                        }
                                                        break;

                                                case (26):
                                                                        
                                                        if ((days > 6) && (days < 30))
                                                        {
                                                                //Check to see if Alert Message was Ack'd
                                                                if (ack)
                                                                {
                                                                        //Set next state and do not send Alert Message 
                                                                        SN_profile.sn_state = SN_PERIOD_B_ACK | ACK_BIT;
                                                                }
                                                                else
                                                                {
                                                                        #ifdef SEND_ALERTS
                                                                        //Send out Last Alert
                                                                        sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                                        #endif
                                                                        
                                                                        //Set next state. 
                                                                        SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;
                                                                }

                                                        }
                                                        else if (days > 29)
                                                        {
                                                                //Set next state
                                                                SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                
                                                        }
                                                        break;


                                                default:
                                                        break;

                                        }

                                        break;

                            case(SN_PERIOD_B_ACK):

                                switch (SN_profile.reason_code) {
                                                
                                    //End of Prepaid Trial
                                    case (2):
                                    case (4):
                                    case (5):
                                    case (8):
                                                        
                                            if ((days > 18) && (days < 29))
                                            {
                                                    if (!(ack))
                                                    {
                                                            #ifdef SEND_ALERTS
                                                            //Send out First Alert
                                                            sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                            #endif
                                                                                
                                                            //Set next state. Actually going back one state in the State Machine.
                                                            SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;	
                                                    }
                                                    else
                                                    {
                                                            SN_profile.sn_state |= ACK_BIT;
                                                    }
                                            }
                                            else if (days > 28)
                                            {
                                                    // if we are here, NO Last Alert was ever sent out, User had radio off after day 18 until after trial ended.
                                                    //Do Not Send out Alert!
                                                                                
                                                    //Set next state
                                                    SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;

                                            }

                                            break;
                                                
                                    //End of Self Pay Credit Card
                                    case (9):
                                    case (12):
                                    case (27):
                                                                        
                                            if ((days > 23) && (days < 29))
                                            {
                                                    if (!(ack))
                                                    {
                                                            #ifdef SEND_ALERTS
                                                            //Send out First Alert
                                                            sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                            #endif
                                                                                
                                                            //Set next state. Actually going back one state in the State Machine.
                                                            SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;	
                                                    }
                                                    else
                                                    {
                                                            SN_profile.sn_state |= ACK_BIT;
                                                    }

                                            }		
                                            else if (days > 28)
                                            {
                                                    //Set next state
                                                    SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                                
                                            }
                                                        
                                            break;
                                                
                                    //End of Self Pay Invoice
                                    case (10):
                                    case (0):
                                    case (7):
                                    case (24):
                                    case (25):
                                                                        
                                            if ((days > 5) && (days < 11))
                                            {
                                                    if (!(ack))
                                                    {
                                                            #ifdef SEND_ALERTS
                                                            //Send out First Alert
                                                            sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                            #endif
                                                                                
                                                            //Set next state. Actually going back one state in the State Machine.
                                                            SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;	
                                                    }
                                                    else
                                                    {
                                                            SN_profile.sn_state |= ACK_BIT;
                                                    }

                                            }
                                            else if (days > 10)
                                            {
                                                    //Set next state
                                                    SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                
                                            }
                                            break;

                                    case (26):
                                                                        
                                            if ((days > 6) && (days < 30))
                                            {
                                                    if (!(ack))
                                                    {
                                                            #ifdef SEND_ALERTS
                                                            //Send out First Alert
                                                            sxm_sn_alert(SN_profile.reason_code, &SN_profile);
                                                            #endif
                                                                                
                                                            //Set next state. Actually going back one state in the State Machine.
                                                            SN_profile.sn_state = SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED;	
                                                    }
                                                    else
                                                    {
                                                            SN_profile.sn_state |= ACK_BIT;
                                                    }

                                            }
                                            else if (days > 29)
                                            {
                                                    //Set next state
                                                    SN_profile.sn_state = SN_END_OF_NOTIFICATON_PERIOD;
                                
                                            }
                                            break;


                                    default:
                                            break;

                                }

                                        break;

                                                      
                            case(SN_END_OF_NOTIFICATON_PERIOD):
                                                                
                                break;

                            case(SN_OFF):

                                        break;
                                                              
                            default:
                                                              
                                break;

                        }		

                }

        }

        #ifdef SEND_ALERTS
        strncpy(sn->shortmessage, (char*) SN_profile.Short_Message, SHORT_MESSAGE_SIZE);
        strncpy(sn->shortphone, (char*) SN_profile.Short_Phone, SHORT_MESSAGE_SIZE);

        strncpy(sn->longmessage, (char*) SN_profile.Long_Message, LONG_MESSAGE_SIZE);
        strncpy(sn->longphone, (char*) SN_profile.Long_Phone, LONG_MESSAGE_SIZE);
        #endif

		*sn_state = SN_profile.sn_state;
        return(SN_profile.sn_state);

}

#endif /* SXM_USE_SUBNOTIFICATION */

