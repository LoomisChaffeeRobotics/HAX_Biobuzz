package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class RGBIndicator{
    Servo rgb;

    public void init(HardwareMap hardwareMap) {
        rgb = hardwareMap.get(Servo.class, "rgb");
    }

    void setRed() {
        rgb.setPosition(0.277);
    }
    void setBlue() {
        rgb.setPosition(0.640);
    }
    void setGreen() {
        rgb.setPosition(0.480);
    }
    void setYellow() {
        rgb.setPosition(0.388);
    }
}
