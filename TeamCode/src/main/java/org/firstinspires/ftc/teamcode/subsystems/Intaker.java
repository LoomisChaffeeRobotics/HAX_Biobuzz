package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.robot.Robot;

import static com.pedropathing.ivy.commands.Commands.*;
@Config
public class Intaker {
    private Mode mode = Mode.OFF;
    private hingeMode HINGEMODE = hingeMode.OFF;
    public static double onPower = -.5;
    public static double offPower = 0;
    public static double reversePower = -onPower;
    public static double upPos = 0;
    public static double downPos = 1;
    private final DcMotorEx intakeMotor;
//    private final Servo hinge;
    private final Telemetry telemetry;
    public Servo flowerIntake;

    public Intaker(Robot robot) {
        intakeMotor = robot.hardwareMap.get(DcMotorEx.class, "intake");
//        hinge = robot.hardwareMap.get(Servo.class, "hinge");
        telemetry = robot.telemetry;
        flowerIntake = robot.hardwareMap.get(Servo.class, "fintake");
    }

    public Command on() {
        return instant(() -> mode = Mode.ON);
    }

    public Command off() {
        return instant(() -> mode = Mode.OFF);
    }

    public Command reverse() {
        return instant(() -> mode = Mode.REVERSE);
    }

    public Command hingeDown() { return instant(() -> HINGEMODE = hingeMode.DOWN); }
    public Command hingeUp() { return instant(() -> HINGEMODE = hingeMode.UP); }
    public Command hingeOff() { return instant(() -> HINGEMODE = hingeMode.OFF); }

    public boolean isHingeDown(){ return (HINGEMODE == hingeMode.DOWN); }

    public void increaseIntakePower(){
        onPower -= 0.1;
    }
    public void decreaseIntakePower(){
        onPower += 0.1;
    }

    public Command periodic() {
        return infinite(() -> {
            switch (mode) {
                case ON:
                    intakeMotor.setPower(onPower);
                    break;
                case OFF:
                    intakeMotor.setPower(offPower);
                    break;
                case REVERSE:
                    intakeMotor.setPower(reversePower);
                    break;
            }
            switch (HINGEMODE){
                case UP:
//                    hinge.setPosition(upPos);
                    flowerIntake.setPosition(1);
                    break;
                case DOWN:
                    flowerIntake.setPosition(0);
//                    hinge.setPosition(downPos);
                    break;
                case OFF:
                    flowerIntake.setPosition(0.5);
                    break;
            }
//            telemetry.addData("Intake Mode: ", mode);
//            telemetry.addData("Intake Current", intakeMotor.getCurrent(CurrentUnit.MILLIAMPS));
//            telemetry.addData("Intake Velocity", intakeMotor.getVelocity());
            telemetry.addData("intake: ", onPower);
        });
    }

    enum Mode {
        ON,
        OFF,
        REVERSE
    }
    enum hingeMode {
        UP,
        DOWN, OFF
    }
}