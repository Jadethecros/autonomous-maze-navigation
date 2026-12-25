#ifndef ROBOT_CONTROL_H
#define ROBOT_CONTROL_H

typedef struct MEASUREMENTS{
  uint16_t dR;
  uint16_t dL;
  int distanceVPing;
  int left;
  int right;
  
}Measurements;
#define EXIT_DIST_LEFT 120
#define EXIT_DIST_STRAIGHT 90
// initialisiert Servo-Nullstellung, I2C/VL53

// 1 Fahr-Schritt (P-Regler + drive_speed + ggf. turn)
void robot_wall_follow_step(i2c *busRight);
int checkIfExit(Measurements *m);
void printMeasurement(Measurements *m);
void robot_get_measurements(i2c* bus, i2c* busLeft, Measurements *m);

//neu
void driveto(int grad,int distance);
void handledriveto(const char *line);
#endif
