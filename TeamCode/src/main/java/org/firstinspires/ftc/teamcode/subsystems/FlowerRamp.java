package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.RoRobot;

public class FlowerRamp {
    ///////////////////////////////////
    /// my parent
    ///////////////////////////////////
    public RoRobot robot = null;

    ///////////////////////////////////
    /// hardware I manage
    ///////////////////////////////////
    Servo flowerRamp;

    ///////////////////////////////////
    /// Flower Ramp Constants
    ///////////////////////////////////

    public final double TOP = 0.999;
    public final double BOTTOM = 0.0678;

    ///////////////////////////////////
    /// Constructor -- how I am initialized
    ///////////////////////////////////
    public FlowerRamp(RoRobot myRobot){
        robot = myRobot;

        // get servos; and initialize them
        // flower ramp
        flowerRamp = robot.hardwareMap.get(Servo.class, "flowerRamp");
    }


    public void setPosition(double position) {
        flowerRamp.setPosition(position);
    }

    public void up(){
        flowerRamp.setPosition(TOP);
    }

    public void down(){
        flowerRamp.setPosition(BOTTOM);
    }

}
