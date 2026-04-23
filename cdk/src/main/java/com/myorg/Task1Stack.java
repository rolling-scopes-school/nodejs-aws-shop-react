package com.myorg;

import software.amazon.awscdk.*;
import software.amazon.awscdk.services.cloudfront.*;
import software.amazon.awscdk.services.cloudfront.origins.S3BucketOrigin;
import software.amazon.awscdk.services.s3.BlockPublicAccess;
import software.amazon.awscdk.services.s3.Bucket;
import software.amazon.awscdk.services.s3.deployment.BucketDeployment;
import software.amazon.awscdk.services.s3.deployment.Source;
import software.constructs.Construct;
import java.util.List;

public class Task1Stack extends Stack {
    public Task1Stack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public Task1Stack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        // S3 bucket — fully private
        Bucket s3Bucket = Bucket.Builder.create(this, "cdkFirstBucket")
                .blockPublicAccess(BlockPublicAccess.BLOCK_ALL)
                .removalPolicy(RemovalPolicy.DESTROY)
                .autoDeleteObjects(true)
                .versioned(true)
                .build();

        // CloudFront distribution with OAC (modern approach)
        Distribution distribution = Distribution.Builder.create(this, "distribution")
                .defaultRootObject("index.html")
                .defaultBehavior(BehaviorOptions.builder()
                        .origin(S3BucketOrigin.withOriginAccessControl(s3Bucket))
                        .viewerProtocolPolicy(ViewerProtocolPolicy.REDIRECT_TO_HTTPS)
                        .build())
                .build();

        // Deploy dist/ to S3 AND invalidate CloudFront cache automatically
        BucketDeployment.Builder.create(this, "DeployWebsite")
                .sources(List.of(Source.asset("../dist")))
                .destinationBucket(s3Bucket)
                .distribution(distribution)
                .distributionPaths(List.of("/*"))
                .build();

        // Output the CloudFront URL
        new CfnOutput(this, "CloudFrontURL", CfnOutputProps.builder()
                .value("https://" + distribution.getDistributionDomainName())
                .build());

        // Output S3 bucket name (for reference)
        new CfnOutput(this, "BucketName", CfnOutputProps.builder()
                .value(s3Bucket.getBucketName())
                .build());
    }
}
