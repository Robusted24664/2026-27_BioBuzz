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
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotor;

/**
 * Use this opMode to test the intake.
 * Joysticks control the front and back intakes separately.
 */

@Utility(name = "Test: Simple Intake", description = "Joysticks control front and back intake")
public class BiobuzzSimpleIntakeCode extends LinearOpMode {

    DcMotor	frontIntake;
    DcMotor	backIntake;

    @Override
    public void runOpMode() {
        frontIntake = hardwareMap.get(DcMotor.class, "frontIntake");
        backIntake = hardwareMap.get(DcMotor.class, "backIntake");
        telemetry.addData("Status", "Initialized");
        telemetry.update();
        // Wait for the game to start (driver presses PLAY)
        waitForStart();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double frontIntakePower = gamepad1.left_stick_y;
            double backIntakePower = gamepad1.right_stick_y;
            frontIntake.setPower(frontIntakePower);
            backIntake.setPower(backIntakePower);
            telemetry.addLine("left joystick controls front intake");
            telemetry.addLine("right joystick controls back intake");
            telemetry.addData("front intake", "%5.2f", frontIntakePower);
            telemetry.addData("back intake", "%5.2f", backIntakePower);
            telemetry.addData("Status", "Running");
            telemetry.update();

        }
    }
}
