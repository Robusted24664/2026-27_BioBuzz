package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.RoRobot;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.FlowerRamp;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.RoLimelight;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.util.RoPose;


@Autonomous(name = "LM2 Auto Move", group = "AAA")

public class LM2AutoMove extends LinearOpMode {
    public RoRobot robot = null;

    public Drivetrain drivetrain;
    public Shooter shooter;
    public Intake intake;
    public Spindexer spindexer;
    public RoLimelight limelight;
    public FlowerRamp flowerRamp;

    public Drivetrain.DriveParameters slowForward = Drivetrain.getDriveParametersForSlowForward();
    public Drivetrain.DriveParameters mediumForward = Drivetrain.getDriveParametersForMediumForward();
    public Drivetrain.DriveParameters fastForward = Drivetrain.getDriveParametersForFastForward();
    public Drivetrain.DriveParameters turboForward = Drivetrain.getDriveParametersForTurbo();

    public boolean hasBalls = true;

    @Override
    public void runOpMode() {
        robot = new RoRobot(hardwareMap, this);
        robot.initializeAuto();
        // convenient aliases (i.e., shorter names for the subsystems)
        drivetrain = robot.drivetrain;
        shooter = robot.shooter;
        intake = robot.intake;
        spindexer = robot.spindexer;
        limelight = robot.limelight;
        flowerRamp = robot.flowerRamp;

        // the robot starting pos
        // for init test pos is 0,0,0
        drivetrain.setPoseD(-37.86, -62.77 + 48.0, 90);

        while (opModeInInit()) {
            telemetry.addLine("press a to select Red");
            telemetry.addLine("press b to select Blue");
            if(robot.opMode.gamepad1.aWasPressed()){
                robot.isAutoRed = true;
            } else if (robot.opMode.gamepad1.bWasPressed()){
                robot.isAutoRed = false;
            }
            String color = robot.isAutoRed ? "Red" : "Blue";
            telemetry.addData("alliance color", color);
            limelight.updateTags();
            boolean isColorCorrect = limelight.canYouSeeMyColor();
            telemetry.addData("correct aprilTags detected", isColorCorrect);
            if (isColorCorrect) {
                limelight.filter();
                telemetry.addData("near targets visible", limelight.strNearTags);
                telemetry.addData("number of near targets visible", limelight.matchingNearTags.size());
                telemetry.addData("angle to near target", limelight.angleToTargetNear());
            }
            drivetrain.updatePose();
            drivetrain.reportPositionData();
        }

        /////////
        //START//
        /////////

        waitForStart();

        drivetrain.brakingOn();

        // get the pose that is 10 inches in front of our current position, 0 strafe, 0 turn
        RoPose targetPose = robot.drivetrain.poseEst.then(10,0,0);
        drivetrain.strafeToPoseAndStop(targetPose, mediumForward);

        // wait one second to make sure the robot actually brakes to a stop
        // before the opmode ends
        sleep(1000);
    }

}
