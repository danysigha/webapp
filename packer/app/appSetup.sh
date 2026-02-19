#!/bin/bash
set -euo pipefail

echo ">>> Moving application files into place..."

# Move JAR to its final location
sudo mv /tmp/app.jar /opt/csye6225/app.jar

# Set ownership and permissions on the app directory
sudo chown -R appuser:csye6225 /opt/csye6225
sudo chmod -R 750 /opt/csye6225
sudo chmod 640 /opt/csye6225/app.jar

# Set ownership on the env directory so User Data can write to it at launch time
sudo chown root:csye6225 /etc/csye6225
sudo chmod 750 /etc/csye6225

# Install the systemd unit file
sudo mv /tmp/app.service /etc/systemd/system/csye6225.service
sudo chmod 644 /etc/systemd/system/csye6225.service

# Enable the service so it starts on boot automatically
# Do NOT start it here — there is no env file yet at image build time
sudo systemctl daemon-reload
sudo systemctl enable csye6225.service

echo ">>> App setup complete. Service enabled, will start on first boot after env file is written."