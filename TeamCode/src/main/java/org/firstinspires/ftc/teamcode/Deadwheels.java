package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.configuration.DeviceConfiguration;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

public class Deadwheels {
    private GoBildaPinpointDriver pinpointDriver;
    private final DistanceUnit du = DistanceUnit.MM;
    private Pose2D position;

    public void init(double offsetX, double offsetY) {
        pinpointDriver = hardwareMap.get(GoBildaPinpointDriver.class, "dwOdo");

        pinpointDriver.recalibrateIMU();
        pinpointDriver.resetPosAndIMU();
        pinpointDriver.setOffsets(offsetX, offsetY, du);
        pinpointDriver.setEncoderResolution(100, du);
        pinpointDriver.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
    }

    public void updateDeadwheelPosition() {
        pinpointDriver.update();
        position = pinpointDriver.getPosition();
    }

    public Pose2D getDeadwheelPosition() {
        return position;
    }
}
