plugins {
    id("base-conventions")
    id("integration-test-suite")
    id("game-cache-test-conventions")
}

dependencies {
    implementation(projects.api.dropTablePlugin)
    implementation(projects.api.instances)
    implementation(projects.content.events.leaguesTasks)
    integrationImplementation(projects.content.events.leaguesTasks)
}
