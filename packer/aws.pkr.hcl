packer {
  required_plugins {
    amazon = {
      version = ">= 1.0.0, <10.0.0"
      source  = "github.com/hashicorp/amazon"
    }
  }
}

# ---------------------------------------------------------------------------
# Variables
# ---------------------------------------------------------------------------

variable "aws_region" {
  type    = string
  default = "us-east-1"
}

variable "source_ami" {
  type    = string
  default = "ami-0b6c6ebed2801a5cb" # Ubuntu 24.04 LTS us-east-1
}

variable "ssh_username" {
  type    = string
  default = "ubuntu"
}

variable "subnet_id" {
  type    = string
  default = "subnet-05556c448abf56b61"
}

variable "dev_account_id" {
  type    = string
  default = "195249791636"
}

variable "demo_account_id" {
  type    = string
  default = "910869613869"
}

variable "instance_type" {
  type    = string
  default = "t2.micro"
}

variable "app_jar_path" {
  type        = string
  default     = ""
  description = "Path to the built JAR on the GitHub runner, passed in at build time"
}

# ---------------------------------------------------------------------------
# Shared source config — app image
# ---------------------------------------------------------------------------

source "amazon-ebs" "app" {
  region          = var.aws_region
  ami_name        = "csye6225_spr26_app_${formatdate("YYYY_MM_DD_hh_mm", timestamp())}"
  ami_description = "CSYE6225 Web Application AMI"

  ami_users = [var.demo_account_id]

  aws_polling {
    delay_seconds = 120
    max_attempts  = 50
  }

  instance_type = var.instance_type
  source_ami    = var.source_ami
  ssh_username  = var.ssh_username
  subnet_id     = var.subnet_id

  launch_block_device_mappings {
    delete_on_termination = true
    device_name           = "/dev/sda1"
    volume_size           = 8
    volume_type           = "gp2"
  }

  tags = {
    Name = "csye6225-app"
    Role = "web"
  }
}

# ---------------------------------------------------------------------------
# Shared source config — db image [NO LONGER USED]
# ---------------------------------------------------------------------------

# source "amazon-ebs" "db" {
#   region          = var.aws_region
#   ami_name        = "csye6225_spr26_db_${formatdate("YYYY_MM_DD_hh_mm", timestamp())}"
#   ami_description = "CSYE6225 Database AMI"

#   ami_users = [var.demo_account_id]

#   aws_polling {
#     delay_seconds = 120
#     max_attempts  = 50
#   }

#   instance_type = var.instance_type
#   source_ami    = var.source_ami
#   ssh_username  = var.ssh_username
#   subnet_id     = var.subnet_id

#   launch_block_device_mappings {
#     delete_on_termination = true
#     device_name           = "/dev/sda1"
#     volume_size           = 8
#     volume_type           = "gp2"
#   }

#   tags = {
#     Name = "csye6225-db"
#     Role = "database"
#   }
# }

# ---------------------------------------------------------------------------
# App image build
# ---------------------------------------------------------------------------

build {
  name    = "app"
  sources = ["source.amazon-ebs.app"]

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

  # 6. Copy CloudWatch agent config
  provisioner "file" {
    source      = "packer/app/cloudwatch-config.json"
    destination = "/tmp/cloudwatch-config.json"
  }

  # 7. Move CloudWatch config into place
  provisioner "shell" {
    inline = [
      "sudo mv /tmp/cloudwatch-config.json /opt/cloudwatch-config.json",
      "sudo chmod 644 /opt/cloudwatch-config.json"
    ]
  }
}

# ---------------------------------------------------------------------------
# DB image build [NO LONGER USED]
# ---------------------------------------------------------------------------

# build {
#   name    = "db"
#   sources = ["source.amazon-ebs.db"]

#   # 1. Update OS
#   provisioner "shell" {
#     script = "packer/db/updateOs.sh"
#   }

#   # 2. Install and configure PostgreSQL
#   provisioner "shell" {
#     script = "packer/db/dbSetup.sh"
#   }
# }