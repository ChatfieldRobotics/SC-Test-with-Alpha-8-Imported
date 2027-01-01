// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot.mechanisms;

import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.command3.Trigger;
import org.wpilib.hardware.bus.CANPort;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.TalonFXSConfiguration;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.hardware.TalonFXS;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.ctre.phoenix6.signals.MotorArrangementValue;
import com.revrobotics.spark.SparkMax;


import org.wpilib.hardware.discrete.DigitalInput;
import org.wpilib.telemetry.Telemetry;

/** An example class demonstrating basic use of mechanisms and commands. */
public class ExampleMechanism implements Mechanism {
  public final Trigger exampleCondition = new Trigger(() -> false);
  private final TalonFX motor1 = new TalonFX(2, new CANBus(CANPort.CAN_S0));
  private final TalonFXS motor2 = new TalonFXS(3, new CANBus(CANPort.CAN_S0));
  private final SparkMax motor3 = new SparkMax(CANPort.CAN_S0, 7, SparkMax.MotorType.kBrushless);

  // Access Smart I/O port 0 as a Digital Input
  private final DigitalInput bottomLimit = new DigitalInput(0);

 // public final Trigger atTopLimit = new Trigger(() -> !bottomLimit.get());
 public final Trigger atTop = new Trigger(() -> motor1.getPosition().getValueAsDouble() >= 250.0);
 public final Trigger encoderAtBottom = new Trigger(() -> motor1.getPosition().getValueAsDouble() <= 0.0); 
 public final Trigger bottomStop = new Trigger (() -> !bottomLimit.get() || motor1.getPosition().getValueAsDouble() <= 0.0);
  
  final MotionMagicVoltage m_request = new MotionMagicVoltage(0);

  public ExampleMechanism() {
    
    var talonFXConfigs = new TalonFXConfiguration();

    var slot0Configs = talonFXConfigs.Slot0;
    slot0Configs.kS = 0.25;
    slot0Configs.kV = 0.12;
    slot0Configs.kA = 0.01;
    slot0Configs.kP = 4.8;
    slot0Configs.kI = 0;
    slot0Configs.kD = 0.1;

    var motionMagicConfigs = talonFXConfigs.MotionMagic;
    motionMagicConfigs.MotionMagicCruiseVelocity = 80;
    motionMagicConfigs.MotionMagicAcceleration = 160;
    motionMagicConfigs.MotionMagicJerk = 1600;

    // Configure the TalonFX for basic use
    TalonFXConfiguration config1 = new TalonFXConfiguration();
    config1.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    motor1.getConfigurator().apply(talonFXConfigs);

    // Configure the TalonFXS for basic use
    TalonFXSConfiguration config2 = new TalonFXSConfiguration();
    // Make sure the motor arrangement is configured correctly
    config2.Commutation.MotorArrangement = MotorArrangementValue.Minion_JST;
    config2.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    // Apply the configuration to the motor
    motor2.getConfigurator().apply(config2);




    //These next three lines are just to make sure the libraries are loaded and the motors are stopped when the robot is enabled
    motor1.setThrottle(0);
    //motor2.setThrottle(0);  //Not needed as the previous line loads it
    motor3.setThrottle(0);  
  }


  public void setDefaultCommand(Command idle) {
    Mechanism.super.setDefaultCommand(idle());
  }

  
  public Command idle() {
    return run(coroutine -> {
          //System.out.println("Motors Stop");
          while (true) {
            motor1.setThrottle(0.0);
            motor2.setThrottle(0.0);
            motor3.setThrottle(0.0);
            coroutine.yield();
          }
        })
        .named("Motor Stop");
  }

  // Motion MAGIC
  public Command feed1(double position) {
    return run(coroutine -> {
          //System.out.println("Motor 1 half Speed!");
          while (true) {
            motor1.setControl(m_request.withPosition(position));
            // motor1.setThrottle(.50);
            //motor2.setThrottle(0.0);
            coroutine.yield();
            if(!bottomLimit.get()) {
            motor1.setPosition(0);
          }
          }
          
        })
        .named("Set m1 half Throttle");
  }


  public Command feed2() {
    return run(coroutine -> {
          //System.out.println("Motor 2 half Speed!");
          while (true) {
            motor2.setThrottle(.50);      
            //motor1.setThrottle(0);    
            coroutine.yield();
          }
        })
        .named("Set m2 half Throttle");
  }

  public Command feed3() {
    return run(coroutine -> {
          //System.out.println("Motor 3 half Speed!");
          while (true) {
            motor3.setThrottle(.50);      
            //motor1.setThrottle(0);    
            coroutine.yield();
          }
        })
        .named("Set m3 half Throttle");
  }

  // Option 1: Cleanest approach using coroutine.waitUntil()
  public Command moveDownUntilLimit() {
    return run(coroutine -> {
      // Check immediately so we don't briefly drive into an already-pressed switch
      boolean limitPressed = bottomLimit.get();
      if (limitPressed) {
        motor1.setThrottle(-0.5);
        coroutine.waitUntil( bottomStop::getAsBoolean );
      }
      motor1.setThrottle(0);
      if(!bottomLimit.get()) {
             motor1.setPosition(0); //Set encoder position to 0 when limit switch is pressed
      }
    }).named("Move Down Until Limit");
  }

  public Command moveToTop() {
    return run(coroutine -> {
         
          
            motor1.setThrottle(.50);      
              
            coroutine.waitUntil(() -> atTop.getAsBoolean());
          
          motor1.setThrottle(0);
        })
        .named("Move Up until limit");
  }



  /**
   * An example command that requires this mechanism. Only one command that requires this mechanism
   * may run at a time - if a command is already running, this command will interrupt it.
   *
   * <p>This example runs indefinitely and prints a message every time it executes.
   *
   * @return An example command.
   */
  //public Command exampleCommand() {
  //  return run(coroutine -> {
  //        int runCount = 0;
  //        while (true) {
  //          runCount++;
  //          //System.out.println("Example command run #" + runCount);
  //          coroutine.yield();
  //        }
  //      })
  //      .named("Example Command");
  //}

  public void periodic() {
    // This method will be called once per scheduler run
    Telemetry.log("Elevator Motor Encoder", motor1.getPosition().getValueAsDouble());
    Telemetry.log("Elevator Velocity", motor1.getVelocity().getValueAsDouble());
  }
}
