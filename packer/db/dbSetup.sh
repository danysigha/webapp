#!/bin/bash
set -euo pipefail

echo ">>> Installing PostgreSQL 17..."

sudo apt-get install -y curl gnupg lsb-release

# Add the official PostgreSQL apt repository
sudo sh -c 'echo "deb http://apt.postgresql.org/pub/repos/apt $(lsb_release -cs)-pgdg main" > /etc/apt/sources.list.d/pgdg.list'
curl -fsSL https://www.postgresql.org/media/keys/ACCC4CF8.asc | gpg --dearmor -o /tmp/postgresql.gpg
sudo mv -f /tmp/postgresql.gpg /etc/apt/trusted.gpg.d/postgresql.gpg

sudo apt-get update -y
sudo apt-get install -y postgresql-17

# Enable the service so it starts on boot automatically
sudo systemctl enable postgresql

echo ">>> PostgreSQL installed."

# ---------------------------------------------------------------------------
# Networking: allow connections from any address.
# The actual access control is enforced by your VPC security group (private
# subnet) and by pg_hba.conf which will be configured at launch time via
# User Data once the VPC CIDR is known.
# ---------------------------------------------------------------------------

echo ">>> Configuring PostgreSQL to listen on all interfaces..."

PG_CONF="/etc/postgresql/17/main/postgresql.conf"
PG_HBA="/etc/postgresql/17/main/pg_hba.conf"

sudo sed -i "s/^#listen_addresses = 'localhost'/listen_addresses = '*'/" "$PG_CONF"
sudo sed -i "s/^listen_addresses = 'localhost'/listen_addresses = '*'/" "$PG_CONF"

echo ">>> PostgreSQL networking configured."

# ---------------------------------------------------------------------------
# NOTE: pg_hba.conf VPC CIDR rule, database creation, and user + password
# are intentionally NOT done here. Those are runtime concerns that Terraform
# will handle via EC2 User Data on first boot, because:
#   - The VPC CIDR is not known at image build time
#   - The DB password must never be baked into an image
# ---------------------------------------------------------------------------

echo ">>> DB image setup complete."