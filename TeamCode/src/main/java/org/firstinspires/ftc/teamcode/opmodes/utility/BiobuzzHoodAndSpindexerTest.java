package org.firstinspires.ftc.teamcode.opmodes.utility;


/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */


import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

/*
 * This OpMode scans the hood servo back and forth.
 * The spindexer also rotates back and forth.
 * This just verifies that the hood and spindexer can move.
 * It also tests the hood limits, but you have to recompile
 * each time you want to test new limits.
 * Maybe we could write a new version that uses the joystick
 * to move the hood so that we could find out what the limits
 * should be without recompiling each time.
 * There is already something like that in BiobuzzFlowerRampTesting,
 * we could use that as an example.
 */
@Utility(name = "Test: Hood & Spindexer", description = "Move spindexer and hood back and forth")

public class BiobuzzHoodAndSpindexerTest extends LinearOpMode {

    static final double INCREMENT   = 0.01;	 // amount to slew servo each CYCLE_MS cycle
    static final int	CYCLE_MS	=   150;	 // period of each cycle
    static final double MAX_POS	 =  0.8;	 // Maximum rotational position
    static final double MIN_POS	 =  0.4;	 // Minimum rotational position

    // Define class members
    DcMotor	frontLeft;



    Servo   hood;
    double  position = (MAX_POS - MIN_POS) / 2; // Start at halfway position
    boolean rampUp = true;

    CRServo splineFrontSpendexer;
    CRServo splineBackSpendexer;




    @Override
    public void runOpMode() {

        splineFrontSpendexer = hardwareMap.get(CRServo.class, "SplineFrontSpindexer");
        splineBackSpendexer = hardwareMap.get(CRServo.class, "SplineBackSpindexer");

        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");

        // Connect to servo (Assume Robot Left Hand)
        // Change the text in quotes to match any servo name on your robot.
        hood = hardwareMap.get(Servo.class, "Hood");

        // Wait for the start button
        telemetry.addData(">", "Press Start to scan hood." );
        telemetry.update();
        waitForStart();


        // Scan hood till stop pressed.
        while(opModeIsActive()){

            // slew the servo, according to the rampUp (direction) variable.
            if (rampUp) {
                // Keep stepping up until we hit the max value.
                position += INCREMENT ;
                if (position >= MAX_POS ) {
                    position = MAX_POS;
                    rampUp = !rampUp;   // Switch ramp direction
                }
            }
            else {
                // Keep stepping down until we hit the min value.
                position -= INCREMENT ;
                if (position <= MIN_POS ) {
                    position = MIN_POS;
                    rampUp = !rampUp;  // Switch ramp direction
                }

            }


            int spindexerPosition = frontLeft.getCurrentPosition();
            // Display the current value

            telemetry.addData("spindexerPosition","%6d",spindexerPosition);
            telemetry.addData("hood Position", "%5.2f", position);
            telemetry.addData(">", "Press Stop to end test." );
            telemetry.update();



            // Set the servo to the new position and pause;
            hood.setPosition(position);
            if (rampUp){
                splineFrontSpendexer.setPower(position);
                splineBackSpendexer.setPower(position);

            }
            else{
                splineFrontSpendexer.setPower(-position);
                splineBackSpendexer.setPower(-position);
            }

            sleep(CYCLE_MS);
            idle();


        }

        // Signal done;
        telemetry.addData(">", "Done");
        telemetry.update();
    }
}
