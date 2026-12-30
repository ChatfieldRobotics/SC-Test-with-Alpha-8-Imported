// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import org.wpilib.opmode.OpMode;
import org.wpilib.opmode.Teleop;

@Teleop
public class ExampleTeleop implements OpMode {
  public ExampleTeleop(Robot robot) {
    //robot.exampleController.rightStick().whileTrue(robot.exampleMechanism.exampleCommand());
    robot.exampleController.leftBumper().whileTrue(robot.exampleMechanism.feed1());
    robot.exampleController.leftBumper().whileFalse(robot.exampleMechanism.idle());
    
    robot.exampleController.rightBumper().whileTrue(robot.exampleMechanism.feed2());
    robot.exampleController.rightBumper().whileFalse(robot.exampleMechanism.idle());

    robot.exampleController.b().whileTrue(robot.exampleMechanism.feed3());
    robot.exampleController.b().whileFalse(robot.exampleMechanism.idle());


    robot.exampleController.x().onTrue(robot.exampleMechanism.moveDownUntilLimit());
    robot.exampleController.y().onTrue(robot.exampleMechanism.moveToTop());
  }
}
