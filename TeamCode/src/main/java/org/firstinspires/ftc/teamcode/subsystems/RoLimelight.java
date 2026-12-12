package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.RoRobot;
import org.firstinspires.ftc.robotcore.external.navigation.Position;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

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
    private static final double KP_TURN = 0.022;
    private static final double MIN_TURN_POWER = 0.12; // Overcomes static friction
    private static final double MAX_TURN_POWER = 0.45;
    private static final double ANGLE_TOLERANCE_DEG = 1.5;

    public int numRed = 0;
    public int numBlue = 0;
    int alignedFrames = 0;
    public String strTags = "";
    public String strNearTags = "";
    public String strFarTags = "";

    // Map each of the 4 tag IDs on your target cell to its physical horizontal offset
    // IN METERS from the cell center when UPRIGHT (negative = left, positive = right).
    // Measure your cell's exact tag-center-to-cell-center distances and replace below.
    private static final Map<Integer, Double> UPRIGHT_TAG_OFFSETS_METERS = new HashMap<>();
    static {
        UPRIGHT_TAG_OFFSETS_METERS.put(30, -0.165); // Far left when upright (e.g., -165 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(31, -0.070); // Inner left when upright (e.g., -70 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(32,  0.070); // Inner right when upright (e.g., +70 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(33,  0.165); // Far right when upright (e.g., +165 mm)
    }
    static {
        UPRIGHT_TAG_OFFSETS_METERS.put(34, -0.165); // Far left when upright (e.g., -165 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(35, -0.070); // Inner left when upright (e.g., -70 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(36,  0.070); // Inner right when upright (e.g., +70 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(37,  0.165); // Far right when upright (e.g., +165 mm)
    }
    static {
        UPRIGHT_TAG_OFFSETS_METERS.put(38, -0.165); // Far left when upright (e.g., -165 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(39, -0.070); // Inner left when upright (e.g., -70 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(40,  0.070); // Inner right when upright (e.g., +70 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(41,  0.165); // Far right when upright (e.g., +165 mm)
    }
    static {
        UPRIGHT_TAG_OFFSETS_METERS.put(42, -0.165); // Far left when upright (e.g., -165 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(43, -0.070); // Inner left when upright (e.g., -70 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(44,  0.070); // Inner right when upright (e.g., +70 mm)
        UPRIGHT_TAG_OFFSETS_METERS.put(45,  0.165); // Far right when upright (e.g., +165 mm)
    }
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

        // allocate the lists
        matchingAllTags = new ArrayList<>();
        matchingNearTags = new ArrayList<>();
        matchingFarTags = new ArrayList<>();
    }
    private void clearLists() {
        // empty the lists so we don't accidentally use old data
        // empty the lists so we don't accidentally use old data
        matchingAllTags.clear();
        matchingNearTags.clear();
        matchingFarTags.clear();
        strTags = "";
        strNearTags = "";
        strFarTags = "";
    }
    public int updateTags(){
        LLResult result = limelight.getLatestResult();
        numBlue = 0;
        numRed = 0;
        if (result != null && result.isValid()) {
            robot.opMode.telemetry.addData("pipeline index", result.getPipelineIndex());
            allTags = result.getFiducialResults();
            clearLists();
            for (LLResultTypes.FiducialResult tag : allTags) {
                int tagId = tag.getFiducialId();
                strTags += " " + tagId;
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
        clearLists();
        for (LLResultTypes.FiducialResult tag : allTags) {
            int tagId = tag.getFiducialId();
            if (robot.isAutoRed) {
                // only keep red tags
                if (RED_NEAR.contains(tagId)) {
                    matchingAllTags.add(tag);
                    matchingNearTags.add(tag);
                    strTags += " " + tagId;
                    strNearTags += " " + tagId;
                }
                if (RED_FAR.contains(tagId)) {
                    matchingFarTags.add(tag);
                    matchingAllTags.add(tag);
                    strTags += " " + tagId;
                    strFarTags += " " + tagId;
                }
            } else {
                // only keep blue tags
                if (BLUE_NEAR.contains(tagId)) {
                    matchingAllTags.add(tag);
                    matchingNearTags.add(tag);
                    strTags += " " + tagId;
                    strNearTags += " " + tagId;
                }
                if (BLUE_FAR.contains(tagId)) {
                    matchingAllTags.add(tag);
                    matchingFarTags.add(tag);
                    strTags += " " + tagId;
                    strFarTags += " " + tagId;
                }
            }
        }
    }

    // detect color is for detection during the auto initialization phase
    public RoRobot.COLOR detectColor() {
        if (numRed > 0 && numBlue==0) {
            return RoRobot.COLOR.RED;
        } else if (numBlue > 0 && numRed==0) {
            return RoRobot.COLOR.BLUE;
        }
        return RoRobot.COLOR.IDK;
    }

    // Detects both the right-side-up tags on your side
    // of the field and the upside-down tags on the other side.
    // Reason: If you can see any tags of your color, it means
    // that the hive is tipped up on your side.
    public boolean canYouSeeMyColor(){
        if(robot.isAutoRed){
            return numRed>0;
        }
        else{
            return numBlue> 0;
        }

    }

    public double angleToTarget(List<LLResultTypes.FiducialResult> matchingTags){
        if (!matchingTags.isEmpty()) {
            double centerTxDeg;
            boolean isUpsideDown;
            String modeUsed;

            if (matchingTags.size() >= 2) {
                // PRIMARY MODE: 2+ tags visible -> linear spacing interpolation/extrapolation
                modeUsed = "2+ Tag Linear";

                LLResultTypes.FiducialResult tagA = matchingTags.get(0);
                LLResultTypes.FiducialResult tagB = matchingTags.get(0);
                for (LLResultTypes.FiducialResult t : matchingTags) {
                    if (t.getTargetXDegrees() < tagA.getTargetXDegrees()) tagA = t;
                    if (t.getTargetXDegrees() > tagB.getTargetXDegrees()) tagB = t;
                }

                double uprightPosA = UPRIGHT_TAG_OFFSETS_METERS.get(tagA.getFiducialId());
                double uprightPosB = UPRIGHT_TAG_OFFSETS_METERS.get(tagB.getFiducialId());

                // tagA is further left in image (smaller tx) than tagB
                isUpsideDown = uprightPosA > uprightPosB;

                double posA = isUpsideDown ? -uprightPosA : uprightPosA;
                double posB = isUpsideDown ? -uprightPosB : uprightPosB;

                double txA = tagA.getTargetXDegrees();
                double txB = tagB.getTargetXDegrees();

                double degPerMeter = (txB - txA) / (posB - posA);
                centerTxDeg = txA - (posA * degPerMeter);

            } else {
                // FALLBACK MODE: Only 1 tag visible -> 3D camera-space offset
                modeUsed = "1-Tag 3D Fallback";

                LLResultTypes.FiducialResult singleTag = matchingTags.get(0);
                Pose3D tagPose = singleTag.getTargetPoseCameraSpace();

                double rollDeg = tagPose.getOrientation().getRoll(AngleUnit.DEGREES);
                isUpsideDown = Math.abs(rollDeg) > 135.0;

                double uprightOffsetMeters = UPRIGHT_TAG_OFFSETS_METERS.get(singleTag.getFiducialId());
                double effectiveOffsetMeters = isUpsideDown ? -uprightOffsetMeters : uprightOffsetMeters;

                Position pos = tagPose.getPosition(); // X+ right, Y+ down, Z+ forward (meters)
                double tagX = pos.x;
                double tagZ = pos.z;

                // Shift from the tag's X position back to the cell's horizontal center
                double cellCenterX = tagX - effectiveOffsetMeters;
                centerTxDeg = Math.toDegrees(Math.atan2(cellCenterX, tagZ));

                robot.opMode.telemetry.addData("1-Tag Depth Z (m)", "%.2f", tagZ);
            }

            robot.opMode.telemetry.addData("Aim Mode", modeUsed);
            robot.opMode.telemetry.addData("Tags Seen", matchingTags.size());
            robot.opMode.telemetry.addData("Upside-Down?", isUpsideDown);
            robot.opMode.telemetry.addData("Cell Center tx (deg)", "%.2f", centerTxDeg);
            return centerTxDeg;

        }
        else {
            return 90; //this is bad and SHOULD NOT HAPPEN
        }
    }

    public double angleToTargetNear(){
        return angleToTarget(matchingNearTags);
    }
    public double angleToTargetFar(){
        return angleToTarget(matchingFarTags);
    }
    public double angleToTargetWithOdo(Drivetrain drivetrain){
        if(drivetrain.poseEst.getY() > 0){
            return angleToTarget(matchingFarTags);
        }
        else {
            return angleToTarget(matchingNearTags);
        }
    }












    /*
    public void turnToTarget(Drivetrain drivetrain){

            if (Math.abs(centerTxDeg) > ANGLE_TOLERANCE_DEG) {
                double turnPower = centerTxDeg * KP_TURN;
                turnPower += Math.copySign(MIN_TURN_POWER, turnPower);
                turnPower = Range.clip(turnPower, -MAX_TURN_POWER, MAX_TURN_POWER);
                rotateInPlace(turnPower);
            } else {
                rotateInPlace(0.0);
            }
    }

     */



}

