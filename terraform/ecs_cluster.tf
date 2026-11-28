# ==============================================================================
# VoyageCraft (PS030) - AWS ECS Fargate Cluster & Application Load Balancer
# ==============================================================================

# 1. ECS Cluster
resource "aws_ecs_cluster" "main" {
  name = "voyagecraft-cluster"

  setting {
    name  = "containerInsights"
    value = "enabled"
  }
}

# 2. Application Load Balancer (ALB)
resource "aws_lb" "api_alb" {
  name               = "voyagecraft-alb"
  internal           = false
  load_balancer_type = "application"
  security_groups    = [aws_security_group.alb_sg.id]
  subnets            = [aws_subnet.public_subnet_1.id, aws_subnet.public_subnet_2.id]

  tags = {
    Name = "voyagecraft-alb"
  }
}

# 3. ALB Target Group for API Gateway (Port 8080)
resource "aws_lb_target_group" "gateway_tg" {
  name        = "voyagecraft-gateway-tg"
  port        = 8080
  protocol    = "HTTP"
  vpc_id      = aws_vpc.voyagecraft_vpc.id
  target_type = "ip"

  health_check {
    path                = "/actuator/health"
    interval            = 30
    timeout             = 5
    healthy_threshold   = 2
    unhealthy_threshold = 3
    matcher             = "200-399"
  }
}

# 4. ALB HTTP Listener
resource "aws_lb_listener" "http_listener" {
  load_balancer_arn = aws_lb.api_alb.arn
  port              = 80
  protocol          = "HTTP"

  default_action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.gateway_tg.arn
  }
}
