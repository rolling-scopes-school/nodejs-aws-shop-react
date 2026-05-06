#!/usr/bin/env node
import * as cdk from "aws-cdk-lib";
import { WebsiteHostingStack } from "../lib/website-hosting-stack";

const app = new cdk.App();

new WebsiteHostingStack(app, "ShopReactHostingStack", {
  description: "S3 + CloudFront static hosting for my-store-app (Vite build)",
  env: {
    account: process.env.CDK_DEFAULT_ACCOUNT,
    region: process.env.CDK_DEFAULT_REGION,
  },
});
