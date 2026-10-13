package org.firstinspires.ftc.teamcode;

import static java.lang.Math.abs;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

public class Shooter {
    DcMotorEx flyWheel;

    RGBIndicator RGBIndicator;

    Servo flicker;

    public double rpm = 0;

    public boolean spinUp = false;

    public boolean flickerBlocking = true;

    static double RPMtoTicksPerSecond = (double) 28 / 60;

    public double flickerBlockPos = 0;
    public double flickerFreePos = 1;

    public double rpmTol = 300;

    /// -------------------functions------------------

    public void init(HardwareMap hardwareMap, String flickerName, String flyWheelName) {
        flicker = hardwareMap.get(Servo.class, flickerName);
        flyWheel = hardwareMap.get(DcMotorEx.class, flyWheelName);
        RGBIndicator.setBlue();
        rpm = 0;
    }

    public void setRPMBasedOnPosition(Pose2D odomPos) {
        ///FIND RPM USING Lookuptable?
        // Yes. Use odomPos to look up the correct RPM of the motor.
        rpm = 0;
    }

    public void toggleSpinUp(){
        spinUp = !spinUp;
        if (!spinUp){
            flyWheel.setVelocity(RPMtoTicksPerSecond * rpm);
            RGBIndicator.setYellow();
        }
        else{
            flyWheel.setVelocity(0);
            RGBIndicator.setBlue();
        }

    }
    public double getFlyWheelVel(){return flyWheel.getVelocity() / RPMtoTicksPerSecond;}

    public void shoot(){
        if (abs(rpm - getFlyWheelVel()) > rpmTol){
            RGBIndicator.setYellow();
            return;
        }
        flickerBlocking = false;
    }

    public void setBlock(){
        flickerBlocking = true;
    }
    public void update(){
        if (flickerBlocking){
            if(abs(rpm - getFlyWheelVel()) <= rpmTol){
                RGBIndicator.setGreen();
            }
            flicker.setPosition(flickerBlockPos);
        }
        else{
            RGBIndicator.setRed();
            flicker.setPosition(flickerFreePos);
        }
    }
}
