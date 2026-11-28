# ==============================================================================
# VoyageCraft (PS030) - AWS Terraform Infrastructure as Code (IaC)
# Cloud Deployment: Multi-AZ VPC, Subnets, Internet Gateway, Security Groups
# ==============================================================================

terraform {
  required_version = ">= 1.5.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = var.aws_region
}

# 1. VPC Configuration
resource "aws_vpc" "voyagecraft_vpc" {
  cidr_block           = var.vpc_cidr
  enable_dns_hostnames = true
  enable_dns_support   = true

  tags = {
    Name        = "voyagecraft-vpc"
    Environment = var.environment
    Project     = "PS030"
  }
}

# 2. Public Subnets (For ALB & API Gateway)
resource "aws_subnet" "public_subnet_1" {
  vpc_id                  = aws_vpc.voyagecraft_vpc.id
  cidr_block              = var.public_subnet_1_cidr
  availability_zone       = "${var.aws_region}a"
  map_public_ip_on_launch = true

  tags = {
    Name = "voyagecraft-public-1"
  }
}

resource "aws_subnet" "public_subnet_2" {
  vpc_id                  = aws_vpc.voyagecraft_vpc.id
  cidr_block              = var.public_subnet_2_cidr
  availability_zone       = "${var.aws_region}b"
  map_public_ip_on_launch = true

  tags = {
    Name = "voyagecraft-public-2"
  }
}

# 3. Private Subnets (For Microservices & RDS)
resource "aws_subnet" "private_subnet_1" {
  vpc_id            = aws_vpc.voyagecraft_vpc.id
  cidr_block        = var.private_subnet_1_cidr
  availability_zone = "${var.aws_region}a"

  tags = {
    Name = "voyagecraft-private-1"
  }
}

resource "aws_subnet" "private_subnet_2" {
  vpc_id            = aws_vpc.voyagecraft_vpc.id
  cidr_block        = var.private_subnet_2_cidr
  availability_zone = "${var.aws_region}b"

  tags = {
    Name = "voyagecraft-private-2"
  }
}

# 4. Internet Gateway & Route Table
resource "aws_internet_gateway" "igw" {
  vpc_id = aws_vpc.voyagecraft_vpc.id

  tags = {
    Name = "voyagecraft-igw"
  }
}

resource "aws_route_table" "public_rt" {
  vpc_id = aws_vpc.voyagecraft_vpc.id

  route {
    cidr_block = "0.0.0.0/0"
    gateway_id = aws_internet_gateway.igw.id
  }

  tags = {
    Name = "voyagecraft-public-rt"
  }
}

resource "aws_route_table_association" "public_1_assoc" {
  subnet_id      = aws_subnet.public_subnet_1.id
  route_table_id = aws_route_table.public_rt.id
}

resource "aws_route_table_association" "public_2_assoc" {
  subnet_id      = aws_subnet.public_subnet_2.id
  route_table_id = aws_route_table.public_rt.id
}

# 5. Security Groups
resource "aws_security_group" "alb_sg" {
  name        = "voyagecraft-alb-sg"
  description = "Allow inbound HTTP/HTTPS traffic from anywhere"
  vpc_id      = aws_vpc.voyagecraft_vpc.id

  ingress {
    description = "HTTP Inbound"
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  ingress {
    description = "API Gateway Port"
    from_port   = 8080
    to_port     = 8080
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "voyagecraft-alb-sg"
  }
}

resource "aws_security_group" "microservices_sg" {
  name        = "voyagecraft-services-sg"
  description = "Allow internal traffic between microservices and from ALB"
  vpc_id      = aws_vpc.voyagecraft_vpc.id

  ingress {
    description     = "Traffic from ALB"
    from_port       = 0
    to_port         = 65535
    protocol        = "tcp"
    security_groups = [aws_security_group.alb_sg.id]
  }

  ingress {
    description = "Inter-service internal communication"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    self        = true
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "voyagecraft-microservices-sg"
  }
}
