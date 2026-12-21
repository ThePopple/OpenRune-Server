plugins {
    id("base-conventions")
    id("integration-test-suite")
}

dependencies {
    implementation(projects.content.events.leaguesTasks)
    integrationImplementation(projects.content.events.leaguesTasks)
}
