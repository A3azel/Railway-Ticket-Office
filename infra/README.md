# infra — Terraform

Учебная сеть `railway-tf`: VPC 10.1.0.0/16, 2 публичные и 2 приватные подсети в двух AZ,
IGW, таблица маршрутов, цепочка security groups ALB → app → DB.

    terraform init
    terraform plan -out tfplan
    terraform apply tfplan
    terraform destroy

State хранится локально (не в git). Рабочая инфраструктура Railway (railway-vpc, ECS, RDS)
создана вручную и этим кодом не управляется.