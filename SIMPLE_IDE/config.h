#ifndef CONFIG_H
#define CONFIG_H

// -------------------- Hardware / Pins --------------------

// I2C Pins für VL53L0X (rechts)
#define I2C_SCL_PIN   1   // vorher 6
#define I2C_SDA_PIN   0     // vorher 5

#define I2C_SCL_LF 6    //vorher 1
#define I2C_SDA_LF 5    //vorher 0

#define I2C_SCL_UP 10
#define I2C_SDA_UP 9

// Ping Sensor vorne
#define PING_FRONT_PIN 17

// Servo (Scan-Kopf)
#define SERVO_PIN     16

// WLAN Serial (fdserial)
#define WLAN_RX_PIN   8
#define WLAN_TX_PIN   7
#define WLAN_BAUD     115200

// -------------------- Servo-Scan Parameter --------------------
#define SERVO_MIN      380
#define SERVO_MIDDLE  1450
#define SERVO_MAX     2370
#define SERVO_STEP      11
#define SCAN_SETTLE_MS 100
#define SCAN_EXTRA_MS   50

// -------------------- Wall-Follow Parameter----
#define KP_DEFAULT      0.6f
#define BASE_SPEED      55
#define SETPOINT_MM     125

#define DRIVE_SPEED_LIMIT_MIN 25
#define DRIVE_SPEED_LIMIT_MAX 80

// Turn (dein Manöver)
#define TURN_L_TICKS_L  (-25)
#define TURN_L_TICKS_R  ( 26)

// Front-Wand Trigger
#define FRONT_WALL_CM   10


#define WHEELBASE_CM 10.0f
#define CM_PER_TICK 0.325f


// Clamp
#define CLAMP(x, lo, hi) ((x) < (lo) ? (lo) : ((x) > (hi) ? (hi) : (x)))

#endif