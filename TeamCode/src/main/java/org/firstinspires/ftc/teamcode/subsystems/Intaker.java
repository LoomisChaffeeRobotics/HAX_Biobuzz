package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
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

    ElapsedTime fintakeTimer;

    public double servoMax = 0.5;

    public Intaker(Robot robot) {
        intakeMotor = robot.hardwareMap.get(DcMotorEx.class, "intake");
//        hinge = robot.hardwareMap.get(Servo.class, "hinge");
        telemetry = robot.telemetry;
        flowerIntake = robot.hardwareMap.get(Servo.class, "fintake");
        fintakeTimer = new ElapsedTime();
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

    public Command hingeDown() { return instant(() -> {
        if (HINGEMODE != hingeMode.DOWN) {
            fintakeTimer.reset();
        }
        HINGEMODE = hingeMode.DOWN;
    }); }
    public Command hingeUp() { return instant(() -> {
        if (HINGEMODE != hingeMode.UP) {
            fintakeTimer.reset();
        }
        HINGEMODE = hingeMode.UP;

    }); }
    public Command hingeOff() { return instant(() -> HINGEMODE = hingeMode.OFF); }

    public Command hingeMore() {return instant(() -> servoMax += 0.05);}
    public Command hingeLess() {return instant(() -> servoMax -= 0.05);}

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
                    flowerIntake.setPosition(0.5 + servoMax);
                    if (fintakeTimer.time() > .8){
                        HINGEMODE = hingeMode.OFF;
                    }
                    break;
                case DOWN:
                    flowerIntake.setPosition(0.5 - servoMax);
//                    hinge.setPosition(downPos);
                    if (fintakeTimer.time() > 1.05){
                        HINGEMODE = hingeMode.OFF;
                    }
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