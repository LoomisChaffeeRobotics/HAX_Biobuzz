package org.firstinspires.ftc.teamcode.autoMode;

import static com.pedropathing.ivy.Scheduler.schedule;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@Autonomous
public class TipAnd4Garden extends RobotOpMode {

    private final PoseFactory poseFactory = PoseFactory.degrees();
    private Follower follower;

    private final Pose startPose = poseFactory.of(51.2343, 9, 180);
    private final Pose prepIntake = poseFactory.of(31.4619, 11.0195, 180);
    private final Pose prepIntakeControl = poseFactory.of(35.2122, 12.5747, 0);
    private final Pose inGarden = poseFactory.of(0, 9.7573, 190);
    private final Pose frontOfHivePreShoot = poseFactory.of(60.8608, 120.4743, 0);
    private final Pose point3Control1 = poseFactory.of(22.1, 49.71, 0);
    private final Pose point3Control2 = poseFactory.of(16.89, 126.48, 0);
    private final Pose frontOfHiveShoot = poseFactory.of(60.7578, 132.4407, 0);
    private final Pose postShoot = poseFactory.of(61.048, 120.5317, 0);
    private final Pose parkReady = poseFactory.of(13.2334, 84.2911, 0);
    private final Pose parkPose = poseFactory.of(13.1522, 95.4524, 0);

    public Path path1() {
        return Paths.curve(startPose, prepIntakeControl, prepIntake).constant(prepIntake);
    }

    public Path path2() {
        return Paths.line(prepIntake, inGarden).constant(inGarden).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
    }

    public Path path3() {
        return Paths.curve(follower.pose(), point3Control1, point3Control2, frontOfHivePreShoot).linear(inGarden, frontOfHivePreShoot);
    }

    public Path path4() {
        return Paths.line(frontOfHivePreShoot, frontOfHiveShoot).constant(frontOfHiveShoot);
    }

    public Path path5() {
        return Paths.line(frontOfHiveShoot, postShoot).constant(postShoot);
    }

    public Path path6() {
        return Paths.line(postShoot, parkReady).constant(parkReady);
    }

    public Path path7() {
        return Paths.line(parkReady, parkPose).constant(parkPose);
    }


    public Command autoRoutine(){
        return sequential(
                robot.shooterP.fireContinuous(),
                robot.intake.on(),
                follow(follower, path1()),
                follow(follower, path2()).raceWith(waitMs(5000)), //5 secs
                follow(follower, path3()),
                robot.intake.off(),
                follow(follower, path4()),
                robot.shooterP.fireContinuous(),
                follow(follower, path5()),
                follow(follower, path6()),
                follow(follower, path7())
        );
    }

    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();
        super.init();
    }


    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop(){
        follower.update();

        Scheduler.execute();

        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());

        if (follower.currentPath() != null) {
            telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
            telemetry.addData("Path number", follower.pathIndex());
        }
        super.loop();
    }
}
