plugins {
    id("base-conventions")
    id("integration-test-suite")
}

dependencies {
    implementation(projects.content.interfaces.bank)
    implementation(projects.content.quest)
    implementation(projects.content.skills.runecrafting)
    integrationImplementation(projects.api.generated)
    integrationImplementation(projects.api.net)
}
