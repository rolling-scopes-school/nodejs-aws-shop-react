package com.myorg;

import org.jetbrains.annotations.Nullable;
import software.amazon.awscdk.*;
import software.amazon.awscdk.services.cloudfront.*;
import software.amazon.awscdk.services.cloudfront.origins.S3BucketOrigin;
import software.amazon.awscdk.services.cloudfront.origins.S3Origin;
import software.amazon.awscdk.services.cloudfront.origins.S3OriginProps;
import software.amazon.awscdk.services.emrcontainers.CfnSecurityConfiguration;
import software.amazon.awscdk.services.s3.BlockPublicAccess;
import software.amazon.awscdk.services.s3.Bucket;
import software.amazon.awscdk.services.s3.deployment.BucketDeployment;
import software.amazon.awscdk.services.s3.deployment.Source;
import software.constructs.Construct;

import java.util.List;
// import software.amazon.awscdk.Duration;
// import software.amazon.awscdk.services.sqs.Queue;

public class Task1Stack extends Stack {
    public Task1Stack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public Task1Stack(final Construct scope, final String id, final StackProps props) {

        //creating s3-s bucket
        Bucket s3Bucket=Bucket.Builder.create(this,"cdkFirstBucket")
                .blockPublicAccess(BlockPublicAccess.BLOCK_ALL)
                .removalPolicy(RemovalPolicy.DESTROY)
                .autoDeleteObjects(true)
                .versioned(true)
                .build();

        //auto deploy the website to the s3 bucket
        BucketDeployment.Builder.create(this, "DeployWebsite")
                .sources(List.of(
                        Source.asset("../dist")
                ))
                .destinationBucket(s3Bucket)
                .build();

        //setting up the OAI so cloudfront can access the bucket
        OriginAccessIdentity oai = OriginAccessIdentity.Builder
                .create(this, "OAI")
                .build();

        s3Bucket.grantRead(oai);

        Distribution distribution=Distribution.Builder.create(this,"distribution")
                .defaultRootObject("index.html")
                .defaultBehavior(BehaviorOptions.builder()
                        .origin(S3BucketOrigin.withOriginAccessControl(s3Bucket))
                        .viewerProtocolPolicy(ViewerProtocolPolicy.REDIRECT_TO_HTTPS)
                        .build())
                .build();

        BucketDeployment.Builder.create(this, "DeployWebsite")
                .sources(List.of(Source.asset("../dist")))
                .destinationBucket(s3Bucket)
                .distribution(distribution)
                .distributionPaths(List.of("/*"))
                .build();


        new CfnOutput(this, "DistributionDomainName", CfnOutputProps.builder()
                .value(distribution.getDistributionDomainName())
                .build());
    }



}
