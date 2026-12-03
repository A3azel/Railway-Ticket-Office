variable "region" {
  description = "Регион AWS (SCP аккаунта разрешает только eu-north-1)"
  type        = string
  default     = "eu-north-1"
}

variable "name" {
  description = "Префикс имён ресурсов"
  type        = string
  default     = "railway-tf"
}

variable "vpc_cidr" {
  description = "CIDR учебной VPC — не пересекается с railway-vpc (10.0.0.0/16)"
  type        = string
  default     = "10.1.0.0/16"
}

variable "azs" {
  description = "Зоны доступности для подсетей"
  type        = list(string)
  default     = ["eu-north-1a", "eu-north-1b"]
}

variable "environment" {
  type    = string
  default = "learning"
}
