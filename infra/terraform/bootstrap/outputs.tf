output "state_bucket" {
  description = "Bucket that stores the Terraform state"
  value       = aws_s3_bucket.state.bucket
}
