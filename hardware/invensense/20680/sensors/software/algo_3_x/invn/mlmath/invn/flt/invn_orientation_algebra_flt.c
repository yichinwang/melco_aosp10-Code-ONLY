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
#include "invn_orientation_algebra_flt.h"

void invn_math_triad_NED_flt(const int32_t *accel_body, const int32_t *compass_body, int32_t accel_fs, int32_t *Qbi_fp)
{ 
	float acc[3], an, mag[3], mn, X[3], Yn, Y[3], Z[3], O_BI[9];
	float q[4]; 
	
	acc[0] = (float)accel_body[0] / ((float) (1 << (14 + accel_fs) )); //get accel into float g's, ie divide RawScaled by 2^(14+11) in 2g setting or 26 in 4g, etc. 14 comes from basic raw definition: 2g=2^15lsb
	acc[1] = (float)accel_body[1] / ((float) (1 << (14 + accel_fs) ));
	acc[2] = (float)accel_body[2] / ((float) (1 << (14 + accel_fs) ));

	mag[0] = (float)compass_body[0] / ((float) (1 << 16) ); //get compass into float uT's, ie divide RawScaled by 2^16
	mag[1] = (float)compass_body[1] / ((float) (1 << 16) );
	mag[2] = (float)compass_body[2] / ((float) (1 << 16) );

	//Z = accel/norm(accel);
	an = sqrtf( acc[0]*acc[0] + acc[1]*acc[1] + acc[2]*acc[2] ); //acc norm
	Z[0] = acc[0]/an; 
	Z[1] = acc[1]/an; 
	Z[2] = acc[2]/an; 

	//compass = compass/norm(compass);
	mn = sqrtf( mag[0]*mag[0] + mag[1]*mag[1] + mag[2]*mag[2] ); //mag norm
	mag[0] = mag[0]/mn; 
	mag[1] = mag[1]/mn; 
	mag[2] = mag[2]/mn; 

	//Y = cross(Z, compass);
	Y[0] =  Z[1]*mag[2] - Z[2]*mag[1];
	Y[1] =  Z[2]*mag[0] - Z[0]*mag[2];
	Y[2] =  Z[0]*mag[1] - Z[1]*mag[0];

	//Y = Y/norm(Y);
	Yn = sqrtf( Y[0]*Y[0] + Y[1]*Y[1] + Y[2]*Y[2] ); //X norm
	Y[0] = Y[0]/Yn; 
	Y[1] = Y[1]/Yn; 
	Y[2] = Y[2]/Yn; 

	//X = cross(Y, Z);
	X[0] =  Y[1]*Z[2] - Y[2]*Z[1];
	X[1] =  Y[2]*Z[0] - Y[0]*Z[2];
	X[2] =  Y[0]*Z[1] - Y[1]*Z[0];

	//O = [X, Y, Z];
	O_BI[0] = X[0]; O_BI[1] = Y[0]; O_BI[2] = Z[0]; 
	O_BI[3] = X[1]; O_BI[4] = Y[1]; O_BI[5] = Z[1]; 
	O_BI[6] = X[2]; O_BI[7] = Y[2]; O_BI[8] = Z[2]; 

	//q = O2q(O);
	
	invn_math_matrix_to_quat_flt(O_BI, q); INVN_CONVERT_FLT_TO_FXP(q, Qbi_fp, 4, 30); 
}

void invn_math_triad_ENU_flt(int32_t *accel_body, int32_t *compass_body, int32_t accel_fs, int32_t *Qbi_fp)
{ 
	float acc[3], an, mag[3], mn, X[3], Xn, Y[3], Z[3], O_BI[9];
	float q[4]; 
	
	acc[0] = (float)accel_body[0] / ((float) (1 << (14 + accel_fs) )); //get accel into float g's, ie divide RawScaled by 2^(14+11) in 2g setting or 26 in 4g, etc. 14 comes from basic raw definition: 2g=2^15lsb
	acc[1] = (float)accel_body[1] / ((float) (1 << (14 + accel_fs) ));
	acc[2] = (float)accel_body[2] / ((float) (1 << (14 + accel_fs) ));

	mag[0] = (float)compass_body[0] / ((float) (1 << 16) ); //get compass into float uT's, ie divide RawScaled by 2^16
	mag[1] = (float)compass_body[1] / ((float) (1 << 16) );
	mag[2] = (float)compass_body[2] / ((float) (1 << 16) );

	//Z = accel/norm(accel);
	an = sqrtf( acc[0]*acc[0] + acc[1]*acc[1] + acc[2]*acc[2] ); //acc norm
	Z[0] = acc[0]/an; 
	Z[1] = acc[1]/an; 
	Z[2] = acc[2]/an; 

	//compass = compass/norm(compass);
	mn = sqrtf( mag[0]*mag[0] + mag[1]*mag[1] + mag[2]*mag[2] ); //mag norm
	mag[0] = mag[0]/mn; 
	mag[1] = mag[1]/mn; 
	mag[2] = mag[2]/mn; 

	//X = cross(compass, Z);
	X[0] = - mag[2] * Z[1] + mag[1] * Z[2];
	X[1] =   mag[2] * Z[0] - mag[0] * Z[2];
	X[2] = - mag[1] * Z[0] + mag[0] * Z[1];

	//X = X/norm(X);
	Xn = sqrtf( X[0]*X[0] + X[1]*X[1] + X[2]*X[2] ); //X norm
	X[0] = X[0]/Xn; 
	X[1] = X[1]/Xn; 
	X[2] = X[2]/Xn; 

	//Y = cross(Z, X);
	Y[0] = - Z[2] * X[1] + Z[1] * X[2];
	Y[1] =   Z[2] * X[0] - Z[0] * X[2];
	Y[2] = - Z[1] * X[0] + Z[0] * X[1];

	//O = [X, Y, Z];
	O_BI[0] = X[0]; O_BI[1] = Y[0]; O_BI[2] = Z[0]; 
	O_BI[3] = X[1]; O_BI[4] = Y[1]; O_BI[5] = Z[1]; 
	O_BI[6] = X[2]; O_BI[7] = Y[2]; O_BI[8] = Z[2]; 

	//q = O2q(O);
	invn_math_matrix_to_quat_flt(O_BI, q); INVN_CONVERT_FLT_TO_FXP(q, Qbi_fp, 4, 30); 
}

float invn_math_compass_angle_flt(const int32_t *compass, const int32_t *grav, const float *quat)
{
    float cgcross[4], q1[4], q2[4], qi[4];
    float angW;

    // Compass cross Gravity
    cgcross[0] = 0.f;
    cgcross[1] = (float)compass[1] * grav[2] - (float)compass[2] * grav[1];
    cgcross[2] = (float)compass[2] * grav[0] - (float)compass[0] * grav[2];
    cgcross[3] = (float)compass[0] * grav[1] - (float)compass[1] * grav[0];

    // Now convert cross product into world frame
    invn_math_quat_mult_flt(quat, cgcross, q1);
    invn_math_quat_invert_flt(quat, qi);
    invn_math_quat_mult_flt(q1, qi, q2);

    // Protect against atan2 of 0,0
    if ((q2[2] == 0.f) && (q2[1] == 0.f))
        return 0.f;

    // This is the unfiltered heading correction
    angW = -atan2f(q2[2], q2[1]);
    return angW;
}


void invn_math_quat_from_accel_flt(const int32_t *accel, int32_t *quat)
{
    float mg;
    float cs,sn,csd;

    /* We are trying to find the minimal rotation to force the accel Z axes to
    be aligned with gravity, which would define our body to world quaternion rotation.
    The unit vector we should rotate about is computed by taking the cross product
    of accel with the Z-body axis [0,0,1], which gives us [ay,-ax,0]. The angle to
    rotate about is atan of the magnitude of the x,y components with z
    * This gives:
        mg = sqrtf((float)accel[0]*accel[0]+(float)accel[1]*accel[1]);
        ang1 = atan2f(mg,accel[2]);
        cs = cosf(ang1/2.f);
        sn = sinf(ang1/2.f);

    Next we use the half angle formulas to avoid trig. 
    cosine(ang1) = accel[2] / magnitude(accel);
    To compute cs and sn above.
    */
    mg = sqrtf((float)accel[0]*accel[0] +
        (float)accel[1]*accel[1] + (float)accel[2]*accel[2]);

    if (mg <= 1) {
        quat[0] = 1L<<30;
        quat[1] = 0;
        quat[2] = 0;
        quat[3] = 0;
    } else {

        csd = accel[2] / mg;
        sn = sqrtf(MAX((1.f-csd),0)/2.f);
        cs = sqrtf(MAX((1.f+csd),0)/2.f);
        mg = sqrtf((float)accel[0]*accel[0]+(float)accel[1]*accel[1]);
        if (mg <= 1) {
            quat[0] = 1L<<30;
            quat[1] = 0;
            quat[2] = 0;
            quat[3] = 0;
        } else {
            quat[0] = (int32_t)(cs * (1L<<30));
            quat[1] = (int32_t)(sn * (accel[1] / mg) * (1L<<30));
            quat[2] = (int32_t)(-sn * (accel[0] / mg) * (1L<<30));
            quat[3] = 0;
        }
    }
}

void invn_math_convert_quat_to_body_flt(int32_t *mcb, const int32_t *Qc, int32_t *Qb)
{
   int32_t qcb[4];
   float q[4]; 
   float Rcb[9];
   int8_t i;
#ifdef nexus5
   qcb[0] = 0; 
   qcb[1] = 759250125; //0.7071 
   qcb[2] = 759250125;
   qcb[3] = 0;
#else
   for (i=0; i<9; i++)
	   Rcb[i] = (float)mcb[i];
   invn_math_matrix_to_quat_flt(Rcb, q); INVN_CONVERT_FLT_TO_FXP(q, qcb, 4, 30); 
#endif
   invn_math_quat_mult_fxp(Qc, qcb, Qb);
   return;
}