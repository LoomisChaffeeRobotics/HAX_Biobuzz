package org.firstinspires.ftc.teamcode.TeleOps;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;

import org.firstinspires.ftc.teamcode.robot.OpModeStorage;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;

@TeleOp
@Config
public class TeleOpQual extends RobotOpMode {
    Pose curPose;
    private boolean fieldCentricManual = true;

    private boolean isRed = true;
    private double rpm = 2125;



    /**
    CONTROLS:ehggo

     GAMEPAD 1 ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
      -- DRIVE (FCD):          left stick
      -- SLOW MODE:            left bumper
      -- RESET FCD:            options
      -- TURN:                 right stick
      -- SHOOT:                right bumper (won't happen if shooter is not spun up enough)
      -- INTAKE:               right trigger (left trigger: reverse)


     GAMEPAD 2 ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
      -- SPIN UP SHOOTER(S):   right bumper (hold)
      -- CHANGE INTAKE POWER:  dpad up/down
      -- CHANGE SHOOTER RPM:   y/a (Δ/X on weird controller)
      -- FLOWER INTAKE:        left trigger/bumper for down/up

    */

    @Override
    public void start(){
        // Restore after initialization, immediately before driver control starts.
        // Hello
        curPose = OpModeStorage.autonomousEndPose;
        robot.drive.setPose(curPose);
        robot.drive.follower.update();

        robot.shooterN.stopShoot();
        robot.shooterP.stopShoot();
        robot.intake.off().schedule();

        robot.drive.setIsRed(isRed); //in past games we had this be able to be changed in-game (maybe not the best option)
    }

    @Override
    public void loop(){
        update();
        ///----------------------------------------RESET FCD
        if (gamepad1.options) {
            robot.drive.setHeading(0);
        }

//        if (gamepad1.dpadLeftWasPressed()){
//            fieldCentricManual = !fieldCentricManual;
//        }

        ///----------------------------------------SLOW MODE
        boolean slowMode = gamepad1.right_bumper;

        ///----------------------------------------DRIVE AND TURN
        robot.drive.pePaDrive(
                gamepad1.left_stick_y * (slowMode? 0.3: 1),
                gamepad1.left_stick_x * (slowMode? 0.3: 1),
                gamepad1.right_stick_x * (slowMode? 0.3: 1)
        );


        ///----------------------------------------INTAKE
        if (gamepad1.right_trigger > 0.2){

            robot.intake.on().schedule();
        }
        else if (gamepad1.left_trigger > 0.2){
            robot.intake.reverse().schedule();
        }
        else{
            robot.intake.off().schedule();
        }

        ///----------------------------------------FLOWER INTAKE
        if (gamepad2.left_trigger > 0.2){

            robot.intake.hingeUp().schedule();
        }
        else if (gamepad2.left_bumper){
            robot.intake.hingeDown().schedule();
        }
//        else{
//            robot.intake.hingeOff().schedule();
//        }


        ///----------------------------------------ADJUST FLOWER INTAKE
        if (gamepad2.bWasPressed()){
            robot.intake.hingeMore().schedule();
        }
        else if (gamepad2.xWasPressed()){
            robot.intake.hingeLess().schedule();
        }

        ///----------------------------------------SHOOT THE SHOOTER
        if (gamepad1.right_bumper){
//            robot.shooterN.shoot();
            robot.shooterP.shoot();
        }
        else{
            robot.shooterP.stopShoot();
//            robot.shooterN.stopShoot();
        }

        ///----------------------------------------SPIN UP SHOOTER
        if (gamepad2.right_bumper){
            robot.shooterP.setRPMByHand(rpm);
        } else {
            robot.shooterP.setRPMByHand(0);
        }

        ///----------------------------------------CHANGE SHOOTER RPM
        if (gamepad2.yWasPressed()){
            rpm += 5;
        }
        else if (gamepad2.aWasPressed()){
            rpm -= 5;
        }

        ///----------------------------------------CHANGE INTAKE POWER
        if (gamepad2.dpadUpWasPressed()){
            robot.intake.increaseIntakePower();
        }
        else if (gamepad2.dpadDownWasPressed()){
            robot.intake.decreaseIntakePower();
        }

        super.loop();
    }

    private void update(){
//        telemetry.addData("Drive mode", fieldCentricManual ? "Field-centricentric" : "Not Field-centric");
//        telemetry.addData("position: ", robot.drive.getPose());
//        telemetry.addData("Tags seen: ", robot.localization.tagsSeen(isRed));
        curPose = robot.drive.getPose();
        telemetry.addData("rpm: ", rpm);
        telemetry.addData("fintake offset: ", robot.intake.servoMax);
        telemetry.addData("tag seen: ", robot.drive.llSeesTag(isRed));
//        telemetry.addData("hive is up: ", robot.drive.isHiveUp());

        double distanceFromHive = robot.drive.getDistanceFromHive();
        robot.shooterP.setDistanceFromHive(distanceFromHive);
//        robot.shooterN.setDistanceFromHive(distanceFromHive);

        robot.indicator.update(robot.shooterP.getSpunUp());
    }
}
