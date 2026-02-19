packer {
  required_plugins {
    googlecompute = {
      version = ">= 1.0.0, <10.0.0"
      source  = "github.com/hashicorp/googlecompute"
    }
  }
}

# ---------------------------------------------------------------------------
# Variables
# ---------------------------------------------------------------------------

variable "project_id" {
  type        = string
  default     = "csye6225-webapp-development"
  description = "DEV GCP project where the image is built"
}


variable "zone" {
  type    = string
  default = "us-east4-b"
}

variable "ssh_username" {
  type    = string
  default = "ubuntu"
}

variable "machine_type" {
  type    = string
  default = "e2-micro"
}

variable "app_jar_path" {
  type                  = string
  default     = ""
  description = "Path to the built JAR on the GitHub runner, passed in at build time"
}

# ---------------------------------------------------------------------------
# App image source
# ---------------------------------------------------------------------------

source "googlecompute" "app" {
  project_id   = var.project_id
  zone         = var.zone
  machine_type = var.machine_type

  # Ubuntu 24.04 LTS
  source_image_family = "ubuntu-2404-lts-amd64"
  image_name          = "csye6225-spr26-app-${formatdate("YYYY-MM-DD-hh-mm", timestamp())}"
  image_description   = "CSYE6225 Web Application Image"
  image_family        = "csye6225-app"

  # Keep the image private to the DEV project.
  # Sharing with DEMO project happens after the build via gcloud or Terraform
  # because GCP uses IAM-based sharing, not builder-level account lists like AWS.

  network      = "default"
  ssh_username = var.ssh_username

  disk_size = 20
  disk_type = "pd-standard"

  tags = ["packer-build"]
}

# ---------------------------------------------------------------------------
# DB image source
# ---------------------------------------------------------------------------

source "googlecompute" "db" {
  project_id   = var.project_id
  zone         = var.zone
  machine_type = var.machine_type

  source_image_family = "ubuntu-2404-lts-amd64"
  image_name          = "csye6225-spr26-db-${formatdate("YYYY-MM-DD-hh-mm", timestamp())}"
  image_description   = "CSYE6225 Database Image"
  image_family        = "csye6225-db"

  network      = "default"
  ssh_username = var.ssh_username

  disk_size = 20
  disk_type = "pd-standard"

  tags = ["packer-build"]
}

# ---------------------------------------------------------------------------
# App image build
# ---------------------------------------------------------------------------

build {
  name    = "app"
  sources = ["source.googlecompute.app"]

  # 1. Update and install OS-level dependencies (Java)
  provisioner "shell" {
    script = "packer/app/updateOs.sh"
  }

  # 2. Create app user, group, and directory structure
  provisioner "shell" {
    script = "packer/app/appDirSetup.sh"
  }

  # 3. Copy the JAR built by GitHub Actions
  provisioner "file" {
    source      = var.app_jar_path
    destination = "/tmp/app.jar"
  }

  # 4. Copy the systemd unit file
  provisioner "file" {
    source      = "packer/app/app.service"
    destination = "/tmp/app.service"
  }

  # 5. Move files into place, set permissions, enable service
  provisioner "shell" {
    script = "packer/app/appSetup.sh"
  }

}

# ---------------------------------------------------------------------------
# DB image build
# ---------------------------------------------------------------------------

build {
  name    = "db"
  sources = ["source.googlecompute.db"]

  # 1. Update OS
  provisioner "shell" {
    script = "packer/db/updateOs.sh"
  }

  # 2. Install and configure PostgreSQL
  provisioner "shell" {
    script = "packer/db/dbSetup.sh"
  }

}