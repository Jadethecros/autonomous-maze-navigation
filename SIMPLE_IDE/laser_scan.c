#include "simpletools.h"
#include "servo.h"
#include "vl53l0x.h"
#include "fdserial.h"

#include "config.h"
#include "laser_scan.h"

void laser_do_scan(i2c *bus, fdserial *wlan){
  int grad = 0;
  int sensorwert = 0;
  servo_set(SERVO_PIN, SERVO_MIN);
  pause(200);
  while(SERVO_MIN + grad * SERVO_STEP <= SERVO_MAX){
    
   servo_set(SERVO_PIN, SERVO_MIN + (grad*SERVO_STEP));
    
    pause(50);
    
    uint16_t dR = vl53_readRangeSingleMillimeters(bus);
    sensorwert = (int)dR;
    pause(10);
    dprint(wlan, "L(%d,%d)\r\n", grad, sensorwert);
    
    grad = grad + 1;
    
   }
   dprint(wlan, "!L\r\n");
   pause(300);
}      
