package org.firstinspires.ftc.teamcode.opmodes.teleop;

/*
Copyright 2026 FIRST Tech Challenge Team 24664

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
associated documentation files (the "Software"), to deal in the Software without restriction,
including without limitation the rights to use, copy, modify, merge, publish, distribute,
sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial
portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
*/

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.RoRobot;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.FlowerRamp;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;

/**
 * This file contains a minimal example of a Linear "OpMode". An OpMode is a 'program' that runs
 * in either the autonomous or the TeleOp period of an FTC match. The names of OpModes appear on
 * the menu of the FTC Driver Station. When an selection is made from the menu, the corresponding
 * OpMode class is instantiated on the Robot Controller and executed.
 * .
 * Remove the @Disabled annotation on the next line or two (if present) to add this OpMode to the
 * Driver Station OpMode list, or add a @Disabled annotation to prevent this OpMode from being
 * added to the Driver Station.
 */
@TeleOp(name = "Biobuzz TeleOp V1", group = "AAA")

public class BiobuzzTeleOpV1 extends LinearOpMode {
    public RoRobot robot = null;


    @Override
    public void runOpMode() {
        robot = new RoRobot(hardwareMap, this);
        robot.initializeTeleOp();

        // convenient aliases (i.e., shorter names for the subsystems)
        Drivetrain drivetrain = robot.drivetrain;
        Shooter shooter = robot.shooter;
        Intake intake = robot.intake;
        Spindexer spindexer = robot.spindexer;
        FlowerRamp flowerRamp = robot.flowerRamp;

        drivetrain.brakingOn();

        Drivetrain.DriveParameters slowForward = Drivetrain.getDriveParametersForSlowForward();
        Drivetrain.DriveParameters mediumForward = Drivetrain.getDriveParametersForMediumForward();
        Drivetrain.DriveParameters fastForward = Drivetrain.getDriveParametersForFastForward();
        Drivetrain.DriveParameters turboForward = Drivetrain.getDriveParametersForTurbo();

        ////////
        //Init//
        ////////
        double targetVelocity = shooter.SHOOTING_VELOCITY;

        while (opModeInInit() ){
            double spindexerPosition = spindexer.getCurrentPosition();
            telemetry.addData("Spindexer position:", "%6.3f", spindexerPosition);
            telemetry.addLine("Press x to reset spindexer position to zero");
            telemetry.update();
            if(gamepad1.xWasPressed()){
                spindexer.resetEncoder();
            }
        }

        telemetry.addData("Status", "Initialized");
        telemetry.update();


        /////////
        //Start//
        /////////

        waitForStart();
        flowerRamp.up();

        //State for intakes, 1 is in, 0 is neutral, -1 is out
        int intakeState = 0;

        boolean flywheelOn = false;

        //Initial Hood Position
        shooter.selectShooting();

        // run until the end of the match (driver presses STOP)
        while(opModeIsActive()) {

            //Shooter
            if (gamepad1.rightTriggerWasPressed()){
                shooter.shootWhileTrigger();
            }



            //Intake Code
            if(gamepad1.aWasPressed()) {
                //toggle intake forward
                if(intakeState == 1) {
                    intakeState = 0;
                }
                else {
                    intakeState = 1;
                }
            }
            if(gamepad1.bWasPressed()) {
                //toggle intake backwards
                if(intakeState == -1) {
                    intakeState = 0;
                }
                else {
                    intakeState = -1;
                }
            }
            intake.intakeBoth(intakeState);

            // Track Spindexer Position
            double spindexerPosition = spindexer.getCurrentPosition();

            //Shooter
            if(gamepad1.xWasPressed()){
                flywheelOn = !flywheelOn;
            }
            //Adjust the shooter speed
            if(gamepad1.rightBumperWasPressed()){
                targetVelocity += 40;
                shooter.setTargetVelocity(targetVelocity);
            }
            if(gamepad1.leftBumperWasPressed()){
                targetVelocity -= 40;
                shooter.setTargetVelocity(targetVelocity);
            }
            if(gamepad1.left_bumper && gamepad1.right_bumper){
                targetVelocity = shooter.SHOOTING_VELOCITY;
                shooter.setTargetVelocity(targetVelocity);
            }
            //Flower Ramp
            if(gamepad1.dpadUpWasPressed()){
                flowerRamp.up();
            }
            if(gamepad1.dpadDownWasPressed()){
                flowerRamp.down();
            }


            ////////////////////////////////////////////////
            //Optimal Flywheel velocity around 1760 - 1820//
            ////////////////////////////////////////////////

            //Set Power
            if(flywheelOn){
                shooter.on();
                shooter.updateShooterPower();
            } else {
                shooter.off();
            }


            //Drive
            if (gamepad1.y) {
                shooter.on();
                if (drivetrain.poseEst.getY() < 0) {
                    drivetrain.stepStrafeTowardPoseD(-43.5,-51.5,+46, mediumForward);
                } else {
                    drivetrain.stepStrafeTowardPoseD(-43.5,+51.5,-46, mediumForward);
                }
            } else {
                // max speed is slowed unless left trigger is pulled
                double maxSpeed  = (gamepad1.left_trigger > 0.5) ? 1.0 : 0.7;
                double forward   = -maxSpeed * gamepad1.left_stick_y;
                double left      = -maxSpeed * gamepad1.left_stick_x;
                double rotateccw = -maxSpeed * gamepad1.right_stick_x;
                drivetrain.strafeDrive(forward, left, rotateccw);
            }

            telemetry.addData("Status", "Running");
            telemetry.addData("Flywheel Speed:", "%5.2f", shooter.getVelocity());
            telemetry.addData("Spindexer position:", "%6.3f", spindexerPosition);
            telemetry.update();


        }
    }

}