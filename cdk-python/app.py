import aws_cdk as cdk
from cdk_python.frontend_stack import FrontendStack

app = cdk.App()

FrontendStack(app, "FrontendStack", env=cdk.Environment(region="us-east-1"))

app.synth()
