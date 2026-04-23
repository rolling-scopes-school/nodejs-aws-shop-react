package com.myorg;

import software.amazon.awscdk.App;
import software.amazon.awscdk.Environment;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.s3.Bucket;

import java.util.Arrays;

public class Task1App {
    public static void main(final String[] args) {
        App app = new App();
        new Task1Stack(app, "Task1Stack");
        app.synth();
    }
}

