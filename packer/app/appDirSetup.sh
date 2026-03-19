#!/bin/bash
set -euo pipefail

echo ">>> Creating app user, group, and directories..."

# Create group and user that will run the app
sudo groupadd --system csye6225 || true
sudo useradd --system --no-create-home --shell /usr/sbin/nologin -g csye6225 appuser || true

# Create the app directory
sudo mkdir -p /opt/csye6225

# Create the directory where the env file will be written at launch time by User Data
sudo mkdir -p /etc/csye6225

# Create log directory for application and CloudWatch agent
sudo mkdir -p /var/log/csye6225
sudo chown appuser:csye6225 /var/log/csye6225
sudo chmod 755 /var/log/csye6225

echo ">>> Directory setup complete."