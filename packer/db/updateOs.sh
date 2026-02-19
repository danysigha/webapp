#!/bin/bash
set -euo pipefail

echo ">>> Updating OS..."

sudo apt-get update -y
sudo apt-get upgrade -y

echo ">>> OS update complete."