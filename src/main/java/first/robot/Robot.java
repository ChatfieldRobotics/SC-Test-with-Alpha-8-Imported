// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import java.util.WeakHashMap;
import java.util.function.Consumer;
import org.wpilib.command3.Command;
import org.wpilib.command3.Scheduler;
import org.wpilib.command3.SchedulerEvent;
//import org.wpilib.command3.button.CommandGamepad;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.framework.OpModeRobot;
import first.robot.constants.DriverConstants;
import first.robot.mechanisms.ExampleMechanism;

public class Robot extends OpModeRobot {
  final ExampleMechanism exampleMechanism = new ExampleMechanism();
  final CommandXboxController exampleController =
      new CommandXboxController(DriverConstants.DRIVER_CONTROLLER_PORT);

  private final CommandOverrunListener commandOverrunListener = new CommandOverrunListener();

  public Robot() {
    Scheduler.getDefault().addEventListener(commandOverrunListener);
  }

  @Override
  public void robotPeriodic() {
    commandOverrunListener.clear();
    Scheduler.getDefault().run();
    commandOverrunListener.printWarnings();

    exampleMechanism.periodic();
  }
}

class CommandOverrunListener implements Consumer<SchedulerEvent> {
  private final WeakHashMap<Command, Double> loopTiming = new WeakHashMap<>();

  @Override
  public void accept(SchedulerEvent schedulerEvent) {
    switch (schedulerEvent) {
      case SchedulerEvent.Mounted(var cmd, long nanos) -> {
        loopTiming.put(cmd, (double) nanos);
      }
      case SchedulerEvent.Yielded(var cmd, long nanos) -> {
        loopTiming.put(cmd, nanos - loopTiming.getOrDefault(cmd, (double) nanos));
      }
      default -> {
        // Some type of event that doesn't affect timing
        // (assuming the overrun doesn't occur in the same loop the command exits)
      }
    }
  }

  void clear() {
    loopTiming.clear();
  }

  void printWarnings() {
    for (var entry : loopTiming.entrySet()) {
      var cmd = entry.getKey();
      var duration = entry.getValue() / 1e9; // convert ns to seconds

      if (duration > 0.100) { // can tweak the threshold as needed
        System.err.printf(
            "Command %s took %.3f seconds between mounting and yielding%n",
            cmd.name(),
            duration);
      }
    }
  }
}