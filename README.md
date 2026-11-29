# Robot Simulation

## Launch configurations

To have the launch configurations, please go to Run > Run Configurations, and
use the top icon to import the configurations. These are stored at the root
of the project, inside 'launch_configurations'.

Then, still in the Run Configurations panel, you can go to Launch Group >
Start everything and click the Run button.

The single button should, if I did things correctly, launch the Kafka broker,
the Persistence Server, the Spring Boot Server and the client in order, all
while waiting for each to be fully started before launching the next.
