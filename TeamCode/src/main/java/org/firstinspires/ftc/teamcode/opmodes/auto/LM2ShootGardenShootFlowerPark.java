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


@Autonomous(name = "Shoot Garden Shoot Flower Park", group = "AAA")
public class LM2ShootGardenShootFlowerPark extends LinearOpMode {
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
        shooter.on();
        //test for init test is forward 10in, turn 90 degrees, strafe right 5in
        //-29.588 -54.219, 44.075

        goToNear();
        shoot();
        collectGarden();
        shooter.on();
        goToNear();
        shoot();
        if(intake.attemptIntakeBack()) {
            collectFlower();
        }

        /*
        goToNear();
        if(isTipped()){
            farShoot();
        }
        else {
            goToNear();
            shoot();
        }
         */

        //Drive to parking
        //Current values work fine
        //drivetrain.strafeToPoseAndStopD(-50.67,-54.219,90,mediumForward);
        drivetrain.strafeToPoseAndStopD(-57.67,22.249,90,mediumForward);
        sleep(500);


        //drivetrain.strafeToPoseAndStopD(-46,-54.219,90, mediumForward);
        //drivetrain.strafeToPoseAndStopD(-60.432,-62.219,90, mediumForward);//goes back towards the corner
        //drivetrain.strafeToPoseAndStopD(-46.432,-54.219,90, mediumForward);

        //drivetrain.strafeToPoseAndStopD(-58,-54.219,90, mediumForward);
        //drivetrain.strafeToPoseAndStopD(-46.432,-54.219,44.075, mediumForward);
        // (int i=0; i<7; i++) {
        //	shoot();
        //}

        //sleep(1000);
        //intake(0);

        /* this is the old parking code, so commented out for now
        // go to park
        intake.intakeBack(-1);

        drivetrain.turnToHeadingDAndStop(90,mediumForward);

        //-55.67, 24.249, 90, mediumForward
        drivetrain.strafeToPoseAndStopD(-55.67,24.249,90,mediumForward);
        // -60.797, -62.77, 90

        sleep(1000);
        */
    }
    // idk
    // Shooting toward closer hive
    // Note: we might need to have a slightly different function each time it is used.
    // Why? Because when we are coming from a different location, the momentum is different.
    // For now, we will try to just use one function.
    public void goToNear(){
        drivetrain.strafeToPoseAndStopD(-45.832,-54.219,90, mediumForward);
        drivetrain.turnToHeadingDAndStop(44.075,slowForward);




        //drivetrain.strafeToPoseAndStopD(-44,-48.219,90, mediumForward);
        //drivetrain.strafeToPoseAndStopD(-44,-48.219,53.9, slowForward);


    }
    public void shoot(){
        intake.intakeBack(1);
        shooter.on();
        // would it be useful to add a slower turn at the end? Not sure.
        // if you want to try it, uncomment the line below
        // drivetrain.turnToHeadingDAndStop(44.075,slowForward);
        for (int i=0; i<7; i++) {
            shooter.shoot();
        }
        shooter.off();
        hasBalls = false;
    }

    public void farShoot(){
        shooter.on();
        drivetrain.strafeToPoseAndStopD(-51,52,-90, mediumForward);
        drivetrain.turnToHeadingDAndStop(-41,mediumForward);
        for (int i=0; i<7; i++) {
            shooter.shoot();
        }
        shooter.off();
        hasBalls = false;
    }

    public void collectGarden(){
        intake.intakeBack(1);
        drivetrain.strafeToPoseAndStopD(-58,-54,90, mediumForward);
        drivetrain.strafeToPoseAndStopD(-60,-62,90, mediumForward);
        sleep(500);
        hasBalls = true;
        intake.intakeBack(0);
    }

    public void collectFlower(){
        intake.intakeBack(1);
        flowerRamp.down();
        drivetrain.strafeToPoseAndStopD(-46, -23.5, 0, mediumForward);
        drivetrain.strafeToPoseAndStopD(-55.9, -23.5, 0, slowForward);
        drivetrain.strafeToPoseAndStopD(-55.9, -17.5, 0, slowForward);
        drivetrain.strafeToPoseAndStopD(-55.9, -25.8, 0, slowForward);
        drivetrain.strafeToPoseAndStopD(-46, -23.5, 0, mediumForward);
        flowerRamp.up();

    }
    public boolean isTipped(){
        goToNear();
        limelight.updateTags();
        boolean isColorCorrect = limelight.canYouSeeMyColor();
        return !isColorCorrect;
    }
}
