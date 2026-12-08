package org.firstinspires.ftc.teamcode.opmodes.utility;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.RoRobot;
import org.firstinspires.ftc.teamcode.subsystems.FlowerRamp;

/********************************************
 * With this opMode, you can use the joystick to slowly adjust the
 * flower ramp position. The position is output in the telemetry.
 * This means you can move the flower ramp to its upper and lower
 * limits and read of the servo position information from the telemetry.
 * Then copy those values into the subsystems.FlowerRamp.java code.
 */
@Utility(name = "Biobuzz FlowerRamp Testing", description = "Use joystick to test flower ramp limits")
public class BiobuzzFlowerRampTesting  extends LinearOpMode {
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
