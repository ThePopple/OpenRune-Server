plugins {
    id("base-conventions")
    id("game-cache-test-conventions")
    id("integration-test-suite")
}

dependencies {
    implementation(projects.content.quest)
    implementation(projects.engine.utilsBits)

    testImplementation(projects.api.invPlugin)
    testImplementation(projects.api.invStorage)
    integrationImplementation(projects.api.net)
    integrationImplementation(projects.api.generated)
    integrationImplementation(projects.api.shops)
    integrationImplementation(projects.content.quest)
    testImplementation(projects.api.registry)
}
