plugins {
    id("base-conventions")
    id("integration-test-suite")
}

dependencies {
    implementation(projects.content.interfaces.depositBox)
    implementation(projects.content.quest)
    integrationImplementation(projects.api.generated)
    integrationImplementation(projects.content.interfaces.bank)
    integrationImplementation(projects.content.interfaces.depositBox)
}
