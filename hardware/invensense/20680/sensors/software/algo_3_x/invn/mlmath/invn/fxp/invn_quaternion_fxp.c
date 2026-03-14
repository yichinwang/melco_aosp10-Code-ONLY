//----------------------------------------------------------------------------- 
/*
    Copyright © 2014-2015 InvenSense Inc. Portions Copyright © 2014-2015 Movea. All rights reserved.

    This software, related documentation and any modifications thereto (collectively “Software”) is subject
    to InvenSense and its licensors' intellectual property rights under U.S. and international copyright
    and other intellectual property rights laws.

    InvenSense and its licensors retain all intellectual property and proprietary rights in and to the Software
    and any use, reproduction, disclosure or distribution of the Software without an express license agreement
    from InvenSense is strictly prohibited.
*/
//-----------------------------------------------------------------------------
#include "invn_quaternion_fxp.h"

void invn_math_quat_mult_fxp(const int32_t *quat1_q30, const int32_t *quat2_q30, int32_t *quatProd_q30)
{
    quatProd_q30[0] = invn_math_mult_q30_fxp(quat1_q30[0], quat2_q30[0]) - invn_math_mult_q30_fxp(quat1_q30[1], quat2_q30[1]) -
               invn_math_mult_q30_fxp(quat1_q30[2], quat2_q30[2]) - invn_math_mult_q30_fxp(quat1_q30[3], quat2_q30[3]);

    quatProd_q30[1] = invn_math_mult_q30_fxp(quat1_q30[0], quat2_q30[1]) + invn_math_mult_q30_fxp(quat1_q30[1], quat2_q30[0]) +
               invn_math_mult_q30_fxp(quat1_q30[2], quat2_q30[3]) - invn_math_mult_q30_fxp(quat1_q30[3], quat2_q30[2]);

    quatProd_q30[2] = invn_math_mult_q30_fxp(quat1_q30[0], quat2_q30[2]) - invn_math_mult_q30_fxp(quat1_q30[1], quat2_q30[3]) +
               invn_math_mult_q30_fxp(quat1_q30[2], quat2_q30[0]) + invn_math_mult_q30_fxp(quat1_q30[3], quat2_q30[1]);

    quatProd_q30[3] = invn_math_mult_q30_fxp(quat1_q30[0], quat2_q30[3]) + invn_math_mult_q30_fxp(quat1_q30[1], quat2_q30[2]) -
               invn_math_mult_q30_fxp(quat1_q30[2], quat2_q30[1]) + invn_math_mult_q30_fxp(quat1_q30[3], quat2_q30[0]);
}

void invn_math_quat_add_fxp(int32_t *quat1_q30, int32_t *quat2_q30, int32_t *quatSum_q30)
{
    quatSum_q30[0] = quat1_q30[0] + quat2_q30[0];
    quatSum_q30[1] = quat1_q30[1] + quat2_q30[1];
    quatSum_q30[2] = quat1_q30[2] + quat2_q30[2];
    quatSum_q30[3] = quat1_q30[3] + quat2_q30[3];
}

void invn_math_quat_invert_fxp(const int32_t *quat_q30, int32_t *invQuat_q30)
{
    invQuat_q30[0] = quat_q30[0];
    invQuat_q30[1] = -quat_q30[1];
    invQuat_q30[2] = -quat_q30[2];
    invQuat_q30[3] = -quat_q30[3];
}

void invn_math_quat_rotate_fxp(const int32_t *quat_q30, const int32_t *in, int32_t *out)
{
    int32_t q_temp1[4], q_temp2[4];
    int32_t in4[4], out4[4];

    // Fixme optimize
    in4[0] = 0;
    invn_memcpy(&in4[1], in, 3 * sizeof(int32_t));
    invn_math_quat_mult_fxp(quat_q30, in4, q_temp1);
    invn_math_quat_invert_fxp(quat_q30, q_temp2);
    invn_math_quat_mult_fxp(q_temp1, q_temp2, out4);
    invn_memcpy(out, &out4[1], 3 * sizeof(int32_t));
}

void invn_math_quat_rotate_BtoI_fxp(const int32_t *quat_ItoB_q30, const int32_t *B, int32_t *I)
{
    int32_t q_ItoB_times_B[4], q_BtoI[4];
    int32_t B4[4], I4[4];

    // put vector into last 3 slots in in4 and make 1st slot zero
    B4[0] = 0;
    invn_memcpy(&B4[1], B, 3 * sizeof(int32_t));

	//compute q*B in (I = q B q^-1)
    invn_math_quat_mult_fxp(quat_ItoB_q30, B4, q_ItoB_times_B);

	//compute q^-1 in (I = q B q^-1)
    invn_math_quat_invert_fxp(quat_ItoB_q30, q_BtoI);

	//compute I  in (I = q B q^-1)
    invn_math_quat_mult_fxp(q_ItoB_times_B, q_BtoI, I4);

	//select just last 3 elements (could check if I4[0]==0?)
    invn_memcpy(I, &I4[1], 3 * sizeof(int32_t));
}

void invn_math_quat_rotate_ItoB_fxp(const int32_t *quat_ItoB_q30, const int32_t *I, int32_t *B)
{
    int32_t q_BtoI[4], q_BtoI_times_I[4];
    int32_t I4[4], B4[4];

    // put vector into last 3 slots in I4 and make 1st slot zero
    I4[0] = 0;
    invn_memcpy(&I4[1], I, 3 * sizeof(int32_t));
	
	//compute q^-1 in (B = q^-1 I q)
    invn_math_quat_invert_fxp(quat_ItoB_q30, q_BtoI);

	//compute q^-1*I in (B = q^-1 I q)
	invn_math_quat_mult_fxp(q_BtoI, I4, q_BtoI_times_I);

	//compute (q^-1*I)*q in (B = q^-1 I q)
    invn_math_quat_mult_fxp(q_BtoI_times_I, quat_ItoB_q30, B4);

	//select just last 3 elements in B4 (could check if B4[0]==0?)
    invn_memcpy(B, &B4[1], 3 * sizeof(int32_t));
}

int32_t invn_math_compute_scalar_part_fxp(const int32_t * inQuat_q30, int32_t* outQuat_q30)
{
#if 1
    int32_t scalarPart = 0;

    scalarPart = invn_math_fast_sqrt_fxp((1L<<30) - invn_math_mult_q30_fxp(inQuat_q30[0], inQuat_q30[0])
                                        - invn_math_mult_q30_fxp(inQuat_q30[1], inQuat_q30[1])
                                        - invn_math_mult_q30_fxp(inQuat_q30[2], inQuat_q30[2]) );
    outQuat_q30[0] = scalarPart;
    outQuat_q30[1] = inQuat_q30[0];
    outQuat_q30[2] = inQuat_q30[1];
    outQuat_q30[3] = inQuat_q30[2];

#else

	double scalarPart= 0.0;
	double t0, t1, t2;
	double norm=0.0;
	double dQuat[4];

	t0= (double) inQuat_q30[0]/(double) (1L<<30);
	t1= (double) inQuat_q30[1]/(double) (1L<<30);
	t2= (double) inQuat_q30[2]/(double) (1L<<30);

	scalarPart= sqrt(1.0 - (t0*t0) - (t1*t1) - (t2*t2));

	norm = sqrtf(scalarPart*scalarPart + t0*t0 + t1*t1 + t2*t2); 
    dQuat[0] = scalarPart/norm;
    dQuat[1] = t0/norm;
    dQuat[2] = t1/norm;
    dQuat[3] = t2/norm;

	outQuat[0] = (int32_t) (dQuat[0] * (1L<<30));
    outQuat[1] = (int32_t) (dQuat[1] * (1L<<30));
    outQuat[2] = (int32_t) (dQuat[2] * (1L<<30));
    outQuat[3] = (int32_t) (dQuat[3] * (1L<<30));

#endif

    return 0;
}

void invn_math_matrix_to_quat_fxp(int32_t *Rcb_q30, int32_t *Qcb_q30)
{
         int32_t r11,r12,r13, r21,r22,r23, r31,r32,r33;
         int32_t temp[3];
         int32_t tmp;
         int32_t pow2, shift;

         r11 = Rcb_q30[0]>>1; //assume matrix is stored row wise first, that is rot[1] is row 1, col 2
         r12 = Rcb_q30[1]>>1;
         r13 = Rcb_q30[2]>>1;

         r21 = Rcb_q30[3]>>1;
         r22 = Rcb_q30[4]>>1;
         r23 = Rcb_q30[5]>>1;

         r31 = Rcb_q30[6]>>1;
         r32 = Rcb_q30[7]>>1;
         r33 = Rcb_q30[8]>>1;

         //Qcb[0] = (1.f + r11 + r22 + r33) / 4.f;
         //Qcb[1] = (1.f + r11 - r22 - r33) / 4.f;
         //Qcb[2] = (1.f - r11 + r22 - r33) / 4.f;
         //Qcb[3] = (1.f - r11 - r22 + r33) / 4.f;
         Qcb_q30[0] = (268435456L + (r11>>1) + (r22>>1) + (r33>>1)); // Effectively shifted by 2 bits, one above, one here
         Qcb_q30[1] = (268435456L + (r11>>1) - (r22>>1) - (r33>>1));
         Qcb_q30[2] = (268435456L - (r11>>1) + (r22>>1) - (r33>>1));
         Qcb_q30[3] = (268435456L - (r11>>1) - (r22>>1) + (r33>>1));

         if(Qcb_q30[0] < 0L) Qcb_q30[0] = 0L;
         if(Qcb_q30[1] < 0L) Qcb_q30[1] = 0L;
         if(Qcb_q30[2] < 0L) Qcb_q30[2] = 0L;
         if(Qcb_q30[3] < 0L) Qcb_q30[3] = 0L;
         if (Qcb_q30[0] == 0L && Qcb_q30[1] == 0L && Qcb_q30[2] == 0L && Qcb_q30[3] == 0L) {
             Qcb_q30[0] = 1L<<30;
             return;
         }
         //Qcb[0] = sqrt(Qcb[0]);
         //Qcb[1] = sqrt(Qcb[1]);
         //Qcb[2] = sqrt(Qcb[2]);
         //Qcb[3] = sqrt(Qcb[3]);
         Qcb_q30[0] = invn_math_sqrt_q30_fxp(Qcb_q30[0]);
         Qcb_q30[1] = invn_math_sqrt_q30_fxp(Qcb_q30[1]);
         Qcb_q30[2] = invn_math_sqrt_q30_fxp(Qcb_q30[2]);
         Qcb_q30[3] = invn_math_sqrt_q30_fxp(Qcb_q30[3]);

         if(Qcb_q30[0] >= Qcb_q30[1] && Qcb_q30[0] >= Qcb_q30[2] && Qcb_q30[0] >= Qcb_q30[3]) //Qcb[0] is max
         {
                tmp = invn_math_inverse_q30_fxp(Qcb_q30[0], &pow2);
                shift = 30 - pow2 + 1;
                Qcb_q30[1] = (int32_t)(((int64_t)(r23 - r32) * tmp) >> shift) ;
                Qcb_q30[2] = (int32_t)(((int64_t)(r31 - r13) * tmp) >> shift) ;
                Qcb_q30[3] = (int32_t)(((int64_t)(r12 - r21) * tmp) >> shift) ;
                 //Qcb[1] = (r23 - r32)/(4.f*Qcb[0]);
                 //Qcb[2] = (r31 - r13)/(4.f*Qcb[0]);
                 //Qcb[3] = (r12 - r21)/(4.f*Qcb[0]);
         }
         else if(Qcb_q30[1] >= Qcb_q30[0] && Qcb_q30[1] >= Qcb_q30[2] && Qcb_q30[1] >= Qcb_q30[3]) //Qcb[1] is max
         {
                tmp = invn_math_inverse_q30_fxp(Qcb_q30[1], &pow2);
                shift = 30 - pow2 + 1;
		        Qcb_q30[0] = (int32_t)(((int64_t)(r23 - r32) * tmp) >> shift) ;
		        Qcb_q30[2] = (int32_t)(((int64_t)(r12 + r21) * tmp) >> shift) ;
		        Qcb_q30[3] = (int32_t)(((int64_t)(r31 + r13) * tmp) >> shift) ;
                // Qcb[0] = (r23 - r32)/(4.f*Qcb[1]);
                // Qcb[1] = Qcb[1];
                // Qcb[2] = (r12 + r21)/(4.f*Qcb[1]);
                // Qcb[3] = (r31 + r13)/(4.f*Qcb[1]);
         }
         else if(Qcb_q30[2] >= Qcb_q30[0] && Qcb_q30[2] >= Qcb_q30[1] && Qcb_q30[2] >= Qcb_q30[3]) //Qcb[2] is max
         {
                tmp = invn_math_inverse_q30_fxp(Qcb_q30[2], &pow2);
                shift = 30 - pow2 + 1;
		        Qcb_q30[0] = (int32_t)(((int64_t)(r31 - r13) * tmp) >> shift) ;
		        Qcb_q30[1] = (int32_t)(((int64_t)(r12 + r21) * tmp) >> shift) ;
		        Qcb_q30[3] = (int32_t)(((int64_t)(r23 + r32) * tmp) >> shift) ;
                 //Qcb[0] = (r31 - r13)/(4.f*Qcb[2]);
                 //Qcb[1] = (r12 + r21)/(4.f*Qcb[2]);
                 //Qcb[2] = Qcb[2];
                 //Qcb[3] = (r23 + r32)/(4.f*Qcb[2]);
         }
         else if(Qcb_q30[3] >= Qcb_q30[0] && Qcb_q30[3] >= Qcb_q30[1] && Qcb_q30[3] >= Qcb_q30[2]) //Qcb[3] is max
         {
                tmp = invn_math_inverse_q30_fxp(Qcb_q30[3], &pow2);
                shift = 30 - pow2 + 1;
		        Qcb_q30[0] = (int32_t)(((int64_t)(r12 - r21) * tmp) >> shift) ;
		        Qcb_q30[1] = (int32_t)(((int64_t)(r31 + r13) * tmp) >> shift) ;
		        Qcb_q30[2] = (int32_t)(((int64_t)(r23 + r32) * tmp) >> shift) ;
                 //Qcb[0] = (r12 - r21)/(4.f*Qcb[3]);
                 //Qcb[1] = (r31 + r13)/(4.f*Qcb[3]);
                 //Qcb[2] = (r23 + r32)/(4.f*Qcb[3]);
                 //Qcb[3] = Qcb[3];
         }
         else
         {
                // printf('coding error\n'); //error
             Qcb_q30[0] = 1L<<30;
             Qcb_q30[1] = 0L;
             Qcb_q30[2] = 0L;
             Qcb_q30[3] = 0L;
             return;
         }

        // Normalize
        // compute inverse square root, using first order taylor series
        // Here temp aligns with row 8
        temp[1] = (int32_t)(((int64_t)Qcb_q30[0] * Qcb_q30[0] +
                          (int64_t)Qcb_q30[1] * Qcb_q30[1] +
                          (int64_t)Qcb_q30[2] * Qcb_q30[2] +
                          (int64_t)Qcb_q30[3] * Qcb_q30[3]) >> 30);
        temp[2] = temp[1] >> 1; // Multiply by 2^29
        temp[0] = (1L<<30) + (1L<<29) - temp[2];

        // Normalize
        Qcb_q30[0] = invn_math_mult_q30_fxp(temp[0], Qcb_q30[0]);
        Qcb_q30[1] = invn_math_mult_q30_fxp(temp[0], Qcb_q30[1]);
        Qcb_q30[2] = invn_math_mult_q30_fxp(temp[0], Qcb_q30[2]);
        Qcb_q30[3] = invn_math_mult_q30_fxp(temp[0], Qcb_q30[3]);
}
