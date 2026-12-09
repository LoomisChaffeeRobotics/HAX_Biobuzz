package org.firstinspires.ftc.teamcode.autoMode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;
@Autonomous
public class ActualTipNParkFar extends RobotOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(58.977, 132.5949, 0);
    private final Pose path1 = poseFactory.of(13.4863, 122.6828, 0);
    private final Pose path1Control1 = poseFactory.of(63.1097, 114.2284, 0);

    private boolean isRed = false;
    private boolean scheduleDone = false;

    ElapsedTime timer = new ElapsedTime();

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                instant(() -> {
                    robot.shooterP.setRPMByHand(2125); //FAR value
                }),
                waitMs(3500),
                instant(() -> {
                    robot.shooterP.shoot();
                }),
                waitMs(4000),
                instant(() -> {
                    robot.shooterP.setRPMByHand(0);
                }),
                follow(follower, path1())

        );
    }

    public Command parkAutoRoutine() {
        return follow(follower, path1());
    }


    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        super.init();
    }
    @Override
    public void init_loop() {
        if(gamepad2.aWasPressed()) isRed = !isRed;
        telemetry.addData("isRed", isRed);
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void loop(){
        follower.update();

        if(robot.drive.llSeesTag(isRed) && !scheduleDone){
            schedule(autoRoutine());
            scheduleDone = true;
        }

        if(!scheduleDone && timer.seconds() > 20.00){
            schedule(parkAutoRoutine());
            scheduleDone = true;
        }

        Scheduler.execute();

        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());

        if (follower.currentPath() != null) {
            telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
            telemetry.addData("Path number", follower.pathIndex());
        }

        telemetry.addData("Elapsed Time", "%.2f sec", timer.seconds());

        telemetry.update();
        super.loop();
    }


    public Path path1() {
        return Paths.curve(start, path1Control1, path1).constant(path1);
    }
}
