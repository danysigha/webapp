#!/bin/bash
set -euo pipefail

echo ">>> Updating OS and installing Java..."

sudo apt-get update -y
sudo apt-get upgrade -y
sudo apt-get install -y openjdk-21-jre-headless curl
sudo apt-get install -y awscli

echo ">>> OS update complete."