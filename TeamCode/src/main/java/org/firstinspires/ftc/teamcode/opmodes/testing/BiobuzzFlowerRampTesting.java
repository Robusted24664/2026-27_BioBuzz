package org.firstinspires.ftc.teamcode.opmodes.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.RoRobot;
import org.firstinspires.ftc.teamcode.subsystems.FlowerRamp;

@TeleOp(name = "Biobuzz FlowerRamp Testing", group = "Test")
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
