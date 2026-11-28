# ==============================================================================
# VoyageCraft (PS030) - AWS RDS PostgreSQL Multi-AZ Database
# ==============================================================================

resource "aws_db_subnet_group" "rds_subnet_group" {
  name       = "voyagecraft-rds-subnet-group"
  subnet_ids = [aws_subnet.private_subnet_1.id, aws_subnet.private_subnet_2.id]

  tags = {
    Name = "voyagecraft-rds-subnet-group"
  }
}

resource "aws_security_group" "rds_sg" {
  name        = "voyagecraft-rds-sg"
  description = "Allow inbound PostgreSQL traffic from microservices"
  vpc_id      = aws_vpc.voyagecraft_vpc.id

  ingress {
    description     = "PostgreSQL from microservices"
    from_port       = 5432
    to_port         = 5432
    protocol        = "tcp"
    security_groups = [aws_security_group.microservices_sg.id]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "voyagecraft-rds-sg"
  }
}

resource "aws_db_instance" "postgres" {
  identifier             = "voyagecraft-postgres-db"
  allocated_storage      = 20
  max_allocated_storage  = 100
  engine                 = "postgres"
  engine_version         = "16.1"
  instance_class         = "db.t4g.micro"
  db_name                = "voyagecraft_master"
  username               = var.db_username
  password               = var.db_password
  db_subnet_group_name   = aws_db_subnet_group.rds_subnet_group.name
  vpc_security_group_ids = [aws_security_group.rds_sg.id]
  skip_final_snapshot    = true
  multi_az               = false
  publicly_accessible    = false

  tags = {
    Name = "voyagecraft-postgres-instance"
  }
}
