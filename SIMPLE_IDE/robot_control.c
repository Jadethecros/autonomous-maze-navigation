#include "simpletools.h"
#include "ping.h"
#include "abdrive360.h"
#include "simplei2c.h"
#include "vl53l0x.h"
#include "servo.h"
#include "config.h"
#include "robot_control.h"
#include "fdserial.h"
// deine Variablen/Parameter
static float kp = KP_DEFAULT;
static int baseSpeed = BASE_SPEED;
static int setPoint_mm = SETPOINT_MM;
extern fdserial *wlan;
void robot_get_measurements(i2c* bus, i2c* busLeft, Measurements *m)
{
    m->dR = vl53_readRangeSingleMillimeters(bus);
    m->dL = vl53_readRangeSingleMillimeters(busLeft);
    m->distanceVPing = ping_cm(PING_FRONT_PIN);
    drive_getTicks(&m->left, &m->right);
}
void printMeasurement(Measurements *m)
{
    print(
          "distanceVPing(cm): %d\n"
          "ticksL: %d\n"
          "ticksR: %d\n"
          "distanceR(mm): %u\n",
          m->distanceVPing, m->left, m->right, m->dR);
}

int checkIfExit(Measurements *m){
    return ((m->distanceVPing > EXIT_DIST_STRAIGHT) && (m->dL > EXIT_DIST_LEFT));
  }

void robot_wall_follow_step(i2c *busRight)
{
  uint16_t dR = vl53_readRangeSingleMillimeters(busRight);
  int distance_V = ping_cm(PING_FRONT_PIN);

  // Debug (optional)
  //print("R=%u mm\t V=%d cm\n", dR, distance_V);

  // P-Regler 
  int errorVal = setPoint_mm - (int)dR;
  int s = (int)(kp * (float)errorVal);

  if(s > 20)  s = 20;
  if(s < -20) s = -20;

  int speeR = baseSpeed - s;
  int speeL = baseSpeed + s;

  speeR = CLAMP(speeR, DRIVE_SPEED_LIMIT_MIN, DRIVE_SPEED_LIMIT_MAX);
  speeL = CLAMP(speeL, DRIVE_SPEED_LIMIT_MIN, DRIVE_SPEED_LIMIT_MAX);

  drive_speed(speeR, speeL);
  pause(30);
  
  
  
  if(distance_V <= FRONT_WALL_CM) {
    drive_goto(TURN_L_TICKS_L, TURN_L_TICKS_R);
  }
  

}
void driveto(int grad,int distance){
      
    
      int lastTicksL, lastTicksR;
      
      int ticksTurn = (int) ( (grad * 24) / 90.0 );
            
      drive_goto(ticksTurn, -ticksTurn);
      
      drive_getTicks(&lastTicksL,&lastTicksR);
      dprint(wlan, "P(%d,%d)\r\n", lastTicksL, lastTicksR);
        
      int ticksDist = (int) ( (distance * 10.0) / 3.25 );
      
      drive_goto(ticksDist, ticksDist);
                
    
  } 
  
  void handledriveto(const char *line){
     toggle(26);
    int grad, distance;
    if(sscanf(line, "DRIVETO(%d,%d)", &grad, &distance) != 2) {
       toggle(26);
      return;
      }
  
    if (grad < -180 || grad > 180 || distance < 0 || distance > 300) {
    return;
  }    
   toggle(26);
    driveto(grad, distance);
  
  }       