package org.firstinspires.ftc.teamcode.opmodes.utility;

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
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.RoRobot;
import org.firstinspires.ftc.teamcode.subsystems.FlowerRamp;

/**
 * Use this opMode to test the drivetrain motors.
 * You can test each motor one at a time
 * via the left and right stick in the x and y directions.
 * The telemetry tells you what stick and direction controls which motor.
 */


@Utility(name = "Test: Drivetrain", description = "Test drive motors one at a time")

public class BiobuzzDriveTest extends LinearOpMode {

    DcMotor	frontLeft;
    DcMotor	frontRight;
    DcMotor	backLeft;
    DcMotor	backRight;

    @Override

    public void runOpMode() {
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        // Wait for the game to start (driver presses PLAY)
        waitForStart();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double frontLeftPower = gamepad1.left_stick_y;
            double frontRightPower = gamepad1.right_stick_y;
            double backLeftPower = gamepad1.left_stick_x;
            double backRightPower = gamepad1.right_stick_x;

            frontLeft.setPower(frontLeftPower);
            frontRight.setPower(frontRightPower);
            backLeft.setPower(backLeftPower);
            backRight.setPower(backRightPower);

            //document controls
            telemetry.addLine("left joystick y controls front left motor");
            telemetry.addLine("right joystick y controls front right motor");
            telemetry.addLine("left joystick x controls back left motor");
            telemetry.addLine("right joystick x controls back right motor");

            //output power
            telemetry.addData("front left, right", "%5.2f, %5.2f", frontLeftPower, frontRightPower);
            telemetry.addData("back  left, right", "%5.2f, %5.2f", backLeftPower, backRightPower);
            telemetry.addData("Status", "Running");
            telemetry.update();

        }
    }

    /********************************************
     * With this opMode, you can use the joystick to slowly adjust the
     * flower ramp position. The position is output in the telemetry.
     * This means you can move the flower ramp to its upper and lower
     * limits and read of the servo position information from the telemetry.
     * Then copy those values into the subsystems.FlowerRamp.java code.
     */
    @Utility(name = "Biobuzz FlowerRamp Testing", description = "Use joystick to test flower ramp limits")
    public static class BiobuzzFlowerRampTesting  extends LinearOpMode {
        public RoRobot robot = null;


        @Override
        public void runOpMode() {
            robot = new RoRobot(hardwareMap, this);
            robot.initializeTeleOp();

            // convenient aliases (i.e., shorter names for the subsystems)
            FlowerRamp flowerRamp = robot.flowerRamp;

            ////////
            //Init//
            ////////
            telemetry.addData("Status", "Initialized");
            telemetry.update();


            /////////
            //Start//
            /////////

            waitForStart();

            double position = 0.5;

            while(opModeIsActive()) {
                position += gamepad1.left_stick_y/10000;
                if(gamepad1.dpadUpWasPressed()){
                    position = flowerRamp.TOP;
                }
                if(gamepad1.dpadDownWasPressed()){
                    position = flowerRamp.BOTTOM;
                }
                position = Range.clip(position, 0.0, 1);
                flowerRamp.setPosition(position);
                telemetry.addData("flowerRamp pos",position);
                telemetry.update();
            }

        }
    }
}
