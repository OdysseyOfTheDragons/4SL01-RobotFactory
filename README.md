# Robot Simulation

This is the version of the project for Alexandre Conseil.

## Small warning

Sometimes, when starting an animation, it takes a little while (a few dozen
seconds). But it ends up starting.

I spent a lot of time trying to debug what seemed like a bug (nothing was
happening), when in fact, waiting was the solution. It may be my computer
that is slow, but in case it does happen, please wait a bit.

## Launch configurations

To have the launch configurations, please go to Run > Run Configurations, and
use the top icon to import the configurations. These are stored at the root
of the project, inside 'launch_configurations'.

Then, still in the Run Configurations panel, you can go to Launch Group >
Start everything and click the Run button.

The single button should, if I did things correctly, launch the Kafka broker,
the Persistence Server, the Spring Boot Server and the client in order, all
while waiting for each to be fully started before launching the next.
