terraform {
  required_version = ">= 1.6"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }
}

provider "aws" {
  region = var.region

  # Эти теги получат все ресурсы — сразу видно в консоли, что создано Terraform
  default_tags {
    tags = {
      Project   = "railway-tf"
      ManagedBy = "terraform"
      Environment = "var.environment"
    }
  }
}
