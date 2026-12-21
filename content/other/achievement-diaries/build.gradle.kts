plugins {
    id("base-conventions")
    id("integration-test-suite")
}

dependencies {
    implementation(projects.content.quest)
    implementation(projects.content.skills.farming)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.dataformat.toml)
    implementation(libs.jackson.module.kotlin)
    integrationImplementation(projects.api.invtx)
    integrationImplementation(projects.engine.coroutine)
}
