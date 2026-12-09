// The tests here run sessions with the proxy's test classes, so the proxy's source sets must exist first.
evaluationDependsOn(":proxy")

dependencies {
    api(project(":proxy"))
    implementation(libs.boar)
    implementation(libs.boar.api)
    implementation(libs.boar.bedrock)
    implementation(libs.slf4j.api)
    implementation(libs.jackson.yaml)
    runtimeOnly(libs.guava)
    runtimeOnly(libs.gson)

    testImplementation(project.project(":proxy").the<SourceSetContainer>()["test"].output)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

// Boar's flags log the lines of their details after the first at DEBUG, which the tests check.
tasks.test {
    systemProperty("org.slf4j.simpleLogger.log.Boar", "debug")
}
