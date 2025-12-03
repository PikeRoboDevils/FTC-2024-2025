package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.JavaUtil;

@TeleOp(name="BlockMecanum2425645", group="Robot")
public class BlockMecanum2425645 extends LinearOpMode {

  private DcMotor left_front_drive;
  private DcMotor left_back_drive;
  private DcMotor right_front_drive;
  private DcMotor right_back_drive;
  private DcMotor armMotor;

  final double ARM_TICKS_PER_DEGREE =
            28 // number of encoder ticks per rotation of the bare motor
                    * 250047.0 / 4913.0 // This is the exact gear ratio of the 50.9:1 Yellow Jacket gearbox
                    * 100.0 / 20.0 // This is the external gear reduction, a 20T pinion gear that drives a 100T hub-mount gear
                    * 1/360.0; // we want ticks per degree, not per rotation
  double leftFrontPower;
  double leftBackPower;
  double rightFrontPower;
  double rightBackPower;
  
  final double ARM_COLLAPSED_INTO_ROBOT  = 0;
  final double ARM_COLLECT               = 250 * ARM_TICKS_PER_DEGREE;
  final double ARM_CLEAR_BARRIER         = 230 * ARM_TICKS_PER_DEGREE;
  final double ARM_SCORE_SPECIMEN        = 160 * ARM_TICKS_PER_DEGREE;
  final double ARM_SCORE_SAMPLE_IN_LOW   = 160 * ARM_TICKS_PER_DEGREE;
  final double ARM_ATTACH_HANGING_HOOK   = 120 * ARM_TICKS_PER_DEGREE;
  final double ARM_WINCH_ROBOT           = 15  * ARM_TICKS_PER_DEGREE;
  
  final double FUDGE_FACTOR = 15 * ARM_TICKS_PER_DEGREE;
  
  double armPosition = (int)ARM_COLLAPSED_INTO_ROBOT;
  double armPositionFudgeFactor;
   /**
   * This OpMode illustrates driving a 4-motor Omni-Directional (or Holonomic) robot.
   * This code will work with either a Mecanum-Drive or an X-Drive train.
   * Note that a Mecanum drive must display an X roller-pattern when viewed from above.
   *
   * Also note that it is critical to set the correct rotation direction for each motor. See details below.
   *
   * Holonomic drives provide the ability for the robot to move in three axes (directions) simultaneously.
   * Each motion axis is controlled by one Joystick axis.
   *
   * 1) Axial -- Driving forward and backward -- Left-joystick Forward/Backward
   * 2) Lateral -- Strafing right and left -- Left-joystick Right and Left
   * 3) Yaw -- Rotating Clockwise and counter clockwise -- Right-joystick Right and Left
   *
   * This code is written assuming that the right-side motors need to be reversed for the robot to drive forward.
   * When you first test your robot, if it moves backward when you push the left stick forward, then you must flip
   * the direction of all 4 motors (see code below).
   */
  @Override
  public void runOpMode() {
    ElapsedTime runtime;
    float axial;
    float lateral;
    float yaw;
    double max;

    left_front_drive = hardwareMap.get(DcMotor.class, "left_front_drive");
    left_back_drive = hardwareMap.get(DcMotor.class, "left_back_drive");
    right_front_drive = hardwareMap.get(DcMotor.class, "right_front_drive");
    right_back_drive = hardwareMap.get(DcMotor.class, "right_back_drive");
    armMotor = hardwareMap.get(DcMotor.class, "armMotor");

    runtime = new ElapsedTime();
    // ########################################################################################
    // !!! IMPORTANT Drive Information. Test your motor directions. !!!!!
    // ########################################################################################
    //
    // Most robots need the motors on one side to be reversed to drive forward.
    // The motor reversals shown here are for a "direct drive" robot
    // (the wheels turn the same direction as the motor shaft).
    //
    // If your robot has additional gear reductions or uses a right-angled drive, it's important to ensure
    // that your motors are turning in the correct direction. So, start out with the reversals here, BUT
    // when you first test your robot, push the left joystick forward and observe the direction the wheels turn.
    //
    // Reverse the direction (flip FORWARD <-> REVERSE ) of any wheel that runs backward.
    // Keep testing until ALL the wheels move the robot forward when you push the left joystick forward.
    // <--- Click blue icon to see important note re. testing motor directions.
    left_front_drive.setDirection(DcMotor.Direction.REVERSE);
    left_back_drive.setDirection(DcMotor.Direction.REVERSE);
    right_front_drive.setDirection(DcMotor.Direction.FORWARD);
    right_back_drive.setDirection(DcMotor.Direction.FORWARD);
    
    armMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    
    ((DcMotorEx) armMotor).setCurrentAlert(5,CurrentUnit.AMPS);
    
    armMotor.setTargetPosition(0);
        armMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        armMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    
    // Wait for the game to start (driver presses START)
    telemetry.addData("Status", "Initialized");
    telemetry.update();
    waitForStart();
    runtime.reset();
    // Run until the end of the match (driver presses STOP)
    while (opModeIsActive()) {
      // Send calculated power to wheels.
      left_front_drive.setPower(leftFrontPower);
      right_front_drive.setPower(rightFrontPower);
      left_back_drive.setPower(leftBackPower);
      right_back_drive.setPower(rightBackPower);
      // Show the elapsed game time and wheel power.
      telemetry.addData("Status", "Run Time: " + runtime);
      telemetry.addData("Front left/Right", JavaUtil.formatNumber(leftFrontPower, 4, 2) + ", " + JavaUtil.formatNumber(rightFrontPower, 4, 2));
      telemetry.addData("Back  left/Right", JavaUtil.formatNumber(leftBackPower, 4, 2) + ", " + JavaUtil.formatNumber(rightBackPower, 4, 2));
      telemetry.update();
      // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
      // Note: pushing stick forward gives negative value
      axial = -gamepad1.left_stick_y;
      lateral = gamepad1.left_stick_x;
      yaw = gamepad1.right_stick_x;
      
      if(gamepad1.right_bumper){
                /* This is the intaking/collecting arm position */
                armPosition = ARM_COLLECT;
                }

                else if (gamepad1.left_bumper){
                    /* This is about 20° up from the collecting position to clear the barrier
                    Note here that we don't set the wrist position or the intake power when we
                    select this "mode", this means that the intake and wrist will continue what
                    they were doing before we clicked left bumper. */
                    armPosition = ARM_CLEAR_BARRIER;
                }

                else if (gamepad1.y){
                    /* This is the correct height to score the sample in the LOW BASKET */
                    armPosition = ARM_SCORE_SAMPLE_IN_LOW;
                }

                else if (gamepad1.dpad_left) {
                    /* This turns off the intake, folds in the wrist, and moves the arm
                    back to folded inside the robot. This is also the starting configuration */
                    armPosition = ARM_COLLAPSED_INTO_ROBOT;
                }

                else if (gamepad1.dpad_right){
                    /* This is the correct height to score SPECIMEN on the HIGH CHAMBER */
                    armPosition = ARM_SCORE_SPECIMEN;
                }

                else if (gamepad1.dpad_up){
                    /* This sets the arm to vertical to hook onto the LOW RUNG for hanging */
                    armPosition = ARM_ATTACH_HANGING_HOOK;
                }

                else if (gamepad1.dpad_down){
                    /* this moves the arm down to lift the robot up once it has been hooked */
                    armPosition = ARM_WINCH_ROBOT;
            }
            
armPositionFudgeFactor = FUDGE_FACTOR * (gamepad1.right_trigger + (-gamepad1.left_trigger));
  
armMotor.setTargetPosition((int) (armPosition + armPositionFudgeFactor));

            ((DcMotorEx) armMotor).setVelocity(2100);
            armMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
      // Combine the joystick requests for each axis-motion to determine each wheel's power.
      // Set up a variable for each drive wheel to save the power level for telemetry.
      leftFrontPower = (-axial - lateral) + yaw;
      rightFrontPower = (axial - lateral) - yaw;
      leftBackPower = (axial - lateral) + yaw;
      rightBackPower = (-axial - lateral) - yaw;
      // Normalize the values so no wheel power exceeds 100%
      // This ensures that the robot maintains the desired motion.
      max = JavaUtil.maxOfList(JavaUtil.createListWith(Math.abs(leftFrontPower), Math.abs(rightFrontPower), Math.abs(leftBackPower), Math.abs(rightBackPower)));
      if (max > 1) {
        leftFrontPower = leftFrontPower / max;
        rightFrontPower = rightFrontPower / max;
        leftBackPower = leftBackPower / max;
        rightBackPower = rightBackPower / max;
      }
    }
  }

  /**
   * This function is used to test your motor directions.
   *
   * Each button should make the corresponding motor run FORWARD.
   *
   *   1) First get all the motors to take to correct positions on the robot
   *      by adjusting your Robot Configuration if necessary.
   *
   *   2) Then make sure they run in the correct direction by modifying the
   *      the setDirection() calls above.
   */
  private void testMotorDirections() {
    leftFrontPower = gamepad1.x ? 1 : 0;
    leftBackPower = gamepad1.a ? 1 : 0;
    rightFrontPower = gamepad1.y ? 1 : 0;
    rightBackPower = gamepad1.b ? 1 : 0;
  }
}
