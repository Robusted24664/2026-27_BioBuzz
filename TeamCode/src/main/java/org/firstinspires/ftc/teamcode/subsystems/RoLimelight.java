package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.RoRobot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RoLimelight {
    /// ////////////////////////////////
    /// my parent
    /// ////////////////////////////////
    public RoRobot robot = null;

    /// ////////////////////////////////
    /// hardware I manage
    /// ////////////////////////////////
    public Limelight3A limelight;

    /// ////////////////////////////////
    /// Limelight Constants
    /// ////////////////////////////////
    private static final List<Integer> RED_NEAR = Arrays.asList(34, 35, 36, 37);
    private static final List<Integer> RED_FAR = Arrays.asList(30, 31, 32, 33);
    private static final List<Integer> BLUE_NEAR = Arrays.asList(42, 43, 44, 45);
    private static final List<Integer> BLUE_FAR = Arrays.asList(38, 39, 40, 41);
    public List<LLResultTypes.FiducialResult> allTags = null;
    public List<LLResultTypes.FiducialResult> matchingAllTags = null;
    public List<LLResultTypes.FiducialResult> matchingNearTags = null;
    public List<LLResultTypes.FiducialResult> matchingFarTags = null;

    public int numRed = 0;
    public int numBlue = 0;


    /// ////////////////////////////////
    /// Constructor -- how I am initialized
    /// ////////////////////////////////
    public RoLimelight(RoRobot myRobot) {
        robot = myRobot;

        // get servos; and initialize them
        // flower ramp
        limelight = robot.hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(0);
        limelight.start();

    }
    public int updateTags(){
        LLResult result = limelight.getLatestResult();
        numBlue = 0;
        numRed = 0;
        if (result != null && result.isValid()) {
            robot.opMode.telemetry.addData("pipeline index", result.getPipelineIndex());
            allTags = result.getFiducialResults();
            matchingAllTags = new ArrayList<>();
            matchingNearTags = new ArrayList<>();
            matchingFarTags = new ArrayList<>();
            for (LLResultTypes.FiducialResult tag : allTags) {
                // for testing, we just say that everything matches
                int tagId = tag.getFiducialId();
                if (RED_NEAR.contains(tagId)) {
                    numRed += 1;
                }
                if (RED_FAR.contains(tagId)) {
                    numRed += 1;
                }
                if (BLUE_NEAR.contains(tagId)) {
                    numBlue += 1;
                }
                if (BLUE_FAR.contains(tagId)) {
                    numBlue += 1;
                }
            }
        }
        return numRed + numBlue;
    }

    public void filter(){
        String tags = "";
        for (LLResultTypes.FiducialResult tag : allTags) {
            // for testing, we just say that everything matches
            int tagId = tag.getFiducialId();
            if (robot.isAutoRed && RED_NEAR.contains(tagId)) {
                matchingAllTags.add(tag);
                matchingNearTags.add(tag);
            }
            if (robot.isAutoRed && RED_FAR.contains(tagId)) {
                matchingFarTags.add(tag);
                matchingAllTags.add(tag);
            }
            if (!robot.isAutoRed && BLUE_NEAR.contains(tagId)) {
                matchingAllTags.add(tag);
                matchingNearTags.add(tag);
            }
            if (!robot.isAutoRed && BLUE_FAR.contains(tagId)) {
                matchingAllTags.add(tag);
                matchingFarTags.add(tag);
            }
        }
    }

    public RoRobot.COLOR detectColor() {
        return RoRobot.COLOR.IDK;
    }
    public boolean canYouSeeMyColor(){
        if(robot.isAutoRed){
            return numRed>0;
        }
        else{
            return numBlue> 0;
        }

    }
    /*
    public void angleToTarget(List<LLResultTypes.FiducialResult> matchingTags){
        if (!matchingTags.isEmpty()) {
            // 2. Check if the first matched tag is upside-down
            Pose3D tagPose = matchingTags.get(0).getTargetPoseCameraSpace();
            double rollDeg = tagPose.getOrientation().getRoll(AngleUnit.DEGREES);
            boolean isUpsideDown = Math.abs(rollDeg) > 135.0;

            robot.opMode.telemetry.addData("Target Cell Visible", true);
            robot.opMode.telemetry.addData("Matching Tags Seen", matchingTags.size());
            robot.opMode.telemetry.addData("Tag Roll (deg)", "%.1f", rollDeg);
            robot.opMode.telemetry.addData("Cell Upside-Down?", isUpsideDown);
            robot.opMode.telemetry.addData("Tag list", tags);

            // 3. Require at least 2 tags to average the spacing to the cell center
            if (matchingTags.size() >= 2) {
                double sumTx = 0.0;
                for (LLResultTypes.FiducialResult tag : matchingTags) {
                    sumTx += tag.getTargetXDegrees();
                }
                double centerTxDeg = sumTx / matchingTags.size();
                robot.opMode.telemetry.addData("Center Error (tx deg)", "%.2f", centerTxDeg);

                if (Math.abs(centerTxDeg) > ANGLE_TOLERANCE_DEG) {
                    alignedFrames = 0;
                    // Positive tx = target is to the right -> turn clockwise
                    // Flip the sign of turnPower if your robot turns the wrong way
                    double turnPower = centerTxDeg * KP_TURN;
                    turnPower += Math.copySign(MIN_TURN_POWER, turnPower);
                    turnPower = Range.clip(turnPower, -MAX_TURN_POWER, MAX_TURN_POWER);

                    //rotateInPlace(turnPower);
                } else {
                    //rotateInPlace(0.0);
                    alignedFrames++;
                }
            } else {
                // Only 1 tag visible: stop or slowly scan until a 2nd tag enters view
                //rotateInPlace(0.0);
                robot.opMode.telemetry.addLine("Waiting for at least 2 tags from cell...");
            }
        } else {
            //rotateInPlace(0.0);
            robot.opMode.telemetry.addData("Target Cell Visible", false);
        }
    }
    public void turnToTarget(Drivetrain drivetrain){

    }

     */

}

