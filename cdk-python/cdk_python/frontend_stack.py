from constructs import Construct

from aws_cdk import (
    Stack, 
    RemovalPolicy, 
    CfnOutput)

import aws_cdk.aws_s3 as s3
import aws_cdk.aws_s3_deployment as s3deploy
import aws_cdk.aws_cloudfront as cloudfront
import aws_cdk.aws_cloudfront_origins as origins


class FrontendStack(Stack):
    def __init__(self, scope: Construct, id: str, **kwargs):
        super().__init__(scope, id , **kwargs)

        # S3 Bucket with no public access
        bucket = s3.Bucket(
            self,
            "FrontendBucket",
            block_public_access=s3.BlockPublicAccess.BLOCK_ALL,
            public_read_access=False,
            removal_policy=RemovalPolicy.DESTROY,
            auto_delete_objects=True
        )

        # Cloudfront
        distribution = cloudfront.Distribution(
            self,
            "Dist",
            default_behavior=cloudfront.BehaviorOptions(
                origin=origins.S3Origin(bucket)
            ),
            default_root_object="index.html",
        )

        # Deploy + Invalidation
        s3deploy.BucketDeployment(
            self,
            "DeployApp",
            sources=[s3deploy.Source.asset("../dist")],
            destination_bucket=bucket,
            distribution=distribution,
            distribution_paths=["/*"], # clear all file caches
        )

        CfnOutput(self, "CloudFrontURL", value=f"https://{distribution.domain_name}")
        CfnOutput(self, "BucketName", value=bucket.bucket_name)
